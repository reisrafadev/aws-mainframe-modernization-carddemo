# Migração e Exportação Completa de Dados de Clientes do Mainframe para Ambiente Modernizado

## Descrição
Esta epic representa um esforço abrangente de migração de dados que consolida a extração, normalização, validação e exportação de todos os dados de clientes do sistema legado mainframe (CardDemo) para um ambiente modernizado. O objetivo principal é garantir a transferência segura, íntegra e rastreável de dados críticos de negócio, mantendo a consistência referencial e permitindo a continuidade operacional no novo sistema.

**Objetivos de Negócio:**
- Migrar completamente o portfólio de dados de clientes (perfis, contas, cartões, transações e relacionamentos) do mainframe para formato padronizado e normalizado
- Garantir rastreabilidade completa de todas as operações de migração através de timestamps formatados, sequenciamento de registros e logging detalhado de erros
- Validar integridade referencial entre entidades relacionadas (cliente-conta-cartão) durante todo o processo
- Minimizar riscos de perda ou corrupção de dados através de validações em múltiplas camadas e tratamento robusto de erros
- Habilitar integração com sistemas externos (FTP, MQ, DB2) para sincronização de dados em tempo real

**Escopo de Funcionalidade:**
A epic abrange sete capacidades principais interconectadas:

1. **Inicialização e Configuração do Ambiente**: Preparação completa do ambiente de exportação com abertura validada de cinco arquivos de entrada (CUSTOMER-INPUT, ACCOUNT-INPUT, XREF-INPUT, TRANSACTION-INPUT, CARD-INPUT) e um arquivo de saída (EXPORT-OUTPUT), com formatação de timestamp em padrão ISO (YYYY-MM-DD HH:MM:SS.00) para rastreabilidade temporal de todas as operações.

2. **Migração de Perfis de Cliente**: Processamento de registros de clientes com mapeamento de 19 campos obrigatórios (ID, nomes, endereço em 3 linhas, estado, país, CEP, telefones, SSN, ID governamental, data de nascimento, ID EFT, indicador de titular de cartão, score FICO), validação de dados obrigatórios, remoção de duplicatas e tratamento de caracteres especiais. Geração de arquivo CUSTOUT normalizado com RECFM=FB, LRECL=500.

3. **Migração de Contas de Crédito**: Extração e normalização de registros de contas com validação de 12 campos obrigatórios (ID da conta, status ativo, saldo atual, limite de crédito, limite de crédito em dinheiro, data de abertura, data de expiração, data de reemissão, crédito do ciclo atual, débito do ciclo atual, CEP, ID do grupo). Validações incluem: saldos dentro de limites razoáveis (não negativo ou não excedendo limite em 200%), taxas de juros entre 0-50% ao ano, datas de abertura anteriores à data de processamento, limites de crédito maiores que zero. Geração de arquivo ACCTOUT com RECFM=FB, LRECL=300.

4. **Migração de Relacionamentos Cliente-Conta-Cartão do IMS**: Descarregamento completo do banco de dados IMS DBPAUTP0 através do programa DFSRRC00, com alocação de dataset de saída (LRECL=27990, RECFM=VB, 600 cilindros primários, 100 secundários), configuração de arquivos RECON (RECON1, RECON2, RECON3) em modo compartilhado, e processamento de registros XREF com validação de integridade referencial. Geração de arquivo XREFOUT com RECFM=FB, LRECL=50, incluindo rejeição de referências cruzadas órfãs e verificação de duplicatas.

5. **Migração de Cartões de Crédito com Transferência FTP**: Processamento de registros de cartões com mapeamento de 6 campos (número do cartão, ID da conta, código CVV, nome em relevo, data de expiração, status ativo) e transferência automática via FTP para servidor remoto (172.31.21.124) em modo ASCII. Implementação de job JCL FTPJCLS com autenticação, navegação de diretório (/ftpfolder), transferência de arquivo e encerramento apropriado da sessão. Suporte a timeout de 20 segundos e tratamento de falhas de conectividade.

6. **Migração de Histórico de Transações**: Consolidação de histórico completo de transações de múltiplas fontes (AWS.M2.CARDDEMO.TRANSACT.BKUP e AWS.M2.CARDDEMO.SYSTRAN) com mapeamento de 13 campos (ID, tipo, categoria, fonte, descrição, valor, ID do comerciante, nome, cidade, CEP, número do cartão, timestamp original, timestamp de processamento). Validações incluem: número de cartão existe em XREF, data é válida e anterior à data de processamento, valor é positivo e razoável, tipo de transação é válido. Consolidação em arquivo VSAM KSDS ordenado por TRAN-ID e inserção de segmentos raiz e filhos em arquivos GSAM (PASFLPCB e PADFLPCB).

