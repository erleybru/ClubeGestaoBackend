package br.eti.erley.gestaoclubes.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponseDTO {

    @JsonProperty("configuracaoMensal")
    private ConfiguracaoMensalResponseDTO configuracaoMensal;

    @JsonProperty("quantidadeUsuariosAtivos")
    private Long quantidadeUsuariosAtivos;

    @JsonProperty("quantidadeAssociadosAtivos")
    private Long quantidadeAssociadosAtivos;
}
