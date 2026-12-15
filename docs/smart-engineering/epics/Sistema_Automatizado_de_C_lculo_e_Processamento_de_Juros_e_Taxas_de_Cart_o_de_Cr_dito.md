# Sistema Automatizado de Cálculo e Processamento de Juros e Taxas de Cartão de Crédito

## Descrição
Este epic representa a implementação de um sistema completo e automatizado para o cálculo, validação e processamento em lote de juros e taxas sobre saldos de cartão de crédito no ambiente mainframe. O sistema integra múltiplos componentes de processamento batch, validação de transações e gestão de dados para garantir a precisão, conformidade e auditoria de todas as operações financeiras.

**Objetivos de Negócio:**
Automatizar completamente o ciclo mensal de cálculo de juros e taxas administrativas, eliminando processamento manual e reduzindo erros operacionais. Garantir que todos os encargos financeiros sejam calculados corretamente conforme políticas de crédito, aplicados às contas apropriadas e registrados para auditoria completa. Validar a integridade de todas as transações antes do lançamento, assegurando que apenas operações legítimas sejam processadas.

**Escopo de Funcionalidades:**
O sistema abrange o processamento end-to-end de juros e taxas através de uma sequência orquestrada de jobs JCL (CLOSEFIL → INTCALC → TRANBKP → COMBTRAN → TRANIDX → OPENFIL), com validação rigorosa em cada etapa. Inclui cálculo de juros mensais baseado em saldos por categoria de transação, aplicação de políticas de ajuste de taxa (penalidades por atraso, descontos por grupo, revisões de limite), e cálculo de múltiplas categorias de taxas administrativas (anuidade, atraso, excesso de limite, transações internacionais). O sistema processa transações diárias com validação de cartão, conta, limite de crédito e data de expiração, rejeitando operações inválidas com rastreamento completo de motivos de falha.

**Capacidades e Características Principais:**

1. **Orquestração de Processamento Batch:** Execução sequencial e controlada de jobs JCL com validação de conectividade FTP, verificação de status de retorno, pausas entre jobs e tratamento de falhas críticas que interrompem o ciclo imediatamente.

2. **Cálculo de Juros Inteligente:** Aplicação de fórmula de juros mensal (Saldo × Taxa Anual / 12 / 100) com arredondamento para 2 casas decimais, ajustes dinâmicos de taxa conforme status da conta (atraso, limite excedido, grupo de desconto), e exclusão automática de contas inativas, suspensas ou com saldo zero/negativo.

3. **Processamento de Taxas Administrativas:** Cálculo e aplicação de quatro categorias de taxas (anuidade fixa, atraso percentual, excesso de limite percentual, transações internacionais 1-3%), com validação de limites máximos e redução automática quando necessário.

4. **Validação Rigorosa de Transações:** Verificação de referência cruzada cartão-conta, validação de limite de crédito com cálculo de saldo temporário, verificação de data de expiração, e rejeição com código de erro específico e descrição para auditoria.

5. **Gestão de Dados VSAM:** Leitura e escrita em arquivos VSAM KSDS (TCATBALF, ACCOUNT-FILE, XREF-FILE, DISCGRP-FILE) com validação de integridade, detecção de duplicatas, criação de índices alternativos e backup sequencial com timestamp.

6. **Consolidação e Deduplicação:** Combinação de transações diárias e do sistema com identificação e rejeição de duplicatas por chave composta (conta, data, hora, valor), e cálculo de saldos consolidados.

7. **Rastreamento e Auditoria Completa:** Geração de arquivo de saída estruturado (RECFM=F, LRECL=350) contendo número de conta, data de processamento, tipo de taxa/juros, valores calculados, saldos anterior/novo e código de status. Relatório detalhado incluindo resumo, exceções, detalhes de transações e estatísticas de distribuição.

8. **Tratamento de Erros Robusto:** Distinção entre erros críticos (interrupção imediata com código de retorno não-zero) e não-críticos (registro em relatório com continuação do processamento). Arquivo de rejeição (DALYREJS-FILE) com dados originais e trailer de validação (80 caracteres com código e descrição de falha).

9. **Gerenciamento de Recursos:** Alocação de espaço com liberação automática (SPACE=(CYL,(1,1),RLSE)), catalogação com versionamento incremental (+1), e sincronização de buffers CICS.

10. **Formatação de Timestamps:** Conversão de timestamps do sistema para padrão DB2 (YYYY-MM-DD-HH.MM.SS.MIL0000) com precisão de milissegundos para auditoria temporal precisa.

**Resultados Esperados e Benefícios:**

- **Precisão Operacional:** Eliminação de erros manuais através de cálculos automatizados e validações rigorosas, garantindo que 100% dos juros e taxas sejam calculados corretamente.

- **Conformidade e Auditoria:** Rastreamento completo de todas as operações com timestamps, códigos de status, motivos de rejeição e relatórios detalhados para atender requisitos regulatórios.

- **Eficiência Operacional:** Redução significativa do tempo de processamento mensal através de automação batch, liberando analistas para atividades de maior valor agregado.

- **Integridade de Dados:** Validação em múltiplas camadas (referência cruzada, limite de crédito, expiração, duplicatas) assegura que apenas transações legítimas sejam lançadas.

- **Recuperabilidade:** Backup automático com versionamento sequencial permite recuperação de falhas e auditoria histórica.

- **Visibilidade Operacional:** Relatórios estruturados com estatísticas de distribuição de taxas, exceções e detalhes de transações fornecem visibilidade completa do ciclo de processamento.

**Restrições e Dependências:**

- Dependência crítica de conectividade FTP ativa com sistema mainframe Ensono; falha de conexão requer intervenção manual.
- Sequência obrigatória de jobs JCL deve ser mantida; falha em qualquer job interrompe o ciclo.
- Arquivos CICS devem estar fechados antes do início do processamento batch.
- Pausa de 5 segundos entre jobs para permitir conclusão antes do envio do próximo.
- Validação de integridade de dados em arquivos VSAM com rejeição de registros com campos obrigatórios vazios.
- Suporte a múltiplos formatos de dados (RECFM=F, LRECL variável) e precisão de 2 casas decimais para valores monetários.
- Compatibilidade com ambiente mainframe COBOL e estruturas de dados legadas (VSAM KSDS, JCL, CICS).


## Histórias de Usuário
<div class="badges">

  <a href="/user_stories/Processamento_em_Lote_de_C_lculo_de_Juros_e_Taxas_de_Cart_o_de_Cr_dito" class="badge">Processamento em Lote de Cálculo de Juros e Taxas de Cartão de Crédito</a>

  <a href="/user_stories/Processamento_em_Lote_de_C_lculo_de_Juros_e_Valida__o_de_Transa__es_de_Cart_o_de_Cr_dito" class="badge">Processamento em Lote de Cálculo de Juros e Validação de Transações de Cartão de Crédito</a>
 
</div>
 