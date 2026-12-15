# Pagamento de Fatura Online com Validação Completa e Processamento de Transação

## História de Usuário
Como um cliente, eu quero pagar minha fatura online através de uma interface segura, para que eu possa liquidar meu saldo devedor de forma rápida e conveniente, com confirmação de sucesso e rastreamento da transação.


## Critérios de Aceitação

1. DADO que o cliente acessa a tela de pagamento de fatura QUANDO o programa é inicializado pela primeira vez ENTÃO a tela deve ser exibida com campos vazios, cursor posicionado no campo de ID da conta, data e hora atuais no cabeçalho, e mensagem de erro limpa

2. DADO que o cliente insere um ID de conta vazio ou contendo apenas espaços QUANDO pressiona ENTER ENTÃO a flag de erro deve ser ativada, mensagem 'Acct ID can NOT be empty...' deve ser exibida em vermelho, e o cursor deve ser posicionado no campo de ID da conta

3. DADO que o cliente insere um ID de conta válido QUANDO pressiona ENTER ENTÃO o sistema deve recuperar os dados da conta do arquivo ACCTDAT com bloqueio UPDATE, validar que a conta existe, e exibir o saldo devedor atual na tela

4. DADO que o ID de conta fornecido não existe no arquivo ACCTDAT QUANDO o sistema tenta recuperar os dados ENTÃO a mensagem 'Account ID NOT found...' deve ser exibida em vermelho, o cursor deve ser posicionado no campo de ID da conta, e a transação deve ser interrompida

5. DADO que ocorre um erro de sistema ao acessar o arquivo ACCTDAT QUANDO o sistema tenta recuperar os dados ENTÃO a mensagem 'Unable to lookup Account...' deve ser exibida, os códigos de resposta e razão devem ser registrados para diagnóstico, e a transação deve ser interrompida

6. DADO que a conta foi encontrada e possui saldo devedor igual a zero ou negativo QUANDO o sistema valida o saldo ENTÃO a mensagem 'You have nothing to pay...' deve ser exibida em vermelho, e o processamento deve ser interrompido

7. DADO que a conta possui saldo devedor positivo QUANDO o sistema valida o saldo ENTÃO o saldo deve ser exibido na tela em formato monetário (PIC +9999999999.99), e o sistema deve prosseguir para solicitar confirmação do pagamento

8. DADO que o saldo devedor foi validado e exibido QUANDO o cliente insere 'Y' ou 'y' no campo de confirmação ENTÃO a flag CONF-PAY-YES deve ser ativada, o sistema deve recuperar o número do cartão do arquivo CXACAIX usando o ID da conta como chave, e prosseguir com o processamento da transação

9. DADO que o cliente insere 'N' ou 'n' no campo de confirmação QUANDO pressiona ENTER ENTÃO a tela deve ser limpa, a flag de erro deve ser ativada, todos os campos de entrada devem ser resetados, e o cursor deve ser posicionado no campo de ID da conta

10. DADO que o cliente insere espaços ou valores baixos no campo de confirmação QUANDO pressiona ENTER ENTÃO o sistema deve prosseguir com a leitura de dados de referência cruzada sem exigir confirmação explícita

11. DADO que o cliente insere um valor inválido (diferente de Y, y, N, n, espaços ou valores baixos) no campo de confirmação QUANDO pressiona ENTER ENTÃO a mensagem 'Invalid value. Valid values are (Y/N)...' deve ser exibida em vermelho, e o cursor deve ser posicionado no campo de confirmação

12. DADO que a confirmação de pagamento foi aceita QUANDO o sistema tenta recuperar o número do cartão do arquivo CXACAIX ENTÃO o registro deve ser encontrado usando o ID da conta como chave, o número do cartão deve ser extraído, e o processamento deve continuar

13. DADO que o número do cartão não é encontrado no arquivo CXACAIX QUANDO o sistema tenta recuperar os dados de referência cruzada ENTÃO a mensagem 'Account ID NOT found...' deve ser exibida em vermelho, e a transação deve ser interrompida

14. DADO que ocorre um erro de sistema ao acessar o arquivo CXACAIX QUANDO o sistema tenta recuperar os dados de referência cruzada ENTÃO a mensagem 'Unable to lookup XREF AIX file...' deve ser exibida, os códigos de resposta devem ser registrados, e a transação deve ser interrompida

15. DADO que todos os dados necessários foram validados e recuperados QUANDO o sistema gera o identificador único de transação ENTÃO o sistema deve executar browse no arquivo TRANSACT com STARTBR posicionando em HIGH-VALUES, READPREV para obter o último ID, calcular novo ID como (último ID + 1), e se nenhum registro existir (ENDFILE), o novo ID deve ser 1

