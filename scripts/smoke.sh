#!/usr/bin/env bash
# Executa CRUD real nos cinco recursos e falha no primeiro erro HTTP.
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
AUTH_USER="${APP_ADMIN_USERNAME:-admin}"
AUTH_PASS="${APP_ADMIN_PASSWORD:-troque-este-acesso-local}"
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

condominio="$(api -X POST -d "{\"nome\":\"Residencial Teste\",\"cnpj\":\"${UNIQUE_CNPJ}\"}" "${BASE_URL}/api/condominios" | id_of)"
categoria="$(api -X POST -d "{\"nome\":\"Elétrica ${UNIQUE_CNPJ}\",\"descricao\":\"Instalações\"}" "${BASE_URL}/api/categorias" | id_of)"
unidade="$(api -X POST -d "{\"condominioId\":${condominio},\"bloco\":\"A\",\"numero\":\"101\"}" "${BASE_URL}/api/unidades" | id_of)"
autor="$(api -X POST -d "{\"condominioId\":${condominio},\"unidadeId\":${unidade},\"nome\":\"João\",\"email\":\"joao+${UNIQUE_CNPJ}@example.test\",\"perfil\":\"MORADOR\"}" "${BASE_URL}/api/usuarios" | id_of)"
tecnico="$(api -X POST -d "{\"condominioId\":${condominio},\"nome\":\"Técnico\",\"email\":\"tecnico+${UNIQUE_CNPJ}@example.test\",\"perfil\":\"MANUTENCAO\"}" "${BASE_URL}/api/usuarios" | id_of)"
chamado="$(api -X POST -d "{\"condominioId\":${condominio},\"categoriaId\":${categoria},\"autorId\":${autor},\"unidadeId\":${unidade},\"titulo\":\"Lâmpada\",\"descricao\":\"Lâmpada apagada\",\"localTexto\":\"Corredor A\"}" "${BASE_URL}/api/chamados" | id_of)"

api "${BASE_URL}/api/condominios/${condominio}" | expect_field nome 'Residencial Teste'
api "${BASE_URL}/api/chamados/${chamado}" | expect_field status ABERTO
for resource in condominios categorias unidades usuarios chamados; do
  api "${BASE_URL}/api/${resource}?size=10" >/dev/null
done

api -X PUT -d "{\"nome\":\"Residencial Atualizado\",\"cnpj\":\"${UNIQUE_CNPJ}\"}" "${BASE_URL}/api/condominios/${condominio}" | expect_field nome 'Residencial Atualizado'
api -X PUT -d "{\"nome\":\"Manutenção ${UNIQUE_CNPJ}\",\"descricao\":\"Geral\"}" "${BASE_URL}/api/categorias/${categoria}" | expect_field descricao Geral
api -X PUT -d "{\"condominioId\":${condominio},\"bloco\":\"B\",\"numero\":\"101\"}" "${BASE_URL}/api/unidades/${unidade}" | expect_field bloco B
api -X PUT -d "{\"condominioId\":${condominio},\"unidadeId\":${unidade},\"nome\":\"João Silva\",\"email\":\"joao+${UNIQUE_CNPJ}@example.test\",\"perfil\":\"MORADOR\"}" "${BASE_URL}/api/usuarios/${autor}" | expect_field nome 'João Silva'
api -X PUT -d "{\"categoriaId\":${categoria},\"unidadeId\":${unidade},\"responsavelId\":${tecnico},\"titulo\":\"Lâmpada\",\"descricao\":\"Verificar fiação\",\"localTexto\":\"Corredor B\",\"prioridadeSugerida\":\"NORMAL\",\"prioridade\":\"ALTA\",\"status\":\"EM_ANALISE\",\"visibilidade\":\"PRIVADO\"}" "${BASE_URL}/api/chamados/${chamado}" | expect_field status EM_ANALISE

api -X DELETE "${BASE_URL}/api/chamados/${chamado}" >/dev/null
api -X DELETE "${BASE_URL}/api/usuarios/${autor}" >/dev/null
api -X DELETE "${BASE_URL}/api/usuarios/${tecnico}" >/dev/null
api -X DELETE "${BASE_URL}/api/unidades/${unidade}" >/dev/null
api -X DELETE "${BASE_URL}/api/categorias/${categoria}" >/dev/null
api -X DELETE "${BASE_URL}/api/condominios/${condominio}" >/dev/null

code="$(curl -sS -o /dev/null -w '%{http_code}' -u "${AUTH_USER}:${AUTH_PASS}" "${BASE_URL}/api/chamados/${chamado}")"
test "$code" = 404
echo 'CRUD validado: criar, listar, consultar, atualizar, excluir e confirmar 404.'
