# Gerenciamento Completo de Dados de Conta com Consulta e Sincronização

## História de Usuário
Como um operador de sistema de cartão de crédito, eu quero consultar, recuperar, formatar e sincronizar dados completos de contas de clientes através de uma interface integrada, para que eu possa manter informações precisas e atualizadas de contas, garantir a integridade dos dados e fornecer respostas rápidas e confiáveis sobre o status das contas.


## Critérios de Aceitação

1. DADO que um operador solicita consulta de dados de conta com um ID de conta válido QUANDO o sistema executa a leitura no arquivo ACCTDAT via CICS READ ENTÃO o registro de conta é recuperado com sucesso e WS-RESP-CD retorna DFHRESP(NORMAL)

2. DADO que o arquivo ACCTDAT contém dados de conta QUANDO o sistema extrai os campos (ACCT-ID, ACCT-ACTIVE-STATUS, ACCT-CURR-BAL, ACCT-CREDIT-LIMIT, ACCT-CASH-CREDIT-LIMIT, ACCT-OPEN-DATE, ACCT-EXPIRAION-DATE, ACCT-REISSUE-DATE, ACCT-CURR-CYC-CREDIT, ACCT-CURR-CYC-DEBIT, ACCT-GROUP-ID) ENTÃO todos os campos são formatados corretamente em WS-ACCT-RESPONSE com rótulos descritivos e valores numéricos no formato especificado (S9(10)V99 para valores monetários, X(10) para datas em MM/DD/YYYY)

3. DADO que a resposta formatada está pronta em REPLY-MESSAGE QUANDO o sistema executa MQPUT para enviar a mensagem à fila de resposta ENTÃO a mensagem é enviada com sucesso, MQ-CONDITION-CODE retorna MQCC-OK, MQMD-MSGID e MQMD-CORRELID são restaurados dos valores salvos (SAVE-MSGID e SAVE-CORELID), e o formato é definido como MQFMT-STRING

4. DADO que um ID de conta é fornecido QUANDO o sistema executa as três operações sequenciais de leitura (GETCARDXREF-BYACCT, GETACCTDATA-BYACCT, GETCUSTDATA-BYCUST) ENTÃO todos os dados de conta e cliente são recuperados com sucesso, incluindo ID do cliente, número do cartão, limites de crédito, dados demográficos e informações de contato

5. DADO que os dados de endereço do cliente estão disponíveis QUANDO o sistema formata as informações de endereço ENTÃO a primeira linha contém 'Linha1, Linha2' e a segunda linha contém 'Linha3, Estado, CEP', e os limites de crédito são formatados com máscaras -zzzzzzz9.99 e -zzzz9.99 respectivamente

6. DADO que uma conta não existe no arquivo ACCTDAT QUANDO o sistema executa CICS READ e recebe DFHRESP(NOTFND) ENTÃO a mensagem de erro 'INVALID REQUEST PARAMETERS ACCT ID : [WS-KEY]' é construída e o processamento é interrompido

7. DADO que ocorre um erro de leitura no arquivo ACCTDAT QUANDO o sistema recebe um código de resposta diferente de NORMAL ou NOTFND ENTÃO o erro é registrado em MQ-APPL-CONDITION-CODE e MQ-APPL-REASON-CODE, a mensagem 'ERROR WHILE READING ACCTFILE' é exibida, e a execução é encerrada

8. DADO que a conta não é encontrada no arquivo mestre QUANDO o sistema executa CICS READ no ACCTDAT e recebe DFHRESP(NOTFND) ENTÃO INPUT-ERROR é definido como verdadeiro, FLG-ACCTFILTER-NOT-OK é ativado, e a mensagem 'Account:[ID_CONTA] not found in Acct Master file.Resp:[RESP_CODE] Reas:[REASON_CODE]' é gerada

9. DADO que o arquivo consolidado AWS.M2.CARDDEMO.TRANSACT.COMBINED(+1) contém dados de transações QUANDO o sistema executa o comando REPRO do IDCAMS ENTÃO os dados são reproduzidos para o arquivo VSAM KSDS AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS, mantendo a sequência ordenada por TRAN-ID e permitindo acesso rápido por chave

10. DADO que o arquivo VSAM KSDS está sendo sincronizado QUANDO múltiplos processos acessam o arquivo com DISP=SHR ENTÃO o arquivo anterior permanece intacto até que a sincronização seja concluída com sucesso, e a saída SYSPRINT captura mensagens de status e erros

11. DADO que o PSB 'PSBPAUTB' precisa ser agendado QUANDO o sistema executa DLI SCHD com opção NODHABEND ENTÃO o PSB é agendado com sucesso, IMS-PSB-SCHD é definido como 'Y', e DIBSTAT retorna STATUS-OK (espaços ou 'FW')

12. DADO que o PSB foi agendado mais de uma vez QUANDO DIBSTAT retorna PSB-SCHEDULED-MORE-THAN-ONCE ('TC') ENTÃO o sistema executa DLI TERM para encerrar a sessão anterior, reagenda o PSB, e continua o processamento

13. DADO que IMS-PSB-SCHD está definido como 'Y' QUANDO o sistema executa CICS SYNCPOINT ENTÃO a transação é sincronizada, as mudanças no banco de dados IMS são confirmadas, e IMS-PSB-NOT-SCHD é definido como 'N'

14. DADO que o mapa BMS COPAU0A precisa ser enviado QUANDO o sistema executa CICS SEND MAP com opção ERASE ENTÃO a tela é limpa antes do envio, o cursor é posicionado no campo ACCTIDL (atributo -1), e o mapa é transmitido com sucesso

15. DADO que o usuário pressiona a tecla DFHENTER QUANDO o programa recebe a entrada ENTÃO o ID da transação é validado e os dados correspondentes são recuperados do arquivo mestre

16. DADO que o usuário pressiona a tecla DFHPF3 QUANDO CDEMO-FROM-PROGRAM está vazio ou contém LOW-VALUES ENTÃO o programa retorna para 'COMEN01C' (tela de menu principal) via EXEC CICS XCTL

17. DADO que o usuário pressiona a tecla DFHPF3 QUANDO CDEMO-FROM-PROGRAM contém um programa válido ENTÃO o programa retorna para o programa armazenado em CDEMO-FROM-PROGRAM com contexto preservado

18. DADO que o usuário pressiona a tecla DFHPF4 QUANDO a tela está ativa ENTÃO todos os campos são limpos, a tela é reinicializada com LOW-VALUES, e uma nova consulta pode ser realizada

