package br.com.pode_entrar.pode_entrar_api.controller;

import br.com.pode_entrar.pode_entrar_api.dto.DadosAuth.PartidaDTO;
import br.com.pode_entrar.pode_entrar_api.dto.RankingDTO;
import br.com.pode_entrar.pode_entrar_api.entity.Partida;
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
import br.com.pode_entrar.pode_entrar_api.repository.PartidaRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
        Partida p = Partida.builder()
                .usuario(usuario) // Relacionamento: pega o usuário logado do Token JWT
                .pontuacaoTotal(dto.pontuacaoTotal())
                .acertos(dto.acertos())
                .erros(dto.erros())
                .faseChegada(dto.faseChegada())
                .tempo(dto.tempo())
                .dataHora(LocalDateTime.now())
                .build();
        partidaRepository.save(p);
        return ResponseEntity.status(201).body("Partida registrada com sucesso!"); // 201 Created
    }

    // GET - Ranking
    @GetMapping("/ranking")
    public ResponseEntity<List<RankingDTO>> obterRanking() {
        List<RankingDTO> ranking = partidaRepository.findTop10ByOrderByPontuacaoTotalDescTempoAsc()
                .stream()
                .map(p -> new RankingDTO(p.getUsuario().getNome(), p.getPontuacaoTotal(), p.getNivel(), p.getTempo(), p.getDataHora()))
                .toList();
        return ResponseEntity.ok(ranking); // 200 OK
    }

    // PUT - Atualizar partida (ADICIONADO PARA ATENDER O REQUISITO DO PDF)
    @PutMapping("/{id}")
    public ResponseEntity<String> atualizarPartida(@PathVariable Long id, @RequestBody PartidaDTO dto, @AuthenticationPrincipal Usuario usuario) {
        // Busca a partida ou retorna 404 Not Found
        Partida partida = partidaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Partida não encontrada"));

        // Regra de segurança: O jogador só pode atualizar a própria partida
        if (!partida.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(403).body("Acesso negado: Você não é o dono desta partida.");
        }

        // Atualiza os dados
        partida.setPontuacaoTotal(dto.pontuacaoTotal());
        partida.setAcertos(dto.acertos());
        partida.setErros(dto.erros());
        partida.setFaseChegada(dto.faseChegada());
        partida.setTempo(dto.tempo());
        
        partidaRepository.save(partida);
        return ResponseEntity.ok("Partida atualizada com sucesso!"); // 200 OK
    }
}