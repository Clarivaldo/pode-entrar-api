// Define o pacote.
package br.com.pode_entrar.pode_entrar_api.entity;

// Importa anotações do banco de dados.
import jakarta.persistence.*;
// Importa o Lombok (para gerar getters e setters).
import lombok.*;
// Importa as classes de segurança.
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
// Importa data e hora.
import java.time.LocalDateTime;
// Importa listas.
import java.util.Collection;
import java.util.List;

// Diz que a classe é uma tabela.
@Entity
// Nome exato da tabela no banco.
@Table(name = "usuarios")
// Lombok gera os getters.
@Getter
// Lombok gera os setters.
@Setter
// Lombok gera construtor vazio.
@NoArgsConstructor
// Lombok gera construtor com todos os campos.
@AllArgsConstructor
// Lombok gera o padrão Builder.
@Builder
// Implementa a interface do Spring Security.
public class Usuario implements UserDetails {

    // Chave primária (ID).
    @Id
    // O banco gera o ID automaticamente.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Coluna nome, não pode ser nula.
    @Column(nullable = false, length = 200)
    private String nome;

    // Coluna email, não pode ser nula e deve ser única.
    @Column(nullable = false, unique = true, length = 200)
    private String email;

    // Coluna senha (guarda o hash BCrypt).
    @Column(nullable = false)
    private String senha;

    // Diz que o papel é um Enum (salvo como texto).
    @Enumerated(EnumType.STRING)
    // Coluna papel.
    @Column(nullable = false, length = 20)
    private Papel papel;

    // Coluna data_cadastro.
    @Column(name = "data_cadastro", nullable = false)
    private LocalDateTime dataCadastro;

    // Método do Spring Security: define as permissões.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Retorna a permissão com o prefixo "ROLE_".
        return List.of(new SimpleGrantedAuthority("ROLE_" + papel.name()));
    }

    // Método do Spring Security: retorna a senha.
    @Override
    public String getPassword() {
        return senha;
    }

    // Método do Spring Security: retorna o login (email).
    @Override
    public String getUsername() {
        return email;
    }

    // Métodos de status da conta (todos true para conta ativa).
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}