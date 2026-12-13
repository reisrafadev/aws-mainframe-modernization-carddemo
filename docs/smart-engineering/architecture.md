# Arquitetura

## Arquitetura de Alto Nível

O CardDemo é uma aplicação mainframe abrangente que simula um sistema de gerenciamento de cartões de crédito, projetada para demonstrar padrões de modernização e migração de aplicações mainframe para ambientes em nuvem. A arquitetura segue um modelo híbrido que combina processamento online em tempo real através do CICS com processamento em lote batch para operações de volume e manutenção de dados. A aplicação integra múltiplas tecnologias mainframe (COBOL, VSAM, JCL, RACF) com sistemas modernos (DB2, IMS, MQ, AWS), criando um ambiente realista para testes de migração e modernização.

### Componentes Principais

- **Camada de Apresentação Online (CICS)**: Implementa a interface de usuário interativa através de transações CICS com mapas BMS (Basic Mapping Support). Fornece funcionalidades de autenticação (COSGN00C), menus de navegação (COMEN01C, COADM01C), gerenciamento de contas (COACCT01, COACTUPC), cartões de crédito (COCRDLIC, COCRDSLC), transações (COTRN00C, COTRN01C, COTRN02C) e administração de usuários (COUSR00C, COUSR01C, COUSR02C, COUSR03C). Integra-se com filas MQ para processamento assíncrono de requisições de autorização e consultas de dados.

- **Camada de Processamento Batch**: Executa operações em lote para inicialização de dados, processamento de transações, cálculo de juros, geração de relatórios e manutenção de arquivos. Inclui jobs de gerenciamento de ciclo de vida de arquivos VSAM (ACCTFILE, CARDFILE, CUSTFILE, TRANFILE, XREFFILE), processamento de transações (POSTTRAN, COMBTRAN, INTCALC), geração de relatórios (CREASTMT, TRANREPT, PRTCATBL) e operações de backup/restauração (TRANBKP, REPRTEST).

- **Camada de Acesso a Dados - VSAM**: Armazena dados mestres em arquivos VSAM indexados (KSDS - Keyed Sequential Data Sets) com índices alternativos (AIX) para otimização de consultas. Inclui arquivos de contas (ACCTDATA), cartões (CARDDATA), clientes (CUSTDATA), transações (TRANSACT), referência cruzada (CARDXREF), tipos de transação (TRANTYPE), categorias de transação (TRANCATG), saldos por categoria (TCATBALF) e grupos de divulgação (DISCGRP).

- **Camada de Acesso a Dados - DB2**: Fornece armazenamento relacional para dados de referência e autorização de transações. Inclui tabelas de tipos de transação (TRANSACTION_TYPE), categorias de transação (TRANSACTION_TYPE_CATEGORY) e registros de fraude de autorização (AUTHFRDS). Integra-se com programas COBOL através de SQL embarcado estático com pré-compilação DB2.

- **Camada de Acesso a Dados - IMS**: Gerencia dados hierárquicos de autorizações pendentes de cartão de crédito através de bancos de dados IMS (PAUTDB, PADFL, PASFL). Armazena estruturas de autorização com segmentos raiz (PAUTSUM0) e filhos (PAUTDTL1) para rastreamento de transações de autorização em tempo real.

- **Camada de Integração de Mensagens (MQ)**: Implementa padrões de processamento assíncrono através de filas IBM MQ para comunicação entre sistemas. Suporta requisições de consulta de data (CODATE01), detalhes de conta (COACCT01) e decisões de autorização (COPAUA0C) com correlação de mensagens e tratamento de erros.

- **Camada de Segurança e Autenticação**: Gerencia controle de acesso através de arquivo VSAM de segurança de usuários (USRSEC) com suporte a dois tipos de usuários (Regular e Admin). Integra-se com RACF para controle de recursos e permissões no ambiente mainframe.

- **Camada de Utilitários e Suporte**: Fornece programas auxiliares para compilação (CICCMP, CIDBCMP, CNJBATMP, CBLDBMS), gerenciamento de recursos CICS (CBADMCDJ, OPENFIL, CLOSEFIL), manipulação de dados (CBEXPORT, CBIMPORT), conversão de formatos (TXT2PDF1) e operações de manutenção de banco de dados (CREADB2, MNTTRDB2).

### Relacionamento entre Componentes

A arquitetura implementa um fluxo de dados integrado onde as transações online CICS consultam e atualizam dados em arquivos VSAM e tabelas DB2, enquanto os processos batch executam operações de volume, consolidação e relatórios. Os programas batch utilizam copybooks compartilhados (CVACT01Y, CVACT02Y, CVACT03Y, CVTRA05Y) para garantir consistência de formato de dados entre camadas. A integração com MQ permite que sistemas externos consultem dados através de filas de requisição/resposta, enquanto o IMS gerencia dados de autorização em tempo real com suporte a transações distribuídas.