19. DADO que o usuário pressiona a tecla DFHPF5 QUANDO a tela está ativa ENTÃO o programa retorna para 'COTRN00C' (lista de transações) via EXEC CICS XCTL

20. DADO que o usuário pressiona uma tecla não suportada QUANDO o programa recebe a entrada ENTÃO WS-ERR-FLG é definido como 'Y' e a mensagem CCDA-MSG-INVALID-KEY é exibida

21. DADO que é a primeira entrada no programa QUANDO CDEMO-PGM-REENTER é FALSE ENTÃO a flag é definida como TRUE, a tela é inicializada com LOW-VALUES, e se CDEMO-CT01-TRN-SELECTED contiver um ID de transação, este é carregado automaticamente em TRNIDINI

22. DADO que o programa está sendo reentrante QUANDO CDEMO-PGM-REENTER é TRUE ENTÃO o programa recebe dados da tela do usuário e processa a tecla pressionada conforme as regras de navegação

23. DADO que EIBCALEN é igual a 0 QUANDO o programa verifica o comprimento da área de comunicação ENTÃO o programa retorna para 'COSGN00C' (tela de login) via EXEC CICS XCTL

24. DADO que o programa precisa atualizar as informações de cabeçalho QUANDO a rotina POPULATE-HEADER-INFO é executada ENTÃO TITLE01O, TITLE02O, TRNNAMEO ('CT01'), PGMNAMEO ('COTRN01C'), CURDATEO (MM/DD/YY) e CURTIMEO (HH:MM:SS) são populados com valores atualizados

25. DADO que a data/hora atual precisa ser formatada QUANDO FUNCTION CURRENT-DATE retorna YYYYMMDDHHMMSSNNNNNN ENTÃO WS-CURDATE-MONTH, WS-CURDATE-DAY, WS-CURDATE-YEAR (últimos 2 dígitos) são extraídos para formato MM/DD/YY, e WS-CURTIME-HOURS, WS-CURTIME-MINUTE, WS-CURTIME-SECOND são extraídos para formato HH:MM:SS

26. DADO que a tela precisa ser inicializada QUANDO o programa é acionado pela primeira vez ENTÃO todos os campos (TRNIDINL, TRNIDINI, TRNIDI, CARDNUMI, TTYPCDI, TCATCDI, TRNSRCI, TRNAMTI, TDESCI, TORIGDTI, TPROCDTI, MIDI, MNAMEI, MCITYI, MZIPI, WS-MESSAGE) são definidos com LOW-VALUES ou SPACES

27. DADO que o usuário pressiona PF4 (Clear) QUANDO a tela está ativa ENTÃO todos os campos de saída são limpos e a tela é reenviada para permitir nova consulta

28. DADO que uma nova consulta está sendo preparada QUANDO o programa limpa os campos de saída ENTÃO dados obsoletos não são exibidos ao usuário

29. DADO que o programa precisa enviar a tela ao usuário QUANDO EXEC CICS SEND é executado com MAP('COTRN1A'), MAPSET('COTRN01'), FROM(COTRN1AO), ERASE e CURSOR ENTÃO a tela é limpa, o mapa é transmitido com sucesso, o cursor é posicionado no campo indicado por TRNIDINL, e a rotina POPULATE-HEADER-INFO é executada antes do envio

30. DADO que o programa precisa receber dados do usuário QUANDO EXEC CICS RECEIVE é executado com MAP('COTRN1A'), MAPSET('COTRN01'), INTO(COTRN1AI), RESP(WS-RESP-CD) e RESP2(WS-REAS-CD) ENTÃO os dados inseridos pelo usuário (TRNIDINI) e a tecla pressionada (EIBAID) são capturados com sucesso

31. DADO que ocorre um erro de comunicação CICS QUANDO WS-RESP-CD e WS-REAS-CD indicam falha ENTÃO uma mensagem apropriada é exibida ao usuário e o processamento é interrompido

32. DADO que o job JCL 'ACCTFILE.jcl' precisa ser executado QUANDO a atualização do arquivo mestre de contas é acionada ENTÃO o job é enviado via FTP para processamento no mainframe como um trabalho JES

33. DADO que o arquivo mestre de contas está sendo atualizado QUANDO o job 'ACCTFILE.jcl' é executado ENTÃO os dados de contas são sincronizados com informações atualizadas, incluindo saldos, limites de crédito e status de conta

34. DADO que arquivos CICS estão abertos QUANDO o job de atualização de contas é acionado ENTÃO o sistema aguarda o fechamento prévio dos arquivos para evitar conflitos de acesso

35. DADO que o arquivo mestre de contas foi atualizado com sucesso QUANDO operações subsequentes de processamento de transações são executadas ENTÃO os dados de conta precisos e atualizados são utilizados para validação de transações, cálculo de saldos disponíveis e processamento de pagamentos

36. Sistema deve validar a existência da conta no arquivo ACCTDAT antes de processar qualquer operação de consulta ou atualização

37. Sistema deve manter a rastreabilidade de mensagens através de MQMD-MSGID e MQMD-CORRELID durante todo o ciclo de vida da transação

38. Sistema deve sincronizar o arquivo mestre VSAM mantendo a sequência ordenada por TRAN-ID e permitindo acesso rápido por chave primária

39. Sistema deve gerenciar o ciclo de vida da sessão IMS com agendamento e encerramento apropriado do PSB 'PSBPAUTB'

40. Sistema deve formatar todos os valores monetários com máscara numérica apropriada (S9(10)V99) e datas no formato MM/DD/YYYY

41. Sistema deve manter o contexto de navegação entre programas através de CDEMO-FROM-PROGRAM, CDEMO-TO-PROGRAM e CDEMO-PGM-REENTER

42. Sistema deve posicionar o cursor no campo ACCTIDL (atributo -1) em todas as telas de entrada

43. Sistema deve registrar erros de sistema em MQ-APPL-CONDITION-CODE, MQ-APPL-REASON-CODE e MQ-APPL-QUEUE-NAME para diagnóstico

44. Feature deve suportar múltiplos acessos simultâneos ao arquivo VSAM com DISP=SHR sem corrupção de dados

45. Feature deve manter a integridade dos dados de conta durante sincronização, garantindo que o arquivo anterior permanece intacto até conclusão bem-sucedida

46. Feature deve validar a integridade dos dados de conta e reconstruir índices conforme necessário durante atualização do arquivo mestre
 
 


