# Gerenciamento Integrado de Dados de Contas e Clientes de Cartão de Crédito

## Descrição
Este epic representa a capacidade abrangente de gerenciar, sincronizar e manter a integridade de dados de contas de cartão de crédito e informações de clientes associadas em um ambiente mainframe modernizado. O objetivo principal é fornecer uma solução integrada que permita operadores e administradores de sistema recuperar, atualizar, validar e sincronizar dados de contas e clientes de forma confiável, mantendo a consistência referencial e a integridade dos dados em toda a plataforma.

**Objetivos de Negócio:**
- Modernizar o gerenciamento de dados de contas de cartão de crédito através de estruturas VSAM indexadas (KSDS) que substituem arquivos sequenciais legados
- Garantir que operadores de atendimento ao cliente possam manter informações precisas e atualizadas de contas em tempo real
- Estabelecer um sistema de referência cruzada eficiente que mapeia cartões para contas e clientes, permitindo resolução rápida durante operações de transação
- Sincronizar dados entre múltiplos arquivos mestre (ACCTDAT, CUSTDAT, CARDXREF) mantendo integridade referencial
- Suportar conformidade regulatória através de rastreabilidade completa de operações e validação rigorosa de dados

**Escopo de Funcionalidades:**

1. **Atualização Completa de Dados de Conta**: Operadores podem consultar, modificar e confirmar atualizações de dados de contas de cartão de crédito, incluindo saldos, limites de crédito, datas de abertura/expiração/reemissão e informações de ciclo de crédito/débito. O sistema detecta mudanças, valida todos os campos de entrada (numéricos, datas, alfanuméricos), bloqueia registros para atualização exclusiva via CICS READ FOR UPDATE, executa REWRITE para persistência e confirma transações com SYNCPOINT.

2. **Carregamento e Sincronização de Dados de Arquivo Sequencial para VSAM**: Administradores podem reproduzir dados de contas de arquivos sequenciais (PS) para arquivos VSAM KSDS indexados usando operações REPRO do IDCAMS. O sistema mantém integridade de dados, preserva sequência ordenada, valida tamanho de registros (300 bytes fixos), garante unicidade de chaves primárias (11 bytes) e previne duplicação de dados.

3. **Consulta e Recuperação Integrada de Dados de Conta**: O sistema permite consulta abrangente de dados de contas através de múltiplas operações sequenciais de leitura (GETCARDXREF-BYACCT, GETACCTDATA-BYACCT, GETCUSTDATA-BYCUST), recuperando informações completas de conta, cliente e cartão. Dados são formatados com máscaras apropriadas (valores monetários com S9(10)V99, datas em MM/DD/YYYY, SSN em XXX-XX-XXXX) e sincronizados com fila de mensagens MQ para integração com sistemas externos.

4. **Gerenciamento de Referência Cruzada de Cartões**: Sistema mantém arquivo VSAM KSDS com Índice Alternativo (AIX) que mapeia cartões para contas e clientes. O AIX permite acesso rápido por ID de Conta com suporte a múltiplos cartões por conta (NONUNIQUEKEY). O comando BLDINDEX popula índices derivados, e o PATH de acesso permite resolução transparente de referências cruzadas durante operações de transação.

5. **Gestão de Dados de Clientes no Arquivo Mestre**: Administradores podem atualizar dados demográficos, endereço, contato e identificação de clientes. O sistema valida que cada cliente possui pelo menos uma conta associada, mantém integridade referencial com contas, e sincroniza dados através de job JCL CUSTFILE.jcl. Dados de cliente incluem SSN, pontuação FICO, data de nascimento, endereço completo, números de telefone e ID de governo.

6. **Inicialização e Limpeza de Estruturas VSAM**: Administradores podem executar processo automatizado de limpeza e recriação de arquivos VSAM KSDS com garantia de consistência. O sistema deleta arquivos existentes com segurança, cria novas estruturas com alocação apropriada (1 cilindro primário, 5 secundários), configura SHAREOPTIONS para acesso concorrente (2 leitores, 1 escritor), ativa ERASE para sobrescrita segura de espaço liberado, e normaliza códigos de retorno.

**Capacidades Principais:**

- **Validação Rigorosa de Dados**: Todos os campos de entrada são validados com regras específicas (FUNCTION TEST-NUMVAL-C para numéricos, INSPECT REPLACING para alfabéticos, validação de formato de data CCYYMMDD com componentes separados, validação de SSN com rejeição de valores inválidos como 0, 666, 900-999, validação de pontuação FICO entre 300-850, validação de telefone em formato US (XXX)XXX-XXXX)

- **Controle de Concorrência**: Sistema utiliza CICS READ FOR UPDATE para bloquear registros exclusivamente durante atualização, mantém bloqueios até SYNCPOINT, detecta conflitos de bloqueio (LOCKED) e exibe mensagens apropriadas quando registros já estão bloqueados por outros usuários

- **Tratamento Robusto de Erros**: Captura códigos de resposta CICS (RESP) e razão (RESP2), diferencia entre NOTFND (registro não existe), LOCKED (bloqueio falhou), e outros erros de I/O, constrói mensagens de erro detalhadas com contexto completo, executa HANDLE ABEND para tratamento gracioso de abends

- **Formatação e Apresentação de Dados**: Valores monetários formatados com máscara +ZZZ,ZZZ,ZZZ.99, datas em CCYY-MM-DD ou MM/DD/YYYY, SSN em XXX-XX-XXXX, telefones em (XXX)XXX-XXXX, FICO como 3 dígitos, endereços em múltiplas linhas com formatação apropriada

