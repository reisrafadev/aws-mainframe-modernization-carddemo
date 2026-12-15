# Processamento Completo de Autorização de Transações com Cartão

## História de Usuário
Como um sistema de autorização de transações, eu quero processar requisições de autorização de cartão de crédito através de integração MQ/IMS/CICS, validando limites de crédito e atualizando registros de autorização pendente, para que transações sejam aprovadas ou recusadas com base em critérios de risco e disponibilidade de fundos.


## Critérios de Aceitação

1. DADO que o programa COPAUA0C foi inicializado com sucesso QUANDO o sistema recupera informações de trigger do MQ ENTÃO a fila de requisição (WS-REQUEST-QNAME) é aberta com permissão de leitura compartilhada (MQOO-INPUT-SHARED) e o intervalo de espera é configurado para 5000 milissegundos

2. DADO que o PSB 'PSBPAUTB' necessita ser agendado QUANDO o sistema executa o comando DLI SCHD ENTÃO o PSB é agendado com sucesso ou, se já estiver agendado mais de uma vez (status 'TC'), é desagendado e reagendado, validando o status de retorno (DIBSTAT) como '  ' ou 'FW'

3. DADO que existem mensagens na fila de requisição MQ QUANDO o sistema inicia o loop de processamento ENTÃO as mensagens são lidas sequencialmente até atingir o limite de 500 mensagens (WS-REQSTS-PROCESS-LIMIT) ou até não haver mais mensagens disponíveis

4. DADO que uma mensagem de requisição foi recebida do MQ QUANDO o sistema executa UNSTRING com delimitador de vírgula ENTÃO os 18 campos são extraídos corretamente: PA-RQ-AUTH-DATE, PA-RQ-AUTH-TIME, PA-RQ-CARD-NUM (16 dígitos), PA-RQ-AUTH-TYPE, PA-RQ-CARD-EXPIRY-DATE, PA-RQ-MESSAGE-TYPE, PA-RQ-MESSAGE-SOURCE, PA-RQ-PROCESSING-CODE, WS-TRANSACTION-AMT-AN (13 caracteres alfanuméricos), PA-RQ-MERCHANT-CATAGORY-CODE, PA-RQ-ACQR-COUNTRY-CODE, PA-RQ-POS-ENTRY-MODE, PA-RQ-MERCHANT-ID, PA-RQ-MERCHANT-NAME, PA-RQ-MERCHANT-CITY, PA-RQ-MERCHANT-STATE, PA-RQ-MERCHANT-ZIP, PA-RQ-TRANSACTION-ID

5. DADO que o valor de transação está em formato alfanumérico (ex: '00000001234.56') QUANDO o sistema executa FUNCTION NUMVAL ENTÃO o valor é convertido para formato numérico S9(10)V99 com 2 casas decimais (1234.56) e armazenado em PA-RQ-TRANSACTION-AMT e WS-TRANSACTION-AMT

6. DADO que o número de cartão foi extraído da mensagem QUANDO o sistema consulta o arquivo CCXREF com PA-RQ-CARD-NUM como chave ENTÃO o registro é recuperado com sucesso, a flag CARD-FOUND-XREF é definida como 'Y', e os dados XREF-CARD-NUM, XREF-CUST-ID (9 dígitos) e XREF-ACCT-ID (11 dígitos) são extraídos

7. DADO que o cartão não foi encontrado no arquivo CCXREF QUANDO o sistema tenta recuperar o registro ENTÃO a flag CARD-NFOUND-XREF é definida como 'N', um aviso é registrado com localização 'A001', e o processamento continua com flags de conta não encontrada

8. DADO que o ID de conta foi obtido do XREF QUANDO o sistema consulta o arquivo ACCTDAT com XREF-ACCT-ID como chave ENTÃO o registro de conta é recuperado com sucesso, a flag FOUND-ACCT-IN-MSTR é definida como 'Y', e os dados ACCT-CREDIT-LIMIT, ACCT-CURR-BAL e ACCT-CASH-CREDIT-LIMIT são extraídos

9. DADO que o ID de cliente foi obtido do XREF QUANDO o sistema consulta o arquivo CUSTDAT com XREF-CUST-ID como chave ENTÃO o registro de cliente é recuperado com sucesso e a flag FOUND-CUST-IN-MSTR é definida como 'Y'

10. DADO que o ID de conta foi obtido do XREF QUANDO o sistema executa comando DLI GU para recuperar o segmento PAUTSUM0 do IMS ENTÃO o segmento de resumo de autorização pendente é recuperado com sucesso, a flag FOUND-PAUT-SMRY-SEG é definida como 'Y', e os dados PA-CREDIT-LIMIT, PA-CREDIT-BALANCE, PA-APPROVED-AUTH-CNT, PA-DECLINED-AUTH-CNT, PA-APPROVED-AUTH-AMT e PA-DECLINED-AUTH-AMT são extraídos

11. DADO que o segmento de resumo de autorização não foi encontrado no IMS QUANDO o sistema tenta recuperar PAUTSUM0 ENTÃO a flag NFOUND-PAUT-SMRY-SEG é definida como 'N' e um novo segmento será criado durante a atualização

