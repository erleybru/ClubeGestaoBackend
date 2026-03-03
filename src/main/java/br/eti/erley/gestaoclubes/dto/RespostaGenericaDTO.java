package br.eti.erley.gestaoclubes.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RespostaGenericaDTO {

    private String message;

    public static RespostaGenericaDTO of(String message) {
        return RespostaGenericaDTO.builder()
                .message(message)
                .build();
    }
}