## Cenários de Teste

1. Verificar que a leitura do arquivo ACCTDAT retorna DFHRESP(NORMAL) quando um ID de conta válido é fornecido e o registro existe

2. Confirmar que a mensagem de erro 'INVALID REQUEST PARAMETERS ACCT ID : [WS-KEY]' é construída quando DFHRESP(NOTFND) é retornado

3. Validar que o erro é registrado em MQ-APPL-CONDITION-CODE e MQ-APPL-REASON-CODE quando um código de resposta diferente de NORMAL ou NOTFND é recebido

4. Verificar que todos os campos de conta (ACCT-ID, ACCT-ACTIVE-STATUS, ACCT-CURR-BAL, etc.) são extraídos corretamente do ACCOUNT-RECORD

5. Confirmar que os valores monetários são formatados com máscara S9(10)V99 (até 10 dígitos inteiros e 2 decimais)

6. Validar que as datas são formatadas no padrão MM/DD/YYYY (exemplo: 01/15/2020)

7. Verificar que a resposta formatada contém todos os rótulos descritivos ('ACCOUNT ID : ', 'BALANCE : ', 'CREDIT LIMIT : ', etc.)

8. Confirmar que MQPUT envia a mensagem com sucesso e MQ-CONDITION-CODE retorna MQCC-OK

9. Validar que MQMD-MSGID e MQMD-CORRELID são restaurados dos valores salvos (SAVE-MSGID e SAVE-CORELID)

10. Verificar que o formato da mensagem é definido como MQFMT-STRING e o conjunto de caracteres é MQCCSI-Q-MGR

11. Confirmar que as opções de PUT incluem MQPMO-SYNCPOINT, MQPMO-DEFAULT-CONTEXT e MQPMO-FAIL-IF-QUIESCING

12. Validar que a mensagem de erro 'MQPUT ERR' é exibida quando MQ-CONDITION-CODE não é MQCC-OK

13. Verificar que as três operações sequenciais de leitura (GETCARDXREF-BYACCT, GETACCTDATA-BYACCT, GETCUSTDATA-BYCUST) são executadas na ordem correta

14. Confirmar que o ID do cliente é recuperado corretamente do arquivo CXACAIX

15. Validar que o número do cartão é recuperado corretamente do arquivo CXACAIX

16. Verificar que os limites de crédito são recuperados corretamente do arquivo ACCTDAT

17. Confirmar que os dados demográficos do cliente (nome, endereço, telefone) são recuperados corretamente do arquivo CUSTDAT

18. Validar que o nome completo é formatado como concatenação de CUST-FIRST-NAME, CUST-MIDDLE-NAME inicial e CUST-LAST-NAME

19. Verificar que o endereço é formatado em duas linhas: primeira linha 'Linha1, Linha2' e segunda linha 'Linha3, Estado, CEP'

20. Confirmar que o limite de crédito é formatado com máscara -zzzzzzz9.99 (até 7 dígitos inteiros com 2 decimais)

21. Validar que o limite de crédito em dinheiro é formatado com máscara -zzzz9.99 (até 4 dígitos inteiros com 2 decimais)

22. Verificar que a mensagem 'Account/Customer: [ID] not found in [FILE] file. Resp: [código] Reas: [razão]' é exibida quando DFHRESP(NOTFND) é retornado

23. Confirmar que a mensagem 'Account/Customer: [ID] System error while reading [FILE] file. Resp: [código] Reas: [razão]' é exibida para outros códigos de resposta

24. Validar que WS-ERR-FLG é definido como 'Y' em caso de erro de sistema

25. Verificar que o comando REPRO do IDCAMS copia dados do arquivo consolidado para o arquivo VSAM KSDS

26. Confirmar que os dados são reproduzidos mantendo a sequência ordenada por TRAN-ID

27. Validar que o arquivo VSAM KSDS permite acesso rápido por chave primária após sincronização

28. Verificar que múltiplos processos podem acessar o arquivo VSAM com DISP=SHR sem conflitos

29. Confirmar que a saída SYSPRINT captura mensagens de status e erros do IDCAMS

30. Validar que o arquivo VSAM anterior permanece intacto se o comando REPRO falhar

31. Verificar que o arquivo de entrada está em formato compatível com o arquivo VSAM

32. Confirmar que os registros contêm TRAN-ID válido para manutenção da estrutura de índice

33. Validar que o espaço disponível no arquivo VSAM é suficiente para acomodar todos os registros consolidados

34. Verificar que o DLI SCHD agenda o PSB 'PSBPAUTB' com sucesso quando NODHABEND é especificado

35. Confirmar que DIBSTAT retorna STATUS-OK (espaços ou 'FW') após agendamento bem-sucedido

36. Validar que IMS-PSB-SCHD é definido como 'Y' quando o PSB é agendado com sucesso

37. Verificar que DLI TERM encerra a sessão anterior quando DIBSTAT retorna PSB-SCHEDULED-MORE-THAN-ONCE ('TC')

38. Confirmar que o PSB é reagendado após encerramento da sessão anterior

39. Validar que a mensagem 'System error while scheduling PSB: Code: [IMS-RETURN-CODE]' é exibida para outros códigos de retorno

40. Verificar que CICS SYNCPOINT sincroniza a transação quando IMS-PSB-SCHD é 'Y'

41. Confirmar que as mudanças no banco de dados IMS são confirmadas após SYNCPOINT

42. Validar que IMS-PSB-NOT-SCHD é definido como 'N' após SYNCPOINT bem-sucedido

43. Verificar que CICS SEND MAP envia o mapa COPAU0A com opção ERASE quando SEND-ERASE-YES é verdadeiro

44. Confirmar que o cursor é posicionado no campo ACCTIDL (atributo -1) durante envio do mapa

45. Validar que apenas campos são atualizados quando SEND-ERASE-YES é falso

46. Verificar que a tecla DFHENTER processa a entrada do usuário para consultar uma transação

47. Confirmar que o ID da transação é validado antes de recuperar dados

48. Validar que os dados correspondentes são recuperados do arquivo mestre quando ID de transação é válido

49. Verificar que a tecla DFHPF3 retorna para 'COMEN01C' quando CDEMO-FROM-PROGRAM está vazio ou contém LOW-VALUES

50. Confirmar que a tecla DFHPF3 retorna para o programa armazenado em CDEMO-FROM-PROGRAM quando este contém um valor válido

