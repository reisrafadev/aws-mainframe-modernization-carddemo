# Migração Completa de Dados de Clientes e Contas do Sistema CardDemo

## História de Usuário
Como um administrador de dados do mainframe, eu quero executar um processo automatizado e orquestrado de migração de dados de clientes e contas de arquivos sequenciais para estruturas VSAM, com validação de conectividade, backup de dados de teste, limpeza de arquivos anteriores e geração de múltiplos formatos de saída, para que o sistema CardDemo seja atualizado com dados consistentes, íntegros e disponíveis para operações online sem interrupção de serviço.


## Critérios de Aceitação

1. DADO que o túnel FTP para o mainframe Ensono está ativo QUANDO o script de migração é iniciado ENTÃO a validação de conectividade confirma que a porta 2121 está em execução e o processo continua

2. DADO que a região CICS CICSAWSA está ativa QUANDO o primeiro passo de fechamento é executado ENTÃO o comando CEMT encerra com sucesso o acesso ao arquivo CUSTDAT e nenhuma transação ativa permanece acessando o arquivo

3. DADO que existe um arquivo VSAM anterior AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS QUANDO o passo de exclusão é executado ENTÃO o IDCAMS deleta o cluster com sucesso e o código de retorno é tratado como sucesso mesmo se o arquivo não existir (MAXCC=0 para RC≤08)

4. DADO que o volume AWSHJ1 possui espaço livre suficiente QUANDO a estrutura VSAM é criada ENTÃO o IDCAMS cria um cluster KSDS com especificações corretas: 1 cilindro primário + 5 secundários, chave de 9 bytes na posição 0, registros de 500 bytes fixos, SHAREOPTIONS(2 3), erase ativo e índice automático

5. DADO que o arquivo sequencial AWS.M2.CARDDEMO.CUSTDATA.PS contém registros válidos de 500 bytes com chaves únicas QUANDO o comando REPRO é executado ENTÃO todos os registros são copiados para o VSAM KSDS com validação de unicidade de chave e a operação completa com sucesso

6. DADO que o arquivo sequencial contém registros com chaves duplicadas QUANDO o REPRO é executado ENTÃO o job falha, nenhum dado é inserido no VSAM (transação atômica) e uma mensagem de erro é gerada

7. DADO que o arquivo sequencial está vazio QUANDO o REPRO é executado ENTÃO a operação completa com sucesso sem inserir registros no VSAM

8. DADO que o arquivo sequencial contém registros com tamanho diferente de 500 bytes QUANDO o REPRO é executado ENTÃO o job falha com erro de validação de tamanho de registro

9. DADO que a migração de dados foi concluída com sucesso QUANDO o passo de abertura de arquivos CICS é executado ENTÃO o comando CEMT reabre o arquivo CUSTDAT na região CICSAWSA e o arquivo fica disponível para transações online

10. DADO que a migração falhou em qualquer etapa anterior QUANDO o passo de abertura de arquivos CICS é acionado ENTÃO a abertura não é executada e o arquivo permanece indisponível

11. DADO que o dataset de teste FTP AWS.M2.CARDEMO.FTP.TEST existe QUANDO o passo de backup é executado ENTÃO o IDCAMS REPRO copia todos os registros para AWS.M2.CARDEMO.FTP.TEST.BKUP mantendo integridade estrutural byte-a-byte

12. DADO que os arquivos de saída anteriores existem (PSCOMP, ARRYPS, VBPS) QUANDO o passo de pré-limpeza é executado ENTÃO o IEFBR14 deleta os três datasets com DISP=(MOD,DELETE,DELETE) e o processo continua sem erro se algum arquivo não existir

13. DADO que o arquivo VSAM KSDS AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS contém dados mestres de contas QUANDO o programa CBACT01C é executado ENTÃO o programa lê sequencialmente todos os registros do arquivo com acesso compartilhado (SHR)

14. DADO que o programa CBACT01C processa registros do VSAM QUANDO os dados são transformados ENTÃO o arquivo de saída PSCOMP é criado com exatamente 107 bytes por registro em formato FB (Fixed Block) e catalogado

15. DADO que o programa CBACT01C processa registros do VSAM QUANDO os dados são transformados ENTÃO o arquivo de saída ARRYPS é criado com exatamente 110 bytes por registro em formato FB (Fixed Block) e catalogado

