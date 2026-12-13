# Processamento em Lote de Cálculo de Juros e Taxas de Cartão de Crédito

## História de Usuário
Como um analista de operações de crédito, eu quero executar um ciclo automatizado de cálculo de juros e taxas sobre saldos de cartão de crédito, de modo que todos os encargos financeiros sejam calculados corretamente, aplicados às contas apropriadas e registrados para auditoria em um período específico.


## Critérios de Aceitação

1. DADO que o túnel FTP para o sistema mainframe Ensono está ativo E os arquivos CICS estão fechados QUANDO o ciclo de processamento é iniciado ENTÃO o sistema valida a conectividade e inicia a sequência de jobs JCL na ordem obrigatória (CLOSEFIL → INTCALC → TRANBKP → COMBTRAN → TRANIDX → OPENFIL)

2. DADO que o arquivo VSAM KSDS (TCATBALF) contém saldos de transações QUANDO o job INTCALC é executado ENTÃO o sistema lê e valida a integridade dos dados, correlaciona com referências cruzadas (XREFFILE e XREFFIL1) e rejeita registros com campos obrigatórios vazios

3. DADO que uma conta possui saldo devedor positivo E taxa anual configurada QUANDO o cálculo de juros é executado ENTÃO o sistema aplica a fórmula: Juros = Saldo Devedor × (Taxa Anual / 12) / 100, com resultado arredondado para 2 casas decimais

4. DADO que uma conta está em atraso OU possui saldo acima do limite de crédito OU qualifica-se para grupo de desconto QUANDO o cálculo de juros é executado ENTÃO o sistema ajusta a taxa de juros conforme política (aumento de até 2% para atraso, redução conforme DISCGRP, ou sinalização para revisão)

5. DADO que uma conta possui saldo zero, negativo ou está inativa/suspensa/fechada QUANDO o cálculo de juros é executado ENTÃO o sistema não aplica juros e registra o motivo no relatório de processamento

6. DADO que o sistema deve aplicar taxas administrativas QUANDO o cálculo de taxas é executado ENTÃO o sistema calcula e aplica: (1) Taxa de Anuidade (valor fixo), (2) Taxa de Atraso (percentual do saldo mínimo), (3) Taxa de Excesso de Limite (percentual do valor excedente), (4) Taxa de Transação Internacional (1-3% do valor)

7. DADO que uma taxa calculada ultrapassa o limite máximo estabelecido QUANDO a validação de taxas é executada ENTÃO o sistema reduz a taxa ao máximo permitido e registra como exceção no relatório

8. DADO que todos os cálculos de juros e taxas foram concluídos QUANDO o arquivo de saída é gerado ENTÃO o sistema cria arquivo TRANSACT (RECFM=F, LRECL=350, BLKSIZE=0) contendo: número da conta, data de processamento (2022071800), tipo de taxa/juros, valor calculado, saldo anterior, saldo novo e código de status

9. DADO que o arquivo de transações foi criado com sucesso QUANDO o job TRANBKP é executado ENTÃO o sistema cria backup completo do arquivo mestre com timestamp/versão sequencial e interrompe o processamento se o backup falhar

10. DADO que transações diárias e transações do sistema estão disponíveis QUANDO o job COMBTRAN é executado ENTÃO o sistema consolida os dados, identifica e rejeita duplicatas (por número de conta, data, hora e valor), e calcula saldos consolidados por conta

11. DADO que as transações foram consolidadas QUANDO o job TRANIDX é executado ENTÃO o sistema cria ou atualiza índice alternativo VSAM sobre o campo de número de conta para permitir consultas eficientes

12. DADO que todos os jobs anteriores foram concluídos com sucesso QUANDO o job OPENFIL é executado ENTÃO o sistema reabre todos os arquivos CICS, valida integridade e sincroniza buffers para restaurar operações online

13. DADO que o processamento foi concluído QUANDO o relatório é gerado ENTÃO o sistema inclui: (1) Resumo (total de contas, juros e taxas), (2) Exceções e erros, (3) Detalhes de cada transação, (4) Estatísticas de distribuição de taxas, com data de processamento para auditoria

