// Define que este arquivo pertence à pasta security.
package br.com.pode_entrar.pode_entrar_api.security;

// Importa o repositório.
import br.com.pode_entrar.pode_entrar_api.repository.UsuarioRepository;
// Importa Lombok (para o construtor).
import lombok.RequiredArgsConstructor;
// Importa classes HTTP.
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
// Importa autenticação.
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
// Importa componente.
import org.springframework.stereotype.Component;
// Importa filtro.
import org.springframework.web.filter.OncePerRequestFilter;
// Importa IO.
import java.io.IOException;

// Marca como componente.
@Component
// Gera construtor com as dependências.
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // Dependências finais.
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    // Roda em todas as requisições.
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // Pega o token.
        String token = recuperarToken(request);

        // Se existir token.
        if (token != null) {
            // Valida e pega o e-mail.
            String email = jwtService.validarToken(token);

            // Se o e-mail for válido.
            if (email != null) {
                // Busca o usuário; se não existir mais (foi deletado), não autentica.
                usuarioRepository.findByEmail(email).ifPresent(usuario -> {
                    var auth = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                });
            }
        }
        // Continua a requisição.
        filterChain.doFilter(request, response);
    }

    // Método auxiliar para pegar o token do cabeçalho.
    private String recuperarToken(HttpServletRequest request) {
        // Pega o cabeçalho.
        String authHeader = request.getHeader("Authorization");
        // Se começar com "Bearer ".
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // Retorna só o token.
            return authHeader.replace("Bearer ", "");
        }
        // Se não tiver, retorna nulo.
        return null;
    }
}