12. DADO que todos os dados de limite e saldo foram recuperados QUANDO o sistema implementa a lógica de decisão de autorização ENTÃO o valor disponível é calculado como: WS-AVAILABLE-AMT = PA-CREDIT-LIMIT - PA-CREDIT-BALANCE (ou ACCT-CREDIT-LIMIT - ACCT-CURR-BAL se segmento não encontrado)

13. DADO que o valor da transação é menor ou igual ao valor disponível QUANDO o sistema compara WS-TRANSACTION-AMT com WS-AVAILABLE-AMT ENTÃO a autorização é aprovada com APPROVE-AUTH = 'A', PA-RL-AUTH-RESP-CODE = '00', PA-RL-APPROVED-AMT = valor da transação e PA-RL-AUTH-RESP-REASON = '9000'

14. DADO que o valor da transação é maior que o valor disponível QUANDO o sistema compara WS-TRANSACTION-AMT com WS-AVAILABLE-AMT ENTÃO a autorização é recusada com DECLINE-AUTH = 'D', INSUFFICIENT-FUND = 'I', PA-RL-AUTH-RESP-CODE = '05', PA-RL-APPROVED-AMT = 0 e PA-RL-AUTH-RESP-REASON = '4100'

15. DADO que o cartão ou conta não foi encontrado QUANDO o sistema tenta processar a autorização ENTÃO a transação é automaticamente recusada com PA-RL-AUTH-RESP-CODE = '05', PA-RL-APPROVED-AMT = 0 e PA-RL-AUTH-RESP-REASON = '3100'

16. DADO que a resposta de autorização foi formatada QUANDO o sistema abre a fila de resposta (WS-REPLY-QNAME) e executa MQPUT1 ENTÃO a mensagem é enviada com MQMD-MSGTYPE = MQMT-REPLY, MQMD-CORRELID = WS-SAVE-CORRELID, MQMD-PERSISTENCE = MQPER-NOT-PERSISTENT e MQMD-EXPIRY = 50

17. DADO que a autorização foi aprovada QUANDO o sistema atualiza o segmento PAUTSUM0 no IMS ENTÃO PA-APPROVED-AUTH-CNT é incrementado em 1, WS-APPROVED-AMT é adicionado a PA-APPROVED-AUTH-AMT, WS-APPROVED-AMT é adicionado a PA-CREDIT-BALANCE e PA-CASH-BALANCE é zerado

18. DADO que a autorização foi recusada QUANDO o sistema atualiza o segmento PAUTSUM0 no IMS ENTÃO PA-DECLINED-AUTH-CNT é incrementado em 1 e PA-TRANSACTION-AMT é adicionado a PA-DECLINED-AUTH-AMT

19. DADO que o segmento de resumo não existia QUANDO o sistema executa a atualização ENTÃO um novo segmento PAUTSUM0 é criado com XREF-ACCT-ID em PA-ACCT-ID, XREF-CUST-ID em PA-CUST-ID, ACCT-CREDIT-LIMIT em PA-CREDIT-LIMIT e ACCT-CASH-CREDIT-LIMIT em PA-CASH-LIMIT

20. DADO que o segmento de resumo foi atualizado QUANDO o sistema executa comando DLI ISRT ENTÃO um novo segmento de detalhe de autorização (CIPAUDTY) é inserido como filho do segmento de resumo contendo: número de cartão, ID de transação, código de autorização, código de resposta, motivo da resposta, valor aprovado, data/hora, tipo de mensagem, código de processamento, categoria de comerciante, código de país do adquirente, modo de entrada POS, ID do comerciante, nome do comerciante, cidade, estado e CEP

21. DADO que uma transação foi processada QUANDO o sistema executa EXEC CICS SYNCPOINT ENTÃO a transação é confirmada, a flag IMS-PSB-NOT-SCHD é resetada para 'N' e o contador WS-MSG-PROCESSED é incrementado

22. DADO que o contador WS-MSG-PROCESSED atingiu 500 QUANDO o sistema verifica o limite de processamento ENTÃO a flag WS-LOOP-END é definida como 'E' e o loop de processamento é encerrado

23. DADO que não há mais mensagens na fila MQ QUANDO o sistema tenta ler a próxima mensagem ENTÃO a flag NO-MORE-MSG-AVAILABLE é definida como 'M' e o loop de processamento é encerrado

24. DADO que ocorreu um erro crítico de abertura da fila MQ QUANDO o sistema tenta recuperar a fila de requisição ENTÃO o código de erro (WS-COMPCODE) e código de razão (WS-REASON) são registrados no log com localização 'M001'

25. DADO que ocorreu um erro crítico de leitura de mensagem MQ QUANDO o sistema executa MQGET ENTÃO o erro é registrado no log com localização 'M003' e o processamento é interrompido

26. DADO que ocorreu um erro crítico de envio de resposta MQ QUANDO o sistema executa MQPUT1 ENTÃO o erro é registrado no log com localização 'M004' e o processamento é interrompido

27. DADO que ocorreu um erro crítico de agendamento do PSB IMS QUANDO o sistema executa DLI SCHD ENTÃO o código de retorno IMS (DIBSTAT) é registrado no log com localização 'I001'

