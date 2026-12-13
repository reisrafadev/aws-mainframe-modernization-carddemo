# Inicialização e Validação Completa do Sistema de Cartão de Crédito

## História de Usuário
Como administrador do sistema de cartão de crédito, quero inicializar e validar todas as configurações, recursos e conexões do sistema de forma integrada e controlada, para que o ambiente esteja pronto para processar transações de forma segura e confiável.


## Critérios de Aceitação

1. DADO que o sistema está sendo inicializado QUANDO o job CBADMCDJ é executado ENTÃO todas as definições de recursos CICS devem ser criadas no CSD com sucesso e o comando LIST GROUP(CARDDEMO) deve validar que todas as definições foram criadas

2. DADO que o job de definição de recursos CICS foi executado com sucesso QUANDO os arquivos de dados são abertos ENTÃO todos os seis arquivos (DALYTRAN-FILE, CUSTOMER-FILE, XREF-FILE, CARD-FILE, ACCOUNT-FILE, TRANSACT-FILE) devem ser abertos em modo INPUT com status '00' retornado

3. DADO que todos os arquivos de dados foram abertos com sucesso QUANDO a conexão com IBM MQ é estabelecida ENTÃO o comando CICS RETRIEVE deve retornar DFHRESP(NORMAL) e as filas de entrada e resposta devem ser identificadas corretamente

4. DADO que a conexão MQ foi estabelecida com sucesso QUANDO as filas de entrada e saída são abertas ENTÃO a fila de entrada deve ser aberta com MQOO-INPUT-SHARED e a fila de resposta deve ser aberta com MQOO-OUTPUT, ambas retornando MQ-CONDITION-CODE = MQCC-OK

5. DADO que todas as filas foram abertas com sucesso QUANDO o processamento de mensagens é iniciado ENTÃO o programa deve executar um loop contínuo com EXEC CICS SYNCPOINT entre cada ciclo de processamento até que nenhuma mensagem esteja disponível (timeout de 5 segundos)

6. DADO que uma mensagem é recebida da fila de entrada QUANDO a validação de parâmetros é executada ENTÃO o campo WS-FUNC deve ser validado como 'INQA' e WS-KEY deve ser um número positivo de até 11 dígitos, caso contrário uma mensagem de erro deve ser construída

7. DADO que o processamento de uma transação foi concluído QUANDO o encerramento do sistema é iniciado ENTÃO todos os cinco arquivos CICS (TRANSACT, CCXREF, ACCTDAT, CXACAIX, USRSEC) devem ser encerrados sequencialmente usando comandos CEMT SET FIL CLO

8. DADO que o sistema está em operação QUANDO uma pausa controlada é necessária QUANDO o programa MVSWAIT é chamado com um parâmetro em centissegundos ENTÃO o sistema deve aguardar o tempo especificado (parâmetro ÷ 100 = segundos) antes de prosseguir

9. DADO que o programa foi chamado do menu principal QUANDO a inicialização de variáveis de trabalho é executada ENTÃO CARDDEMO-COMMAREA e WS-THIS-PROGCOMMAREA devem ser inicializadas com INITIALIZE e todas as flags de entrada devem ser limpas

10. DADO que o programa foi chamado com EIBCALEN maior que zero QUANDO a inicialização de variáveis de trabalho é executada ENTÃO os dados passados em DFHCOMMAREA devem ser copiados para CARDDEMO-COMMAREA e WS-THIS-PROGCOMMAREA preservando os valores anteriores

11. DADO que qualquer operação de abertura de arquivo, conexão MQ ou abertura de fila falha QUANDO o código de status/condição é verificado ENTÃO o programa deve registrar a mensagem de erro específica, converter o código para formato numérico e executar abend com código 999 ou encerrar via 9000-ERROR e 8000-TERMINATION

12. DADO que o job CBADMCDJ é reexecutado QUANDO o comando DELETE GROUP(CARDDEMO) é descomentado ENTÃO todas as definições anteriores devem ser removidas antes de criar as novas definições

13. DADO que o STEPLIB aponta para a biblioteca CICS correta QUANDO DFHCSDUP é executado ENTÃO o programa deve ser encontrado e executado com sucesso com parâmetros CSD(READWRITE), PAGESIZE(60) e NOCOMPAT

14. DADO que o usuário possui permissões adequadas QUANDO o CSD é acessado ENTÃO o dataset DFHCSD deve estar disponível e não bloqueado por outras operações, permitindo leitura/escrita

15. DADO que a região CICS 'CICSAWSA' está ativa QUANDO os comandos CEMT são executados via SDSF ENTÃO cada arquivo deve ser encerrado com sucesso e a saída de erro deve ser direcionada para SYSOUT (*) e ISFOUT para auditoria

16. DADO que múltiplas mensagens estão na fila de entrada QUANDO o loop de processamento contínuo é executado ENTÃO cada mensagem deve ser processada sequencialmente com sincronização via EXEC CICS SYNCPOINT entre ciclos

17. DADO que o intervalo de espera MQGMO-WAITINTERVAL é configurado para 5000 milissegundos QUANDO nenhuma mensagem está disponível ENTÃO o programa deve aguardar 5 segundos, ativar a flag NO-MORE-MSGS e encerrar o loop de processamento