51. Validar que EXEC CICS XCTL é utilizado para transferência de controle com contexto preservado

52. Verificar que a tecla DFHPF4 limpa todos os campos da tela

53. Confirmar que a tela é reinicializada com LOW-VALUES após PF4

54. Validar que uma nova consulta pode ser realizada após limpeza de campos

55. Verificar que a tecla DFHPF5 retorna para 'COTRN00C' (lista de transações)

56. Confirmar que EXEC CICS XCTL é utilizado para transferência para 'COTRN00C'

57. Validar que qualquer outra tecla exibe mensagem de erro em WS-ERR-FLG

58. Verificar que a mensagem CCDA-MSG-INVALID-KEY é exibida para teclas não suportadas

59. Confirmar que CDEMO-PGM-REENTER é definido como TRUE na primeira entrada

60. Validar que a tela é inicializada com LOW-VALUES na primeira entrada

61. Verificar que CDEMO-CT01-TRN-SELECTED é carregado automaticamente em TRNIDINI se contiver um ID de transação

62. Confirmar que o programa recebe dados da tela do usuário em reentradas

63. Validar que a tecla pressionada é processada conforme regras de navegação em reentradas

64. Verificar que CDEMO-PGM-CONTEXT é zerado ao retornar para tela anterior

65. Confirmar que EIBCALEN é verificado para determinar se programa deve retornar para 'COSGN00C'

66. Validar que CARDDEMO-COMMAREA contém contexto da aplicação

67. Verificar que EXEC CICS RETURN mantém transação com TRANSID = 'CT01'

68. Confirmar que TITLE01O, TITLE02O, TRNNAMEO, PGMNAMEO, CURDATEO e CURTIMEO são populados com valores atualizados

69. Validar que FUNCTION CURRENT-DATE retorna data/hora no formato YYYYMMDDHHMMSSNNNNNN

70. Verificar que WS-CURDATE-MONTH, WS-CURDATE-DAY e WS-CURDATE-YEAR são extraídos corretamente

71. Confirmar que a data é formatada como MM/DD/YY (exemplo: 07/19/22)

72. Validar que WS-CURTIME-HOURS, WS-CURTIME-MINUTE e WS-CURTIME-SECOND são extraídos corretamente

73. Verificar que a hora é formatada como HH:MM:SS (exemplo: 23:12:34)

74. Confirmar que TRNIDINL é definido como -1 para posicionar cursor

75. Validar que TRNIDINI é definido como SPACES na inicialização

76. Verificar que todos os campos de saída (TRNIDI, CARDNUMI, TTYPCDI, etc.) são definidos como SPACES

77. Confirmar que WS-MESSAGE é definido como SPACES na inicialização

78. Validar que campos são limpos corretamente após PF4

79. Verificar que dados obsoletos não são exibidos após limpeza de campos

80. Confirmar que EXEC CICS SEND transmite mapa com sucesso

81. Validar que a tela é limpa antes do envio quando ERASE é especificado

82. Verificar que o cursor é posicionado corretamente no campo indicado por TRNIDINL

83. Confirmar que POPULATE-HEADER-INFO é executada antes do envio do mapa

84. Validar que WS-MESSAGE é movido para ERRMSGO antes do envio

85. Verificar que EXEC CICS RECEIVE captura dados inseridos pelo usuário

86. Confirmar que TRNIDINI é recebido corretamente do usuário

87. Validar que a tecla pressionada (EIBAID) é capturada corretamente

88. Verificar que WS-RESP-CD e WS-REAS-CD indicam sucesso ou falha da comunicação

89. Confirmar que mensagem apropriada é exibida em caso de erro de comunicação

90. Validar que o job 'ACCTFILE.jcl' é enviado via FTP para processamento no mainframe

91. Verificar que o job é processado como um trabalho JES

92. Confirmar que os dados de contas são sincronizados com informações atualizadas

93. Validar que saldos, limites de crédito e status de conta são atualizados

94. Verificar que o sistema aguarda fechamento prévio de arquivos CICS

95. Confirmar que conflitos de acesso são evitados durante atualização

96. Validar que dados de conta precisos são utilizados para validação de transações

97. Verificar que saldos disponíveis são calculados corretamente após atualização

98. Confirmar que processamento de pagamentos utiliza dados atualizados

99. Validar que a integridade dos dados de conta é mantida durante sincronização

100. Verificar que índices são reconstruídos conforme necessário durante atualização
 
 


## Diagrama
```mermaid
flowchart TD
    A["Operador do Sistema"] -->|Solicita Consulta| B["Interface Integrada<br/>CICS/BMS"]
    
    B -->|Valida Entrada| C["Validação de<br/>Parâmetros"]
    C -->|ID Conta Válido| D["Leitura de Dados<br/>CICS READ"]
    C -->|Erro| E["Mensagem de Erro<br/>INVALID REQUEST"]
    
    D -->|DFHRESP NORMAL| F["Extração de Campos<br/>ACCTDAT"]
    D -->|DFHRESP NOTFND| E
    D -->|Outro Erro| G["Log de Erro<br/>MQ Condition Code"]
    
    F -->|Dados Extraídos| H["Operações Sequenciais<br/>DLI/IMS"]
    H -->|GETCARDXREF| I["Recupera Dados<br/>Cartão e Referência"]
    H -->|GETACCTDATA| J["Recupera Dados<br/>Conta ACCTDAT"]
    H -->|GETCUSTDATA| K["Recupera Dados<br/>Cliente CUSTDAT"]
    
    I --> L["Formatação de Dados"]
    J --> L
    K --> L
    
    L -->|Formata Valores| M["Máscara Monetária<br/>S9 10 V99"]
    L -->|Formata Datas| N["Formato MM/DD/YYYY"]
    L -->|Formata Endereço| O["Duas Linhas<br/>Linha1,Linha2 / Linha3,Estado,CEP"]
    
    M --> P["Resposta Formatada<br/>WS-ACCT-RESPONSE"]
    N --> P
    O --> P
    
    P -->|Prepara Mensagem| Q["Sincronização IMS<br/>PSB PSBPAUTB"]
    Q -->|DLI SCHD| R["Agenda PSB<br/>DIBSTAT Check"]
    R -->|STATUS OK| S["CICS SYNCPOINT<br/>Confirma Transação"]
    R -->|PSB Duplicado| T["DLI TERM<br/>Encerra Sessão"]
    T --> R
    
    S -->|Transação Sincronizada| U["Envio de Resposta<br/>MQPUT"]
    U -->|MQ-CONDITION-CODE OK| V["Mensagem Enviada<br/>Fila de Resposta"]
    U -->|Erro MQ| W["Log de Erro<br/>MQ-APPL-CONDITION-CODE"]
    
    V -->|Restaura MSGID/CORRELID| X["Resposta ao Operador<br/>Interface BMS"]
    E --> X
    G --> X
    W --> X
    
    X -->|Exibe Resultado| Y["Tela de Consulta<br/>COPAU0A/COTRN1A"]
    
    Y -->|Navegação| Z["Sincronização de Arquivo<br/>VSAM KSDS"]
    Z -->|IDCAMS REPRO| AA["Arquivo Consolidado<br/>TRANSACT.COMBINED"]
    AA -->|Reproduz Dados| AB["Arquivo VSAM<br/>TRANSACT.VSAM.KSDS"]
    AB -->|Ordenado por TRAN-ID| AC["Acesso Rápido<br/>por Chave Primária"]
    
    AC -->|Dados Atualizados| AD["Job JCL ACCTFILE<br/>Atualização Mestre"]
    AD -->|FTP para Mainframe| AE["Processamento JES<br/>Sincronização Contas"]
    AE -->|Integridade Mantida| AF["Arquivo Mestre<br/>Atualizado"]
    
    AF -->|Dados Precisos| AG["Validação de Transações<br/>Cálculo de Saldos"]
    AG -->|Processamento| AH["Resposta Confiável<br/>Status da Conta"]
    
    AH --> AI["Rastreabilidade<br/>MQMD-MSGID/CORRELID"]
    AI --> Y
```
 