16. DADO que o novo ID de transação foi gerado QUANDO o sistema constrói o registro de transação ENTÃO todos os campos devem ser preenchidos: TRAN-ID (gerado), TRAN-TYPE-CD='02', TRAN-CAT-CD=2, TRAN-SOURCE='POS TERM', TRAN-DESC='BILL PAYMENT - ONLINE', TRAN-AMT=saldo devedor, TRAN-CARD-NUM=número do cartão, TRAN-MERCHANT-ID=999999999, TRAN-MERCHANT-NAME='BILL PAYMENT', TRAN-MERCHANT-CITY='N/A', TRAN-MERCHANT-ZIP='N/A'

17. DADO que o registro de transação foi construído QUANDO o sistema obtém o timestamp atual ENTÃO deve executar ASKTIME para obter tempo absoluto, FORMATTIME para converter em formato legível (YYYYMMDD com separador '-' e TIME com separador ':'), e montar timestamp no formato 'YYYY-MM-DD HH:MM:SS.000000' (19 caracteres + 6 dígitos de milissegundos)

18. DADO que o timestamp foi obtido QUANDO o sistema popula os campos de timestamp do registro ENTÃO TRAN-ORIG-TS e TRAN-PROC-TS devem conter o timestamp atual no formato correto, exemplo: '2024-01-15 14:30:45.000000'

19. DADO que o registro de transação foi completamente construído QUANDO o sistema grava o registro no arquivo TRANSACT ENTÃO deve executar CICS WRITE com TRAN-ID como chave (RIDFLD), comprimento igual ao tamanho da estrutura, e aguardar resposta

20. DADO que a gravação do registro de transação foi bem-sucedida (DFHRESP NORMAL) QUANDO o sistema processa a resposta ENTÃO os campos devem ser inicializados, a mensagem de erro deve ser limpa, mensagem verde 'Payment successful. Your Transaction ID is [ID].' deve ser exibida, e a tela deve ser reexibida

21. DADO que ocorre erro de chave duplicada ao gravar a transação (DFHRESP DUPKEY ou DUPREC) QUANDO o sistema processa a resposta ENTÃO a mensagem 'Tran ID already exist...' deve ser exibida em vermelho, e a transação deve ser interrompida

22. DADO que ocorre erro de sistema ao gravar a transação QUANDO o sistema processa a resposta ENTÃO a mensagem 'Unable to Add Bill pay Transaction...' deve ser exibida, os códigos de resposta devem ser registrados, e a transação deve ser interrompida

23. DADO que a transação foi gravada com sucesso no arquivo TRANSACT QUANDO o sistema atualiza o saldo da conta ENTÃO deve calcular novo saldo como (saldo anterior - valor do pagamento), exemplo: se saldo era R$ 5.000,00 e pagamento foi R$ 5.000,00, novo saldo será R$ 0,00

24. DADO que o novo saldo foi calculado QUANDO o sistema executa REWRITE no arquivo ACCTDAT ENTÃO o registro deve ser atualizado com o novo saldo, utilizando aritmética de ponto flutuante com precisão de centavos (PIC +9999999999.99)

25. DADO que a atualização do saldo foi bem-sucedida (DFHRESP NORMAL) QUANDO o sistema processa a resposta ENTÃO a transação deve ser considerada completa, e a tela de sucesso deve ser exibida

26. DADO que a conta não é encontrada ao atualizar o saldo (DFHRESP NOTFND) QUANDO o sistema processa a resposta ENTÃO a mensagem 'Unable to Update Account...' deve ser exibida em vermelho, o cursor deve ser posicionado, e a transação deve ser marcada como falha

27. DADO que ocorre erro de sistema ao atualizar o saldo QUANDO o sistema processa a resposta ENTÃO a mensagem 'Unable to Update Account...' deve ser exibida, os códigos de resposta devem ser registrados, e a transação deve ser marcada como falha

28. DADO que a transação foi processada com sucesso QUANDO o sistema exibe a tela de pagamento ENTÃO deve utilizar comando CICS SEND com MAP 'COBIL0A' do MAPSET 'COBIL00', com opções ERASE e CURSOR, preenchendo todos os campos de saída: TITLE01O, TITLE02O, TRNNAMEO='CB00', PGMNAMEO='COBIL00C', CURDATEO (data MM/DD/YY), CURTIMEO (hora HH:MM:SS), ERRMSGO (mensagem), CURBALI (saldo)

29. DADO que a tela de pagamento foi exibida QUANDO o cliente insere dados e pressiona uma tecla ENTÃO o sistema deve capturar a entrada utilizando CICS RECEIVE com MAP 'COBIL0A', armazenando dados em COBIL0AI, registrando códigos de resposta em WS-RESP-CD e WS-REAS-CD

30. DADO que o cliente pressiona a tecla ENTER QUANDO o sistema processa a entrada ENTÃO deve chamar PROCESS-ENTER-KEY para validar e processar os dados inseridos

