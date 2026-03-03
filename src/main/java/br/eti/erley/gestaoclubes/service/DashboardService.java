package br.eti.erley.gestaoclubes.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.eti.erley.gestaoclubes.dto.ConfiguracaoMensalResponseDTO;
import br.eti.erley.gestaoclubes.dto.DashboardResponseDTO;
import br.eti.erley.gestaoclubes.repository.AssociadoRepository;
import br.eti.erley.gestaoclubes.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final ConfiguracaoMensalService configuracaoMensalService;
    private final UsuarioRepository usuarioRepository;
    private final AssociadoRepository associadoRepository;

    @Transactional(readOnly = true)
    public DashboardResponseDTO getDashboard() {
        log.info("Buscando dados do dashboard consolidados");

        // Buscar configuração mensal atual
        ConfiguracaoMensalResponseDTO configuracaoMensal = configuracaoMensalService.findCurrent();

        // Contar usuários ativos
        long quantidadeUsuariosAtivos = usuarioRepository.countByAtivoTrue();

        // Contar associados ativos
        long quantidadeAssociadosAtivos = associadoRepository.countByIsAtivoTrue();

        log.info("Dashboard consolidado: {} usuários ativos, {} associados ativos",
                quantidadeUsuariosAtivos, quantidadeAssociadosAtivos);

        return DashboardResponseDTO.builder()
                .configuracaoMensal(configuracaoMensal)
                .quantidadeUsuariosAtivos(quantidadeUsuariosAtivos)
                .quantidadeAssociadosAtivos(quantidadeAssociadosAtivos)
                .build();
    }
}