28. DADO que ocorreu um erro crítico de leitura do segmento PAUTSUM0 QUANDO o sistema executa DLI GU ENTÃO o erro é registrado no log com localização 'I002'

29. DADO que ocorreu um erro crítico de leitura do arquivo CCXREF QUANDO o sistema executa EXEC CICS READ ENTÃO o erro é registrado no log com localização 'C001'

30. DADO que ocorreu um erro crítico de leitura do arquivo ACCTDAT QUANDO o sistema executa EXEC CICS READ ENTÃO o erro é registrado no log com localização 'C002'

31. DADO que ocorreu um erro crítico de leitura do arquivo CUSTDAT QUANDO o sistema executa EXEC CICS READ ENTÃO o erro é registrado no log com localização 'C003'

32. DADO que um cartão não foi encontrado no CCXREF QUANDO o sistema registra o aviso ENTÃO a localização 'A001' é registrada no log e o processamento continua

33. DADO que uma conta não foi encontrada no ACCTDAT QUANDO o sistema registra o aviso ENTÃO a localização 'A002' é registrada no log e o processamento continua

34. DADO que um cliente não foi encontrado no CUSTDAT QUANDO o sistema registra o aviso ENTÃO a localização 'A003' é registrada no log e o processamento continua

35. O sistema deve processar mensagens com opções MQ: MQGMO-NO-SYNCPOINT (sem sincronização), MQGMO-WAIT (aguarda mensagem), MQGMO-CONVERT (converte formato) e MQGMO-FAIL-IF-QUIESCING (falha se sistema em encerramento)

36. O sistema deve usar formato esperado MQFMT-STRING para leitura de mensagens com buffer de 500 bytes (W01-GET-BUFFER)

37. O sistema deve extrair ID de correlação (MQMD-CORRELID) para WS-SAVE-CORRELID e nome da fila de resposta (MQMD-REPLYTOQ) para WS-REPLY-QNAME de cada mensagem recebida

38. O sistema deve validar que o número de cartão possui exatamente 16 dígitos antes de consultar o arquivo CCXREF

39. O sistema deve validar que o ID de cliente possui exatamente 9 dígitos antes de consultar o arquivo CUSTDAT

40. O sistema deve validar que o ID de conta possui exatamente 11 dígitos antes de consultar o arquivo ACCTDAT

41. O sistema deve manter precisão de 2 casas decimais em todos os cálculos de valores monetários

42. O sistema deve registrar estrutura de erro padronizada contendo: ERR-LOCATION (4 caracteres), ERR-CRITICAL (flag), ERR-WARNING (flag), ERR-MQ/ERR-IMS/ERR-CICS/ERR-APP (tipo), ERR-CODE-1, ERR-CODE-2, ERR-MESSAGE e ERR-EVENT-KEY

43. O sistema deve classificar erros como críticos (M001, M003, M004, C001, C002, C003, I001, I002) ou avisos (A001, A002, A003)

44. O sistema deve interromper o processamento quando um erro crítico é detectado

45. O sistema deve continuar o processamento quando um aviso é detectado
 
 


## Cenários de Teste

1. Verificar que o programa COPAUA0C inicializa corretamente recuperando informações de trigger do MQ e abrindo a fila de requisição com permissão de leitura compartilhada quando o sistema inicia

2. Confirmar que o PSB 'PSBPAUTB' é agendado com sucesso no IMS quando o programa executa o comando DLI SCHD

3. Validar que o PSB é desagendado e reagendado quando o status retorna 'TC' (PSB-SCHEDULED-MORE-THAN-ONCE)

4. Verificar que o sistema lê até 500 mensagens da fila MQ antes de encerrar o loop de processamento

5. Confirmar que o sistema encerra o loop quando a fila MQ não possui mais mensagens disponíveis

6. Validar que uma mensagem com 18 campos delimitados por vírgula é desconstrúida corretamente usando UNSTRING

7. Verificar que o valor de transação '00000001234.56' é convertido para 1234.56 usando FUNCTION NUMVAL

8. Confirmar que o valor de transação '00000000000.00' é convertido para 0.00 usando FUNCTION NUMVAL

9. Validar que o sistema consulta o arquivo CCXREF com número de cartão como chave primária

10. Verificar que o sistema extrai XREF-CUST-ID (9 dígitos) e XREF-ACCT-ID (11 dígitos) quando o cartão é encontrado

11. Confirmar que o sistema registra aviso com localização 'A001' quando o cartão não é encontrado no CCXREF

12. Validar que o sistema consulta o arquivo ACCTDAT com ID de conta como chave

13. Verificar que o sistema extrai ACCT-CREDIT-LIMIT, ACCT-CURR-BAL e ACCT-CASH-CREDIT-LIMIT quando a conta é encontrada

14. Confirmar que o sistema registra aviso com localização 'A002' quando a conta não é encontrada no ACCTDAT

15. Validar que o sistema consulta o arquivo CUSTDAT com ID de cliente como chave

16. Verificar que o sistema registra aviso com localização 'A003' quando o cliente não é encontrado no CUSTDAT

17. Confirmar que o sistema recupera o segmento PAUTSUM0 do IMS usando DLI GU com critério ACCNTID = PA-ACCT-ID