31. DADO que o cliente pressiona a tecla PF3 QUANDO o sistema processa a entrada ENTÃO deve determinar o programa destino (CDEMO-FROM-PROGRAM se preenchido, caso contrário 'COMEN01C'), atualizar contexto (CDEMO-FROM-TRANID='CB00', CDEMO-FROM-PROGRAM='COBIL00C', CDEMO-PGM-CONTEXT=ZEROS), e executar CICS XCTL para transferir controle

32. DADO que o cliente pressiona a tecla PF4 QUANDO o sistema processa a entrada ENTÃO deve chamar CLEAR-CURRENT-SCREEN para limpar todos os campos de entrada, resetar mensagens, posicionar cursor em ACTIDINL (-1), e permitir novo pagamento

33. DADO que o cliente pressiona qualquer outra tecla de função QUANDO o sistema processa a entrada ENTÃO deve exibir mensagem de erro 'Invalid key' e manter a tela atual

34. DADO que o programa é inicializado QUANDO verifica a sessão e reentrada ENTÃO deve validar EIBCALEN: se zero, transferir para 'COSGN00C' (login); se > 0, copiar DFHCOMMAREA para CARDDEMO-COMMAREA, verificar CDEMO-PGM-REENTER

35. DADO que CDEMO-PGM-REENTER é falso (primeira entrada) QUANDO o programa inicializa ENTÃO deve ativar flag de reentrada, inicializar mapa com LOW-VALUES, posicionar cursor em ACTIDINL (-1), e exibir tela vazia

36. DADO que CDEMO-CB00-TRN-SELECTED contém um ID de transação pré-selecionado QUANDO o programa inicializa ENTÃO deve copiar o ID para ACTIDINI e processar automaticamente como se o cliente tivesse inserido o ID

37. DADO que CDEMO-PGM-REENTER é verdadeiro (reentrada) QUANDO o programa inicializa ENTÃO deve receber dados da tela e processar entrada do usuário normalmente

38. DADO que qualquer operação de arquivo falha QUANDO o sistema processa a resposta ENTÃO deve ativar WS-ERR-FLG, exibir mensagem descritiva apropriada, posicionar cursor em campo relevante (-1), registrar códigos de resposta via DISPLAY para diagnóstico, e reexibir tela

39. DADO que o cliente conclui um pagamento com sucesso QUANDO o sistema processa a conclusão ENTÃO deve exibir mensagem verde 'Payment successful. Your Transaction ID is [ID].', resetar todos os campos de entrada (MOVE -1 para ACTIDINL, MOVE SPACES para ACTIDINI, CURBALI, CONFIRMI, WS-MESSAGE), e permitir novo pagamento

40. DADO que ocorre qualquer erro durante o processamento QUANDO o sistema processa o erro ENTÃO deve exibir mensagem em vermelho (DFHRED), posicionar cursor no campo relevante, manter dados já inseridos (exceto em caso de cancelamento), e permitir correção ou novo pagamento

41. DADO que o sistema está operacional QUANDO o cliente inicia uma sessão ENTÃO deve obter data e hora atuais via FUNCTION CURRENT-DATE, formatar data em MM/DD/YY, formatar hora em HH:MM:SS, e exibir no cabeçalho da tela (CURDATEO e CURTIMEO)

42. DADO que múltiplas transações são processadas sequencialmente QUANDO o sistema gera IDs de transação ENTÃO cada novo ID deve ser incrementado em 1 em relação ao anterior, exemplo: se último ID é 1000000000000001, próximo deve ser 1000000000000002, permitindo até 9.999.999.999.999.999 transações

43. DADO que o arquivo TRANSACT está vazio QUANDO o sistema gera o primeiro ID de transação ENTÃO deve tratar ENDFILE como condição normal e atribuir ID=1 ao primeiro registro
 
 


## Cenários de Teste

1. Verificar que a tela de pagamento é exibida corretamente na primeira entrada com campos vazios, cursor em ACTIDINL, e cabeçalho com data/hora atuais

2. Confirmar que inserir ID de conta vazio resulta em mensagem de erro 'Acct ID can NOT be empty...' e cursor posicionado no campo de ID

3. Validar que inserir ID de conta com apenas espaços resulta em mensagem de erro e cursor posicionado

4. Verificar que inserir ID de conta válido recupera dados da conta do arquivo ACCTDAT com bloqueio UPDATE

5. Confirmar que ID de conta inexistente resulta em mensagem 'Account ID NOT found...' e interrupção da transação

6. Validar que erro de sistema ao acessar ACCTDAT resulta em mensagem 'Unable to lookup Account...' com códigos registrados

7. Verificar que conta com saldo zero resulta em mensagem 'You have nothing to pay...'

8. Confirmar que conta com saldo negativo resulta em mensagem 'You have nothing to pay...'

