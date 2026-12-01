package br.edu.unoesc.condofix.repository;

import br.edu.unoesc.condofix.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {}