- **Gerenciamento de Estado e Navegação**: Sistema mantém máquina de estados com transições (ACUP-DETAILS-NOT-FETCHED → ACUP-SHOW-DETAILS → ACUP-CHANGES-MADE → ACUP-CHANGES-OK-NOT-CONFIRMED → ACUP-CHANGES-OKAYED-AND-DONE), preserva contexto entre transações via CARDDEMO-COMMAREA, suporta navegação entre programas com CDEMO-FROM-PROGRAM e CDEMO-TO-PROGRAM, implementa reentrância com CDEMO-PGM-REENTER

- **Integração com Fila de Mensagens**: Sistema envia respostas formatadas para fila MQ com MQPUT, restaura MSGID e CORRELID dos valores salvos, define formato como MQFMT-STRING, registra condições de erro em MQ-APPL-CONDITION-CODE e MQ-APPL-REASON-CODE

- **Gerenciamento de Sessão IMS**: Sistema agenda PSB 'PSBPAUTB' com DLI SCHD, detecta agendamento múltiplo (DIBSTAT='TC') e executa DLI TERM para limpeza, sincroniza transações com CICS SYNCPOINT para confirmação de mudanças IMS

- **Acesso Concorrente a Arquivos**: Arquivos VSAM configurados com DISP=SHR permitindo múltiplos leitores simultâneos, sistema mantém integridade durante sincronização com arquivo anterior permanecendo intacto até conclusão bem-sucedida

**Resultados Esperados e Benefícios:**

- **Para Operadores de Atendimento ao Cliente**: Capacidade de atualizar informações de conta de forma rápida e confiável, com validação automática de dados e feedback imediato sobre erros, reduzindo tempo de atendimento e melhorando precisão de dados

- **Para Administradores de Sistema**: Processo automatizado de sincronização de dados entre arquivos legados e estruturas VSAM modernas, com garantia de integridade referencial e consistência de dados, facilitando migração gradual de mainframe legado para plataforma modernizada

- **Para Conformidade Regulatória**: Rastreabilidade completa de operações através de MQMD-MSGID e MQMD-CORRELID, validação rigorosa de dados demográficos (SSN, FICO, data de nascimento), manutenção de integridade referencial entre contas e clientes

- **Para Performance e Escalabilidade**: Estruturas VSAM KSDS com índices alternativos (AIX) permitem acesso rápido por múltiplas chaves (ID de Conta, ID de Cliente, Número de Cartão), suporte a acesso concorrente com SHAREOPTIONS apropriadas, espaço livre (FREESPACE) para acomodar futuras inserções sem reorganização frequente

- **Para Qualidade de Dados**: Detecção automática de mudanças com flag WS-DATACHANGED-FLAG, prevenção de atualizações sem mudanças reais, validação de integridade de referência cruzada (sem cartões órfãos ou referências duplicadas), sincronização de arquivo mestre com validação de completude de dados

**Restrições e Dependências:**

- **Dependências de Sequência**: Job ACCTFILE.jcl deve ser executado antes de XREFFILE.jcl e CUSTFILE.jcl para garantir que contas e clientes referenciados existem

- **Restrições de Acesso**: Arquivos CICS devem ser fechados antes de executar jobs JCL de atualização para evitar conflitos de acesso

- **Restrições de Tamanho**: Registros de conta devem ter exatamente 300 bytes, chave primária deve ter 11 bytes, chave alternativa de referência cruzada deve ter 25 bytes

- **Restrições de Validação**: SSN não pode ser 0, 666 ou 900-999, pontuação FICO deve estar entre 300-850, mês deve estar entre 01-12, dia entre 01-31, telefone deve seguir formato US (XXX)XXX-XXXX

- **Restrições de Concorrência**: Apenas um escritor por vez em arquivo VSAM (SHAREOPTIONS 3), múltiplos leitores permitidos (SHAREOPTIONS 2), bloqueios mantidos até SYNCPOINT

- **Restrições de Integridade**: Cada cliente deve ter pelo menos uma conta associada, não devem existir cartões órfãos, não devem existir referências duplicadas, chaves primárias devem ser únicas

- **Restrições de Compatibilidade**: Sistema deve manter compatibilidade com mapas BMS existentes (CACTUPA, COTRN1A), suportar teclas de função CICS padrão (DFHENTER, DFHPF3, DFHPF4, DFHPF5), integrar com fila MQ com formato MQFMT-STRING


## Histórias de Usuário
<div class="badges">

  <a href="/user_stories/Atualiza__o_Completa_de_Dados_de_Conta_de_Cart_o_de_Cr_dito" class="badge">Atualização Completa de Dados de Conta de Cartão de Crédito</a>

  <a href="/user_stories/Carregamento_Inicial_de_Dados_de_Conta_do_Arquivo_Sequencial_para_VSAM" class="badge">Carregamento Inicial de Dados de Conta do Arquivo Sequencial para VSAM</a>

  <a href="/user_stories/Gerenciamento_Completo_de_Dados_de_Conta_com_Consulta_e_Sincroniza__o" class="badge">Gerenciamento Completo de Dados de Conta com Consulta e Sincronização</a>

  <a href="/user_stories/Gerenciamento_Completo_de_Refer_ncia_Cruzada_de_Cart_es" class="badge">Gerenciamento Completo de Referência Cruzada de Cartões</a>

  <a href="/user_stories/Gest_o_Completa_de_Dados_de_Clientes_no_Arquivo_Mestre" class="badge">Gestão Completa de Dados de Clientes no Arquivo Mestre</a>

  <a href="/user_stories/Inicializar_Estrutura_de_Dados_de_Conta_VSAM_com_Limpeza_Segura" class="badge">Inicializar Estrutura de Dados de Conta VSAM com Limpeza Segura</a>
 
</div>
 