18. Validar que o sistema extrai PA-CREDIT-LIMIT, PA-CREDIT-BALANCE, PA-APPROVED-AUTH-CNT, PA-DECLINED-AUTH-CNT, PA-APPROVED-AUTH-AMT e PA-DECLINED-AUTH-AMT quando o segmento é encontrado

19. Verificar que o sistema calcula WS-AVAILABLE-AMT = 10000.00 - 7500.00 = 3500.00 quando limite é 10000.00 e saldo é 7500.00

20. Confirmar que a transação é aprovada com PA-RL-AUTH-RESP-CODE = '00' quando WS-TRANSACTION-AMT (2000.00) <= WS-AVAILABLE-AMT (3500.00)

21. Validar que a transação é recusada com PA-RL-AUTH-RESP-CODE = '05' e PA-RL-AUTH-RESP-REASON = '4100' quando WS-TRANSACTION-AMT (5000.00) > WS-AVAILABLE-AMT (3500.00)

22. Verificar que a transação é recusada com PA-RL-AUTH-RESP-REASON = '3100' quando o cartão não é encontrado no CCXREF

23. Confirmar que a transação é recusada com PA-RL-AUTH-RESP-REASON = '3100' quando a conta não é encontrada no ACCTDAT

24. Validar que PA-RL-APPROVED-AMT = valor da transação quando a autorização é aprovada

25. Verificar que PA-RL-APPROVED-AMT = 0 quando a autorização é recusada

26. Confirmar que a resposta é formatada como string: CARD-NUM,TRANSACTION-ID,AUTH-TIME,AUTH-RESP-CODE,AUTH-RESP-REASON,APPROVED-AMT

27. Validar que a resposta é enviada para a fila MQ com MQMD-CORRELID = WS-SAVE-CORRELID

28. Verificar que MQMD-MSGTYPE = MQMT-REPLY quando a resposta é enviada

29. Confirmar que MQMD-PERSISTENCE = MQPER-NOT-PERSISTENT quando a resposta é enviada

30. Validar que MQMD-EXPIRY = 50 (50 décimos de segundo) quando a resposta é enviada

31. Verificar que PA-APPROVED-AUTH-CNT é incrementado em 1 quando uma autorização é aprovada

32. Confirmar que PA-APPROVED-AUTH-AMT é incrementado pelo valor aprovado quando uma autorização é aprovada

33. Validar que PA-CREDIT-BALANCE é incrementado pelo valor aprovado quando uma autorização é aprovada

34. Verificar que PA-CASH-BALANCE é zerado quando uma autorização é aprovada

35. Confirmar que PA-DECLINED-AUTH-CNT é incrementado em 1 quando uma autorização é recusada

36. Validar que PA-DECLINED-AUTH-AMT é incrementado pelo valor da transação quando uma autorização é recusada

37. Verificar que um novo segmento PAUTSUM0 é criado quando NFOUND-PAUT-SMRY-SEG = 'N'

38. Confirmar que XREF-ACCT-ID é movido para PA-ACCT-ID quando um novo segmento é criado

39. Validar que XREF-CUST-ID é movido para PA-CUST-ID quando um novo segmento é criado

40. Verificar que ACCT-CREDIT-LIMIT é movido para PA-CREDIT-LIMIT quando um novo segmento é criado

41. Confirmar que ACCT-CASH-CREDIT-LIMIT é movido para PA-CASH-LIMIT quando um novo segmento é criado

42. Validar que um novo segmento CIPAUDTY é inserido como filho do segmento de resumo após cada transação processada

43. Verificar que o segmento CIPAUDTY contém número de cartão, ID de transação, código de autorização e código de resposta

44. Confirmar que EXEC CICS SYNCPOINT é executado após cada transação processada

45. Validar que IMS-PSB-NOT-SCHD é resetado para 'N' após SYNCPOINT

46. Verificar que WS-MSG-PROCESSED é incrementado após cada transação processada

47. Confirmar que o loop é encerrado quando WS-MSG-PROCESSED > 500

48. Validar que o loop é encerrado quando NO-MORE-MSG-AVAILABLE = 'M'

49. Verificar que erro crítico com localização 'M001' é registrado quando MQOPEN falha

50. Confirmar que erro crítico com localização 'M003' é registrado quando MQGET falha

51. Validar que erro crítico com localização 'M004' é registrado quando MQPUT1 falha

52. Verificar que erro crítico com localização 'I001' é registrado quando DLI SCHD falha

53. Confirmar que erro crítico com localização 'I002' é registrado quando DLI GU falha

54. Validar que erro crítico com localização 'C001' é registrado quando EXEC CICS READ do CCXREF falha

55. Verificar que erro crítico com localização 'C002' é registrado quando EXEC CICS READ do ACCTDAT falha

56. Confirmar que erro crítico com localização 'C003' é registrado quando EXEC CICS READ do CUSTDAT falha

57. Validar que a estrutura de erro contém ERR-LOCATION, ERR-CRITICAL, ERR-WARNING, tipo de erro, ERR-CODE-1, ERR-CODE-2, ERR-MESSAGE e ERR-EVENT-KEY

