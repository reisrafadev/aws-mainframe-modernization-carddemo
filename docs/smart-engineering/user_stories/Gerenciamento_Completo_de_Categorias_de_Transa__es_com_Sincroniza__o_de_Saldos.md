# Gerenciamento Completo de Categorias de Transações com Sincronização de Saldos

## História de Usuário
Como um administrador do sistema de cartão de crédito, eu quero gerenciar categorias de transações e manter saldos sincronizados por categoria, para que o sistema possa classificar transações corretamente, aplicar limites específicos por categoria e gerar relatórios precisos de gastos por tipo de transação.


## Critérios de Aceitação

1. DADO que o sistema está sendo inicializado QUANDO o job de configuração é executado ENTÃO o arquivo VSAM de categorias (AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS) deve ser criado com estrutura KSDS, 6 bytes de chave, 60 bytes de registro fixo e alocação de 1 cilindro primário + 5 secundários no volume AWSHJ1

2. DADO que o arquivo VSAM de categorias foi criado QUANDO o comando REPRO é executado ENTÃO todos os registros do arquivo sequencial (AWS.M2.CARDDEMO.TRANCATG.PS) devem ser carregados no arquivo VSAM mantendo integridade de dados e estrutura de 60 bytes por registro

3. DADO que o arquivo VSAM de saldos de categorias precisa ser inicializado QUANDO o job de criação é executado ENTÃO o arquivo (AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS) deve ser criado com 17 bytes de chave, 50 bytes de registro fixo e SHAREOPTIONS(2 3) para permitir múltiplos leitores e um escritor

4. DADO que uma transação válida é processada para uma conta QUANDO o sistema calcula o saldo por categoria ENTÃO o novo saldo deve ser calculado como: Saldo Anterior + Valor (para débitos) ou Saldo Anterior - Valor (para créditos), com limite máximo de R$ 999.999,99 e permitindo saldos negativos

5. DADO que o arquivo de saldo de categorias foi atualizado QUANDO o job TCATBALF.jcl é executado ENTÃO os saldos agregados por categoria devem ser recalculados e sincronizados, e a soma de todos os saldos por categoria deve corresponder ao saldo total da conta

6. DADO que o arquivo de categorias de transação precisa ser atualizado QUANDO o job TRANCATG.jcl é executado ENTÃO as definições de categorias (código, descrição, limites padrão, regras de processamento) devem ser sincronizadas com as configurações atualizadas

7. DADO que um backup de categorias de transação é necessário QUANDO o job de backup é executado ENTÃO um Grupo de Dados Geracional (GDG) deve ser criado com nome AWS.M2.CARDDEMO.TRANCATG.PS.BKUP, limite de 5 gerações, LRECL=60, RECFM=FB, BLKSIZE=600 e alocação de 1 trilha com 1 trilha adicional

8. DADO que uma transação causaria overflow de saldo QUANDO o sistema valida o saldo por categoria ENTÃO a transação deve ser rejeitada e um erro deve ser registrado

9. DADO que uma categoria não é encontrada na tabela de tipos de transação QUANDO o sistema processa uma transação ENTÃO a transação deve ser rejeitada e um tratamento de erro deve ser acionado

10. DADO que o arquivo VSAM de categorias já existe QUANDO o job de inicialização é executado ENTÃO o arquivo existente deve ser excluído de forma idempotente (SET MAXCC = 0) antes da criação de uma nova versão

11. DADO que o arquivo de origem para backup não existe QUANDO o job de backup é executado ENTÃO a validação implícita deve verificar a existência do dataset e disponibilidade de espaço em disco

12. DADO que múltiplas transações são processadas simultaneamente QUANDO o arquivo VSAM de saldos é acessado ENTÃO o sistema deve permitir múltiplos leitores simultâneos com controle de concorrência (SHAREOPTIONS(2 3))

13. DADO que um saldo de categoria é atualizado QUANDO o registro é modificado ENTÃO o timestamp deve ser atualizado e o histórico de saldos diários deve ser mantido

14. DADO que o job de atualização de saldos é executado QUANDO a condição COND=(0,NE) é avaliada ENTÃO o STEP40 deve executar condicionalmente baseado no sucesso do STEP30