7. **Roteamento Inteligente de Registros Multi-Tipo**: Classificação automática de registros por tipo (C=Cliente, A=Conta, X=Referência Cruzada, T=Transação, D=Cartão) com roteamento para processadores específicos, incremento de contadores individuais por tipo e tratamento de tipos desconhecidos com logging em arquivo de erro.

**Capacidades e Características Principais:**

- **Validação em Múltiplas Camadas**: Validação de status de arquivo (00=sucesso, 10=EOF), validação de dados obrigatórios, validação de formatos (datas, números, SSN, documentos governamentais), validação de intervalos (saldos, taxas, limites), validação de integridade referencial (relacionamentos cliente-conta-cartão), detecção e rejeição de duplicatas.

- **Normalização de Dados**: Formatação de timestamps em padrão ISO com exatidão de centésimos de segundo, mapeamento campo-a-campo sem transformação aritmética, tratamento de caracteres especiais com codificação apropriada, preenchimento de campos vazios com valores padrão ou marcadores de nulo, interpretação correta de saldos negativos como crédito a favor do cliente.

- **Rastreabilidade Completa**: Cada registro exportado contém tipo de registro, timestamp formatado, número de sequência incrementado, ID da filial (0001), código de região (NORTH). Contadores precisos por tipo de registro (WS-CUSTOMER-RECORDS-EXPORTED, WS-ACCOUNT-RECORDS-EXPORTED, WS-XREF-RECORDS-EXPORTED, WS-TRAN-RECORDS-EXPORTED, WS-CARD-RECORDS-EXPORTED) e contador total geral (WS-TOTAL-RECORDS-EXPORTED).

- **Tratamento Robusto de Erros**: Captura de erros de arquivo (leitura, escrita, abertura), erros de validação de dados, erros de integridade referencial, erros de operações IMS/CICS/MQ, erros de conectividade FTP. Registro detalhado de erros em arquivo ERROUT (RECFM=FB, LRECL=132) com timestamp, tipo de erro, identificador do registro, descrição detalhada, valor rejeitado e contexto de processamento. Implementação de rotina centralizada de tratamento de ABEND (9999-ABEND-PROGRAM) com mensagens descritivas.

- **Integração com Sistemas Externos**: Suporte a transferência FTP com autenticação, modo ASCII, navegação de diretório e tratamento de timeout. Integração com filas MQ (CARD.DEMO.ERROR) para logging de erros com MQOPEN, MQPUT, MQCLOSE. Suporte a operações IMS (DLI SCHD, DLI REPL, DLI TERM) para manipulação de dados em banco de dados hierárquico. Suporte a operações CICS com SYNCPOINT para atomicidade de transações.

- **Alocação Otimizada de Datasets**: Alocação de datasets com espaço primário e secundário apropriados (ex: SPACE=(TRK,(50,25),RLSE) para clientes, SPACE=(TRK,(100,50),RLSE) para transações), RECFM e LRECL específicos por tipo de dado, BLKSIZE=0 para otimização automática, DISP=(NEW,CATLG,DELETE) para gerenciamento de ciclo de vida.

- **Relatório Consolidado de Conclusão**: Geração de estatísticas detalhadas de exportação (total por tipo de registro) e importação (total por tipo de registro, registros de erro, tipos desconhecidos), mensagens de conclusão estruturadas (CBIMPORT: Import completed, CBIMPORT: Import validation completed, CBIMPORT: No validation errors detected), código de retorno apropriado (0=sucesso, 16=erro).

**Resultados Esperados e Benefícios:**

- **Integridade de Dados Garantida**: Todos os registros de clientes, contas, cartões, transações e relacionamentos são migrados com validação completa, sem perdas ou corrupção de dados. Integridade referencial entre entidades é mantida através de validação de referências cruzadas.

- **Rastreabilidade Auditável**: Cada operação de migração é registrada com timestamp, sequência, tipo de registro e resultado. Erros são documentados com contexto completo para investigação e correção.

- **Continuidade Operacional**: Dados migrados estão disponíveis em formato normalizado para importação no novo sistema, permitindo transição suave sem interrupção de serviços.

- **Sincronização com Sistemas Externos**: Dados de cartão são sincronizados automaticamente com servidores FTP remotos, habilitando integração com sistemas de processamento de pagamento e análise de fraude.

