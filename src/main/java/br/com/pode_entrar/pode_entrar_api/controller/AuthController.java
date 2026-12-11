// Define que este arquivo pertence à pasta controller.
package br.com.pode_entrar.pode_entrar_api.controller;

// Importa DTOs.
import br.com.pode_entrar.pode_entrar_api.dto.DadosAuth.*;
// Importa serviços.
import br.com.pode_entrar.pode_entrar_api.service.AuthService;
import br.com.pode_entrar.pode_entrar_api.service.EmailService;
// Importa a entidade Usuário.
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
// Importa o repositório.
import br.com.pode_entrar.pode_entrar_api.repository.UsuarioRepository;
// Importa o BCrypt.
import org.springframework.security.crypto.password.PasswordEncoder;
// Importa a anotação de usuário logado.
import org.springframework.security.core.annotation.AuthenticationPrincipal;
// Importa Swagger.
import io.swagger.v3.oas.annotations.tags.Tag;
// Importa validação.
import jakarta.validation.Valid;
// Importa Lombok.
import lombok.RequiredArgsConstructor;
// Importa HTTP.
import org.springframework.http.ResponseEntity;
// Importa REST.
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// Controller REST.
@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação")
// Injeção via construtor.
@RequiredArgsConstructor
public class AuthController {

    // Dependências finais.
    private final AuthService authService;
    private final EmailService emailService;
    private final UsuarioRepository usuarioRepository; // Adicionado para o PUT
    private final PasswordEncoder passwordEncoder;     // Adicionado para o PUT

    // Rota de cadastro.
    @PostMapping("/registrar")
    public ResponseEntity<String> registrar(@RequestBody @Valid RegistroDTO dto) {
        authService.registrar(dto);
        return ResponseEntity.status(201).body("Usuário cadastrado. Verifique seu email.");
    }

    // Rota de reenvio.
    @PostMapping("/solicitar-codigo")
    public ResponseEntity<String> solicitarCodigo(@RequestParam String email) {
        emailService.enviarCodigo(email);
        return ResponseEntity.ok("Código enviado.");
    }

    // Rota de login.
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginDTO dto) {
        String token = authService.login(dto);
        return ResponseEntity.ok(new TokenResponse(token));
    }

    // Rota PUT para atualizar o perfil do usuário logado.
    @PutMapping("/perfil")
    public ResponseEntity<Map<String, String>> atualizarPerfil(@RequestBody AtualizarUsuarioDTO dto, @AuthenticationPrincipal Usuario usuarioLogado) {
        // Busca o usuário no banco de dados usando o ID que veio do Token JWT.
        Usuario usuario = usuarioRepository.findById(usuarioLogado.getId())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        // Se o nome foi enviado, atualiza.
        if (dto.nome() != null && !dto.nome().isBlank()) {
            usuario.setNome(dto.nome());
        }

        // Se a senha foi enviada, criptografa com BCrypt e atualiza.
        if (dto.senha() != null && !dto.senha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(dto.senha()));
        }

        // Salva as alterações no banco.
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Map.of("mensagem", "Perfil atualizado com sucesso!"));
    }
}