58. Verificar que o processamento é interrompido quando um erro crítico é detectado

59. Confirmar que o processamento continua quando um aviso (A001, A002, A003) é detectado

60. Validar que o sistema trata corretamente a situação onde o segmento PAUTSUM0 não existe e a conta existe no ACCTDAT

61. Verificar que o sistema trata corretamente a situação onde tanto o segmento PAUTSUM0 quanto a conta não existem

62. Confirmar que o sistema trata corretamente a situação onde o cartão, conta e cliente não existem

63. Validar que o sistema processa corretamente uma sequência de 500 mensagens consecutivas

64. Verificar que o sistema processa corretamente uma sequência de 1 mensagem

65. Confirmar que o sistema processa corretamente uma sequência de 0 mensagens (fila vazia)

66. Validar que o sistema mantém precisão de 2 casas decimais em cálculos com valores como 1234.56 + 5678.90 = 6913.46

67. Verificar que o sistema trata corretamente valores com 0 casas decimais como 1000.00

68. Confirmar que o sistema trata corretamente valores muito pequenos como 0.01

69. Validar que o sistema trata corretamente valores muito grandes como 999999.99

70. Verificar que o ID de correlação (MQMD-CORRELID) é preservado corretamente da requisição para a resposta

71. Confirmar que o nome da fila de resposta (MQMD-REPLYTOQ) é extraído corretamente de cada mensagem

72. Validar que o sistema não processa mais de 500 mensagens mesmo que a fila contenha mais mensagens

73. Verificar que o sistema reseta corretamente as flags após cada transação processada

74. Confirmar que o sistema reseta corretamente os contadores após cada transação processada
 
 


## Diagrama
```mermaid
flowchart TD
    A["Fila MQ<br/>Requisições"] -->|MQGET| B["Programa COPAUA0C<br/>Processador de Autorização"]
    
    B -->|Extração de Dados| C["Parser de Mensagem<br/>UNSTRING"]
    C -->|18 Campos| D["Validação de Dados<br/>Cartão, Valores, IDs"]
    
    D -->|Número Cartão| E["Arquivo CCXREF<br/>Referência Cartão"]
    E -->|XREF-CUST-ID<br/>XREF-ACCT-ID| F["Consulta de Dados Mestres"]
    
    F -->|XREF-ACCT-ID| G["Arquivo ACCTDAT<br/>Dados de Conta"]
    F -->|XREF-CUST-ID| H["Arquivo CUSTDAT<br/>Dados de Cliente"]
    
    G -->|Limite e Saldo| I["Mecanismo de Decisão<br/>de Autorização"]
    H --> I
    
    B -->|DLI GU| J["IMS Database<br/>Segmento PAUTSUM0<br/>Resumo de Autorização"]
    J -->|Saldo Pendente| I
    
    I -->|Cálculo de Disponibilidade| K{"Validação<br/>de Limite"}
    
    K -->|Aprovado| L["Resposta: Código 00<br/>Motivo 9000"]
    K -->|Recusado| M["Resposta: Código 05<br/>Motivo 4100/3100"]
    
    L -->|DLI ISRT| N["IMS Database<br/>Segmento CIPAUDTY<br/>Detalhe de Autorização"]
    M -->|DLI ISRT| N
    
    L -->|Atualizar| O["IMS Database<br/>Incrementar Contadores<br/>Aprovados"]
    M -->|Atualizar| P["IMS Database<br/>Incrementar Contadores<br/>Recusados"]
    
    O -->|SYNCPOINT| Q["Confirmação CICS"]
    P -->|SYNCPOINT| Q
    
    N --> Q
    
    L -->|Formatação| R["Construção de Resposta<br/>String Delimitada"]
    M --> R
    
    R -->|MQPUT1| S["Fila MQ<br/>Respostas"]
    
    Q -->|Loop até 500<br/>ou Fila Vazia| B
    
    B -->|Erros Críticos| T["Sistema de Logging<br/>Erros e Avisos"]
    E -->|Não Encontrado| T
    G -->|Não Encontrado| T
    H -->|Não Encontrado| T
    J -->|Não Encontrado| T
    
    T -->|Registrar| U["Log de Eventos<br/>Localização de Erro"]
    
    S -->|Resposta| V["Sistema Solicitante<br/>Autorização Processada"]
    
    style A fill:#e1f5ff
    style S fill:#e1f5ff
    style V fill:#c8e6c9
    style B fill:#fff9c4
    style K fill:#ffe0b2
    style L fill:#c8e6c9
    style M fill:#ffccbc
    style T fill:#ffccbc
    style J fill:#f3e5f5
    style N fill:#f3e5f5
    style O fill:#f3e5f5
    style P fill:#f3e5f5
```
 


## Subtarefas

### Inicialização do Programa de Autorização

