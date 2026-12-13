# Atualização Completa de Dados de Conta de Cartão de Crédito

## História de Usuário
Como um operador de atendimento ao cliente, eu quero atualizar os dados de uma conta de cartão de crédito e seus dados de cliente associados, para que as informações da conta permaneçam precisas e atualizadas no sistema.


## Critérios de Aceitação

1. DADO que o operador está na tela inicial de busca de conta QUANDO o operador insere um ID de conta válido ENTÃO o sistema busca e exibe os dados da conta e cliente nos arquivos ACCTDAT, CUSTDAT e CARDXREF

2. DADO que os dados da conta foram recuperados QUANDO o operador modifica um ou mais campos de dados ENTÃO o sistema detecta as mudanças comparando valores antigos com novos e define a flag WS-DATACHANGED-FLAG como '1'

3. DADO que o operador inseriu dados modificados QUANDO o sistema valida os campos de entrada ENTÃO todos os campos numéricos (limite de crédito, saldo, ciclos de crédito/débito) são validados com FUNCTION TEST-NUMVAL-C e convertidos com FUNCTION NUMVAL-C no formato S9(10)V99

4. DADO que campos de entrada foram recebidos QUANDO o sistema processa os dados ENTÃO campos em branco ou marcados com '*' são convertidos para LOW-VALUES e datas em formato CCYYMMDD são separadas em componentes de ano, mês e dia

5. DADO que o sistema está validando dados de entrada QUANDO o status ativo da conta é processado ENTÃO o sistema valida se o valor é 'Y' ou 'N', caso contrário sinaliza FLG-ACCT-STATUS-NOT-OK com valor '0'

6. DADO que o sistema está validando dados de entrada QUANDO campos de limite de crédito ou limite de crédito em dinheiro são processados ENTÃO o sistema valida se são números válidos com até 10 dígitos inteiros e 2 casas decimais, sinalizando FLG-CRED-LIMIT-BLANK com 'B' se em branco ou FLG-CRED-LIMIT-NOT-OK com '0' se inválido

7. DADO que o sistema está validando dados de entrada QUANDO campos de saldo atual ou ciclos de crédito/débito são processados ENTÃO o sistema valida o formato numérico S9(10)V99, sinalizando flags apropriadas (FLG-CURR-BAL-BLANK, FLG-CURR-BAL-NOT-OK, etc.)

8. DADO que o sistema está validando dados de entrada QUANDO campos de data (abertura, expiração, reemissão) são processados ENTÃO o sistema valida cada componente (ano, mês, dia) separadamente, verificando se mês está entre 01-12 e dia entre 01-31, sinalizando FLG-OPEN-YEAR-ISVALID, FLG-OPEN-MONTH-ISVALID, FLG-OPEN-DAY-ISVALID, etc.

9. DADO que o sistema está validando dados de entrada QUANDO campos de nome (primeiro, meio, último) são processados ENTÃO o sistema valida se contêm apenas caracteres alfabéticos e espaços usando INSPECT REPLACING, sinalizando FLG-FIRST-NAME-ISVALID, FLG-MIDDLE-NAME-ISVALID, FLG-LAST-NAME-ISVALID

10. DADO que o sistema está validando dados de entrada QUANDO campos de endereço são processados ENTÃO o sistema valida linhas de endereço, cidade, estado, CEP e país como alfanuméricos

11. DADO que o sistema está validando dados de entrada QUANDO números de telefone são processados ENTÃO o sistema valida o formato US (XXX)XXX-XXXX com três componentes numéricos (3 dígitos, 3 dígitos, 4 dígitos), sinalizando FLG-PHONE-NUM-1A-ISVALID, FLG-PHONE-NUM-1B-ISVALID, FLG-PHONE-NUM-1C-ISVALID para primeiro telefone e equivalentes para segundo

12. DADO que o sistema está validando dados de entrada QUANDO SSN (Social Security Number) é processado ENTÃO o sistema valida o formato XXX-XX-XXXX, verificando se a primeira parte não é 0, 666 ou 900-999 (INVALID-SSN-PART1), e se segunda e terceira partes são numéricas

13. DADO que o sistema está validando dados de entrada QUANDO data de nascimento é processada ENTÃO o sistema valida ano, mês (01-12) e dia (01-31) com sinalizadores separados

14. DADO que o sistema está validando dados de entrada QUANDO pontuação FICO é processada ENTÃO o sistema valida se está entre 300 e 850, sinalizando FLG-FICO-SCORE-ISVALID ou FLG-FICO-SCORE-NOT-OK

15. DADO que o sistema está validando dados de entrada QUANDO ID da Conta EFT é processado ENTÃO o sistema valida se é alfanumérico

16. DADO que nenhuma mudança foi detectada entre dados antigos e novos QUANDO o operador tenta confirmar as alterações ENTÃO o sistema exibe mensagem de erro 'No change detected with respect to values fetched.' (NO-CHANGES-DETECTED) e mantém WS-DATACHANGED-FLAG como '0'

17. DADO que todas as validações foram bem-sucedidas QUANDO o operador pressiona F5 para confirmar ENTÃO o sistema executa CICS READ com FOR UPDATE para bloquear os registros de conta e cliente

18. DADO que o sistema tenta bloquear registros para atualização QUANDO o bloqueio é bem-sucedido ENTÃO os registros são mantidos bloqueados até que SYNCPOINT seja executado

