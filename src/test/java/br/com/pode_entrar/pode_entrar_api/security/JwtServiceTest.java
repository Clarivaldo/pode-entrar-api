package br.com.pode_entrar.pode_entrar_api.security;

import br.com.pode_entrar.pode_entrar_api.entity.Papel;
import br.com.pode_entrar.pode_entrar_api.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Test
    void deveGerarEValidarTokenComSucesso() {
        Usuario user = Usuario.builder().email("teste@email.com").papel(Papel.JOGADOR).build();
        String token = jwtService.gerarToken(user);
        
        assertNotNull(token);
        assertEquals("teste@email.com", jwtService.validarToken(token));
    }

    @Test
    void deveRetornarNuloParaTokenInvalido() {
        assertNull(jwtService.validarToken("token.falso.aqui"));
    }
}