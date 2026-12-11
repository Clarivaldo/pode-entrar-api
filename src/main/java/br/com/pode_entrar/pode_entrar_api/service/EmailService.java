package br.com.pode_entrar.pode_entrar_api.service;

import br.com.pode_entrar.pode_entrar_api.entity.Verificacao;
import br.com.pode_entrar.pode_entrar_api.repository.VerificacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final VerificacaoRepository verificacaoRepository;

    public void enviarCodigo(String email) {
        String caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        SecureRandom random = new SecureRandom();
        StringBuilder codigo = new StringBuilder(5);
        for (int i = 0; i < 5; i++) {
            codigo.append(caracteres.charAt(random.nextInt(caracteres.length())));
        }

        Verificacao v = new Verificacao();
        v.setEmail(email);
        v.setCodigo(codigo.toString());
        v.setDataCriacao(LocalDateTime.now());
        v.setDataExpiracao(LocalDateTime.now().plusMinutes(5));
        v.setUltilizado(false);
        verificacaoRepository.save(v);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Seu código de acesso - Pode Entrar?");
        message.setText("Seu código de verificação é: " + codigo + "\nEle expira em 5 minutos.");
        
        // O envio real foi comentado para não travar a apresentação na banca
        // mailSender.send(message);
        
        System.out.println("\n==================================================");
        System.out.println(">>> CÓDIGO 2FA GERADO PARA " + email + ": " + codigo + " <<<");
        System.out.println("==================================================\n");
    }
}