## Subtarefas

### Consulta de Dados de Conta no Arquivo ACCTDAT

Esta subtarefa consulta os dados da conta no arquivo CICS ACCTDAT usando a chamada EXEC CICS READ. O identificador de conta (WS-KEY) é convertido para formato alfanumérico (WS-CARD-RID-ACCT-ID-X) e utilizado como chave de busca (RIDFLD). O comprimento da chave é definido como LENGTH OF WS-CARD-RID-ACCT-ID-X (11 caracteres). Os dados recuperados são armazenados em ACCOUNT-RECORD com tamanho definido por LENGTH OF ACCOUNT-RECORD. A validação verifica o código de resposta CICS (WS-RESP-CD). Se WS-RESP-CD equals DFHRESP(NORMAL), o registro foi encontrado e os dados são extraídos. Se WS-RESP-CD equals DFHRESP(NOTFND), a conta não existe e uma mensagem de erro é construída: 'INVALID REQUEST PARAMETERS ACCT ID : [WS-KEY]'. Para qualquer outro código de resposta, o programa registra o erro em MQ-APPL-CONDITION-CODE (WS-RESP-CD) e MQ-APPL-REASON-CODE (WS-REAS-CD), exibe 'ERROR WHILE READING ACCTFILE' e encerra a execução. Dependências incluem a disponibilidade do arquivo ACCTDAT e a configuração correta do ambiente CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Extração e Formatação de Dados de Conta para Resposta

Esta subtarefa extrai os campos do registro de conta recuperado e os formata em uma estrutura de resposta (WS-ACCT-RESPONSE) com rótulos descritivos. Os campos extraídos são: ACCT-ID (identificador da conta) → WS-ACCT-ID; ACCT-ACTIVE-STATUS (status ativo/inativo) → WS-ACCT-ACTIVE-STATUS; ACCT-CURR-BAL (saldo atual) → WS-ACCT-CURR-BAL (formato S9(10)V99, ou seja, até 10 dígitos inteiros e 2 decimais); ACCT-CREDIT-LIMIT (limite de crédito) → WS-ACCT-CREDIT-LIMIT (formato S9(10)V99); ACCT-CASH-CREDIT-LIMIT (limite de saque em dinheiro) → WS-ACCT-CASH-CREDIT-LIMIT (formato S9(10)V99); ACCT-OPEN-DATE (data de abertura) → WS-ACCT-OPEN-DATE (formato X(10), exemplo: MM/DD/YYYY); ACCT-EXPIRAION-DATE (data de expiração) → WS-ACCT-EXPIRAION-DATE (formato X(10)); ACCT-REISSUE-DATE (data de reemissão) → WS-ACCT-REISSUE-DATE (formato X(10)); ACCT-CURR-CYC-CREDIT (crédito do ciclo atual) → WS-ACCT-CURR-CYC-CREDIT (formato S9(10)V99); ACCT-CURR-CYC-DEBIT (débito do ciclo atual) → WS-ACCT-CURR-CYC-DEBIT (formato S9(10)V99); ACCT-GROUP-ID (identificador do grupo) → WS-ACCT-GROUP-ID (formato X(10)). A estrutura WS-ACCT-RESPONSE inclui rótulos como 'ACCOUNT ID : ', 'ACCOUNT STATUS : ', 'BALANCE : ', 'CREDIT LIMIT : ', 'CASH LIMIT : ', 'OPEN DATE : ', 'EXPR DATE : ', 'REIS DATE : ', 'CREDIT BAL : ', 'DEBIT BAL : ', 'GROUP ID : '. Exemplo de resposta formatada: 'ACCOUNT ID : 12345678901 ACCOUNT STATUS : A BALANCE : 5000.50 CREDIT LIMIT : 10000.00 CASH LIMIT : 2000.00 OPEN DATE : 01/15/2020 EXPR DATE : 01/15/2025 REIS DATE : 01/15/2023 CREDIT BAL : 500.00 DEBIT BAL : 100.00 GROUP ID : GRP001'. Dependências incluem a disponibilidade dos dados no ACCOUNT-RECORD e a inicialização correta de WS-ACCT-RESPONSE.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Envio de Resposta de Consulta de Conta

