// Define que este arquivo pertence à pasta security.
package br.com.pode_entrar.pode_entrar_api.security;

// Importa a entidade.
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
// Importa bibliotecas JWT.
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
// Importa leitura de propriedades.
import org.springframework.beans.factory.annotation.Value;
// Importa anotação de serviço.
import org.springframework.stereotype.Service;
// Importa chave criptográfica.
import javax.crypto.SecretKey;
// Importa data.
import java.util.Date;

// Marca como serviço.
@Service
public class JwtService {

    // Lê a chave do application.properties.
    @Value("${api.security.token.secret}")
    private String secret;

    // Gera o token.
    public String gerarToken(Usuario usuario) {
        // Cria a chave.
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
        // Constrói o token.
        return Jwts.builder()
                // Define o e-mail.
                .subject(usuario.getEmail())
                // Define a permissão.
                .claim("papel", usuario.getPapel().name())
                // Expira em 15 min.
                .expiration(new Date(System.currentTimeMillis() + 900000))
                // Assina.
                .signWith(key)
                // Gera.
                .compact();
    }

    // Valida o token.
    public String validarToken(String token) {
        try {
            // Recria a chave.
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
            // Valida e extrai o e-mail.
            return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
        } catch (JwtException e) {
            // Se inválido, retorna nulo.
            return null;
        }
    }
}