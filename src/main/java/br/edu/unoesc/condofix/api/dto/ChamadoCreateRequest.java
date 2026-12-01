package br.edu.unoesc.condofix.api.dto;

import br.edu.unoesc.condofix.domain.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ChamadoCreateRequest(
    @NotNull @Positive Long condominioId,
    @NotNull @Positive Long categoriaId,
    @NotNull @Positive Long autorId,
    @Positive Long unidadeId,
    @NotBlank @Size(max = 150) String titulo,
    @NotBlank @Size(max = 2000) String descricao,
    @NotBlank @Size(max = 180) String localTexto,
    Prioridade prioridadeSugerida
) {}
