package br.edu.unoesc.condofix.api.dto;

import br.edu.unoesc.condofix.domain.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
    @NotNull @Positive Long condominioId,
    @Positive Long unidadeId,
    @NotBlank @Size(max = 120) String nome,
    @NotBlank @Email @Size(max = 180) String email,
    @NotNull Perfil perfil
) {}