14. DADO que ocorreu erro crítico durante o processamento QUANDO a validação de integridade é executada ENTÃO o sistema falha com código de retorno não-zero e registra o erro em SYSPRINT

15. DADO que ocorreu erro não-crítico (ex: referência cruzada não encontrada) QUANDO o processamento é executado ENTÃO o sistema registra o erro no relatório, marca a transação como erro e continua processando demais registros

16. DADO que cada job foi enviado via FTP QUANDO o script aguarda entre jobs ENTÃO o sistema pausa 5 segundos para permitir conclusão antes de enviar o próximo job

17. DADO que a conexão FTP cai durante a execução QUANDO o ciclo está em andamento ENTÃO o sistema encerra o processamento e requer intervenção manual para recuperação

18. DADO que um job falha durante a sequência QUANDO a validação de sucesso é executada ENTÃO o sistema interrompe o ciclo imediatamente para evitar inconsistências de dados

19. DADO que o arquivo de saída foi criado com DISP=NEW,CATLG,DELETE QUANDO ocorre erro de escrita ENTÃO o sistema aborta o job e deleta automaticamente o arquivo conforme especificado

20. DADO que o arquivo foi alocado com SPACE=(CYL,(1,1),RLSE) QUANDO o processamento é concluído ENTÃO o sistema libera espaço não utilizado e cataloga o arquivo com versão incremental (+1) para rastreamento histórico
 
 


## Cenários de Teste

1. Verificar que o sistema valida a conectividade FTP executando 'ps f | grep -c "2121:"' e encerra com mensagem 'FTP Tunnel to Ensono not running' quando o resultado não é igual a 1

2. Confirmar que o arquivo TCATBALF é lido com sucesso quando está disponível com DISP=SHR e que o processamento falha com mensagem de erro em SYSPRINT quando o arquivo está corrompido ou indisponível

3. Validar que a correlação de dados funciona corretamente quando uma transação possui correspondência em XREFFILE e XREFFIL1, e que a transação é marcada como erro quando a correspondência não existe

4. Confirmar que contas ativas com saldo devedor de R$ 1.000,00 e taxa anual de 12% resultam em juros mensais de R$ 10,00 (1.000 × 0,12 / 12 = 10,00)

5. Validar que contas com atraso recebem aumento de até 2% na taxa de juros conforme política de inadimplência

6. Confirmar que clientes com desconto especial no DISCGRP recebem redução na taxa de juros conforme configurado

7. Validar que contas com saldo zero, negativo ou inativas não recebem cobrança de juros

8. Confirmar que taxa de atraso é calculada corretamente: saldo mínimo devido de R$ 500,00 com taxa de 2% resulta em R$ 10,00 (500 × 2 / 100 = 10,00)

9. Validar que taxa de excesso de limite é aplicada quando saldo ultrapassa o limite de crédito, calculada como percentual do valor excedente

10. Confirmar que taxa de transação internacional é aplicada a transações em moeda estrangeira com percentual entre 1-3%

11. Validar que todas as taxas calculadas são acumuladas e adicionadas ao saldo devedor da conta

12. Confirmar que taxas que excedem limites máximos são reduzidas ao máximo permitido e registradas como exceção

13. Validar que o arquivo TRANSACT é criado com formato fixo (RECFM=F), comprimento de 350 bytes (LRECL=350) e bloco otimizado (BLKSIZE=0)

14. Confirmar que cada registro no arquivo TRANSACT contém: número da conta, data de processamento (2022071800), tipo de taxa/juros, valor calculado, saldo anterior, saldo novo e código de status

15. Validar que o arquivo é catalogado com versão incremental (+1) e alocado em SYSDA com SPACE=(CYL,(1,1),RLSE)

16. Confirmar que o backup do arquivo mestre é criado com timestamp ou versão sequencial e que o processamento interrompe se o backup falhar

17. Validar que transações duplicadas são identificadas por número de conta, data, hora e valor, e apenas uma cópia é mantida

18. Confirmar que transações com dados inválidos (conta inexistente, valor negativo inválido) são rejeitadas e registradas em arquivo de exceção