18. DADO que uma mensagem com WS-FUNC diferente de 'INQA' ou WS-KEY igual a zero é recebida QUANDO a validação de parâmetros é executada ENTÃO uma mensagem de erro deve ser construída usando STRING com o formato 'INVALID REQUEST PARAMETERS ACCT ID : [WS-KEY] FUNCTION : [WS-FUNC]' e enviada sem consultar o banco de dados

19. DADO que todos os arquivos foram abertos com sucesso QUANDO o programa inicia o processamento ENTÃO as variáveis WS-ACCOUNT-MASTER-READ-FLAG e WS-CUST-MASTER-READ-FLAG devem estar inicializadas e a flag WS-RETURN-MSG-OFF deve estar ativa (mensagem vazia)

20. DADO que o CICS TS V5.6 ou compatível está disponível QUANDO o job CBADMCDJ é executado ENTÃO todas as dependências de versão devem ser atendidas e o job deve ser executado antes de iniciar a região CICS com as novas definições
 
 


## Cenários de Teste

1. Verificar que o job CBADMCDJ executa com sucesso quando STEPLIB aponta para OEM.CICSTS.V05R06M0.CICS.SDFHLOAD e DFHCSD é um dataset válido de CSD

2. Confirmar que o comando LIST GROUP(CARDDEMO) retorna todas as definições de recursos criadas após a execução bem-sucedida do job

3. Validar que se o job for reexecutado sem descomentar DELETE GROUP(CARDDEMO), o programa retorna erro de definição duplicada

4. Verificar que todos os seis arquivos (DALYTRAN-FILE, CUSTOMER-FILE, XREF-FILE, CARD-FILE, ACCOUNT-FILE, TRANSACT-FILE) são abertos em modo INPUT com status '00'

5. Confirmar que se qualquer arquivo falhar na abertura, o programa exibe mensagem específica do arquivo, converte o código de status para 4 dígitos e executa abend 999

6. Validar que a ordem de abertura é respeitada: arquivo de transações diárias primeiro, seguido pelos arquivos de suporte

7. Verificar que o comando CICS RETRIEVE retorna DFHRESP(NORMAL) e recupera corretamente o nome da fila de entrada em INPUT-QUEUE-NAME

8. Confirmar que se CICS RETRIEVE falhar, o código de resposta é convertido para decimal e uma mensagem de erro é construída com 'RESP: ' concatenado aos códigos

9. Validar que a fila de entrada é aberta com MQOO-INPUT-SHARED, MQOO-SAVE-ALL-CONTEXT e MQOO-FAIL-IF-QUIESCING retornando MQ-CONDITION-CODE = MQCC-OK

10. Confirmar que se MQOPEN falhar para a fila de entrada, a mensagem 'INP MQOPEN ERR' é registrada com nome da fila, código de condição e código de razão

11. Verificar que a fila de resposta é aberta com MQOO-OUTPUT, MQOO-PASS-ALL-CONTEXT e MQOO-FAIL-IF-QUIESCING retornando MQ-CONDITION-CODE = MQCC-OK

12. Confirmar que se MQOPEN falhar para a fila de resposta, a mensagem 'OUT MQOPEN ERR' é registrada e a transação é encerrada

13. Validar que MQGET é executado com intervalo de espera de 5000 milissegundos e opções MQGMO-SYNCPOINT, MQGMO-FAIL-IF-QUIESCING, MQGMO-CONVERT e MQGMO-WAIT

14. Verificar que os campos MSGID, CORRELID e REPLYTOQ são extraídos do descritor de mensagem e salvos em SAVE-MSGID, SAVE-CORELID e SAVE-REPLY2Q

15. Confirmar que o contador MQ-MSG-COUNT é incrementado a cada mensagem recebida com sucesso

16. Validar que se MQ-REASON-CODE = MQRC-NO-MSG-AVAILABLE, a flag NO-MORE-MSGS é ativada e o loop é encerrado

17. Verificar que WS-FUNC é validado como exatamente 'INQA' e WS-KEY é validado como número positivo de até 11 dígitos

18. Confirmar que se WS-FUNC não for 'INQA' ou WS-KEY for zero/negativo, uma mensagem de erro é construída sem consultar o banco de dados

19. Validar que INITIALIZE CC-WORK-AREA, WS-MISC-STORAGE e WS-COMMAREA limpa todos os campos no início de cada ciclo

20. Verificar que se EIBCALEN = 0 ou programa foi chamado de COMEN01C com NOT CDEMO-PGM-REENTER, CARDDEMO-COMMAREA é inicializada

21. Confirmar que se EIBCALEN > 0 e programa foi reentrante, dados são copiados de DFHCOMMAREA preservando valores anteriores

22. Validar que flags INPUT-PENDING, PFK-PENDING e FLG-ACCTFILTER-BLANK são inicializadas corretamente

23. Verificar que WS-RETURN-MSG-OFF é ativado (mensagem vazia) e variáveis de arquivo são inicializadas

24. Confirmar que MVSWAIT é chamado com parâmetro em centissegundos e aguarda tempo = parâmetro ÷ 100 segundos

25. Validar que parâmetro = 100 resulta em espera de 1 segundo, parâmetro = 500 resulta em 5 segundos

26. Verificar que parâmetro = 0 resulta em nenhuma pausa e programa prossegue imediatamente