16. DADO que o programa CBACT01C processa registros do VSAM QUANDO os dados são transformados ENTÃO o arquivo de saída VBPS é criado com formato VB (Variable Block), máximo de 84 bytes por registro incluindo RDW de 4 bytes, e catalogado

17. DADO que os três arquivos de saída são criados QUANDO a alocação de espaço é configurada ENTÃO cada arquivo recebe 1 cilindro primário + 2 cilindros secundários com liberação automática (RLSE) na unidade SYSAD

18. DADO que o programa CBACT01C processa registros QUANDO um registro tem tamanho incorreto ENTÃO o job falha com erro de validação e nenhum dado é gravado

19. DADO que o programa CBACT01C completa a execução QUANDO os relatórios são gerados ENTÃO SYSOUT e SYSPRINT capturam mensagens gerais, estatísticas de processamento, número de registros lidos/gravados, erros encontrados e códigos de retorno com classe H (Hold)

20. DADO que o job é submetido QUANDO a execução é concluída ENTÃO o usuário que submeteu recebe notificação automática através de NOTIFY=&SYSUID

21. DADO que o dataset de entrada do REPRTEST AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS está disponível QUANDO o procedimento REPROC é invocado ENTÃO o job copia dados para AWS.M2.CARDDEMO.TRANSACT.BKUP(+1) com versionamento geracional automático

22. DADO que o REPRTEST é executado QUANDO a alocação é configurada ENTÃO o dataset de saída recebe LRECL=350, RECFM=FB, BLKSIZE=0 (otimizado), 1 cilindro primário + 1 secundário com RLSE na unidade SYSDA

23. DADO que a orquestração sequencial é iniciada QUANDO todos os pré-requisitos são satisfeitos ENTÃO os 12 jobs são executados em ordem: (1) Fechamento CICS, (2-10) Atualizações mestres em sequência respeitando dependências, (11) Abertura CICS, com delays de 5 segundos entre operações críticas

24. DADO que um job na sequência de orquestração falha QUANDO a execução é interrompida ENTÃO o sistema não executa os jobs subsequentes e gera mensagem de erro indicando qual job falhou

25. DADO que a orquestração completa com sucesso QUANDO todas as 12 operações são executadas ENTÃO mensagens de eco indicam o progresso de cada job e o sistema fica com dados consistentes e disponível para operações online

26. DADO que o arquivo VSAM não pode ser lido ou está corrompido QUANDO o programa CBACT01C tenta acessá-lo ENTÃO o job retorna código de erro, falha e requer reexecução após correção do arquivo fonte

27. DADO que o dataset de entrada do REPRTEST não está disponível QUANDO o procedimento REPROC é invocado ENTÃO o job falha com código de erro apropriado e o dataset de saída é deletado

28. DADO que não há espaço em disco suficiente para o backup FTP QUANDO o REPRO é executado ENTÃO o job é interrompido com código de erro apropriado

29. DADO que a região CICS CICSAWSA não está ativa QUANDO o passo de fechamento ou abertura é executado ENTÃO o comando CEMT falha e o job é interrompido prevenindo corrupção de dados

30. DADO que o volume AWSHJ1 não possui espaço livre suficiente QUANDO a estrutura VSAM é criada ENTÃO o IDCAMS falha com erro de alocação de espaço e o job é interrompido
 
 


## Cenários de Teste

1. Verificar que a validação de conectividade FTP detecta corretamente quando o túnel na porta 2121 está em execução e permite prosseguimento do script

2. Verificar que a validação de conectividade FTP encerra o script com mensagem 'FTP Tunnel to Ensono not running' quando o processo não está ativo

3. Confirmar que o comando CEMT fecha com sucesso o arquivo CUSTDAT na região CICSAWSA e nenhuma transação ativa permanece acessando o arquivo

4. Confirmar que o IDCAMS deleta o cluster VSAM anterior mesmo se o arquivo não existir, retornando MAXCC=0 para RC≤08

5. Confirmar que o IDCAMS cria a estrutura VSAM com todas as especificações corretas: cilindros, chave de 9 bytes, registros de 500 bytes, SHAREOPTIONS(2 3), erase e índice