Os programas CICS utilizam a área de comunicação compartilhada (COCOM01Y) para manter contexto entre transações, permitindo navegação fluida entre funcionalidades. Os jobs batch coordenam operações através de sequências JCL que fecham arquivos CICS antes de operações de manutenção e os reabrem após conclusão, garantindo integridade de dados. A camada de segurança valida todas as operações contra o arquivo USRSEC, diferenciando permissões entre usuários comuns e administradores.

### Diagrama de Arquitetura

```mermaid
graph TD
    A["Usuários Finais"] -->|Transações CICS| B["Camada de Apresentação CICS"]
    C["Sistemas Externos"] -->|Filas MQ| D["Camada de Integração MQ"]
    
    B -->|Consulta/Atualiza| E["Camada de Acesso a Dados VSAM"]
    B -->|SQL Embarcado| F["Camada DB2"]
    B -->|Operações DLI| G["Camada IMS"]
    D -->|Requisições| E
    D -->|Requisições| F
    D -->|Requisições| G
    
    E -->|Arquivos Indexados| H["Arquivos VSAM KSDS"]
    F -->|Tabelas Relacionais| I["Banco de Dados DB2"]
    G -->|Estruturas Hierárquicas| J["Bancos de Dados IMS"]
    
    K["Processos Batch"] -->|Inicialização/Manutenção| H
    K -->|Processamento de Volume| I
    K -->|Consolidação de Dados| J
    K -->|Geração de Relatórios| L["Arquivos de Saída"]
    
    B -->|Validação| M["Camada de Segurança RACF/USRSEC"]
    K -->|Validação| M
    
    N["Scripts de Automação"] -->|Orquestração| K
    N -->|Submissão JCL| O["Fila INTRDR"]
    O -->|Execução| K
```

### Dependências Externas

- **Tecnologias Mainframe**: COBOL (compilador IBM COBOL), CICS (subsistema de processamento de transações), VSAM (sistema de gerenciamento de arquivos indexados), JCL (linguagem de controle de jobs), RACF (controle de acesso de recursos), Assembler (para rotinas de suporte como COBDATFT).

- **Sistemas de Banco de Dados**: DB2 (banco de dados relacional com suporte a SQL embarcado), IMS (sistema de gerenciamento de banco de dados hierárquico com suporte a DLI), IDCAMS (utilitário para gerenciamento de estruturas VSAM).

- **Sistemas de Mensageria**: IBM MQ (Message Queue para processamento assíncrono com suporte a filas de requisição/resposta).

- **Utilitários e Ferramentas**: SDSF (System Display and Search Facility para submissão de comandos CICS), DFHCSDUP (utilitário de definição de recursos CICS), DFSRRC00 (controlador IMS para processamento em lote), SORT (utilitário de ordenação de dados), IEBGENER (utilitário de cópia de datasets), IEFBR14 (utilitário de alocação de datasets).

- **Plataformas de Integração**: AWS (para hospedagem de ambientes de modernização), Ensono (servidor remoto para execução de jobs via FTP), GnuCOBOL (compilador COBOL de código aberto para testes locais).

- **Bibliotecas e Frameworks**: Language Environment (LE) para suporte a rotinas de validação de data (CEEDAYS), DFHBMS (Basic Mapping Support para definição de telas CICS), DFHECP1$ (pré-processador CICS para programas COBOL).

### Restrições Técnicas

- **Requisitos de Plataforma**: Ambiente mainframe z/OS com subsistemas CICS, DB2, IMS e MQ configurados. Suporte a COBOL com extensões CICS/DB2/IMS. Acesso a utilitários mainframe padrão (IDCAMS, SORT, IEBGENER).

- **Considerações de Performance**: Arquivos VSAM utilizam índices alternativos (AIX) para otimizar consultas por campos secundários (ID de conta, timestamp). Processamento batch utiliza ordenação e consolidação de dados para minimizar I/O. Integração com MQ implementa timeouts e tratamento de erros para evitar bloqueios de transações.

- **Requisitos de Segurança**: Autenticação obrigatória através de arquivo USRSEC com suporte a dois níveis de acesso (Regular e Admin). Integração com RACF para controle de recursos e auditoria de operações. Validação de entrada em todas as transações CICS para prevenção de injeção de dados.

- **Considerações de Escalabilidade**: Arquivos VSAM suportam acesso compartilhado entre múltiplas regiões CICS. Processamento batch pode ser paralelizado através de múltiplos jobs JCL. Integração com DB2 permite distribuição de carga através de múltiplos subsistemas. Filas MQ suportam processamento assíncrono para desacoplamento de sistemas.

- **Limitações de Compatibilidade**: Copybooks COBOL utilizam convenções de nomenclatura específicas do mainframe (sufixos L, F, A, I, O para campos BMS). Estruturas de dados utilizam COMP/COMP-3 para otimização de espaço. Programas batch dependem de sequências JCL específicas para sincronização de operações.