27. Confirmar que valores muito grandes (ex: 99999999) resultam em espera de aproximadamente 277 horas

28. Validar que entrada vazia ou inválida é convertida para zero resultando em nenhuma pausa

29. Verificar que EXEC CICS SYNCPOINT é executado entre cada ciclo de processamento de mensagem

30. Confirmar que 3000-GET-REQUEST é chamado para ler próxima mensagem após cada SYNCPOINT

31. Validar que loop continua enquanto NO-MORE-MSGS não está ativa

32. Verificar que todos os cinco arquivos CICS (TRANSACT, CCXREF, ACCTDAT, CXACAIX, USRSEC) são encerrados sequencialmente

33. Confirmar que cada arquivo é encerrado com comando 'CEMT SET FIL(<nome_arquivo>) CLO'

34. Validar que saída de erro é direcionada para SYSOUT (*) via parâmetro CMDOUT DD

35. Verificar que saída de informações é capturada em ISFOUT para auditoria e diagnóstico

36. Confirmar que se arquivo já está fechado, CICS retorna aviso mas comando é considerado bem-sucedido

37. Validar que se transações ativas usam arquivos, CICS pode recusar encerramento ou aguardar conclusão

38. Verificar que job é executado com autoridade suficiente para modificar CSD

39. Confirmar que todas as definições são processadas sequencialmente no job CBADMCDJ

40. Validar que usuário recebe notificação ao término do job via NOTIFY=&SYSUID

41. Verificar que timeout de 1440 minutos (24 horas) é configurado para execução do job

42. Confirmar que classe de job é COBOL, classe de fila é A, classe de mensagens é H

43. Validar que MSGLEVEL=(1,1) captura todos os níveis de mensagem (JCL e programa)

44. Verificar que região CICS 'CICSAWSA' está ativa e responsiva quando comandos CEMT são executados

45. Confirmar que programa SDSF está disponível no ambiente mainframe

46. Validar que arquivos TRANSACT, CCXREF, ACCTDAT, CXACAIX e USRSEC estão registrados no CICS

47. Verificar que se região CICS não responde, job falha com timeout

48. Confirmar que mensagens de erro de sintaxe nas definições resultam em mensagens no SYSPRINT

49. Validar que se CSD está bloqueado, job falha com erro de acesso

50. Verificar que se DFHCSDUP não é encontrado, job falha com erro de programa não encontrado

51. Confirmar que erros de definição duplicada resultam em avisos ou erros dependendo da configuração

52. Validar que mensagens de erro são capturadas em SYSOUT e SYSPRINT para análise

53. Verificar que buffer de recebimento MQGET tem tamanho de 1000 bytes (MQ-BUFFER-LENGTH)

54. Confirmar que mensagem recebida é armazenada em REQUEST-MESSAGE e copiada para REQUEST-MSG-COPY

55. Validar que REQUEST-MSG-COPY é decomposta em WS-FUNC (4 caracteres) e WS-KEY (11 dígitos numéricos)

56. Verificar que se MQ-CONDITION-CODE não for MQCC-OK em MQGET, mensagem 'INP MQGET ERR:' é registrada

57. Confirmar que código de condição, código de razão e nome da fila são incluídos na mensagem de erro

58. Validar que fila de resposta é configurada como 'CARD.DEMO.REPLY.ACCT' ou 'CARD.DEMO.REPLY.DATE' conforme contexto

59. Verificar que identificadores de mensagem (MQMD-MSGID) e correlação (MQMD-CORRELID) são inicializados com MQMI-NONE e MQCI-NONE

60. Confirmar que se programa foi chamado do menu principal (CDEMO-FROM-PROGRAM = 'COMEN01C'), CARDDEMO-COMMAREA é inicializada

61. Validar que se programa é reentrante (CDEMO-PGM-REENTER ativo), dados anteriores são preservados

62. Verificar que todas as operações de abertura de arquivo ocorrem antes do processamento principal

63. Confirmar que todos os recursos estão disponíveis antes de iniciar processamento de transações

64. Validar que programa encerra via 8000-TERMINATION se qualquer erro ocorre durante inicialização

65. Verificar que rotina 9000-ERROR registra todos os erros com códigos de resposta e razão

66. Confirmar que programa não implementa tratamento explícito de erros para MVSWAIT

67. Validar que se MVSWAIT falha, programa continua e encerra normalmente com STOP RUN

68. Verificar que não há retorno de código de status ou mensagens de erro para chamador de MVSWAIT

69. Confirmar que qualquer falha na chamada do sistema operacional é silenciosa
 
 


