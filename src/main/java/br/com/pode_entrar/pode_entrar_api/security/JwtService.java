package br.com.pode_entrar.pode_entrar_api.security;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    // Chave secreta lida do application.properties
    @Value("${api.security.token.secret}")
    private String secret;

    // Gera o token JWT sem data de expiracao
    public String gerarToken(Usuario usuario) {
        // Cria a chave criptografica a partir do segredo
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());

        // Constroi e assina o token
        return Jwts.builder()
                .subject(usuario.getEmail()) // Identificador do usuario (e-mail)
                .claim("papel", usuario.getPapel().name()) // Papel do usuario (JOGADOR ou ADMIN)
                .signWith(key) // Assinatura HMAC-SHA256
                .compact(); // Serializa em String
    }

    // Valida a assinatura e retorna o e-mail contido no token, ou null se invalido
    public String validarToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (JwtException e) {
            return null;
        }
    }
}   