15. DADO que o arquivo VSAM de saldos de categorias é criado QUANDO a opção ERASE é ativada ENTÃO a limpeza segura de espaço liberado deve ser garantida
 
 


## Cenários de Teste

1. Verificar que o arquivo VSAM de categorias (TRANCATG.VSAM.KSDS) é criado com sucesso com estrutura KSDS, chave de 6 bytes na posição 0 e registro de 60 bytes quando o job de inicialização é executado

2. Confirmar que todos os registros do arquivo sequencial (TRANCATG.PS) são carregados no arquivo VSAM sem perda de dados quando o comando REPRO é executado

3. Validar que o arquivo VSAM de saldos de categorias (TCATBALF.VSAM.KSDS) é criado com chave de 17 bytes, registro de 50 bytes e SHAREOPTIONS(2 3) quando o job de criação é executado

4. Verificar que uma transação de débito de R$ 150,50 em categoria 'Alimentação' com saldo anterior de R$ 1.000,00 resulta em novo saldo de R$ 1.150,50

5. Confirmar que uma transação de crédito de R$ 100,00 em categoria 'Saques' com saldo anterior de R$ 500,00 resulta em novo saldo de R$ 400,00

6. Validar que uma transação que causaria saldo superior a R$ 999.999,99 é rejeitada com mensagem de erro apropriada

7. Verificar que uma transação com categoria não encontrada na tabela de tipos é rejeitada e registrada como erro

8. Confirmar que o saldo negativo é permitido quando uma transação de crédito excede o saldo anterior

9. Validar que o job TCATBALF.jcl recalcula corretamente os saldos agregados quando 100 transações de compra totalizando R$ 5.000,00 são processadas

10. Verificar que a soma de todos os saldos por categoria corresponde ao saldo total da conta após execução do job TCATBALF.jcl

11. Confirmar que o job TRANCATG.jcl sincroniza as definições de categorias (código, descrição, limites) com as configurações atualizadas

12. Validar que o GDG de backup (TRANCATG.PS.BKUP) é criado com limite de 5 gerações e descarte automático de versões antigas

13. Verificar que o arquivo de backup é copiado com LRECL=60, RECFM=FB, BLKSIZE=600 quando o job IEBGENER é executado

14. Confirmar que a exclusão do arquivo VSAM existente é idempotente e não gera erro crítico quando o arquivo não existe (SET MAXCC = 0)

15. Validar que o arquivo VSAM de categorias pode ser acessado por múltiplos leitores simultâneos com controle de concorrência

16. Verificar que o timestamp é atualizado quando um saldo de categoria é modificado

17. Confirmar que o histórico de saldos diários é mantido para cada categoria de transação

18. Validar que o STEP40 executa condicionalmente baseado no sucesso do STEP30 quando COND=(0,NE) é aplicada

19. Verificar que a validação implícita detecta quando o dataset de origem não existe antes de executar o backup

20. Confirmar que a validação implícita verifica disponibilidade de espaço em disco antes de alocar 1 trilha com 1 trilha adicional

21. Validar que o arquivo VSAM de saldos de categorias implementa limpeza segura de espaço liberado quando ERASE é ativado

22. Verificar que o arquivo VSAM de categorias mantém índice separado para acesso rápido aos registros por chave primária

23. Confirmar que a estrutura de dados permite identificação única de cada categoria de transação através da chave de 6 bytes

24. Validar que o arquivo VSAM de saldos de categorias permite identificação única através da chave de 17 bytes (combinação de conta e categoria)

25. Verificar que o job de atualização de saldos sincroniza com a atualização do arquivo mestre de transações

26. Confirmar que transações são agrupadas corretamente por categoria para cálculo de saldos agregados

27. Validar que o sistema rejeita transações que causariam overflow de saldo com mensagem de erro apropriada

28. Verificar que o tratamento de categorias não encontradas é sincronizado com a atualização do arquivo mestre

29. Confirmar que o arquivo de dados plano (TRANCATG.PS) está disponível e populado antes do carregamento REPRO

30. Validar que cada registro carregado no arquivo VSAM tem exatamente 60 bytes para compatibilidade com a estrutura

