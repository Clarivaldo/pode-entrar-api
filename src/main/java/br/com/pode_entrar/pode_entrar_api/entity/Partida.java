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
// Nome da tabela.
@Table(name = "partidas")
// Lombok.
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Partida {

    // Chave primária.
    @Id
    // ID gerado automaticamente.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relacionamento de Muitos para Um (Várias partidas para um usuário).
    @ManyToOne(fetch = FetchType.LAZY)
    // Nome da coluna da chave estrangeira.
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Coluna pontuação total.
    @Builder.Default // Garante o 0 se não informado.
    @Column(name = "pontuacao_total", nullable = false)
    private Integer pontuacaoTotal = 0;

    // Coluna nível.
    @Builder.Default // Garante o 1 se não informado.
    @Column(nullable = false)
    private Integer nivel = 1;

    // Coluna acertos.
    @Builder.Default // Garante o 0 se não informado.
    @Column(nullable = false)
    private Integer acertos = 0;

    // Coluna erros.
    @Builder.Default // Garante o 0 se não informado.
    @Column(nullable = false)
    private Integer erros = 0;

    // Coluna fase chegada.
    @Builder.Default // Garante o 1 se não informado.
    @Column(name = "fase_chegada", nullable = false)
    private Integer faseChegada = 1;

    // Coluna tempo.
    @Builder.Default // Garante o 0 se não informado.
    @Column(nullable = false)
    private Integer tempo = 0;

    // Coluna data e hora.
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;
}