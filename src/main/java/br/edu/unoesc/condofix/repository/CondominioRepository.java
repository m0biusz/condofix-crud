package br.edu.unoesc.condofix.repository;

import br.edu.unoesc.condofix.domain.Condominio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CondominioRepository extends JpaRepository<Condominio, Long> {
    boolean existsByCnpjAndIdNot(String cnpj, Long id);
}