## Diagrama
```mermaid
flowchart TD
    A["Administrador do Sistema"] -->|Inicia| B["Job CBADMCDJ"]
    
    B -->|Executa| C["Definição de Recursos CICS"]
    C -->|Cria no CSD| D["Grupo CARDDEMO"]
    D -->|Valida com| E["Comando LIST GROUP"]
    
    E -->|Sucesso| F["Inicialização de Sistema"]
    
    F -->|Abre| G["Arquivos de Dados"]
    G -->|6 Arquivos<br/>INPUT Mode| H["DALYTRAN-FILE<br/>CUSTOMER-FILE<br/>XREF-FILE<br/>CARD-FILE<br/>ACCOUNT-FILE<br/>TRANSACT-FILE"]
    H -->|Status 00| I{Validação<br/>Arquivos}
    
    I -->|OK| J["Conexão IBM MQ"]
    J -->|CICS RETRIEVE| K["Fila de Entrada"]
    K -->|DFHRESP NORMAL| L["Abertura de Filas MQ"]
    
    L -->|MQOO-INPUT-SHARED| M["Fila de Entrada<br/>MQCC-OK"]
    L -->|MQOO-OUTPUT| N["Fila de Resposta<br/>MQCC-OK"]
    
    M --> O["Loop Contínuo<br/>de Processamento"]
    N --> O
    
    O -->|MQGET com<br/>Timeout 5s| P["Recebimento<br/>de Mensagem"]
    P -->|Extrai| Q["WS-FUNC<br/>WS-KEY"]
    
    Q -->|Valida| R{Parâmetros<br/>Válidos?}
    R -->|Não| S["Construir Mensagem<br/>de Erro"]
    R -->|Sim| T["Processar Transação"]
    
    S -->|Enviar| U["Fila de Resposta"]
    T -->|Consultar| V["Banco de Dados"]
    V -->|Resultado| U
    
    U -->|EXEC CICS<br/>SYNCPOINT| O
    
    O -->|Timeout ou<br/>NO-MORE-MSGS| W["Encerramento<br/>de Sistema"]
    
    W -->|CEMT SET FIL CLO| X["Fechar Arquivos CICS"]
    X -->|TRANSACT<br/>CCXREF<br/>ACCTDAT<br/>CXACAIX<br/>USRSEC| Y["Recursos<br/>Liberados"]
    
    Y -->|Sucesso| Z["Sistema Pronto<br/>para Transações"]
    
    I -->|Erro| AA["Registrar Erro"]
    J -->|Erro| AA
    L -->|Erro| AA
    P -->|Erro| AA
    
    AA -->|Abend 999| AB["Encerramento<br/>com Erro"]
    AB -->|9000-ERROR<br/>8000-TERMINATION| AC["Diagnóstico<br/>e Log"]
    
    style A fill:#e1f5ff
    style Z fill:#c8e6c9
    style AB fill:#ffcdd2
    style O fill:#fff9c4
```
 


## Subtarefas

### Execução do Job de Definição de Recursos CICS

Este subtask gerencia a execução do job JCL CBADMCDJ que cria e valida todas as definições de recursos CICS. O job é configurado com parâmetros específicos: (1) JOB (COBOL) - Classe de job indicando processamento COBOL; (2) CLASS=A - Classe de fila de execução; (3) MSGCLASS=H - Classe de mensagens para saída; (4) MSGLEVEL=(1,1) - Captura todos os níveis de mensagem (JCL e programa); (5) NOTIFY=&SYSUID - Notifica o usuário ao término; (6) TIME=1440 - Timeout de 1440 minutos (24 horas) para execução. O job executa DFHCSDUP (CICS System Definition Utility Program) com parâmetros: (1) CSD(READWRITE) - Abre o CSD em modo leitura/escrita; (2) PAGESIZE(60) - Define tamanho de página para saída; (3) NOCOMPAT - Desativa modo de compatibilidade. Datasets utilizados: (1) STEPLIB - Biblioteca contendo DFHCSDUP (OEM.CICSTS.V05R06M0.CICS.SDFHLOAD); (2) DFHCSD - Dataset CICS System Definition (OEM.CICSTS.DFHCSD); (3) OUTDD - Saída do programa (SYSOUT=*); (4) SYSPRINT - Saída de impressão (SYSOUT=*); (5) SYSIN - Entrada de controle contendo as definições de recursos. Regras de negócio: (1) O job deve ser executado com autoridade suficiente para modificar o CSD; (2) O CSD deve estar disponível e não bloqueado por outras operações; (3) Todas as definições são processadas sequencialmente; (4) O comando LIST GROUP(CARDDEMO) ao final valida que todas as definições foram criadas; (5) Se reexecutado, o comando DELETE GROUP(CARDDEMO) deve ser descomentado para remover definições anteriores. Validação: (1) STEPLIB deve apontar para a biblioteca CICS correta; (2) DFHCSD deve ser um dataset válido de CSD; (3) Todas as definições de entrada devem estar sintaticamente corretas; (4) O usuário deve ter permissões para modificar o CSD. Tratamento de erros: (1) Erros de sintaxe nas definições resultarão em mensagens de erro no SYSPRINT; (2) Se o CSD estiver bloqueado, o job falhará com erro de acesso; (3) Se DFHCSDUP não for encontrado, o job falhará com erro de programa não encontrado; (4) Erros de definição duplicada resultarão em avisos ou erros dependendo da configuração; (5) Mensagens de erro são capturadas em SYSOUT e SYSPRINT para análise. Tratamento de casos especiais: (1) Se o job for reexecutado sem limpar definições anteriores, pode resultar em conflitos de definição; (2) O comando DELETE GROUP(CARDDEMO) deve ser descomentado para limpeza; (3) O comando LIST GROUP(CARDDEMO) fornece relatório de todas as definições criadas. Dependências: (1) Requer CICS TS V5.6 ou compatível; (2) Requer acesso ao CSD (CICS System Definition); (3) Requer que DFHCSDUP esteja disponível no STEPLIB; (4) Requer que todos os programas e mapsets estejam compilados antes da execução; (5) Deve ser executado antes de iniciar a região CICS com as novas definições; (6) Requer que a região CICS não esteja ativa durante a modificação do CSD.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBADMCDJ" class="badge">CBADMCDJ</a>
</div>
 

