# Arquitetura de Dados

[← Voltar ao Índice](./README.md)

## Modelo de Dados Lógico

O núcleo do CardDemo organiza os dados de negócio em arquivos **VSAM KSDS** (com índices alternativos **AIX/PATH** para chaves secundárias) e arquivos sequenciais **PS** / **GDG**. O diagrama original editável também está disponível em [`diagrams/CARDDEMO-DataModel.drawio`](../../diagrams/CARDDEMO-DataModel.drawio).

```mermaid
erDiagram
    CUSTOMER ||--o{ CARD_XREF : "CUST-ID (9)"
    ACCOUNT ||--o{ CARD_XREF : "ACCT-ID (11)"
    CARD ||--|| CARD_XREF : "CARD-NUM (16)"
    ACCOUNT ||--o{ CARD : "CARD-ACCT-ID (AIX)"
    CARD ||--o{ TRANSACTION : "TRAN-CARD-NUM"
    ACCOUNT ||--o{ TRAN_CAT_BAL : "TRANCAT-ACCT-ID"
    TRAN_TYPE ||--o{ TRAN_CAT : "TRAN-TYPE-CD"
    TRAN_CAT ||--o{ TRAN_CAT_BAL : "TYPE + CAT"
    TRAN_CAT ||--o{ DISCLOSURE_GROUP : "TYPE + CAT"
    ACCOUNT }o--|| DISCLOSURE_GROUP : "ACCT-GROUP-ID"
    USER_SECURITY {
        string SEC_USR_ID PK
        string SEC_USR_TYPE
    }
```

---

## Inventário de Datasets VSAM

### Clusters VSAM KSDS e Índices Alternativos (AIX / PATH)

| Dataset VSAM | CICS File | Copybook | LRECL | Chave Primária `KEYS(len off)` | Índice Alternativo (AIX) |
| :--- | :--- | :--- | ---: | :--- | :--- |
| `AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS` | `USRSEC` | `CSUSR01Y` | 80 | `KEYS(8 0)` (`SEC-USR-ID`) | — |
| `AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS` | `CUSTDAT` | `CVCUS01Y` | 500 | `KEYS(9 0)` (`CUST-ID`) | — |
| `AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS` | `ACCTDAT` | `CVACT01Y` | 300 | `KEYS(11 0)` (`ACCT-ID`) | — |
| `AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS` | `CARDDAT` | `CVACT02Y` | 150 | `KEYS(16 0)` (`CARD-NUM`) | `CARDAIX` — `KEYS(11 16)` (`CARD-ACCT-ID`) |
| `AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS` | `CCXREF` | `CVACT03Y` | 50 | `KEYS(16 0)` (`XREF-CARD-NUM`) | `CXACAIX` — `KEYS(11 25)` (`XREF-ACCT-ID`) |
| `AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS` | `TRANSACT` | `CVTRA05Y` | 350 | `KEYS(16 0)` (`TRAN-ID`) | `TRANIDX` — `KEYS(26 304)` (`TRAN-PROC-TS`) |
| `AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS` | — | `CVTRA01Y` | 50 | `KEYS(17 0)` (`ACCT-ID` + `TYPE` + `CAT`) | — |
| `AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS` | — | `CVTRA02Y` | 50 | `KEYS(16 0)` (`GROUP-ID` + `TYPE` + `CAT`) | — |
| `AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS` | — | `CVTRA03Y` | 60 | `KEYS(2 0)` (`TRAN-TYPE`) | — |
| `AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS` | — | `CVTRA04Y` | 60 | `KEYS(6 0)` (`TRAN-TYPE-CD` + `TRAN-CAT-CD`) | — |
| `AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS` | — | `CVTRA05Y` | 350 | `KEYS(32 0)` (temporário em `CREASTMT`) | — |
| `AWS.M2.CARDDEMO.EXPORT.DATA` | — | `CVEXPORT` | 500 | `KEYS(4 28)` (`EXPORT-SEQUENCE-NUM` `COMP`) | — |

### Outros Tipos VSAM (`app/jcl/ESDSRRDS.jcl`)

Para testes de cobertura de tipos adicionais de VSAM, o job `ESDSRRDS.jcl` cria:
- **VSAM ESDS** (`NONINDEXED`, `RECORDSIZE(80 80)`) — acesso sequencial por ordem de entrada (RBA).
- **VSAM RRDS** (`NUMBERED`, `RECORDSIZE(80 80)`) — acesso por número de registro relativo (RRN).

