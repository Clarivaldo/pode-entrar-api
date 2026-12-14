// Define que este arquivo pertence à pasta controller.
package br.com.pode_entrar.pode_entrar_api.controller;

// Importa repositório.
import br.com.pode_entrar.pode_entrar_api.repository.UsuarioRepository;
// Importa a entidade Usuario.
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
// Importa Swagger.
import io.swagger.v3.oas.annotations.tags.Tag;
// Importa Lombok.
import lombok.RequiredArgsConstructor;
// Importa HTTP.
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
// Importa permissão.
import org.springframework.security.access.prepost.PreAuthorize;
// Importa usuário logado.
import org.springframework.security.core.annotation.AuthenticationPrincipal;
// Importa REST.
import org.springframework.web.bind.annotation.*;

// Controller REST.
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administração")
// Injeção via construtor.
@RequiredArgsConstructor
public class AdminController {

    // Dependência final.
    private final UsuarioRepository usuarioRepository;

    // Deletar usuário.
    @DeleteMapping("/usuarios/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletarUsuario(@PathVariable Long id,
                                               @AuthenticationPrincipal Usuario usuarioLogado) {
        // ADMIN não pode excluir a própria conta.
        if (usuarioLogado.getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        // Se não existir, retorna 404.
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // Exclui (o ON DELETE CASCADE remove as partidas).
        usuarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}