Responsável pela inicialização do programa COPAUA0C e configuração do ambiente de execução. O programa recupera informações de trigger do MQ (Message Queue) através do comando EXEC CICS RETRIEVE, extraindo o nome da fila de requisição (WS-REQUEST-QNAME) e dados de trigger (WS-TRIGGER-DATA). Define o intervalo de espera para processamento de mensagens em 5000 milissegundos (WS-WAIT-INTERVAL = 5000). Abre a fila de requisição do MQ com permissão de leitura compartilhada (MQOO-INPUT-SHARED). Trata erros críticos de abertura da fila registrando código de erro (WS-COMPCODE) e código de razão (WS-REASON) no log de erros com localização 'M001'. Dependências: Sistema MQ configurado, CICS disponível, fila de requisição existente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Agendamento do PSB (Program Specification Block) do IMS

Realiza o agendamento do PSB 'PSBPAUTB' necessário para acessar os segmentos de dados de autorização pendente no banco de dados IMS. Executa comando DLI SCHD para agendar o PSB. Se o PSB já estiver agendado mais de uma vez (status 'TC' - PSB-SCHEDULED-MORE-THAN-ONCE), executa TERM para desagendar e reagendar. Valida o status de retorno (DIBSTAT) comparando com códigos esperados: '  ' ou 'FW' indicam sucesso (STATUS-OK). Em caso de falha, registra erro crítico com localização 'I001' e código de retorno IMS. Dependências: IMS disponível, PSB 'PSBPAUTB' definido no catálogo IMS, banco de dados de autorização pendente acessível.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Leitura de Mensagens de Requisição do MQ

Processa mensagens de requisição de autorização da fila MQ em loop até atingir limite de 500 mensagens (WS-REQSTS-PROCESS-LIMIT = 500) ou não haver mais mensagens disponíveis. Para cada leitura, configura opções de MQ: MQGMO-NO-SYNCPOINT (sem sincronização), MQGMO-WAIT (aguarda mensagem), MQGMO-CONVERT (converte formato), MQGMO-FAIL-IF-QUIESCING (falha se sistema em encerramento). Define formato esperado como MQFMT-STRING. Chama MQGET com buffer de 500 bytes (W01-GET-BUFFER). Se sucesso (MQCC-OK), extrai ID de correlação (MQMD-CORRELID) para WS-SAVE-CORRELID e nome da fila de resposta (MQMD-REPLYTOQ) para WS-REPLY-QNAME. Se falha com razão MQRC-NO-MSG-AVAILABLE, define flag NO-MORE-MSG-AVAILABLE. Outras falhas registram erro crítico com localização 'M003'. Incrementa contador WS-MSG-PROCESSED após cada processamento bem-sucedido. Dependências: Fila MQ aberta, mensagens formatadas como string delimitada por vírgula, sincronização CICS após cada mensagem.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Extração e Análise de Dados da Mensagem de Requisição

Desconstrói a mensagem de requisição recebida do MQ usando UNSTRING com delimitador de vírgula. Extrai 18 campos: PA-RQ-AUTH-DATE, PA-RQ-AUTH-TIME, PA-RQ-CARD-NUM (16 dígitos), PA-RQ-AUTH-TYPE, PA-RQ-CARD-EXPIRY-DATE, PA-RQ-MESSAGE-TYPE, PA-RQ-MESSAGE-SOURCE, PA-RQ-PROCESSING-CODE, WS-TRANSACTION-AMT-AN (13 caracteres alfanuméricos), PA-RQ-MERCHANT-CATAGORY-CODE, PA-RQ-ACQR-COUNTRY-CODE, PA-RQ-POS-ENTRY-MODE, PA-RQ-MERCHANT-ID, PA-RQ-MERCHANT-NAME, PA-RQ-MERCHANT-CITY, PA-RQ-MERCHANT-STATE, PA-RQ-MERCHANT-ZIP, PA-RQ-TRANSACTION-ID. Converte valor de transação alfanumérico para numérico usando FUNCTION NUMVAL, armazenando em PA-RQ-TRANSACTION-AMT (formato S9(10)V99 com 2 casas decimais) e WS-TRANSACTION-AMT. Exemplo: entrada '00000001234.56' resulta em 1234.56. Dependências: Formato de mensagem consistente, valores numéricos válidos para conversão.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Leitura de Registro de Referência Cruzada de Cartão

Consulta arquivo CCXREF (referência cruzada de cartões) usando número de cartão como chave primária. Move PA-RQ-CARD-NUM para XREF-CARD-NUM (16 caracteres). Executa EXEC CICS READ com DATASET 'CCXREF  ', RIDFLD de 16 bytes, retornando CARD-XREF-RECORD. Se sucesso (DFHRESP NORMAL), define flag CARD-FOUND-XREF = 'Y' e extrai: XREF-CARD-NUM, XREF-CUST-ID (9 dígitos), XREF-ACCT-ID (11 dígitos). Se não encontrado (DFHRESP NOTFND), define CARD-NFOUND-XREF = 'N' e NFOUND-ACCT-IN-MSTR = 'N', registra aviso com localização 'A001'. Outras falhas registram erro crítico com localização 'C001'. Dependências: Arquivo CCXREF disponível em CICS, cartão deve estar cadastrado no sistema.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Leitura de Registro de Conta