### Abertura de Múltiplos Arquivos de Dados

Esta subtarefa gerencia a abertura de seis arquivos de dados indexados e sequenciais necessários para o processamento de transações: (1) DALYTRAN-FILE - arquivo sequencial de transações diárias, (2) CUSTOMER-FILE - arquivo indexado de clientes com chave FD-CUST-ID (9 dígitos), (3) XREF-FILE - arquivo de referência cruzada com chave FD-XREF-CARD-NUM (16 caracteres), (4) CARD-FILE - arquivo de cartões com chave FD-CARD-NUM (16 caracteres), (5) ACCOUNT-FILE - arquivo de contas com chave FD-ACCT-ID (11 dígitos), (6) TRANSACT-FILE - arquivo de transações com chave FD-TRANS-ID (16 caracteres). Cada arquivo é aberto em modo INPUT com validação de status '00' indicando sucesso. Se o status for diferente de '00', o programa exibe mensagem específica do arquivo que falhou, converte o código de status para formato numérico de 4 dígitos e executa abend com código 999. A ordem de abertura é crítica: arquivo de transações diárias primeiro, seguido pelos arquivos de suporte (cliente, referência cruzada, cartão, conta e transação). Todas as operações de abertura ocorrem antes do processamento principal para garantir que todos os recursos estejam disponíveis.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN01C" class="badge">CBTRN01C</a>
</div>
 

### Encerramento de Arquivos CICS

Este subtask é responsável por encerrar de forma controlada todos os arquivos de dados abertos na região CICS (Customer Information Control System) do mainframe. O componente executa uma série de comandos CEMT (CICS Execution Management Tool) para fechar cinco arquivos críticos do sistema de gerenciamento de cartão de crédito.

Arquivos Encerrados:
1. TRANSACT - Arquivo de transações de cartão de crédito
2. CCXREF - Arquivo de referência cruzada de cartões de crédito
3. ACCTDAT - Arquivo de dados de contas
4. CXACAIX - Arquivo de índice de referência cruzada de contas
5. USRSEC - Arquivo de segurança e autenticação de usuários

Regras de Negócio Implementadas:
- Encerramento sequencial de arquivos em ordem específica para garantir integridade referencial
- Utilização do programa SDSF (System Display and Search Facility) para executar comandos na região CICS nomeada 'CICSAWSA'
- Cada arquivo é encerrado com o comando 'CEMT SET FIL(<nome_arquivo>) CLO' que sinaliza ao CICS para fechar o arquivo de forma ordenada

Validação e Restrições:
- Todos os cinco arquivos devem ser encerrados com sucesso para garantir que nenhum recurso permaneça bloqueado
- A execução requer privilégios de administrador do CICS
- Os arquivos devem estar em estado consistente antes do encerramento

Tratamento de Erros:
- Saída de erros é direcionada para SYSOUT (*) através do parâmetro CMDOUT DD, permitindo que operadores visualizem qualquer mensagem de erro ou aviso
- Saída de informações é capturada em ISFOUT para auditoria e diagnóstico
- Se algum arquivo não puder ser encerrado, a mensagem de erro será exibida no relatório de saída

Dependências:
- Depende da região CICS 'CICSAWSA' estar ativa e responsiva
- Requer que o programa SDSF esteja disponível no ambiente mainframe
- Depende dos arquivos TRANSACT, CCXREF, ACCTDAT, CXACAIX e USRSEC estarem registrados no CICS
- Integra-se com o sistema de gerenciamento de recursos CICS para liberar handles de arquivo

Casos Extremos:
- Se a região CICS não responder, o job falhará com timeout
- Se um arquivo já estiver fechado, o CICS retornará um aviso mas o comando será considerado bem-sucedido
- Se houver transações ativas usando os arquivos, o CICS pode recusar o encerramento ou aguardar a conclusão das transações

Contexto de Uso:
- Este job é tipicamente executado durante procedimentos de manutenção do sistema, parada programada ou antes de reinicialização da região CICS
- Faz parte do ciclo de vida de administração do sistema de cartão de crédito para garantir limpeza adequada de recursos
 

#### Referências
<div class="badges">
  <a href="/BATCH/CLOSEFIL" class="badge">CLOSEFIL</a>
</div>
 

### Inicialização de Conexão com Fila de Mensagens MQ

Esta subtarefa é responsável por estabelecer a conexão inicial com o sistema IBM MQ (Message Queue) e recuperar informações sobre a fila de entrada que iniciou a transação. O componente executa um comando CICS RETRIEVE para obter o nome da fila de entrada (MQTM-QNAME) e configura a fila de resposta como 'CARD.DEMO.REPLY.ACCT'. A validação ocorre através da verificação do código de resposta CICS (WS-CICS-RESP1-CD), esperando o valor DFHRESP(NORMAL) que indica sucesso. Se a resposta não for NORMAL, o programa registra o erro com os códigos de resposta e razão (WS-CICS-RESP1-CD e WS-CICS-RESP2-CD) e encerra a execução. As filas são inicializadas com valores padrão em SPACES e o programa prepara as estruturas de dados MQ para operações subsequentes. Dependências incluem a disponibilidade do ambiente CICS e a configuração correta do gerenciador de filas MQ.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Abertura de Fila de Entrada para Leitura de Requisições

