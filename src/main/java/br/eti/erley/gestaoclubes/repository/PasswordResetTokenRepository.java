package br.eti.erley.gestaoclubes.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.eti.erley.gestaoclubes.entity.PasswordResetToken;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);

    @Query("SELECT prt FROM PasswordResetToken prt WHERE prt.token = :token AND prt.utilizado = false")
    Optional<PasswordResetToken> findValidTokenByToken(@Param("token") String token);

    void deleteByUsuarioId(Long usuarioId);
}