Consulta arquivo ACCTDAT (dados de conta) usando ID de conta como chave. Move XREF-ACCT-ID para WS-CARD-RID-ACCT-ID (11 dígitos), depois para WS-CARD-RID-ACCT-ID-X (11 caracteres). Executa EXEC CICS READ com DATASET 'ACCTDAT ', RIDFLD de 11 bytes, retornando ACCOUNT-RECORD. Se sucesso, define FOUND-ACCT-IN-MSTR = 'Y' e extrai: ACCT-CREDIT-LIMIT (limite de crédito), ACCT-CURR-BAL (saldo atual), ACCT-CASH-CREDIT-LIMIT (limite de saque). Se não encontrado, define NFOUND-ACCT-IN-MSTR = 'N', registra aviso com localização 'A002'. Outras falhas registram erro crítico com localização 'C002'. Dependências: Arquivo ACCTDAT disponível, ID de conta válido do XREF.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Leitura de Registro de Cliente

Consulta arquivo CUSTDAT (dados de cliente) usando ID de cliente como chave. Move XREF-CUST-ID para WS-CARD-RID-CUST-ID (9 dígitos), depois para WS-CARD-RID-CUST-ID-X (9 caracteres). Executa EXEC CICS READ com DATASET 'CUSTDAT ', RIDFLD de 9 bytes, retornando CUSTOMER-RECORD. Se sucesso, define FOUND-CUST-IN-MSTR = 'Y' e extrai dados de cliente. Se não encontrado, define NFOUND-CUST-IN-MSTR = 'N', registra aviso com localização 'A003'. Outras falhas registram erro crítico com localização 'C003'. Dependências: Arquivo CUSTDAT disponível, ID de cliente válido do XREF.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Leitura de Segmento de Resumo de Autorização Pendente do IMS

Consulta banco de dados IMS para recuperar segmento de resumo de autorização pendente (PAUTSUM0) usando ID de conta como critério. Move XREF-ACCT-ID para PA-ACCT-ID. Executa comando DLI GU (Get Unique) com PCB número 1 (PAUT-PCB-NUM), segmento PAUTSUM0, cláusula WHERE (ACCNTID = PA-ACCT-ID), retornando PENDING-AUTH-SUMMARY. Se sucesso (STATUS-OK), define FOUND-PAUT-SMRY-SEG = 'Y' e extrai: PA-CREDIT-LIMIT (limite de crédito), PA-CREDIT-BALANCE (saldo de crédito utilizado), PA-APPROVED-AUTH-CNT (contador de autorizações aprovadas), PA-DECLINED-AUTH-CNT (contador de autorizações recusadas), PA-APPROVED-AUTH-AMT (valor total aprovado), PA-DECLINED-AUTH-AMT (valor total recusado). Se segmento não encontrado (SEGMENT-NOT-FOUND), define NFOUND-PAUT-SMRY-SEG = 'N'. Outras falhas registram erro crítico com localização 'I002'. Dependências: PSB agendado, banco de dados IMS acessível, segmento PAUTSUM0 definido.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Tomada de Decisão de Autorização

Implementa lógica de decisão de aprovação/recusa de transação baseada em análise de limite de crédito disponível. Inicializa com APPROVE-AUTH = 'A'. Se segmento de resumo foi encontrado (FOUND-PAUT-SMRY-SEG = 'Y'), calcula: WS-AVAILABLE-AMT = PA-CREDIT-LIMIT - PA-CREDIT-BALANCE. Exemplo: limite 10000.00 menos saldo 7500.00 resulta em 3500.00 disponível. Se WS-TRANSACTION-AMT > WS-AVAILABLE-AMT, define DECLINE-AUTH = 'D' e INSUFFICIENT-FUND = 'I'. Se segmento não encontrado mas conta existe (FOUND-ACCT-IN-MSTR = 'Y'), calcula: WS-AVAILABLE-AMT = ACCT-CREDIT-LIMIT - ACCT-CURR-BAL. Se WS-TRANSACTION-AMT > WS-AVAILABLE-AMT, recusa. Se conta não encontrada, recusa automaticamente. Define PA-RL-AUTH-RESP-CODE: '00' para aprovação, '05' para recusa. Define PA-RL-APPROVED-AMT: valor da transação se aprovado, 0 se recusado. Define PA-RL-AUTH-RESP-REASON: '3100' (cartão/conta não encontrada), '4100' (fundos insuficientes), '4200' (cartão inativo), '4300' (conta fechada), '5100' (fraude de cartão), '5200' (fraude de comerciante), '9000' (outro motivo). Formata resposta em string: CARD-NUM,TRANSACTION-ID,AUTH-TIME,AUTH-RESP-CODE,AUTH-RESP-REASON,APPROVED-AMT. Dependências: Dados de limite e saldo disponíveis, cálculo de ponto flutuante com 2 casas decimais.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Envio de Resposta de Autorização via MQ

