// Define o pacote.
package br.com.pode_entrar.pode_entrar_api.entity;

// Importa anotações do banco.
import jakarta.persistence.*;
// Importa o Lombok.
import lombok.*;
// Importa data e hora.
import java.time.LocalDateTime;

// Diz que a classe é uma tabela.
@Entity
// Nome da tabela no banco.
@Table(name = "verificacao")
// Lombok gerando os métodos.
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Verificacao {

    // Chave primária.
    @Id
    // ID gerado automaticamente.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Coluna código (5 caracteres).
    @Column(nullable = false, length = 5)
    private String codigo;

    // Coluna email.
    @Column(nullable = false, length = 200)
    private String email;

    // Coluna data de criação.
    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    // Coluna data de expiração.
    @Column(name = "data_expiracao", nullable = false)
    private LocalDateTime dataExpiracao;

    // Coluna "ultilizado" (exatamente como está no seu banco).
    @Builder.Default // Garante o valor falso se não informado.
    @Column(name = "ultilizado", nullable = false)
    private boolean ultilizado = false;

    // Método auxiliar para checar se o código expirou.
    public boolean isExpirado() {
        // Compara a hora atual com a hora de expiração.
        return LocalDateTime.now().isAfter(dataExpiracao);
    }
}