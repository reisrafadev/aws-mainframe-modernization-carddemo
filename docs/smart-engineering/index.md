# Visão Geral

## Resumo

O CardDemo é uma aplicação mainframe abrangente que simula um sistema completo de gerenciamento de cartões de crédito. Projetado para demonstrar tecnologias AWS e de parceiros em cenários de migração e modernização de mainframe, oferece um ambiente realista para testar abordagens de transformação digital. A aplicação integra múltiplas tecnologias mainframe (COBOL, CICS, VSAM, JCL, DB2, IMS) com componentes modernos (MQ, FTP, scripts de automação), fornecendo uma plataforma educacional e de demonstração para operações de cartão de crédito, incluindo autenticação de usuários, gerenciamento de contas e cartões, processamento de transações, cálculo de juros, geração de extratos e autorização de transações.

## Tecnologias

- **Linguagens de Programação**: COBOL, JCL (Job Control Language), Assembler, AWK, Bash
- **Plataforma Mainframe**: z/OS, CICS (Customer Information Control System), VSAM (Virtual Storage Access Method), IMS (Information Management System)
- **Bancos de Dados**: DB2, IMS DB, VSAM KSDS/ESDS/RRDS
- **Middleware e Integração**: IBM MQ (Message Queue), FTP
- **Ferramentas de Desenvolvimento**: DFHCSDUP (CICS System Definition), IDCAMS (VSAM utilities), DFSRRC00 (IMS utilities), BMS (Basic Mapping Support)
- **Segurança**: RACF (Resource Access Control Facility)
- **Infraestrutura**: AWS (para modernização), Ensono (mainframe remoto)

## Arquitetura

O CardDemo segue uma arquitetura em camadas típica de aplicações mainframe modernizadas:

**Camada de Apresentação**: Interface CICS com telas BMS (Basic Mapping Support) para interação com usuários, incluindo login, consulta de contas, gerenciamento de cartões, visualização de transações e autorização de pagamentos.

**Camada de Lógica de Negócio**: Programas COBOL CICS que implementam regras de negócio para operações de cartão de crédito, validação de dados, consultas em múltiplas fontes e orquestração de transações.

**Camada de Dados**: Múltiplos repositórios de dados incluindo arquivos VSAM (contas, cartões, clientes, transações), banco de dados DB2 (tipos de transação, categorias), banco de dados IMS (autorizações pendentes) e arquivos sequenciais para processamento em lote.

**Camada de Processamento em Lote**: Jobs JCL que executam operações de inicialização de dados, consolidação de transações, cálculo de juros, geração de relatórios e backup de dados.

**Camada de Integração**: Componentes MQ para comunicação assíncrona entre sistemas, FTP para transferência de dados e scripts de automação para orquestração de processos.

**Padrões de Design**: Utiliza padrões como COMMAREA para compartilhamento de contexto entre transações CICS, PCB (Program Communication Block) para acesso a bancos de dados IMS, DBRM para integração DB2, e índices alternativos (AIX) para otimização de consultas em VSAM.

## Fluxo do Sistema

```mermaid
graph TD
    A["Usuário Final"] -->|"Acesso CICS"| B["Tela de Login<br/>COSGN00C"]
    B -->|"Credenciais Válidas"| C{"Tipo de Usuário"}
    C -->|"Admin"| D["Menu Administrativo<br/>COADM01C"]
    C -->|"Regular"| E["Menu Principal<br/>COMEN01C"]
    
    D -->|"Gerenciar Usuários"| F["Listagem/Atualização<br/>COUSR00C-03C"]
    D -->|"Tipos de Transação"| G["Gerenciamento DB2<br/>COTRTLIC/COTRTUPC"]
    
    E -->|"Consultar Conta"| H["Visualizar Conta<br/>COACTVWC"]
    E -->|"Listar Cartões"| I["Cartões Associados<br/>COCRDLIC"]
    E -->|"Transações"| J["Listagem/Detalhes<br/>COTRN00C-02C"]
    E -->|"Pagamento"| K["Processar Pagamento<br/>COBIL00C"]
    
    H --> L["Arquivos VSAM<br/>ACCTDAT, CUSTDATA"]
    I --> L
    J --> L
    K --> L
    
    L -->|"Leitura/Escrita"| M["Banco de Dados"]
    M -->|"VSAM KSDS"| N["Contas, Cartões,<br/>Clientes, Transações"]
    M -->|"DB2"| O["Tipos de Transação,<br/>Categorias"]
    M -->|"IMS DB"| P["Autorizações<br/>Pendentes"]
    
    Q["Processamento Batch"] -->|"Jobs JCL"| R["Inicialização de Dados"]
    Q -->|"CBEXPORT/CBIMPORT"| S["Migração de Dados"]
    Q -->|"POSTTRAN"| T["Posting de Transações"]
    Q -->|"INTCALC"| U["Cálculo de Juros"]
    Q -->|"CREASTMT"| V["Geração de Extratos"]
    
    R --> N
    S --> N
    T --> N
    U --> N
    V -->|"Relatórios"| W["Saída em Texto/HTML"]
    
    X["Integração MQ"] -->|"Request/Response"| Y["Consulta de Contas<br/>COACCT01"]
    X -->|"Autorização"| Z["Decisão de Autorização<br/>COPAUA0C"]
    
    Y --> L
    Z --> L
    Z --> P
```

## Componentes Principais

