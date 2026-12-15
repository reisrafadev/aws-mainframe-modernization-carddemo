# Migração e Exportação Completa de Dados de Cartão de Crédito do Mainframe

## Descrição
Este epic representa a capacidade abrangente de migrar, exportar e sincronizar dados críticos de cartão de crédito entre sistemas mainframe legados (IMS) e infraestruturas modernas, garantindo integridade referencial, conformidade regulatória e disponibilidade contínua dos dados.

**Objetivos de Negócio:**
Permitir que organizações modernizem seus sistemas de gerenciamento de cartão de crédito através de uma migração controlada e confiável de dados do IMS para arquivos sequenciais e estruturas VSAM, facilitando a transição para plataformas cloud (AWS) sem perda ou corrupção de dados críticos. Garantir que dados de clientes, contas, cartões e transações sejam preservados com integridade referencial completa, permitindo auditoria, conformidade regulatória e recuperação de desastres.

**Escopo de Funcionalidades:**

1. **Preparação de Infraestrutura para Migração**: Orquestração completa da infraestrutura necessária para importar dados consolidados, incluindo criação e gerenciamento de clusters VSAM KSDS (Key-Sequenced Data Sets) com especificações técnicas precisas (500 bytes de registro fixo, chave primária de 28 bytes, alocação de 10 cilindros primários + 5 secundários com 10% de espaço livre). Validação e limpeza de estruturas existentes com flag PURGE para garantir ambiente limpo antes da importação.

2. **Descarregamento de Dados IMS**: Extração completa de dados do banco de dados IMS V15.1 (PAUTHDB) mantendo hierarquia e integridade referencial entre segmentos raiz e filho. Processamento de dois níveis de dados com preservação de chaves de correlação (PA-ACCT-ID com 11 dígitos numéricos compactados) para rastreamento de relacionamentos entre registros.

3. **Consolidação de Múltiplas Fontes VSAM**: Integração de dados de cinco arquivos VSAM distintos (CUSTDATA, ACCTDATA, CARDXREF, TRANSACT e CARDDATA) em um único arquivo de exportação consolidado (AWS.M2.CARDDEMO.EXPORT.DATA) com correlação automática através de chaves de referência cruzada. Tratamento de relacionamentos complexos: clientes com múltiplas contas, contas com múltiplos cartões, cartões com histórico de transações.

4. **Processamento e Normalização de Dados**: Leitura sequencial de arquivo de exportação consolidado com identificação e interpretação independente de cada tipo de registro. Validação estrutural de integridade, normalização de formatos e escrita em quatro arquivos de dados normalizados (CUSTOUT, ACCTOUT, XREFOUT, TRNXOUT) com alocação otimizada de espaço em disco (SYSDA com liberação automática via RLSE).

5. **Backup e Versionamento de Dados**: Criação de backups versionados de arquivos VSAM críticos (TCATBALF.VSAM.KSDS e TRANSACT.VSAM.KSDS) com geração automática (+1) para recuperação de desastres. Preservação de integridade de dados originais durante operações de backup (DISP=SHR para leitura compartilhada).

6. **Migração de Dados Sequenciais para VSAM**: Transformação de dados de arquivos sequenciais para estruturas VSAM indexadas utilizando utilitário IDCAMS com comando REPRO. Validação automática de chaves (16 bytes) e detecção de conflitos de duplicação durante migração.

7. **Sincronização Diária de Transações**: Execução automatizada do job JCL 'TRANFILE.jcl' para atualizar arquivo mestre de transações com registros do período, garantindo disponibilidade de dados para auditoria, relatórios, análise de fraude e reconciliação.

8. **Tratamento de Erros e Auditoria**: Captura e registro detalhado de erros em arquivo ERROUT (LRECL=132) com contexto completo para rastreamento posterior. Geração de relatórios de auditoria com estatísticas de processamento (quantidade de registros processados, correlacionados e erros encontrados). Tratamento de registros órfãos sem referência cruzada com valores padrão e documentação.

**Capacidades Principais:**