31. Verificar que a chave primária (6 bytes) está presente em cada registro para indexação adequada no arquivo VSAM de categorias

32. Confirmar que a chave primária (17 bytes) está presente em cada registro para indexação adequada no arquivo VSAM de saldos
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador do Sistema"]
    
    Admin -->|Gerencia| CatMgmt["Gerenciamento de Categorias"]
    Admin -->|Monitora| BalMgmt["Sincronização de Saldos"]
    
    CatMgmt -->|Inicializa| CatInit["Job de Inicialização<br/>TRANCATG.jcl"]
    CatMgmt -->|Atualiza| CatUpdate["Job de Atualização<br/>TRANCATG.jcl"]
    CatMgmt -->|Faz Backup| CatBackup["Job de Backup<br/>GDG TRANCATG.PS.BKUP"]
    
    CatInit -->|Cria| VSAMCat["Arquivo VSAM Categorias<br/>TRANCATG.VSAM.KSDS<br/>Chave: 6 bytes<br/>Registro: 60 bytes"]
    CatInit -->|Carrega via REPRO| PSCat["Arquivo Sequencial<br/>TRANCATG.PS"]
    PSCat -->|Dados| VSAMCat
    
    CatUpdate -->|Sincroniza| VSAMCat
    CatBackup -->|Preserva| VSAMCat
    
    BalMgmt -->|Inicializa| BalInit["Job de Inicialização<br/>TCATBALF.jcl"]
    BalMgmt -->|Recalcula| BalUpdate["Job de Atualização<br/>TCATBALF.jcl"]
    
    BalInit -->|Cria| VSAMBal["Arquivo VSAM Saldos<br/>TCATBALF.VSAM.KSDS<br/>Chave: 17 bytes<br/>Registro: 50 bytes<br/>SHAREOPTIONS(2 3)"]
    
    TransProc["Processamento de Transações"]
    TransProc -->|Valida Categoria| VSAMCat
    TransProc -->|Calcula Saldo| CalcSaldo["Cálculo de Saldo<br/>Débito: Anterior + Valor<br/>Crédito: Anterior - Valor<br/>Limite: R$ 999.999,99"]
    
    CalcSaldo -->|Valida Overflow| ValidOver["Validação de Overflow"]
    ValidOver -->|Sucesso| UpdateBal["Atualiza Saldo"]
    ValidOver -->|Erro| RejectTrans["Rejeita Transação"]
    
    UpdateBal -->|Escreve| VSAMBal
    UpdateBal -->|Atualiza Timestamp| HistSaldo["Histórico de Saldos<br/>Diários por Categoria"]
    
    BalUpdate -->|Agrega| VSAMBal
    BalUpdate -->|Sincroniza| TotalBal["Saldo Total da Conta"]
    
    VSAMBal -->|Múltiplos Leitores| ConcControl["Controle de Concorrência<br/>SHAREOPTIONS(2 3)"]
    
    RejectTrans -->|Registra| ErrorLog["Log de Erros<br/>Categoria não encontrada<br/>Overflow de saldo"]
    
    RelatorioGasto["Relatórios de Gastos<br/>por Categoria"]
    VSAMBal -->|Alimenta| RelatorioGasto
    VSAMCat -->|Alimenta| RelatorioGasto
    
    LimitesCat["Aplicação de Limites<br/>por Categoria"]
    VSAMCat -->|Limites Padrão| LimitesCat
    LimitesCat -->|Valida| TransProc
    
    style Admin fill:#e1f5ff
    style CatMgmt fill:#fff3e0
    style BalMgmt fill:#f3e5f5
    style VSAMCat fill:#e8f5e9
    style VSAMBal fill:#e8f5e9
    style TransProc fill:#fce4ec
    style RelatorioGasto fill:#f1f8e9
    style ErrorLog fill:#ffebee
