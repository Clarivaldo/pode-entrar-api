// Define que este arquivo pertence à pasta config.
package br.com.pode_entrar.pode_entrar_api.config;

// Importa o filtro JWT.
import br.com.pode_entrar.pode_entrar_api.security.JwtAuthenticationFilter;
// Importa Lombok.
import lombok.RequiredArgsConstructor;
// Importa configurações do Spring.
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// Importa HTTP.
import org.springframework.http.HttpMethod;
// Importa autenticação.
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
// Habilita @PreAuthorize nos controllers (ESSENCIAL para o RBAC funcionar)
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
// Importa BCrypt.
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
// Importa filtros e configurações adicionais.
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
// Importa CORS.
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
// Importa Arrays.
import java.util.Arrays;

// Diz que é configuração.
@Configuration
// Habilita segurança web.
@EnableWebSecurity
// Ativa @PreAuthorize nos controllers (AdminController etc.)
@EnableMethodSecurity
// Injeção via construtor.
@RequiredArgsConstructor
public class SecurityConfig {

    // Campo final.
    private final JwtAuthenticationFilter jwtFilter;

    // Configura a segurança.
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                // Ativa CORS.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // Desabilita CSRF.
                .csrf(AbstractHttpConfigurer::disable)
                // Desabilita a tela de login padrão (não usamos em API REST).
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                // Sem sessão (Stateless).
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Regras de rotas (a ordem importa: mais específicas primeiro).
                .authorizeHttpRequests(auth -> auth
                        // Swagger/documentação: público.
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/webjars/**"
                        ).permitAll()

                        // Rotas públicas de autenticação.
                        .requestMatchers(
                                "/auth/registrar",
                                "/auth/login",
                                "/auth/solicitar-codigo"
                        ).permitAll()

                        // Ranking: consulta pública.
                        .requestMatchers(HttpMethod.GET, "/partidas/ranking").permitAll()

                        // Área administrativa: SOMENTE ADMIN (RBAC na camada de rota).
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Rotas de jogo e perfil: JOGADOR ou ADMIN autenticados.
                        .requestMatchers("/partidas/**", "/auth/perfil").hasAnyRole("JOGADOR", "ADMIN")

                        // Qualquer outra rota exige apenas autenticação.
                        .anyRequest().authenticated()
                )
                // Adiciona o filtro JWT.
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    // Configura o CORS.
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // Libera as portas do frontend.
        config.setAllowedOrigins(Arrays.asList("http://localhost:5500", "http://127.0.0.1:5500", "http://localhost:3000"));
        // Libera os métodos.
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));
        // Libera os cabeçalhos.
        config.setAllowedHeaders(Arrays.asList("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    // Define BCrypt.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Gerenciador de autenticação.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}