package br.edu.unoesc.condofix.service;

import java.time.Clock;
import java.util.Optional;
import br.edu.unoesc.condofix.api.dto.ChamadoCreateRequest;
import br.edu.unoesc.condofix.api.dto.ChamadoUpdateRequest;
import br.edu.unoesc.condofix.domain.*;
import br.edu.unoesc.condofix.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CondoFixServiceTest {
    @Mock CondominioRepository condominios;
    @Mock CategoriaRepository categorias;
    @Mock UnidadeRepository unidades;
    @Mock UsuarioRepository usuarios;
    @Mock ChamadoRepository chamados;
    CondoFixService service;

    @BeforeEach
    void preparar() {
        service = new CondoFixService(condominios, categorias, unidades, usuarios,
            chamados, Clock.systemUTC());
    }

    @Test
    void criaChamadoPrivadoComStatusAbertoEPersiste() {
        Condominio condominio = condominio(1L);
        Usuario autor = usuario(condominio, 2L);
        Categoria categoria = new Categoria("Elétrica", null);
        ReflectionTestUtils.setField(categoria, "id", 3L);
        when(condominios.findById(1L)).thenReturn(Optional.of(condominio));
        when(usuarios.findById(2L)).thenReturn(Optional.of(autor));
        when(categorias.findById(3L)).thenReturn(Optional.of(categoria));
        when(chamados.save(any(Chamado.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var created = service.criarChamado(new ChamadoCreateRequest(1L, 3L, 2L, null,
            "Lâmpada apagada", "Corredor do bloco A sem luz", "Corredor", null));

        assertEquals(StatusChamado.ABERTO, created.status());
        assertEquals(Visibilidade.PRIVADO, created.visibilidade());
        assertEquals(Prioridade.NORMAL, created.prioridade());
        assertEquals(1L, created.condominioId());
        verify(chamados).save(any(Chamado.class));
    }

    @Test
    void rejeitaAutorDeOutroCondominioAntesDeGravar() {
        Condominio origem = condominio(1L);
        Usuario autorOutroCondominio = usuario(condominio(2L), 2L);
        when(condominios.findById(1L)).thenReturn(Optional.of(origem));
        when(usuarios.findById(2L)).thenReturn(Optional.of(autorOutroCondominio));

        assertThrows(BadRequestException.class, () -> service.criarChamado(
            new ChamadoCreateRequest(1L, 3L, 2L, null, "Vazamento",
                "Problema no banheiro", "Unidade 101", Prioridade.ALTA)));
        verify(chamados, never()).save(any());
    }

    @Test
    void excluiChamadoExistenteEInformaAusente() {
        Condominio condominio = condominio(1L);
        Categoria categoria = new Categoria("Hidráulica", null);
        Usuario autor = usuario(condominio, 2L);
        Chamado chamado = new Chamado(condominio, categoria, autor, null,
            "Vazamento", "Torneira", "Corredor", Prioridade.NORMAL);
        when(chamados.findById(10L)).thenReturn(Optional.of(chamado));
        service.excluirChamado(10L);
        verify(chamados).delete(chamado);

        when(chamados.findById(11L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.excluirChamado(11L));
    }

    @Test
    void impedePularEtapasDoAtendimento() {
        Condominio condominio = condominio(1L);
        Chamado chamado = new Chamado(condominio, new Categoria("Elétrica", null),
            usuario(condominio, 2L), null, "Lâmpada", "Corredor", "Bloco A", Prioridade.NORMAL);
        when(chamados.findById(9L)).thenReturn(Optional.of(chamado));

        var request = new ChamadoUpdateRequest(3L, null, null, "Lâmpada", "Corredor",
            "Bloco A", Prioridade.NORMAL, Prioridade.NORMAL, StatusChamado.RESOLVIDO,
            Visibilidade.PRIVADO);

        assertThrows(BadRequestException.class, () -> service.atualizarChamado(9L, request));
        verify(categorias, never()).findById(any());
    }

    private Condominio condominio(Long id) {
        Condominio result = new Condominio("Residencial", "12345678000199");
        ReflectionTestUtils.setField(result, "id", id);
        return result;
    }

    private Usuario usuario(Condominio condominio, Long id) {
        Usuario result = new Usuario(condominio, null, "Morador", "morador@email.com", Perfil.MORADOR);
        ReflectionTestUtils.setField(result, "id", id);
        return result;
    }
}