6. Validar que o REPRO copia todos os registros do arquivo sequencial para o VSAM com validação de unicidade de chave

7. Validar que o REPRO rejeita registros com chaves duplicadas e falha a transação atomicamente sem inserir dados

8. Validar que o REPRO completa com sucesso quando o arquivo sequencial está vazio

9. Validar que o REPRO falha com erro de validação quando encontra registros com tamanho diferente de 500 bytes

10. Validar que o REPRO falha quando encontra registros com chaves malformadas ou ausentes

11. Confirmar que o comando CEMT reabre o arquivo CUSTDAT após migração bem-sucedida e o arquivo fica disponível para transações online

12. Confirmar que o arquivo CUSTDAT permanece indisponível se a migração falhar em qualquer etapa anterior

13. Confirmar que o IDCAMS REPRO copia todos os registros do dataset FTP TEST para o backup mantendo integridade byte-a-byte

14. Confirmar que o IEFBR14 deleta os três arquivos de saída anteriores (PSCOMP, ARRYPS, VBPS) com DISP=(MOD,DELETE,DELETE)

15. Confirmar que o IEFBR14 continua sem erro se algum dos três arquivos não existir

16. Confirmar que o programa CBACT01C lê sequencialmente todos os registros do arquivo VSAM com acesso compartilhado

17. Confirmar que o arquivo PSCOMP é criado com exatamente 107 bytes por registro em formato FB e catalogado

18. Confirmar que o arquivo ARRYPS é criado com exatamente 110 bytes por registro em formato FB e catalogado

19. Confirmar que o arquivo VBPS é criado com formato VB, máximo de 84 bytes por registro com RDW de 4 bytes, e catalogado

20. Confirmar que cada arquivo de saída recebe alocação de 1 cilindro primário + 2 cilindros secundários com RLSE

21. Validar que o job falha quando um registro tem tamanho incorreto e nenhum dado é gravado

22. Validar que SYSOUT e SYSPRINT capturam mensagens gerais, estatísticas, número de registros e códigos de retorno com classe H

23. Validar que o usuário recebe notificação automática ao término do job através de NOTIFY=&SYSUID

24. Validar que o REPRTEST copia dados do VSAM KSDS de transações para backup com versionamento geracional (+1)

25. Validar que o REPRTEST aloca espaço com LRECL=350, RECFM=FB, BLKSIZE=0, 1 cilindro primário + 1 secundário com RLSE

26. Validar que a orquestração sequencial executa os 12 jobs em ordem respeitando dependências entre eles

27. Validar que a orquestração aplica delays de 5 segundos entre operações críticas para permitir processamento adequado

28. Validar que a orquestração interrompe a execução quando um job falha e gera mensagem indicando qual job falhou

29. Validar que mensagens de eco indicam o progresso de cada job durante a orquestração

30. Validar que o sistema fica com dados consistentes e disponível para operações online após orquestração bem-sucedida

31. Validar que o job falha quando o arquivo VSAM está corrompido e requer reexecução após correção

32. Validar que o REPRTEST falha quando o dataset de entrada não está disponível e deleta o dataset de saída

33. Validar que o REPRO FTP falha quando não há espaço em disco suficiente para o backup

34. Validar que o fechamento CICS falha quando a região CICSAWSA não está ativa e interrompe o job

35. Validar que a criação VSAM falha quando o volume AWSHJ1 não possui espaço livre suficiente

36. Validar que registros com tamanho de 500 bytes são corretamente acomodados no VSAM com chave de 9 bytes

37. Validar que o arquivo VBPS economiza espaço para registros menores através do formato variável

38. Validar que a alocação dinâmica de espaço expande em incrementos de cilindros secundários conforme necessário

39. Validar que a liberação automática (RLSE) libera espaço não utilizado após conclusão do job

40. Validar que o acesso compartilhado (SHR) permite múltiplos leitores simultâneos do arquivo VSAM

41. Validar que o SHAREOPTIONS(2 3) permite múltiplos leitores e um escritor com controle de integridade

42. Validar que a limpeza de arquivos anteriores não afeta a execução se os arquivos não existirem

43. Validar que a migração é atômica: ou todos os dados são migrados ou nenhum é inserido no VSAM

