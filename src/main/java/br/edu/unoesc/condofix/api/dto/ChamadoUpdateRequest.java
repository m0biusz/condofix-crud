package br.edu.unoesc.condofix.api.dto;

import br.edu.unoesc.condofix.domain.Prioridade;
import br.edu.unoesc.condofix.domain.StatusChamado;
import br.edu.unoesc.condofix.domain.Visibilidade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ChamadoUpdateRequest(
    @NotNull @Positive Long categoriaId,
    @Positive Long unidadeId,
    @Positive Long responsavelId,
    @NotBlank @Size(max = 150) String titulo,
    @NotBlank @Size(max = 2000) String descricao,
    @NotBlank @Size(max = 180) String localTexto,
    @NotNull Prioridade prioridadeSugerida,
    @NotNull Prioridade prioridade,
    @NotNull StatusChamado status,
    @NotNull Visibilidade visibilidade
) {}