19. DADO que o sistema tenta bloquear registros para atualização QUANDO o bloqueio falha (registro já bloqueado por outro usuário) ENTÃO o sistema exibe mensagem de erro 'Could not lock account record for update' (COULD-NOT-LOCK-ACCT-FOR-UPDATE) ou 'Could not lock customer record for update' (COULD-NOT-LOCK-CUST-FOR-UPDATE) e define flag ACUP-CHANGES-OKAYED-LOCK-ERROR com valor 'L'

20. DADO que os registros foram bloqueados com sucesso QUANDO o sistema executa CICS REWRITE para atualizar o registro de conta ENTÃO o registro é atualizado com novos valores: ID da conta, status ativo, saldo atual (S9(10)V99), limite de crédito (S9(10)V99), limite de crédito em dinheiro (S9(10)V99), datas (CCYYMMDD), crédito/débito do ciclo atual (S9(10)V99) e ID do grupo

21. DADO que os registros foram bloqueados com sucesso QUANDO o sistema executa CICS REWRITE para atualizar o registro de cliente ENTÃO o registro é atualizado com novos valores: ID do cliente, nomes, linhas de endereço, estado, país, CEP, números de telefone, SSN (9(09)), ID de governo, data de nascimento (CCYYMMDD), ID da conta EFT, indicador de titular principal e pontuação FICO (9(03))

22. DADO que a atualização foi bem-sucedida QUANDO o sistema executa CICS SYNCPOINT ENTÃO a transação é confirmada, bloqueios são liberados e mensagem 'Changes committed to database' (CONFIRM-UPDATE-SUCCESS) é exibida com flag ACUP-CHANGES-OKAYED-AND-DONE definida como 'C'

23. DADO que a atualização falha durante a escrita QUANDO o sistema detecta o erro ENTÃO a flag ACUP-CHANGES-OKAYED-BUT-FAILED é definida como 'F' e mensagem 'Update of record failed' (LOCKED-BUT-UPDATE-FAILED) é exibida

24. DADO que uma operação CICS falha QUANDO o sistema captura códigos de resposta (RESP) e razão (RESP2) ENTÃO uma mensagem de erro detalhada é construída em WS-FILE-ERROR-MESSAGE incluindo nome da operação, arquivo, código RESP e RESP2

25. DADO que um erro NOTFND ocorre QUANDO o sistema tenta ler um arquivo ENTÃO mensagens específicas são exibidas como 'Did not find this account in account card xref file' (DID-NOT-FIND-ACCT-IN-CARDXREF), 'Did not find this account in account master file' (DID-NOT-FIND-ACCT-IN-ACCTDAT) ou 'Did not find associated customer in master file' (DID-NOT-FIND-CUST-IN-CUSTDAT)

26. DADO que um erro LOCKED ocorre QUANDO o sistema tenta bloquear um registro ENTÃO mensagem 'Could not lock account record for update' é exibida

27. DADO que um abend ocorre QUANDO o sistema executa EXEC CICS HANDLE ABEND ENTÃO a rotina ABEND-ROUTINE é acionada para logging e tratamento gracioso

28. DADO que dados foram recuperados com sucesso QUANDO o sistema formata dados para exibição ENTÃO valores numéricos são convertidos usando máscara +ZZZ,ZZZ,ZZZ.99 para valores monetários, datas como CCYYMMDD ou CCYY-MM-DD, SSN como XXX-XX-XXXX, telefones como (XXX)XXX-XXXX, FICO como 3 dígitos

29. DADO que dados foram recuperados com sucesso QUANDO o sistema envia a tela ao usuário ENTÃO EXEC CICS SEND MAP é executado para enviar mapa CACTUPA com mensagem 'Details of selected account shown above' (FOUND-ACCOUNT-DATA)

30. DADO que o sistema aguarda entrada do usuário QUANDO a tela é exibida ENTÃO mensagem 'Update account details presented above.' (PROMPT-FOR-CHANGES) é exibida

31. DADO que validação foi bem-sucedida QUANDO o sistema aguarda confirmação ENTÃO mensagem 'Changes validated.Press F5 to save' (PROMPT-FOR-CONFIRMATION) é exibida

32. DADO que validação falha QUANDO o sistema detecta erro de entrada ENTÃO mensagem de erro apropriada é exibida em WS-RETURN-MSG (até 75 caracteres)

33. DADO que o operador pressiona F3 QUANDO o sistema detecta a ação ENTÃO o programa transfere controle para programa chamador (armazenado em CDEMO-FROM-PROGRAM) ou menu principal (LIT-MENUPGM = 'COMEN01C') usando EXEC CICS XCTL

34. DADO que o operador seleciona opção para atualizar cartões QUANDO o sistema detecta a ação ENTÃO o programa transfere controle para COCRDUPC usando EXEC CICS XCTL

35. DADO que o operador navega entre telas QUANDO o sistema mantém contexto ENTÃO dados são preservados em CARDDEMO-COMMAREA e WS-THIS-PROGCOMMAREA entre transações

36. DADO que o programa é iniciado QUANDO nenhum dado foi recuperado ENTÃO estado é ACUP-DETAILS-NOT-FETCHED e tela de busca de conta CACTUPA é exibida

37. DADO que ID de conta válido foi inserido QUANDO o sistema busca dados ENTÃO estado muda para ACUP-SHOW-DETAILS e dados são exibidos

38. DADO que operador modifica dados QUANDO o sistema detecta mudanças ENTÃO estado muda para ACUP-CHANGES-MADE

