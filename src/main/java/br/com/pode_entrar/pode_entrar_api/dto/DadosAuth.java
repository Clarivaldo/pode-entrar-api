// Define o pacote.
package br.com.pode_entrar.pode_entrar_api.dto;

// Importa validações.
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Classe para agrupar os DTOs.
public class DadosAuth {
    // Dados do cadastro.
    public record RegistroDTO(@NotBlank String nome, @Email String email, @NotBlank String senha) {}
    
    // Dados do login (exige o código 2FA).
    public record LoginDTO(@Email String email, @NotBlank String senha, @NotBlank String codigo) {}
    
    // Dados da partida.
    public record PartidaDTO(Integer pontuacaoTotal, Integer acertos, Integer erros, Integer faseChegada, Integer tempo) {}
    
    // Resposta com o token.
    public record TokenResponse(String token) {}

    // Dados para atualização de perfil 
    public record AtualizarUsuarioDTO(String nome, String senha) {}
}