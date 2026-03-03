package br.eti.erley.gestaoclubes.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.eti.erley.gestaoclubes.entity.Perfil;
import br.eti.erley.gestaoclubes.entity.Usuario;
import br.eti.erley.gestaoclubes.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * DataInitializer - DESABILITADO
 * 
 * Os dados agora são carregados via import.sql
 * Este componente foi mantido para referência, em caso de necessidade de lógica
 * de inicialização mais complexa no futuro.
 */
// @Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            log.info("Inicializando banco de dados com usuários padrão...");

            // Criar usuário ADMINISTRADOR
            Usuario admin = Usuario.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .nome("Administrador do Sistema")
                    .email("admin@gestaoclubes.com")
                    .perfil(Perfil.ADMINISTRADOR)
                    .ativo(true)
                    .build();

            usuarioRepository.save(admin);
            log.info("Usuário ADMINISTRADOR criado: username=admin, password=admin123");

            // Criar usuário comum
            Usuario usuario = Usuario.builder()
                    .username("usuario")
                    .password(passwordEncoder.encode("user123"))
                    .nome("Usuário Comum")
                    .email("usuario@gestaoclubes.com")
                    .perfil(Perfil.USUARIO)
                    .ativo(true)
                    .build();

            usuarioRepository.save(usuario);
            log.info("Usuário USUARIO criado: username=usuario, password=user123");

            log.info("Banco de dados inicializado com sucesso!");
        }
    }
}
