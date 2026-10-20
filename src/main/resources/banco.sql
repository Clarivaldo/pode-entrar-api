-- Cria o banco com o nome "pode_entrar_bd" se ele ainda nao existir

create database if not exists pode_entrar_bd
character set utf8mb4
collate utf8mb4_unicode_ci;

-- seleciona o banco para ser usado
use pode_entrar_bd;


-- Tabela de usuários

create table if not exists usuarios(
id bigint auto_increment primary key, -- ID único, gerar automaticamente
nome varchar(200) not null, -- nome do jogador é obrigatorio
email varchar(200) not null unique, -- email obrigatorio e unico
senha varchar(255) not null, -- guarda o hash da senha BCrypt
papel varchar(20) not null, -- JOGADOR ou ADMIN
data_cadastro datetime(6) not null -- data e hora do cadastro do usuario
);

-- codigos de verificação de duas etapas

create table if not exists verificacao(
id bigint auto_increment primary key, -- ID único, gerar automaticamente
codigo varchar(5) not null, -- codigo de 5 caracteres
email varchar(200) not null, -- email que foi enviado
data_criacao datetime(6) not null, -- quando foi gerado
data_expiracao datetime(6) not null, -- quando expira ( 2 minutos)
ultilizado boolean not null default false, -- se foi usado, por padrao false (nao)
index rapido_email_codigo(email, codigo) -- indice para deixar mais rapido a busca
);


-- tabela das partidas do jogo para o ranking

create table if not exists partidas(
id bigint auto_increment primary key, -- ID único, gerar automaticamente
usuario_id bigint not null, -- id de quem jogou
pontuacao_total int not null default 0, -- todos os pontos que o usuario fez na partida
nivel int not null default 1, -- nivel alcançado pelo usuário
acertos int not null default 0, -- acertos feito pelo usuario na partida
erros int not null default 0, -- erros feitos pelo usuario na partida
fase_chegada int not null default 1, -- até que fase chegou
tempo int not null default 0, -- tempo que levou para concluir a fase
data_hora datetime(6) not null, -- quando jogou
constraint fk_partida_usuario foreign key (usuario_id) references usuarios(id) on delete cascade -- liga as partidas ao usuario. se o usuario for deletado as partidas tambem sao


)