9. Validar que conta com saldo positivo exibe o saldo na tela em formato correto (PIC +9999999999.99)

10. Verificar que inserir 'Y' no campo de confirmação ativa flag CONF-PAY-YES e prossegue com leitura de dados de referência cruzada

11. Confirmar que inserir 'y' no campo de confirmação ativa flag CONF-PAY-YES e prossegue com leitura de dados de referência cruzada

12. Validar que inserir 'N' no campo de confirmação limpa tela, ativa flag de erro, e reseta campos

13. Verificar que inserir 'n' no campo de confirmação limpa tela, ativa flag de erro, e reseta campos

14. Confirmar que inserir espaços no campo de confirmação prossegue com leitura de dados sem confirmação explícita

15. Validar que inserir valores baixos no campo de confirmação prossegue com leitura de dados sem confirmação explícita

16. Verificar que inserir valor inválido (ex: 'X') no campo de confirmação resulta em mensagem 'Invalid value. Valid values are (Y/N)...'

17. Confirmar que número do cartão é recuperado corretamente do arquivo CXACAIX usando ID da conta como chave

18. Validar que ID de conta não encontrado em CXACAIX resulta em mensagem 'Account ID NOT found...'

19. Verificar que erro de sistema ao acessar CXACAIX resulta em mensagem 'Unable to lookup XREF AIX file...' com códigos registrados

20. Confirmar que novo ID de transação é gerado corretamente como (último ID + 1)

21. Validar que primeiro ID de transação é 1 quando arquivo TRANSACT está vazio

22. Verificar que registro de transação é construído com todos os campos corretos: TRAN-TYPE-CD='02', TRAN-CAT-CD=2, TRAN-SOURCE='POS TERM', TRAN-DESC='BILL PAYMENT - ONLINE'

23. Confirmar que TRAN-AMT é igual ao saldo devedor da conta

24. Validar que TRAN-CARD-NUM é preenchido com número do cartão recuperado

25. Verificar que TRAN-MERCHANT-ID é 999999999 e TRAN-MERCHANT-NAME é 'BILL PAYMENT'

26. Confirmar que timestamp é obtido via ASKTIME e FORMATTIME no formato 'YYYY-MM-DD HH:MM:SS.000000'

27. Validar que TRAN-ORIG-TS e TRAN-PROC-TS contêm timestamp atual correto

28. Verificar que registro de transação é gravado com sucesso no arquivo TRANSACT com TRAN-ID como chave

29. Confirmar que gravação bem-sucedida resulta em mensagem verde 'Payment successful. Your Transaction ID is [ID].'

30. Validar que erro de chave duplicada resulta em mensagem 'Tran ID already exist...'

31. Verificar que erro de sistema ao gravar transação resulta em mensagem 'Unable to Add Bill pay Transaction...' com códigos registrados

32. Confirmar que saldo da conta é atualizado corretamente: novo saldo = saldo anterior - valor do pagamento

33. Validar que exemplo: saldo R$ 5.000,00 menos pagamento R$ 5.000,00 resulta em saldo R$ 0,00

34. Verificar que REWRITE no arquivo ACCTDAT é executado com sucesso após gravação de transação

35. Confirmar que erro ao atualizar saldo resulta em mensagem 'Unable to Update Account...'

36. Validar que tela é exibida com CICS SEND usando MAP 'COBIL0A' do MAPSET 'COBIL00' com opções ERASE e CURSOR

37. Verificar que todos os campos de saída são preenchidos: TITLE01O, TITLE02O, TRNNAMEO, PGMNAMEO, CURDATEO, CURTIMEO, ERRMSGO, CURBALI

38. Confirmar que entrada do usuário é capturada com CICS RECEIVE usando MAP 'COBIL0A'

39. Validar que tecla ENTER chama PROCESS-ENTER-KEY para processar entrada

40. Verificar que tecla PF3 transfere controle para programa destino via CICS XCTL com contexto atualizado

41. Confirmar que tecla PF4 limpa tela, reseta campos, e posiciona cursor em ACTIDINL

42. Validar que tecla inválida resulta em mensagem 'Invalid key'

43. Verificar que EIBCALEN zero resulta em transferência para 'COSGN00C' (login)

44. Confirmar que EIBCALEN > 0 copia DFHCOMMAREA para CARDDEMO-COMMAREA

45. Validar que primeira entrada (CDEMO-PGM-REENTER falso) inicializa mapa com LOW-VALUES e posiciona cursor

46. Verificar que reentrada (CDEMO-PGM-REENTER verdadeiro) recebe dados da tela normalmente

47. Confirmar que ID de transação pré-selecionado em CDEMO-CB00-TRN-SELECTED é processado automaticamente

48. Validar que qualquer erro de arquivo ativa WS-ERR-FLG, exibe mensagem descritiva, e registra códigos

