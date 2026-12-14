# Exportação e Importação (`CBEXPORT` / `CBIMPORT`)

[← Voltar ao Índice](./README.md)

## Visão Geral

O subsistema **`CBEXPORT` / `CBIMPORT`** implementa um cenário de **migração de dados de agência (*Branch Migration*)**:

1. **`CBEXPORT`** (`app/cbl/CBEXPORT.cbl`) lê sequencialmente os cinco clusters VSAM KSDS normalizados do CardDemo (`CUSTDATA`, `ACCTDATA`, `CARDXREF`, `TRANSACT` e `CARDDATA`) e consolida todos os registros em um único arquivo **multi-registro** de 500 bytes (`AWS.M2.CARDDEMO.EXPORT.DATA`), estruturado pelo copybook `CVEXPORT.cpy`.
2. **`CBIMPORT`** (`app/cbl/CBIMPORT.cbl`) lê esse arquivo multi-registro, identifica cada tipo de registro pelo discriminador `EXPORT-REC-TYPE` e distribui novamente os dados em arquivos sequenciais normalizados para o sistema de destino, registrando tipos desconhecidos em um arquivo de erros (`ERROUT`).

Esse subsistema também exercita recursos avançados de COBOL em cenários de modernização: **múltiplos `REDEFINES`**, **arrays `OCCURS`**, e campos binários/compactados (**`COMP`** e **`COMP-3`**).

```mermaid
flowchart LR
    subgraph Origem["VSAM KSDS (Origem)"]
        C1["CUSTDATA (500B)"]
        A1["ACCTDATA (300B)"]
        X1["CARDXREF (50B)"]
        T1["TRANSACT (350B)"]
        D1["CARDDATA (150B)"]
    end

    C1 & A1 & X1 & T1 & D1 --> EXP["CBEXPORT<br/>(app/jcl/CBEXPORT.jcl)"]
    EXP --> EXPFILE[("EXPORT.DATA<br/>VSAM KSDS 500B<br/>CVEXPORT.cpy")]
    EXPFILE --> IMP["CBIMPORT<br/>(app/jcl/CBIMPORT.jcl)"]

    subgraph Destino["Arquivos Sequenciais Normalizados (Destino)"]
        C2["CUSTOUT (500B)"]
        A2["ACCTOUT (300B)"]
        X2["XREFOUT (50B)"]
        T2["TRNXOUT (350B)"]
        D2["CARDOUT (150B)*"]
        ERR["ERROUT (132B)"]
    end

    IMP --> C2 & A2 & X2 & T2 & D2 & ERR
```

---

## Layout Multi-Registro (`app/cpy/CVEXPORT.cpy`)

Cada registro do arquivo de exportação possui **tamanho fixo de 500 bytes**, composto por um cabeçalho comum de **40 bytes** seguido de uma área de carga útil de **460 bytes** (`EXPORT-RECORD-DATA`) redefinida para cada entidade.

### Cabeçalho Comum (40 bytes)

| Campo | PIC | Tamanho (bytes) | Offset | Descrição |
| :--- | :--- | ---: | ---: | :--- |
| `EXPORT-REC-TYPE` | `PIC X(1)` | 1 | 0 | Discriminador do tipo de registro (`C`, `A`, `X`, `T`, `D`) |
| `EXPORT-TIMESTAMP` | `PIC X(26)` | 26 | 1 | Timestamp formatado (`YYYY-MM-DD HH:MM:SS.00`), redefinido em `EXPORT-DATE`, separador e `EXPORT-TIME` |
| `EXPORT-SEQUENCE-NUM` | `PIC 9(9) COMP` | 4 | 27 | Sequencial incremental; **chave primária** do VSAM `EXPORT.DATA` |
| `EXPORT-BRANCH-ID` | `PIC X(4)` | 4 | 31 | Identificador da agência (padrão `'0001'` em `CBEXPORT`) |
| `EXPORT-REGION-CODE` | `PIC X(5)` | 5 | 35 | Código da região (padrão `'NORTH'` em `CBEXPORT`) |
| `EXPORT-RECORD-DATA` | `PIC X(460)` | 460 | 40 | Área redefinida conforme `EXPORT-REC-TYPE` |

> **Observação sobre a chave VSAM**: no `CBEXPORT.jcl`, o cluster `AWS.M2.CARDDEMO.EXPORT.DATA` é definido com `INDEXED`, `KEYS(4 28)` e `RECORDSIZE(500 500)`.

### Tipos de Registro (`REDEFINES EXPORT-RECORD-DATA`)

| Código `EXPORT-REC-TYPE` | Estrutura `REDEFINES` | Origem | Otimizações / Recursos COBOL |
| :---: | :--- | :--- | :--- |
| `'C'` | `EXPORT-CUSTOMER-DATA` | `CVCUS01Y` | `EXP-CUST-ID` (`COMP`), `EXP-CUST-ADDR-LINES OCCURS 3`, `EXP-CUST-PHONE-NUMS OCCURS 2`, `EXP-CUST-FICO-CREDIT-SCORE` (`COMP-3`) |
| `'A'` | `EXPORT-ACCOUNT-DATA` | `CVACT01Y` | `EXP-ACCT-CURR-BAL` (`COMP-3`), `EXP-ACCT-CASH-CREDIT-LIMIT` (`COMP-3`), `EXP-ACCT-CURR-CYC-DEBIT` (`COMP`) |
| `'X'` | `EXPORT-CARD-XREF-DATA` | `CVACT03Y` | `EXP-XREF-ACCT-ID` (`PIC 9(11) COMP`) |
| `'T'` | `EXPORT-TRANSACTION-DATA` | `CVTRA05Y` | `EXP-TRAN-AMT` (`PIC S9(09)V99 COMP-3`), `EXP-TRAN-MERCHANT-ID` (`PIC 9(09) COMP`) |
| `'D'` | `EXPORT-CARD-DATA` | `CVACT02Y` | `EXP-CARD-ACCT-ID` (`PIC 9(11) COMP`), `EXP-CARD-CVV-CD` (`PIC 9(03) COMP`) |