39. DADO que dados são validados QUANDO há erros de validação ENTÃO estado é ACUP-CHANGES-NOT-OK e mensagens de erro são exibidas

40. DADO que dados são validados com sucesso QUANDO operador não confirmou ainda ENTÃO estado é ACUP-CHANGES-OK-NOT-CONFIRMED e mensagem de confirmação é exibida

41. DADO que operador pressiona F5 QUANDO confirmação é recebida ENTÃO estado muda para ACUP-CHANGES-OKAYED-AND-DONE ou ACUP-CHANGES-OKAYED-BUT-FAILED dependendo do resultado da atualização
 
 


## Cenários de Teste

1. Verificar que o sistema busca dados da conta corretamente quando um ID de conta válido é fornecido e os registros existem em ACCTDAT, CUSTDAT e CARDXREF

2. Confirmar que o sistema exibe mensagem de erro 'Did not find this account in account card xref file' quando o ID de conta não existe em CARDXREF

3. Confirmar que o sistema exibe mensagem de erro 'Did not find this account in account master file' quando o ID de conta não existe em ACCTDAT

4. Confirmar que o sistema exibe mensagem de erro 'Did not find associated customer in master file' quando o ID do cliente não existe em CUSTDAT

5. Validar que o sistema detecta mudanças quando o operador modifica o limite de crédito de 5000.00 para 7500.00 e define WS-DATACHANGED-FLAG como '1'

6. Validar que o sistema não permite atualização quando nenhuma mudança é detectada e exibe mensagem 'No change detected with respect to values fetched.'

7. Validar que o sistema rejeita status ativo da conta com valor diferente de 'Y' ou 'N' e sinaliza FLG-ACCT-STATUS-NOT-OK com '0'

8. Validar que o sistema aceita limite de crédito '10000.50' como válido, converte usando NUMVAL-C e armazena como 10000.50

9. Validar que o sistema rejeita limite de crédito 'ABC' como inválido e sinaliza FLG-CRED-LIMIT-NOT-OK com '0'

10. Validar que o sistema sinaliza FLG-CRED-LIMIT-BLANK com 'B' quando limite de crédito está em branco

11. Validar que o sistema rejeita saldo atual com mais de 10 dígitos inteiros ou mais de 2 casas decimais

12. Validar que o sistema rejeita data de abertura com mês fora do intervalo 01-12 e sinaliza FLG-OPEN-MONTH-ISVALID

13. Validar que o sistema rejeita data de abertura com dia fora do intervalo 01-31 e sinaliza FLG-OPEN-DAY-ISVALID

14. Validar que o sistema rejeita nome com caracteres numéricos ou especiais e sinaliza FLG-FIRST-NAME-ISVALID

15. Validar que o sistema aceita nome com apenas caracteres alfabéticos e espaços

16. Validar que o sistema rejeita número de telefone com formato diferente de (XXX)XXX-XXXX

17. Validar que o sistema rejeita SSN com primeira parte igual a 0, 666 ou 900-999

18. Validar que o sistema rejeita SSN com segunda ou terceira parte não numérica

19. Validar que o sistema rejeita pontuação FICO menor que 300 ou maior que 850

20. Validar que o sistema aceita pontuação FICO entre 300 e 850

21. Validar que o sistema bloqueia registros com FOR UPDATE quando operador pressiona F5

22. Validar que o sistema exibe mensagem 'Could not lock account record for update' quando bloqueio falha

23. Validar que o sistema exibe mensagem 'Could not lock customer record for update' quando bloqueio de cliente falha

24. Validar que o sistema define ACUP-CHANGES-OKAYED-LOCK-ERROR como 'L' quando bloqueio falha

25. Validar que o sistema atualiza registro de conta com todos os campos novos após bloqueio bem-sucedido

26. Validar que o sistema atualiza registro de cliente com todos os campos novos após bloqueio bem-sucedido

27. Validar que o sistema executa SYNCPOINT após atualização bem-sucedida

28. Validar que o sistema libera bloqueios após SYNCPOINT

29. Validar que o sistema exibe mensagem 'Changes committed to database' após atualização bem-sucedida

30. Validar que o sistema define ACUP-CHANGES-OKAYED-AND-DONE como 'C' após atualização bem-sucedida

31. Validar que o sistema exibe mensagem 'Update of record failed' quando REWRITE falha

32. Validar que o sistema define ACUP-CHANGES-OKAYED-BUT-FAILED como 'F' quando atualização falha

33. Validar que o sistema captura RESP e RESP2 de operações CICS que falham

34. Validar que o sistema constrói mensagem de erro detalhada em WS-FILE-ERROR-MESSAGE com nome da operação, arquivo, RESP e RESP2

35. Validar que o sistema formata limite de crédito com máscara +ZZZ,ZZZ,ZZZ.99 para exibição

36. Validar que o sistema formata saldo com máscara +ZZZ,ZZZ,ZZZ.99 para exibição

37. Validar que o sistema formata data como CCYY-MM-DD para exibição

38. Validar que o sistema formata SSN como XXX-XX-XXXX para exibição

39. Validar que o sistema formata número de telefone como (XXX)XXX-XXXX para exibição

40. Validar que o sistema formata pontuação FICO como 3 dígitos para exibição

41. Validar que o sistema envia mapa CACTUPA com EXEC CICS SEND MAP após recuperar dados

42. Validar que o sistema exibe mensagem 'Details of selected account shown above' após recuperar dados com sucesso