44. Validar que o índice VSAM é criado automaticamente para acesso rápido por chave

45. Validar que o erase VSAM ativa limpeza segura de espaço liberado
 
 

 


## Subtarefas

### Fechamento de Arquivos CICS

Responsável por fechar os arquivos de dados de clientes na região CICS antes do processo de migração. Executa o comando CEMT (CICS Execution Management Tool) para encerrar o acesso ao arquivo CUSTDAT na região CICSAWSA. Este passo é crítico para garantir que nenhuma transação ativa esteja acessando o arquivo durante a recriação da estrutura VSAM. A tarefa utiliza o programa SDSF (System Display and Search Facility) para enviar comandos de controle à região CICS. Tratamento de erros: se o comando falhar, a execução do job é interrompida, prevenindo corrupção de dados. Dependência: requer que a região CICS CICSAWSA esteja ativa e respondendo a comandos.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>
</div>
 

### Exclusão de Arquivo VSAM Existente

Remove o arquivo VSAM (Virtual Storage Access Method) de dados de clientes existente antes de criar uma nova estrutura. Utiliza o programa IDCAMS (VSAM Integrated Data Cluster Access Method Services) para deletar o cluster AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS. A operação inclui tratamento de erro que define MAXCC (Maximum Condition Code) para 0 se o código de retorno for menor ou igual a 08, permitindo que o job continue mesmo se o arquivo não existir (cenário esperado na primeira execução). Regra de negócio: garante que não haja conflitos de nomes ou estruturas duplicadas. Edge case: se o arquivo não existe, a operação retorna código 8, que é tratado como sucesso. Dependência: requer acesso ao catálogo de dados e permissões para deletar recursos VSAM.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>
</div>
 

### Criação de Estrutura VSAM para Dados de Clientes

Cria uma nova estrutura VSAM KSDS (Keyed Sequential Data Set) para armazenar dados de clientes. Utiliza IDCAMS com as seguintes especificações: Nome do cluster: AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS; Alocação: 1 cilindro primário + 5 cilindros secundários (total de 6 cilindros); Volume: AWSHJ1; Chave: 9 bytes de comprimento começando na posição 0 (identificador único do cliente); Tamanho de registro: 500 bytes fixos (tanto para registro primário quanto para registro secundário); Opções de compartilhamento: SHAREOPTIONS(2 3) permite múltiplos leitores simultâneos e um escritor com controle de integridade; Erase: ativa a limpeza segura de espaço liberado; Indexed: cria índice automático para acesso rápido por chave. Estrutura: o cluster contém dois componentes - DATA (dados) e INDEX (índice). Validação: o tamanho de registro de 500 bytes deve acomodar todos os campos de cliente (nome, endereço, telefone, email, etc.). Dependência: requer volume AWSHJ1 disponível com espaço livre suficiente.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>
</div>
 

### Migração de Dados de Arquivo Sequencial para VSAM

Copia dados de clientes do arquivo sequencial (PS - Physical Sequential) para a nova estrutura VSAM KSDS. Utiliza IDCAMS com o comando REPRO (Reproduce) que lê registros do arquivo de entrada AWS.M2.CARDDEMO.CUSTDATA.PS e escreve no arquivo de saída AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS. Processo: cada registro de 500 bytes é lido sequencialmente e inserido no VSAM com base na chave de 9 bytes (posição 0). Validação: o programa valida automaticamente que cada registro possui uma chave única; registros duplicados causam erro e interrupção. Tratamento de erros: se houver registros com chaves duplicadas, o job falha e nenhum dado é inserido no VSAM (transação atômica). Edge cases: (1) arquivo de origem vazio - REPRO completa com sucesso sem inserir registros; (2) registros com tamanho diferente de 500 bytes - causam erro de validação; (3) chaves malformadas ou ausentes - causam erro de processamento. Dependência: requer que o arquivo sequencial AWS.M2.CARDDEMO.CUSTDATA.PS exista e contenha dados válidos.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>
</div>
 

### Abertura de Arquivos CICS

