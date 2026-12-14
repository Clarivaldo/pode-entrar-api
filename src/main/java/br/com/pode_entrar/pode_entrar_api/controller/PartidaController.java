package br.com.pode_entrar.pode_entrar_api.controller;

import br.com.pode_entrar.pode_entrar_api.dto.DadosAuth.PartidaDTO;
import br.com.pode_entrar.pode_entrar_api.dto.RankingDTO;
import br.com.pode_entrar.pode_entrar_api.entity.Partida;
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
import br.com.pode_entrar.pode_entrar_api.repository.PartidaRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/partidas")
@Tag(name = "Partidas", description = "Gerenciamento de partidas e ranking")
@RequiredArgsConstructor
public class PartidaController {

    private final PartidaRepository partidaRepository;

    // POST - Criar nova partida
    @PostMapping
    public ResponseEntity<String> salvarPartida(@RequestBody PartidaDTO dto, @AuthenticationPrincipal Usuario usuario) {
        // Calcula o nível com base na pontuação (a cada 100 pontos sobe 1)
        int nivel = 1 + (dto.pontuacaoTotal() / 100);

        Partida p = Partida.builder()
                .usuario(usuario)
                .pontuacaoTotal(dto.pontuacaoTotal())
                .nivel(nivel) // Preenche o campo existente; sem isso o @Builder.Default deixa 1
                .acertos(dto.acertos())
                .erros(dto.erros())
                .faseChegada(dto.faseChegada())
                .tempo(dto.tempo())
                .dataHora(LocalDateTime.now())
                .build();
        partidaRepository.save(p);
        return ResponseEntity.status(201).body("Partida registrada com sucesso!");
    }

    // GET - Ranking público
    @GetMapping("/ranking")
    public ResponseEntity<List<RankingDTO>> obterRanking() {
        List<RankingDTO> ranking = partidaRepository.findTop10ByOrderByPontuacaoTotalDescTempoAsc()
                .stream()
                .map(p -> new RankingDTO(
                        p.getUsuario().getNome(),
                        p.getPontuacaoTotal(),
                        p.getNivel(),
                        p.getTempo(),
                        p.getDataHora()))
                .toList();
        return ResponseEntity.ok(ranking);
    }

    // PUT - Atualizar partida (apenas ADMIN)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> atualizarPartida(@PathVariable Long id, @RequestBody PartidaDTO dto) {
        Partida partida = partidaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Partida não encontrada"));

        partida.setPontuacaoTotal(dto.pontuacaoTotal());
        partida.setNivel(1 + (dto.pontuacaoTotal() / 100)); // recalcula o nível ao atualizar
        partida.setAcertos(dto.acertos());
        partida.setErros(dto.erros());
        partida.setFaseChegada(dto.faseChegada());
        partida.setTempo(dto.tempo());

        partidaRepository.save(partida);
        return ResponseEntity.ok("Partida atualizada com sucesso!");
    }
}