43. Validar que o sistema exibe mensagem 'Update account details presented above.' quando aguardando entrada do usuário

44. Validar que o sistema exibe mensagem 'Changes validated.Press F5 to save' após validação bem-sucedida

45. Validar que o sistema transfere controle para programa chamador quando F3 é pressionado

46. Validar que o sistema transfere controle para menu principal 'COMEN01C' quando F3 é pressionado e não há programa chamador

47. Validar que o sistema transfere controle para 'COCRDUPC' quando operador seleciona atualizar cartões

48. Validar que o sistema preserva contexto em CARDDEMO-COMMAREA entre transações

49. Validar que o sistema preserva contexto em WS-THIS-PROGCOMMAREA entre transações

50. Validar que o sistema exibe tela de busca de conta quando programa é iniciado

51. Validar que o sistema exibe dados da conta quando ID válido é fornecido

52. Validar que o sistema detecta mudanças quando operador modifica qualquer campo

53. Validar que o sistema valida todos os campos antes de permitir confirmação

54. Validar que o sistema exibe mensagens de erro apropriadas para cada tipo de validação falha

55. Validar que o sistema converte campos em branco para LOW-VALUES durante recebimento de dados

56. Validar que o sistema converte campos marcados com '*' para LOW-VALUES durante recebimento de dados

57. Validar que o sistema separa datas em componentes de ano, mês e dia durante recebimento de dados

58. Validar que o sistema utiliza FUNCTION TEST-NUMVAL-C para validar campos numéricos antes de conversão

59. Validar que o sistema utiliza FUNCTION NUMVAL-C para converter strings numéricas válidas

60. Validar que o sistema mantém dois conjuntos de dados (ACUP-OLD-DETAILS e ACUP-NEW-DETAILS) para comparação

61. Validar que o sistema compara campo a campo entre dados antigos e novos

62. Validar que o sistema define WS-DATACHANGED-FLAG como '1' quando qualquer campo difere

63. Validar que o sistema define WS-DATACHANGED-FLAG como '0' quando nenhuma mudança é detectada

64. Validar que o sistema armazena dados recuperados em ACUP-OLD-DETAILS para comparação posterior

65. Validar que o sistema utiliza EXEC CICS READ com LOCK para preparar registros para atualização

66. Validar que o sistema trata erro NOTOPEN como 'Error reading Card Data File'

67. Validar que o sistema trata erro INVREQ como requisição inválida

68. Validar que o sistema executa ABEND-ROUTINE quando abend ocorre

69. Validar que o sistema armazena mensagens de erro em WS-RETURN-MSG (até 75 caracteres)

70. Validar que o sistema exibe mensagens de erro na tela no campo CCARD-ERROR-MSG

71. Validar que o sistema utiliza copybook COTTL01Y para exibir títulos de tela

72. Validar que o sistema utiliza copybook CSMSG01Y para mensagens comuns

73. Validar que o sistema utiliza copybook CSUTLDWY para validação de datas

74. Validar que o sistema utiliza copybook CSLKPCDY para códigos de área telefônica

75. Validar que o sistema utiliza copybook CVACT01Y para layout de conta

76. Validar que o sistema utiliza copybook CVCUS01Y para layout de cliente

77. Validar que o sistema utiliza copybook CVACT03Y para layout de referência cruzada

78. Validar que o sistema utiliza copybook COCOM01Y para definição de commarea

79. Validar que o sistema recebe dados através de EXEC CICS RECEIVE MAP

80. Validar que o sistema utiliza mapa COACTUP para estrutura de dados

81. Validar que o sistema utiliza copybook CACTUPAI para definição de campos de entrada

82. Validar que o sistema valida ID da conta como número não zero de 11 dígitos

83. Validar que o sistema exibe mensagem 'Account number must be a non zero 11 digit number' quando validação falha

84. Validar que o sistema mantém estado através de múltiplas transações

85. Validar que o sistema permite múltiplas tentativas de edição antes de confirmação final

86. Validar que o sistema impede atualização simultânea por múltiplos usuários através de bloqueio pessimista
 
 


