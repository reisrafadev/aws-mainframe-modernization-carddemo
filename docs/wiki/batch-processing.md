# Processamento Batch (JCL & COBOL)

[← Voltar ao Índice](./README.md)

## Visão Geral do Ciclo Batch

O processamento batch do CardDemo executa o fechamento diário/periódico das operações: fecha arquivos no CICS, recarrega ou faz backup das bases VSAM, processa o arquivo de transações diárias (`POSTTRAN`), calcula juros por categoria (`INTCALC`), combina transações do sistema (`COMBTRAN`), gera extratos em texto plano e HTML (`CREASTMT`), reconstrói índices alternativos (`TRANIDX`) e reabre os arquivos para o CICS (`OPENFIL`).

```mermaid
flowchart LR
    CLOSE["CLOSEFIL<br/>Fecha VSAM no CICS"] --> LOAD["Carga / Refresh VSAM<br/>ACCTFILE, CARDFILE, XREFFILE,<br/>CUSTFILE, DISCGRP, TCATBALF,<br/>TRANTYPE, TRANCATG"]
    LOAD --> POST["POSTTRAN (CBTRN02C)<br/>Postagem de Transações Diárias"]
    POST --> INT["INTCALC (CBACT04C)<br/>Cálculo de Juros"]
    INT --> BKP["TRANBKP<br/>Backup de Transações"]
    BKP --> COMB["COMBTRAN (SORT)<br/>Combina Transações"]
    COMB --> STMT["CREASTMT (CBSTM03A/B)<br/>Extratos TXT e HTML"]
    STMT --> IDX["TRANIDX<br/>Rebuild AIX"]
    IDX --> OPEN["OPENFIL<br/>Reabre VSAM no CICS"]
```

---

## Sequência Completa de Execução Batch

| Ordem | Job JCL | Programa / Utilitário | Finalidade | Módulo Opcional |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `CLOSEFIL` | `IEFBR14` / CICS | Fecha os arquivos VSAM abertos na região CICS | — |
| 2 | `ACCTFILE` | `IDCAMS` | Recarrega o cluster VSAM de contas | — |
| 3 | `CARDFILE` | `IDCAMS` | Recarrega o cluster VSAM de cartões + AIX | — |
| 4 | `XREFFILE` | `IDCAMS` | Recarrega o cluster VSAM de referência cruzada + AIX | — |
| 5 | `CUSTFILE` | `IDCAMS` | Recarrega o cluster VSAM de clientes | — |
| 6 | `TRANBKP` | `IDCAMS` | Faz backup e recria o cluster VSAM de transações | — |
| 7 | `TRANEXTR` | `DSNTIAUL` | Extrai tipos e categorias de transação do DB2 | DB2: Transaction Type Mgmt |
| 8 | `TRANCATG` | `IDCAMS` | Carrega categorias de transação no VSAM | — |
| 9 | `TRANTYPE` | `IDCAMS` | Carrega tipos de transação no VSAM | — |
| 10 | `DISCGRP` | `IDCAMS` | Carrega grupos de taxas (*Disclosure Groups*) no VSAM | — |
| 11 | `TCATBALF` | `IDCAMS` | Carrega saldos por categoria de transação no VSAM | — |
| 12 | `DUSRSECJ` | `IDCAMS` / `IEBGENER` | Recria e carrega o arquivo VSAM de segurança `USRSEC` | — |
| 13 | `POSTTRAN` | `CBTRN02C` | Valida e posta transações diárias, atualizando contas e `TCATBALF` | — |
| 14 | `INTCALC` | `CBACT04C` | Calcula juros mensais usando `TCATBALF` e `DISCGRP`, gerando transações de juros | — |
| 15 | `TRANBKP` | `IDCAMS` | Backup atualizado do mestre de transações | — |
| 16 | `COMBTRAN` | `SORT` | Combina transações geradas pelo sistema (`SYSTRAN`) com as diárias | — |
| 17 | `CREASTMT` | `SORT`, `IDCAMS`, `CBSTM03A` | Gera extratos de conta em formato texto (`STATEMNT.PS`) e HTML (`STATEMNT.HTML`) | — |
| 18 | `TRANIDX` | `IDCAMS` | Define e reconstrói o índice alternativo (`AIX`/`PATH`) de transações | — |
| 19 | `OPENFIL` | `IEFBR14` / CICS | Reabre os arquivos VSAM para acesso online no CICS | — |
| 20 | `WAITSTEP` | `COBSWAIT` | Aguarda um intervalo configurado (em centésimos de segundo) | — |
| 21 | `CBPAUP0J` | `CBPAUP0C` | Expurga autorizações pendentes expiradas no IMS DB | IMS/DB2/MQ: Authorizations |

---

## Inventário de Programas Batch

### Programas COBOL (`app/cbl/`)

