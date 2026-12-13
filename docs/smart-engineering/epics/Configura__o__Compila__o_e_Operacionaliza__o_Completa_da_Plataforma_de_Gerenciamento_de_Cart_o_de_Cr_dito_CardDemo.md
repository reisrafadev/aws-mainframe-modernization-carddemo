# Configuração, Compilação e Operacionalização Completa da Plataforma de Gerenciamento de Cartão de Crédito CardDemo

## Descrição
Este epic representa a implementação completa e integrada da plataforma de gerenciamento de cartão de crédito CardDemo em um ambiente mainframe CICS com integração DB2. Abrange todas as atividades necessárias para transformar uma aplicação de demonstração em um sistema operacional pronto para produção, desde a configuração inicial da infraestrutura até a operacionalização contínua com suporte a transações de cartão de crédito.

**Objetivos de Negócio:**
- Estabelecer uma plataforma de gerenciamento de cartão de crédito robusta e confiável no mainframe que simule cenários reais de migração e modernização
- Demonstrar capacidades de AWS e tecnologias parceiras para modernização de aplicações mainframe
- Garantir integridade de dados, conformidade regulatória (LGPD) e continuidade operacional
- Automatizar processos de compilação, implantação e gerenciamento de configurações
- Manter rastreabilidade completa de versões de código e histórico de alterações

**Escopo de Funcionalidade:**

1. **Configuração de Infraestrutura e Recursos CICS:**
   - Definição completa de 13 programas COBOL CICS no CSD (CICS System Definition)
   - Configuração de 16 mapsets BMS (Basic Mapping Support) para interfaces de usuário
   - Mapeamento de 6 transações CICS (CC00, CCAD, CCT1-CCT4) para funcionalidades específicas
   - Definição de recursos CICS com permissões dinâmicas (DA(ANY), TASKDATAL(ANY))
   - Configuração de LOADLIB com nome lógico COM2DOLL para acesso a programas compilados

2. **Compilação e Gerenciamento de Código:**
   - Compilação automatizada de programas COBOL com integração CICS e DB2
   - Compilação de mapsets BMS com geração de copybooks COBOL correspondentes
   - Injeção automática de informações de versão em código-fonte (Ver: CardDemo_v2.0-<revisioncount> Date: <timestamp>)
   - Recarregamento dinâmico de programas no CICS via comando CEMT SET PROG NEWCOPY sem interrupção de serviço
   - Suporte a múltiplos tipos de arquivo (COBOL .cbl, JCL .jcl, BMS .bms, Python .py) com sintaxe de comentário apropriada
   - Sincronização de módulos com mainframe via FTP com validação de conectividade de túnel

3. **Gerenciamento de Banco de Dados e Estruturas de Dados:**
   - Criação e inicialização do banco de dados DB2 CARDDEMO com tabelas para contas, cartões, clientes e transações
   - Definição de 6 Grupos de Dados Geracionais (GDG) para backup e histórico de transações
   - Criação de arquivos VSAM KSDS para categorias de transações (TRANCATG) e saldos por categoria (TCATBALF)
   - Configuração de SHAREOPTIONS(2 3) para permitir múltiplos leitores simultâneos com controle de concorrência
   - Backup automatizado de dados com retenção de 5 gerações e limpeza segura (ERASE)
   - Sincronização de saldos por categoria com validação de integridade referencial

4. **Interfaces de Usuário e Navegação:**
   - Telas BMS compiladas e formatadas para login, menu de administração, gerenciamento de contas, cartões e transações
   - Validação de entrada de usuário com feedback visual (cores DFHRED para erro, DFHGREEN para aviso, DFHNEUTR para neutro)
   - Posicionamento automático de cursor em campos obrigatórios
   - Roteamento de transações entre programas via CICS XCTL com manutenção de contexto via COMMAREA
   - Navegação com histórico (rastreamento de programa anterior, transação anterior, mapset anterior)
   - Suporte a teclas de função (ENTER para processar, PF3 para retornar, PF1-PF12 para ações específicas)

5. **Processamento de Transações e Operações:**
   - Processamento de transações de cartão de crédito com categorização automática
   - Cálculo de saldos por categoria com limite máximo de R$ 999.999,99
   - Validação de limites de crédito e saque por conta
   - Integração com IBM MQ para processamento assíncrono de mensagens
   - Abertura e fechamento controlado de arquivos CICS com sincronização via CICS SYNCPOINT
   - Tratamento de erros com mensagens específicas e códigos de retorno apropriados

6. **Administração e Operação Contínua:**
   - Menu de administração com até 12 opções configuráveis dinamicamente
   - Controle de acesso baseado em tipo de usuário (USER vs ADMIN)
   - Validação de permissões para cada funcionalidade
   - Relatórios de catálogo de datasets com LISTCAT
   - Monitoramento de status de arquivos e conexões
   - Auditoria de operações com timestamps e identificação de usuário

**Capacidades e Características Principais:**

- **Automatização de Compilação:** Jobs JCL parametrizados (CICCMP, CIDBCMP, CBLDBMS) com suporte a HLQ dinâmico
- **Versionamento de Código:** Injeção automática de versão com contagem de commits Git e timestamps
- **Recarregamento Dinâmico:** Atualização de programas sem interrupção de serviço CICS
- **Validação de Conectividade:** Verificação de túnel FTP antes de operações de upload
- **Idempotência:** Suporte a reexecução de jobs com SET MAXCC=0 para operações já existentes
- **Conformidade Regulatória:** Validação de conformidade LGPD em processamento de dados de clientes
- **Integridade de Dados:** Validação de integridade referencial em índices e transações
- **Rastreabilidade:** Manutenção de histórico de navegação e contexto de programa
- **Tratamento de Erros:** Mensagens de erro específicas com códigos de retorno apropriados
- **Escalabilidade:** Suporte a múltiplas transações simultâneas com controle de concorrência