## Diagrama
```mermaid
flowchart TD
    A["Operador de Atendimento"] -->|Insere ID da Conta| B["Interface de Busca<br/>CACTUPA"]
    
    B -->|Requisição de Leitura| C["Camada de Acesso<br/>a Dados"]
    
    C -->|READ| D["Arquivo CARDXREF<br/>Referência Cruzada"]
    C -->|READ| E["Arquivo ACCTDAT<br/>Dados da Conta"]
    C -->|READ| F["Arquivo CUSTDAT<br/>Dados do Cliente"]
    
    D -->|Validação| G["Validador de<br/>Existência de Registros"]
    E -->|Validação| G
    F -->|Validação| G
    
    G -->|Dados Recuperados| H["Armazenador de<br/>Contexto"]
    H -->|Exibe Dados| B
    
    B -->|Operador Modifica Campos| I["Detector de<br/>Mudanças"]
    
    I -->|Compara Antigos vs Novos| J["Validador de<br/>Campos"]
    
    J -->|Valida Numéricos| K["Validador Numérico<br/>TEST-NUMVAL-C"]
    J -->|Valida Datas| L["Validador de Datas<br/>Componentes AAAA-MM-DD"]
    J -->|Valida Nomes| M["Validador Alfabético<br/>Caracteres e Espaços"]
    J -->|Valida Telefones| N["Validador de Formato<br/>XXX-XXX-XXXX"]
    J -->|Valida SSN| O["Validador SSN<br/>Regras Especiais"]
    J -->|Valida FICO| P["Validador FICO<br/>300-850"]
    
    K -->|Resultado| Q["Agregador de<br/>Validações"]
    L -->|Resultado| Q
    M -->|Resultado| Q
    N -->|Resultado| Q
    O -->|Resultado| Q
    P -->|Resultado| Q
    
    Q -->|Validações OK| R["Gerenciador de<br/>Confirmação"]
    Q -->|Erros Detectados| S["Exibidor de<br/>Mensagens de Erro"]
    S -->|Mensagens| B
    
    R -->|Operador Pressiona F5| T["Gerenciador de<br/>Bloqueio CICS"]
    
    T -->|READ FOR UPDATE| U["Bloqueador de<br/>Registros"]
    
    U -->|Bloqueio Bem-sucedido| V["Executor de<br/>Atualização REWRITE"]
    U -->|Bloqueio Falha| W["Tratador de<br/>Erro de Bloqueio"]
    
    W -->|Mensagem LOCKED| B
    
    V -->|REWRITE ACCTDAT| E
    V -->|REWRITE CUSTDAT| F
    
    V -->|Sucesso| X["Executor de<br/>SYNCPOINT"]
    V -->|Falha| Y["Tratador de<br/>Erro de Atualização"]
    
    Y -->|Mensagem de Erro| B
    
    X -->|Confirma Transação| Z["Liberador de<br/>Bloqueios"]
    Z -->|Mensagem de Sucesso| B
    
    B -->|F3 - Sair| AA["Controlador de<br/>Navegação"]
    B -->|Atualizar Cartões| AA
    
    AA -->|XCTL| AB["Programa Destino<br/>ou Menu Principal"]
    
    H -->|Preserva Contexto| AC["COMMAREA<br/>Compartilhada"]
    AC -->|Mantém Estado| H
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style C fill:#f3e5f5
    style E fill:#e8f5e9
    style F fill:#e8f5e9
    style D fill:#e8f5e9
    style Z fill:#c8e6c9
    style AB fill:#ffccbc
```
 


## Subtarefas

### Recebimento e Validação de Entrada de Dados da Tela

Este subtask é responsável por receber os dados inseridos pelo usuário através da tela de atualização de conta (CACTUPAI) e validar a integridade dos dados de entrada. O componente recebe múltiplos campos de dados da conta e do cliente através do mapa CICS (COACTUP). Os dados recebidos incluem: ID da conta (ACCTSIDI), status ativo da conta (ACSTTUSI), limite de crédito (ACRDLIMI), limite de crédito em dinheiro (ACSHLIMI), saldo atual (ACURBALI), crédito do ciclo atual (ACRCYCRI), débito do ciclo atual (ACRCYDBI), datas de abertura/expiração/reemissão, dados do cliente (nome, endereço, telefone, SSN, data de nascimento, pontuação FICO). O programa trata campos em branco ou marcados com '*' como valores não fornecidos, convertendo-os para LOW-VALUES. Para campos numéricos como limite de crédito, saldo e ciclos de crédito/débito, o programa utiliza a função FUNCTION TEST-NUMVAL-C para validar se a string contém um número válido antes de converter usando FUNCTION NUMVAL-C. Exemplo: se o usuário inserir '10000.50' no campo de limite de crédito (ACRDLIMI), o programa valida se TEST-NUMVAL-C retorna 0 (válido) e então calcula ACUP-NEW-CREDIT-LIMIT-N = NUMVAL-C('10000.50'), resultando em 10000.50. Se o teste retornar um valor diferente de 0, o campo é considerado inválido e mantido como LOW-VALUES. O programa também trata datas em formato CCYYMMDD, separando-as em componentes de ano, mês e dia para validação posterior. Dependências: recebe dados através do EXEC CICS RECEIVE MAP, depende do mapa COACTUP para estrutura de dados, utiliza copybooks CACTUPAI para definição de campos de entrada.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>
</div>
 

### Edição e Validação de Dados de Entrada

