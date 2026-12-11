package br.com.pode_entrar.pode_entrar_api.controller;

import br.com.pode_entrar.pode_entrar_api.dto.DadosAuth.*;
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
import br.com.pode_entrar.pode_entrar_api.repository.UsuarioRepository;
import br.com.pode_entrar.pode_entrar_api.service.AuthService;
import br.com.pode_entrar.pode_entrar_api.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock private AuthService authService;
    @Mock private EmailService emailService;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private AuthController authController;

    @Test
    void deveRetornar201AoCadastrar() {
        RegistroDTO dto = new RegistroDTO("Teste", "t@e.com", "123");
        doNothing().when(authService).registrar(dto);
        ResponseEntity<?> response = authController.registrar(dto);
        assertEquals(201, response.getStatusCode().value());
    }

    @Test
    void deveRetornar200AoLogar() {
        LoginDTO dto = new LoginDTO("t@e.com", "123", "A3B9K");
        when(authService.login(dto)).thenReturn("token_falso");
        ResponseEntity<TokenResponse> response = authController.login(dto);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("token_falso", response.getBody().token());
    }

    @Test
    void deveAtualizarPerfil() {
        AtualizarUsuarioDTO dto = new AtualizarUsuarioDTO("Novo Nome", "nova_senha");
        Usuario user = Usuario.builder().id(1L).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("nova_senha")).thenReturn("hash_novo");

        ResponseEntity<?> response = authController.atualizarPerfil(dto, user);
        
        assertEquals(200, response.getStatusCode().value());
        verify(usuarioRepository, times(1)).save(user);
    }
}