49. Verificar que pagamento bem-sucedido reseta campos de entrada e permite novo pagamento

50. Confirmar que erro durante processamento exibe mensagem em vermelho e permite correção

51. Validar que data/hora são obtidas via FUNCTION CURRENT-DATE e formatadas corretamente

52. Verificar que múltiplas transações sequenciais geram IDs incrementados corretamente

53. Confirmar que formato de ID permite até 9.999.999.999.999.999 transações (PIC 9(16))

54. Validar que operações de arquivo são atômicas entre gravação de transação e atualização de saldo

55. Verificar que mensagens de erro são exibidas em vermelho (DFHRED) e mensagens de sucesso em verde (DFHGREEN)

56. Confirmar que cursor é posicionado corretamente em campo com erro (-1)

57. Validar que dados já inseridos são mantidos em caso de erro (exceto em cancelamento)

58. Verificar que programa retorna ao menu principal ('COMEN01C') quando PF3 é pressionado sem CDEMO-FROM-PROGRAM

59. Confirmar que programa retorna ao programa anterior quando PF3 é pressionado com CDEMO-FROM-PROGRAM preenchido

60. Validar que contexto de navegação é atualizado corretamente (CDEMO-FROM-TRANID, CDEMO-FROM-PROGRAM, CDEMO-PGM-CONTEXT)

61. Verificar que XCTL transfere controle permanentemente (não retorna)

62. Confirmar que campos de entrada são inicializados com MOVE -1 para ACTIDINL e MOVE SPACES para outros campos

63. Validar que mensagem de erro é limpa com MOVE SPACES para WS-MESSAGE

64. Verificar que browse no arquivo TRANSACT usa STARTBR com HIGH-VALUES, READPREV para último ID, e ENDBR

65. Confirmar que ENDFILE é tratado como condição normal (primeira transação)

66. Validar que aritmética de ponto flutuante mantém precisão de centavos (PIC +9999999999.99)

67. Verificar que timestamp inclui 6 dígitos de milissegundos (WS-TIMESTAMP-TM-MS6 zerado)

68. Confirmar que exemplo de timestamp '2024-01-15 14:30:45.000000' é formatado corretamente

69. Validar que ID de transação é único e sequencial para cada pagamento

70. Verificar que saldo devedor é exibido na tela antes de solicitar confirmação

71. Confirmar que cliente pode cancelar pagamento pressionando 'N' ou 'n'

72. Validar que cliente pode confirmar pagamento pressionando 'Y' ou 'y'

73. Verificar que transação é rastreável via ID único exibido na mensagem de sucesso

74. Confirmar que arquivo ACCTDAT é bloqueado durante leitura (UPDATE) para evitar condições de corrida

75. Validar que arquivo TRANSACT é acessível e com espaço livre para novos registros

76. Verificar que arquivo CXACAIX está sincronizado com ACCTDAT

77. Confirmar que sistema CICS está operacional com relógio sincronizado

78. Validar que COCOM01Y está copiado com definições de títulos (CCDA-TITLE01, CCDA-TITLE02)

79. Verificar que CARDDEMO-COMMAREA está sincronizado entre programas

80. Confirmar que COBIL0A está mapeado corretamente no MAPSET COBIL00

81. Validar que DFHAID está definido com constantes de teclas (DFHENTER, DFHPF3, DFHPF4)

82. Verificar que DFHRESP está disponível para avaliação de códigos de resposta

83. Confirmar que mensagens de erro são descritivas e guiam o cliente na correção
 
 

 


## Subtarefas

### Validação de Entrada de Identificador de Conta

Subtarefa responsável por validar se o identificador de conta (Account ID) foi fornecido pelo usuário antes de processar o pagamento. A validação verifica se o campo ACTIDINI não está vazio ou contém apenas espaços/valores baixos. Se a validação falhar, a flag de erro (WS-ERR-FLG) é ativada e uma mensagem de erro 'Acct ID can NOT be empty...' é exibida ao usuário. O campo é destacado com cursor posicionado (-1 em ACTIDINL) para indicar o erro. Esta validação é crítica pois impede o processamento de transações sem identificação clara da conta, garantindo a integridade dos dados e evitando débitos em contas incorretas.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Leitura e Recuperação de Dados da Conta

Subtarefa que recupera os dados da conta do arquivo ACCTDAT usando o identificador de conta fornecido como chave de busca. Utiliza comando CICS READ com UPDATE para bloquear o registro durante a transação. A busca é realizada no arquivo 'ACCTDAT ' com comprimento de chave igual ao tamanho de ACCT-ID. Trata três cenários de resposta: (1) DFHRESP(NORMAL) - sucesso, continua processamento; (2) DFHRESP(NOTFND) - conta não encontrada, exibe erro 'Account ID NOT found...' e posiciona cursor no campo de entrada; (3) Outros códigos de resposta - erro de sistema, exibe 'Unable to lookup Account...' e registra códigos de resposta/razão para diagnóstico. Dependência: arquivo ACCTDAT deve estar disponível e acessível no CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Validação de Saldo Devedor Positivo

