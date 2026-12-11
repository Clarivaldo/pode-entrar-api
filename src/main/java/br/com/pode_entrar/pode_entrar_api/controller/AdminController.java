// Define que este arquivo pertence à pasta controller.
package br.com.pode_entrar.pode_entrar_api.controller;

// Importa repositório.
import br.com.pode_entrar.pode_entrar_api.repository.UsuarioRepository;
// Importa Swagger.
import io.swagger.v3.oas.annotations.tags.Tag;
// Importa Lombok.
import lombok.RequiredArgsConstructor;
// Importa HTTP.
import org.springframework.http.ResponseEntity;
// Importa permissão.
import org.springframework.security.access.prepost.PreAuthorize;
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
    public ResponseEntity<Void> deletarUsuario(@PathVariable Long id) {
        if (!usuarioRepository.existsById(id)) return ResponseEntity.notFound().build();
        usuarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}