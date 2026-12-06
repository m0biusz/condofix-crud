#!/usr/bin/env bash
# Executa CRUD real nos cinco recursos e falha no primeiro erro HTTP.
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
AUTH_USER="${APP_ADMIN_USERNAME:-admin}"
AUTH_PASS="${APP_ADMIN_PASSWORD:-12345678}"
UNIQUE_CNPJ="$(date +%s%N | cut -c1-14)"

api() {
  curl -fsS -u "${AUTH_USER}:${AUTH_PASS}" -H 'Content-Type: application/json' "$@"
}
id_of() {
  python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])'
}
expect_field() {
  python3 -c 'import json,sys; key,want=sys.argv[1:]; got=str(json.load(sys.stdin)[key]); assert got==want, f"{key}: {got} != {want}"' "$1" "$2"
}

echo 'Aguardando a API ficar pronta...'
ready=false
for attempt in {1..60}; do
  status="$(curl -s -m 3 -o /dev/null -w '%{http_code}' -u "${AUTH_USER}:${AUTH_PASS}" "${BASE_URL}/api/categorias?size=1" || true)"
  if [ "$status" = 200 ]; then
    ready=true
    break
  fi
  if [ "$status" = 401 ] || [ "$status" = 403 ]; then
    echo 'Autenticacao recusada. Confira APP_ADMIN_USERNAME e APP_ADMIN_PASSWORD no Compose e no ambiente.' >&2
    exit 1
  fi
  sleep 2
done
if [ "$ready" != true ]; then
  echo "A API nao respondeu com HTTP 200 em 120 segundos (ultimo status: ${status:-sem resposta}). Verifique: docker compose logs --tail=100 api" >&2
  exit 1
fi
echo 'API pronta; iniciando teste de CRUD.'

condominio="$(api -X POST -d "{\"nome\":\"Residencial Teste\",\"cnpj\":\"${UNIQUE_CNPJ}\"}" "${BASE_URL}/api/condominios" | id_of)"
categoria="$(api -X POST -d "{\"nome\":\"Eletrica ${UNIQUE_CNPJ}\",\"descricao\":\"Instalacoes\"}" "${BASE_URL}/api/categorias" | id_of)"
unidade="$(api -X POST -d "{\"condominioId\":${condominio},\"bloco\":\"A\",\"numero\":\"101\"}" "${BASE_URL}/api/unidades" | id_of)"
autor="$(api -X POST -d "{\"condominioId\":${condominio},\"unidadeId\":${unidade},\"nome\":\"Joao\",\"email\":\"joao+${UNIQUE_CNPJ}@example.test\",\"perfil\":\"MORADOR\"}" "${BASE_URL}/api/usuarios" | id_of)"
tecnico="$(api -X POST -d "{\"condominioId\":${condominio},\"nome\":\"Tecnico\",\"email\":\"tecnico+${UNIQUE_CNPJ}@example.test\",\"perfil\":\"MANUTENCAO\"}" "${BASE_URL}/api/usuarios" | id_of)"
chamado="$(api -X POST -d "{\"condominioId\":${condominio},\"categoriaId\":${categoria},\"autorId\":${autor},\"unidadeId\":${unidade},\"titulo\":\"Lampada\",\"descricao\":\"Lampada apagada\",\"localTexto\":\"Corredor A\"}" "${BASE_URL}/api/chamados" | id_of)"

api "${BASE_URL}/api/condominios/${condominio}" | expect_field nome 'Residencial Teste'
api "${BASE_URL}/api/chamados/${chamado}" | expect_field status ABERTO
for resource in condominios categorias unidades usuarios chamados; do
  api "${BASE_URL}/api/${resource}?size=10" >/dev/null
done

api -X PUT -d "{\"nome\":\"Residencial Atualizado\",\"cnpj\":\"${UNIQUE_CNPJ}\"}" "${BASE_URL}/api/condominios/${condominio}" | expect_field nome 'Residencial Atualizado'
api -X PUT -d "{\"nome\":\"Manutencao ${UNIQUE_CNPJ}\",\"descricao\":\"Geral\"}" "${BASE_URL}/api/categorias/${categoria}" | expect_field descricao Geral
api -X PUT -d "{\"condominioId\":${condominio},\"bloco\":\"B\",\"numero\":\"101\"}" "${BASE_URL}/api/unidades/${unidade}" | expect_field bloco B
api -X PUT -d "{\"condominioId\":${condominio},\"unidadeId\":${unidade},\"nome\":\"Joao Silva\",\"email\":\"joao+${UNIQUE_CNPJ}@example.test\",\"perfil\":\"MORADOR\"}" "${BASE_URL}/api/usuarios/${autor}" | expect_field nome 'Joao Silva'
api -X PUT -d "{\"categoriaId\":${categoria},\"unidadeId\":${unidade},\"responsavelId\":${tecnico},\"titulo\":\"Lampada\",\"descricao\":\"Verificar fiacao\",\"localTexto\":\"Corredor B\",\"prioridadeSugerida\":\"NORMAL\",\"prioridade\":\"ALTA\",\"status\":\"EM_ANALISE\",\"visibilidade\":\"PRIVADO\"}" "${BASE_URL}/api/chamados/${chamado}" | expect_field status EM_ANALISE

api -X DELETE "${BASE_URL}/api/chamados/${chamado}" >/dev/null
api -X DELETE "${BASE_URL}/api/usuarios/${autor}" >/dev/null
api -X DELETE "${BASE_URL}/api/usuarios/${tecnico}" >/dev/null
api -X DELETE "${BASE_URL}/api/unidades/${unidade}" >/dev/null
api -X DELETE "${BASE_URL}/api/categorias/${categoria}" >/dev/null
api -X DELETE "${BASE_URL}/api/condominios/${condominio}" >/dev/null

code="$(curl -sS -o /dev/null -w '%{http_code}' -u "${AUTH_USER}:${AUTH_PASS}" "${BASE_URL}/api/chamados/${chamado}")"
test "$code" = 404
echo 'CRUD validado: criar, listar, consultar, atualizar, excluir e confirmar 404.'
