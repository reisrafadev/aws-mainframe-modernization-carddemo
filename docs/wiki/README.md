# CardDemo — Wiki de Documentação

Bem-vindo à documentação completa do **AWS Mainframe Modernization CardDemo**, uma aplicação mainframe de referência para gerenciamento de cartões de crédito construída em COBOL, CICS, VSAM e JCL, com módulos opcionais em DB2, IMS DB e IBM MQ.

Esta wiki consolida a arquitetura, os fluxos funcionais e técnicos, o modelo de dados, os processos batch, o subsistema de exportação/importação, as extensões opcionais e os workflows de compilação presentes neste repositório.

## Índice da Wiki

| Página | Descrição |
| :--- | :--- |
| [Visão Geral e Instalação](./overview.md) | Propósito do CardDemo, stack tecnológica (core e opcional), perfis de usuário, estrutura do repositório e passo a passo de instalação no mainframe. |
| [Processamento Online (CICS)](./online-cics.md) | Arquitetura pseudo-conversacional, COMMAREA (`COCOM01Y`), mapas BMS, fluxos de telas (Usuário e Admin), inventário das 24 transações CICS e definições CSD. |
| [Processamento Batch (JCL & COBOL)](./batch-processing.md) | Sequência de execução batch diária/mensal, programas COBOL e Assembler, catálogo de JCLs e PROCs, geração de extratos, utilitários e schedulers (Control-M / CA-7). |
| [Arquitetura de Dados](./data-architecture.md) | Modelo de entidades e relacionamentos, datasets VSAM (KSDS, AIX/PATH, ESDS, RRDS), bases GDG, catálogo completo de copybooks e formatos EBCDIC/ASCII/COMP/COMP-3. |
| [Exportação e Importação (`CBEXPORT` / `CBIMPORT`)](./export-import.md) | Subsistema de migração de dados de agência, layout multi-registro `CVEXPORT.cpy` (500 bytes com `REDEFINES`), fluxos JCL, estatísticas e tratamento de erros. |
| [Extensões Opcionais (IMS, DB2, MQ)](./extensions.md) | Módulos opcionais: Autorizações de Cartão (IMS DB + DB2 + MQ), Gestão de Tipos de Transação (DB2) e Extração de Contas (VSAM + MQ). |
| [Build, Compilação e Tooling](./build-tooling.md) | JCLs e PROCs de compilação (`samples/`), ordem de build (BMS, COBOL, CICS, DB2, IMS/MQ), scripts de automação (`scripts/`) e pacotes AWS M2 (`samples/m2/`). |
| [Glossário](./glossary.md) | Glossário de termos, siglas e conceitos mainframe utilizados no CardDemo. |

## Visão Rápida da Arquitetura

```mermaid
flowchart LR
    User["Usuário / Admin (3270)"] --> CICS["CICS Online (CC00..CU03)"]
    MQClient["Cliente MQ / POS"] --> MQ["IBM MQ"]
    MQ --> CICSExt["Extensões CICS (CP00, CDRD, CDRA)"]
    CICS --> VSAM[("VSAM KSDS + AIX")]
    CICS --> DB2[("DB2 (Opcional)")]
    CICSExt --> IMS[("IMS DB HIDAM (Opcional)")]
    CICSExt --> DB2
    CICSExt --> VSAM
    CICS -- "Internal Reader (CORPT00C)" --> Batch["Processamento Batch (JCL / COBOL)"]
    Scheduler["Control-M / CA-7"] --> Batch
    Batch --> VSAM
    Batch --> GDG[("GDG / Datasets PS")]
    Batch --> DB2
    Batch --> IMS
```

## Referências Rápidas no Repositório

- **README principal**: [`README.md`](../../README.md)
- **Código-fonte legado**: [`app/`](../../app)
- **Diagramas e telas**: [`diagrams/`](../../diagrams)
- **Exemplos de compilação e runtimes AWS M2**: [`samples/`](../../samples)
- **Scripts auxiliares de upload/compilação/submissão**: [`scripts/`](../../scripts)