Reabre os arquivos de dados de clientes na região CICS após a conclusão bem-sucedida da migração. Executa o comando CEMT para abrir o arquivo CUSTDAT na região CICSAWSA, tornando-o disponível para transações online. Este passo é executado apenas após a conclusão bem-sucedida de todas as etapas anteriores. Regra de negócio: garante que o arquivo VSAM recém-criado esteja acessível para operações de leitura e escrita pelas aplicações CICS. Tratamento de erros: se a abertura falhar, o arquivo permanece indisponível e as transações que dependem de dados de clientes falharão. Dependência: requer que a região CICS CICSAWSA esteja ativa e que o arquivo VSAM tenha sido criado e populado com sucesso nas etapas anteriores.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>
</div>
 

### Backup e Replicação de Dados de Teste FTP

Este subtask é responsável por criar uma cópia de segurança (backup) do dataset de teste FTP utilizado no sistema CardDemo. O componente executa a replicação de dados do dataset de origem (AWS.M2.CARDEMO.FTP.TEST) para um dataset de backup (AWS.M2.CARDEMO.FTP.TEST.BKUP) utilizando o utilitário IDCAMS com a função REPRO (Reproduce). A operação copia todos os registros do arquivo de entrada para o arquivo de saída, mantendo a integridade estrutural dos dados. Este processo é essencial para garantir que dados de teste críticos sejam preservados antes de operações de migração ou modernização. O job é configurado com REGION=5M para alocar memória suficiente para o processamento, e utiliza MSGCLASS=H para direcionamento de mensagens de saída. A replicação é executada com DISP=SHR (compartilhado) no arquivo de entrada e DISP=SHR no arquivo de saída, permitindo acesso simultâneo. Não há validações específicas de conteúdo implementadas; o utilitário IDCAMS realiza a cópia byte-a-byte. Em caso de falha na leitura do dataset de origem ou indisponibilidade do espaço em disco para o backup, o job será interrompido com código de erro apropriado. O job depende da disponibilidade dos datasets catalogados no sistema de arquivos mainframe e da configuração adequada do IDCAMS.
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTRDRJ1" class="badge">INTRDRJ1</a>
</div>
 

### Limpeza de Arquivos de Saída Anteriores

Este subtask executa a etapa de pré-limpeza (PRE DELETE STEP) utilizando o programa IEFBR14, que é um utilitário padrão do mainframe para operações de alocação e desalocação de datasets. O processo remove três arquivos de saída anteriores antes de gerar novos dados:

1. AWS.M2.CARDDEMO.ACCTDATA.PSCOMP - arquivo de saída principal com dados de conta compilados
2. AWS.M2.CARDDEMO.ACCTDATA.ARRYPS - arquivo de saída com dados em formato de array
3. AWS.M2.CARDDEMO.ACCTDATA.VBPS - arquivo de saída com registros de comprimento variável

Cada dataset é processado com DISP=(MOD,DELETE,DELETE), o que significa:
- MOD: modifica o dataset existente se presente
- DELETE (normal): deleta o dataset após o passo
- DELETE (abnormal): deleta o dataset em caso de erro

Regra de negócio: Garante que não haja dados duplicados ou obsoletos de execuções anteriores, mantendo a integridade dos dados exportados. Caso algum arquivo não exista, o processo continua sem erro, pois IEFBR14 trata essa condição graciosamente.

Tratamento de erros: Se a limpeza falhar, o job inteiro é abortado, impedindo que dados antigos e novos sejam misturados. Não há validação de conteúdo, apenas operações de sistema de arquivos.
 

#### Referências
<div class="badges">
  <a href="/BATCH/READACCT" class="badge">READACCT</a>
</div>
 

### Leitura e Extração de Dados do Arquivo VSAM de Contas

Este subtask executa o programa CBACT01C (STEP05) que lê o arquivo VSAM KSDS (Key Sequenced Data Set) contendo os dados mestres de contas de cartão de crédito. O arquivo fonte é:

Arquivo de entrada: AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS
- Tipo: VSAM KSDS (arquivo indexado por chave)
- Acesso: SHR (compartilhado)
- Contém: registros mestres de contas de cartão de crédito com chaves primárias

Regras de negócio implementadas:
1. Leitura sequencial de todos os registros do arquivo VSAM
2. Processamento de cada registro de conta individual
3. Transformação dos dados em múltiplos formatos de saída conforme necessário
4. Validação implícita: apenas registros válidos do VSAM são processados