- Orquestração de jobs JCL com prioridade alta (CLASS=A) e configuração de STEPLIB apontando para AWS.M2.CARDDEMO.LOADLIB
- Abertura e validação sequencial de sete arquivos (entrada indexada + seis saídas sequenciais) com tratamento de falhas via ABEND (CEE3ABD)
- Captura de data/hora atual em formato YYYY-MM-DD HH:MM:SS utilizando CURRENT-DATE do COBOL
- Alocação dinâmica de espaço em disco com liberação automática de espaço não utilizado (RLSE)
- Processamento de hierarquias de dados IMS com preservação de relacionamentos pai-filho
- Correlação automática de dados através de chaves de referência cruzada
- Validação de integridade estrutural e detecção de dados corrompidos
- Suporte a múltiplos tipos de registros (cliente, conta, cartão, transação) com processamento independente
- Backup versionado com geração automática para recuperação de desastres
- Notificação automática ao usuário submissor (&SYSUID) com status de execução
- Transformação de formatação de módulos COBOL (80 caracteres padrão PDS via awk)
- Normalização de códigos de retorno com cláusulas condicionais (IF MAXCC LE 08 THEN SET MAXCC = 0)

**Resultados Esperados e Benefícios:**

- **Integridade de Dados**: Preservação completa de dados críticos de cartão de crédito com integridade referencial garantida entre clientes, contas, cartões e transações
- **Conformidade Regulatória**: Sincronização contínua de histórico de transações para auditoria, análise de fraude e reconciliação em conformidade com requisitos regulatórios
- **Recuperação de Desastres**: Backups versionados e catalogados permitem recuperação rápida em caso de falhas ou corrupção de dados
- **Rastreabilidade Completa**: Logs detalhados de erros e relatórios de auditoria facilitam investigação e resolução de problemas
- **Automação Operacional**: Execução automatizada de jobs reduz intervenção manual e erros operacionais
- **Escalabilidade**: Suporte a múltiplas fontes de dados com consolidação eficiente em estruturas VSAM otimizadas
- **Disponibilidade de Dados**: Sincronização diária garante que dados de transações estejam sempre disponíveis para consultas e relatórios
- **Facilidade de Migração**: Processo estruturado facilita transição para plataformas cloud (AWS) sem perda de dados históricos

**Restrições e Dependências:**

- Ambiente IMS V15.1 deve estar configurado e acessível com bibliotecas STEPLIB disponíveis (OEMA.IMS.IMSP.SDFSRESL, OEMA.IMS.IMSP.SDFSRESL.V151)
- Espaço em disco SYSDA suficiente (mínimo 10 cilindros primários + 5 secundários por arquivo)
- Arquivos VSAM devem estar em estado compartilhável (DISP=SHR) durante leitura
- Bibliotecas PSB e DBD do IMS devem estar disponíveis e acessíveis
- Tempo de execução limitado a 1440 minutos (24 horas) com cancelamento automático se excedido
- Região de memória ilimitada (REGION=0M) recomendada para processamento de grandes volumes
- Versão do componente CardDemo_v2.0-41-g02a5b3e-251 datada de 2025-10-02 13:43:17 CDT
- Fechamento prévio de arquivos CICS necessário antes de execução de jobs de sincronização de transações
- Validação de chaves (16 bytes para VSAM KSDS, 28 bytes para clusters de importação) obrigatória durante migração
- Tratamento de registros órfãos e duplicados deve ser documentado para auditoria


## Histórias de Usuário
<div class="badges">

  <a href="/user_stories/Prepara__o_Completa_de_Infraestrutura_para_Migra__o_de_Dados_de_Cart_es_de_Cr_dito" class="badge">Preparação Completa de Infraestrutura para Migração de Dados de Cartões de Crédito</a>

  <a href="/user_stories/Migra__o_e_Exporta__o_Completa_de_Dados_de_Cart_o_de_Cr_dito_do_IMS_para_Arquivos_Sequenciais_e_VSAM" class="badge">Migração e Exportação Completa de Dados de Cartão de Crédito do IMS para Arquivos Sequenciais e VSAM</a>

  <a href="/user_stories/Exporta__o_Consolidada_de_Dados_de_Clientes_para_Migra__o" class="badge">Exportação Consolidada de Dados de Clientes para Migração</a>

  <a href="/user_stories/Atualiza__o_Di_ria_do_Arquivo_Mestre_de_Transa__es" class="badge">Atualização Diária do Arquivo Mestre de Transações</a>
 
</div>
 