| Programa | Tipo | Função |
| :--- | :--- | :--- |
| `CBACT01C` | Batch COBOL | Lê o arquivo VSAM de contas (`ACCTDATA`) e grava arquivos de saída formatados (demonstra formatos de registro e chamadas de data). |
| `CBACT02C` | Batch COBOL | Lê e imprime registros do arquivo VSAM de cartões (`CARDDATA`). |
| `CBACT03C` | Batch COBOL | Lê e imprime registros do arquivo VSAM de referência cruzada (`CARDXREF`). |
| `CBACT04C` | Batch COBOL | **Calculador de juros** (`INTCALC`): percorre `TCATBALF`, consulta `ACCTDATA`, `DISCGRP` e `CARDXREF`, calcula juros mensais e emite transações do sistema (`SYSTRAN`) atualizando o saldo das contas. |
| `CBCUS01C` | Batch COBOL | Lê e imprime registros do arquivo VSAM de clientes (`CUSTDATA`). |
| `CBSTM03A` | Batch COBOL | **Gerador de extratos** (`CREASTMT`): lê transações ordenadas por cartão, contas, XREF e clientes; produz extratos em texto plano (`STATEMNT.PS`) e em HTML (`STATEMNT.HTML`). |
| `CBSTM03B` | Sub-rotina COBOL | Sub-rotina chamada dinamicamente por `CBSTM03A` para encapsular operações de E/S em arquivos VSAM/sequenciais. |
| `CBTRN01C` | Batch COBOL | Lê transações diárias (`DALYTRAN`) e faz consulta/validação contra `CARDXREF`, `CUSTDATA`, `ACCTDATA`, `CARDDATA` e `TRANSACT`. |
| `CBTRN02C` | Batch COBOL | **Postagem de transações diárias** (`POSTTRAN`): valida cada registro de `DALYTRAN` (cartão existente, limite de crédito, data de expiração), grava rejeições em `DALYREJS`, insere transações válidas em `TRANSACT`, atualiza saldos em `ACCTDATA` e acumula em `TCATBALF`. |
| `CBTRN03C` | Batch COBOL | **Relatório detalhado de transações** (`TRANREPT`): lê transações filtradas por período, enriquece com `TRANTYPE`, `TRANCATG` e `CARDXREF`, e gera relatório paginado com totais por conta e por página (`CVTRA07Y.cpy`). |
| `CBEXPORT` | Batch COBOL | Exporta 5 arquivos VSAM para um único arquivo multi-registro (`CVEXPORT.cpy`) para migração de agência. Veja [Exportação e Importação](./export-import.md). |
| `CBIMPORT` | Batch COBOL | Importa e separa o arquivo multi-registro em arquivos sequenciais normalizados + log de erros. Veja [Exportação e Importação](./export-import.md). |
| `COBSWAIT` | Batch COBOL | Utilitário que chama o módulo Assembler `MVSWAIT` recebendo o tempo de espera em centésimos de segundo via `PARM`. |
| `CSUTLDTC` | Sub-rotina COBOL | Utilitário de validação de datas invocando a API LE `CEEDAYS` (usado por programas online e batch). |

### Programas Assembler (`app/asm/` e `app/maclib/`)

| Programa | Macro Associada | Função |
| :--- | :--- | :--- |
| `MVSWAIT.asm` | `ASMWAIT.mac` | Controle de temporização (`STIMER WAIT`) para pausar steps batch. |
| `COBDATFT.asm` | `COCDATFT.mac` | Conversão de formatos de data chamada a partir de programas COBOL. |

---

## PROCs e JCLs Auxiliares (`app/proc/` e `app/jcl/`)

### Procedimentos Catalogados (`app/proc/`)

- **`REPROC.prc`**: procedimento reutilizável para carga/cópia de arquivos VSAM com `IDCAMS REPRO` e controle em `app/ctl/REPROCT.ctl`.
- **`TRANREPT.prc`**: procedimento executado pelo job `TRANREPT` (e submetido dinamicamente pela tela CICS `CR00` / `CORPT00C`) para ordenar transações por período e executar `CBTRN03C`.

### JCLs Adicionais e Utilitários (`app/jcl/`)

| JCL | Finalidade |
| :--- | :--- |
| `READACCT`, `READCARD`, `READCUST`, `READXREF` | Jobs de leitura e impressão de diagnóstico usando `CBACT01C`, `CBACT02C`, `CBCUS01C` e `CBACT03C`. |
| `PRTCATBL`, `DALYREJS`, `REPTFILE`, `DEFCUST` | Jobs de apoio para impressão/definição de arquivos de saldo, rejeições diárias, relatórios e cluster de clientes. |
| `CBADMCDJ` | Utilitário de administração/definição CSD em batch. |
| `ESDSRRDS` | Cria e carrega datasets VSAM **ESDS** (`NONINDEXED`) e **RRDS** (`NUMBERED`) de 80 bytes para testes de tipos adicionais de VSAM. |
| `FTPJCL` | Exemplo de transferência de arquivos via utilitário FTP em batch. |
| `TXT2PDF1` | Exemplo de conversão de relatórios texto para formato PDF em batch. |
| `INTRDRJ1`, `INTRDRJ2` | Demonstração de encadeamento de jobs usando o **Internal Reader** (`INTRDR`) via `IEBGENER`. |
| `CBEXPORT`, `CBIMPORT` | Jobs de exportação e importação multi-registro (ver [Exportação e Importação](./export-import.md)). |

---

## Agendamento de Jobs (Schedulers)

O diretório `app/scheduler/` fornece definições reais de orquestração para dois agendadores amplamente utilizados em mainframes:

### Control-M (`app/scheduler/CardDemo.controlm`)

Define o grafo de dependências (DAG) organizado em pastas e *Smart Folders*:
- **`DAILY-TransactionBackup`**: encadeia `CLOSEFIL` → `TRANBKP` → `WAITSTEP` → `OPENFIL`.
- **`WEEKLY-TransactionTypesDBRefresh`**: executa `MNTTRDB2` e inclui os *Smart Folders* `WEEKLY-DisclosureGroupsRefresh` e `WEEKLY-TransactionTypesDBRefresh`.
- **`MONTHLY-InterestCalculation`**: agenda o ciclo mensal de cálculo de juros (`INTCALC`).

### CA-7 (`app/scheduler/CardDemo.ca7`)

Contém listagens de definição de jobs (`LJOB`) e encadeamento de triggers para o sistema `CARDDEMO`, ilustrando requisitos de predecessores e disparo automático de jobs subsequentes.
