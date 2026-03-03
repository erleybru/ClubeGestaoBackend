package br.eti.erley.gestaoclubes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.eti.erley.gestaoclubes.entity.Banco;

@Repository
public interface BancoRepository extends JpaRepository<Banco, Long> {

}
