# API REST - Pode Entrar?

API backend desenvolvida em Spring Boot para gerenciar o jogo educativo sobre a membrana plasmática.

## Tecnologias Utilizadas
- Java 21
- Spring Boot 4
- Spring Data JPA (MySQL)
- Spring Security (JWT)
- Swagger (SpringDoc)
- JUnit e Mockito (Testes)

## Como executar o projeto
1. Crie um banco de dados no MySQL chamado `pode_entrar_bd` e execute o script `banco.sql`.
2. Renomeie o arquivo `application.properties.example` para `application.properties` e preencha com suas credenciais do MySQL.
3. Rode a aplicação com `./mvnw spring-boot:run`.
4. Ou execute o arquivo `.jar` gerado na pasta target: `java -jar target/pode-entrar-api-0.0.1-SNAPSHOT.jar`.
5. Acesse a documentação no Swagger: `http://localhost:8080/swagger-ui.html`.
