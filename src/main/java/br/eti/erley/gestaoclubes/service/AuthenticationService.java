package br.eti.erley.gestaoclubes.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import br.eti.erley.gestaoclubes.dto.LoginRequestDTO;
import br.eti.erley.gestaoclubes.dto.LoginResponseDTO;
import br.eti.erley.gestaoclubes.entity.Usuario;
import br.eti.erley.gestaoclubes.security.CustomUserDetailsService;
import br.eti.erley.gestaoclubes.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    public LoginResponseDTO authenticate(LoginRequestDTO request) {
        log.info("Tentativa de login para usuário: {}", request.getUsername());
        
        // Autentica o usuário
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // Busca usuário e detalhes
        Usuario usuario = userDetailsService.loadUsuarioByUsername(request.getUsername());
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());

        // Gera token JWT
        String jwtToken = jwtService.generateToken(userDetails, usuario.getPerfil().name());

        log.info("Login bem-sucedido para usuário: {}", request.getUsername());

        return LoginResponseDTO.builder()
                .token(jwtToken)
                .type("Bearer")
                .expiresIn(jwtService.getExpirationTime())
                .username(usuario.getUsername())
                .perfil(usuario.getPerfil().name())
                .build();
    }
}