Envia resposta de autorização para fila de resposta do MQ. Abre fila de resposta (WS-REPLY-QNAME) com MQOD-OBJECTTYPE = MQOT-Q. Configura mensagem de resposta: MQMD-MSGTYPE = MQMT-REPLY (tipo resposta), MQMD-CORRELID = WS-SAVE-CORRELID (ID de correlação da requisição), MQMD-MSGID = MQMI-NONE (novo ID), MQMD-REPLYTOQ = SPACES, MQMD-PERSISTENCE = MQPER-NOT-PERSISTENT (não persistente), MQMD-EXPIRY = 50 (50 décimos de segundo), MQMD-FORMAT = MQFMT-STRING. Configura opções: MQPMO-NO-SYNCPOINT (sem sincronização) + MQPMO-DEFAULT-CONTEXT. Chama MQPUT1 com buffer de resposta (W02-PUT-BUFFER) contendo string formatada. Se falha (WS-COMPCODE ≠ MQCC-OK), registra erro crítico com localização 'M004'. Dependências: Fila de resposta válida, ID de correlação preservado, formato de mensagem consistente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Atualização de Segmento de Resumo de Autorização no IMS

Atualiza ou cria segmento de resumo de autorização pendente (PAUTSUM0) no banco de dados IMS com dados da transação processada. Se segmento não foi encontrado (NFOUND-PAUT-SMRY-SEG = 'N'), inicializa novo segmento com INITIALIZE PENDING-AUTH-SUMMARY, move XREF-ACCT-ID para PA-ACCT-ID e XREF-CUST-ID para PA-CUST-ID. Move dados de limite de conta: ACCT-CREDIT-LIMIT para PA-CREDIT-LIMIT, ACCT-CASH-CREDIT-LIMIT para PA-CASH-LIMIT. Se autorização aprovada (AUTH-RESP-APPROVED = 'A'): incrementa PA-APPROVED-AUTH-CNT em 1, adiciona WS-APPROVED-AMT a PA-APPROVED-AUTH-AMT, adiciona WS-APPROVED-AMT a PA-CREDIT-BALANCE (aumenta saldo utilizado), zera PA-CASH-BALANCE. Se recusada (AUTH-RESP-DECLINED = 'D'): incrementa PA-DECLINED-AUTH-CNT em 1, adiciona PA-TRANSACTION-AMT a PA-DECLINED-AUTH-AMT. Exemplo: se limite 10000.00, saldo anterior 5000.00, transação aprovada 2000.00, novo saldo = 5000.00 + 2000.00 = 7000.00. Dependências: PSB agendado, segmento PAUTSUM0 definido no IMS, dados de conta válidos.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Inserção de Registro de Detalhe de Autorização no IMS

Insere novo segmento de detalhe de autorização pendente (CIPAUDTY - PENDING-AUTH-DETAILS) como filho do segmento de resumo no banco de dados IMS. Segmento contém informações detalhadas da transação: número de cartão, ID de transação, código de autorização, código de resposta, motivo da resposta, valor aprovado, data/hora, tipo de mensagem, código de processamento, categoria de comerciante, código de país do adquirente, modo de entrada POS, ID do comerciante, nome do comerciante, cidade, estado, CEP. Executa comando DLI ISRT (Insert) para adicionar segmento como filho do segmento de resumo já recuperado. Dependências: Segmento de resumo (PAUTSUM0) já recuperado ou criado, PSB agendado, banco de dados IMS acessível.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Processamento em Loop de Múltiplas Requisições

Implementa loop de processamento contínuo de requisições de autorização com limite de segurança. Loop continua enquanto NO-MORE-MSG-AVAILABLE = 'M' (mais mensagens) E WS-LOOP-END ≠ 'E' (não fim de loop). Para cada iteração: executa extração de mensagem, processamento de autorização, envio de resposta, atualização de banco de dados. Após cada ciclo, executa EXEC CICS SYNCPOINT para confirmar transação. Reseta flag IMS-PSB-NOT-SCHD = 'N' após sincronização. Incrementa WS-MSG-PROCESSED. Se WS-MSG-PROCESSED > WS-REQSTS-PROCESS-LIMIT (500), define WS-LOOP-END = 'E' para encerrar loop. Caso contrário, tenta ler próxima mensagem. Limite de 500 mensagens previne consumo excessivo de recursos e permite reinicialização periódica. Dependências: Sincronização CICS disponível, contador de mensagens monitorado.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 

### Tratamento e Registro de Erros

Implementa mecanismo centralizado de logging de erros com classificação por severidade e tipo. Estrutura de erro contém: ERR-LOCATION (código de localização 4 caracteres: M=MQ, I=IMS, C=CICS, A=Aplicação), ERR-CRITICAL (flag crítico), ERR-WARNING (flag aviso), ERR-MQ/ERR-IMS/ERR-CICS/ERR-APP (tipo de erro), ERR-CODE-1 (código de erro primário), ERR-CODE-2 (código de erro secundário), ERR-MESSAGE (descrição), ERR-EVENT-KEY (chave do evento, ex: número de cartão). Erros críticos (M001, M003, M004, C001, C002, C003, I001, I002) indicam falhas de sistema que impedem processamento. Erros de aviso (A001, A002, A003) indicam dados não encontrados mas processamento continua. Exemplo: se MQGET falha com MQCC-FAILED, registra: ERR-LOCATION='M003', ERR-CRITICAL=TRUE, ERR-MQ=TRUE, ERR-CODE-1=MQCC-FAILED, ERR-MESSAGE='FAILED TO READ REQUEST MQ'. Dependências: Sistema de logging disponível, estrutura de erro padronizada.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUA0C" class="badge">COPAUA0C</a>
</div>
 
 
 