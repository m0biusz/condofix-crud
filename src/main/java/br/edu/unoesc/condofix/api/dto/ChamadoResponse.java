package br.edu.unoesc.condofix.api.dto;

import java.time.LocalDateTime;
import br.edu.unoesc.condofix.domain.Prioridade;
import br.edu.unoesc.condofix.domain.StatusChamado;
import br.edu.unoesc.condofix.domain.Visibilidade;

public record ChamadoResponse(
    Long id, Long condominioId, Long categoriaId, Long autorId, Long responsavelId,
    Long unidadeId, String titulo, String descricao, String localTexto,
    Prioridade prioridadeSugerida, Prioridade prioridade, StatusChamado status,
    Visibilidade visibilidade, LocalDateTime dataAbertura, LocalDateTime dataConclusao
) {}
