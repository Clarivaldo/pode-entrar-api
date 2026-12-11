package br.com.pode_entrar.pode_entrar_api.controller;

import br.com.pode_entrar.pode_entrar_api.entity.Partida;
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
import br.com.pode_entrar.pode_entrar_api.repository.PartidaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartidaControllerTest {

    @Mock
    private PartidaRepository partidaRepository;

    @InjectMocks
    private PartidaController partidaController;

    @Test
    void deveRetornarListaDeRanking() {
        Usuario user = Usuario.builder().nome("Clarivaldo").build();
        Partida partida = Partida.builder().usuario(user).pontuacaoTotal(100).build();
        
        when(partidaRepository.findTop10ByOrderByPontuacaoTotalDescTempoAsc()).thenReturn(List.of(partida));

        ResponseEntity<?> response = partidaController.obterRanking();
        
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }
}