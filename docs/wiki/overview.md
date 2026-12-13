# Visão Geral e Instalação

[← Voltar ao Índice](./README.md)

## Propósito do CardDemo

O **CardDemo** é uma aplicação mainframe abrangente que simula um sistema de gerenciamento de cartões de crédito. Foi projetado especificamente para testar e demonstrar tecnologias da AWS e de parceiros em cenários de migração e modernização de mainframes, cobrindo:

- Descoberta e análise de aplicações legadas
- Avaliação e planejamento de migração (*assessment*)
- Definição de estratégia de modernização (replatforming, refactoring, augmentation)
- Testes de desempenho e carga
- Exposição de serviços e integração distribuída
- Criação e automação de testes

A aplicação incorpora intencionalmente diferentes estilos de codificação, formatos de dados e padrões mainframe para exercitar ferramentas de análise e transformação.

---

## Stack Tecnológica

### Tecnologias Core (Aplicação Base)

| Tecnologia | Papel no CardDemo |
| :--- | :--- |
| **COBOL** | Linguagem principal para programas online (CICS) e batch (`app/cbl/`). |
| **CICS** | Subsistema de processamento transacional online (24 transações no total). |
| **BMS (Basic Mapping Support)** | Definição de telas 3270 (`app/bms/` e copybooks gerados em `app/cpy-bms/`). |
| **VSAM (KSDS com AIX)** | Armazenamento indexado principal de contas, cartões, clientes, transações, usuários e tabelas auxiliares. |
| **JCL & PROC** | Scripts de execução batch (`app/jcl/`) e procedimentos reutilizáveis (`app/proc/`). |
| **RACF** | Controle de segurança (exemplos em `samples/jcl/RACFCMDS.jcl`). |
| **Assembler (HLASM)** | Utilitários de nível de sistema (`app/asm/`): `MVSWAIT` (temporizador para jobs batch) e `COBDATFT` (conversão de formato de data), com macros em `app/maclib/`. |

### Tecnologias Opcionais (Módulos de Extensão)

| Tecnologia | Papel no CardDemo |
| :--- | :--- |
| **DB2** | Banco relacional para gestão de tipos/categorias de transação e rastreamento de fraudes (`AUTHFRDS`). |
| **IMS DB** | Banco hierárquico (HIDAM) para armazenamento de autorizações pendentes (`DBPAUTP0` / `DBPAUTX0`). |
| **IBM MQ** | Mensageria assíncrona para solicitações/respostas de autorização e consulta de data/conta. |
| **Utilitários JCL** | FTP (`FTPJCL`), conversão texto-para-PDF (`TXT2PDF1`), DB2 LOAD/UNLOAD (`DSNTEP4`, `DSNTIAUL`), IMS LOAD/UNLOAD e Internal Reader (`INTRDR`). |
| **Formatos e Estruturas Avançadas** | `COMP`, `COMP-3`, Zoned Decimal (signed/unsigned), VSAM `ESDS`/`RRDS`, `GDG`, `PDS`, `REDEFINES`, `OCCURS`, formatos `FB`, `VB` e `FBA`. |
| **Schedulers** | Definições de agendamento para **Control-M** (`app/scheduler/CardDemo.controlm`) e **CA-7** (`app/scheduler/CardDemo.ca7`). |

---

## Perfis de Usuário

A aplicação suporta dois papéis controlados pelo arquivo `USRSEC` (`CSUSR01Y.cpy`, campo `SEC-USR-TYPE`):

- **Usuário Regular (`U`)**: Acessa o Menu Principal (`CM00`) para consultar/atualizar contas, listar/consultar/atualizar cartões, listar/consultar/adicionar transações, emitir relatórios, realizar pagamento de faturas e consultar autorizações pendentes (quando o módulo opcional está instalado).
- **Administrador (`A`)**: Acessa o Menu Administrativo (`CA00`) para gerenciar usuários de segurança (listar, adicionar, atualizar, excluir) e manter tipos de transação no DB2 (quando o módulo DB2 está instalado).

### Credenciais Padrão (Dados de Exemplo)

| Perfil | Transação Inicial | User ID | Senha |
| :--- | :--- | :--- | :--- |
| **Administrador** | `CC00` | `ADMIN001` | `PASSWORD` |
| **Usuário Regular** | `CC00` | `USER0001` | `PASSWORD` |

---

## Estrutura de Diretórios do Repositório