- **Visibilidade Operacional**: Relatórios consolidados de conclusão fornecem visibilidade completa do volume de dados migrados, taxa de sucesso e problemas encontrados.

- **Recuperabilidade de Falhas**: Tratamento robusto de erros permite que o sistema se recupere de falhas não-críticas (rejeição de registro individual) sem interromper o processamento geral, enquanto falhas críticas (arquivo inacessível) causam parada controlada com logging apropriado.

**Restrições e Dependências:**

- **Dependências de Infraestrutura**: Requer acesso ao banco de dados IMS DBPAUTP0 com arquivos RECON disponíveis, acesso a filas MQ (CARD.DEMO.ERROR), conectividade FTP para servidor remoto (172.31.21.124), acesso a datasets mainframe com espaço suficiente para alocação de arquivos de saída.

- **Restrições de Formato**: Timestamps devem estar em formato ISO com exatidão de centésimos de segundo (26 caracteres). Registros de erro devem ter exatamente 132 caracteres (RECFM=FB, LRECL=132). Números de sequência começam em 0 e são incrementados para cada registro exportado.

- **Restrições de Validação**: Saldos de conta não podem ser negativos ou exceder limite de crédito em 200%. Taxas de juros devem estar entre 0-50% ao ano. Datas de abertura devem ser anteriores à data de processamento. Limites de crédito devem ser maiores que zero. Números de cartão devem estar em formato correto.

- **Restrições de Integridade Referencial**: Referências cruzadas órfãs (apontando para cliente ou conta inexistente) são rejeitadas. Um cliente pode ter múltiplas contas, uma conta pode ter múltiplos cartões, cada cartão está associado a exatamente uma conta e um cliente. Não devem existir referências cruzadas duplicadas.

- **Restrições de Recursos**: Alocação de espaço em disco deve ser suficiente para datasets de entrada e saída. Memória deve ser alocada automaticamente (REGION=0M) para o job. Timeout de 1440 minutos (24 horas) para execução de job JCL.

- **Restrições de Segurança**: Credenciais FTP (carddemousr/ftpdemo1) devem ser gerenciadas com segurança. Acesso a banco de dados IMS e filas MQ deve ser controlado através de mecanismos de autorização apropriados.

Esta epic representa um esforço crítico de modernização que habilita a migração segura e controlada do portfólio de dados de clientes do mainframe para um ambiente modernizado, mantendo integridade, rastreabilidade e continuidade operacional.


## Histórias de Usuário
<div class="badges">

  <a href="/user_stories/Migra__o_Completa_de_Dados_de_Contas_de_Cr_dito_com_Valida__o_e_Normaliza__o" class="badge">Migração Completa de Dados de Contas de Crédito com Validação e Normalização</a>

  <a href="/user_stories/Migra__o_Completa_de_Dados_de_Relacionamento_Cliente-Conta-Cart_o_do_IMS" class="badge">Migração Completa de Dados de Relacionamento Cliente-Conta-Cartão do IMS</a>

  <a href="/user_stories/Migra__o_Completa_de_Dados_de_Cart_es_de_Cr_dito_para_Sistema_Externo" class="badge">Migração Completa de Dados de Cartões de Crédito para Sistema Externo</a>

  <a href="/user_stories/Inicializar_e_Configurar_o_Ambiente_de_Exporta__o_de_Dados_de_Clientes" class="badge">Inicializar e Configurar o Ambiente de Exportação de Dados de Clientes</a>

  <a href="/user_stories/Migra__o_Completa_de_Dados_de_Perfil_de_Cliente_com_Valida__o_e_Roteamento" class="badge">Migração Completa de Dados de Perfil de Cliente com Validação e Roteamento</a>

  <a href="/user_stories/Gerenciamento_Abrangente_de_Falhas_e_Recupera__o_de_Erros_em_Sistema_de_Migra__o_de_Dados" class="badge">Gerenciamento Abrangente de Falhas e Recuperação de Erros em Sistema de Migração de Dados</a>

  <a href="/user_stories/Migra__o_Completa_de_Hist_rico_de_Transa__es_de_Clientes" class="badge">Migração Completa de Histórico de Transações de Clientes</a>

  <a href="/user_stories/Relat_rio_Consolidado_de_Conclus_o_da_Migra__o_de_Dados_de_Clientes" class="badge">Relatório Consolidado de Conclusão da Migração de Dados de Clientes</a>
 
</div>
 