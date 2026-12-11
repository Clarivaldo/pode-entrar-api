// Define que este arquivo pertence à pasta service.
package br.com.pode_entrar.pode_entrar_api.service;

// Importa DTOs.
import br.com.pode_entrar.pode_entrar_api.dto.DadosAuth.LoginDTO;
import br.com.pode_entrar.pode_entrar_api.dto.DadosAuth.RegistroDTO;
// Importa entidades.
import br.com.pode_entrar.pode_entrar_api.entity.Papel;
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
import br.com.pode_entrar.pode_entrar_api.entity.Verificacao;
// Importa repositórios.
import br.com.pode_entrar.pode_entrar_api.repository.UsuarioRepository;
import br.com.pode_entrar.pode_entrar_api.repository.VerificacaoRepository;
// Importa o serviço de JWT (que está na pasta security).
import br.com.pode_entrar.pode_entrar_api.security.JwtService;
// Importa Lombok.
import lombok.RequiredArgsConstructor;
// Importa BCrypt.
import org.springframework.security.crypto.password.PasswordEncoder;
// Importa serviço.
import org.springframework.stereotype.Service;
// Importa data/hora.
import java.time.LocalDateTime;

// Marca como serviço.
@Service
// Injeção via construtor.
@RequiredArgsConstructor
public class AuthService {

    // Dependências finais.
    private final UsuarioRepository usuarioRepository;
    private final VerificacaoRepository verificacaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    // Regra de cadastro.
    public void registrar(RegistroDTO dto) {
        // Verifica se o e-mail já existe.
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new RuntimeException("Email já cadastrado");
        }

        // Cria o usuário.
        Usuario user = Usuario.builder()
                .nome(dto.nome())
                .email(dto.email())
                // Criptografa a senha.
                .senha(passwordEncoder.encode(dto.senha()))
                .papel(Papel.JOGADOR)
                .dataCadastro(LocalDateTime.now())
                .build();
        
        // Salva.
        usuarioRepository.save(user);

        // Envia o código.
        emailService.enviarCodigo(user.getEmail());
    }

    // Regra de login.
    public String login(LoginDTO dto) {
        // Busca o usuário.
        Usuario user = usuarioRepository.findByEmail(dto.email())
                .orElseThrow(() -> new RuntimeException("Credenciais inválidas"));

        // Compara as senhas.
        if (!passwordEncoder.matches(dto.senha(), user.getSenha())) {
            throw new RuntimeException("Credenciais inválidas");
        }

        // Busca o código pendente.
        Verificacao v = verificacaoRepository.findFirstByEmailAndUltilizadoFalseOrderByDataCriacaoDesc(dto.email())
                .orElseThrow(() -> new RuntimeException("Nenhum código pendente para este email"));

        // Verifica se o código expirou ou está errado.
        if (v.isExpirado() || !v.getCodigo().equals(dto.codigo())) {
            throw new RuntimeException("Código inválido ou expirado");
        }

        // Marca como usado.
        v.setUltilizado(true);
        verificacaoRepository.save(v);

        // Retorna o token.
        return jwtService.gerarToken(user);
    }
}