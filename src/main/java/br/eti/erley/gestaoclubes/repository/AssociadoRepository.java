package br.eti.erley.gestaoclubes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.eti.erley.gestaoclubes.entity.Associado;

@Repository
public interface AssociadoRepository extends JpaRepository<Associado, Long> {

    long countByIsAtivoTrue();
}