```
 


## Subtarefas

### Criação de Grupos de Dados Geracionais (GDG) para Categorias de Transação

Este subtask implementa a criação e configuração de um Grupo de Dados Geracional para armazenar backups de dados de categorias de transação. Utiliza o programa IDCAMS para definir a estrutura GDG com o nome 'AWS.M2.CARDDEMO.TRANCATG.PS.BKUP'. A configuração especifica um limite de 5 gerações (LIMIT(5)), garantindo que apenas as versões mais recentes sejam retidas, com descarte automático de versões antigas (SCRATCH). O sistema copia dados do dataset de origem 'AWS.M2.CARDDEMO.TRANCATG.PS' para a primeira geração do backup utilizando o programa IEBGENER. O dataset de destino é configurado com: comprimento de registro (LRECL) de 60 bytes, formato de registro fixo bloqueado (RECFM=FB), tamanho de bloco (BLKSIZE) de 600 bytes, e alocação de espaço de 1 trilha com 1 trilha adicional (SPACE=(TRK,(1,1),RLSE)). A condição (COND=(0,NE)) no STEP40 assegura execução condicional baseada no sucesso do STEP30. O sistema implementa validação implícita através da verificação de existência do dataset de origem e disponibilidade de espaço em disco. Dependências incluem a disponibilidade do dataset de origem e recursos de armazenamento adequados.
 

#### Referências
<div class="badges">
  <a href="/BATCH/DEFGDGD" class="badge">DEFGDGD</a>
</div>
 

### Cálculo e Atualização de Saldos por Categoria de Transação

Este subtask calcula os saldos acumulados por categoria de transação para cada conta e atualiza o arquivo TCATBALF.VSAM.KSDS. Para cada transação válida, o sistema: (1) Identifica a categoria da transação através da tabela de tipos de transação; (2) Recupera o saldo anterior da categoria para a conta específica; (3) Calcula o novo saldo aplicando a fórmula: Novo Saldo = Saldo Anterior + Valor da Transação (para débitos) ou Novo Saldo = Saldo Anterior - Valor da Transação (para créditos); (4) Atualiza o registro de saldo de categoria com o novo valor e timestamp. Exemplo de cálculo: Se uma conta possui saldo anterior de R$ 1.000,00 na categoria 'Alimentação' e uma transação de R$ 150,50 é processada, o novo saldo será R$ 1.150,50. As regras de negócio incluem: (1) Saldos negativos são permitidos (representam créditos); (2) Cada categoria mantém histórico de saldos diários; (3) Saldos são consolidados por data de processamento; (4) Limite máximo de saldo por categoria é de R$ 999.999,99. O tratamento de erros inclui: rejeição de transações que causariam overflow de saldo, tratamento de categorias não encontradas, e sincronização com atualização do arquivo mestre. Dependências incluem acesso ao arquivo TCATBALF.VSAM.KSDS e informações de tipo de transação.
 

#### Referências
<div class="badges">
  <a href="/BATCH/POSTTRAN" class="badge">POSTTRAN</a>
</div>
 

### Atualização do Arquivo de Saldo de Categoria de Transação

Subtarefa que executa o job JCL 'TCATBALF.jcl' para atualizar o arquivo de saldo de categoria de transação no mainframe. Este arquivo mantém os saldos acumulados por categoria de transação (por exemplo, compras, saques, transferências) para cada conta. O job sincroniza estes saldos com base nas transações processadas. O arquivo é crítico para operações de limite de categoria onde o sistema valida se uma transação proposta não excederia o limite estabelecido para aquela categoria. Por exemplo, se uma conta tem limite de R$ 5.000,00 para saques e já utilizou R$ 3.500,00, o sistema pode autorizar apenas saques até R$ 1.500,00. A subtarefa depende da atualização prévia do arquivo mestre de transações para garantir que os saldos reflitam as transações mais recentes. A precisão deste arquivo é crítica para controle de risco e conformidade com limites de transação.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Atualização do Arquivo de Categoria de Transação

Subtarefa que executa o job JCL 'TRANCATG.jcl' para atualizar o arquivo de categoria de transação no mainframe. Este arquivo define as categorias de transação disponíveis no sistema (por exemplo, 'Compra em Loja', 'Saque em Caixa Eletrônico', 'Transferência Bancária', 'Pagamento de Conta') e suas propriedades como código de categoria, descrição, limites padrão e regras de processamento. O job sincroniza as definições de categoria com configurações atualizadas. O arquivo é fundamental para classificação de transações e aplicação de regras específicas por categoria. A subtarefa depende do fechamento prévio de arquivos CICS. Mudanças neste arquivo afetam como as transações são classificadas e processadas em todo o sistema.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Atualização de Saldo de Categorias de Transações

Executa o job JCL 'TCATBALF.jcl' para atualizar o arquivo de saldos por categoria de transação. Este job calcula e sincroniza os saldos agregados para cada categoria de transação (por exemplo: compras, saques, transferências, pagamentos). O job agrupa todas as transações por categoria e calcula o saldo total para cada uma. Exemplo: Se existem 100 transações de compra totalizando R$ 5.000,00, o saldo da categoria 'Compras' será atualizado para R$ 5.000,00. O job valida que a soma de todos os saldos por categoria corresponde ao saldo total da conta. Dependências: Depende de TRANBKP.jcl para garantir que os dados de transações estão consistentes.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Atualização do Arquivo de Saldo de Categorias de Transação

Executa o job JCL 'TCATBALF.jcl' para atualizar e sincronizar o arquivo de saldo de categorias de transação (Transaction Category Balance File). Este job recalcula e atualiza os saldos agregados por categoria de transação, permitindo relatórios e análises por tipo de transação (compras, saques, transferências, etc.). O arquivo de saldo de categorias é utilizado para gerar relatórios gerenciais e para validações de limite por categoria. Este job é executado como o terceiro na sequência, após a atualização do arquivo mestre de contas.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_posting.sh" class="badge">run_posting.sh</a>
</div>
 

### Exclusão de Arquivo VSAM de Saldo de Categoria de Transação

Esta subtarefa é responsável pela exclusão segura do arquivo VSAM (Virtual Storage Access Method) existente de saldo de categorias de transações antes de criar uma nova versão. O processo utiliza o programa IDCAMS (IBM Data Class Access Method Services) para remover o cluster VSAM nomeado 'AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS' do volume de armazenamento AWSHJ1. A exclusão é executada de forma idempotente, ou seja, se o arquivo não existir, a operação não gera erro crítico (SET MAXCC = 0 garante que o código de retorno máximo seja zerado). Esta abordagem permite que o job possa ser executado múltiplas vezes sem falhas. A subtarefa é essencial para garantir que dados obsoletos ou corrompidos não persistam no sistema, mantendo a integridade dos dados de saldo de categorias de transações. Dependências: Requer acesso ao programa IDCAMS do sistema operacional z/OS e permissões de exclusão no volume AWSHJ1.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>
</div>
 

### Criação de Arquivo VSAM de Saldo de Categoria de Transação

Esta subtarefa cria um novo arquivo VSAM do tipo KSDS (Keyed Sequential Data Set) para armazenar os saldos de categorias de transações. O arquivo é definido com as seguintes especificações: Nome do cluster: 'AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS'; Alocação de espaço: 1 cilindro primário e 5 cilindros secundários no volume AWSHJ1; Tamanho da chave: 17 bytes começando na posição 0 (offset 0), permitindo identificação única de cada categoria de transação; Tamanho do registro: fixo de 50 bytes (tanto mínimo quanto máximo), garantindo estrutura consistente; Opções de compartilhamento: SHAREOPTIONS(2 3) permite múltiplos leitores simultâneos e um escritor exclusivo, otimizando concorrência; Erase: ativa a limpeza segura de espaço liberado; Estrutura indexada: mantém índice separado para acesso rápido aos registros. O arquivo é organizado em dois componentes: dados (DATA) e índice (INDEX), ambos com nomes derivados do cluster principal. Esta estrutura permite acesso eficiente por chave primária aos saldos de categorias. Dependências: Requer programa IDCAMS, volume AWSHJ1 disponível e espaço em disco suficiente (mínimo 6 cilindros).
 

#### Referências
<div class="badges">
  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>
</div>
 

### Inicialização de Arquivo VSAM de Categorias de Transação

Esta subtarefa é responsável pela criação e configuração inicial do arquivo VSAM (Virtual Storage Access Method) que armazena as categorias de transações do sistema. O processo executa as seguintes operações:

**Regras de Negócio Implementadas:**
- Exclusão segura de arquivo VSAM existente antes da recriação, garantindo que não haja conflitos de dados ou estruturas obsoletas
- Criação de um novo arquivo VSAM com estrutura de índice (KSDS - Keyed Sequential Data Set) para acesso rápido às categorias de transação

**Especificações Técnicas do Arquivo:**
- Nome do cluster: AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS
- Tamanho de alocação: 1 cilindro primário + 5 cilindros secundários
- Volume de armazenamento: AWSHJ1
- Tamanho da chave: 6 bytes (posição 0 no registro)
- Tamanho do registro: 60 bytes (fixo, tanto mínimo quanto máximo)
- Opções de compartilhamento: SHAREOPTIONS(2 3) - permite leitura concorrente e escrita exclusiva
- Recurso de segurança: ERASE ativado para limpeza segura de dados
- Tipo de índice: INDEXED (acesso por chave primária)

**Validação e Restrições:**
- O arquivo deve ser criado em volume específico (AWSHJ1) conforme configuração de infraestrutura
- Registros devem ter exatamente 60 bytes de comprimento
- Chave primária deve ter 6 bytes de comprimento, iniciando na posição 0
- O arquivo suporta múltiplos acessos simultâneos com controle de concorrência

**Tratamento de Erros:**
- Comando SET MAXCC = 0 garante que a exclusão de arquivo inexistente não cause falha no job
- Qualquer erro na criação do cluster é reportado através do SYSPRINT
- O job utiliza classe de prioridade A com notificação ao usuário em caso de falha

**Dependências:**
- Depende do programa IDCAMS (ferramenta de gerenciamento de catálogo do mainframe)
- Requer acesso ao volume AWSHJ1 e permissões de criação de datasets
- Integra-se com o arquivo de dados plano (AWS.M2.CARDDEMO.TRANCATG.PS) para população inicial
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANCATG" class="badge">TRANCATG</a>
</div>
 

### Carregamento de Dados de Categorias de Transação em Arquivo VSAM

Esta subtarefa realiza a migração de dados de categorias de transação de um arquivo sequencial plano (PS - Physical Sequential) para o arquivo VSAM recém-criado, utilizando o comando REPRO (Reproduce) do IDCAMS.

**Regras de Negócio Implementadas:**
- Transferência completa de todos os registros de categorias de transação do arquivo de origem para o arquivo VSAM indexado
- Preservação da integridade dos dados durante a migração
- Manutenção da estrutura de registros de 60 bytes durante a cópia

**Processo de Carregamento:**
- Arquivo de entrada (INFILE): AWS.M2.CARDDEMO.TRANCATG.PS (arquivo sequencial plano com dados de categorias)
- Arquivo de saída (OUTFILE): AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS (arquivo VSAM indexado)
- Modo de acesso: DISP=SHR para arquivo de entrada (compartilhado), DISP=OLD para arquivo de saída (acesso exclusivo)
- Todos os registros são copiados mantendo sua sequência original

**Validação e Restrições:**
- O arquivo de origem deve existir e estar acessível antes da execução
- O arquivo VSAM de destino deve ter sido criado com sucesso na etapa anterior
- Cada registro deve ter exatamente 60 bytes para compatibilidade com a estrutura VSAM
- A chave primária (6 bytes) deve estar presente em cada registro para indexação adequada

**Tratamento de Erros:**
- Erros de leitura do arquivo de origem são reportados no SYSPRINT
- Erros de escrita no arquivo VSAM causam interrupção do processo com mensagem de erro
- O job falha se o arquivo de origem não existir ou estiver inacessível
- Registros com tamanho incorreto causam erro de validação

**Dependências:**
- Depende da conclusão bem-sucedida da subtarefa de inicialização do arquivo VSAM
- Requer que o arquivo de dados plano (AWS.M2.CARDDEMO.TRANCATG.PS) esteja disponível e populado
- Utiliza o programa IDCAMS para execução do comando REPRO
- Integra-se com o sistema de gerenciamento de datasets do mainframe
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANCATG" class="badge">TRANCATG</a>
</div>
 
 
 