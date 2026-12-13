# Migração e Exportação Completa de Dados de Cartão de Crédito do IMS para Arquivos Sequenciais e VSAM

## História de Usuário
Como um administrador de dados de sistema mainframe, eu quero executar uma migração completa e confiável de dados de cartão de crédito do banco de dados IMS (incluindo autenticação, autorização e transações) para arquivos sequenciais e estruturas VSAM, de forma que eu possa preservar dados críticos, criar backups versionados, garantir integridade referencial e facilitar a recuperação em caso de desastres.


## Critérios de Aceitação

1. DADO que o ambiente IMS V15.1 está configurado e acessível QUANDO o job de migração é submetido ENTÃO o sistema deve carregar sequencialmente as bibliotecas STEPLIB (OEMA.IMS.IMSP.SDFSRESL, OEMA.IMS.IMSP.SDFSRESL.V151 e AWS.M2.CARDDEMO.LOADLIB) sem erros de alocação

2. DADO que arquivos de saída anteriores existem QUANDO o STEP0 é executado ENTÃO o programa IEFBR14 deve deletar os datasets AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO e AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO com disposição DELETE,DELETE sem interromper a execução do job

3. DADO que o banco de dados IMS PAUTHDB está disponível QUANDO o programa DFSRRC00 é executado com parâmetros 'DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N' ENTÃO o descarregamento deve extrair registros raiz e filho mantendo a hierarquia e integridade referencial

4. DADO que o descarregamento de PAUTHDB foi concluído com sucesso QUANDO os arquivos de saída são gerados ENTÃO OUTFIL1 deve conter registros raiz com LRECL=100 bytes e OUTFIL2 deve conter registros filhos com LRECL=206 bytes, ambos com RECFM=FB e BLKSIZE=0

5. DADO que registros de autorização foram extraídos do IMS QUANDO o procedimento 1000-INITIALIZE é executado ENTÃO os arquivos OPFILE1 e OPFILE2 devem ser abertos em modo OUTPUT com validação de status (aceitando espaços ou '00' como sucesso)

6. DADO que segmentos raiz são lidos com sucesso QUANDO cada segmento é processado ENTÃO o programa deve escrever o registro completo em OPFILE1 e todos os segmentos filhos associados em OPFILE2, com a chave PA-ACCT-ID (11 dígitos numéricos compactados) armazenada em ROOT-SEG-KEY para correlação

7. DADO que registros foram escritos nos arquivos de saída QUANDO o procedimento 4000-FILE-CLOSE é executado ENTÃO os arquivos OPFILE1 e OPFILE2 devem ser fechados com validação de status (WS-OUTFL1-STATUS e WS-OUTFL2-STATUS), e o contador WS-TOT-REC-WRITTEN deve refletir o total de registros escritos para auditoria

8. DADO que o status de abertura ou fechamento de arquivo é diferente de espaço ou '00' QUANDO a validação é realizada ENTÃO o programa deve exibir mensagem de erro descritiva e abortar a execução imediatamente

9. DADO que o arquivo VSAM KSDS AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS contém saldos de categorias de transação QUANDO o descarregamento é executado ENTÃO o arquivo de backup sequencial deve ser criado com LRECL=50 bytes, RECFM=FB, BLKSIZE=0, alocado em geração (+1) com versionamento automático

10. DADO que o arquivo de backup de saldos de categorias é criado QUANDO a disposição é aplicada ENTÃO o arquivo deve ser novo (NEW), catalogado (CATLG), deletado em caso de erro (DELETE), e armazenado em SYSDA com liberação automática de espaço não utilizado (RLSE)

11. DADO que o arquivo VSAM KSDS AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS contém transações processadas QUANDO o backup é executado ENTÃO um novo dataset AWS.M2.CARDDEMO.TRANSACT.BKUP(+1) deve ser criado com LRECL=350 bytes, RECFM=FB, BLKSIZE=0, alocado em 1 cilindro primário e 1 cilindro secundário com RLSE

12. DADO que o arquivo mestre de transações VSAM KSDS é copiado para backup QUANDO o procedimento REPROC é executado ENTÃO todos os registros devem ser preservados com integridade, o arquivo original deve permanecer intacto (DISP=SHR), e o backup deve ser catalogado para recuperação de desastres

13. DADO que o arquivo VSAM KSDS AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS e seu índice alternativo existem QUANDO o utilitário IDCAMS executa a exclusão ENTÃO o comando DELETE CLUSTER deve remover tanto o arquivo de dados quanto o índice primário associado

14. DADO que a exclusão de arquivo VSAM é executada QUANDO o código de retorno é verificado ENTÃO a cláusula condicional 'IF MAXCC LE 08 THEN SET MAXCC = 0' deve normalizar códigos até 8 para 0 (sucesso), permitindo continuação mesmo se o arquivo não existir

15. DADO que o código de retorno da exclusão é maior que 8 QUANDO a validação é realizada ENTÃO o processamento deve ser interrompido imediatamente, indicando falha crítica

16. DADO que a exclusão do arquivo VSAM foi concluída com sucesso QUANDO a recriação é iniciada ENTÃO o comando DEFINE CLUSTER deve criar novo arquivo AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS com alocação de 1 cilindro primário e 5 cilindros secundários no volume AWSHJ1

