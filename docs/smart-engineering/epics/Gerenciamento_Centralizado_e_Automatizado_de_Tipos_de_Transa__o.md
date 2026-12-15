# Gerenciamento Centralizado e Automatizado de Tipos de Transação

## Descrição
Este epic abrange a implementação de um sistema completo de gerenciamento de tipos de transação para a plataforma de cartões de crédito CardDemo, permitindo que administradores de sistema mantenham um catálogo centralizado, estruturado e consistente de tipos de transação com suas definições, categorias e regras de negócio associadas.

**Objetivos de Negócio:**
Fornecer uma solução robusta e auditável para gerenciar o ciclo de vida completo dos tipos de transação, desde a definição inicial até a manutenção contínua, garantindo integridade referencial, consistência de dados e conformidade com requisitos de auditoria em ambiente mainframe.

**Escopo de Funcionalidades:**

1. **Processamento em Lote Automatizado:**
   - Leitura sequencial de arquivos de entrada com validação de formato e tratamento de comentários
   - Carregamento em massa de dados de tipos de transação e categorias no banco de dados DB2 (tabelas TRANSACTION_TYPE e TRANSACTION_TYPE_CATEGORY)
   - Backup automático de versões anteriores com geração de GDG (Generation Data Groups)
   - Limpeza segura de arquivos obsoletos com tratamento de erros
   - Extração de dados do DB2 para arquivos sequenciais com formatação padronizada
   - Migração de dados para estrutura VSAM KSDS (Key-Sequenced Data Set) indexada para otimização de acesso

2. **Operações de Manutenção de Dados:**
   - Inserção (ADD) de novos tipos de transação com validação de unicidade
   - Atualização (UPDATE) de tipos de transação existentes
   - Exclusão (DELETE) de tipos de transação com validação de integridade referencial
   - Processamento de comentários e linhas de controle
   - Rejeição de operações duplicadas e malformadas

3. **Validação e Integridade de Dados:**
   - Validação de formato de entrada (código de operação, tipo de transação 00-99, descrição até 50 caracteres)
   - Validação de chaves primárias e constraints de integridade referencial
   - Prevenção de exclusão de tipos de transação com transações ativas associadas
   - Tratamento de erros SQL com códigos de retorno apropriados
   - Truncamento automático de descrições que excedem limites de tamanho

4. **Gerenciamento de Armazenamento:**
   - Manutenção de arquivo sequencial (PS) com registros de 60 bytes
   - Criação e gerenciamento de arquivo VSAM KSDS com indexação automática
   - Backup com GDG para rastreabilidade histórica
   - Alocação de espaço em disco com cilindros primários e secundários
   - Compartilhamento seguro de recursos (SHAREOPTIONS)

5. **Repositório Centralizado:**
   - Arquivo PS como fonte única de verdade para configuração de tipos de transação
   - Estrutura VSAM para acesso rápido e indexado
   - Mapeamento de tipos de transação para categorias de cliente e risco
   - Sincronização entre múltiplas representações de dados (DB2, PS, VSAM)

**Capacidades Principais:**

- **Processamento Condicional em JCL:** Execução sequencial de etapas com dependências, garantindo que cada fase só inicie após sucesso da anterior
- **Tratamento Robusto de Erros:** Captura de erros em SYSPRINT, SYSTSPRT e SYSUDUMP com mensagens descritivas
- **Auditoria Completa:** Geração de relatórios detalhados com número de linhas processadas, erros identificados e códigos de retorno
- **Recuperação de Falhas:** Mecanismos de backup e rollback para garantir consistência em caso de falhas
- **Estruturas DCLGEN:** Mapeamento automático de campos SQL para estruturas COBOL
- **Validação de Integridade Referencial:** Prevenção de operações que causem inconsistência com outras tabelas

**Resultados Esperados e Benefícios:**

- **Consistência de Dados:** Catálogo único e confiável de tipos de transação em toda a plataforma
- **Eficiência Operacional:** Processamento em lote automatizado reduz intervenção manual e erros
- **Rastreabilidade:** Histórico completo de alterações através de backups GDG e relatórios auditáveis
- **Performance:** Acesso otimizado aos tipos de transação através de indexação VSAM
- **Conformidade:** Validação rigorosa garante conformidade com regras de negócio e requisitos regulatórios
- **Integridade Referencial:** Proteção contra operações que causem inconsistência com transações ativas
- **Recuperabilidade:** Mecanismos de backup permitem recuperação de dados em caso de corrupção ou erro

**Restrições e Dependências:**

- Dependência do banco de dados DB2 sistema DAZ1 para armazenamento de dados mestres
- Requer espaço em disco no volume AWSHJ1 para alocação de arquivos VSAM
- Integração com utilitários mainframe: DSNTEP4 (carregamento DB2), IEBGENER (cópia de arquivos), IDCAMS (gerenciamento VSAM)
- Conformidade com padrões de JCL e COBOL do mainframe
- Validação de permissões de acesso ao banco de dados e sistemas de arquivos
- Sincronização com job TCATBALF.jcl para validação de integridade de categorias
- Tratamento de cenários de espaço em disco insuficiente e falhas de conexão com DB2


## Histórias de Usuário
<div class="badges">

  <a href="/user_stories/Processamento_em_Lote_de_Dados_de_Tipos_de_Transa__o_com_Backup_e_Migra__o_para_VSAM" class="badge">Processamento em Lote de Dados de Tipos de Transação com Backup e Migração para VSAM</a>

  <a href="/user_stories/Gerenciamento_Completo_de_Tipos_de_Transa__o" class="badge">Gerenciamento Completo de Tipos de Transação</a>

  <a href="/user_stories/Gerenciar_Cat_logo_Centralizado_de_Tipos_de_Transa__o" class="badge">Gerenciar Catálogo Centralizado de Tipos de Transação</a>
 
</div>
 