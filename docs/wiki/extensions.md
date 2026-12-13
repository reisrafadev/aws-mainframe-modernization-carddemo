# Extensões Opcionais (IMS, DB2, MQ)

[← Voltar ao Índice](./README.md)

O CardDemo inclui **três módulos opcionais** sob `app/` que estendem a aplicação base para exercitar tecnologias adicionais de mainframe (**IMS DB**, **DB2** e **IBM MQ**) em cenários de descoberta, migração e modernização.

---

## 1. Autorizações de Cartão com IMS DB, DB2 e MQ

- **Diretório**: [`app/app-authorization-ims-db2-mq/`](../../app/app-authorization-ims-db2-mq/)
- **Documentação original**: [`app/app-authorization-ims-db2-mq/README.md`](../../app/app-authorization-ims-db2-mq/README.md)

### Arquitetura e Fluxo de Negócio

Simula o ciclo completo de autorizações de compras em tempo real, com persistência hierárquica no **IMS DB**, rastreamento de fraudes no **DB2** e mensageria via **IBM MQ** (incluindo *two-phase commit* entre IMS DB e DB2).

![Fluxo de Autorização](../../diagrams/auth_flow.png)

1. Um emulador POS envia uma solicitação CSV na fila `AWS.M2.CARDDEMO.PAUTH.REQUEST`.
2. O trigger MQ aciona a transação CICS **`CP00`** (`COPAUA0C`), que consulta conta/cliente via VSAM, aplica regras de aprovação/recusa, grava resumo/detalhes no **IMS DB** (`DBPAUTP0`) e devolve resposta CSV na fila `AWS.M2.CARDDEMO.PAUTH.REPLY`.
3. Pelo Menu Principal (opção 11), o usuário abre **`CPVS`** (`COPAUS0C`) para visualizar o resumo de autorizações pendentes e seleciona (`S`) um item para abrir **`CPVD`** (`COPAUS1C`).
4. Na tela de detalhes, pressionar **`PF5`** invoca `COPAUS2C`, marcando a autorização como fraudulenta no IMS DB e inserindo o registro na tabela DB2 **`AUTHFRDS`**.
5. Em batch, o job **`CBPAUP0J`** (`CBPAUP0C`) expurga diariamente autorizações expiradas no IMS DB e ajusta o crédito disponível quando necessário.

### Componentes Principais

| Categoria | Artefatos |
| :--- | :--- |
| **Programas Online (CICS)** | `COPAUA0C` (`CP00`), `COPAUS0C` (`CPVS`, mapa `COPAU00`), `COPAUS1C` (`CPVD`, mapa `COPAU01`), `COPAUS2C` (subprograma chamado para fraude no DB2) |
| **Programas Batch** | `CBPAUP0C` (`CBPAUP0J` — expurgo), além dos utilitários IMS `PAUDBLOD`, `PAUDBUNL`, `DBUNLDGS` (`LOADPADB.JCL`, `UNLDPADB.JCL`, `UNLDGSAM.JCL`) |
| **Copybooks** | `CIPAUSMY` (resumo IMS), `CIPAUDTY` (detalhe IMS), `CCPAURQY` (request MQ), `CCPAURLY` (response MQ), `CCPAUERY` (erros), `IMSFUNCS`, PCBs (`PAUTBPCB`, `PASFLPCB`, `PADFLPCB`) |
| **IMS DB (HIDAM)** | DBDs `DBPAUTP0` (primário, DD `DDPAUTP0`) e `DBPAUTX0` (índice, DD `DDPAUTX0`); segmentos `PAUTSUM0` (raiz), `PAUTDTL1` (filho) e `PAUTINDX`; PSBs `PSBPAUTB` (BMP) e `PSBPAUTL` (Load) |
| **DB2** | Tabela `<<schema>>.AUTHFRDS` (`PK(CARD_NUM, AUTH_TS)`) e índice único `XAUTHFRD` (`CARD_NUM ASC, AUTH_TS DESC`); DDL/DCL em `ddl/` e `dcl/` |
| **IBM MQ** | Filas `AWS.M2.CARDDEMO.PAUTH.REQUEST` (entrada) e `AWS.M2.CARDDEMO.PAUTH.REPLY` (saída) |
| **CICS CSD** | `csd/CRDDEMO2.csd` (define `CP00`, `CPVS`, `CPVD`, `DB2ENTRY(DB201PLN)` e `DB2TRAN(CPVDTRAN)`) |

### Modelos de Dados (IMS e DB2)

- **Modelo Hierárquico IMS DB**: ![IMS Data Model](../../diagrams/ims_model.png)
- **Modelo Relacional DB2 (`AUTHFRDS`)**: ![DB2 Data Model](../../diagrams/db2_model.png)

### Formatos de Mensagem MQ (CSV)