17. DADO que o arquivo VSAM é recriado QUANDO as especificações são aplicadas ENTÃO o arquivo deve ter chave primária de 16 bytes começando na posição 0 (KEYS(16 0)), tamanho de registro fixo de 350 bytes (RECORDSIZE(350 350)), SHAREOPTIONS(2 3) para múltiplos leitores e um escritor, flag ERASE para limpeza segura, e índice automático (INDEXED)

18. DADO que a recriação de arquivo VSAM é configurada QUANDO a condição COND=(4,LT) é avaliada ENTÃO esta etapa deve executar apenas se o código de retorno anterior for menor que 4 (sucesso)

19. DADO que o arquivo VSAM de transações foi recriado QUANDO o descarregamento é executado ENTÃO o arquivo de backup sequencial AWS.M2.CARDDEMO.TRANSACT.BKUP(+1) deve ser criado com LRECL=350 bytes, RECFM=FB, BLKSIZE=0, alocado em 1 cilindro primário e 1 cilindro secundário com RLSE

20. DADO que o programa DFSRRC00 é executado para descarregar dados IMS GSAM QUANDO os parâmetros 'DLI,DBUNLDGS,DLIGSAMP,,,,,,,,,,,N' são passados ENTÃO o programa deve processar dois níveis de dados (ROOT e CHILD) do banco de dados PAUTDB mantendo o estado dos dados (DISP=(OLD,KEEP,KEEP))

21. DADO que o descarregamento IMS GSAM é executado QUANDO a requisição de classe é verificada ENTÃO o job deve ser submetido com CLASS=A (prioridade alta), TIME=1440 (24 horas), REGION=0M (memória ilimitada), e nível de mensagem (1,1)

22. DADO que o descarregamento IMS GSAM está em execução QUANDO erros ocorrem ENTÃO a saída de erros deve ser direcionada para IMSERR (SYSOUT=*), dump de memória disponível em SYSUDUMP, logs de processamento em SYSPRINT, e notificação automática enviada ao usuário submissor (&SYSUID)

23. DADO que o banco de dados IMS PAUTHDB está sendo descarregado QUANDO a hierarquia de dados é processada ENTÃO cada registro raiz deve ter seus registros filho associados extraídos em sequência, mantendo a integridade referencial entre os dois níveis

24. DADO que o descarregamento de PAUTHDB é executado QUANDO a pré-limpeza é realizada ENTÃO o STEP0 deve deletar arquivos anteriores (DISP=DELETE,DELETE) garantindo que não haja conflitos de dados duplicados

25. DADO que os arquivos de saída OUTFIL1 e OUTFIL2 são alocados QUANDO a opção RLSE é aplicada ENTÃO o espaço não utilizado deve ser liberado automaticamente após a conclusão do job

26. DADO que o descarregamento de PAUTHDB falha QUANDO a disposição de arquivo é verificada ENTÃO os arquivos de saída não devem ser catalogados (DISP=NEW,CATLG,DELETE), evitando que dados incompletos sejam persistidos

27. DADO que o arquivo de módulo COBOL precisa ser migrado para o mainframe QUANDO o script 'awk -f scripts/pad.awk $module_path' é executado ENTÃO cada linha do arquivo deve ser preenchida com espaços para atingir exatamente 80 caracteres (padrão PDS)

28. DADO que a transformação de formatação de módulo é executada QUANDO o código de retorno do awk é verificado ENTÃO se não for 0, a mensagem 'awk transformation failed' deve ser exibida e a execução deve ser encerrada

29. DADO que a transformação de módulo é bem-sucedida QUANDO o arquivo temporário é processado ENTÃO o arquivo original deve ser atualizado com a cópia do arquivo temporário, e o arquivo temporário deve ser removido

30. DADO que o arquivo sequencial AWS.M2.CARDDEMO.CARDXREF.PS contém dados de referência cruzada QUANDO a migração para VSAM é executada ENTÃO o utilitário IDCAMS com comando REPRO deve copiar todos os registros para AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS

31. DADO que a operação REPRO está em execução QUANDO cada registro é processado ENTÃO o sistema deve validar automaticamente que cada registro possua uma chave válida de 16 bytes conforme definido no cluster KSDS

32. DADO que um registro no arquivo sequencial não possui chave válida ou há conflito de chaves duplicadas QUANDO a validação REPRO é realizada ENTÃO a operação deve falhar e reportar o erro, impedindo a migração de dados corrompidos

33. DADO que o arquivo sequencial de origem contém registros com formato compatível (50 bytes) QUANDO a migração REPRO é concluída ENTÃO todos os registros devem ser transferidos para o arquivo VSAM com integridade preservada

34. DADO que múltiplas etapas de migração são executadas QUANDO a sequência de processamento é verificada ENTÃO a ordem deve ser: limpeza de arquivos anteriores → descarregamento IMS PAUTHDB → escrita em arquivos sequenciais → backup de VSAM de transações → exclusão de arquivo VSAM antigo → recriação de arquivo VSAM → migração de dados sequenciais para VSAM

35. DADO que o ambiente IMS está configurado QUANDO as bibliotecas PSB e DBD são validadas ENTÃO ambas devem estar disponíveis e acessíveis antes da execução do descarregamento

36. DADO que o descarregamento é concluído QUANDO o status de conclusão é verificado ENTÃO o job deve retornar código 0 (sucesso) ou código menor que 4 para permitir continuação de etapas subsequentes

37. DADO que o banco de dados IMS PAUTHDB está vazio QUANDO o descarregamento é executado ENTÃO o processo deve proceder normalmente sem gerar erros, criando arquivos de saída vazios