O programa acessa a biblioteca de carregamento (STEPLIB) em AWS.M2.CARDDEMO.LOADLIB para garantir que a versão correta do programa CBACT01C seja executada.

Tratamento de erros: Se o arquivo VSAM não puder ser lido ou estiver corrompido, o programa retorna um código de erro que causa falha do job. Não há tratamento de recuperação; o job deve ser reexecutado após correção do arquivo fonte.
 

#### Referências
<div class="badges">
  <a href="/BATCH/READACCT" class="badge">READACCT</a>
</div>
 

### Geração de Arquivo de Saída Compilado (PSCOMP)

Este subtask cria o arquivo de saída principal AWS.M2.CARDDEMO.ACCTDATA.PSCOMP contendo dados de contas compilados em formato fixo.

Especificações do arquivo de saída:
- Nome: AWS.M2.CARDDEMO.ACCTDATA.PSCOMP
- Comprimento de registro (LRECL): 107 bytes
- Formato de registro (RECFM): FB (Fixed Block)
- Organização (DSORG): PS (Physical Sequential)
- Tamanho de bloco (BLKSIZE): 0 (determinado automaticamente)
- Unidade de armazenamento: SYSAD
- Espaço alocado: 1 cilindro primário + 2 cilindros secundários com liberação automática (RLSE)
- Disposição: NEW (novo arquivo), CATLG (catalogado), DELETE (em caso de erro)

Regras de negócio:
1. Cada registro tem exatamente 107 bytes, contendo dados compilados de uma conta
2. Formato fixo garante compatibilidade com sistemas legados
3. Registros são gravados sequencialmente sem índices
4. Alocação dinâmica de espaço: começa com 1 cilindro, expande em incrementos de 2 cilindros conforme necessário
5. Liberação automática de espaço não utilizado (RLSE)

Validação: O sistema valida que cada registro tenha exatamente 107 bytes antes de gravar. Registros com tamanho incorreto causam erro de gravação.

Dependências: Depende da leitura bem-sucedida do arquivo VSAM e da transformação correta dos dados pelo programa CBACT01C.
 

#### Referências
<div class="badges">
  <a href="/BATCH/READACCT" class="badge">READACCT</a>
</div>
 

### Geração de Arquivo de Saída em Formato Array (ARRYPS)

Este subtask cria o arquivo de saída AWS.M2.CARDDEMO.ACCTDATA.ARRYPS contendo dados de contas em formato de array para processamento alternativo.

Especificações do arquivo de saída:
- Nome: AWS.M2.CARDDEMO.ACCTDATA.ARRYPS
- Comprimento de registro (LRECL): 110 bytes
- Formato de registro (RECFM): FB (Fixed Block)
- Organização (DSORG): PS (Physical Sequential)
- Tamanho de bloco (BLKSIZE): 0 (determinado automaticamente)
- Unidade de armazenamento: SYSAD
- Espaço alocado: 1 cilindro primário + 2 cilindros secundários com liberação automática (RLSE)
- Disposição: NEW (novo arquivo), CATLG (catalogado), DELETE (em caso de erro)

Regras de negócio:
1. Cada registro tem exatamente 110 bytes, estruturado como um array de dados de conta
2. Formato fixo de 110 bytes permite acesso direto a campos específicos por offset
3. Estrutura de array facilita processamento paralelo e acesso aleatório
4. Registros são gravados sequencialmente
5. Alocação dinâmica similar ao arquivo PSCOMP

Diferença em relação ao PSCOMP: O arquivo ARRYPS tem 3 bytes adicionais (110 vs 107), provavelmente para campos de controle, flags de status ou informações de processamento adicional.

Validação: Cada registro deve ter exatamente 110 bytes. Registros com tamanho incorreto causam erro.

Dependências: Depende da leitura bem-sucedida do arquivo VSAM e da transformação correta dos dados pelo programa CBACT01C.
 

#### Referências
<div class="badges">
  <a href="/BATCH/READACCT" class="badge">READACCT</a>
</div>
 

### Geração de Arquivo de Saída com Registros de Comprimento Variável (VBPS)

Este subtask cria o arquivo de saída AWS.M2.CARDDEMO.ACCTDATA.VBPS contendo dados de contas em formato de comprimento variável (VB - Variable Block).

