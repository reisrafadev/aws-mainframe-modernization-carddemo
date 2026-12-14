# Glossário

[← Voltar ao Índice](./README.md)

Referência rápida dos principais termos, siglas e conceitos mainframe utilizados no **CardDemo**.

| Termo / Sigla | Definição |
| :--- | :--- |
| **AIX (Alternate Index)** | Índice secundário sobre um cluster VSAM KSDS que permite acesso por uma chave alternativa (ex.: `CARDAIX` indexa cartões por número de conta). |
| **AWS M2** | **AWS Mainframe Modernization** — serviço gerenciado da AWS para migração, replatforming (Micro Focus / Blu Age / UniKix) e modernização de aplicações mainframe. |
| **BMS (Basic Mapping Support)** | Interface do CICS para definir layouts de telas de terminais 3270 (`app/bms/`), gerando mapas físicos (tela) e copybooks simbólicos (`app/cpy-bms/`). |
| **BMP (Batch Message Processing)** | Modo de execução de programas batch no IMS que acessam bancos IMS online simultaneamente a transações CICS/IMS. |
| **CA-7** | Agendador corporativo de jobs batch mainframe (`app/scheduler/CardDemo.ca7`). |
| **CEDA / CECI / CEMT** | Transações administrativas do CICS: `CEDA` (definir/instalar recursos no CSD), `CECI` (executar comandos CICS interativamente) e `CEMT` (consultar/alterar estado de recursos, como `NEWCOPY`). |
| **CICS** | **Customer Information Control System** — monitor transacional online da IBM responsável pelas 24 transações interativas e MQ do CardDemo. |
| **COBOL** | **Common Business-Oriented Language** — linguagem principal de negócios dos programas online e batch do CardDemo. |
| **COMMAREA** | Área de comunicação em memória usada no CICS para passar estado entre transações pseudo-conversacionais (`app/cpy/COCOM01Y.cpy`). |
| **COMP / COMP-3** | Formatos numéricos compactos em COBOL: `COMP` armazena inteiros em binário puro (2, 4 ou 8 bytes) e `COMP-3` usa *Packed Decimal* (2 dígitos por byte + nibble de sinal). |
| **Control-M** | Agendador de workflows batch baseado em DAGs e condições de entrada/saída (`app/scheduler/CardDemo.controlm`). |
| **Copybook** | Arquivo de inclusão COBOL (`COPY <nome>`) que define layouts de registros, tabelas ou áreas compartilhadas (`app/cpy/`). |
| **CSD (CICS System Definition)** | Repositório de definições de recursos CICS (arquivos, mapas, programas, transações, conexões DB2/MQ), mantido via `DFHCSDUP` ou `CEDA` (`app/csd/CARDDEMO.CSD`). |
| **DB2** | Sistema gerenciador de banco de dados relacional da IBM para z/OS, usado nas extensões de tipos de transação (`TRANSACTION_TYPE`) e fraudes (`AUTHFRDS`). |
| **DBD (Database Description)** | Definição física da estrutura hierárquica de um banco IMS DB (ex.: `DBPAUTP0.dbd`, `DBPAUTX0.dbd`). |
| **DCLGEN (`.dcl`)** | Arquivo gerado pelo DB2 contendo o comando `DECLARE TABLE` e a estrutura de variáveis host COBOL correspondentes. |
| **EBCDIC** | **Extended Binary Coded Decimal Interchange Code** — codificação de caracteres padrão de mainframes IBM (massa de dados em `app/data/EBCDIC/`). |
| **ESDS (Entry-Sequenced Data Set)** | Tipo de arquivo VSAM sem índice primário, no qual registros são gravados em ordem de chegada (`NONINDEXED` em `ESDSRRDS.jcl`). |
| **FB / FBA / VB** | Formatos de registro de datasets z/OS: *Fixed Blocked* (`FB`), *Fixed Blocked with ASA carriage control* (`FBA`) e *Variable Blocked* (`VB`). |
| **GDG (Generation Data Group)** | Grupo de datasets versionados automaticamente por gerações relativas (`(+1)`, `(0)`, `(-1)`), definidos em `DEFGDGB.jcl` e `DEFGDGD.jcl`. |
| **HIDAM** | **Hierarchical Indexed Direct Access Method** — organização de banco IMS DB que combina índice primário com acesso direto aos segmentos (usado em `DBPAUTP0`). |
| **HLQ (High Level Qualifier)** | Prefixo de alto nível dos nomes de datasets z/OS (padrão `AWS.M2` no CardDemo). |
| **IBM MQ** | Middleware de mensageria assíncrona baseada em filas, usado nas extensões de autorizações (`CP00`) e extração de contas (`CDRD`/`CDRA`). |
| **IDCAMS** | Utilitário *Access Method Services* do z/OS usado em JCL para definir, deletar, copiar (`REPRO`) e listar (`LISTCAT`) clusters VSAM e bases GDG. |
| **IMS DB** | **Information Management System Database** — banco de dados hierárquico da IBM usado na extensão de autorizações pendentes. |
| **INTRDR (Internal Reader)** | Recurso do JES que permite a um programa (como `CORPT00C` no CICS) ou a um job batch (`INTRDRJ1`) submeter outro JCL dinamicamente. |
| **JCL (Job Control Language)** | Linguagem de scripts do z/OS que define jobs, steps, programas executados e alocação de datasets (`app/jcl/`). |
| **KSDS (Key-Sequenced Data Set)** | Tipo de arquivo VSAM indexado por chave primária (e opcionalmente chaves alternativas AIX), base de armazenamento principal do CardDemo. |
| **LRECL** | *Logical Record Length* — tamanho lógico em bytes de cada registro de um dataset (ex.: 500 para `CUSTDATA`, 300 para `ACCTDATA`). |
| **NEWCOPY** | Comando `CEMT SET PROG(...) NEWCOPY` que instrui o CICS a carregar a versão recém-compilada de um programa ou mapa BMS sem reiniciar a região. |
| **OCCURS / REDEFINES** | Cláusulas COBOL para vetores/tabelas de tamanho fixo ou variável (`OCCURS`) e sobreposição de múltiplos layouts na mesma área de memória (`REDEFINES`, amplamente usada em `CVEXPORT.cpy`). |
| **PATH** | Objeto VSAM que associa um índice alternativo (`AIX`) ao cluster base KSDS para acesso por programas COBOL/CICS. |
| **PDS (Partitioned Data Set)** | Dataset z/OS composto por membros nomeados, equivalente a um diretório para armazenar códigos-fonte COBOL, JCL, BMS e copybooks. |
| **PS (Physical Sequential)** | Dataset sequencial plano (`.PS`), usado como entrada/saída batch e carga inicial de arquivos VSAM. |
| **PSB / PCB** | **Program Specification Block** (`PSB`) e **Program Communication Block** (`PCB`) definem quais bancos e segmentos IMS um programa pode acessar e com quais permissões. |
| **RACF** | **Resource Access Control Facility** — subsistema de segurança do z/OS para autenticação e controle de acesso a recursos. |
| **RRDS (Relative Record Data Set)** | Tipo de arquivo VSAM acessado por número de slot relativo (`NUMBERED` em `ESDSRRDS.jcl`). |
| **SQLCA** | **SQL Communication Area** — estrutura COBOL preenchida pelo DB2 após cada instrução SQL com `SQLCODE` e diagnósticos de erro. |
| **VSAM** | **Virtual Storage Access Method** — método de acesso a arquivos de alto desempenho do z/OS (suporta KSDS, ESDS, RRDS e LDS). |
| **Zoned Decimal** | Representação numérica decimal em EBCDIC com um dígito por byte e o sinal armazenado no nibble de zona do último byte (`PIC S9(10)V99`). |