Subtarefa que verifica se a conta possui saldo devedor (ACCT-CURR-BAL) maior que zero antes de permitir o pagamento. A lógica compara ACCT-CURR-BAL <= ZEROS (menor ou igual a zero). Se o saldo for zero ou negativo, a flag de erro é ativada e mensagem 'You have nothing to pay...' é exibida. Esta validação previne tentativas de pagamento em contas sem débito pendente, evitando transações desnecessárias e confusão do cliente. O saldo é armazenado em WS-CURR-BAL (formato PIC +9999999999.99) e exibido na tela para confirmação do usuário antes do pagamento.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Processamento de Confirmação de Pagamento

Subtarefa que processa a confirmação do usuário para executar o pagamento. Avalia o campo CONFIRMI que pode conter valores 'Y', 'y', 'N', 'n', espaços ou valores baixos. Comportamentos: (1) 'Y' ou 'y' - ativa flag CONF-PAY-YES e prossegue com leitura de dados de referência cruzada; (2) 'N' ou 'n' - limpa tela e ativa flag de erro; (3) Espaços/valores baixos - prossegue com leitura de dados sem confirmação explícita; (4) Outros valores - exibe erro 'Invalid value. Valid values are (Y/N)...' e posiciona cursor no campo. Esta validação garante que o usuário confirme explicitamente a intenção de pagar o saldo total da conta, prevenindo pagamentos acidentais.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Leitura de Dados de Referência Cruzada Cartão-Conta

Subtarefa que recupera o número do cartão de crédito associado à conta usando o arquivo CXACAIX (índice alternativo de referência cruzada). Utiliza XREF-ACCT-ID como chave de busca e comando CICS READ. O arquivo 'CXACAIX ' é consultado para obter XREF-CARD-NUM que será utilizado na criação do registro de transação. Trata três cenários: (1) DFHRESP(NORMAL) - sucesso, continua; (2) DFHRESP(NOTFND) - referência não encontrada, exibe 'Account ID NOT found...'; (3) Outros - erro de sistema, exibe 'Unable to lookup XREF AIX file...'. Dependência: arquivo CXACAIX deve estar sincronizado com ACCTDAT. Esta subtarefa é essencial para vincular a transação de pagamento ao cartão correto do cliente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Geração de Identificador Único de Transação

Subtarefa que gera um identificador único sequencial para a transação de pagamento. Utiliza operações de browse no arquivo TRANSACT: (1) STARTBR posiciona o cursor com TRAN-ID = HIGH-VALUES (valor máximo); (2) READPREV recupera o registro anterior (último ID existente); (3) ENDBR encerra o browse. O novo ID é calculado como: WS-TRAN-ID-NUM = TRAN-ID + 1. Se nenhum registro anterior existir (ENDFILE), TRAN-ID é zerado e o novo ID será 1. Exemplo: se último ID é 1000000000000001, novo ID será 1000000000000002. Formato: PIC 9(16) permitindo até 9.999.999.999.999.999 transações. Trata erro ENDFILE como condição normal (primeira transação). Dependência: arquivo TRANSACT deve estar acessível e ordenado por TRAN-ID.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Construção e Preenchimento de Registro de Transação

Subtarefa que constrói o registro de transação de pagamento com todos os dados necessários. Inicializa TRAN-RECORD e popula os seguintes campos: (1) TRAN-ID - identificador único gerado; (2) TRAN-TYPE-CD = '02' (tipo de transação para pagamento); (3) TRAN-CAT-CD = 2 (categoria de transação); (4) TRAN-SOURCE = 'POS TERM' (origem da transação); (5) TRAN-DESC = 'BILL PAYMENT - ONLINE' (descrição); (6) TRAN-AMT = ACCT-CURR-BAL (valor do pagamento igual ao saldo devedor); (7) TRAN-CARD-NUM = XREF-CARD-NUM (número do cartão); (8) TRAN-MERCHANT-ID = 999999999 (ID fixo para pagamento de fatura); (9) TRAN-MERCHANT-NAME = 'BILL PAYMENT'; (10) TRAN-MERCHANT-CITY = 'N/A'; (11) TRAN-MERCHANT-ZIP = 'N/A'; (12) TRAN-ORIG-TS e TRAN-PROC-TS = timestamp atual. Exemplo: para conta com saldo de R$ 1.500,00, TRAN-AMT será 1500.00. Dependência: timestamp deve ser obtido via GET-CURRENT-TIMESTAMP.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Obtenção de Timestamp Atual do Sistema