Este subtask implementa regras de validação complexas para todos os campos de entrada da conta e cliente. O programa valida: (1) Status Ativo da Conta: deve ser 'Y' ou 'N', caso contrário sinaliza FLG-ACCT-STATUS-NOT-OK com valor '0'; (2) Limite de Crédito: deve ser um número válido com até 10 dígitos inteiros e 2 casas decimais (formato S9(10)V99), se em branco sinaliza FLG-CRED-LIMIT-BLANK com 'B', se inválido sinaliza FLG-CRED-LIMIT-NOT-OK com '0'; (3) Limite de Crédito em Dinheiro: mesma validação do limite de crédito, sinalizando FLG-CASH-CREDIT-LIMIT-BLANK ou FLG-CASH-CREDIT-LIMIT-NOT-OK; (4) Saldo Atual: validação numérica S9(10)V99, sinalizando FLG-CURR-BAL-BLANK ou FLG-CURR-BAL-NOT-OK; (5) Crédito do Ciclo Atual e Débito do Ciclo Atual: mesma validação numérica; (6) Datas (Abertura, Expiração, Reemissão): cada data é validada em três componentes (ano, mês, dia) com sinalizadores separados (FLG-OPEN-YEAR-ISVALID, FLG-OPEN-MONTH-ISVALID, FLG-OPEN-DAY-ISVALID, etc.). Mês deve estar entre 01-12, dia entre 01-31; (7) Dados do Cliente - Nomes (Primeiro, Meio, Último): apenas caracteres alfabéticos e espaços permitidos, validados com INSPECT REPLACING, sinalizando FLG-FIRST-NAME-ISVALID, FLG-MIDDLE-NAME-ISVALID, FLG-LAST-NAME-ISVALID; (8) Endereço: linhas de endereço, cidade, estado, CEP e país validados como alfanuméricos; (9) Números de Telefone: validação de formato US (XXX)XXX-XXXX com três componentes numéricos (3 dígitos, 3 dígitos, 4 dígitos), sinalizando FLG-PHONE-NUM-1A-ISVALID, FLG-PHONE-NUM-1B-ISVALID, FLG-PHONE-NUM-1C-ISVALID para primeiro telefone e equivalentes para segundo; (10) SSN (Social Security Number): validação em três partes (XXX-XX-XXXX), primeira parte não pode ser 0, 666 ou 900-999 (INVALID-SSN-PART1), segunda e terceira partes devem ser numéricas; (11) Data de Nascimento: validação de ano, mês (01-12) e dia (01-31) com sinalizadores separados; (12) Pontuação FICO: deve estar entre 300 e 850 (FICO-RANGE-IS-VALID), sinalizando FLG-FICO-SCORE-ISVALID ou FLG-FICO-SCORE-NOT-OK; (13) ID da Conta EFT: validação alfanumérica. Todas as validações utilizam flags de status (LOW-VALUES para válido, '0' para inválido, 'B' para em branco) para rastreamento. Dependências: utiliza copybooks CSUTLDWY para validação de datas, CSLKPCDY para códigos de área telefônica, funções COBOL INSPECT para validação de caracteres.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>
</div>
 

### Comparação de Dados Antigos e Novos para Detecção de Mudanças

Este subtask compara os dados originais (armazenados em ACUP-OLD-DETAILS) com os dados modificados (em ACUP-NEW-DETAILS) para determinar se houve alterações. O programa mantém dois conjuntos de dados: ACUP-OLD-ACCT-DATA contendo ID da conta, status ativo, saldo atual, limite de crédito, limite de crédito em dinheiro, datas de abertura/expiração/reemissão, crédito/débito do ciclo atual e ID do grupo; ACUP-OLD-CUST-DATA contendo ID do cliente, nomes (primeiro, meio, último), linhas de endereço, estado, país, CEP, números de telefone, SSN, ID de governo, data de nascimento, ID da conta EFT, indicador de titular principal e pontuação FICO. A comparação é feita campo a campo, e se qualquer campo diferir entre os valores antigos e novos, a flag WS-DATACHANGED-FLAG é definida como '1' (CHANGE-HAS-OCCURRED). Se nenhuma mudança for detectada, a flag permanece '0' (NO-CHANGES-FOUND) e uma mensagem de erro é exibida: 'No change detected with respect to values fetched.' (NO-CHANGES-DETECTED). Este mecanismo previne atualizações desnecessárias no banco de dados e garante que o usuário tenha realmente modificado algo antes de confirmar. Exemplo: se o usuário recebeu a conta com limite de crédito de 5000.00 (ACUP-OLD-CREDIT-LIMIT-N = 5000.00) e modifica para 7500.00 (ACUP-NEW-CREDIT-LIMIT-N = 7500.00), a comparação detecta a diferença e define CHANGE-HAS-OCCURRED. Dependências: depende dos dados carregados em ACUP-OLD-DETAILS durante a busca inicial da conta, utiliza WS-DATACHANGED-FLAG para rastreamento de estado.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>
</div>
 

### Busca e Recuperação de Dados de Conta do Banco de Dados

Este subtask é responsável por buscar os dados da conta e cliente no banco de dados usando o ID da conta fornecido pelo usuário. O programa executa múltiplas operações de leitura de arquivo: (1) Leitura do arquivo de referência cruzada de cartões (CARDXREF ou CXACAIX) usando o ID da conta como chave para localizar o ID do cliente associado. Se a leitura falhar ou o registro não for encontrado, a flag WS-CUST-MASTER-READ-FLAG não é definida como FOUND-CUST-IN-MASTER e uma mensagem de erro é exibida: 'Did not find this account in account card xref file' (DID-NOT-FIND-ACCT-IN-CARDXREF); (2) Leitura do arquivo mestre de conta (ACCTDAT) usando o ID da conta para recuperar dados da conta como status ativo, saldo atual, limite de crédito, limite de crédito em dinheiro, datas de abertura/expiração/reemissão, crédito/débito do ciclo atual e ID do grupo. Se não encontrado, exibe: 'Did not find this account in account master file' (DID-NOT-FIND-ACCT-IN-ACCTDAT); (3) Leitura do arquivo mestre de cliente (CUSTDAT) usando o ID do cliente obtido na etapa anterior para recuperar dados do cliente como nomes, endereço, telefones, SSN, data de nascimento, pontuação FICO, ID da conta EFT e indicador de titular principal. Se não encontrado, exibe: 'Did not find associated customer in master file' (DID-NOT-FIND-CUST-IN-CUSTDAT). Os dados recuperados são armazenados em ACUP-OLD-DETAILS para comparação posterior. O programa utiliza EXEC CICS READ com opções de LOCK para preparar os registros para atualização posterior. Dependências: utiliza CICS file operations (READ), depende de arquivos ACCTDAT, CUSTDAT, CARDXREF/CXACAIX, utiliza WS-XREF-RID para armazenar dados de referência cruzada, utiliza copybooks CVACT01Y (layout de conta), CVCUS01Y (layout de cliente), CVACT03Y (layout de referência cruzada).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>
</div>
 

