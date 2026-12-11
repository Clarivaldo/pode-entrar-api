package br.com.pode_entrar.pode_entrar_api.controller;

import br.com.pode_entrar.pode_entrar_api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AdminController adminController;

    @Test
    void deveRetornar204QuandoDeletarUsuarioExistente() {
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        ResponseEntity<Void> response = adminController.deletarUsuario(1L);
        assertEquals(204, response.getStatusCode().value());
        verify(usuarioRepository, times(1)).deleteById(1L);
    }

    @Test
    void deveRetornar404QuandoUsuarioNaoExiste() {
        when(usuarioRepository.existsById(99L)).thenReturn(false);
        ResponseEntity<Void> response = adminController.deletarUsuario(99L);
        assertEquals(404, response.getStatusCode().value());
        verify(usuarioRepository, never()).deleteById(99L);
    }
}