Esta subtarefa abre a fila de entrada (INPUT-QUEUE-NAME) para operações de leitura (GET) usando a chamada MQOPEN. As opções configuradas são: MQOO-INPUT-SHARED (permitir acesso compartilhado), MQOO-SAVE-ALL-CONTEXT (preservar contexto de mensagem) e MQOO-FAIL-IF-QUIESCING (falhar se o gerenciador estiver encerrando). O identificador de objeto (MQ-HOBJ) retornado é armazenado em INPUT-QUEUE-HANDLE para uso posterior. A validação verifica se MQ-CONDITION-CODE equals MQCC-OK. Em caso de sucesso, a flag REPLY-QUEUE-OPEN é ativada. Se houver falha, o programa registra o erro em MQ-APPL-CONDITION-CODE, MQ-APPL-REASON-CODE e MQ-APPL-QUEUE-NAME, exibe a mensagem 'INP MQOPEN ERR' e encerra a execução. Dependências incluem a existência da fila de entrada e permissões adequadas no gerenciador MQ.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Abertura de Fila de Saída para Envio de Respostas

Esta subtarefa abre a fila de resposta (REPLY-QUEUE-NAME = 'CARD.DEMO.REPLY.ACCT') para operações de escrita (PUT) usando a chamada MQOPEN. As opções configuradas são: MQOO-OUTPUT (modo de saída), MQOO-PASS-ALL-CONTEXT (passar contexto de mensagem) e MQOO-FAIL-IF-QUIESCING (falhar se o gerenciador estiver encerrando). O identificador de objeto retornado é armazenado em OUTPUT-QUEUE-HANDLE. A validação verifica se MQ-CONDITION-CODE equals MQCC-OK. Em caso de sucesso, a flag RESP-QUEUE-OPEN é ativada. Se houver falha, o programa registra o erro e encerra a execução com mensagem 'OUT MQOPEN ERR'. Dependências incluem a existência da fila de resposta e permissões de escrita no gerenciador MQ.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Recebimento de Requisições de Consulta de Conta

Esta subtarefa recupera mensagens da fila de entrada usando a chamada MQGET com um intervalo de espera de 5000 milissegundos (5 segundos). As opções configuradas são: MQGMO-SYNCPOINT (sincronização com ponto de controle), MQGMO-FAIL-IF-QUIESCING, MQGMO-CONVERT (conversão de formato) e MQGMO-WAIT (aguardar mensagem). O buffer de recebimento tem tamanho de 1000 bytes (MQ-BUFFER-LENGTH). A mensagem recebida é armazenada em REQUEST-MESSAGE e copiada para REQUEST-MSG-COPY para análise. Os identificadores de mensagem (MQMD-MSGID) e correlação (MQMD-CORRELID) são extraídos e salvos em SAVE-MSGID e SAVE-CORELID para uso na resposta. A fila de resposta (MQMD-REPLYTOQ) é armazenada em SAVE-REPLY2Q. A validação verifica se MQ-CONDITION-CODE equals MQCC-OK. Se a razão for MQRC-NO-MSG-AVAILABLE (nenhuma mensagem disponível), a flag NO-MORE-MSGS é ativada e o programa encerra. Um contador MQ-MSG-COUNT é incrementado a cada mensagem recebida com sucesso. Dependências incluem a disponibilidade de mensagens na fila de entrada e a configuração correta do gerenciador MQ.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Validação e Extração de Parâmetros de Requisição

Esta subtarefa valida e extrai os parâmetros da mensagem de requisição recebida. A mensagem é decomposta em REQUEST-MSG-COPY com a seguinte estrutura: WS-FUNC (4 caracteres) contendo o código da função e WS-KEY (11 dígitos numéricos) contendo o identificador da conta. A validação verifica se WS-FUNC equals 'INQA' (Inquiry Account) e se WS-KEY é maior que zero. Se ambas as condições forem verdadeiras, o programa prossegue para consultar os dados da conta. Se WS-FUNC não for 'INQA' ou WS-KEY for zero ou negativo, o programa constrói uma mensagem de erro usando STRING: 'INVALID REQUEST PARAMETERS ACCT ID : [WS-KEY] FUNCTION : [WS-FUNC]' e envia a resposta sem consultar o banco de dados. Regras de negócio: o identificador de conta deve ser um número positivo de até 11 dígitos; a função deve ser exatamente 'INQA' para consultas de conta. Dependências incluem a estrutura correta da mensagem de entrada e a inicialização adequada de REQUEST-MSG-COPY.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Inicialização e Limpeza de Variáveis de Trabalho