### Bloqueio de Registros para Atualização Segura

Este subtask implementa o mecanismo de bloqueio pessimista para garantir que os registros de conta e cliente não sejam modificados por outros usuários durante o processo de atualização. Quando o usuário confirma as alterações (pressionando F5), o programa executa operações CICS READ com a opção FOR UPDATE para bloquear os registros de conta e cliente. Se o bloqueio for bem-sucedido, os registros são mantidos bloqueados até que a atualização seja confirmada com SYNCPOINT. Se o bloqueio falhar (por exemplo, outro usuário já bloqueou o registro), o programa exibe uma mensagem de erro: 'Could not lock account record for update' (COULD-NOT-LOCK-ACCT-FOR-UPDATE) ou 'Could not lock customer record for update' (COULD-NOT-LOCK-CUST-FOR-UPDATE) e define a flag ACUP-CHANGES-OKAYED-LOCK-ERROR (valor 'L'). Se o bloqueio for bem-sucedido mas a atualização falhar durante a escrita, o programa define ACUP-CHANGES-OKAYED-BUT-FAILED (valor 'F'). Este mecanismo previne conflitos de atualização simultânea (lost update problem) e garante consistência dos dados. Dependências: utiliza EXEC CICS READ com FOR UPDATE, depende de SYNCPOINT para liberar bloqueios, utiliza flags ACUP-CHANGES-OKAYED-LOCK-ERROR e ACUP-CHANGES-OKAYED-BUT-FAILED para rastreamento de estado.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>
</div>
 

### Atualização de Registros de Conta e Cliente no Banco de Dados

Este subtask executa a atualização dos registros de conta e cliente no banco de dados após validação bem-sucedida e bloqueio dos registros. O programa realiza: (1) Atualização do registro de conta (ACCTDAT) com os novos valores: ID da conta (ACCT-UPDATE-ID), status ativo (ACCT-UPDATE-ACTIVE-STATUS), saldo atual (ACCT-UPDATE-CURR-BAL com formato S9(10)V99), limite de crédito (ACCT-UPDATE-CREDIT-LIMIT com formato S9(10)V99), limite de crédito em dinheiro (ACCT-UPDATE-CASH-CREDIT-LIMIT com formato S9(10)V99), datas de abertura/expiração/reemissão (formato CCYYMMDD), crédito do ciclo atual (ACCT-UPDATE-CURR-CYC-CREDIT com formato S9(10)V99), débito do ciclo atual (ACCT-UPDATE-CURR-CYC-DEBIT com formato S9(10)V99) e ID do grupo (ACCT-UPDATE-GROUP-ID); (2) Atualização do registro de cliente (CUSTDAT) com os novos valores: ID do cliente (CUST-UPDATE-ID), nomes (CUST-UPDATE-FIRST-NAME, CUST-UPDATE-MIDDLE-NAME, CUST-UPDATE-LAST-NAME), linhas de endereço (CUST-UPDATE-ADDR-LINE-1, CUST-UPDATE-ADDR-LINE-2, CUST-UPDATE-ADDR-LINE-3), estado (CUST-UPDATE-ADDR-STATE-CD), país (CUST-UPDATE-ADDR-COUNTRY-CD), CEP (CUST-UPDATE-ADDR-ZIP), números de telefone (CUST-UPDATE-PHONE-NUM-1, CUST-UPDATE-PHONE-NUM-2), SSN (CUST-UPDATE-SSN com formato 9(09)), ID de governo (CUST-UPDATE-GOVT-ISSUED-ID), data de nascimento (CUST-UPDATE-DOB-YYYY-MM-DD formato CCYYMMDD), ID da conta EFT (CUST-UPDATE-EFT-ACCOUNT-ID), indicador de titular principal (CUST-UPDATE-PRI-CARD-IND) e pontuação FICO (CUST-UPDATE-FICO-CREDIT-SCORE com formato 9(03)). O programa utiliza EXEC CICS REWRITE para atualizar os registros bloqueados. Se a atualização for bem-sucedida, uma mensagem de confirmação é exibida: 'Changes committed to database' (CONFIRM-UPDATE-SUCCESS) e a flag ACUP-CHANGES-OKAYED-AND-DONE é definida (valor 'C'). Se a atualização falhar, exibe: 'Update of record failed' (LOCKED-BUT-UPDATE-FAILED) e define ACUP-CHANGES-OKAYED-BUT-FAILED (valor 'F'). Após a atualização bem-sucedida, o programa executa EXEC CICS SYNCPOINT para confirmar a transação e liberar os bloqueios. Dependências: utiliza EXEC CICS REWRITE, depende de registros bloqueados pela etapa anterior, utiliza SYNCPOINT para confirmação de transação, depende de copybooks CVACT01Y e CVCUS01Y para estrutura de dados.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>
</div>
 

### Tratamento de Erros de Operações de Arquivo