Esta subtarefa envia a resposta formatada para a fila de resposta usando a chamada MQPUT. A mensagem de resposta (REPLY-MESSAGE) é copiada para MQ-BUFFER com tamanho de 1000 bytes. Os identificadores de mensagem (MQMD-MSGID) e correlação (MQMD-CORRELID) são restaurados dos valores salvos (SAVE-MSGID e SAVE-CORELID) para manter a rastreabilidade. O formato da mensagem é definido como MQFMT-STRING (texto simples). O conjunto de caracteres codificado é definido como MQCCSI-Q-MGR (usar o padrão do gerenciador de filas). As opções de PUT são: MQPMO-SYNCPOINT (sincronização com ponto de controle), MQPMO-DEFAULT-CONTEXT (usar contexto padrão) e MQPMO-FAIL-IF-QUIESCING. A validação verifica se MQ-CONDITION-CODE equals MQCC-OK. Em caso de sucesso, os códigos de resposta são registrados. Se houver falha, o programa registra o erro em MQ-APPL-CONDITION-CODE, MQ-APPL-REASON-CODE e MQ-APPL-QUEUE-NAME, exibe 'MQPUT ERR' e encerra a execução. Dependências incluem a abertura bem-sucedida da fila de resposta e a disponibilidade do gerenciador MQ.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Busca de Dados de Conta no Arquivo Mestre

Esta subtarefa recupera os detalhes completos da conta do arquivo ACCTDAT (Account Master File) usando o ID de conta como chave primária. O processo utiliza CICS READ com WS-CARD-RID-ACCT-ID-X (11 dígitos) como RIDFLD. Se DFHRESP(NORMAL) é retornado, o registro ACCOUNT-RECORD é carregado com sucesso e FOUND-ACCT-IN-MASTER é definido como verdadeiro. Os campos extraídos incluem: ACCT-ACTIVE-STATUS (status ativo/inativo), ACCT-CURR-BAL (saldo atual em formato numérico), ACCT-CREDIT-LIMIT (limite de crédito), ACCT-CASH-CREDIT-LIMIT (limite de crédito para saque), ACCT-CURR-CYC-CREDIT (crédito do ciclo atual), ACCT-CURR-CYC-DEBIT (débito do ciclo atual), ACCT-OPEN-DATE (data de abertura), ACCT-EXPIRAION-DATE (data de expiração), ACCT-REISSUE-DATE (data de reemissão), ACCT-GROUP-ID (ID do grupo). Se DFHRESP(NOTFND) é retornado, a conta não existe no arquivo mestre - INPUT-ERROR é definido como verdadeiro, FLG-ACCTFILTER-NOT-OK é ativado, e a mensagem 'Account:[ID_CONTA] not found in Acct Master file.Resp:[RESP_CODE] Reas:[REASON_CODE]' é gerada. Para outros códigos de resposta, a mensagem de erro de arquivo é formatada. Esta subtarefa valida a existência da conta e fornece todos os dados financeiros e administrativos necessários.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Sincronização de Arquivo Mestre de Transações

Esta subtarefa garante que o arquivo mestre de transações VSAM seja atualizado com os dados consolidados mais recentes. O processo utiliza o comando REPRO do IDCAMS para reproduzir (copiar) dados do arquivo consolidado para o arquivo VSAM mestre.

**Processo de Sincronização**:
- Arquivo de Entrada: AWS.M2.CARDDEMO.TRANSACT.COMBINED(+1) - arquivo consolidado mais recente
- Arquivo de Saída: AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS - arquivo mestre VSAM

**Características do Arquivo VSAM**:
- KSDS (Key Sequenced Data Set): Estrutura de dados indexada que permite acesso rápido por chave
- Mantém a sequência de transações ordenadas por TRAN-ID
- Suporta acesso sequencial e direto aos registros de transação

**Regras de Negócio**:
- O arquivo mestre VSAM é a fonte única de verdade para transações consolidadas
- Todas as transações, independentemente da origem (backup ou sistema), são unificadas neste arquivo
- A estrutura KSDS garante que as transações possam ser recuperadas rapidamente por ID

**Tratamento de Erros**:
- O DISP=SHR no arquivo VSAM permite que múltiplos processos acessem o arquivo simultaneamente
- A saída SYSPRINT captura mensagens de status e erros do IDCAMS
- Se o comando REPRO falhar, o arquivo VSAM anterior permanece intacto (não é sobrescrito)

**Validação**:
- O arquivo de entrada deve estar em formato compatível com o arquivo VSAM
- Os registros devem conter o TRAN-ID válido para manutenção da estrutura de índice
- O espaço disponível no arquivo VSAM deve ser suficiente para acomodar todos os registros consolidados

**Dependências**:
- Depende da conclusão bem-sucedida da etapa de consolidação e ordenação
- Requer que o arquivo VSAM KSDS já exista e esteja definido com a estrutura apropriada
- Integra-se com o sistema de gerenciamento de dados VSAM do mainframe
- Suporta consultas subsequentes de transações por outros componentes do sistema
 

#### Referências
<div class="badges">
  <a href="/BATCH/COMBTRAN" class="badge">COMBTRAN</a>
</div>
 

### Recuperação de Dados de Conta e Cliente

Esta subtarefa recupera informações completas da conta e do cliente associados ao ID de conta fornecido. O processo envolve três operações sequenciais de leitura: (1) GETCARDXREF-BYACCT: lê o arquivo de referência cruzada de cartões (CXACAIX) usando o ID da conta como chave alternativa (WS-CARD-RID-ACCT-ID-X) para obter o ID do cliente (XREF-CUST-ID) e número do cartão (XREF-CARD-NUM); (2) GETACCTDATA-BYACCT: lê o arquivo de conta (ACCTDAT) usando o ID da conta para obter limite de crédito (ACCT-CREDIT-LIMIT) e limite de crédito em dinheiro (ACCT-CASH-CREDIT-LIMIT); (3) GETCUSTDATA-BYCUST: lê o arquivo de cliente (CUSTDAT) usando o ID do cliente para obter dados demográficos como nome completo (concatenação de CUST-FIRST-NAME, CUST-MIDDLE-NAME inicial, CUST-LAST-NAME), endereço (CUST-ADDR-LINE-1, CUST-ADDR-LINE-2, CUST-ADDR-LINE-3, CUST-ADDR-STATE-CD, CUST-ADDR-ZIP), e telefone (CUST-PHONE-NUM-1). Os dados de endereço são formatados em duas linhas: primeira linha contém 'Linha1, Linha2', segunda linha contém 'Linha3, Estado, CEP'. Os limites de crédito são formatados para exibição: limite de crédito usa máscara -zzzzzzz9.99 (até 7 dígitos inteiros com 2 decimais), limite de crédito em dinheiro usa máscara -zzzz9.99 (até 4 dígitos inteiros com 2 decimais). Validação de resposta CICS: DFHRESP(NORMAL) indica sucesso, DFHRESP(NOTFND) indica registro não encontrado com mensagem 'Account/Customer: [ID] not found in [FILE] file. Resp: [código] Reas: [razão]', outros códigos de resposta indicam erro de sistema com mensagem 'Account/Customer: [ID] System error while reading [FILE] file. Resp: [código] Reas: [razão]'. Dependências: acesso aos arquivos CICS CXACAIX, ACCTDAT, CUSTDAT com operações READ com RIDFLD (identificador de registro) e KEYLENGTH especificados. Tratamento de erro define WS-ERR-FLG para 'Y' em caso de erro de sistema, permitindo que o programa principal interrompa o processamento.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>
</div>
 