```text
aws-mainframe-modernization-carddemo/
├── README.md                          # Documentação principal e inventário
├── diagrams/                          # Diagramas de fluxo, modelos DB2/IMS e capturas de tela
├── docs/wiki/                         # Esta documentação estruturada em páginas
├── samples/
│   ├── jcl/                           # JCLs de exemplo para compilação, RACF, LISTCAT, SORT
│   ├── proc/                          # PROCs de compilação (BUILDBAT, BUILDBMS, BUILDONL, BLDCIDB2)
│   └── m2/                            # Pacotes de runtime AWS M2 (Micro Focus e UniKix)
├── scripts/                           # Scripts shell/awk para upload FTP, compilação e submissão JES
└── app/
    ├── asm/                           # Programas Assembler (COBDATFT, MVSWAIT)
    ├── bms/                           # Definições de telas BMS
    ├── catlg/                         # Saída LISTCAT de referência
    ├── cbl/                           # Programas COBOL (online e batch)
    ├── cpy/                           # Copybooks de dados e estruturas compartilhadas
    ├── cpy-bms/                       # Copybooks simbólicos gerados a partir dos mapas BMS
    ├── csd/                           # Definições de recursos CICS (CARDDEMO.CSD)
    ├── ctl/                           # Arquivos de controle (REPROCT.ctl)
    ├── data/
    │   ├── ASCII/                     # Massa de dados de exemplo em ASCII
    │   └── EBCDIC/                    # Massa de dados de exemplo em EBCDIC (datasets .PS)
    ├── jcl/                           # JCLs batch e utilitários
    ├── maclib/                        # Macros Assembler (ASMWAIT.mac, COCDATFT.mac)
    ├── proc/                          # PROCs batch (REPROC.prc, TRANREPT.prc)
    ├── scheduler/                     # Definições Control-M e CA-7
    ├── app-authorization-ims-db2-mq/  # Extensão opcional: Autorizações (IMS + DB2 + MQ)
    ├── app-transaction-type-db2/      # Extensão opcional: Tipos de Transação (DB2)
    └── app-vsam-mq/                   # Extensão opcional: Extração de Contas (VSAM + MQ)
```

---

## Guia de Instalação no Mainframe

### Pré-requisitos

- Ambiente mainframe (ou runtime compatível como AWS M2) com suporte a **CICS**, **VSAM** e **JCL**.
- Opcionalmente: **DB2**, **IMS DB** e **IBM MQ** para os módulos de extensão.
- Ferramenta de transferência de arquivos entre estação local e mainframe (ex.: `$INDFILE`, FTP/tnftp).

### Passo 1 — Criar os PDSs de Código-Fonte

Defina um High Level Qualifier (HLQ — padrão `AWS.M2`) e aloque os datasets abaixo:

| HLQ | Nome do Dataset | Formato | LRECL |
| :--- | :--- | :--- | ---: |
| `AWS.M2` | `CARDDEMO.JCL` | `FB` | 80 |
| `AWS.M2` | `CARDDEMO.PROC` | `FB` | 80 |
| `AWS.M2` | `CARDDEMO.CBL` | `FB` | 80 |
| `AWS.M2` | `CARDDEMO.CPY` | `FB` | 80 |
| `AWS.M2` | `CARDDEMO.BMS` | `FB` | 80 |
| `AWS.M2` | `CARDDEMO.ASM` | `FB` | 80 |
| `AWS.M2` | `CARDDEMO.MACLIB` | `FB` | 80 |

### Passo 2 — Fazer Upload do Código-Fonte e dos Dados de Exemplo

1. Envie os diretórios de código-fonte (`app/cbl`, `app/cpy`, `app/bms`, `app/jcl`, `app/proc`, `app/asm`, `app/maclib`) para os PDSs correspondentes.
2. Envie os arquivos EBCDIC de `app/data/EBCDIC/` em **modo binário** para preservar a codificação e os campos compactados:

