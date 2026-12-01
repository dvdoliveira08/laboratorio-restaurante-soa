-- Execute no MySQL 8.4 como administrador. Não armazene senhas neste arquivo.
CREATE DATABASE restaurante_soap CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE restaurante_rest CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- No cliente mysql, execute interativamente, substituindo a senha:
-- CREATE USER 'restaurante'@'localhost' IDENTIFIED BY 'SENHA_ESCOLHIDA_POR_VOCE';
-- Depois de criar o usuário, execute os GRANT abaixo.
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
 ON restaurante_soap.* TO 'restaurante'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
 ON restaurante_rest.* TO 'restaurante'@'localhost';
-- Não use o usuário root para executar as aplicações.