---

## Fluxo de Execução do `CBEXPORT`

### JCL (`app/jcl/CBEXPORT.jcl`)

1. **`STEP01` (`IDCAMS`)**: exclui (se existir) e redefine o cluster VSAM KSDS `AWS.M2.CARDDEMO.EXPORT.DATA` com `RECORDSIZE(500 500)` e `KEYS(4 28)`.
2. **`STEP02` (`CBEXPORT`)**:
   - **Entradas**: `CUSTFILE`, `ACCTFILE`, `XREFFILE`, `TRANSACT`, `CARDFILE`.
   - **Saída**: `EXPFILE` (`AWS.M2.CARDDEMO.EXPORT.DATA`).

### Etapas Internas do Programa (`app/cbl/CBEXPORT.cbl`)

1. `1000-INITIALIZE`: gera o timestamp formatado (`YYYY-MM-DD HH:MM:SS.00`) e abre os 5 arquivos VSAM de entrada + `EXPFILE`.
2. `2000-EXPORT-CUSTOMERS`: exporta clientes com `EXPORT-REC-TYPE = 'C'`.
3. `3000-EXPORT-ACCOUNTS`: exporta contas com `EXPORT-REC-TYPE = 'A'`.
4. `4000-EXPORT-XREFS`: exporta referências cruzadas com `EXPORT-REC-TYPE = 'X'`.
5. `5000-EXPORT-TRANSACTIONS`: exporta transações com `EXPORT-REC-TYPE = 'T'`.
6. `5500-EXPORT-CARDS`: exporta cartões com `EXPORT-REC-TYPE = 'D'`.
7. `6000-FINALIZE`: fecha os arquivos e imprime em `SYSOUT` os contadores por entidade e o total exportado.

Um arquivo de exemplo pré-gerado encontra-se em `app/data/EBCDIC/AWS.M2.CARDDEMO.EXPORT.DATA.PS` (250.000 bytes / 500 registros de 500 bytes).

---

## Fluxo de Execução do `CBIMPORT`

### JCL (`app/jcl/CBIMPORT.jcl`)

Executa `STEP01` (`PGM=CBIMPORT`) lendo `EXPFILE` (`AWS.M2.CARDDEMO.EXPORT.DATA`) e alocando os datasets sequenciais (`RECFM=FB`):

| DD Name | Dataset de Saída | LRECL | Entidade |
| :--- | :--- | ---: | :--- |
| `CUSTOUT` | `AWS.M2.CARDDEMO.CUSTDATA.IMPORT` | 500 | Clientes (`'C'`) |
| `ACCTOUT` | `AWS.M2.CARDDEMO.ACCTDATA.IMPORT` | 300 | Contas (`'A'`) |
| `XREFOUT` | `AWS.M2.CARDDEMO.CARDXREF.IMPORT` | 50 | Referência Cruzada (`'X'`) |
| `TRNXOUT` | `AWS.M2.CARDDEMO.TRANSACT.IMPORT` | 350 | Transações (`'T'`) |
| `CARDOUT`\* | *(ver nota técnica abaixo)* | 150 | Cartões (`'D'`) |
| `ERROUT` | `AWS.M2.CARDDEMO.IMPORT.ERRORS` | 132 | Erros de importação |

> **\*Nota técnica**: o programa `app/cbl/CBIMPORT.cbl` declara `SELECT CARD-OUTPUT ASSIGN TO CARDOUT` (`LRECL=150`) para tratar registros do tipo `'D'`, porém o JCL `app/jcl/CBIMPORT.jcl` atualmente não inclui o cartão `//CARDOUT DD`. Ao executar o job em ambiente mainframe, inclua um `//CARDOUT DD` com `DCB=(RECFM=FB,LRECL=150,BLKSIZE=0)`.

### Tratamento de Erros e Estatísticas (`app/cbl/CBIMPORT.cbl`)

- Cada registro lido é roteado via `EVALUATE EXPORT-REC-TYPE` (`'C'`, `'A'`, `'X'`, `'T'`, `'D'`).
- Registros com tipo desconhecido (`WHEN OTHER`) incrementam `WS-UNKNOWN-RECORD-TYPE-COUNT` e gravam uma linha delimitada por `|` em `ERROUT` (`132` bytes):
  `ERR-TIMESTAMP | ERR-RECORD-TYPE | ERR-SEQUENCE | ERR-MESSAGE`.
- Falhas de abertura ou escrita em qualquer arquivo disparam `9999-ABEND-PROGRAM` (`CALL 'CEE3ABD'`).
- Ao finalizar (`4000-FINALIZE`), imprime em `SYSOUT` o total lido, os totais importados por entidade, erros gravados e tipos desconhecidos.
