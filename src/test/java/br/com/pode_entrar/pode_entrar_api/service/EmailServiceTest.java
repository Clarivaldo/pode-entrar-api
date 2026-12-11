package br.com.pode_entrar.pode_entrar_api.service;

import br.com.pode_entrar.pode_entrar_api.repository.VerificacaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock private JavaMailSender mailSender;
    @Mock private VerificacaoRepository verificacaoRepository;

    @InjectMocks private EmailService emailService;

    @Test
    void deveGerarSalvarEEnviarEmailSemErros() {
        assertDoesNotThrow(() -> emailService.enviarCodigo("teste@email.com"));
        verify(verificacaoRepository, times(1)).save(any());
    }
}