Subtarefa que captura a data e hora atual do sistema para registrar quando a transação foi originada e processada. Utiliza dois comandos CICS: (1) ASKTIME obtém WS-ABS-TIME (tempo absoluto em formato COMP-3); (2) FORMATTIME converte para formato legível com YYYYMMDD (WS-CUR-DATE-X10 com separador '-') e TIME (WS-CUR-TIME-X08 com separador ':'). O timestamp é montado em WS-TIMESTAMP no formato 'YYYY-MM-DD HH:MM:SS.000000' (19 caracteres + 6 dígitos de milissegundos). Exemplo: '2024-01-15 14:30:45.000000'. WS-TIMESTAMP-TM-MS6 é zerado para milissegundos. Este timestamp é crítico para auditoria e reconciliação de transações. Dependência: sistema CICS deve estar operacional com relógio sincronizado.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Gravação de Registro de Transação em Arquivo

Subtarefa que persiste o registro de transação de pagamento no arquivo TRANSACT usando comando CICS WRITE. Grava TRAN-RECORD com comprimento igual ao tamanho da estrutura, usando TRAN-ID como chave (RIDFLD). Trata quatro cenários de resposta: (1) DFHRESP(NORMAL) - sucesso, inicializa campos, limpa mensagem de erro, exibe mensagem verde (DFHGREEN) 'Payment successful. Your Transaction ID is [ID].' e reexibe tela; (2) DFHRESP(DUPKEY) ou DFHRESP(DUPREC) - ID duplicado, exibe erro 'Tran ID already exist...' (situação rara se geração de ID funcionar corretamente); (3) Outros códigos - erro de sistema, exibe 'Unable to Add Bill pay Transaction...' e registra códigos para diagnóstico. Dependência: arquivo TRANSACT deve estar disponível e com espaço livre. Crítico: esta operação deve ser bem-sucedida antes de atualizar o saldo da conta.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Atualização de Saldo da Conta Após Pagamento

Subtarefa que reduz o saldo devedor da conta após a gravação bem-sucedida da transação. Executa cálculo: ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT. Exemplo: se saldo anterior era R$ 5.000,00 e pagamento foi R$ 5.000,00, novo saldo será R$ 0,00. O cálculo utiliza aritmética de ponto flutuante com precisão de centavos (PIC +9999999999.99). Após cálculo, executa CICS REWRITE no arquivo ACCTDAT para persistir a mudança. Trata três cenários: (1) DFHRESP(NORMAL) - sucesso; (2) DFHRESP(NOTFND) - conta não encontrada (erro crítico); (3) Outros - erro de sistema. Se falhar, exibe 'Unable to Update Account...' e posiciona cursor. Dependência: registro deve ter sido lido com UPDATE antes (READ-ACCTDAT-FILE). Crítico: operação deve ser atômica com gravação de transação para manter consistência.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Exibição de Tela de Pagamento de Fatura

Subtarefa que renderiza a tela de interface do usuário para pagamento de fatura. Utiliza comando CICS SEND com MAP 'COBIL0A' do MAPSET 'COBIL00'. Popula campos de saída (COBIL0AO) com: (1) TITLE01O e TITLE02O - títulos da aplicação; (2) TRNNAMEO - ID da transação 'CB00'; (3) PGMNAMEO - nome do programa 'COBIL00C'; (4) CURDATEO - data atual em formato MM/DD/YY; (5) CURTIMEO - hora atual em formato HH:MM:SS; (6) ERRMSGO - mensagem de erro ou sucesso (verde para sucesso, vermelho para erro); (7) CURBALI - saldo atual da conta. Opções ERASE limpa tela anterior, CURSOR posiciona foco no campo com erro (-1). Dependência: COBIL0AO deve estar inicializado com dados válidos. Esta tela é o ponto de interação principal com o usuário.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Recebimento de Entrada do Usuário da Tela

Subtarefa que captura dados inseridos pelo usuário na tela de pagamento. Utiliza comando CICS RECEIVE com MAP 'COBIL0A' do MAPSET 'COBIL00', armazenando dados em COBIL0AI. Captura campos: (1) ACTIDINI - identificador da conta; (2) CONFIRMI - confirmação Y/N; (3) Outros campos de entrada. Registra códigos de resposta em WS-RESP-CD e WS-REAS-CD para diagnóstico. Trata resposta DFHRESP(NORMAL) como sucesso. Dependência: mapa COBIL0A deve estar definido no MAPSET COBIL00. Dados recebidos são validados em PROCESS-ENTER-KEY.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Processamento de Teclas de Função

