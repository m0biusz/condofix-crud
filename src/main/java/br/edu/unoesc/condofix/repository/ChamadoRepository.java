package br.edu.unoesc.condofix.repository;

import br.edu.unoesc.condofix.domain.Chamado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
    boolean existsByResponsavelId(Long responsavelId);
}