38. DADO que há falha de acesso aos arquivos GSAM QUANDO o descarregamento é tentado ENTÃO o job deve falhar com código de retorno não-zero e mensagem de erro descritiva

39. DADO que as bibliotecas IMS não estão disponíveis QUANDO a alocação de DD statement é realizada ENTÃO o job deve falhar com erro de alocação e não prosseguir para etapas subsequentes

40. DADO que o tempo de execução excede 1440 minutos QUANDO o job está em processamento ENTÃO o job deve ser cancelado automaticamente pelo sistema operacional

41. DADO que o arquivo VSAM de transações foi recriado com sucesso QUANDO a migração de dados sequenciais é iniciada ENTÃO o arquivo deve estar pronto para receber dados do arquivo sequencial via REPRO

42. DADO que todos os arquivos de backup foram criados QUANDO a auditoria é realizada ENTÃO o contador WS-TOT-REC-WRITTEN deve corresponder ao número total de registros escritos em OPFILE1 e OPFILE2 combinados
 
 


## Cenários de Teste

1. Verificar que as bibliotecas STEPLIB são carregadas em ordem de prioridade (SDFSRESL.V151 antes de SDFSRESL) quando o job é iniciado

2. Confirmar que o STEP0 com IEFBR14 completa normalmente mesmo se os arquivos AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO e CHILD.FILEO não existirem

3. Validar que o programa DFSRRC00 extrai registros raiz com 100 bytes e registros filho com 206 bytes quando o descarregamento de PAUTHDB é executado

4. Verificar que a chave PA-ACCT-ID (11 dígitos numéricos compactados) é corretamente armazenada em ROOT-SEG-KEY para cada registro raiz processado

5. Confirmar que cada registro filho é associado ao registro raiz correto através da chave ROOT-SEG-KEY quando múltiplos registros raiz existem

6. Validar que o status de abertura de arquivo OPFILE1 e OPFILE2 aceita valores de espaço ou '00' como sucesso quando o procedimento 1000-INITIALIZE é executado

7. Verificar que o programa exibe mensagem de erro e aborta quando o status de abertura de arquivo é diferente de espaço ou '00'

8. Confirmar que o contador WS-TOT-REC-WRITTEN é incrementado corretamente para cada registro escrito em OPFILE1 e OPFILE2

9. Validar que o procedimento 4000-FILE-CLOSE fecha ambos os arquivos com validação de status quando a migração é concluída

10. Verificar que o arquivo de backup de saldos de categorias (TCATBALF) é criado com LRECL=50 bytes e versionamento automático (+1)

11. Confirmar que o arquivo de backup de transações (TRANSACT.BKUP) é criado com LRECL=350 bytes e alocado em 1 cilindro primário + 1 secundário

12. Validar que a opção RLSE libera espaço não utilizado após a conclusão do backup de transações

13. Verificar que o comando DELETE CLUSTER remove tanto o arquivo de dados quanto o índice primário do arquivo VSAM antigo

14. Confirmar que a cláusula 'IF MAXCC LE 08 THEN SET MAXCC = 0' permite continuação quando o arquivo VSAM não existe (primeira execução)

15. Validar que o processamento é interrompido quando o código de retorno da exclusão é maior que 8

16. Verificar que o comando DEFINE CLUSTER cria arquivo VSAM com KEYS(16 0) e RECORDSIZE(350 350) quando a recriação é executada

17. Confirmar que SHAREOPTIONS(2 3) permite múltiplos leitores simultâneos e um escritor com retenção de dados

18. Validar que a condição COND=(4,LT) impede a recriação se o código de retorno anterior for 4 ou maior

19. Verificar que o arquivo VSAM recriado possui componentes separados: DATA e INDEX com nomes corretos

20. Confirmar que o descarregamento IMS GSAM processa dois níveis (ROOT e CHILD) quando os parâmetros 'DLI,DBUNLDGS,DLIGSAMP' são passados

21. Validar que o job é submetido com CLASS=A, TIME=1440, REGION=0M quando o descarregamento IMS é iniciado

22. Verificar que erros IMS são direcionados para IMSERR e dump de memória para SYSUDUMP quando falhas ocorrem

23. Confirmar que notificação automática é enviada para &SYSUID quando o job é concluído

24. Validar que a hierarquia raiz-filho é mantida quando o descarregamento de PAUTHDB é executado

25. Verificar que o STEP0 deleta arquivos anteriores com DISP=DELETE,DELETE antes do descarregamento

26. Confirmar que dados incompletos não são catalogados quando o descarregamento falha (DISP=NEW,CATLG,DELETE)

27. Validar que o script 'awk -f scripts/pad.awk' adiciona espaços para atingir 80 caracteres por linha

28. Verificar que a mensagem 'awk transformation failed' é exibida quando o código de retorno do awk não é 0

29. Confirmar que o arquivo temporário é removido após a transformação bem-sucedida do módulo

30. Validar que o utilitário IDCAMS REPRO copia todos os registros do arquivo sequencial para VSAM

31. Verificar que a validação de chave de 16 bytes é realizada para cada registro durante a operação REPRO

32. Confirmar que a operação REPRO falha quando um registro não possui chave válida ou há duplicação de chaves

33. Validar que a sequência de etapas é executada na ordem correta: limpeza → descarregamento → escrita → backup → exclusão → recriação → migração

34. Verificar que as bibliotecas PSB e DBD estão disponíveis antes da execução do descarregamento IMS