Subtarefa que interpreta e processa comandos de teclas de função pressionadas pelo usuário. Avalia EIBAID (identificador de tecla CICS): (1) DFHENTER - processa entrada normal, chama PROCESS-ENTER-KEY; (2) DFHPF3 - retorna à tela anterior (CDEMO-FROM-PROGRAM ou 'COMEN01C' como padrão), executa XCTL para programa destino; (3) DFHPF4 - limpa tela atual, chama CLEAR-CURRENT-SCREEN; (4) Outras teclas - exibe erro 'Invalid key' (CCDA-MSG-INVALID-KEY). Dependência: DFHAID deve estar definido com constantes de teclas. Esta subtarefa permite navegação e controle do fluxo da aplicação.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Inicialização e Limpeza de Campos da Tela

Subtarefa que reseta todos os campos de entrada da tela para estado inicial. Executa: (1) MOVE -1 para ACTIDINL (posiciona cursor); (2) MOVE SPACES para ACTIDINI, CURBALI, CONFIRMI (limpa campos de entrada); (3) MOVE SPACES para WS-MESSAGE (limpa mensagens). Utilizada em duas situações: (1) CLEAR-CURRENT-SCREEN - quando usuário pressiona PF4; (2) INITIALIZE-ALL-FIELDS - após sucesso de pagamento ou erro. Permite que usuário inicie novo pagamento sem dados residuais da transação anterior. Dependência: COBIL0AI deve estar mapeado corretamente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Preenchimento de Informações de Cabeçalho da Tela

Subtarefa que popula campos de cabeçalho e informações do sistema na tela. Obtém data/hora atual via FUNCTION CURRENT-DATE e formata: (1) WS-CURDATE-MM-DD-YY - data em formato MM/DD/YY; (2) WS-CURTIME-HH-MM-SS - hora em formato HH:MM:SS. Copia para campos de saída: TITLE01O, TITLE02O (títulos), TRNNAMEO ('CB00'), PGMNAMEO ('COBIL00C'), CURDATEO (data), CURTIMEO (hora). Exemplo: data 2024-01-15 é formatada como '01/15/24', hora 14:30:45 como '14:30:45'. Dependência: COCOM01Y deve estar copiado com definições de títulos (CCDA-TITLE01, CCDA-TITLE02). Executada antes de cada SEND da tela.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Gerenciamento de Contexto e Navegação entre Programas

Subtarefa que gerencia o contexto de navegação entre programas CICS. Quando usuário pressiona PF3, determina programa destino: se CDEMO-FROM-PROGRAM está vazio/LOW-VALUES, padrão é 'COMEN01C' (menu principal), caso contrário usa CDEMO-FROM-PROGRAM. Executa CICS XCTL para transferir controle ao programa destino, passando CARDDEMO-COMMAREA. Antes de XCTL, atualiza: (1) CDEMO-FROM-TRANID = WS-TRANID ('CB00'); (2) CDEMO-FROM-PROGRAM = WS-PGMNAME ('COBIL00C'); (3) CDEMO-PGM-CONTEXT = ZEROS. Dependência: CARDDEMO-COMMAREA deve estar sincronizado entre programas. Crítico: XCTL não retorna, transfere controle permanentemente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Tratamento de Erros de Operações de Arquivo

Subtarefa que implementa tratamento centralizado de erros para operações de arquivo CICS. Cada operação (READ, REWRITE, WRITE, STARTBR, READPREV) avalia WS-RESP-CD e WS-REAS-CD. Padrão de tratamento: (1) DFHRESP(NORMAL) - sucesso, continua; (2) Erros específicos (NOTFND, DUPKEY, ENDFILE) - tratamento customizado; (3) Outros códigos - erro genérico, exibe mensagem apropriada. Todas as falhas ativam WS-ERR-FLG, exibem mensagem descritiva, posicionam cursor em campo relevante (-1), e reexibem tela. Códigos de resposta são registrados via DISPLAY para diagnóstico. Exemplo: NOTFND em READ-ACCTDAT-FILE exibe 'Account ID NOT found...'. Dependência: DFHRESP deve estar disponível. Crítico: previne falhas silenciosas e fornece feedback ao usuário.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 

### Validação de Sessão e Reentrada de Programa

Subtarefa que valida se programa está sendo executado pela primeira vez ou reentrado. Verifica EIBCALEN (comprimento da COMMAREA): se zero, sessão inválida, transfere para 'COSGN00C' (login). Se EIBCALEN > 0, copia DFHCOMMAREA para CARDDEMO-COMMAREA. Verifica CDEMO-PGM-REENTER: se falso (primeira entrada), ativa flag, inicializa mapa com LOW-VALUES, posiciona cursor em ACTIDINL (-1). Se CDEMO-CB00-TRN-SELECTED contém ID de transação pré-selecionada, copia para ACTIDINI e processa automaticamente. Se verdadeiro (reentrada), recebe dados da tela e processa entrada do usuário. Dependência: CARDDEMO-COMMAREA deve estar definido em COCOM01Y. Crítico: garante fluxo correto entre primeira exibição e reentradas.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>
</div>
 
 
 