Este subtask implementa mecanismos robustos de tratamento de erros para operações de arquivo CICS. O programa captura códigos de resposta (RESP) e códigos de razão (RESP2) de todas as operações CICS (READ, REWRITE, RECEIVE MAP, etc.). Quando uma operação falha, o programa constrói uma mensagem de erro detalhada usando WS-FILE-ERROR-MESSAGE que inclui: nome da operação (ERROR-OPNAME), nome do arquivo (ERROR-FILE), código de resposta CICS (ERROR-RESP) e código de razão (ERROR-RESP2). Exemplos de erros tratados: (1) NOTFND (registro não encontrado): exibe mensagens específicas como 'Did not find this account in account master file'; (2) NOTOPEN (arquivo não aberto): exibe 'Error reading Card Data File' (XREF-READ-ERROR); (3) LOCKED (registro bloqueado por outro usuário): exibe 'Could not lock account record for update'; (4) INVREQ (requisição inválida): pode indicar problemas de estrutura de dados ou chaves inválidas. O programa também implementa EXEC CICS HANDLE ABEND para capturar abends (abnormal ends) e rotear para ABEND-ROUTINE para logging e tratamento gracioso. Todas as mensagens de erro são armazenadas em WS-RETURN-MSG (até 75 caracteres) e exibidas ao usuário na tela. Dependências: utiliza RESP e RESP2 de operações CICS, utiliza EXEC CICS HANDLE ABEND, depende de WS-FILE-ERROR-MESSAGE para construção de mensagens, utiliza copybooks CSMSG02Y para variáveis de abend.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>
</div>
 

### Navegação entre Telas e Programas

Este subtask gerencia a navegação entre diferentes telas e programas da aplicação. O programa implementa um fluxo de estado baseado em ações do usuário: (1) Entrada Inicial (ACUP-DETAILS-NOT-FETCHED): quando o usuário entra no programa pela primeira vez, exibe a tela de busca de conta (CACTUPA) solicitando o ID da conta a ser atualizado; (2) Busca de Dados (ACUP-SHOW-DETAILS): após o usuário inserir um ID de conta válido, o programa busca os dados no banco de dados e exibe a tela com os detalhes da conta e cliente para edição; (3) Edição de Dados (ACUP-CHANGES-MADE): o usuário edita os campos desejados e pressiona Enter; (4) Validação (ACUP-CHANGES-NOT-OK ou ACUP-CHANGES-OK-NOT-CONFIRMED): o programa valida os dados e exibe mensagens de erro ou solicita confirmação; (5) Confirmação (F5): o usuário pressiona F5 para confirmar as alterações; (6) Atualização (ACUP-CHANGES-OKAYED-AND-DONE ou ACUP-CHANGES-OKAYED-BUT-FAILED): o programa atualiza o banco de dados e exibe resultado; (7) Saída (F3): o usuário pressiona F3 para sair. O programa utiliza EXEC CICS XCTL para transferir controle para outros programas: se o usuário pressiona F3, o programa retorna ao programa chamador (armazenado em CDEMO-FROM-PROGRAM) ou ao menu principal (LIT-MENUPGM = 'COMEN01C'). Se o usuário seleciona uma opção para atualizar cartões, o programa transfere para COCRDUPC (programa de atualização de cartão). O programa também suporta navegação para programa de listagem de cartões (COCRDLIC) e programa de seleção de cartão (COCRDSLC). Todos os dados de contexto são mantidos em CARDDEMO-COMMAREA e WS-THIS-PROGCOMMAREA para preservar estado entre transações. Dependências: utiliza EXEC CICS XCTL para transferência de programa, depende de CARDDEMO-COMMAREA para manutenção de contexto, utiliza copybooks COCOM01Y para definição de commarea, depende de programas COMEN01C, COCRDUPC, COCRDLIC, COCRDSLC.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>
</div>
 

### Formatação e Exibição de Dados na Tela

Este subtask é responsável por formatar dados para exibição na tela e enviar a tela ao usuário. O programa utiliza EXEC CICS SEND MAP para enviar a tela CACTUPA do mapa COACTUP. Antes de enviar, o programa formata os dados: (1) Valores numéricos são convertidos para formato de exibição usando variáveis de edição como WS-EDIT-CURRENCY-9-2 com máscara +ZZZ,ZZZ,ZZZ.99 para valores monetários (limite de crédito, saldo, crédito/débito do ciclo); (2) Datas são formatadas como CCYYMMDD ou CCYY-MM-DD para exibição; (3) SSN é formatado como XXX-XX-XXXX; (4) Números de telefone são formatados como (XXX)XXX-XXXX; (5) Pontuação FICO é exibida como número de 3 dígitos (300-850); (6) Nomes e endereços são exibidos com espaçamento apropriado. O programa também exibe mensagens informativas e de erro: (1) Mensagens de sucesso como 'Details of selected account shown above' (FOUND-ACCOUNT-DATA) quando dados são recuperados; (2) Mensagens de instrução como 'Update account details presented above.' (PROMPT-FOR-CHANGES) quando aguardando entrada do usuário; (3) Mensagens de confirmação como 'Changes validated.Press F5 to save' (PROMPT-FOR-CONFIRMATION) após validação bem-sucedida; (4) Mensagens de erro como 'Account number must be a non zero 11 digit number' (SEARCHED-ACCT-ZEROES) quando validação falha. Todas as mensagens são armazenadas em WS-INFO-MSG (40 caracteres) ou WS-RETURN-MSG (75 caracteres) e exibidas no campo CCARD-ERROR-MSG da tela. O programa também exibe títulos de tela usando copybook COTTL01Y. Dependências: utiliza EXEC CICS SEND MAP, depende do mapa COACTUP e mapset COACTUP, utiliza copybooks COACTUP para definição de campos de saída, COTTL01Y para títulos, CSMSG01Y para mensagens comuns.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>
</div>
 
 
 