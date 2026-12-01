package br.edu.unoesc.condofix.service;

import java.time.Clock;
import java.time.LocalDateTime;
import br.edu.unoesc.condofix.api.dto.*;
import br.edu.unoesc.condofix.domain.*;
import br.edu.unoesc.condofix.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CondoFixService {
    private final CondominioRepository condominios;
    private final CategoriaRepository categorias;
    private final UnidadeRepository unidades;
    private final UsuarioRepository usuarios;
    private final ChamadoRepository chamados;
    private final Clock clock;

    public CondoFixService(CondominioRepository condominios, CategoriaRepository categorias,
                           UnidadeRepository unidades, UsuarioRepository usuarios,
                           ChamadoRepository chamados, Clock clock) {
        this.condominios = condominios;
        this.categorias = categorias;
        this.unidades = unidades;
        this.usuarios = usuarios;
        this.chamados = chamados;
        this.clock = clock;
    }

    public CondominioResponse criarCondominio(CondominioRequest request) {
        return response(condominios.save(new Condominio(request.nome().trim(), request.cnpj())));
    }

    @Transactional(readOnly = true)
    public CondominioResponse buscarCondominio(Long id) { return response(condominio(id)); }

    @Transactional(readOnly = true)
    public Page<CondominioResponse> listarCondominios(Pageable page) {
        return condominios.findAll(page).map(this::response);
    }

    public CondominioResponse atualizarCondominio(Long id, CondominioRequest request) {
        Condominio item = condominio(id);
        if (condominios.existsByCnpjAndIdNot(request.cnpj(), id)) {
            throw new ConflictException("CNPJ já cadastrado");
        }
        item.setNome(request.nome().trim());
        item.setCnpj(request.cnpj());
        return response(item);
    }

    public void excluirCondominio(Long id) { condominios.delete(condominio(id)); }

    public CategoriaResponse criarCategoria(CategoriaRequest request) {
        return response(categorias.save(new Categoria(request.nome().trim(), request.descricao())));
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscarCategoria(Long id) { return response(categoria(id)); }

    @Transactional(readOnly = true)
    public Page<CategoriaResponse> listarCategorias(Pageable page) {
        return categorias.findAll(page).map(this::response);
    }

    public CategoriaResponse atualizarCategoria(Long id, CategoriaRequest request) {
        Categoria item = categoria(id);
        item.setNome(request.nome().trim());
        item.setDescricao(request.descricao());
        return response(item);
    }

    public void excluirCategoria(Long id) { categorias.delete(categoria(id)); }

    public UnidadeResponse criarUnidade(UnidadeRequest request) {
        return response(unidades.save(new Unidade(
            condominio(request.condominioId()), request.bloco().trim(), request.numero().trim())));
    }

    @Transactional(readOnly = true)
    public UnidadeResponse buscarUnidade(Long id) { return response(unidade(id)); }

    @Transactional(readOnly = true)
    public Page<UnidadeResponse> listarUnidades(Pageable page) {
        return unidades.findAll(page).map(this::response);
    }

    public UnidadeResponse atualizarUnidade(Long id, UnidadeRequest request) {
        Unidade item = unidade(id);
        if (!item.getCondominio().getId().equals(request.condominioId())) {
            throw new BadRequestException("Não é permitido transferir unidade para outro condomínio");
        }
        item.setBloco(request.bloco().trim());
        item.setNumero(request.numero().trim());
        return response(item);
    }

    public void excluirUnidade(Long id) { unidades.delete(unidade(id)); }

    public UsuarioResponse criarUsuario(UsuarioRequest request) {
        Condominio condominio = condominio(request.condominioId());
        Unidade unidade = unidadeDoCondominio(request.unidadeId(), condominio.getId());
        return response(usuarios.save(new Usuario(condominio, unidade, request.nome().trim(),
            request.email().trim().toLowerCase(java.util.Locale.ROOT), request.perfil())));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarUsuario(Long id) { return response(usuario(id)); }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listarUsuarios(Pageable page) {
        return usuarios.findAll(page).map(this::response);
    }

    public UsuarioResponse atualizarUsuario(Long id, UsuarioRequest request) {
        Usuario item = usuario(id);
        // O vínculo com o condomínio é estável para não invalidar chamados antigos.
        if (!item.getCondominio().getId().equals(request.condominioId())) {
            throw new BadRequestException("Não é permitido transferir usuário para outro condomínio");
        }
        if (item.getPerfil() == Perfil.MANUTENCAO && request.perfil() != Perfil.MANUTENCAO
            && chamados.existsByResponsavelId(id)) {
            throw new ConflictException("Usuário responsável por chamados deve manter perfil MANUTENCAO");
        }
        item.setUnidade(unidadeDoCondominio(request.unidadeId(), request.condominioId()));
        item.setNome(request.nome().trim());
        item.setEmail(request.email().trim().toLowerCase(java.util.Locale.ROOT));
        item.setPerfil(request.perfil());
        return response(item);
    }

    public void excluirUsuario(Long id) { usuarios.delete(usuario(id)); }

    public ChamadoResponse criarChamado(ChamadoCreateRequest request) {
        Condominio condominio = condominio(request.condominioId());
        Usuario autor = usuarioDoCondominio(request.autorId(), condominio.getId());
        Unidade unidade = unidadeDoCondominio(request.unidadeId(), condominio.getId());
        Chamado chamado = new Chamado(condominio, categoria(request.categoriaId()), autor, unidade,
            request.titulo().trim(), request.descricao().trim(), request.localTexto().trim(),
            request.prioridadeSugerida() == null ? Prioridade.NORMAL : request.prioridadeSugerida());
        return response(chamados.save(chamado));
    }

    @Transactional(readOnly = true)
    public ChamadoResponse buscarChamado(Long id) { return response(chamado(id)); }

    @Transactional(readOnly = true)
    public Page<ChamadoResponse> listarChamados(Pageable page) {
        return chamados.findAll(page).map(this::response);
    }

    public ChamadoResponse atualizarChamado(Long id, ChamadoUpdateRequest request) {
        Chamado item = chamado(id);
        // As referências opcionais precisam pertencer ao mesmo condomínio do chamado.
        Long condominioId = item.getCondominio().getId();
        Unidade unidade = unidadeDoCondominio(request.unidadeId(), condominioId);
        Usuario responsavel = usuarioDoCondominioOpcional(request.responsavelId(), condominioId);
        if (responsavel != null && responsavel.getPerfil() != Perfil.MANUTENCAO) {
            throw new BadRequestException("Responsável deve ter perfil MANUTENCAO");
        }
        if (request.status() == StatusChamado.EM_ATENDIMENTO && responsavel == null) {
            throw new BadRequestException("Atribua um responsável antes de iniciar o atendimento");
        }
        validarTransicao(item.getStatus(), request.status());
        item.setCategoria(categoria(request.categoriaId()));
        item.setUnidade(unidade);
        item.setResponsavel(responsavel);
        item.setTitulo(request.titulo().trim());
        item.setDescricao(request.descricao().trim());
        item.setLocalTexto(request.localTexto().trim());
        item.setPrioridadeSugerida(request.prioridadeSugerida());
        item.setPrioridade(request.prioridade());
        item.setStatus(request.status());
        item.setVisibilidade(request.visibilidade());
        if ((request.status() == StatusChamado.RESOLVIDO
            || request.status() == StatusChamado.ENCERRADO) && item.getDataConclusao() == null) {
            item.setDataConclusao(LocalDateTime.now(clock));
        }
        return response(item);
    }

    public void excluirChamado(Long id) { chamados.delete(chamado(id)); }

    private void validarTransicao(StatusChamado atual, StatusChamado proximo) {
        // O fluxo acadêmico é linear; uma atualização dos demais campos pode manter o status.
        if (atual == proximo) return;
        if (atual == StatusChamado.ENCERRADO
            || proximo.ordinal() != atual.ordinal() + 1) {
            throw new BadRequestException("Transição de status inválida: " + atual + " → " + proximo);
        }
    }

    private Condominio condominio(Long id) {
        return condominios.findById(id).orElseThrow(() ->
            new NotFoundException("Condomínio " + id + " não encontrado"));
    }
    private Categoria categoria(Long id) {
        return categorias.findById(id).orElseThrow(() ->
            new NotFoundException("Categoria " + id + " não encontrada"));
    }
    private Unidade unidade(Long id) {
        return unidades.findById(id).orElseThrow(() ->
            new NotFoundException("Unidade " + id + " não encontrada"));
    }
    private Usuario usuario(Long id) {
        return usuarios.findById(id).orElseThrow(() ->
            new NotFoundException("Usuário " + id + " não encontrado"));
    }
    private Chamado chamado(Long id) {
        return chamados.findById(id).orElseThrow(() ->
            new NotFoundException("Chamado " + id + " não encontrado"));
    }
    private Unidade unidadeDoCondominio(Long id, Long condominioId) {
        if (id == null) return null;
        Unidade item = unidade(id);
        if (!item.getCondominio().getId().equals(condominioId)) {
            throw new BadRequestException("Unidade pertence a outro condomínio");
        }
        return item;
    }
    private Usuario usuarioDoCondominio(Long id, Long condominioId) {
        Usuario item = usuario(id);
        if (!item.getCondominio().getId().equals(condominioId)) {
            throw new BadRequestException("Usuário pertence a outro condomínio");
        }
        return item;
    }
    private Usuario usuarioDoCondominioOpcional(Long id, Long condominioId) {
        return id == null ? null : usuarioDoCondominio(id, condominioId);
    }

    private CondominioResponse response(Condominio item) {
        return new CondominioResponse(item.getId(), item.getNome(), item.getCnpj());
    }
    private CategoriaResponse response(Categoria item) {
        return new CategoriaResponse(item.getId(), item.getNome(), item.getDescricao());
    }
    private UnidadeResponse response(Unidade item) {
        return new UnidadeResponse(item.getId(), item.getCondominio().getId(),
            item.getBloco(), item.getNumero());
    }
    private UsuarioResponse response(Usuario item) {
        return new UsuarioResponse(item.getId(), item.getCondominio().getId(),
            item.getUnidade() == null ? null : item.getUnidade().getId(),
            item.getNome(), item.getEmail(), item.getPerfil());
    }
    private ChamadoResponse response(Chamado item) {
        return new ChamadoResponse(item.getId(), item.getCondominio().getId(),
            item.getCategoria().getId(), item.getAutor().getId(),
            item.getResponsavel() == null ? null : item.getResponsavel().getId(),
            item.getUnidade() == null ? null : item.getUnidade().getId(),
            item.getTitulo(), item.getDescricao(), item.getLocalTexto(),
            item.getPrioridadeSugerida(), item.getPrioridade(), item.getStatus(),
            item.getVisibilidade(), item.getDataAbertura(), item.getDataConclusao());
    }
}
