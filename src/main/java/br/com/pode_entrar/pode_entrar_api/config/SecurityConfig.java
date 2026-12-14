// Define que este arquivo pertence à pasta config.
package br.com.pode_entrar.pode_entrar_api.config;

// Importa o filtro JWT.
import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import br.com.pode_entrar.pode_entrar_api.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;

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

                        // Frontend estático (jogo servido pelo Spring Boot): público.
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/assets/**",
                                "/favicon.ico"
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
        // Libera as portas do frontend (5500/3000 para Live Server, 8080 para quando o próprio Spring Boot serve o HTML).
        config.setAllowedOrigins(Arrays.asList(
                "http://localhost:5500",
                "http://127.0.0.1:5500",
                "http://localhost:3000",
                "http://localhost:8080"
        ));
        // Libera os métodos (OPTIONS para pré-flight de CORS).
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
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