35. Confirmar que o job retorna código 0 ou menor que 4 quando todas as etapas são concluídas com sucesso

36. Validar que o descarregamento procede normalmente quando o banco de dados PAUTHDB está vazio

37. Verificar que o job falha com código não-zero quando há falha de acesso aos arquivos GSAM

38. Confirmar que o job falha com erro de alocação quando as bibliotecas IMS não estão disponíveis

39. Validar que o job é cancelado automaticamente após 1440 minutos de execução

40. Verificar que o arquivo VSAM recriado está pronto para receber dados via REPRO quando a migração é iniciada

41. Confirmar que o contador WS-TOT-REC-WRITTEN corresponde ao total de registros em OPFILE1 + OPFILE2 quando a auditoria é realizada

42. Validar que a integridade referencial é mantida entre registros raiz e filho durante todo o processo de migração

43. Verificar que o arquivo de saída OUTFIL1 contém exatamente 100 bytes por registro quando o descarregamento é concluído

44. Confirmar que o arquivo de saída OUTFIL2 contém exatamente 206 bytes por registro quando o descarregamento é concluído

45. Validar que ambos os arquivos OUTFIL1 e OUTFIL2 possuem RECFM=FB e BLKSIZE=0 quando criados

46. Verificar que o arquivo de backup de saldos de categorias contém estrutura com ID da Conta (11 dígitos), Código de Tipo (2 caracteres), Código de Categoria (4 dígitos) e Saldo (11 dígitos)

47. Confirmar que o arquivo de backup de transações preserva todos os 350 bytes de cada registro original

48. Validar que a disposição (NEW,CATLG,DELETE) é aplicada corretamente aos arquivos de backup

49. Verificar que o espaço alocado em cilindros é respeitado para cada arquivo de backup criado

50. Confirmar que a versão IMS V15.1 é utilizada quando as bibliotecas SDFSRESL.V151 são carregadas

51. Validar que o programa DFSRRC00 é executado com privilégios adequados para acessar o banco de dados IMS

52. Verificar que o arquivo CARDXREF.PS contém registros com formato compatível (50 bytes) antes da migração REPRO

53. Confirmar que o arquivo CARDXREF.VSAM.KSDS é criado com estrutura KSDS após a migração REPRO

54. Validar que nenhum registro é perdido durante a migração de arquivo sequencial para VSAM

55. Verificar que a operação REPRO valida a integridade de cada chave antes de inserir no arquivo VSAM
 
 

 


## Subtarefas

### Escrita de Registros de Autorização em Arquivos Sequenciais

Esta subtarefa escreve os registros de autorização extraídos do IMS em dois arquivos de saída sequenciais distintos: OPFILE1 para registros de resumo de autorização (OPFIL1-REC com 100 caracteres) e OPFILE2 para registros de detalhes de autorização (OPFIL2-REC com estrutura contendo ROOT-SEG-KEY de 11 dígitos numéricos compactados e CHILD-SEG-REC de 200 caracteres). Os arquivos são abertos em modo OUTPUT no procedimento 1000-INITIALIZE e fechados no procedimento 4000-FILE-CLOSE. Para cada segmento raiz lido com sucesso, o programa escreve o registro completo em OPFILE1 e depois escreve todos os segmentos filhos associados em OPFILE2. A chave do segmento raiz (PA-ACCT-ID) é extraída e armazenada em ROOT-SEG-KEY para correlação entre os dois arquivos. Validação de abertura e fechamento de arquivos verifica o status do arquivo (WS-OUTFL1-STATUS e WS-OUTFL2-STATUS), aceitando valores de espaços ou '00' como sucesso. Se o status for diferente, o programa exibe mensagem de erro e aborta. O programa mantém um contador total de registros escritos (WS-TOT-REC-WRITTEN) para auditoria. Dependências incluem: sistema de arquivos do mainframe para acesso sequencial, estruturas de dados PENDING-AUTH-SUMMARY e PENDING-AUTH-DETAILS para armazenamento temporário dos registros antes da escrita.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBUNL" class="badge">PAUDBUNL</a>
</div>
 

### Descarregamento e Backup de Arquivo VSAM

Esta subtarefa realiza o descarregamento (unload) do arquivo VSAM KSDS (Keyed Sequential Data Set) contendo os saldos de categorias de transação (AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS) para um arquivo de backup sequencial. O arquivo de origem é compartilhado (DISP=SHR), permitindo acesso simultâneo de múltiplos processos. O arquivo de saída é criado com novo (NEW), catalogado (CATLG) e deletado em caso de erro (DELETE), com características de registro fixo (RECFM=FB), comprimento de registro de 50 bytes (LRECL=50) e tamanho de bloco automático (BLKSIZE=0). O arquivo é armazenado em geração (+1), criando um histórico versionado de backups. A estrutura de dados descarregada contém: ID da Conta (11 dígitos), Código de Tipo de Transação (2 caracteres), Código de Categoria (4 dígitos) e Saldo da Categoria (11 dígitos). Esta tarefa garante a preservação de dados críticos e permite recuperação em caso de falha do arquivo VSAM principal.
 

#### Referências
<div class="badges">
  <a href="/BATCH/PRTCATBL" class="badge">PRTCATBL</a>
</div>
 

### Backup de Arquivo Mestre de Transações

