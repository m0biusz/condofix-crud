package br.edu.unoesc.condofix.repository;

import br.edu.unoesc.condofix.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {}
