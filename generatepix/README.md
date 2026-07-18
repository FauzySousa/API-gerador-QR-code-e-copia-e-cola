# Pix Generator

Serviço backend para emissão de cobranças **Pix estáticas** (Copia e Cola + QR Code), implementando a especificação **BR Code (EMV® QRCPS-MPM)** do Banco Central do Brasil de forma manual — sem dependência de PSP ou API de terceiros para a construção do payload.

Construído em **Java 21 / Spring Boot 3**, com persistência em **MySQL**, versionamento de schema via **Flyway** e geração de imagem de QR Code via **ZXing**.

---

## Índice

- [Visão geral](#visão-geral)
- [Stack técnica](#stack-técnica)
- [Arquitetura](#arquitetura)
- [Regras de formatação de chave Pix](#regras-de-formatação-de-chave-pix)
- [Geração do payload BR Code](#geração-do-payload-br-code)
- [Endpoints da API](#endpoints-da-api)
- [Modelo de dados](#modelo-de-dados)
- [Tratamento de erros](#tratamento-de-erros)
- [Como executar](#como-executar)
- [Estrutura de pacotes](#estrutura-de-pacotes)
- [Roadmap](#roadmap)

---

## Visão geral

A aplicação expõe uma API REST para criação e consulta de cobranças Pix estáticas, além de uma interface web (Thymeleaf) para geração manual. O núcleo do projeto é a construção do payload EMV a partir dos dados informados (chave, recebedor, valor), respeitando o particionamento TLV (**T**ag-**L**ength-**V**alue) exigido pelo padrão, cálculo de **CRC16-CCITT** e renderização do código em imagem PNG (Base64).

Trata-se de uma cobrança **estática** (sem TXID de conciliação real): o campo `txid` é fixado como `***`, valor reservado pela especificação do Bacen para indicar que a instituição recebedora deve gerar um identificador de transação genérico.

## Stack técnica

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.5.16 |
| Persistência | Spring Data JPA / Hibernate |
| Banco de dados | MySQL 8 |
| Migração de schema | Flyway |
| Mapeamento DTO ↔ Entidade | MapStruct 1.5.5 |
| Boilerplate | Lombok |
| Geração de QR Code | ZXing (`core` + `javase`) 3.5.3 |
| Validação | Jakarta Bean Validation |
| View engine | Thymeleaf |
| Build | Maven |

## Arquitetura

O projeto segue uma separação em camadas convencional (Controller → Service → Repository), com DTOs de entrada/saída isolando o contrato HTTP do modelo de persistência:

```
Controller  →  Service  →  Repository  →  MySQL
    ↓             ↓
   DTO        Entidade (via MapStruct)
```

- **Controller**: validação de contrato HTTP (`@Valid`), sem lógica de negócio.
- **Service**: formatação de chave Pix por tipo, montagem do payload EMV, cálculo de CRC16, geração do QR Code, persistência.
- **Mapper (MapStruct)**: conversão DTO → Entidade e Entidade → DTO, com campos derivados (`txid`, `status`, `qrCodeBase64`) explicitamente ignorados no mapeamento automático.
- **GerenciadorDeExcecoes** (`@RestControllerAdvice`): centraliza a tradução de exceções de domínio em respostas HTTP padronizadas.

## Regras de formatação de chave Pix

A ambiguidade entre tipos de chave puramente numéricos (CPF e celular têm o mesmo número de dígitos) inviabiliza qualquer inferência automática confiável. Por isso, o tipo da chave é informado explicitamente pelo cliente da API (`tipoChave`) e cada tipo é formatado conforme a especificação do Bacen antes de compor o payload:

| Tipo | Formato exigido no payload | Tratamento aplicado |
|---|---|---|
| `CPF_CNPJ` | Somente dígitos (11 ou 14) | Remove toda formatação (pontos, traço, barra) |
| `CELULAR` | `+55` + DDD + número (**sinal `+` obrigatório**) | Remove formatação e prefixa `+55` |
| `EMAIL` | Exatamente como cadastrado no DICT | Mantido sem alteração (nenhum caractere é removido) |
| `ALEATORIA` | UUID, incluindo hifens | Mantido sem alteração |

> Chaves de e-mail e aleatória **nunca** passam por sanitização de caracteres — remover pontos de um e-mail ou hifens de um UUID invalida a chave perante o DICT (Diretório de Identificadores de Contas Transacionais) do Banco Central.

## Geração do payload BR Code

O payload é montado como uma sequência de campos TLV, na ordem exigida pela especificação EMV:

| Tag | Campo | Observação |
|---|---|---|
| `00` | Payload Format Indicator | Fixo `01` |
| `26` | Merchant Account Information | Subcampos GUI (`br.gov.bcb.pix`) + chave |
| `52` | Merchant Category Code | `0000` (genérico) |
| `53` | Transaction Currency | `986` (BRL, ISO 4217) |
| `54` | Transaction Amount | Valor formatado com 2 casas decimais |
| `58` | Country Code | `BR` |
| `59` | Merchant Name | Sem acentuação, truncado em 25 caracteres |
| `60` | Merchant City | Sem acentuação, truncado em 15 caracteres |
| `62` | Additional Data Field Template | Subcampo `05` (TXID) = `***` |
| `63` | CRC16 | Checksum CCITT (poly `0x1021`, init `0xFFFF`) calculado sobre todo o payload precedente |

Tamanhos de campo são calculados em **bytes UTF-8**, não em caracteres, evitando divergência de comprimento declarado quando nome/cidade contêm caracteres multibyte antes da normalização.

O código Copia e Cola resultante é convertido em imagem via `QRCodeWriter` (ZXing) e retornado como PNG codificado em Base64, evitando I/O de arquivo em disco.

## Endpoints da API

Documentação interativa (Swagger/OpenAPI) disponível em `/swagger-ui/index.html` com a aplicação em execução.

### `POST /api/cobrancas-pix`

Cria uma nova cobrança Pix estática.

**Request body**

```json
{
  "chavePix": "88999313407",
  "tipoChave": "CELULAR",
  "nomeRecebedor": "Fauzy Dev Tecnologia",
  "cidadeRecebedor": "Jaguaruana",
  "valor": 150.00
}
```

| Campo | Tipo | Regra |
|---|---|---|
| `chavePix` | `string` | Obrigatório |
| `tipoChave` | `enum` | Obrigatório — `CPF_CNPJ`, `CELULAR`, `EMAIL`, `ALEATORIA` |
| `nomeRecebedor` | `string` | Obrigatório |
| `cidadeRecebedor` | `string` | Obrigatório |
| `valor` | `decimal` | Obrigatório, maior que zero |

**Response `201 Created`**

```json
{
  "id": 1,
  "chavePix": "+5588999313407",
  "nomeRecebedor": "FAUZY DEV TECNOLOGIA",
  "cidadeRecebedor": "JAGUARUANA",
  "valor": 150.00,
  "txid": "***",
  "codigoCopiaECola": "00020126...6304A1B2",
  "qrCodeBase64": "iVBORw0KGgoAAAANSUhEUgA...",
  "status": "PENDENTE",
  "criadoEm": "2026-07-17T14:32:00"
}
```

### `GET /api/cobrancas-pix/{id}`

Recupera uma cobrança previamente criada, reemitindo o QR Code a partir do payload persistido.

**Response `200 OK`** — mesmo contrato do endpoint de criação.
**Response `404 Not Found`** — cobrança inexistente para o `id` informado.

## Modelo de dados

Tabela `tb_cobranca_pix` (migração Flyway `V1__criar_tabela_cobrancas_pix.sql`):

| Coluna | Tipo | Constraint |
|---|---|---|
| `id` | `BIGINT` | PK, auto-incremento |
| `chave_pix` | `VARCHAR(100)` | `NOT NULL` |
| `nome_recebedor` | `VARCHAR(100)` | `NOT NULL` |
| `cidade_recebedor` | `VARCHAR(100)` | `NOT NULL` |
| `valor` | `DECIMAL(10,2)` | `NOT NULL` |
| `txid` | `VARCHAR(50)` | `NOT NULL` |
| `codigo_copia_e_cola` | `TEXT` | `NOT NULL` |
| `status` | `VARCHAR(20)` | `NOT NULL` — `PENDENTE`, `PAGO`, `CANCELADO` |
| `criado_em` | `TIMESTAMP` | `NOT NULL` |

`spring.jpa.hibernate.ddl-auto=validate` — o schema é gerido exclusivamente pelo Flyway; o Hibernate apenas valida a compatibilidade em tempo de boot.

## Tratamento de erros

Exceções de domínio são centralizadas em `GerenciadorDeExcecoes` e traduzidas para um contrato de erro consistente (`ErroResposta`):

```json
{
  "status": 400,
  "titulo": "Um ou mais campos estão inválidos. Faça o preenchimento correto.",
  "timestamp": "2026-07-17T14:32:00",
  "camposInvalidos": [
    { "campo": "valor", "mensagem": "O valor deve ser maior que zero." }
  ]
}
```

| Exceção | Status HTTP | Cenário |
|---|---|---|
| `MethodArgumentNotValidException` | `400` | Falha de validação Bean Validation (`@NotBlank`, `@Positive`, etc.) |
| `NegocioException` | `400` | Falha ao montar o payload EMV ou renderizar o QR Code |
| `EntidadeNaoEncontradaException` | `404` | Cobrança não encontrada pelo `id` |
| `Exception` (genérica) | `500` | Erro interno não mapeado |

## Como executar

### Pré-requisitos

- JDK 21
- Maven 3.9+
- MySQL 8 em execução local (ou acessível via rede)

### Configuração

1. Crie o schema no MySQL:
   ```sql
   CREATE DATABASE db_generatepix;
   ```
2. Ajuste `src/main/resources/application.properties` com as credenciais do seu ambiente:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/db_generatepix
   spring.datasource.username=root
   spring.datasource.password=
   ```
3. As migrações Flyway são aplicadas automaticamente na inicialização (`spring.flyway.enabled=true`).

### Execução

```bash
mvn spring-boot:run
```

A aplicação sobe em `http://localhost:8081`:

- Interface web: `http://localhost:8081/`
- Documentação da API: `http://localhost:8081/swagger-ui/index.html`

## Estrutura de pacotes

```
fauzy.dev.generatepix
├── Entity/            # Entidades JPA e enums de domínio
├── controller/         # Controllers REST e MVC (Thymeleaf)
├── dtos/
│   ├── request/         # Contratos de entrada
│   └── response/         # Contratos de saída
├── exception/          # Exceções de domínio e handler global
├── mapper/            # Interfaces MapStruct
├── repository/          # Repositórios Spring Data JPA
└── service/            # Regras de negócio, geração de payload e QR Code
```

## Roadmap

- [ ] Cobranças dinâmicas (com `txid` real e endpoint de conciliação)
- [ ] Autenticação/autorização na API
- [ ] Testes automatizados (unitários para `CobrancaPixService` e `Crc16Utils`, integração para os endpoints)
- [ ] Persistência do tipo de chave (`tipoChave`) para consulta posterior
- [ ] Paginação e filtros no endpoint de listagem

---

**Autor:** Fauzy Dev