Esta subtarefa inicializa todas as variáveis de trabalho no início de cada ciclo de processamento. O programa executa INITIALIZE CC-WORK-AREA, WS-MISC-STORAGE, WS-COMMAREA para limpar todos os campos. Se EIBCALEN (comprimento da commarea) é zero OU o programa foi chamado do menu principal (CDEMO-FROM-PROGRAM = 'COMEN01C' E NOT CDEMO-PGM-REENTER), então CARDDEMO-COMMAREA e WS-THIS-PROGCOMMAREA são inicializados com INITIALIZE. Caso contrário, os dados passados são copiados: DFHCOMMAREA(1:LENGTH OF CARDDEMO-COMMAREA) TO CARDDEMO-COMMAREA, e DFHCOMMAREA(LENGTH OF CARDDEMO-COMMAREA + 1:LENGTH OF WS-THIS-PROGCOMMAREA) TO WS-THIS-PROGCOMMAREA. Flags de entrada são inicializadas: INPUT-PENDING, PFK-PENDING, FLG-ACCTFILTER-BLANK. Variáveis de mensagem são limpas: WS-RETURN-MSG-OFF = verdadeiro (mensagem vazia). Variáveis de arquivo são inicializadas: WS-ACCOUNT-MASTER-READ-FLAG, WS-CUST-MASTER-READ-FLAG. Esta subtarefa garante que o programa comece cada ciclo em estado limpo e consistente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Execução de Pausa Controlada em Processamento em Lote

Este subtask implementa um mecanismo de pausa/espera controlada para programas em lote COBOL, permitindo que o sistema aguarde um período de tempo especificado antes de prosseguir com a próxima etapa do processamento. A funcionalidade é essencial para sincronização de operações em lote e controle de fluxo de execução.

**Regras de Negócio Implementadas:**
- O programa aceita um parâmetro de entrada via SYSIN (Standard Input) que especifica o tempo de espera
- O tempo é interpretado em centissegundos (1/100 de segundo)
- O programa realiza uma chamada ao serviço do sistema operacional MVSWAIT para executar a pausa
- Após a conclusão da espera, o programa encerra normalmente

**Fórmula e Cálculo:**
- Tempo de Espera (segundos) = Valor do Parâmetro / 100
- Exemplo 1: Parâmetro = 100 → Espera de 1 segundo (100 centissegundos ÷ 100 = 1 segundo)
- Exemplo 2: Parâmetro = 500 → Espera de 5 segundos (500 centissegundos ÷ 100 = 5 segundos)
- Exemplo 3: Parâmetro = 50 → Espera de 0,5 segundo (50 centissegundos ÷ 100 = 0,5 segundo)

**Validação de Entrada:**
- O parâmetro é aceito como uma string de até 8 caracteres (PIC X(8))
- A string é convertida para um valor numérico de 8 dígitos em formato compactado (PIC 9(8) COMP)
- Não há validação explícita de intervalo, portanto valores de 0 a 99999999 centissegundos são teoricamente aceitos
- Valores não numéricos na entrada resultarão em conversão para zero ou comportamento indefinido

**Tratamento de Casos Extremos:**
- Valor zero (0): O programa executa uma pausa de 0 segundos e prossegue imediatamente
- Valores muito grandes (ex: 99999999): Resultam em espera de aproximadamente 277 horas, o que pode causar timeout em ambientes de processamento em lote com limites de tempo
- Entrada vazia ou inválida: Será convertida para zero, resultando em nenhuma pausa

**Mecanismo de Tratamento de Erros:**
- O programa não implementa tratamento explícito de erros
- Se a chamada MVSWAIT falhar, o programa continuará e encerrará normalmente com STOP RUN
- Não há retorno de código de status ou mensagens de erro para o chamador
- Qualquer falha na chamada do sistema operacional é silenciosa

**Dependências:**
- Depende do serviço do sistema operacional mainframe MVSWAIT para executar a pausa real
- Requer que o ambiente de execução seja um mainframe IBM (z/OS ou compatível) que suporte a chamada MVSWAIT
- Integra-se com o fluxo de processamento em lote do CardDemo para sincronização entre etapas de processamento
- Pode ser invocado por programas de orquestração de lote que precisam coordenar múltiplas etapas de processamento com intervalos de tempo controlados
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBSWAIT" class="badge">COBSWAIT</a>
</div>
 

### Recuperação de Fila de Transação Iniciada

Esta subtarefa é responsável por recuperar o nome da fila de mensagens que iniciou a transação CICS atual. O componente executa um comando CICS RETRIEVE para obter informações da fila de transação (MQTM - MQ Trigger Message). A fila recuperada é armazenada em INPUT-QUEUE-NAME e será utilizada como origem para leitura de mensagens de requisição. Regras de negócio: O comando RETRIEVE deve retornar código de resposta DFHRESP(NORMAL) para indicar sucesso. Se a resposta for diferente de NORMAL, a transação é encerrada com erro. A fila de resposta é configurada como 'CARD.DEMO.REPLY.DATE' (constante fixa). Validação: O código de resposta CICS (WS-CICS-RESP1-CD) é verificado e convertido para formato decimal (WS-CICS-RESP1-CD-D) para logging. Se houver falha, uma mensagem de erro é construída com STRING contendo 'RESP: ' concatenado com os códigos de resposta. Tratamento de erros: Qualquer falha na recuperação da fila dispara a rotina 9000-ERROR e encerra a transação via 8000-TERMINATION. Dependências: Requer integração com CICS para acesso ao contexto de transação e com MQ para gerenciamento de filas.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 

### Abertura de Fila de Entrada para Leitura de Mensagens