---

## Bases GDG (Generation Data Groups)

Todas as bases GDG do CardDemo são definidas com `LIMIT(5)` e `SCRATCH`.

### GDGs da Aplicação Base (`app/jcl/DEFGDGB.jcl`)

| Base GDG | Uso |
| :--- | :--- |
| `AWS.M2.CARDDEMO.TRANSACT.BKUP` | Backups geracionais do arquivo de transações (`TRANBKP`) |
| `AWS.M2.CARDDEMO.TRANSACT.DALY` | Gerações de transações diárias |
| `AWS.M2.CARDDEMO.TRANREPT` | Saídas do relatório de transações (`TRANREPT`) |
| `AWS.M2.CARDDEMO.TCATBALF.BKUP` | Backups do arquivo de saldos por categoria |
| `AWS.M2.CARDDEMO.SYSTRAN` | Transações geradas pelo sistema (ex.: juros de `INTCALC`) |
| `AWS.M2.CARDDEMO.TRANSACT.COMBINED` | Transações combinadas (`COMBTRAN`) |

### GDGs Adicionais para DB2 (`app/jcl/DEFGDGD.jcl`)

| Base GDG | LRECL | Uso |
| :--- | ---: | :--- |
| `AWS.M2.CARDDEMO.TRANTYPE.BKUP` | 60 | Extrações/backups da tabela `TRANSACTION_TYPE` |
| `AWS.M2.CARDDEMO.TRANCATG.PS.BKUP` | 60 | Extrações/backups da tabela `TRANSACTION_TYPE_CATEGORY` |
| `AWS.M2.CARDDEMO.DISCGRP.BKUP` | 50 | Backups dos grupos de taxas (`DISCGRP`) |

---

## Catálogo de Copybooks (`app/cpy/`)

### Copybooks de Entidades de Negócio

| Copybook | Registro Principal | LRECL | Principais Campos |
| :--- | :--- | ---: | :--- |
| `CSUSR01Y.cpy` | `SEC-USER-DATA` | 80 | `SEC-USR-ID`, `SEC-USR-FNAME`, `SEC-USR-LNAME`, `SEC-USR-PWD`, `SEC-USR-TYPE` (`A`/`U`) |
| `CVCUS01Y.cpy` | `CUSTOMER-RECORD` | 500 | `CUST-ID`, nome (first/middle/last), 3 linhas de endereço, estado/país/ZIP, 2 telefones, SSN, Govt ID, DOB, EFT Account, indicador de titular, FICO score |
| `CVACT01Y.cpy` | `ACCOUNT-RECORD` | 300 | `ACCT-ID`, status, `ACCT-CURR-BAL`, `ACCT-CREDIT-LIMIT`, `ACCT-CASH-CREDIT-LIMIT`, datas (open/expiration/reissue), créditos/débitos do ciclo, ZIP, `ACCT-GROUP-ID` |
| `CVACT02Y.cpy` | `CARD-RECORD` | 150 | `CARD-NUM`, `CARD-ACCT-ID`, `CARD-CVV-CD`, `CARD-EMBOSSED-NAME`, `CARD-EXPIRAION-DATE`, `CARD-ACTIVE-STATUS` |
| `CVACT03Y.cpy` | `CARD-XREF-RECORD` | 50 | `XREF-CARD-NUM`, `XREF-CUST-ID`, `XREF-ACCT-ID` |
| `CVTRA01Y.cpy` | `TRAN-CAT-BAL-RECORD` | 50 | `TRANCAT-ACCT-ID`, `TRANCAT-TYPE-CD`, `TRANCAT-CD`, `TRAN-CAT-BAL` |
| `CVTRA02Y.cpy` | `DIS-GROUP-RECORD` | 50 | `DIS-ACCT-GROUP-ID`, `DIS-TRAN-TYPE-CD`, `DIS-TRAN-CAT-CD`, `DIS-INT-RATE` |
| `CVTRA03Y.cpy` | `TRAN-TYPE-RECORD` | 60 | `TRAN-TYPE`, `TRAN-TYPE-DESC` |
| `CVTRA04Y.cpy` | `TRAN-CAT-RECORD` | 60 | `TRAN-TYPE-CD`, `TRAN-CAT-CD`, `TRAN-CAT-TYPE-DESC` |
| `CVTRA05Y.cpy` | `TRAN-RECORD` | 350 | `TRAN-ID`, tipo, categoria, origem, descrição, `TRAN-AMT`, dados do estabelecimento (ID/nome/cidade/ZIP), `TRAN-CARD-NUM`, timestamps de origem e processamento |
| `CVTRA06Y.cpy` | `DALYTRAN-RECORD` | 350 | Mesma estrutura de `CVTRA05Y` para transações diárias de entrada (`DALYTRAN`) |
| `CVEXPORT.cpy` | `EXPORT-RECORD` | 500 | Layout multi-registro com `REDEFINES` para `CBEXPORT`/`CBIMPORT` (5 tipos de registro) |