**Resultados Esperados e Benefícios:**

1. **Para Administradores de Sistema:**
   - Ambiente completamente configurado e pronto para operação em horas, não dias
   - Processo de compilação e implantação automatizado reduzindo erros manuais
   - Rastreabilidade completa de versões de código e histórico de alterações
   - Capacidade de atualizar código sem interrupção de serviço
   - Ferramentas de diagnóstico e auditoria para troubleshooting rápido

2. **Para Usuários Finais:**
   - Interface consistente e responsiva com feedback visual apropriado
   - Navegação intuitiva entre funcionalidades com histórico de contexto
   - Validação de entrada com mensagens de erro claras
   - Acesso seguro baseado em permissões de usuário
   - Processamento confiável de transações com integridade de dados garantida

3. **Para Negócio:**
   - Demonstração realista de capacidades de modernização mainframe
   - Plataforma para testes de migração e integração com AWS
   - Conformidade com regulamentações de proteção de dados (LGPD)
   - Redução de tempo de implementação de novos recursos
   - Manutenção simplificada com processos automatizados

**Restrições e Dependências Importantes:**

- **Dependências de Infraestrutura:**
  - CICS TS V5.6 ou compatível deve estar disponível
  - DB2 subsistema DAZ1 deve estar ativo
  - Volumes de disco AWSHJ1 devem ter espaço disponível
  - Túnel FTP para Ensono deve estar configurado e ativo
  - Biblioteca CICS SDFHLOAD deve estar acessível

- **Restrições de Configuração:**
  - Nomes de programa limitados a 8 caracteres
  - Nomes de mapset limitados a 8 caracteres
  - Tamanho máximo de COMMAREA deve ser respeitado
  - HLQ (High Level Qualifier) deve ser parametrizável como AWS.M2.CARDDEMO
  - Datasets devem seguir convenção de nomenclatura estabelecida

- **Restrições de Operação:**
  - Sequência de abertura/fechamento de arquivos deve ser mantida
  - Sincronização via CICS SYNCPOINT deve ser executada entre ciclos de processamento
  - Conformidade com LGPD deve ser validada em todas as operações de dados de clientes
  - Integridade referencial deve ser mantida em índices alternativos
  - Múltiplos jobs não podem atualizar o mesmo programa simultaneamente

- **Dependências de Ordem:**
  - Mapsets devem ser compilados antes dos programas que os utilizam
  - Job CBADMCDJ deve ser executado antes de iniciar a região CICS com novas definições
  - Arquivos de dados devem ser abertos antes do processamento de transações
  - Conexão MQ deve ser estabelecida antes de processar mensagens
  - Backup de dados deve ser concluído antes de atualizar categorias de transações

Este epic fornece uma base sólida para a implementação completa da plataforma CardDemo, garantindo que todos os componentes funcionem de forma integrada e confiável em um ambiente mainframe moderno.


## Histórias de Usuário
<div class="badges">

  <a href="/user_stories/Configura__o_Completa_de_Telas_e_Formul_rios_da_Aplica__o_de_Cart_o_de_Cr_dito" class="badge">Configuração Completa de Telas e Formulários da Aplicação de Cartão de Crédito</a>

  <a href="/user_stories/Gerenciamento_Completo_de_Biblioteca_de_C_digo_e_Compila__o_de_Programas_CICS_com_Integra__o_DB2" class="badge">Gerenciamento Completo de Biblioteca de Código e Compilação de Programas CICS com Integração DB2</a>

  <a href="/user_stories/Gerenciamento_Automatizado_de_Vers_o_e_Compila__o_de_C_digo_COBOL_no_Mainframe" class="badge">Gerenciamento Automatizado de Versão e Compilação de Código COBOL no Mainframe</a>

  <a href="/user_stories/Configura__o_e_Administra__o_Completa_do_Sistema_de_Cart_o_de_Cr_dito_CardDemo" class="badge">Configuração e Administração Completa do Sistema de Cartão de Crédito CardDemo</a>

  <a href="/user_stories/Configura__o_de_Roteamento_de_Transa__es_e_Navega__o_de_Menu_Administrativo" class="badge">Configuração de Roteamento de Transações e Navegação de Menu Administrativo</a>

  <a href="/user_stories/Gerenciamento_Completo_de_Categorias_de_Transa__es_com_Sincroniza__o_de_Saldos" class="badge">Gerenciamento Completo de Categorias de Transações com Sincronização de Saldos</a>

  <a href="/user_stories/Inicializa__o_e_Configura__o_Completa_da_Plataforma_de_Gerenciamento_de_Cart_o_de_Cr_dito" class="badge">Inicialização e Configuração Completa da Plataforma de Gerenciamento de Cartão de Crédito</a>

  <a href="/user_stories/Inicializa__o_e_Valida__o_Completa_do_Sistema_de_Cart_o_de_Cr_dito" class="badge">Inicialização e Validação Completa do Sistema de Cartão de Crédito</a>
 
</div>
 