package br.com.pode_entrar.pode_entrar_api.service;

import br.com.pode_entrar.pode_entrar_api.dto.DadosAuth.LoginDTO;
import br.com.pode_entrar.pode_entrar_api.dto.DadosAuth.RegistroDTO;
import br.com.pode_entrar.pode_entrar_api.entity.Papel;
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
import br.com.pode_entrar.pode_entrar_api.entity.Verificacao;
import br.com.pode_entrar.pode_entrar_api.repository.UsuarioRepository;
import br.com.pode_entrar.pode_entrar_api.repository.VerificacaoRepository;
import br.com.pode_entrar.pode_entrar_api.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private VerificacaoRepository verificacaoRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private EmailService emailService;

    @InjectMocks private AuthService authService;

    // TESTES DE REGISTRO
    @Test
    void deveLancarErroQuandoEmailJaExiste() {
        RegistroDTO dto = new RegistroDTO("João", "joao@email.com", "senha123");
        when(usuarioRepository.existsByEmail(dto.email())).thenReturn(true);
        assertThrows(RuntimeException.class, () -> authService.registrar(dto));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void deveSalvarUsuarioComSenhaCriptografada() {
        RegistroDTO dto = new RegistroDTO("Maria", "maria@email.com", "senha123");
        when(usuarioRepository.existsByEmail(dto.email())).thenReturn(false);
        when(passwordEncoder.encode(dto.senha())).thenReturn("hash_da_senha");
        authService.registrar(dto);
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
        verify(emailService, times(1)).enviarCodigo(dto.email());
    }

    // TESTES DE LOGIN
    @Test
    void deveLancarErroQuandoUsuarioNaoExisteNoLogin() {
        LoginDTO dto = new LoginDTO("naoexiste@email.com", "senha123", "A3B9K");
        when(usuarioRepository.findByEmail(dto.email())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> authService.login(dto));
    }

    @Test
    void deveLancarErroQuandoSenhaIncorreta() {
        LoginDTO dto = new LoginDTO("joao@email.com", "senha_errada", "A3B9K");
        Usuario user = Usuario.builder().senha("hash_salvo").build();
        when(usuarioRepository.findByEmail(dto.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(dto.senha(), user.getSenha())).thenReturn(false);
        assertThrows(RuntimeException.class, () -> authService.login(dto));
    }

    @Test
    void deveLancarErroQuandoCodigo2FAIncorreto() {
        LoginDTO dto = new LoginDTO("joao@email.com", "senha123", "WRONG");
        Usuario user = Usuario.builder().senha("hash_salvo").build();
        Verificacao v = new Verificacao();
        v.setCodigo("A3B9K");
        v.setDataExpiracao(LocalDateTime.now().plusMinutes(5));
        
        when(usuarioRepository.findByEmail(dto.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(dto.senha(), user.getSenha())).thenReturn(true);
        when(verificacaoRepository.findFirstByEmailAndUltilizadoFalseOrderByDataCriacaoDesc(dto.email())).thenReturn(Optional.of(v));

        assertThrows(RuntimeException.class, () -> authService.login(dto));
    }

    @Test
    void deveFazerLoginComSucessoERetornarToken() {
        LoginDTO dto = new LoginDTO("joao@email.com", "senha123", "A3B9K");
        Usuario user = Usuario.builder().senha("hash_salvo").papel(Papel.JOGADOR).build();
        Verificacao v = new Verificacao();
        v.setCodigo("A3B9K");
        v.setDataExpiracao(LocalDateTime.now().plusMinutes(5));
        
        when(usuarioRepository.findByEmail(dto.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(dto.senha(), user.getSenha())).thenReturn(true);
        when(verificacaoRepository.findFirstByEmailAndUltilizadoFalseOrderByDataCriacaoDesc(dto.email())).thenReturn(Optional.of(v));
        when(jwtService.gerarToken(user)).thenReturn("token_jwt_falso");

        String token = authService.login(dto);
        assertEquals("token_jwt_falso", token);
        assertTrue(v.isUltilizado()); 
    }
}