| Dataset Sequencial (`.PS`) | Descrição | Copybook | Formato | LRECL |
| :--- | :--- | :--- | :--- | ---: |
| `AWS.M2.CARDDEMO.USRSEC.PS` | Segurança de usuários | `CSUSR01Y` | `FB` | 80 |
| `AWS.M2.CARDDEMO.ACCTDATA.PS` | Contas | `CVACT01Y` | `FB` | 300 |
| `AWS.M2.CARDDEMO.CARDDATA.PS` | Cartões de crédito | `CVACT02Y` | `FB` | 150 |
| `AWS.M2.CARDDEMO.CUSTDATA.PS` | Clientes | `CVCUS01Y` | `FB` | 500 |
| `AWS.M2.CARDDEMO.CARDXREF.PS` | Referência cruzada Cliente/Conta/Cartão | `CVACT03Y` | `FB` | 50 |
| `AWS.M2.CARDDEMO.DALYTRAN.PS.INIT` | Registro inicial de transações | `CVTRA06Y` | `FB` | 350 |
| `AWS.M2.CARDDEMO.DALYTRAN.PS` | Transações diárias para postagem | `CVTRA06Y` | `FB` | 350 |
| `AWS.M2.CARDDEMO.DISCGRP.PS` | Grupos de taxas/juros (*Disclosure Groups*) | `CVTRA02Y` | `FB` | 50 |
| `AWS.M2.CARDDEMO.TRANCATG.PS` | Categorias de transação | `CVTRA04Y` | `FB` | 60 |
| `AWS.M2.CARDDEMO.TRANTYPE.PS` | Tipos de transação | `CVTRA03Y` | `FB` | 60 |
| `AWS.M2.CARDDEMO.TCATBALF.PS` | Saldos por categoria de transação | `CVTRA01Y` | `FB` | 50 |

### Passo 3 — Inicializar VSAMs, GDGs e (Opcional) DB2

Execute os JCLs na sequência abaixo:

| Ordem | Job | Finalidade | Módulo Opcional |
| :---: | :--- | :--- | :--- |
| 1 | `DUSRSECJ` | Cria e carrega o VSAM de segurança de usuários (`USRSEC`) | — |
| 2 | `CLOSEFIL` | Fecha arquivos abertos na região CICS | — |
| 3 | `ACCTFILE` | Define e carrega o cluster VSAM de contas | — |
| 4 | `CARDFILE` | Define e carrega o cluster VSAM de cartões + AIX por conta | — |
| 5 | `CUSTFILE` | Define e carrega o cluster VSAM de clientes | — |
| 6 | `XREFFILE` | Define e carrega o cluster VSAM de referência cruzada + AIX por conta | — |
| 7 | `CREADB21` | Cria banco e tabelas DB2 do CardDemo e carrega dados | DB2: Transaction Type Mgmt |
| 8 | `TRANFILE` | Define e carrega o cluster VSAM de transações + AIX por timestamp | — |
| 9 | `TRANEXTR` | Extrai tipos e categorias de transação do DB2 | DB2: Transaction Type Mgmt |
| 10 | `DISCGRP` | Define e carrega o VSAM de grupos de taxas | — |
| 11 | `TCATBALF` | Define e carrega o VSAM de saldos por categoria | — |
| 12 | `TRANCATG` | Define e carrega o VSAM de categorias de transação | — |
| 13 | `TRANTYPE` | Define e carrega o VSAM de tipos de transação | — |
| 14 | `OPENFIL` | Reabre os arquivos VSAM na região CICS | — |
| 15 | `DEFGDGB` | Define as 6 bases GDG do núcleo da aplicação | — |
| 16 | `DEFGDGD` | Define bases GDG adicionais usadas com DB2 | DB2: Transaction Type Mgmt |

### Passo 4 — Compilar Mapas BMS e Programas COBOL

Compile os mapas BMS primeiro (para gerar os copybooks simbólicos) e, em seguida, os programas COBOL online e batch utilizando os JCLs/PROCs em `samples/`. Veja o guia completo em [Build, Compilação e Tooling](./build-tooling.md).

### Passo 5 — Configurar e Instalar Recursos no CICS

1. **Opção recomendada**: importe `app/csd/CARDDEMO.CSD` via utilitário `DFHCSDUP`.
2. **Opção manual via `CEDA`**:

```text
DEFINE LIBRARY(COM2DOLL) GROUP(CARDDEMO) DSNAME01(&HLQ..LOADLIB)
DEFINE PROGRAM(COSGN00C) GROUP(CARDDEMO) DA(ANY) TRANSID(CC00) DESCRIPTION(LOGIN)
DEFINE TRANSACTION(CC00) GROUP(CARDDEMO) PROGRAM(COSGN00C) TASKDATAL(ANY)
```

3. Instale o grupo/recursos e execute `NEWCOPY` para carregar versões compiladas:

```text
CEDA INSTALL GROUP(CARDDEMO)
CEMT SET PROG(CO*) NEWCOPY
```

4. Inicie a aplicação digitando **`CC00`** em um terminal 3270 conectado à região CICS.
