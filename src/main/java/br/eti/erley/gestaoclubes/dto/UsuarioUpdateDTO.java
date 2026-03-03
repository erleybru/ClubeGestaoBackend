package br.eti.erley.gestaoclubes.dto;

import br.eti.erley.gestaoclubes.entity.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioUpdateDTO {

    @Size(min = 6, message = "Password deve ter no mínimo 6 caracteres")
    private String password;

    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    private String nome;

    @Email(message = "Email deve ser válido")
    @Size(max = 100, message = "Email deve ter no máximo 100 caracteres")
    private String email;

    private Perfil perfil;

    private Boolean ativo;
}
