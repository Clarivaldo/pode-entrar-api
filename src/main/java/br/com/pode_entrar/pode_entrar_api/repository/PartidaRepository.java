// Define o pacote.
package br.com.pode_entrar.pode_entrar_api.repository;

// Importa a entidade.
import br.com.pode_entrar.pode_entrar_api.entity.Partida;
// Importa o JPA.
import org.springframework.data.jpa.repository.JpaRepository;
// Importa listas.
import java.util.List;

// Interface que herda os métodos de banco.
public interface PartidaRepository extends JpaRepository<Partida, Long> {
    // Busca as 10 melhores partidas. Ordena por maior pontuação (Desc) e menor tempo (Asc).
    List<Partida> findTop10ByOrderByPontuacaoTotalDescTempoAsc();
}