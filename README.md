# Desafio Técnico Jr - API de Cupons

Este projeto é uma API Spring Boot para gerenciamento de cupons, implementando as regras de negócio especificadas no desafio técnico.

## Regras de Negócio Implementadas

### Create (Criação de Cupom)
- Um cupom pode ser cadastrado a qualquer momento e possui como obrigatórios os campos: `code`, `description`, `discountValue`, `expirationDate`.
- O código de um cupom é um campo alfanumérico com um tamanho padrão de 6 caracteres. Caracteres especiais são removidos antes de salvar, garantindo o tamanho de 6 caracteres.
- O valor de desconto do cupom possui um saldo mínimo de 0,5, sem máximo predeterminado.
- O cupom nunca pode ser criado com data de expiração no passado.
- Um cupom pode ser criado como já publicado.

### Delete (Exclusão de Cupom)
- Um cupom pode ser deletado a qualquer momento.
- É realizado um *soft delete* do cupom no banco de dados, garantindo a não perda de informações.
- Não é possível deletar um cupom já deletado.

## Tecnologias Utilizadas
- Spring Boot
- H2 Database (em memória)
- Lombok
- MapStruct
- Swagger/OpenAPI para documentação da API

## Spring Boot Actuator
O projeto inclui o Spring Boot Actuator para monitoramento e gerenciamento da aplicação. Os endpoints do Actuator estão disponíveis sob o prefixo `/actuator`.

Alguns endpoints úteis incluem:
- **`/actuator/health`**: Verifica a saúde da aplicação.
- **`/actuator/info`**: Exibe informações customizadas sobre a aplicação.
- **`/actuator/metrics`**: Fornece métricas sobre a JVM, uso de memória, threads, etc.
- **`/actuator/beans`**: Lista todos os beans Spring na aplicação.
- **`/actuator/env`**: Exibe as propriedades de ambiente.

Todos os endpoints do Actuator estão expostos, conforme configurado em `src/main/resources/application.yaml` (`management.endpoints.web.exposure.include: "*" `).

## Endpoints da API

### Base URL
`/api/coupons`

### 1. Listar todos os cupons
- **GET** `/api/coupons`
- **Descrição:** Retorna uma lista de todos os cupons registrados.
- **Respostas:**
    - `200 OK`: Lista de cupons.
    - `500 Internal Server Error`: Erro interno do servidor.

### 2. Criar um novo cupom
- **POST** `/api/coupons`
- **Descrição:** Cria um novo cupom com base nos dados fornecidos.
- **Corpo da Requisição (JSON):**
  ```json
  {
    "code": "ABC123",
    "description": "Cupom de desconto de teste",
    "discountValue": 10.50,
    "expirationDate": "2025-12-31T23:59:59",
    "published": true
  }
  ```
- **Respostas:**
    - `201 Created`: Cupom criado com sucesso.
    - `400 Bad Request`: Requisição inválida (ex: validação de campos falhou).
    - `500 Internal Server Error`: Erro interno do servidor.

### 3. Deletar um cupom
- **DELETE** `/api/coupons/{id}`
- **Descrição:** Realiza um *soft delete* em um cupom pelo seu ID.
- **Parâmetros de Path:**
    - `id` (UUID): O ID único do cupom a ser deletado.
- **Respostas:**
    - `204 No Content`: Cupom deletado com sucesso.
    - `400 Bad Request`: Requisição inválida.
    - `404 Not Found`: Cupom não encontrado.
    - `409 Conflict`: Cupom já deletado.
    - `500 Internal Server Error`: Erro interno do servidor.

## Banco de Dados
O projeto utiliza um banco de dados H2 em memória para desenvolvimento e testes. A configuração pode ser encontrada em `src/main/resources/application.yaml`.

## Testes
O projeto inclui testes unitários e de integração cobrindo as principais regras de negócio, localizados em `src/test/java`.