Especificações do arquivo de saída:
- Nome: AWS.M2.CARDDEMO.ACCTDATA.VBPS
- Comprimento de registro (LRECL): 84 bytes (comprimento máximo)
- Formato de registro (RECFM): VB (Variable Block)
- Organização (DSORG): PS (Physical Sequential)
- Tamanho de bloco (BLKSIZE): 0 (determinado automaticamente)
- Unidade de armazenamento: SYSAD
- Espaço alocado: 1 cilindro primário + 2 cilindros secundários com liberação automática (RLSE)
- Disposição: NEW (novo arquivo), CATLG (catalogado), DELETE (em caso de erro)

Regras de negócio:
1. Registros têm comprimento variável, com máximo de 84 bytes
2. Cada registro é precedido por um descritor de comprimento (RDW - Record Descriptor Word) de 4 bytes
3. Tamanho real do registro = comprimento do RDW (4 bytes) + dados variáveis (até 80 bytes)
4. Exemplo: Um registro com 50 bytes de dados terá tamanho total de 54 bytes (4 + 50)
5. Formato VB permite economia de espaço para registros menores
6. Alocação dinâmica com liberação automática

Cálculo de espaço:
- Se todos os registros tiverem 80 bytes de dados: 84 bytes por registro (4 + 80)
- Se registros tiverem em média 40 bytes de dados: 44 bytes por registro (4 + 40)
- Economia potencial: até 50% comparado a formato fixo de 84 bytes

Validação: Cada registro não pode exceder 84 bytes (incluindo RDW). Registros maiores causam erro de truncamento.

Dependências: Depende da leitura bem-sucedida do arquivo VSAM e da transformação correta dos dados pelo programa CBACT01C. O programa deve gerar registros com comprimento variável apropriado.
 

#### Referências
<div class="badges">
  <a href="/BATCH/READACCT" class="badge">READACCT</a>
</div>
 

### Geração de Relatórios de Processamento

Este subtask configura a saída de relatórios e mensagens de diagnóstico durante a execução do job.

Arquivos de saída de relatório:
1. SYSOUT=* (SYSOUT DD): Saída padrão do sistema
   - Recebe mensagens gerais do job
   - Classe de mensagem: H (conforme definido no JOB statement)
   - Destino: Fila de saída do sistema

2. SYSPRINT=* (SYSPRINT DD): Saída de impressão do programa
   - Recebe relatórios detalhados do programa CBACT01C
   - Contém estatísticas de processamento
   - Classe de mensagem: H
   - Destino: Fila de saída do sistema

Regras de negócio:
1. Todas as mensagens são capturadas para auditoria
2. Relatórios incluem:
   - Número total de registros lidos do VSAM
   - Número de registros gravados em cada arquivo de saída
   - Erros encontrados durante o processamento
   - Tempo de execução
   - Códigos de retorno de cada etapa

3. Classe H (Hold) significa que os relatórios são retidos para revisão manual antes de impressão
4. NOTIFY=&SYSUID envia notificação ao usuário que submeteu o job quando concluído

Tratamento de erros: Mensagens de erro são capturadas em SYSPRINT para diagnóstico. Se o programa retornar código de erro não-zero, o job falha e os relatórios indicam o motivo.

Dependências: Depende da execução bem-sucedida de todas as etapas anteriores. Os relatórios refletem o status de cada etapa.
 

#### Referências
<div class="badges">
  <a href="/BATCH/READACCT" class="badge">READACCT</a>
</div>
 

### Validação de Conectividade do Túnel FTP

Subtarefa responsável por verificar se o túnel FTP para o mainframe Ensono está ativo e operacional antes de iniciar qualquer operação de transferência de dados. O script valida a existência do processo de túnel na porta 2121 através da verificação do processo do sistema. A validação utiliza o comando 'ps f | grep -c "2121:"' que retorna a contagem de processos correspondentes. Se a contagem for igual a 1 (apenas o próprio comando grep), significa que o túnel não está em execução e o script encerra com mensagem de erro 'FTP Tunnel to Ensono not running'. Esta é uma validação crítica de pré-requisito que impede a execução de operações de transferência quando a conectividade não está disponível. O tratamento de erro é simples mas efetivo: se o túnel não estiver disponível, o script termina imediatamente com código de saída, evitando tentativas de conexão que resultariam em falha. A dependência principal é a existência de um processo de túnel SSH/FTP previamente estabelecido na porta 2121 que conecta o ambiente local ao mainframe remoto.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Orquestração Sequencial de Atualização de Dados