19. Validar que o índice alternativo VSAM é criado sobre o campo de número de conta permitindo consultas eficientes

20. Confirmar que o índice é recriado após cada ciclo de consolidação de transações para manter integridade referencial

21. Validar que os arquivos CICS são fechados antes do início do ciclo (job CLOSEFIL) e reabertos após conclusão (job OPENFIL)

22. Confirmar que a sequência obrigatória de jobs é respeitada: CLOSEFIL → INTCALC → TRANBKP → COMBTRAN → TRANIDX → OPENFIL

23. Validar que o sistema aguarda 5 segundos entre cada envio de job para permitir conclusão

24. Confirmar que o relatório inclui resumo de processamento (total de contas, juros e taxas), exceções, detalhes de transações e estatísticas

25. Validar que a data de processamento (2022071800) é incluída em todos os registros para auditoria e rastreamento

26. Confirmar que erros críticos causam falha do job com código de retorno não-zero

27. Validar que erros não-críticos são registrados no relatório e o processamento continua

28. Confirmar que registros com campos obrigatórios vazios são rejeitados durante validação de integridade

29. Validar que valores negativos ou acima de limites são rejeitados durante validação de intervalo

30. Confirmar que contas não encontradas são rejeitadas durante validação de referência

31. Validar que o sistema trata corretamente períodos parciais com cálculo proporcional aos dias do período

32. Confirmar que valores de juros são arredondados para 2 casas decimais

33. Validar que valores acima do limite de crédito são sinalizados para revisão

34. Confirmar que o arquivo é deletado automaticamente se ocorrer erro de escrita conforme DISP=NEW,CATLG,DELETE

35. Validar que o sistema valida que cada registro foi escrito corretamente e que o arquivo foi fechado adequadamente

36. Confirmar que o processamento falha se a conexão FTP cair durante a execução e requer intervenção manual

37. Validar que o ciclo é interrompido imediatamente se um job falhar para evitar inconsistências de dados
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Operações<br/>de Crédito"] -->|Inicia Ciclo| B["Validação de<br/>Conectividade FTP"]
    
    B -->|Conexão OK| C["Orquestrador de<br/>Jobs JCL"]
    B -->|Falha| Z1["Erro: Túnel FTP<br/>Indisponível"]
    
    C -->|Job 1| D["CLOSEFIL<br/>Fecha Arquivos CICS"]
    D -->|Sucesso| E["INTCALC<br/>Lê e Valida Dados"]
    D -->|Falha| Z2["Interrompe Ciclo"]
    
    E -->|Valida TCATBALF| F["Correlação de<br/>Referências Cruzadas"]
    F -->|Dados Válidos| G["Cálculo de Juros<br/>e Taxas"]
    F -->|Rejeita Inválidos| H["Arquivo de<br/>Exceções"]
    
    G -->|Aplica Fórmula| I["Ajusta Taxas<br/>por Política"]
    I -->|Atraso/Desconto| J["Valida Limites<br/>de Taxas"]
    J -->|Dentro Limite| K["Gera Arquivo<br/>TRANSACT"]
    J -->|Acima Limite| L["Reduz ao Máximo<br/>e Registra Exceção"]
    L --> K
    
    K -->|Job 2| M["TRANBKP<br/>Backup do Arquivo"]
    M -->|Sucesso| N["COMBTRAN<br/>Consolida Transações"]
    M -->|Falha| Z3["Interrompe Ciclo"]
    
    N -->|Remove Duplicatas| O["TRANIDX<br/>Cria Índice VSAM"]
    O -->|Índice Criado| P["OPENFIL<br/>Reabre Arquivos CICS"]
    P -->|Sucesso| Q["Gera Relatório<br/>de Auditoria"]
    P -->|Falha| Z4["Erro de Sincronização"]
    
    Q -->|Inclui| R["Resumo de Processamento"]
    Q -->|Inclui| S["Exceções e Erros"]
    Q -->|Inclui| T["Detalhes de Transações"]
    Q -->|Inclui| U["Estatísticas de Distribuição"]
    
    R --> V["Relatório Final<br/>com Data de Auditoria"]
    S --> V
    T --> V
    U --> V
    
    H --> V
    
    V -->|Entrega| A
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style C fill:#f3e5f5
    style D fill:#e8f5e9
    style E fill:#e8f5e9
    style G fill:#fce4ec
    style K fill:#e0f2f1
    style M fill:#e8f5e9
    style N fill:#e8f5e9
    style O fill:#e8f5e9
    style P fill:#e8f5e9
    style Q fill:#fff9c4
    style V fill:#c8e6c9
    style Z1 fill:#ffcdd2
    style Z2 fill:#ffcdd2
    style Z3 fill:#ffcdd2
    style Z4 fill:#ffcdd2