Esta subtarefa realiza a reprodução (backup) do arquivo VSAM KSDS de transações processadas para um dataset de backup com versão incremental. O componente executa um procedimento REPROC que copia todos os registros do arquivo mestre de transações (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS) para um novo dataset de backup (AWS.M2.CARDDEMO.TRANSACT.BKUP) com controle de versão automático (+1). O arquivo de saída é configurado com especificações fixas: LRECL=350 bytes (comprimento de registro lógico), RECFM=FB (formato de registro fixo), BLKSIZE=0 (tamanho de bloco otimizado automaticamente), alocado em cilindros (1 cilindro primário, 1 cilindro secundário) com liberação automática de espaço não utilizado (RLSE). A operação preserva a integridade dos dados através da cópia completa do arquivo enquanto mantém o arquivo original intacto (DISP=SHR - compartilhado). Este backup é essencial para operações de recuperação de desastres e auditoria de transações históricas. Dependências: requer acesso ao arquivo VSAM KSDS de transações e espaço disponível em disco (SYSDA) para armazenar o backup.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANBKP" class="badge">TRANBKP</a>
</div>
 

### Exclusão de Arquivo Mestre VSAM de Transações

Esta subtarefa utiliza o utilitário IDCAMS para deletar o arquivo VSAM KSDS de transações existente (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS) e seu índice alternativo (AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX) antes de recriar a estrutura. O processo implementa tratamento de erros robusto através da cláusula condicional 'IF MAXCC LE 08 THEN SET MAXCC = 0', que normaliza códigos de retorno até 8 para 0 (sucesso), permitindo que a execução continue mesmo se o arquivo não existir (cenário comum na primeira execução ou após limpeza anterior). A exclusão é executada em modo CLUSTER, removendo tanto o arquivo de dados quanto o índice primário associado. Este mecanismo garante que não haja conflitos de nomes ou estruturas duplicadas durante a recriação do arquivo. Tratamento de erros: códigos de retorno maiores que 8 indicam falhas críticas e interrompem o processamento. Dependências: requer privilégios de administrador VSAM e que o arquivo não esteja em uso por outros processos.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANBKP" class="badge">TRANBKP</a>
</div>
 

### Recriação de Arquivo Mestre VSAM de Transações

Esta subtarefa redefine a estrutura do arquivo VSAM KSDS de transações com especificações otimizadas para o ambiente de produção. O comando DEFINE CLUSTER cria um novo arquivo com as seguintes características: nome (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS), alocação de espaço em cilindros (1 cilindro primário, 5 cilindros secundários para crescimento), volume de armazenamento (AWSHJ1), chave primária de 16 bytes começando na posição 0 (KEYS(16 0)), tamanho de registro fixo de 350 bytes (RECORDSIZE(350 350)), opções de compartilhamento (SHAREOPTIONS(2 3) - permitindo múltiplos leitores simultâneos e um escritor com retenção de dados), flag ERASE para limpeza segura de espaço liberado, e índice automático (INDEXED). A estrutura inclui componentes separados: arquivo de dados (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS.DATA) e arquivo de índice (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS.INDEX). A condição COND=(4,LT) garante que esta etapa só execute se o código de retorno anterior for menor que 4 (sucesso). O tamanho de registro de 350 bytes acomoda registros de transação completos com todos os campos necessários (número de cartão, data, valor, categoria, etc.). Dependências: requer que a etapa anterior de exclusão tenha completado com sucesso e espaço disponível no volume AWSHJ1.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANBKP" class="badge">TRANBKP</a>
</div>
 

### Backup e Descarregamento de Arquivo de Transações Processadas

Este subtask é responsável por descarregar (unload) o arquivo VSAM KSDS de transações processadas (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS) para um arquivo de backup em formato sequencial. O arquivo de saída é criado com as seguintes especificações: LRECL=350 bytes (comprimento de registro lógico), RECFM=FB (formato de registro fixo), BLKSIZE=0 (tamanho de bloco otimizado automaticamente), e é armazenado como AWS.M2.CARDDEMO.TRANSACT.BKUP(+1) com versionamento automático. O espaço alocado é de 1 cilindro primário com 1 cilindro secundário, com liberação automática de espaço não utilizado (RLSE). Este processo garante a preservação de dados históricos e facilita a recuperação em caso de falhas. A disposição (NEW,CATLG,DELETE) indica que um novo arquivo é criado, catalogado no sistema de arquivos, e arquivos anteriores com o mesmo nome são deletados. Dependências incluem acesso ao arquivo VSAM de transações e disponibilidade de espaço em disco (SYSDA).
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANREPT" class="badge">TRANREPT</a>
</div>
 

### Descarregamento de Banco de Dados IMS GSAM

Esta subtarefa é responsável por executar o descarregamento (unload) de dados do banco de dados IMS GSAM (Generalized Sequential Access Method) para fins de migração e exportação. O componente UNLDGSAM utiliza o programa DFSRRC00 do IMS para extrair dados estruturados das hierarquias de banco de dados IMS.

Regras de Negócio Implementadas:
- Execução do programa DLI (Data Language Interface) através do DFSRRC00 com parâmetros específicos: 'DLI,DBUNLDGS,DLIGSAMP,,,,,,,,,,,N'
- Processamento de dois níveis de dados: raiz (ROOT) e filho (CHILD) do banco de dados PAUTDB
- Manutenção do estado dos dados durante o descarregamento (DISP=(OLD,KEEP,KEEP))
- Integração com bibliotecas IMS PSB (Program Specification Block) e DBD (Database Description)

