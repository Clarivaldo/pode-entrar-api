// Define o pacote.
package br.com.pode_entrar.pode_entrar_api.dto;

// Importa data e hora.
import java.time.LocalDateTime;

// DTO para formatar a saída do ranking (evita expor a entidade).
public record RankingDTO(String nomeJogador, Integer pontuacaoTotal, Integer nivel, Integer tempo, LocalDateTime dataHora) {}