```
 


## Subtarefas

### Leitura e Processamento de Arquivo de Saldo de Transações

Esta subtarefa é responsável por ler o arquivo VSAM KSDS (TCATBALF) que contém os saldos das transações de cartão de crédito. O componente acessa o arquivo de dados estruturado em chave-sequência (KSDS) que armazena informações de saldo de transações. A subtarefa valida a integridade do arquivo de entrada e garante que os dados estejam disponíveis para processamento. O arquivo é compartilhado (DISP=SHR), indicando que múltiplos processos podem acessá-lo simultaneamente. Caso o arquivo não esteja disponível ou corrompido, o job falha com mensagens de erro direcionadas para SYSPRINT. A data de processamento (parâmetro '2022071800') é passada como entrada para garantir que o cálculo seja realizado para o período correto.
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTCALC" class="badge">INTCALC</a>
</div>
 

### Correlação de Dados de Cartão e Conta

Esta subtarefa utiliza dois arquivos de referência cruzada (XREFFILE e XREFFIL1) para correlacionar dados de cartão com informações de conta. O arquivo XREFFILE é um VSAM KSDS que contém a referência cruzada primária entre cartões e contas, enquanto XREFFIL1 é um índice alternativo (AIX - Alternate Index Path) que permite acesso aos mesmos dados por chaves alternativas. A subtarefa valida que cada transação possui uma correspondência válida na tabela de referência cruzada. Caso uma transação não tenha correspondência, ela é marcada como erro e registrada no relatório de processamento. Esta correlação é essencial para garantir que os juros e taxas sejam aplicados à conta correta do cliente.
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTCALC" class="badge">INTCALC</a>
</div>
 

### Recuperação de Dados de Conta e Grupo de Desconto

Esta subtarefa acessa dois arquivos VSAM KSDS: ACCTFILE (dados de conta) e DISCGRP (grupos de desconto). O ACCTFILE contém informações detalhadas de cada conta de cartão de crédito, incluindo saldo devedor, limite de crédito, taxa de juros base e status da conta. O DISCGRP contém configurações de grupos de desconto que podem ser aplicados a determinadas categorias de clientes ou períodos. A subtarefa valida que a conta existe e está ativa antes de processar juros e taxas. Contas inativas, suspensas ou fechadas são identificadas e tratadas com regras especiais (por exemplo, sem aplicação de juros em contas fechadas). A subtarefa também verifica se o cliente se qualifica para algum grupo de desconto que possa reduzir a taxa de juros aplicável.
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTCALC" class="badge">INTCALC</a>
</div>
 

### Cálculo de Juros sobre Saldo Devedor

Esta subtarefa implementa o cálculo de juros compostos sobre o saldo devedor da conta. A fórmula aplicada é: Juros = Saldo Devedor × (Taxa Anual / 12) / 100, onde a taxa anual é obtida do arquivo ACCTFILE e ajustada conforme o grupo de desconto aplicável. Exemplo: Se o saldo devedor é R$ 1.000,00 e a taxa anual é 12% ao ano, o juros mensal seria: 1.000 × (12 / 12) / 100 = R$ 10,00. A subtarefa trata os seguintes casos especiais: (1) Saldo zero ou negativo: nenhum juros é aplicado; (2) Contas com atraso: a taxa de juros pode ser aumentada em até 2% conforme política de inadimplência; (3) Clientes com desconto especial: a taxa é reduzida conforme configurado no DISCGRP; (4) Períodos parciais: o cálculo é proporcional aos dias do período. Validações incluem verificação de valores negativos (rejeitados), valores acima do limite de crédito (sinalizados para revisão) e precisão decimal (arredondamento para 2 casas decimais).
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTCALC" class="badge">INTCALC</a>
</div>
 

### Cálculo e Aplicação de Taxas Administrativas

Esta subtarefa calcula e aplica diversas taxas administrativas conforme as políticas configuradas no sistema. As taxas incluem: (1) Taxa de Anuidade: valor fixo mensal/anual conforme tipo de cartão; (2) Taxa de Atraso: aplicada quando o pagamento mínimo não é realizado no prazo, calculada como percentual do saldo mínimo devido; (3) Taxa de Excesso de Limite: aplicada quando o saldo ultrapassa o limite de crédito, calculada como percentual do valor excedente; (4) Taxa de Transação Internacional: aplicada a transações em moeda estrangeira, geralmente 1-3% do valor da transação. Exemplo de cálculo de taxa de atraso: Se o saldo mínimo devido é R$ 500,00 e a taxa de atraso é 2%, a taxa aplicada seria: 500 × 2 / 100 = R$ 10,00. A subtarefa valida que as taxas não excedem limites máximos estabelecidos pela política de crédito. Caso uma taxa calculada ultrapasse o limite, ela é reduzida ao máximo permitido e registrada como exceção. Todas as taxas são acumuladas e adicionadas ao saldo devedor da conta.
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTCALC" class="badge">INTCALC</a>
</div>
 

### Geração de Arquivo de Transações de Saída

Esta subtarefa cria um novo arquivo de transações (TRANSACT) contendo todos os registros de juros e taxas calculados. O arquivo é criado como um novo dataset (DISP=NEW,CATLG,DELETE) com formato fixo (RECFM=F), comprimento de registro de 350 bytes (LRECL=350) e tamanho de bloco otimizado (BLKSIZE=0). O arquivo é alocado em espaço de disco (UNIT=SYSDA) com espaço inicial de 1 cilindro e extensão de 1 cilindro (SPACE=(CYL,(1,1),RLSE)), com liberação de espaço não utilizado (RLSE). Cada registro contém: número da conta, data de processamento, tipo de taxa/juros, valor calculado, saldo anterior, saldo novo, e código de status. O arquivo é catalogado no sistema de arquivos mainframe com versão incremental (+1) para rastreamento histórico. A subtarefa valida que cada registro foi escrito corretamente e que o arquivo foi fechado adequadamente. Caso ocorra erro de escrita, o job é abortado e o arquivo é deletado automaticamente conforme especificado em DISP.
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTCALC" class="badge">INTCALC</a>
</div>
 

### Relatório de Processamento e Tratamento de Erros

Esta subtarefa gera relatórios detalhados do processamento enviados para SYSPRINT. O relatório inclui: (1) Resumo de processamento: total de contas processadas, total de juros calculados, total de taxas aplicadas; (2) Exceções e erros: contas com problemas de dados, referências cruzadas não encontradas, valores fora de intervalo; (3) Detalhes de cada transação: número da conta, saldo anterior, juros aplicado, taxas aplicadas, saldo novo; (4) Estatísticas: distribuição de taxas por tipo, contas com atraso, contas em excesso de limite. O tratamento de erros inclui: validação de integridade de dados (rejeição de registros com campos obrigatórios vazios), validação de intervalo (rejeição de valores negativos ou acima de limites), validação de referência (rejeição de contas não encontradas). Erros críticos causam falha do job com código de retorno não-zero. Erros não-críticos são registrados no relatório e o processamento continua. A data de processamento (2022071800) é incluída em todos os registros para auditoria e rastreamento.
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTCALC" class="badge">INTCALC</a>
</div>
 

### Cálculo de Juros e Taxas

Executa o job JCL 'INTCALC.jcl' para calcular juros e taxas sobre os saldos de contas. Este job aplica as taxas de juros configuradas para cada tipo de conta e calcula os juros sobre o saldo devedor. Fórmula de cálculo: Juros = Saldo Devedor × (Taxa Anual / 365) × Número de Dias. Exemplo: Se uma conta tem saldo devedor de R$ 1.000,00, taxa anual de 12% (1% ao mês), e o período é de 30 dias, o cálculo seria: Juros = 1.000 × (0.12 / 365) × 30 = R$ 9,86. O job também calcula taxas administrativas, taxas de atraso se houver pagamentos vencidos, e outras taxas configuráveis. O job valida que os juros calculados não excedem limites máximos configurados. O script aguarda 5 segundos após o envio do job. Dependências: Depende de POSTTRAN.jcl para garantir que os saldos estão atualizados antes do cálculo de juros.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Verificação de Conectividade do Túnel FTP

Valida se o túnel FTP para o sistema mainframe Ensono está ativo e operacional antes de iniciar o ciclo de cálculo de juros. O script verifica a existência de um processo escutando na porta 2121 usando o comando 'ps f | grep -c "2121:"'. Se o resultado for igual a 1 (apenas o próprio grep encontrado), significa que o túnel não está em execução e o script encerra com mensagem de erro 'FTP Tunnel to Ensono not running.' Esta validação é crítica pois impede a execução de jobs JCL em um ambiente desconectado, evitando falhas de processamento e inconsistências de dados. A dependência é direta com a infraestrutura de conectividade FTP e o serviço de túnel Ensono.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_interest_calc.sh" class="badge">run_interest_calc.sh</a>
</div>
 

### Fechamento de Arquivos CICS

Executa o job JCL 'CLOSEFIL.jcl' para fechar todos os arquivos abertos no sistema CICS (Customer Information Control System) antes do início do ciclo de cálculo de juros. Este passo é essencial para garantir que nenhuma transação ativa esteja bloqueando os arquivos de dados que serão processados. O fechamento de arquivos previne deadlocks e corrupção de dados durante o processamento em lote. O script aguarda 5 segundos após o envio do job para permitir que o CICS finalize completamente o fechamento de todos os arquivos antes da próxima etapa. Regra de negócio: todos os arquivos CICS devem estar fechados antes de qualquer operação de cálculo de juros.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_interest_calc.sh" class="badge">run_interest_calc.sh</a>
</div>
 

### Execução do Cálculo de Juros

Executa o job JCL 'INTCALC.jcl' que realiza o cálculo de juros para todas as contas de cartão de crédito. Este job processa o saldo devedor de cada conta, aplica a taxa de juros mensal configurada e calcula o valor de juros a ser cobrado. O script aguarda 5 segundos após o envio do job para permitir que o processamento seja concluído. Regras de negócio implementadas: (1) Juros são calculados apenas sobre saldos devedores positivos; (2) A fórmula de cálculo é: Juros = Saldo Devedor × (Taxa Anual / 12 / 100), onde a taxa anual é configurável por tipo de cartão; (3) Juros são arredondados para duas casas decimais; (4) Contas com saldo zero ou crédito não recebem cobrança de juros; (5) Contas suspensas ou inativas são excluídas do cálculo. Exemplo: Uma conta com saldo devedor de R$ 1.000,00 e taxa anual de 12% resultaria em juros mensais de R$ 10,00 (1.000 × 0,12 / 12). Dependências: requer que os arquivos CICS estejam fechados e que os dados de transações diárias tenham sido consolidados.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_interest_calc.sh" class="badge">run_interest_calc.sh</a>
</div>
 

### Backup do Arquivo Mestre de Transações

Executa o job JCL 'TRANBKP.jcl' para criar uma cópia de segurança do arquivo mestre de transações antes de qualquer modificação durante o ciclo de cálculo de juros. Este backup é crítico para recuperação de dados em caso de falha durante o processamento. O arquivo de backup é armazenado em um dataset separado com timestamp ou versão sequencial. Regra de negócio: um backup completo deve ser mantido para cada ciclo de processamento de juros, permitindo auditoria e recuperação de dados. Tratamento de erros: se o backup falhar, o processamento subsequente deve ser interrompido para evitar perda de dados. Dependência: deve ser executado após o fechamento de arquivos CICS para garantir consistência dos dados.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_interest_calc.sh" class="badge">run_interest_calc.sh</a>
</div>
 

### Consolidação de Transações Diárias com Transações do Sistema

Executa o job JCL 'COMBTRAN.jcl' para combinar e consolidar as transações diárias processadas com as transações do sistema acumuladas. Este processo garante que todos os movimentos financeiros sejam considerados no cálculo de juros. O job realiza: (1) Leitura de transações diárias de um arquivo temporário; (2) Leitura de transações do sistema do arquivo mestre; (3) Merge ordenado por número de conta e data; (4) Validação de duplicatas; (5) Cálculo de saldos consolidados por conta. Regra de negócio: transações duplicadas são identificadas por número de conta, data, hora e valor, e apenas uma cópia é mantida. Tratamento de erros: transações com dados inválidos (conta inexistente, valor negativo inválido) são rejeitadas e registradas em arquivo de exceção. Dependência: requer que o backup de transações tenha sido concluído e que os dados de transações diárias estejam disponíveis.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_interest_calc.sh" class="badge">run_interest_calc.sh</a>
</div>
 

### Criação de Índice Alternativo no Arquivo de Transações

Executa o job JCL 'TRANIDX.jcl' para criar ou atualizar um índice alternativo (VSAM Alternate Index) no arquivo de transações, permitindo acesso rápido aos registros por critérios diferentes da chave primária. O índice alternativo é criado sobre o campo de número de conta, possibilitando consultas eficientes de todas as transações de uma conta específica. Este índice é essencial para: (1) Validação rápida de transações por conta durante o cálculo de juros; (2) Geração de relatórios de transações por cliente; (3) Auditoria de movimentações. O script aguarda 5 segundos após o envio do job para permitir que o índice seja completamente construído. Regra de negócio: o índice deve ser recriado após cada ciclo de consolidação de transações para manter a integridade referencial. Tratamento de erros: se a criação do índice falhar, o processamento pode continuar mas com degradação de performance. Dependência: requer que a consolidação de transações tenha sido concluída.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_interest_calc.sh" class="badge">run_interest_calc.sh</a>
</div>
 

### Reabertura de Arquivos CICS

Executa o job JCL 'OPENFIL.jcl' para reabrir todos os arquivos no sistema CICS após a conclusão do ciclo de cálculo de juros. Este passo finaliza o ciclo de processamento em lote e restaura o sistema ao estado operacional normal, permitindo que transações online sejam processadas novamente. O job realiza: (1) Abertura de todos os datasets CICS; (2) Validação de integridade dos arquivos; (3) Sincronização de buffers; (4) Ativação de listeners de transações. Regra de negócio: os arquivos devem ser reabertos apenas após a conclusão bem-sucedida de todas as etapas anteriores do ciclo de cálculo de juros. Tratamento de erros: se a reabertura falhar, o sistema permanece em modo offline até que a falha seja corrigida manualmente. Dependência: deve ser a última etapa do ciclo, executada após a criação do índice alternativo.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_interest_calc.sh" class="badge">run_interest_calc.sh</a>
</div>
 

### Orquestração Sequencial do Ciclo de Cálculo de Juros

Coordena a execução sequencial de todos os jobs JCL que compõem o ciclo de cálculo de juros, utilizando o protocolo FTP para enviar os jobs para o mainframe Ensono. O script implementa: (1) Validação prévia de conectividade; (2) Envio ordenado de 6 jobs JCL; (3) Pausas de 5 segundos entre jobs para permitir conclusão; (4) Tratamento de falhas de conexão. A sequência obrigatória é: CLOSEFIL → INTCALC → TRANBKP → COMBTRAN → TRANIDX → OPENFIL. Regra de negócio: cada job deve ser completado com sucesso antes do próximo ser iniciado; se um job falhar, o ciclo deve ser interrompido para evitar inconsistências. Tratamento de erros: se a conexão FTP cair durante a execução, o script encerra e requer intervenção manual. Validação: o script verifica a existência do túnel FTP antes de iniciar qualquer operação. Dependências: requer conectividade FTP ativa com o sistema Ensono e acesso aos arquivos JCL no diretório 'jcl/'.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_interest_calc.sh" class="badge">run_interest_calc.sh</a>
</div>
 
 
 