Esta subtarefa abre a fila de entrada (INPUT-QUEUE-NAME) para operações de leitura (GET) de mensagens. Utiliza a API MQOPEN com opções específicas para compartilhamento de entrada. Regras de negócio: A fila é aberta com as opções MQOO-INPUT-SHARED (permite múltiplos leitores), MQOO-SAVE-ALL-CONTEXT (preserva contexto de mensagem) e MQOO-FAIL-IF-QUIESCING (falha se gerenciador está encerrando). O handle da fila aberta (MQ-HOBJ) é armazenado em INPUT-QUEUE-HANDLE para uso posterior. Validação: O código de condição retornado (MQ-CONDITION-CODE) deve ser MQCC-OK. Se diferente, a flag REPLY-QUEUE-OPEN não é ativada. Tratamento de erros: Se MQ-CONDITION-CODE não for MQCC-OK, a mensagem de erro 'INP MQOPEN ERR' é registrada com o nome da fila (INPUT-QUEUE-NAME), código de condição e código de razão (MQ-REASON-CODE). A transação é encerrada via 9000-ERROR e 8000-TERMINATION. Dependências: Depende da recuperação bem-sucedida da fila de entrada (subtarefa anterior) e da conexão com o gerenciador de filas MQ (QMGR-HANDLE-CONN).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 

### Abertura de Fila de Resposta para Envio de Mensagens

Esta subtarefa abre a fila de resposta (REPLY-QUEUE-NAME = 'CARD.DEMO.REPLY.DATE') para operações de escrita (PUT) de mensagens. Utiliza a API MQOPEN com opções específicas para saída. Regras de negócio: A fila é aberta com as opções MQOO-OUTPUT (modo de saída), MQOO-PASS-ALL-CONTEXT (passa contexto de mensagem) e MQOO-FAIL-IF-QUIESCING (falha se gerenciador está encerrando). O handle da fila aberta é armazenado em OUTPUT-QUEUE-HANDLE. Validação: O código de condição (MQ-CONDITION-CODE) deve ser MQCC-OK. Se diferente, a flag RESP-QUEUE-OPEN não é ativada. Tratamento de erros: Se MQ-CONDITION-CODE não for MQCC-OK, a mensagem de erro 'OUT MQOPEN ERR' é registrada com o nome da fila (REPLY-QUEUE-NAME), código de condição e código de razão. A transação é encerrada via 9000-ERROR e 8000-TERMINATION. Dependências: Depende da conexão com o gerenciador de filas MQ e da configuração prévia da fila de resposta.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 

### Leitura de Mensagem de Requisição da Fila de Entrada

Esta subtarefa lê mensagens da fila de entrada usando a API MQGET com opções de sincronização e espera. Regras de negócio: O intervalo de espera (MQGMO-WAITINTERVAL) é configurado para 5000 milissegundos (5 segundos). As opções de GET incluem MQGMO-SYNCPOINT (transação sincronizada), MQGMO-FAIL-IF-QUIESCING, MQGMO-CONVERT (converte formato de mensagem) e MQGMO-WAIT (aguarda mensagem se fila vazia). O tamanho do buffer é 1000 bytes (MQ-BUFFER-LENGTH). Os campos MSGID e CORRELID do descritor de mensagem (MQMD) são inicializados com MQMI-NONE e MQCI-NONE. Validação: Se MQ-CONDITION-CODE = MQCC-OK, a mensagem foi lida com sucesso. Os campos MSGID, CORRELID e REPLYTOQ são extraídos do descritor de mensagem e salvos em variáveis (SAVE-MSGID, SAVE-CORELID, SAVE-REPLY2Q) para uso posterior. O contador de mensagens (MQ-MSG-COUNT) é incrementado. Tratamento de erros: Se MQ-REASON-CODE = MQRC-NO-MSG-AVAILABLE (nenhuma mensagem disponível após timeout), a flag NO-MORE-MSGS é ativada e a transação é encerrada. Se MQ-CONDITION-CODE não for MQCC-OK por outro motivo, a mensagem de erro 'INP MQGET ERR:' é registrada com código de condição, código de razão e nome da fila. Dependências: Depende da abertura bem-sucedida da fila de entrada (subtarefa 2) e da configuração do descritor de mensagem MQ.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 

### Processamento Contínuo de Mensagens com Sincronização

Esta subtarefa implementa um loop de processamento contínuo de mensagens com sincronização de transação. Regras de negócio: A rotina 4000-MAIN-PROCESS executa um EXEC CICS SYNCPOINT para sincronizar a transação (confirmar todas as operações anteriores). Em seguida, chama 3000-GET-REQUEST para ler a próxima mensagem. O loop continua enquanto a flag NO-MORE-MSGS não estiver ativa. Quando nenhuma mensagem está disponível (timeout de 5 segundos), a flag NO-MORE-MSGS é ativada e o loop é encerrado. Validação: A condição de parada é verificada via 88-level condition name NO-MORE-MSGS. Tratamento de erros: Se ocorrer erro durante a leitura de mensagem, a flag NO-MORE-MSGS é ativada e a transação é encerrada. Dependências: Depende da abertura bem-sucedida de todas as filas (subtarefas 2, 3, 4) e da implementação de 3000-GET-REQUEST e 4000-PROCESS-REQUEST-REPLY. Este padrão permite processar múltiplas mensagens em uma única transação CICS com sincronização entre cada mensagem.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 
 
 