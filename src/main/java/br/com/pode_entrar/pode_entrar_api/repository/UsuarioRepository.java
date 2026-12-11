// Define o pacote.
package br.com.pode_entrar.pode_entrar_api.repository;

// Importa a entidade.
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
// Importa o JPA.
import org.springframework.data.jpa.repository.JpaRepository;
// Importa Optional.
import java.util.Optional;

// Interface que herda os métodos de banco.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Busca um usuário pelo email.
    Optional<Usuario> findByEmail(String email);
    // Verifica se o email existe.
    boolean existsByEmail(String email);
}