Estrutura de Dados:
- Arquivo de entrada raiz: AWS.M2.CARDDEMO.PAUTDB.ROOT.GSAM
- Arquivo de entrada filho: AWS.M2.CARDDEMO.PAUTDB.CHILD.GSAM
- Bibliotecas de referência: OEM.IMS.IMSP.PAUTHDB e OEM.IMS.IMSP.PAUTHDBX

Validação e Restrições:
- Requisição de classe A com prioridade alta (CLASS=A)
- Limite de tempo de execução: 1440 minutos (24 horas)
- Alocação de região de memória: 0M (ilimitada)
- Nível de mensagem: (1,1) - todas as mensagens de alocação e término de passo

Tratamento de Erros:
- Saída de erros IMS direcionada para IMSERR (SYSOUT=*)
- Dump de memória do sistema disponível em SYSUDUMP para diagnóstico de falhas
- Logs de processamento em SYSPRINT para auditoria
- Notificação automática ao usuário submissor (&SYSUID) ao término do job

Dependências:
- Bibliotecas IMS: OEMA.IMS.IMSP.SDFSRESL, OEMA.IMS.IMSP.SDFSRESL.V151
- Biblioteca de carga da aplicação: AWS.M2.CARDDEMO.LOADLIB
- Definições de banco de dados IMS: PSB e DBD libraries
- Configuração de ambiente IMS V15.1

Casos Extremos:
- Tratamento de bancos de dados vazios: o descarregamento procede normalmente sem gerar erros
- Falha de acesso aos arquivos GSAM: o job falha com código de retorno não-zero
- Indisponibilidade de bibliotecas IMS: erro de alocação de DD statement
- Timeout de execução: job é cancelado após 1440 minutos
 

#### Referências
<div class="badges">
  <a href="/BATCH/UNLDGSAM" class="badge">UNLDGSAM</a>
</div>
 

### Integração com Ambiente IMS para Extração de Dados

Esta subtarefa gerencia a integração com o ambiente IMS (Information Management System) para facilitar a extração segura e consistente de dados de cartão de crédito. O componente estabelece conexões com os componentes IMS necessários e valida a disponibilidade de recursos.

Regras de Negócio Implementadas:
- Carregamento sequencial de bibliotecas de resolução IMS (STEPLIB) em ordem de prioridade
- Validação de disponibilidade de bibliotecas PSB e DBD antes da execução
- Manutenção de integridade referencial entre dados raiz e filho
- Preservação de estado de dados durante operações de descarregamento

Configurações de Ambiente:
- Versão IMS: V15.1 (OEMA.IMS.IMSP.SDFSRESL.V151)
- Biblioteca de resolução padrão: OEMA.IMS.IMSP.SDFSRESL
- Biblioteca de procedimentos: OEMPP.IMS.V15R01MB.PROCLIB
- Definição de banco de dados: DFSVSMDB

Validação e Restrições:
- Verificação de permissões de acesso compartilhado (DISP=SHR) para bibliotecas IMS
- Validação de compatibilidade de versão IMS
- Confirmação de disponibilidade de espaço em disco para arquivos GSAM
- Verificação de quotas de memória (REGION=0M)

Tratamento de Erros:
- Falha na localização de bibliotecas STEPLIB: job termina com erro de alocação
- Incompatibilidade de versão IMS: erro durante inicialização do DFSRRC00
- Indisponibilidade de PSB/DBD: erro de carregamento de programa
- Recursos insuficientes: erro de alocação de região de memória

Dependências:
- Componentes IMS: DFSRRC00 (programa de execução DLI)
- Bibliotecas de resolução IMS (SDFSRESL)
- Definições de banco de dados (PSB/DBD)
- Configuração de ambiente IMS V15.1
- Acesso a arquivos GSAM compartilhados
 

#### Referências
<div class="badges">
  <a href="/BATCH/UNLDGSAM" class="badge">UNLDGSAM</a>
</div>
 

### Processamento de Hierarquias de Dados de Autenticação

Esta subtarefa processa as hierarquias de dados de autenticação e autorização armazenadas no banco de dados PAUTDB, extraindo informações de segurança e controle de acesso para fins de migração.

Estrutura Hierárquica de Dados:
- Nível Raiz (ROOT): Contém registros mestres de autenticação do banco de dados PAUTDB
- Nível Filho (CHILD): Contém registros dependentes de autorização e permissões
- Relacionamento: Cada registro raiz pode ter múltiplos registros filho associados

Regras de Negócio Implementadas:
- Extração ordenada de dados respeitando a hierarquia IMS
- Manutenção de integridade referencial entre registros raiz e filho
- Preservação de sequência de processamento para garantir consistência
- Descarregamento completo de ambos os níveis em uma única execução

Dados Processados:
- Banco de dados de autenticação: OEM.IMS.IMSP.PAUTHDB
- Índice de autenticação: OEM.IMS.IMSP.PAUTHDBX
- Dados raiz: AWS.M2.CARDDEMO.PAUTDB.ROOT.GSAM
- Dados filho: AWS.M2.CARDDEMO.PAUTDB.CHILD.GSAM

Validação e Restrições:
- Verificação de integridade hierárquica: cada registro filho deve ter um registro raiz correspondente
- Validação de completude: todos os registros devem ser descarregados sem omissões
- Confirmação de consistência: dados não devem ser modificados durante o descarregamento
- Verificação de acesso: permissões de leitura compartilhada (DISP=SHR) devem estar ativas