### Gerenciamento de Sessão IMS e Sincronização

Esta subtarefa gerencia o ciclo de vida da sessão IMS e sincronização de transações. A função SCHEDULE-PSB agenda o PSB 'PSBPAUTB' para acesso ao banco de dados IMS usando comando DLI SCHD com opção NODHABEND (sem abend em caso de erro). Após agendamento, verifica DIBSTAT (status de retorno DLI): se PSB-SCHEDULED-MORE-THAN-ONCE ('TC'), executa DLI TERM para encerrar sessão anterior, depois reagenda PSB. Se STATUS-OK (espaços ou 'FW'), define IMS-PSB-SCHD para 'Y'. Outros códigos de retorno indicam erro com mensagem 'System error while scheduling PSB: Code: [IMS-RETURN-CODE]'. A função SEND-PAULST-SCREEN verifica IMS-PSB-SCHD: se 'Y', executa CICS SYNCPOINT para sincronizar transação (confirmar mudanças no banco de dados) e define IMS-PSB-NOT-SCHD para 'N'. Depois envia mapa BMS COPAU0A do mapset COPAU00: se SEND-ERASE-YES, usa opção ERASE (limpa tela antes de enviar); caso contrário, apenas atualiza campos. Ambas as operações incluem CURSOR para posicionar cursor no campo com atributo -1 (ACCTIDL). Dependências: DLI SCHD/TERM, CICS SYNCPOINT, CICS SEND MAP, PSB PSBPAUTB, mapa BMS COPAU0A.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>
</div>
 

### Navegação de Interface de Usuário e Controle de Telas

Esta subtarefa gerencia a navegação entre telas e o controle de fluxo da aplicação através de teclas de função (PF keys) e da tecla Enter.

Teclas de Função Suportadas:
- DFHENTER (Enter): Processa a entrada do usuário para consultar uma transação. Valida o ID da transação e recupera os dados correspondentes
- DFHPF3 (PF3): Retorna à tela anterior. Se CDEMO-FROM-PROGRAM estiver vazio ou contiver LOW-VALUES, retorna para 'COMEN01C' (tela de menu principal). Caso contrário, retorna para o programa armazenado em CDEMO-FROM-PROGRAM
- DFHPF4 (PF4): Limpa todos os campos da tela atual e reinicializa a interface, permitindo nova consulta
- DFHPF5 (PF5): Retorna para o programa 'COTRN00C' (lista de transações)
- Qualquer outra tecla: Exibe mensagem de erro 'Y' em WS-ERR-FLG e mensagem CCDA-MSG-INVALID-KEY

Controle de Contexto de Programa:
- CDEMO-PGM-REENTER: Flag que controla se é a primeira entrada no programa ou uma reentrada
- Na primeira entrada (CDEMO-PGM-REENTER = FALSE):
  * Flag é definida como TRUE
  * Tela é inicializada com LOW-VALUES
  * Se CDEMO-CT01-TRN-SELECTED contiver um ID de transação pré-selecionado, este é carregado automaticamente no campo TRNIDINI
  * Tela é enviada ao usuário
- Em reentradas (CDEMO-PGM-REENTER = TRUE):
  * Programa recebe dados da tela do usuário
  * Processa a tecla pressionada conforme descrito acima

Transferência de Contexto:
- CDEMO-TO-PROGRAM: Armazena o programa de destino para transferência de controle
- CDEMO-FROM-PROGRAM: Armazena o programa de origem para retorno
- CDEMO-FROM-TRANID: Armazenado como WS-TRANID ('CT01') para rastreamento
- CDEMO-PGM-CONTEXT: Zerado ao retornar para tela anterior

Tratamento de Comunicação CICS:
- EIBCALEN: Comprimento da área de comunicação. Se = 0, programa retorna para 'COSGN00C' (tela de login)
- CARDDEMO-COMMAREA: Área de comunicação que contém contexto da aplicação
- EXEC CICS XCTL: Transferência de controle para outro programa com passagem de contexto
- EXEC CICS RETURN: Retorno ao CICS com manutenção de transação (TRANSID = 'CT01')

Dependências:
- Estrutura COCOM01Y: Contém flags e variáveis de contexto de navegação
- Programas relacionados: COSGN00C (login), COMEN01C (menu), COTRN00C (lista de transações)
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN01C" class="badge">COTRN01C</a>
</div>
 

### Formatação e Exibição de Informações de Cabeçalho da Tela

Esta subtarefa é responsável por popular e formatar as informações de cabeçalho que aparecem em todas as telas da aplicação, incluindo data, hora, título e identificação do programa.

Informações de Cabeçalho Formatadas:
- TITLE01O: Título principal da aplicação (CCDA-TITLE01)
- TITLE02O: Título secundário da aplicação (CCDA-TITLE02)
- TRNNAMEO: Nome da transação CICS ('CT01')
- PGMNAMEO: Nome do programa ('COTRN01C')
- CURDATEO: Data atual formatada como MM/DD/YY
- CURTIMEO: Hora atual formatada como HH:MM:SS

Formatação de Data:
- Função COBOL: FUNCTION CURRENT-DATE retorna data/hora no formato YYYYMMDDHHMMSSNNNNNN
- Extração de componentes:
  * WS-CURDATE-MONTH: Mês (posições 5-6)
  * WS-CURDATE-DAY: Dia (posições 7-8)
  * WS-CURDATE-YEAR: Ano (posições 1-4), sendo utilizado apenas os 2 últimos dígitos (posições 3-4)
- Formato final: MM/DD/YY (exemplo: 07/19/22 para 19 de julho de 2022)

Formatação de Hora:
- Extração de componentes:
  * WS-CURTIME-HOURS: Horas (posições 9-10)
  * WS-CURTIME-MINUTE: Minutos (posições 11-12)
  * WS-CURTIME-SECOND: Segundos (posições 13-14)
- Formato final: HH:MM:SS (exemplo: 23:12:34 para 23 horas, 12 minutos e 34 segundos)

