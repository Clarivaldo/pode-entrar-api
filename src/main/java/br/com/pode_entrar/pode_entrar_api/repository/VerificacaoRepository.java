// Define o pacote.
package br.com.pode_entrar.pode_entrar_api.repository;

// Importa a entidade.
import br.com.pode_entrar.pode_entrar_api.entity.Verificacao;
// Importa o JPA.
import org.springframework.data.jpa.repository.JpaRepository;
// Importa Optional.
import java.util.Optional;

// Interface que herda os métodos de banco.
public interface VerificacaoRepository extends JpaRepository<Verificacao, Long> {
    // Busca o código mais recente que não foi utilizado.
    Optional<Verificacao> findFirstByEmailAndUltilizadoFalseOrderByDataCriacaoDesc(String email);
}