Tratamento de Erros:
- Inconsistência hierárquica: registros órfãos são registrados em IMSERR
- Falha de leitura de registro: descarregamento é interrompido com código de erro
- Corrupção de dados: erro é reportado com informações de diagnóstico
- Timeout de processamento: job é cancelado após 1440 minutos

Dependências:
- Banco de dados IMS PAUTDB com hierarquia raiz-filho
- Definições DBD para PAUTDB
- Definições PSB para acesso aos dados
- Integridade dos arquivos GSAM de origem
 

#### Referências
<div class="badges">
  <a href="/BATCH/UNLDGSAM" class="badge">UNLDGSAM</a>
</div>
 

### Descarregamento de Banco de Dados IMS PAUTHDB

Esta subtarefa é responsável por extrair e descarregar dados do banco de dados IMS PAUTHDB (banco de dados de autenticação de clientes) para arquivos de saída estruturados. O processo utiliza o programa DFSRRC00 (IMS Recovery and Restart Utility) com parâmetros específicos 'DLI,PAUDBUNL,PAUTBUNL' para executar a operação de unload.

Regras de Negócio Implementadas:
- O descarregamento é executado em duas estruturas hierárquicas: registros raiz (ROOT) e registros filhos (CHILD), refletindo a estrutura hierárquica do banco de dados IMS
- Os dados são organizados em dois arquivos de saída separados com características de registro diferentes
- O processo utiliza bibliotecas IMS compartilhadas (SDFSRESL, SDFSRESL.V151) para garantir compatibilidade com a versão IMS 15.1

Estrutura de Arquivos de Saída:
- OUTFIL1 (Registros Raiz): Arquivo com LRECL=100 bytes, BLKSIZE=0 (tamanho de bloco otimizado), RECFM=FB (formato de registro fixo), alocado em unidade 3390 com espaço inicial de 400 cilindros e incrementos de 20 cilindros
- OUTFIL2 (Registros Filhos): Arquivo com LRECL=206 bytes, BLKSIZE=0, RECFM=FB, mesma configuração de armazenamento que OUTFIL1

Validação e Tratamento de Erros:
- Pré-limpeza: Antes da execução, o STEP0 utiliza o programa IEFBR14 para deletar arquivos de saída anteriores (DISP=DELETE,DELETE), garantindo que não haja conflitos de dados duplicados
- Alocação de Espaço com RLSE (Release): Os arquivos são alocados com a opção RLSE, liberando espaço não utilizado após a conclusão do job
- Saída de Diagnóstico: Múltiplos datasets de saída (SYSPRINT, SYSOUT, SYSDUMP, SYSUDUMP, IMSERR) capturam mensagens de erro, avisos e dumps de sistema para análise de problemas
- Tratamento de Falhas: Se o descarregamento falhar, os arquivos de saída não serão catalogados (DISP=NEW,CATLG,DELETE), evitando que dados incompletos ou corrompidos sejam persistidos

Dependências:
- IMS (Information Management System) versão 15.1 ou superior
- Bibliotecas de resolução IMS (SDFSRESL) para acesso aos utilitários de recuperação
- Biblioteca de carregamento customizada (AWS.M2.CARDDEMO.LOADLIB) contendo programas específicos da aplicação
- Banco de dados IMS PAUTHDB e seu índice associado PAUTHDBX (DDPAUTX0) devem estar disponíveis e acessíveis
- PSB Library (Program Specification Block) e DBD Library (Database Description) do IMS para definições de estrutura

Restrições e Limitações:
- O job é configurado com TIME=1440 (24 horas), indicando que o descarregamento pode ser uma operação de longa duração
- REGION=0M aloca toda a memória disponível, sugerindo que o volume de dados pode ser significativo
- O processo é síncrono e bloqueante, não permitindo acesso concorrente ao banco de dados durante a execução
- A notificação de conclusão é enviada para &SYSUID (usuário que submeteu o job)
 

#### Referências
<div class="badges">
  <a href="/BATCH/UNLDPADB" class="badge">UNLDPADB</a>
</div>
 

### Limpeza de Arquivos de Saída Anteriores

Esta subtarefa executa a limpeza preventiva de arquivos de saída de descarregamentos anteriores antes de iniciar uma nova operação de exportação. O STEP0 utiliza o programa IEFBR14 (um programa nulo que apenas processa definições de dados) para deletar dois datasets específicos.

Arquivos Alvo para Limpeza:
- AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO: Arquivo contendo registros raiz do descarregamento anterior
- AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO: Arquivo contendo registros filhos do descarregamento anterior

Regras de Disposição (DISP):
- OLD: Indica que os datasets já existem e devem ser acessados
- DELETE: Especifica que os datasets devem ser deletados após a conclusão bem-sucedida do step
- DELETE (terceiro parâmetro): Garante que os datasets sejam deletados mesmo em caso de falha do step

Benefícios Operacionais:
- Previne conflitos de dados duplicados ou obsoletos
- Garante que novos descarregamentos comecem com um estado limpo
- Evita erros de alocação de espaço em disco causados por datasets pré-existentes
- Libera espaço em disco para novos dados de exportação

Tratamento de Erros:
- Se os arquivos não existirem, o IEFBR14 completa normalmente sem erro (comportamento esperado)
- Se houver erro de permissão ou acesso, o job falha e os datasets não são deletados, preservando dados potencialmente importantes
- A falha neste step não impede a execução do STEP01 (descarregamento), permitindo que o job continue se a limpeza falhar
 