Dependências:
- Estrutura CSDAT01Y: Contém variáveis de data/hora formatadas
- Estrutura COTTL01Y: Contém títulos da aplicação
- Estrutura CSMSG01Y: Contém mensagens do sistema
- Mapa COTRN1A: Campos de saída para cabeçalho (TITLE01O, TITLE02O, TRNNAMEO, PGMNAMEO, CURDATEO, CURTIMEO)
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN01C" class="badge">COTRN01C</a>
</div>
 

### Inicialização e Limpeza de Campos de Tela

Esta subtarefa gerencia a inicialização e limpeza de todos os campos de entrada e saída da tela de visualização de transações.

Campos Inicializados/Limpos:
- TRNIDINL: Comprimento do campo de entrada de ID de transação, definido como -1 (indica cursor deve ser posicionado neste campo)
- TRNIDINI: Campo de entrada de ID de transação, definido como SPACES
- TRNIDI: Campo de saída de ID de transação, definido como SPACES
- CARDNUMI: Campo de saída de número de cartão, definido como SPACES
- TTYPCDI: Campo de saída de tipo de transação, definido como SPACES
- TCATCDI: Campo de saída de categoria de transação, definido como SPACES
- TRNSRCI: Campo de saída de fonte de transação, definido como SPACES
- TRNAMTI: Campo de saída de valor de transação, definido como SPACES
- TDESCI: Campo de saída de descrição de transação, definido como SPACES
- TORIGDTI: Campo de saída de timestamp de origem, definido como SPACES
- TPROCDTI: Campo de saída de timestamp de processamento, definido como SPACES
- MIDI: Campo de saída de ID do comerciante, definido como SPACES
- MNAMEI: Campo de saída de nome do comerciante, definido como SPACES
- MCITYI: Campo de saída de cidade do comerciante, definido como SPACES
- MZIPI: Campo de saída de CEP do comerciante, definido como SPACES
- WS-MESSAGE: Mensagem de erro/status, definida como SPACES

Cenários de Uso:
1. Limpeza Inicial: Quando o programa é acionado pela primeira vez, todos os campos são inicializados com LOW-VALUES ou SPACES para apresentar uma tela em branco
2. Limpeza após PF4: Quando usuário pressiona PF4 (Clear), todos os campos são limpos e a tela é reenviada, permitindo nova consulta
3. Preparação para Nova Consulta: Antes de processar uma nova consulta, campos de saída são limpos para evitar exibição de dados obsoletos

Dependências:
- Mapa COTRN1A: Define os campos de entrada/saída da tela
- Estrutura COTRN1AI: Estrutura de entrada do mapa
- Estrutura COTRN1AO: Estrutura de saída do mapa
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN01C" class="badge">COTRN01C</a>
</div>
 

### Comunicação com Sistema CICS para Envio e Recebimento de Telas

Esta subtarefa gerencia toda a comunicação com o sistema CICS para envio de mapas (telas) ao usuário e recebimento de dados inseridos pelo usuário.

Envio de Tela (SEND-TRNVIEW-SCREEN):
- Comando CICS SEND utilizado para transmitir a tela ao usuário
- Parâmetros:
  * MAP('COTRN1A'): Nome do mapa a ser enviado
  * MAPSET('COTRN01'): Nome do conjunto de mapas
  * FROM(COTRN1AO): Estrutura de dados de saída contendo os valores a serem exibidos
  * ERASE: Limpa a tela antes de enviar o novo mapa
  * CURSOR: Posiciona o cursor no campo indicado por TRNIDINL (valor -1)
- Antes do envio, a rotina POPULATE-HEADER-INFO é executada para atualizar data, hora e informações de cabeçalho
- Mensagem de erro/status (WS-MESSAGE) é movida para ERRMSGO antes do envio

Recebimento de Tela (RECEIVE-TRNVIEW-SCREEN):
- Comando CICS RECEIVE utilizado para receber dados inseridos pelo usuário
- Parâmetros:
  * MAP('COTRN1A'): Nome do mapa esperado
  * MAPSET('COTRN01'): Nome do conjunto de mapas
  * INTO(COTRN1AI): Estrutura de dados de entrada onde os dados são armazenados
  * RESP(WS-RESP-CD): Código de resposta CICS
  * RESP2(WS-REAS-CD): Código de razão CICS para diagnóstico
- Dados recebidos incluem:
  * TRNIDINI: ID da transação inserido pelo usuário
  * Tecla pressionada (EIBAID): Enter, PF3, PF4, PF5 ou outra

Tratamento de Resposta:
- WS-RESP-CD e WS-REAS-CD são utilizados para diagnosticar problemas de comunicação
- Em caso de erro, mensagem apropriada é exibida ao usuário

Dependências:
- Mapset COTRN01: Define a estrutura visual da tela
- Mapa COTRN1A: Mapa específico dentro do mapset
- Estruturas COTRN1AI (entrada) e COTRN1AO (saída): Definem os campos do mapa
- Sistema CICS: Infraestrutura de comunicação terminal
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN01C" class="badge">COTRN01C</a>
</div>
 

### Atualização do Arquivo Mestre de Contas

Subtarefa que executa o job JCL 'ACCTFILE.jcl' para atualizar o arquivo mestre de contas de cartão de crédito no mainframe. Este job é responsável por sincronizar os dados de contas com informações atualizadas, incluindo saldos, limites de crédito, status de conta e outras informações críticas de conta. O job é enviado via FTP para processamento no mainframe como um trabalho JES. Esta operação é essencial para manter a integridade dos dados de conta e garantir que todas as operações subsequentes de processamento de transações utilizem dados de conta precisos e atualizados. A subtarefa depende do fechamento prévio de arquivos CICS para evitar conflitos de acesso. O arquivo mestre de contas é uma dependência crítica para múltiplas operações do sistema, incluindo validação de transações, cálculo de saldos disponíveis e processamento de pagamentos.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Atualização de Dados de Conta

Executa o job JCL 'ACCTFILE.jcl' para atualizar e sincronizar o arquivo de dados de contas de cartão de crédito. Este job recarrega todas as informações de contas do sistema de origem, incluindo saldos, limites de crédito e status de contas. A atualização garante que o sistema tenha os dados mais recentes antes do processamento de transações diárias. O job valida a integridade dos dados de conta e reconstrói índices conforme necessário. Dependências: Este job depende do fechamento prévio de arquivos em CICS para evitar conflitos de acesso.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 
 
 