Subtarefa que coordena a execução sequencial de todas as operações de atualização de dados em uma ordem específica e controlada. O script implementa uma sequência de 11 jobs que devem ser executados em ordem: (1) Fechamento de arquivos CICS, (2) Atualização de Conta Mestre, (3) Atualização de Cartão Mestre, (4) Atualização de Referência Cruzada, (5) Atualização de Cliente Mestre, (6) Atualização de Transação Mestre, (7) Atualização de Grupo de Divulgação, (8) Atualização de Saldo de Categoria, (9) Atualização de Categoria de Transação, (10) Atualização de Tipo de Transação, (11) Atualização de Segurança de Usuário, (12) Abertura de arquivos CICS. A ordem é crítica porque existem dependências entre os jobs: por exemplo, a atualização de referência cruzada depende que os arquivos de cartão e conta já tenham sido atualizados. O script utiliza delays de 5 segundos entre operações críticas para permitir processamento adequado. A orquestração garante que o sistema seja atualizado de forma consistente e que nenhuma operação seja executada antes de suas dependências serem satisfeitas. O script fornece feedback visual através de mensagens de eco que indicam qual job está sendo executado, facilitando monitoramento e troubleshooting. A subtarefa depende da conectividade FTP e da disponibilidade do mainframe.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Execução de Procedimento de Reprodução de Dados de Transações

Este subtask é responsável pela execução de um job JCL (Job Control Language) que invoca um procedimento (PROC=REPROC) para realizar a reprodução e backup de dados de transações do sistema de cartão de crédito. O componente REPRTEST funciona como um job de teste/reprodução que copia dados da base de dados VSAM KSDS (Keyed Sequential Data Set) para um dataset de backup com versionamento automático.

Regras de Negócio Implementadas:
- O job utiliza a biblioteca de procedimentos 'AWS.M2.CARDDEMO.PROC' para padronizar a execução
- Implementa versionamento automático de backups através do sufixo (+1), permitindo múltiplas gerações de backup
- Utiliza a classe de job 'A' e classe de mensagem '0' para priorização e logging apropriados
- Notifica o usuário que submeteu o job ao término da execução

Especificações Técnicas:
- Dataset de Entrada: AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS (compartilhado, DISP=SHR)
- Dataset de Saída: AWS.M2.CARDDEMO.TRANSACT.BKUP(+1) com versionamento geracional
- Configuração de Registro: LRECL=350 (comprimento de registro lógico), RECFM=FB (formato de registro fixo), BLKSIZE=0 (tamanho de bloco otimizado automaticamente)
- Alocação de Espaço: 1 cilindro primário + 1 cilindro secundário com liberação automática (RLSE)
- Unidade de Armazenamento: SYSDA (dispositivo de armazenamento direto)

Validação e Restrições:
- O dataset de entrada deve estar disponível e compartilhável (DISP=SHR)
- O dataset de saída é criado como novo (DISP=NEW) e catalogado automaticamente (CATLG)
- Se houver falha, o dataset é deletado (DELETE)
- Requer acesso à biblioteca de controle 'AWS.M2.CARDDEMO.CNTL' para configurações

Tratamento de Erros:
- Se o procedimento REPROC falhar, o job retorna um código de erro apropriado
- Se o dataset de saída não puder ser alocado, o job falha e o dataset é deletado
- Notificação automática ao usuário permite identificação rápida de falhas

Dependências:
- Depende do procedimento REPROC definido em 'AWS.M2.CARDDEMO.PROC'
- Depende da disponibilidade do dataset VSAM KSDS de transações
- Depende da biblioteca de controle para configurações de execução
- Integra-se com o sistema de gerenciamento de dados de transações do CardDemo v1.0-57-g40b7caa-110
 

#### Referências
<div class="badges">
  <a href="/BATCH/REPRTEST" class="badge">REPRTEST</a>
</div>
 
 
 