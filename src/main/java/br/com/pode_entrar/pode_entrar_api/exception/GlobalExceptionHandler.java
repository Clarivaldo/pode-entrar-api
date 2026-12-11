// Define que este arquivo pertence à pasta exception.
package br.com.pode_entrar.pode_entrar_api.exception;

// Importa HTTP.
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
// Importa anotações de erro.
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Captura erros globalmente.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Captura RuntimeException.
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleErro(RuntimeException ex) {
        // Retorna 400 com a mensagem.
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}