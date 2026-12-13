# Gestão Integrada de Dados de Clientes e Contas no Mainframe

## Descrição
Este epic representa a capacidade abrangente de gerenciar, processar e migrar dados de clientes e contas no ambiente mainframe, garantindo integridade, confiabilidade e sincronização entre sistemas legados e modernos.

**Objetivos de Negócio:**
Fornecer uma solução completa para operações de processamento em lote de dados de clientes e contas, com suporte a acesso sequencial e aleatório em arquivos VSAM, além de facilitar a migração segura e automatizada de dados mestres do mainframe para bancos de dados IMS, mantendo a integridade referencial e as credenciais de autenticação.

**Escopo de Funcionalidades:**

1. **Processamento em Lote de Dados de Clientes e Contas:**
   - Operações de abertura, leitura sequencial e aleatória, e fechamento de arquivos VSAM KSDS (Key-Sequenced Data Sets)
   - Suporte a acesso direto via chave para recuperação de registros específicos de clientes e contas
   - Tratamento robusto de erros com diagnóstico detalhado de falhas de I/O
   - Conversão e formatação de status de arquivo VSAM para legibilidade operacional
   - Validação de chaves com conversão para formatos numéricos padronizados (9 dígitos para clientes, 11 dígitos para contas)
   - Encerramento controlado com abend programado para falhas críticas

2. **Migração Completa de Dados de Clientes:**
   - Criação automatizada de clusters VSAM com estrutura indexada, compartilhamento controlado e alocação de espaço otimizada
   - Replicação de dados de backup para ambientes de teste e produção
   - Carregamento de dados mestres de clientes do arquivo VSAM para banco de dados IMS
   - Inserção de segmentos raiz (PAUTSUM0) e segmentos filhos (PAUTDTL1) com validação de integridade referencial
   - Detecção e tratamento de registros duplicados e órfãos
   - Sincronização de autenticação e credenciais de clientes

3. **Integração com Banco de Dados IMS:**
   - Chamadas CBLTDLI para operações Get Unique (GU) e Insert (ISRT)
   - Estabelecimento de relações hierárquicas 1:N entre segmentos raiz e filhos
   - Validação de chaves numéricas e conversão de formatos COMP-3
   - Tratamento de status PCB com mensagens de diagnóstico específicas

4. **Automação de Submissão de Jobs:**
   - Validação de extensão de arquivo JCL (case-sensitive)
   - Verificação de conectividade de túnel FTP para mainframe
   - Submissão automatizada de jobs via FTP com configuração JES
   - Encadeamento de jobs com IEBGENER para processamento sequencial

5. **Migração de Dados de Categorias de Transação:**
   - Conversão de datasets sequenciais para VSAM KSDS via IDCAMS REPRO
   - Preservação de estrutura de chaves e dados durante migração
   - Processamento atômico com validação de integridade

**Capacidades Principais:**
- Processamento confiável de arquivos VSAM com validação de status em cada operação
- Acesso flexível aos dados via leitura sequencial ou acesso direto por chave
- Tratamento abrangente de erros com mensagens descritivas e códigos de abend
- Migração segura de dados com integridade referencial garantida
- Suporte a operações em lote de alto volume com contadores de processamento
- Integração transparente entre sistemas legados (VSAM) e modernos (IMS)
- Automação de processos operacionais reduzindo intervenção manual

**Resultados Esperados e Benefícios:**
- Garantia de integridade dos dados mestres de clientes em ambiente de produção
- Redução de riscos operacionais através de validação rigorosa e tratamento de erros
- Sincronização confiável de autenticação e credenciais entre sistemas
- Automação de processos de migração reduzindo tempo e erros manuais
- Visibilidade operacional através de mensagens de diagnóstico detalhadas
- Suporte a modernização gradual do mainframe com migração controlada de dados
- Capacidade de recuperação de falhas com abend controlado e logging adequado

**Restrições e Dependências:**
- Requer acesso a arquivos VSAM KSDS com permissões de leitura/escrita apropriadas
- Dependência de banco de dados IMS com PSB (Program Specification Block) configurado
- Túnel FTP deve estar ativo na porta 2121 para submissão de jobs
- Espaço em disco suficiente para alocação de clusters VSAM e datasets de trabalho
- Validação de formato de dados de entrada (registros de 100 bytes para raiz, 200 bytes para filhos)
- Sincronização de data/hora do sistema para auditoria e logging
- Tratamento de registros órfãos requer validação prévia de integridade referencial
- Falhas críticas resultam em abend com código 16 ou 999 para diagnóstico em job log


## Histórias de Usuário
<div class="badges">

  <a href="/user_stories/Processamento_em_Lote_de_Dados_de_Clientes_e_Contas_com_Acesso_Sequencial_e_Aleat_rio" class="badge">Processamento em Lote de Dados de Clientes e Contas com Acesso Sequencial e Aleatório</a>

  <a href="/user_stories/Migra__o_Completa_e_Carregamento_de_Dados_de_Clientes_do_Mainframe" class="badge">Migração Completa e Carregamento de Dados de Clientes do Mainframe</a>
 
</div>
 