**Programas CICS Online**:
- `COSGN00C`: Autenticação de usuários
- `COADM01C`: Menu administrativo
- `COMEN01C`: Menu principal para usuários regulares
- `COACTVWC`: Visualização de contas
- `COCRDLIC/COCRDSLC/COCRDUPC`: Gerenciamento de cartões
- `COTRN00C-02C`: Gerenciamento de transações
- `COBIL00C`: Processamento de pagamentos
- `COUSR00C-03C`: Gerenciamento de usuários
- `COPAUA0C/COPAUS0C-2C`: Autorização e visualização de autorizações pendentes
- `COTRTLIC/COTRTUPC`: Gerenciamento de tipos de transação (DB2)

**Programas Batch**:
- `CBACT01C-04C`: Processamento de contas e cálculo de juros
- `CBCUS01C`: Leitura de dados de clientes
- `CBEXPORT/CBIMPORT`: Exportação/importação de dados para migração
- `CBSTM03A/B`: Geração de extratos
- `CBTRN01C-03C`: Processamento e relatório de transações
- `CBPAUP0C`: Limpeza de autorizações expiradas
- `POSTTRAN`: Posting de transações diárias
- `INTCALC`: Cálculo de juros
- `CREASTMT`: Geração de extratos

**Estruturas de Dados (Copybooks)**:
- `CUSTREC`: Registro de cliente (500 bytes)
- `CVACT01Y`: Registro de conta (300 bytes)
- `CVACT02Y`: Registro de cartão (150 bytes)
- `CVACT03Y`: Referência cruzada cartão-conta (50 bytes)
- `CVTRA05Y`: Registro de transação (350 bytes)
- `CVTRA03Y-04Y`: Tipos e categorias de transação
- `COCOM01Y`: Área de comunicação compartilhada CICS
- `CIPAUDTY/CIPAUSMY`: Estruturas IMS para autorizações

**Arquivos de Dados**:
- `CUSTDATA.VSAM.KSDS`: Dados mestres de clientes
- `ACCTDATA.VSAM.KSDS`: Dados mestres de contas
- `CARDDATA.VSAM.KSDS`: Dados mestres de cartões
- `CARDXREF.VSAM.KSDS`: Referência cruzada cartão-conta
- `TRANSACT.VSAM.KSDS`: Transações processadas
- `USRSEC.VSAM.KSDS`: Segurança de usuários
- Tabelas DB2: `TRANSACTION_TYPE`, `TRANSACTION_TYPE_CATEGORY`, `AUTHFRDS`
- Bancos de Dados IMS: `PAUTDB` (autorizações), `PADFL`/`PASFL` (dados de autorização)

**Jobs Batch Críticos**:
- `CUSTFILE/ACCTFILE/CARDFILE/TRANFILE`: Inicialização de arquivos VSAM
- `CBADMCDJ`: Configuração de recursos CICS
- `CREADB2`: Criação de banco de dados DB2
- `DEFGDGB/DEFGDGD`: Definição de Grupos de Dados Geracionais
- `POSTTRAN`: Posting de transações diárias
- `INTCALC`: Cálculo de juros
- `CREASTMT`: Geração de extratos

## Pontos de Entrada

**Interface de Usuário Online**:
- Transação `CC00`: Login do sistema (COSGN00C)
- Transação `CCAD`: Menu administrativo (COADM01C)
- Transações `CCT1-CCT4`: Menus de usuário e operações específicas
- Transações `CDRD/CDRA`: Consultas via MQ (COACCT01, CODATE01)

**Processamento em Lote**:
- Jobs JCL para inicialização de dados (CUSTFILE, ACCTFILE, CARDFILE, TRANFILE)
- Jobs de processamento diário (POSTTRAN, INTCALC, CREASTMT)
- Jobs de manutenção (CBPAUP0J, TRANEXTR, MNTTRDB2)
- Jobs de migração (CBEXPORT, CBIMPORT)

**APIs e Interfaces Externas**:
- Filas MQ para requisições de consulta de contas e autorização
- FTP para transferência de dados e submissão de jobs
- Scripts de automação para orquestração de processos

## Dependências

**Sistemas Externos**:
- IBM CICS: Subsistema de processamento de transações online
- IBM DB2: Banco de dados relacional para dados de referência
- IBM IMS: Banco de dados hierárquico para autorizações pendentes
- IBM MQ: Middleware de mensageria para integração assíncrona
- z/OS: Sistema operacional mainframe

**Bibliotecas e Utilitários**:
- COBOL Runtime: Suporte a execução de programas COBOL
- IDCAMS: Utilitário para gerenciamento de VSAM
- DFSRRC00: Controlador IMS para processamento em lote
- DFHCSDUP: Utilitário de definição de recursos CICS
- SORT: Utilitário de ordenação de dados
- FTP: Protocolo de transferência de arquivos

**Dependências de Dados**:
- Arquivos sequenciais de entrada (custdata.txt, carddata.txt, etc.)
- Definições de banco de dados (DBD, PSB para IMS)
- Planos e pacotes DB2 pré-compilados
- Definições de recursos CICS (mapsets, programas, transações)

**Infraestrutura**:
- Servidor mainframe z/OS com CICS, DB2 e IMS configurados
- Espaço em disco para VSAM, GDGs e datasets de trabalho
- Conectividade FTP para automação remota
- Acesso SSH para tunelamento de conexões
