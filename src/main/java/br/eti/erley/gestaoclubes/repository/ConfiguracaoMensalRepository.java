package br.eti.erley.gestaoclubes.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.eti.erley.gestaoclubes.entity.ConfiguracaoMensal;

@Repository
public interface ConfiguracaoMensalRepository extends JpaRepository<ConfiguracaoMensal, Long> {

    boolean existsByPeriodoReferencia(LocalDate periodoReferencia);

    ConfiguracaoMensal findTopByOrderByPeriodoReferenciaDesc();
}