### Copybooks de Controle CICS, Relatórios e Utilitários

| Copybook | Finalidade |
| :--- | :--- |
| `COCOM01Y.cpy` | `CARDDEMO-COMMAREA` compartilhada entre transações CICS |
| `COMEN02Y.cpy` | Tabela de opções do Menu Principal (`CM00`) |
| `COADM02Y.cpy` | Tabela de opções do Menu Administrativo (`CA00`) |
| `COTTL01Y.cpy` | Títulos padrão exibidos no cabeçalho das telas 3270 |
| `CSDAT01Y.cpy` / `CODATECN.cpy` | Estruturas de data/hora e área de conversão para `COBDATFT` |
| `CSMSG01Y.cpy` / `CSMSG02Y.cpy` | Mensagens comuns de erro/sucesso e códigos de retorno |
| `CSSETATY.cpy` / `CSSTRPFY.cpy` | Atributos de tela BMS e tratamento de teclas PF |
| `CSLKPCDY.cpy` | Tabelas de lookup (ex.: códigos de estado/país) |
| `CSUTLDPY.cpy` / `CSUTLDWY.cpy` | Linkage e working-storage do utilitário de datas `CSUTLDTC` |
| `CVCRD01Y.cpy` / `CUSTREC.cpy` | Estruturas auxiliares de cartão e cliente |
| `CVTRA07Y.cpy` | Linhas de cabeçalho, detalhe e totais do relatório de transações (`CBTRN03C`) |
| `COSTM01.CPY` | Templates de linhas de extrato em texto plano e HTML (`CBSTM03A`) |
| `UNUSED1Y.cpy` | Copybook intencionalmente não referenciado (útil para testes de análise de código morto) |

---

## Formatos de Dados e Massa de Exemplo (`app/data/`)

O diretório `app/data/` disponibiliza a massa de dados inicial em dois formatos:

- **`app/data/EBCDIC/`**: datasets sequenciais físicos (`.PS`) prontos para transferência binária ao mainframe (incluindo `AWS.M2.CARDDEMO.EXPORT.DATA.PS` de 250 KB e `AWS.M2.CARDDEMO.USRSEC.PS`).
- **`app/data/ASCII/`**: arquivos `.txt` legíveis (`acctdata.txt`, `carddata.txt`, `cardxref.txt`, `custdata.txt`, `dailytran.txt`, `discgrp.txt`, `tcatbal.txt`, `trancatg.txt`, `trantype.txt`) úteis para inspeção local e cargas em ambientes modernizados.

### Representações Numéricas Utilizadas

- **Zoned Decimal (`PIC S9(10)V99`)**: usado nos arquivos VSAM base (`CVACT01Y`, `CVTRA05Y`, etc.), com sinal embutido no último nibble em EBCDIC.
- **Packed Decimal (`COMP-3`)**: usado em `CVEXPORT.cpy` (ex.: `EXP-CUST-FICO-CREDIT-SCORE`, `EXP-ACCT-CURR-BAL`, `EXP-TRAN-AMT`) e nas extensões DB2/IMS.
- **Binary (`COMP`)**: usado em chaves e contadores compactos em `CVEXPORT.cpy` (ex.: `EXPORT-SEQUENCE-NUM PIC 9(9) COMP` ocupando 4 bytes, `EXP-CUST-ID`, `EXP-CARD-ACCT-ID`, `EXP-TRAN-MERCHANT-ID`).
- **Estruturas Complexas**: `REDEFINES` (múltiplos layouts na mesma área de 460 bytes em `CVEXPORT.cpy`) e `OCCURS` (linhas de endereço e telefones em `EXPORT-CUSTOMER-DATA`, tabelas de menus).
