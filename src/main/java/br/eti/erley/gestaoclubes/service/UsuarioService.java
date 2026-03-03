package br.eti.erley.gestaoclubes.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.eti.erley.gestaoclubes.dto.UsuarioRequestDTO;
import br.eti.erley.gestaoclubes.dto.UsuarioResponseDTO;
import br.eti.erley.gestaoclubes.dto.UsuarioUpdateDTO;
import br.eti.erley.gestaoclubes.entity.Usuario;
import br.eti.erley.gestaoclubes.exception.DuplicateResourceException;
import br.eti.erley.gestaoclubes.exception.ResourceNotFoundException;
import br.eti.erley.gestaoclubes.exception.SenhaAtualInvalidaException;
import br.eti.erley.gestaoclubes.exception.SenhaFracaException;
import br.eti.erley.gestaoclubes.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponseDTO create(UsuarioRequestDTO dto) {
        log.info("Criando novo usuário: {}", dto.getUsername());

        // Valida duplicação de username
        if (usuarioRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException("Username já está em uso: " + dto.getUsername());
        }

        // Valida duplicação de email
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email já está em uso: " + dto.getEmail());
        }

        Usuario usuario = Usuario.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .nome(dto.getNome())
                .email(dto.getEmail())
                .perfil(dto.getPerfil())
                .ativo(Boolean.TRUE.equals(dto.getAtivo()) || dto.getAtivo() == null)
                .build();

        usuario = usuarioRepository.save(usuario);
        log.info("Usuário criado com sucesso: {}", usuario.getId());

        return mapToResponseDTO(usuario);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> findAll() {
        log.info("Listando todos os usuários");
        return usuarioRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO findById(Long id) {
        log.info("Buscando usuário por ID: {}", id);
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));
        return mapToResponseDTO(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO findByUsername(String username) {
        log.info("Buscando usuário por username: {}", username);
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + username));
        return mapToResponseDTO(usuario);
    }

    @Transactional
    public UsuarioResponseDTO update(Long id, UsuarioUpdateDTO dto) {
        log.info("Atualizando usuário ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));

        // Atualiza senha se fornecida
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        // Atualiza nome se fornecido
        if (dto.getNome() != null && !dto.getNome().isBlank()) {
            usuario.setNome(dto.getNome());
        }

        // Atualiza email se fornecido
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            // Valida se email já está em uso por outro usuário
            if (usuarioRepository.existsByEmail(dto.getEmail()) && 
                !usuario.getEmail().equals(dto.getEmail())) {
                throw new DuplicateResourceException("Email já está em uso: " + dto.getEmail());
            }
            usuario.setEmail(dto.getEmail());
        }

        // Atualiza perfil se fornecido
        if (dto.getPerfil() != null) {
            usuario.setPerfil(dto.getPerfil());
        }

        // Atualiza status ativo se fornecido
        if (dto.getAtivo() != null) {
            usuario.setAtivo(dto.getAtivo());
        }

        usuario = usuarioRepository.save(usuario);
        log.info("Usuário atualizado com sucesso: {}", id);

        return mapToResponseDTO(usuario);
    }

    @Transactional
    public void delete(Long id) {
        log.info("Removendo usuário ID: {}", id);

        if (!usuarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuário não encontrado com ID: " + id);
        }

        usuarioRepository.deleteById(id);
        log.info("Usuário removido com sucesso: {}", id);
    }

    @Transactional
    public void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha, String confirmacaoNovaSenha) {
        log.info("Alterando senha do usuário ID: {}", usuarioId);

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + usuarioId));

        // Valida senha atual
        if (!passwordEncoder.matches(senhaAtual, usuario.getPassword())) {
            throw new SenhaAtualInvalidaException("Senha atual está incorreta");
        }

        // Valida se nova senha é diferente da atual
        if (passwordEncoder.matches(novaSenha, usuario.getPassword())) {
            throw new SenhaFracaException("Nova senha deve ser diferente da senha atual");
        }

        // Valida confirmação
        if (!novaSenha.equals(confirmacaoNovaSenha)) {
            throw new SenhaFracaException("As senhas não conferem");
        }

        // Valida política de senha
        validarPoliticaSenha(novaSenha);

        usuario.setPassword(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
        log.info("Senha alterada com sucesso para usuário ID: {}", usuarioId);
    }

    @Transactional
    public void redefinirSenhaComToken(Usuario usuario, String novaSenha, String confirmacaoNovaSenha) {
        log.info("Redefinindo senha do usuário: {}", usuario.getUsername());

        // Valida confirmação
        if (!novaSenha.equals(confirmacaoNovaSenha)) {
            throw new SenhaFracaException("As senhas não conferem");
        }

        // Valida política de senha
        validarPoliticaSenha(novaSenha);

        usuario.setPassword(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
        log.info("Senha redefinida com sucesso para usuário: {}", usuario.getUsername());
    }

    private void validarPoliticaSenha(String senha) {
        // Validação: mínimo 8 caracteres, uma maiúscula, um número e um caractere especial
        if (senha.length() < 8) {
            throw new SenhaFracaException("Senha deve ter no mínimo 8 caracteres");
        }

        if (!senha.matches(".*[A-Z].*")) {
            throw new SenhaFracaException("Senha deve conter pelo menos uma letra maiúscula");
        }

        if (!senha.matches(".*[0-9].*")) {
            throw new SenhaFracaException("Senha deve conter pelo menos um número");
        }

        if (!senha.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            throw new SenhaFracaException("Senha deve conter pelo menos um caractere especial (!@#$%^&*)");
        }
    }

    private UsuarioResponseDTO mapToResponseDTO(Usuario usuario) {
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .username(usuario.getUsername())
                .nome(usuario.getNome())
                .email(usuario.getEmail())
                .perfil(usuario.getPerfil())
                .ativo(usuario.getAtivo())
                .createdAt(usuario.getCreatedAt())
                .updatedAt(usuario.getUpdatedAt())
                .build();
    }
}