- **Request (`AWS.M2.CARDDEMO.PAUTH.REQUEST`)**:
  `AUTH-DATE, AUTH-TIME, CARD-NUM, AUTH-TYPE, CARD-EXPIRY-DATE, MESSAGE-TYPE, MESSAGE-SOURCE, PROCESSING-CODE, TRANSACTION-AMT, MERCHANT-CATAGORY-CODE, ACQR-COUNTRY-CODE, POS-ENTRY-MODE, MERCHANT-ID, MERCHANT-NAME, MERCHANT-CITY, MERCHANT-STATE, MERCHANT-ZIP, TRANSACTION-ID`
- **Response (`AWS.M2.CARDDEMO.PAUTH.REPLY`)**:
  `CARD-NUM, TRANSACTION-ID, AUTH-ID-CODE, AUTH-RESP-CODE, AUTH-RESP-REASON, APPROVED-AMT`

---

## 2. Gestão de Tipos de Transação com DB2

- **Diretório**: [`app/app-transaction-type-db2/`](../../app/app-transaction-type-db2/)
- **Documentação original**: [`app/app-transaction-type-db2/README.md`](../../app/app-transaction-type-db2/README.md)

### Arquitetura e Padrões DB2

Permite que administradores gerenciem os dados de referência de tipos e categorias de transação em tabelas **DB2** usando **SQL estático embarcado**, sincronizando posteriormente essas tabelas para arquivos VSAM usados pelo núcleo da aplicação (*dual storage strategy*).

### Componentes Principais

| Tipo | Transação / Job | Programa | Mapa BMS | Função |
| :--- | :--- | :--- | :--- | :--- |
| Online | `CTLI` | `COTRTLIC` | `COTRTLI` | Lista, atualiza inline e exclui tipos de transação (demonstra cursores forward/backward e integridade referencial). |
| Online | `CTTU` | `COTRTUPC` | `COTRTUP` | Inclusão e edição de tipos de transação via SQL estático (`INSERT` / `UPDATE`). |
| Batch | `CREADB21` | `DSNTEP4` | — | Cria o banco/tabelas DB2 do CardDemo e carrega dados iniciais. |
| Batch | `TRANEXTR` | `DSNTIAUL` | — | Extrai tipos e categorias do DB2 para arquivos compatíveis com VSAM/GDG. |
| Batch | `MNTTRDB2` | `COBTUPDT` | — | Manutenção batch da tabela de tipos de transação. |

### Tabelas DB2 (`ddl/` e `dcl/`)

- **`CARDDEMO.TRANSACTION_TYPE`** (`DCLTRTYP.dcl`):
  - `TR_TYPE CHAR(2)` (PK)
  - `TR_DESCRIPTION VARCHAR(50)`
- **`CARDDEMO.TRANSACTION_TYPE_CATEGORY`** (`DCLTRCAT.dcl`):
  - `TRC_TYPE_CODE CHAR(2)` (PK, FK → `TRANSACTION_TYPE.TR_TYPE` com `DELETE RESTRICT`)
  - `TRC_TYPE_CATEGORY CHAR(4)` (PK)
  - `TRC_CAT_DATA VARCHAR(50)`

### Integração com o Menu Administrativo

Após instalar os recursos de `csd/CRDDEMOD.csd`, as opções **5 (`CTLI`)** e **6 (`CTTU`)** ficam ativas no Menu Administrativo (`CA00`).

---

## 3. Extração de Contas com VSAM e IBM MQ

- **Diretório**: [`app/app-vsam-mq/`](../../app/app-vsam-mq/)
- **Documentação original**: [`app/app-vsam-mq/README.md`](../../app/app-vsam-mq/README.md)

### Arquitetura e Padrões MQ

Demonstra integração assíncrona no padrão **Request/Response com correlação de mensagens** entre CICS, VSAM e IBM MQ, sem telas BMS.

### Componentes Principais

| Transação | Programa | Função | Filas MQ |
| :--- | :--- | :--- | :--- |
| `CDRD` | `CODATE01` | Consulta a data do sistema via MQ | `CARDDEMO.REQUEST.QUEUE` / `CARDDEMO.RESPONSE.QUEUE` |
| `CDRA` | `COACCT01` | Consulta dados completos de uma conta no VSAM (`ACCTDAT`) e retorna via MQ | `CARDDEMO.REQUEST.QUEUE` / `CARDDEMO.RESPONSE.QUEUE` |

- **Recursos CICS**: definidos em `app/app-vsam-mq/csd/CRDDEMOM.csd` (incluindo `MQCONN(MQ01)`, `MQQUEUE(CARDREQ)` e `MQQUEUE(CARDRES)`).

### Formatos das Mensagens

- **Data (`CDRD`)**: Request `DATE` (4B) + `REQUEST-ID` (8B) → Response `DATE` (4B) + `RESPONSE-ID` (8B) + `SYSTEM-DATE` (10B).
- **Conta (`CDRA`)**: Request `ACCT` (4B) + `REQUEST-ID` (8B) + `ACCOUNT-NUMBER` (11B) → Response `ACCT` (4B) + `RESPONSE-ID` (8B) + `ACCOUNT-DATA` (300B).
