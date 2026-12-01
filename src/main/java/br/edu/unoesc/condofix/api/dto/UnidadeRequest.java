package br.edu.unoesc.condofix.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UnidadeRequest(
    @NotNull @Positive Long condominioId,
    @NotBlank @Size(max = 30) String bloco,
    @NotBlank @Size(max = 20) String numero
) {}
