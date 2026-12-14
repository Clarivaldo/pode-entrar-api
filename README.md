# API REST - Pode Entrar?

API REST backend desenvolvida em Spring Boot para gerenciar o jogo educativo **Pode Entrar?**, sobre a membrana plasmática.

## Descrição do Projeto

A API é responsável por:
- Cadastro de jogadores com criptografia de senha (BCrypt) e verificação em duas etapas (2FA);
- Autenticação stateless utilizando Token JWT;
- Registro e atualização de partidas;
- Consulta ao Ranking Top 10 com desempate por menor tempo;
- Atualização do perfil do jogador;
- Controle de autorização baseado em papéis (RBAC): `JOGADOR` e `ADMIN`;
- Exclusão e listagem de usuários restrita ao administrador.

## Tecnologias Utilizadas

- Java 21 (executável também em Java 23/25)
- Spring Boot 4.1.2
- Spring Web MVC
- Spring Data JPA / Hibernate
- Spring Security
- JWT (JJWT 0.12.6)
- MySQL 8
- Swagger / OpenAPI (SpringDoc 3.1.1)
- JUnit 5 + Mockito (testes automatizados)
- Maven

## Requisitos para execução

- JDK 21 ou superior instalado
- MySQL 8 em execução
- Maven Wrapper (`./mvnw`) ou o executável `.jar`

## Configuração do Banco de Dados

1. Abra o MySQL Workbench e execute o script localizado na raiz do projeto:
   - `banco.sql`

2. O script cria:
   - Banco `pode_entrar_bd`
   - Tabelas `usuarios`, `verificacao` e `partidas`
   - Chave estrangeira `usuario_id` em `partidas` com `ON DELETE CASCADE`

## Configuração da Aplicação

1. Copie o arquivo de exemplo:
   - `src/main/resources/application.properties.example`
   para:
   - `src/main/resources/application.properties`

2. Edite o `application.properties` preenchendo:
   - `spring.datasource.password` com a senha do seu MySQL;
   - `spring.mail.username` e `spring.mail.password` (opcional, pois o envio de e-mail está simulado no terminal para não travar a demonstração);
   - `api.security.token.secret` com a chave JWT do projeto.

## Como executar a API

### Opção 1: Via Maven
```bash
./mvnw spring-boot:run
