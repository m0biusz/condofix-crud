package br.edu.unoesc.condofix.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CondominioRequest(
    @NotBlank @Size(max = 120) String nome,
    @NotBlank @Pattern(regexp = "\\d{14}", message = "Informe 14 dígitos, sem pontuação") String cnpj
) {}
