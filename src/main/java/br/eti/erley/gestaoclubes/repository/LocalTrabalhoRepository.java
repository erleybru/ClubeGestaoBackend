package br.eti.erley.gestaoclubes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.eti.erley.gestaoclubes.entity.LocalTrabalho;

@Repository
public interface LocalTrabalhoRepository extends JpaRepository<LocalTrabalho, Long> {

}
