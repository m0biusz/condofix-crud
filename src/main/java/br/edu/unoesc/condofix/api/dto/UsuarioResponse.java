package br.edu.unoesc.condofix.api.dto;

import br.edu.unoesc.condofix.domain.Perfil;

public record UsuarioResponse(Long id, Long condominioId, Long unidadeId,
                              String nome, String email, Perfil perfil) {}