#### Referências
<div class="badges">
  <a href="/BATCH/UNLDPADB" class="badge">UNLDPADB</a>
</div>
 

### Configuração de Ambiente IMS para Descarregamento

Esta subtarefa configura o ambiente de execução necessário para que o programa DFSRRC00 possa acessar e processar o banco de dados IMS PAUTHDB. Envolve a definição de múltiplas bibliotecas, datasets de configuração e parâmetros de sistema.

Configurações de Biblioteca (STEPLIB):
- OEMA.IMS.IMSP.SDFSRESL: Biblioteca padrão de resolução IMS contendo utilitários de sistema
- OEMA.IMS.IMSP.SDFSRESL.V151: Biblioteca específica da versão IMS 15.1 com componentes otimizados
- AWS.M2.CARDDEMO.LOADLIB: Biblioteca customizada contendo programas específicos da aplicação CardDemo

Configurações de Resolução (DFSRESLB):
- OEMA.IMS.IMSP.SDFSRESL: Biblioteca de resolução para acesso a recursos de sistema IMS

Configurações de Banco de Dados (IMS DD):
- OEM.IMS.IMSP.PSBLIB: Biblioteca contendo Program Specification Blocks (PSBs) que definem como os programas acessam os dados
- OEM.IMS.IMSP.DBDLIB: Biblioteca contendo Database Descriptions (DBDs) que definem a estrutura física e lógica dos bancos de dados

Configurações de Dados (DDPAUTP0 e DDPAUTX0):
- DDPAUTP0: Dataset principal do banco de dados PAUTHDB contendo os registros de autenticação
- DDPAUTX0: Dataset de índice (PAUTHDBX) para acesso rápido aos registros

Configurações de Amostragem e Logging:
- DFSVSAMP: Dataset de configuração de amostragem IMS (DFSVSMDB) para monitoramento de performance
- IMSLOGR: Dataset de log de recuperação IMS (configurado como DUMMY, desabilitado)
- IEFRDER: Dataset de redirecionamento de erro (configurado como DUMMY)

Parâmetros de Execução:
- PARM='DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N': Parâmetros passados ao DFSRRC00
  * DLI: Modo de operação (Data Language Interface)
  * PAUDBUNL: Nome do PSB para descarregamento de registros raiz
  * PAUTBUNL: Nome do PSB para descarregamento de registros filhos
  * Campos vazios: Parâmetros opcionais não utilizados nesta operação
  * N: Parâmetro final indicando que não deve ser executado em modo de teste

Dependências de Configuração:
- Todos os datasets de biblioteca devem estar catalogados e acessíveis
- Os PSBs (PAUDBUNL, PAUTBUNL) devem estar compilados e disponíveis em PSBLIB
- Os DBDs correspondentes devem estar disponíveis em DBDLIB
- O banco de dados PAUTHDB deve estar em estado consistente (não em uso por outro processo)
- As permissões de acesso devem permitir leitura do banco de dados e escrita nos arquivos de saída
 

#### Referências
<div class="badges">
  <a href="/BATCH/UNLDPADB" class="badge">UNLDPADB</a>
</div>
 

### Formatação de Módulo para Padrão Mainframe

Esta subtarefa transforma o arquivo do módulo para conformar com o padrão de comprimento de registro (RECLN = 80) exigido pelos Partitioned Data Sets (PDS) do mainframe. O script executa o comando 'awk -f scripts/pad.awk $module_path' que processa o arquivo de entrada e adiciona espaços de preenchimento (padding) para garantir que cada linha tenha exatamente 80 caracteres. O processo funciona em três etapas: (1) o arquivo original é processado pelo script AWK e salvo em um arquivo temporário ($module_name.tmp); (2) o arquivo temporário é copiado de volta para o caminho original ($module_path) usando 'cp'; (3) o arquivo temporário é removido com 'rm'. Validação de erro: após a execução do comando awk, o script verifica o código de retorno ($?) - se não for 0, significa que a transformação falhou, exibe a mensagem 'awk transformation failed' e encerra a execução. Regra de negócio: o mainframe requer que todos os módulos COBOL e outros tipos de código-fonte tenham linhas com comprimento fixo de 80 caracteres, um padrão histórico do sistema mainframe. Dependência: requer o arquivo 'scripts/pad.awk' que contém a lógica de preenchimento.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/upld_module.sh" class="badge">upld_module.sh</a>
</div>
 

### Migração de Dados de Arquivo Sequencial para VSAM

Esta subtarefa executa a cópia de dados do arquivo sequencial (PS - Physical Sequential) 'AWS.M2.CARDDEMO.CARDXREF.PS' para o novo cluster VSAM KSDS 'AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS' utilizando o utilitário IDCAMS com o comando REPRO (Reproduce). O processo lê registros sequencialmente do arquivo de origem e os escreve no arquivo VSAM de destino, preservando a integridade dos dados. A operação REPRO valida automaticamente que cada registro possua uma chave válida de 16 bytes conforme definido no cluster KSDS. Se um registro não possuir uma chave válida ou se houver conflito de chaves duplicadas, a operação falha e reporta o erro. O arquivo de origem deve conter registros com formato compatível (50 bytes) e chaves bem formadas. Esta subtarefa é crítica para a migração de dados legados de sistemas de arquivo sequencial para estruturas VSAM indexadas, melhorando significativamente o desempenho de acesso aos dados de referência cruzada.
 

#### Referências
<div class="badges">
  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>
</div>
 
 
 