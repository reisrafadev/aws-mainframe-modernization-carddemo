# Gerenciamento Completo de Biblioteca de Código e Compilação de Programas CICS com Integração DB2

## História de Usuário
Como um administrador de sistema de gerenciamento de cartão de crédito, eu quero compilar, validar e implantar dinamicamente programas COBOL CICS com integração DB2 em um ambiente mainframe, mantendo a continuidade do serviço sem interrupção, para que as atualizações de código entrem em efeito imediatamente e os dados de cartões, contas e clientes sejam persistidos e recuperados de forma confiável.


## Critérios de Aceitação

1. DADO que a biblioteca de programas CICS (LOADLIB) está configurada com o mapeamento lógico COM2DOLL para o dataset AWS.M2.CARDDEMO.LOADLIB QUANDO o sistema inicia ENTÃO todos os programas compilados e mapsets devem estar acessíveis através do nome lógico COM2DOLL e o dataset deve ter permissões apropriadas (DISP=SHR)

2. DADO que um programa COBOL CICS foi modificado QUANDO o job de compilação CICCMP é submetido com parâmetros HLQ=AWS.M2 e MEMNAME=CICSPGMN ENTÃO o programa deve ser compilado com sucesso, linkeditado para o LOADLIB e o código de retorno deve ser menor que 4

3. DADO que a compilação do programa foi bem-sucedida QUANDO a condição COND=(4,LT) é avaliada ENTÃO o passo NEWCOPY deve ser executado automaticamente para recarregar o programa no CICS sem interrupção do serviço

4. DADO que o comando CEMT SET PROG(CICSPGMN) NEWCOPY é enviado para a região CICS CICSAWSA QUANDO o programa foi compilado e linkeditado ENTÃO o CICS deve descarregar a versão anterior da memória e recarregar a nova versão do dataset, e a resposta do comando deve ser capturada em CMDOUT para auditoria

5. DADO que um programa COBOL CICS com integração DB2 é compilado QUANDO o job CIDBCMP é submetido com parâmetros HLQ=AWS.M2.CARDDEMO, SSID=DAZ1, MEMNAME=CICSDB2P e PLAN=CARDDEMO ENTÃO o programa deve ser pré-compilado com suporte DB2, compilado com suporte CICS, linkeditado ao plano CARDDEMO e o DBRM deve ser gerado em AWS.M2.CARDDEMO.DBRMLIB

6. DADO que o procedimento BLDCIDB2 é invocado QUANDO os parâmetros MEMNAME, HLQ, SSID e PLAN são passados corretamente ENTÃO o procedimento deve orquestrar as etapas de pré-compilação DB2, compilação COBOL e linkedição em sequência, e cada etapa deve validar sintaxe, permissões e estruturas de dados

7. DADO que o procedimento BUILDONL é executado para compilação em lote QUANDO os parâmetros MEM e HLQ são fornecidos ENTÃO o programa deve ser compilado com sucesso, armazenado no LOADLIB e mensagens de erro devem ser direcionadas para MSGCLASS=H

8. DADO que os parâmetros de compilação JCL são configurados QUANDO CLASS=A, MSGCLASS=H, REGION=0M e TIME=1440 são definidos ENTÃO o job deve ter prioridade de processamento padrão, capturar mensagens de diagnóstico, alocar memória ilimitada e permitir até 1440 minutos de execução

9. DADO que múltiplos datasets são necessários para a biblioteca CICS QUANDO DSNAME01, DSNAME02 e DSNAME03 são configurados ENTÃO o CICS deve procurar programas sequencialmente em cada dataset até localizar o programa solicitado

10. DADO que o dataset LOADLIB está cheio ou sem espaço QUANDO uma nova compilação é tentada ENTÃO o job deve falhar com mensagem de erro de espaço insuficiente e a compilação anterior deve permanecer intacta

11. DADO que um programa não existe no CICS QUANDO o comando NEWCOPY é executado pela primeira vez ENTÃO o comando deve falhar com erro de programa não encontrado, mas o programa compilado deve permanecer disponível no dataset para carregamento manual posterior

12. DADO que a região CICS CICSAWSA não está disponível QUANDO o passo NEWCOPY é executado ENTÃO o passo deve falhar, mas o programa compilado deve permanecer no dataset e estar disponível para carregamento quando a região for reiniciada

13. DADO que o nome do programa contém caracteres especiais ou excede 8 caracteres QUANDO a compilação é tentada ENTÃO o job deve falhar com erro de sintaxe JCL e mensagem indicando limitação de nomes de membros

14. DADO que múltiplos jobs tentam atualizar o mesmo programa simultaneamente QUANDO os comandos NEWCOPY são enviados para o CICS ENTÃO o CICS deve processar os comandos sequencialmente e o último NEWCOPY deve prevalecer

15. DADO que o programa está em uso por transações CICS no momento do NEWCOPY QUANDO o comando de recarregamento é executado ENTÃO as transações em andamento devem continuar usando a versão anterior até sua conclusão e novas transações devem usar a versão recarregada

16. DADO que o usuário acessa o menu principal QUANDO EIBCALEN = 0 (nenhuma COMMAREA anterior) ENTÃO o usuário deve ser redirecionado para a tela de login (COSGN00C) para autenticação

17. DADO que o usuário retorna ao menu após autenticação QUANDO EIBCALEN > 0 (COMMAREA válida) ENTÃO os dados da COMMAREA devem ser carregados, validados e a flag CDEMO-PGM-REENTER deve determinar se é primeira entrada ou retorno

18. DADO que o usuário seleciona uma opção no menu QUANDO o valor numérico é extraído do campo OPTIONI ENTÃO o valor deve ser validado quanto a formato numérico, intervalo (1 até CDEMO-MENU-OPT-COUNT) e permissão de acesso baseada no tipo de usuário

19. DADO que um usuário do tipo USER tenta acessar uma opção do tipo ADMIN QUANDO a validação de permissão é executada ENTÃO o acesso deve ser negado e mensagem de erro deve ser exibida

20. DADO que o usuário pressiona a tecla ENTER QUANDO uma opção válida foi selecionada ENTÃO o programa deve executar PROCESS-ENTER-KEY e transferir o controle para o programa de funcionalidade usando CICS XCTL

21. DADO que o programa destino está instalado no CICS QUANDO CICS INQUIRE PROGRAM é executado ENTÃO EIBRESP deve retornar DFHRESP(NORMAL) e a transferência deve ocorrer com sucesso

22. DADO que o programa destino não está instalado QUANDO CICS INQUIRE PROGRAM é executado ENTÃO EIBRESP deve retornar erro, mensagem em vermelho (DFHRED) deve ser exibida e o usuário deve permanecer no menu

23. DADO que uma opção com nome começando com DUMMY é selecionada QUANDO a validação de disponibilidade é executada ENTÃO mensagem em verde (DFHGREEN) deve ser exibida indicando 'This option [NOME_OPCAO] is coming soon...'

24. DADO que o usuário pressiona a tecla PF3 QUANDO está no menu principal ENTÃO CDEMO-TO-PROGRAM deve ser definido como COSGN00C e CICS XCTL deve transferir o controle para o programa de login sem passar COMMAREA

25. DADO que qualquer outra tecla de função é pressionada QUANDO não é ENTER ou PF3 ENTÃO WS-ERR-FLG deve ser ativado e mensagem CCDA-MSG-INVALID-KEY deve ser exibida mantendo o usuário no menu

26. DADO que o menu é construído dinamicamente QUANDO WS-IDX itera de 1 até CDEMO-MENU-OPT-COUNT ENTÃO cada opção deve ser formatada como '[NÚMERO]. [NOME_OPCAO]' e mapeada para campos de saída OPTN001O até OPTN012O

27. DADO que até 12 opções estão disponíveis no menu QUANDO o programa itera através de CDEMO-MENU-OPT-NAME ENTÃO cada nome deve ser truncado no espaço em branco e concatenado com seu número correspondente

28. DADO que a tela é enviada pela primeira vez QUANDO CDEMO-PGM-REENTER = FALSE ENTÃO a tela deve ser enviada com LOW-VALUES para inicializar todos os campos e a flag ERASE deve limpar a tela anterior

29. DADO que dados são recebidos do usuário QUANDO CICS RECEIVE é executado ENTÃO os dados devem ser armazenados em COMEN1AI e RESP(WS-RESP-CD) e RESP2(WS-REAS-CD) devem capturar códigos de erro

30. DADO que uma mensagem de erro deve ser exibida QUANDO WS-ERR-FLG = Y ENTÃO ERRMSGO deve conter a mensagem de erro com código de cor ERRMSGC (DFHRED para erros, DFHGREEN para avisos)

31. DADO que o programa retorna ao login QUANDO RETURN-TO-SIGNON-SCREEN é executado ENTÃO CDEMO-TO-PROGRAM deve ser validado e se inválido deve ser definido como COSGN00C, e CICS XCTL deve transferir o controle sem COMMAREA

32. DADO que a transação CICS é mantida ativa QUANDO EXEC CICS RETURN é executado com TRANSID=CM00 ENTÃO a próxima entrada do usuário deve ser roteada para o mesmo programa e COMMAREA deve ser serializada e retornada

33. DADO que EIBCALEN = 0 na primeira invocação QUANDO o programa inicia ENTÃO significa que não há contexto anterior e CDEMO-PGM-REENTER deve ser definido como FALSE

34. DADO que EIBCALEN > 0 em invocações subsequentes QUANDO o programa inicia ENTÃO MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA deve desserializar os dados de contexto anteriores

35. DADO que o dataset especificado não existe QUANDO o job DFHCSDUP é executado ENTÃO o job deve falhar com mensagem de erro de dataset não encontrado

36. DADO que um programa referenciado não está presente no LOADLIB QUANDO uma transação tenta executá-lo ENTÃO a transação deve falhar com erro de programa não encontrado

37. DADO que o HLQ é parametrizado como AWS.M2.CARDDEMO QUANDO o dataset é construído ENTÃO o dataset completo deve ser AWS.M2.CARDDEMO.LOADLIB e deve estar acessível

38. DADO que o procedimento BUILDBAT não existe na biblioteca de procedimentos QUANDO o job é submetido ENTÃO o job deve falhar com erro JCL de procedimento não encontrado

39. DADO que o programa COBOL contém erros de sintaxe QUANDO o compilador COBOL processa o código ENTÃO mensagens de erro devem ser capturadas em MSGCLASS=H e o job deve falhar

40. DADO que a memória alocada é insuficiente QUANDO o compilador tenta processar um programa grande ENTÃO o job deve ser abortado com mensagem de erro de espaço insuficiente

41. DADO que o subsistema DB2 especificado não está ativo QUANDO a pré-compilação DB2 é executada ENTÃO o processo deve falhar com erro de subsistema não disponível

42. DADO que o plano DB2 especificado não existe QUANDO a linkedição é executada ENTÃO o job deve falhar com erro de plano DB2 não encontrado

43. DADO que o usuário não tem permissão para acessar as tabelas DB2 QUANDO o pré-compilador valida comandos SQL ENTÃO o pré-compilador deve falhar com erro de permissão insuficiente

44. DADO que o DBRM é gerado durante a compilação QUANDO o arquivo é armazenado em AWS.M2.CARDDEMO.DBRMLIB ENTÃO o DBRM deve estar disponível para vinculação ao plano DB2

45. DADO que o programa compilado é armazenado no LOADLIB QUANDO o CICS tenta localizar o programa ENTÃO o programa deve estar disponível e executável através do nome lógico COM2DOLL
 
 


## Cenários de Teste

1. Verificar que a biblioteca LOADLIB está configurada corretamente quando o dataset AWS.M2.CARDDEMO.LOADLIB existe e tem permissões DISP=SHR

2. Confirmar que o mapeamento lógico COM2DOLL resolve corretamente para o dataset físico durante a execução de programas CICS

3. Validar que todos os programas compilados estão presentes no LOADLIB após a execução bem-sucedida do job CICCMP

4. Verificar que o comando NEWCOPY é executado automaticamente quando o código de retorno da compilação é menor que 4

5. Confirmar que o programa é recarregado no CICS sem interrupção do serviço quando CEMT SET PROG(CICSPGMN) NEWCOPY é executado

6. Validar que a resposta do comando CEMT é capturada em CMDOUT para auditoria e análise posterior

7. Verificar que a pré-compilação DB2 gera um DBRM válido quando o programa COBOL contém comandos SQL embarcados

8. Confirmar que o programa é linkeditado ao plano CARDDEMO quando PLAN=CARDDEMO é especificado

9. Validar que o programa compilado com integração DB2 está disponível no LOADLIB após linkedição bem-sucedida

10. Verificar que o procedimento BLDCIDB2 orquestra corretamente as etapas de pré-compilação, compilação e linkedição

11. Confirmar que mensagens de erro de compilação são direcionadas para MSGCLASS=H quando erros de sintaxe COBOL ocorrem

12. Validar que o procedimento BUILDONL localiza corretamente o programa fonte quando MEM e HLQ são fornecidos

13. Verificar que os parâmetros JCL CLASS=A, MSGCLASS=H, REGION=0M e TIME=1440 são aplicados corretamente

14. Confirmar que a notificação automática é enviada ao usuário submissor após conclusão do job

15. Validar que múltiplos datasets podem ser configurados como DSNAME01, DSNAME02 e DSNAME03 para a biblioteca CICS

16. Verificar que o CICS procura programas sequencialmente em múltiplos datasets até localizar o programa

17. Confirmar que o job falha com mensagem apropriada quando o LOADLIB está cheio ou sem espaço

18. Validar que um programa não encontrado no CICS durante NEWCOPY falha com erro apropriado na primeira compilação

19. Verificar que o programa compilado permanece disponível no dataset quando a região CICS não está disponível

20. Confirmar que o job falha com erro de sintaxe quando o nome do programa excede 8 caracteres

21. Validar que múltiplos jobs atualizando o mesmo programa simultaneamente são processados sequencialmente pelo CICS

22. Verificar que transações em andamento continuam usando a versão anterior do programa durante NEWCOPY

23. Confirmar que novas transações usam a versão recarregada do programa após NEWCOPY bem-sucedido

24. Validar que o usuário é redirecionado para a tela de login quando EIBCALEN = 0

25. Verificar que os dados da COMMAREA são carregados e validados quando EIBCALEN > 0

26. Confirmar que a flag CDEMO-PGM-REENTER determina corretamente se é primeira entrada ou retorno

27. Validar que a entrada do usuário é validada quanto a formato numérico quando extraída do campo OPTIONI

28. Verificar que o intervalo de opções é validado contra CDEMO-MENU-OPT-COUNT

29. Confirmar que a permissão de acesso é validada baseada no tipo de usuário (USER vs ADMIN)

30. Validar que mensagem de erro apropriada é exibida quando usuário USER tenta acessar opção ADMIN

31. Verificar que PROCESS-ENTER-KEY é executado quando o usuário pressiona ENTER com opção válida

32. Confirmar que CICS XCTL transfere o controle para o programa de funcionalidade correto

33. Validar que CICS INQUIRE PROGRAM retorna DFHRESP(NORMAL) quando o programa está instalado

34. Verificar que mensagem em vermelho (DFHRED) é exibida quando o programa não está instalado

35. Confirmar que o usuário permanece no menu quando o programa destino não está disponível

36. Validar que mensagem em verde (DFHGREEN) é exibida para opções com nome começando com DUMMY

37. Verificar que PF3 define CDEMO-TO-PROGRAM como COSGN00C e transfere para o programa de login

38. Confirmar que CICS XCTL não passa COMMAREA quando retornando ao login

39. Validar que WS-ERR-FLG é ativado quando tecla inválida é pressionada

40. Verificar que mensagem CCDA-MSG-INVALID-KEY é exibida para teclas inválidas

41. Confirmar que o usuário permanece no menu após pressionar tecla inválida

42. Validar que cada opção é formatada como '[NÚMERO]. [NOME_OPCAO]' durante construção do menu

43. Verificar que até 12 opções são mapeadas para campos OPTN001O até OPTN012O

44. Confirmar que nomes de opções são truncados no espaço em branco durante concatenação

45. Validar que a tela é enviada com LOW-VALUES quando CDEMO-PGM-REENTER = FALSE

46. Verificar que a flag ERASE limpa a tela anterior quando a tela é enviada

47. Confirmar que CICS RECEIVE armazena dados em COMEN1AI e captura códigos de erro

48. Validar que ERRMSGO contém mensagem de erro com código de cor apropriado

49. Verificar que DFHRED é usado para erros e DFHGREEN para avisos

50. Confirmar que RETURN-TO-SIGNON-SCREEN valida CDEMO-TO-PROGRAM antes de transferência

51. Validar que CDEMO-TO-PROGRAM é definido como COSGN00C se inválido

52. Verificar que EXEC CICS RETURN mantém a transação ativa com TRANSID=CM00

53. Confirmar que COMMAREA é serializada e retornada ao CICS

54. Validar que EIBCALEN = 0 indica primeira invocação sem contexto anterior

55. Verificar que MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA desserializa dados anteriores

56. Confirmar que o dataset não existente causa falha do job DFHCSDUP com mensagem apropriada

57. Validar que programa não presente no LOADLIB causa erro de programa não encontrado durante execução

58. Verificar que HLQ=AWS.M2.CARDDEMO resulta em dataset completo AWS.M2.CARDDEMO.LOADLIB

59. Confirmar que procedimento BUILDBAT não encontrado causa erro JCL apropriado

60. Validar que erros de sintaxe COBOL são capturados em MSGCLASS=H

61. Verificar que job falha quando memória alocada é insuficiente

62. Confirmar que subsistema DB2 não ativo causa falha de pré-compilação

63. Validar que plano DB2 não encontrado causa falha de linkedição

64. Verificar que permissão insuficiente para tabelas DB2 causa falha de pré-compilação

65. Confirmar que DBRM gerado está disponível para vinculação ao plano DB2

66. Validar que programa compilado está disponível no LOADLIB para execução através de COM2DOLL
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Sistema"]
    
    Admin -->|Submete Job JCL| CompilationEngine["Motor de Compilação JCL"]
    
    CompilationEngine -->|Processa CICCMP| COBOLCompiler["Compilador COBOL"]
    CompilationEngine -->|Processa CIDBCMP| DBPrecompiler["Pré-compilador DB2"]
    
    COBOLCompiler -->|Gera Código Objeto| LinkEditor["Link Editor"]
    DBPrecompiler -->|Gera DBRM| DBRMLibrary["Biblioteca DBRM<br/>AWS.M2.CARDDEMO.DBRMLIB"]
    DBPrecompiler -->|Passa para Compilação| COBOLCompiler
    
    LinkEditor -->|Vincula ao Plano DB2| DB2Plan["Plano DB2<br/>CARDDEMO"]
    LinkEditor -->|Armazena Programa| LoadLib["LOADLIB<br/>AWS.M2.CARDDEMO.LOADLIB<br/>COM2DOLL"]
    
    LoadLib -->|Valida Sucesso| ValidationEngine["Motor de Validação<br/>COND=4,LT"]
    
    ValidationEngine -->|Código Retorno OK| CICSOrchestrator["Orquestrador CICS"]
    ValidationEngine -->|Falha| ErrorHandler["Tratador de Erros<br/>MSGCLASS=H"]
    
    CICSOrchestrator -->|Executa NEWCOPY| CICSRegion["Região CICS<br/>CICSAWSA"]
    CICSOrchestrator -->|Captura Resposta| AuditLog["Log de Auditoria<br/>CMDOUT"]
    
    CICSRegion -->|Descarrega Versão Anterior| ProgramMemory["Memória de Programas CICS"]
    CICSRegion -->|Recarrega Nova Versão| ProgramMemory
    
    ProgramMemory -->|Disponibiliza Programa| CICSRuntime["Runtime CICS"]
    
    CICSRuntime -->|Recebe Requisição| UserInterface["Interface de Usuário<br/>Menu Principal"]
    
    UserInterface -->|Valida Entrada| MenuProcessor["Processador de Menu"]
    
    MenuProcessor -->|Valida Permissões| AuthorizationEngine["Motor de Autorização<br/>USER vs ADMIN"]
    MenuProcessor -->|Valida Opção| OptionValidator["Validador de Opções<br/>1 até 12"]
    
    AuthorizationEngine -->|Acesso Permitido| ProgramTransfer["Transferência de Programa<br/>CICS XCTL"]
    AuthorizationEngine -->|Acesso Negado| ErrorHandler
    
    OptionValidator -->|Opção Válida| ProgramTransfer
    OptionValidator -->|Opção Inválida| ErrorHandler
    
    ProgramTransfer -->|Transfere Controle| TargetProgram["Programa de Funcionalidade"]
    
    TargetProgram -->|Acessa Dados| DB2Database["Banco de Dados DB2<br/>Cartões, Contas, Clientes"]
    
    DB2Database -->|Retorna Dados| TargetProgram
    
    TargetProgram -->|Retorna ao Menu| CICSRuntime
    
    ErrorHandler -->|Exibe Mensagem| UserInterface
    
    CICSRuntime -->|Serializa COMMAREA| TransactionManager["Gerenciador de Transações<br/>TRANSID=CM00"]
    
    TransactionManager -->|Mantém Contexto| SessionState["Estado da Sessão<br/>EIBCALEN"]
    
    SessionState -->|Próxima Invocação| CICSRuntime
    
    LoadLib -->|Múltiplos Datasets| DatasetChain["Cadeia de Datasets<br/>DSNAME01, 02, 03"]
    
    DatasetChain -->|Busca Sequencial| ProgramMemory
    
    style Admin fill:#e1f5ff
    style CompilationEngine fill:#fff3e0
    style COBOLCompiler fill:#fff3e0
    style DBPrecompiler fill:#fff3e0
    style LinkEditor fill:#fff3e0
    style LoadLib fill:#f3e5f5
    style CICSRegion fill:#e8f5e9
    style UserInterface fill:#fce4ec
    style DB2Database fill:#f1f8e9
    style ErrorHandler fill:#ffebee
```
 


## Subtarefas

### Configuração de Biblioteca de Programas e Recursos CICS

Este subtask configura a biblioteca de programas (LOADLIB) que contém todos os programas compilados e mapsets da aplicação CardDemo. A definição DEFINE LIBRARY(COM2DOLL) GROUP(CARDDEMO) DSNAME01(&HLQ..LOADLIB) estabelece o mapeamento entre o nome lógico COM2DOLL e o dataset físico que contém os programas compilados. O HLQ (High Level Qualifier) é parametrizado como AWS.M2.CARDDEMO, resultando no dataset completo AWS.M2.CARDDEMO.LOADLIB. Regras de negócio: (1) A biblioteca é definida uma única vez e referenciada por todos os programas e mapsets; (2) O HLQ é configurável via parâmetro SET para permitir diferentes ambientes (desenvolvimento, teste, produção); (3) DSNAME01 indica o primeiro (e principal) dataset da biblioteca; (4) A biblioteca deve conter todos os programas COBOL compilados e mapsets compilados; (5) O nome lógico COM2DOLL é utilizado internamente pelo CICS para localizar programas em tempo de execução. Validação: (1) O dataset especificado (AWS.M2.CARDDEMO.LOADLIB) deve existir e estar acessível; (2) O dataset deve ter permissões apropriadas (DISP=SHR para compartilhamento); (3) Todos os programas referenciados nas definições de programa devem estar presentes no LOADLIB; (4) Todos os mapsets referenciados nas definições de mapset devem estar presentes no LOADLIB. Tratamento de erros: (1) Se o LOADLIB não existir, o job falhará durante a execução do DFHCSDUP; (2) Se um programa não for encontrado no LOADLIB durante execução, a transação falhará com erro de programa não encontrado; (3) Se o LOADLIB estiver cheio ou sem espaço, novas compilações falharão. Tratamento de casos especiais: (1) Se múltiplos datasets forem necessários, DSNAME02, DSNAME03, etc. podem ser adicionados; (2) A biblioteca pode ser compartilhada entre múltiplas regiões CICS se necessário. Dependências: (1) Requer que o dataset AWS.M2.CARDDEMO.LOADLIB seja criado previamente; (2) Depende de que todos os programas COBOL sejam compilados e linkeditados para este dataset; (3) Requer acesso de leitura ao dataset durante execução de transações; (4) Requer acesso de escrita durante compilação e linkedição de novos programas.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBADMCDJ" class="badge">CBADMCDJ</a>
</div>
 

### Recarregamento Dinâmico de Programa CICS

Esta subtarefa implementa o recarregamento dinâmico de programas CICS sem interrupção do serviço através do comando CEMT (CICS Execution Management Tool). Após a compilação bem-sucedida do mapa BMS, o job executa um procedimento SDSF que envia o comando '/MODIFY CICSAWSA,"CEMT SET PROG(CICSMAP) NEWCOPY"' para a região CICS ativa (CICSAWSA). Este comando instrui o CICS a descarregar a versão anterior do programa da memória e recarregar a versão recém-compilada do dataset. A validação garante que o nome do programa (CICSMAP) corresponda exatamente ao nome compilado. O tratamento de erros é capturado através do CMDOUT DD SYSOUT=* que registra a resposta do comando CICS. A dependência crítica é a disponibilidade da região CICS CICSAWSA e a permissão adequada para executar comandos CEMT. Este mecanismo elimina a necessidade de parar e reiniciar a região CICS, reduzindo o tempo de inatividade e permitindo atualizações contínuas das interfaces de usuário durante o horário de operação normal do sistema de gerenciamento de cartão de crédito.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBLDBMS" class="badge">CBLDBMS</a>
</div>
 

### Compilação de Programa CICS COBOL

Esta subtarefa é responsável pela compilação de programas COBOL que serão executados no ambiente CICS (Customer Information Control System) do mainframe. O componente CICCMP é um JCL (Job Control Language) que orquestra o processo de compilação de código-fonte COBOL em código objeto executável.

Regras de Negócio Implementadas:
- O JCL utiliza variáveis parametrizadas (HLQ - High Level Qualifier e MEMNAME) para permitir reutilização em diferentes ambientes e para diferentes programas
- O HLQ padrão é configurado como 'AWS.M2' para identificar o qualificador de nível superior do dataset
- O MEMNAME padrão é 'CICSPGMN', que deve ser substituído pelo nome real do programa a ser compilado
- A compilação utiliza um procedimento catalogado chamado 'BUILDONL' localizado em '&HLQ..CARDDEMO.PRC.UTIL'

Processo de Compilação:
1. O JCL define parâmetros de execução: CLASS=A (classe de job), MSGCLASS=H (classe de mensagens), REGION=0M (região de memória ilimitada), TIME=1440 (tempo máximo de 1440 minutos)
2. Executa o passo CICSCMP que invoca o procedimento BUILDONL com os parâmetros MEM (nome do membro/programa) e HLQ (qualificador de nível superior)
3. Após compilação bem-sucedida, executa o passo NEWCOPY que utiliza o programa SDSF para comunicar com o CICS

Validação e Restrições:
- O programa deve estar em formato COBOL válido com sintaxe compatível com CICS
- O nome do programa (MEMNAME) deve ser único e não pode exceder 8 caracteres (limitação de nomes de membros em datasets PDS no mainframe)
- O HLQ deve corresponder a um dataset existente e acessível ao usuário que submete o job
- A condição COND=(4,LT) no passo NEWCOPY garante que o NEWCOPY só será executado se o passo anterior retornar código de retorno menor que 4 (sucesso)

Tratamento de Erros:
- Se a compilação falhar (código de retorno >= 4), o passo NEWCOPY não será executado, evitando que um programa inválido seja carregado no CICS
- Mensagens de erro são direcionadas para MSGCLASS=H, permitindo revisão posterior
- O SYSOUT=* direciona a saída do NEWCOPY para o spool de impressão do sistema para auditoria

Operação NEWCOPY:
- Após compilação bem-sucedida, o JCL executa um comando CEMT (CICS Master Terminal) através do SDSF
- O comando 'CEMT SET PROG(CICSPGMN) NEWCOPY' instrui o CICS a descarregar a versão anterior do programa em memória e recarregar a nova versão compilada
- Isso permite que as alterações no código entrem em efeito imediatamente sem reiniciar o CICS
- O MODIFY CICSAWSA direciona o comando para a região CICS específica chamada 'CICSAWSA'

Dependências:
- Depende da existência do procedimento catalogado BUILDONL no dataset '&HLQ..CARDDEMO.PRC.UTIL'
- Depende da disponibilidade da região CICS 'CICSAWSA' estar ativa e respondendo a comandos CEMT
- Depende do programa SDSF estar disponível no sistema para executar comandos CICS em batch
- Depende do dataset de origem contendo o código-fonte COBOL estar acessível
- Requer permissões adequadas para modificar programas no CICS

Casos Extremos:
- Se o programa CICSPGMN não existir no CICS, o comando NEWCOPY falhará, mas a compilação terá sucesso (primeira vez que o programa é compilado)
- Se a região CICS não estiver disponível, o passo NEWCOPY falhará, mas o programa compilado permanecerá no dataset, podendo ser carregado manualmente depois
- Se o nome do programa contiver caracteres especiais ou exceder 8 caracteres, a compilação falhará com erro de sintaxe
 

#### Referências
<div class="badges">
  <a href="/BATCH/CICCMP" class="badge">CICCMP</a>
</div>
 

### Atualização Dinâmica de Programa CICS

Esta subtarefa gerencia a atualização dinâmica de programas COBOL no ambiente CICS sem necessidade de reinicialização da região CICS. Após a compilação bem-sucedida, o componente executa um comando de recarregamento de programa (NEWCOPY) que permite que alterações de código entrem em efeito imediatamente.

Mecanismo de Atualização:
- Utiliza o programa SDSF (System Display and Search Facility) para enviar comandos CEMT (CICS Master Terminal) para a região CICS
- O comando específico é: 'CEMT SET PROG(CICSPGMN) NEWCOPY'
- Este comando instrui o CICS a descarregar a versão anterior do programa da memória (se existir) e recarregar a nova versão do dataset

Regras de Negócio:
- A atualização só ocorre se a compilação for bem-sucedida (condição COND=(4,LT) garante isso)
- O programa deve estar catalogado no CICS antes que o NEWCOPY possa ser executado com sucesso
- A região CICS alvo é especificada como 'CICSAWSA' e deve estar ativa
- Apenas um programa por vez pode ser atualizado através deste JCL

Validação:
- O SDSF valida que a região CICS especificada existe e está respondendo
- O CICS valida que o programa especificado existe em seu catálogo
- Se o programa não existir, o comando retorna um erro, mas não impede futuras compilações

Tratamento de Erros:
- Se o NEWCOPY falhar, a saída de erro é capturada em CMDOUT (DD SYSOUT=*) para análise
- A falha do NEWCOPY não afeta a compilação anterior - o programa compilado permanece disponível
- Erros comuns incluem: região CICS não disponível, programa não encontrado no catálogo CICS, permissões insuficientes

Dependências:
- Depende da compilação bem-sucedida do programa (passo CICSCMP)
- Depende da disponibilidade e responsividade da região CICS 'CICSAWSA'
- Depende do programa SDSF estar instalado e configurado no sistema
- Depende de permissões de usuário para executar comandos CEMT
- Depende do programa estar previamente definido no catálogo CICS (exceto para primeira compilação)

Casos Extremos:
- Se múltiplos jobs tentarem atualizar o mesmo programa simultaneamente, o CICS processará os comandos sequencialmente, com o último NEWCOPY prevalecendo
- Se a região CICS falhar durante o NEWCOPY, o programa anterior permanecerá em memória até que a região seja reiniciada
- Se o programa estiver em uso por transações CICS no momento do NEWCOPY, as transações em andamento continuarão usando a versão anterior até sua conclusão
 

#### Referências
<div class="badges">
  <a href="/BATCH/CICCMP" class="badge">CICCMP</a>
</div>
 

### Compilação de Programa COBOL CICS com Integração DB2

Esta subtarefa é responsável pela compilação de programas COBOL que integram CICS (Customer Information Control System) com DB2 (banco de dados relacional mainframe). O componente CIDBCMP é um JCL (Job Control Language) que orquestra o processo de compilação de programas COBOL que acessam dados através do DB2 em um ambiente CICS.

Regras de Negócio Implementadas:
- O programa deve ser compilado com suporte específico para CICS, permitindo que a aplicação de gerenciamento de cartão de crédito interaja com transações online em tempo real
- A integração com DB2 é obrigatória, garantindo que os dados de cartões, contas e clientes sejam persistidos e recuperados do banco de dados relacional
- O programa compilado deve ser vinculado a um plano DB2 específico (PLAN=CARDDEMO) para garantir que as operações de banco de dados sejam executadas com as permissões e otimizações corretas

Parâmetros de Configuração e Validação:
- HLQ (High Level Qualifier): Define o qualificador de alto nível para todas as bibliotecas do projeto (exemplo: AWS.M2.CARDDEMO). Este parâmetro é crítico para localizar corretamente as bibliotecas de origem, cópia e saída
- SSID (Subsystem ID): Identifica o subsistema DB2 específico a ser utilizado (exemplo: DAZ1). Validação: deve corresponder a um subsistema DB2 ativo e configurado no ambiente mainframe
- MEMNAME: Nome do membro do programa COBOL a ser compilado (exemplo: CICSDB2P). Validação: deve existir na biblioteca de origem especificada
- PLAN: Nome do plano DB2 a ser associado (exemplo: CARDDEMO). Validação: o plano deve estar pré-criado no DB2 com as autorizações necessárias
- SYSLBLK: Tamanho do bloco de sistema (3200 bytes). Este parâmetro otimiza a leitura de dados do DB2

Bibliotecas Utilizadas:
- SRCLIB (&HLQ..CBL): Biblioteca contendo o código-fonte COBOL
- COPYLIB (&HLQ..CPY): Biblioteca contendo membros COPY (estruturas de dados compartilhadas)
- DCLLIB (&HLQ..DCL): Biblioteca contendo declarações DB2
- LOADLIB (&HLQ..LOADLIB): Biblioteca de saída contendo o programa compilado e linkeditado
- DBRMLIB (&HLQ..DBRMLIB): Biblioteca contendo o DBRM (Database Request Module) gerado durante a compilação

Tratamento de Erros e Validações:
- Validação de Existência de Arquivo: O JCL verifica se o membro especificado em MEMNAME existe na biblioteca SRCLIB. Caso contrário, a compilação falha com erro de arquivo não encontrado
- Validação de Subsistema DB2: Se o SSID especificado não estiver ativo ou não existir, o processo de compilação falha durante a fase de pré-compilação DB2
- Validação de Plano DB2: Se o PLAN especificado não existir no DB2, a linkedição falha, impedindo que o programa seja executado
- Validação de Permissões: O usuário que executa o JCL deve ter permissões para acessar todas as bibliotecas especificadas e para criar o DBRM no DB2
- Tratamento de Erros de Compilação: Mensagens de erro são direcionadas para MSGCLASS=H (classe de mensagem de erro), permitindo que o administrador revise os problemas

Dependências e Integração:
- Depende da existência de um procedimento EXEC chamado BLDCIDB2 na biblioteca de procedimentos (PROCLIB) especificada em JCLLIB
- Depende da disponibilidade do compilador COBOL com suporte a CICS e DB2
- Depende da disponibilidade do subsistema DB2 especificado em SSID
- Depende da pré-existência do plano DB2 especificado em PLAN
- Integra-se com o programa COBOL compilado que será executado no ambiente CICS para operações de gerenciamento de cartão de crédito (consulta, atualização e exclusão de dados de cartões, contas e clientes)

Exemplo de Fluxo de Execução:
1. JCL define HLQ=AWS.M2.CARDDEMO, SSID=DAZ1, MEMNAME=CICSDB2P, PLAN=CARDDEMO
2. Sistema localiza o arquivo-fonte em AWS.M2.CARDDEMO.CBL(CICSDB2P)
3. Compilador COBOL processa o código-fonte com suporte a CICS
4. Pré-compilador DB2 processa comandos SQL embarcados, gerando DBRM em AWS.M2.CARDDEMO.DBRMLIB
5. Linkeditor vincula o programa compilado ao plano CARDDEMO
6. Programa linkeditado é armazenado em AWS.M2.CARDDEMO.LOADLIB
7. Programa está pronto para ser executado no ambiente CICS
 

#### Referências
<div class="badges">
  <a href="/BATCH/CIDBCMP" class="badge">CIDBCMP</a>
</div>
 

### Execução de Procedimento de Compilação CICS DB2

Esta subtarefa executa o procedimento BLDCIDB2 que realiza a compilação, pré-compilação DB2 e linkedição do programa COBOL CICS. O procedimento é responsável por orquestrar todas as etapas necessárias para transformar o código-fonte COBOL em um programa executável.

Etapas de Compilação:
1. Pré-compilação DB2: Processa comandos SQL embarcados no código COBOL, gerando um DBRM (Database Request Module) que será vinculado ao plano DB2
2. Compilação COBOL: Compila o código COBOL com suporte a CICS, gerando código objeto
3. Linkedição: Vincula o código objeto ao plano DB2 especificado, gerando o programa executável

Parâmetros Passados ao Procedimento:
- MEMNAME=&MEMNAME: Nome do programa a ser compilado
- HLQ=&HLQ: Qualificador de alto nível para localizar bibliotecas
- SSID=&SSID: Subsistema DB2 a ser utilizado
- PLAN=&PLAN: Plano DB2 a ser associado ao programa

Validações Durante Compilação:
- Validação de Sintaxe COBOL: O compilador verifica se o código COBOL está sintaticamente correto
- Validação de Comandos SQL: O pré-compilador DB2 valida se os comandos SQL embarcados são válidos
- Validação de Estruturas de Dados: O compilador verifica se as estruturas de dados definidas em COPY são consistentes
- Validação de Permissões DB2: O pré-compilador verifica se o usuário tem permissão para acessar as tabelas referenciadas no SQL

Tratamento de Erros:
- Erros de Compilação: Se houver erros de sintaxe COBOL, o compilador gera mensagens de erro e o job falha
- Erros de Pré-compilação DB2: Se houver erros de SQL, o pré-compilador gera mensagens de erro e o job falha
- Erros de Linkedição: Se houver erros durante a linkedição, o job falha e o programa não é criado
- Erros de Permissão: Se o usuário não tiver permissão para acessar as tabelas DB2, o pré-compilador falha

Saída do Procedimento:
- Programa Compilado: Armazenado em &LOADLIB com o nome &MEMNAME
- DBRM: Armazenado em &DBRMLIB com o nome &MEMNAME
- Mensagens de Compilação: Direcionadas para MSGCLASS=H

Dependências:
- Depende da existência do procedimento BLDCIDB2
- Depende da disponibilidade do compilador COBOL com suporte a CICS
- Depende da disponibilidade do pré-compilador DB2
- Depende da disponibilidade do linkeditor
- Depende da disponibilidade do subsistema DB2 especificado
 

#### Referências
<div class="badges">
  <a href="/BATCH/CIDBCMP" class="badge">CIDBCMP</a>
</div>
 

### Configuração de Parâmetros de Compilação JCL

Este subtask é responsável por estabelecer e configurar os parâmetros essenciais para a compilação de programas COBOL em lote no ambiente mainframe. O componente CNJBATMP define variáveis de ambiente críticas que controlam o processo de compilação:

**Regras de Negócio Implementadas:**
- Definição de classe de job como 'A' para prioridade de processamento padrão
- Configuração de classe de mensagem como 'H' para saída de mensagens de diagnóstico
- Alocação de região de memória como '0M' (memória ilimitada) para suportar compilações de programas grandes
- Tempo máximo de execução configurado em 1440 minutos (24 horas) para permitir compilações complexas
- Notificação automática ao usuário submissor (NOTIFY=&SYSUID) após conclusão do job

**Variáveis de Configuração:**
- MEMNAME: Define o nome do programa COBOL a ser compilado (padrão: BATCHPGM, substituível por qualquer nome de programa)
- HLQ (High Level Qualifier): Define o prefixo de biblioteca como 'AWS.M2' para organização hierárquica de datasets
- JCLLIB: Referencia a biblioteca de procedimentos em 'AWS.M2.CARDDEMO.PRC.UTIL' para localizar o procedimento BUILDBAT

**Validação de Entrada:**
- O componente requer que o nome do programa (BATCHPGM) seja substituído manualmente em todos os locais onde aparece, conforme instruções de comentário
- Validação implícita através da referência ao procedimento BUILDBAT que deve existir na biblioteca de procedimentos especificada
- O HLQ deve apontar para uma biblioteca válida e acessível no ambiente mainframe

**Tratamento de Erros:**
- MSGLEVEL=(1,1) configura o nível de mensagens para capturar todos os erros e avisos de compilação
- Se o procedimento BUILDBAT não for encontrado na JCLLIB especificada, o job falhará com erro JCL
- Se o programa COBOL contiver erros de sintaxe, o compilador COBOL reportará os erros nas mensagens de saída
- Se a memória alocada for insuficiente, o job será abortado com mensagem de erro de espaço

**Dependências:**
- Depende da existência do procedimento 'BUILDBAT' na biblioteca 'AWS.M2.CARDDEMO.PRC.UTIL'
- Depende da disponibilidade do compilador COBOL no ambiente mainframe
- Depende do programa COBOL fonte estar disponível no dataset especificado pelo procedimento BUILDBAT
- Integra-se com o sistema de gerenciamento de jobs do mainframe (JES - Job Entry Subsystem)
- Requer permissões de acesso adequadas às bibliotecas de procedimentos e datasets de saída

**Casos Extremos:**
- Se nenhuma substituição de nome de programa for realizada, o job tentará compilar um programa chamado 'BATCHPGM' que pode não existir
- Se múltiplos jobs forem submetidos simultaneamente com a mesma configuração, eles compartilharão recursos de compilação
- Se o tempo de compilação exceder 1440 minutos, o job será cancelado automaticamente
 

#### Referências
<div class="badges">
  <a href="/BATCH/CNJBATMP" class="badge">CNJBATMP</a>
</div>
 

### Invocação de Procedimento de Compilação em Lote

Este subtask executa o procedimento de compilação BUILDBAT que orquestra todo o processo de compilação de programas COBOL em lote. O componente passa os parâmetros configurados para o procedimento que realiza as etapas técnicas de compilação:

**Regras de Negócio Implementadas:**
- Execução de compilação através do procedimento BUILDBAT que encapsula a lógica de compilação reutilizável
- Passagem de parâmetros MEM (nome do membro/programa) e HLQ (qualificador de alto nível) ao procedimento
- Integração com o ambiente AWS.M2 que representa a infraestrutura de migração mainframe para AWS
- Suporte a compilação de programas em lote que fazem parte do sistema CardDemo

**Parâmetros Passados:**
- MEM=&MEMNAME: Passa o nome do programa a ser compilado (exemplo: BATCHPGM, ou qualquer nome substituído)
- HLQ=&HLQ: Passa o qualificador de alto nível (AWS.M2) para localizar bibliotecas de entrada e saída

**Validação de Entrada:**
- O procedimento BUILDBAT deve estar disponível e ser válido no contexto JCL
- Os parâmetros MEM e HLQ devem ser valores válidos que correspondam a recursos existentes
- O programa fonte deve estar em um dataset acessível conforme definido no procedimento BUILDBAT

**Tratamento de Erros:**
- Se o procedimento BUILDBAT não existir ou contiver erros, o job falhará com erro JCL
- Se os parâmetros passados forem inválidos, o procedimento reportará erro durante execução
- Erros de compilação COBOL são capturados e reportados através do MSGLEVEL configurado
- Falhas na localização do programa fonte resultam em erro de dataset não encontrado

**Dependências:**
- Depende criticamente do procedimento 'BUILDBAT' estar definido e acessível
- Depende da configuração correta de JCLLIB para localizar o procedimento
- Depende do programa COBOL fonte estar disponível no dataset apropriado
- Depende de todas as bibliotecas de entrada (copybooks, includes) estarem disponíveis
- Integra-se com o compilador COBOL do mainframe (tipicamente IBM COBOL/370 ou Enterprise COBOL)

**Casos Extremos:**
- Se o procedimento BUILDBAT for muito complexo, pode exceder o tempo limite de 1440 minutos
- Se o programa COBOL for muito grande, pode exceder a memória alocada de 0M
- Se houver conflitos de nomes entre múltiplos programas compilados simultaneamente, podem ocorrer erros de dataset já alocado
 

#### Referências
<div class="badges">
  <a href="/BATCH/CNJBATMP" class="badge">CNJBATMP</a>
</div>
 

### Obtenção de Data e Hora do Sistema

Esta subtarefa obtém a data e hora atuais do sistema usando comandos CICS ABSTIME e FORMATTIME. Regras de negócio: O comando CICS ABSTIME retorna o tempo absoluto do sistema em formato numérico (WS-ABS-TIME, PIC S9(15) COMP-3). Este valor é então formatado usando CICS FORMATTIME com os seguintes parâmetros: MMDDYYYY (formato de data MM-DD-YYYY com separador '-'), TIME (formato de hora HH:MM:SS). A data é armazenada em WS-MMDDYYYY (10 caracteres) e a hora em WS-TIME (8 caracteres). Validação: Os campos WS-DATE-TIME são inicializados com INITIALIZE REPLACING NUMERIC BY antes de cada uso para garantir limpeza de dados anteriores. Tratamento de erros: Não há tratamento explícito de erro para ABSTIME/FORMATTIME; assume-se que sempre retornam com sucesso. Dependências: Requer integração com CICS para acesso ao relógio do sistema. A data e hora obtidas são utilizadas na construção da mensagem de resposta.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 

### Construção e Envio de Mensagem de Resposta com Data e Hora

Esta subtarefa constrói uma mensagem de resposta contendo a data e hora do sistema e a envia para a fila de resposta. Regras de negócio: A mensagem é construída usando STRING COBOL concatenando 'SYSTEM DATE : ' + WS-MMDDYYYY + 'SYSTEM TIME : ' + WS-TIME. O resultado é armazenado em REPLY-MESSAGE (máximo 1000 caracteres). A mensagem é então copiada para MQ-BUFFER para envio via MQPUT. O descritor de mensagem (MQMD) é configurado com: MSGID = SAVE-MSGID (ID da mensagem original), CORRELID = SAVE-CORELID (ID de correlação da mensagem original), FORMAT = MQFMT-STRING (formato de string), CODEDCHARSETID = MQCCSI-Q-MGR (charset do gerenciador de filas). As opções de PUT incluem MQPMO-SYNCPOINT, MQPMO-DEFAULT-CONTEXT e MQPMO-FAIL-IF-QUIESCING. Validação: Se MQ-CONDITION-CODE = MQCC-OK, a mensagem foi enviada com sucesso. Tratamento de erros: Se MQ-CONDITION-CODE não for MQCC-OK, a mensagem de erro 'MQPUT ERR' é registrada com código de condição, código de razão e nome da fila de resposta. A transação é encerrada via 9000-ERROR e 8000-TERMINATION. Dependências: Depende da obtenção bem-sucedida de data e hora (subtarefa anterior), da abertura da fila de resposta (subtarefa 3) e da leitura da mensagem de requisição (subtarefa 5).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 

### Inicialização e Validação de Sessão de Usuário

Esta subtarefa é responsável por inicializar a sessão do usuário regular quando ele acessa o menu principal. O programa verifica se há uma área de comunicação (COMMAREA) válida recebida da transação anterior. Se EIBCALEN = 0 (nenhum dado de comunicação), o usuário é redirecionado para a tela de login (COSGN00C). Se EIBCALEN > 0, os dados da COMMAREA são carregados e validados. A flag CDEMO-PGM-REENTER é verificada para determinar se é a primeira entrada no programa ou um retorno após processamento. Na primeira entrada, a tela do menu é enviada com LOW-VALUES (limpeza de dados anteriores). Em retornos subsequentes, a entrada do usuário é processada. O programa mantém o contexto da sessão através da COMMAREA, preservando informações de transação (WS-TRANID = 'CM00'), programa (WS-PGMNAME = 'COMEN01C') e tipo de usuário. Dependências incluem a estrutura CARDDEMO-COMMAREA que armazena informações de contexto da sessão, e o programa de login COSGN00C para redirecionamento de usuários não autenticados.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>
</div>
 

### Validação de Entrada e Processamento de Opção de Menu

Esta subtarefa processa a seleção do usuário no menu de opções. Quando o usuário pressiona ENTER, o programa extrai o valor numérico inserido no campo OPTIONI, removendo espaços em branco e convertendo para formato numérico (WS-OPTION). A validação ocorre em três níveis: (1) Verificação de formato numérico - o valor deve ser estritamente numérico; (2) Verificação de intervalo - o valor deve estar entre 1 e CDEMO-MENU-OPT-COUNT (número máximo de opções disponíveis) e não pode ser zero; (3) Verificação de permissão de acesso - se o usuário é do tipo 'USER' (não administrador) e a opção selecionada tem tipo 'A' (apenas administrador), o acesso é negado. Exemplos de validação: se o usuário digita '5' e CDEMO-MENU-OPT-COUNT = 12, a opção é válida; se digita '15', retorna erro 'Please enter a valid option number...'; se digita 'ABC', retorna erro de formato não numérico; se digita '0', retorna erro de valor inválido. Mensagens de erro são armazenadas em WS-MESSAGE e exibidas na tela com a flag WS-ERR-FLG ativada. O programa retorna a opção selecionada em OPTIONO para confirmação visual ao usuário. Dependências incluem a estrutura CDEMO-MENU-OPT-COUNT que define o número de opções, CDEMO-USRTYP-USER que indica o tipo de usuário, e CDEMO-MENU-OPT-USRTYPE que define restrições de acesso por opção.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>
</div>
 

### Roteamento Dinâmico para Programas de Funcionalidade

Esta subtarefa implementa o roteamento dinâmico para transferir o controle do programa de menu para o programa de funcionalidade selecionado pelo usuário. O programa utiliza a instrução CICS XCTL (eXecute ConTroL) para transferir o controle sem retorno. Antes da transferência, o programa valida se o programa destino está instalado usando CICS INQUIRE PROGRAM. Se o programa COPAUS0C (programa especial de pausa) é selecionado, uma verificação adicional é realizada: se EIBRESP = DFHRESP(NORMAL), o programa está disponível e a transferência ocorre; caso contrário, uma mensagem de erro em vermelho (DFHRED) é exibida: 'This option [NOME_OPCAO] is not installed...'. Para opções com nomes começando com 'DUMMY', uma mensagem em verde (DFHGREEN) é exibida: 'This option [NOME_OPCAO] is coming soon ...', indicando funcionalidade futura. Para outras opções, a transferência ocorre diretamente. Durante a transferência, a COMMAREA é passada com contexto atualizado: CDEMO-FROM-TRANID recebe WS-TRANID ('CM00'), CDEMO-FROM-PROGRAM recebe WS-PGMNAME ('COMEN01C'), e CDEMO-PGM-CONTEXT é zerado. O programa destino é obtido de CDEMO-MENU-OPT-PGMNAME(WS-OPTION). Dependências incluem a estrutura de configuração de menu (CDEMO-MENU-OPT-PGMNAME, CDEMO-MENU-OPT-NAME), o mecanismo CICS XCTL para transferência de controle, e a COMMAREA para passagem de contexto entre programas.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>
</div>
 

### Processamento de Teclas de Função e Navegação

Esta subtarefa gerencia as interações do usuário com teclas de função especiais. O programa monitora dois eventos principais: (1) DFHENTER - quando o usuário pressiona a tecla Enter, o programa executa PROCESS-ENTER-KEY para processar a opção selecionada; (2) DFHPF3 - quando o usuário pressiona a tecla de função PF3 (logout/sair), o programa executa RETURN-TO-SIGNON-SCREEN para retornar à tela de login. Para qualquer outra tecla pressionada (OTHER), o programa define WS-ERR-FLG = 'Y' e exibe a mensagem de erro CCDA-MSG-INVALID-KEY ('Invalid key pressed'), mantendo o usuário na tela do menu. O programa utiliza EVALUATE TRUE com EIBAID (Electronic Information Bureau - Aid Key) para determinar qual tecla foi pressionada. A tecla PF3 atualiza CDEMO-TO-PROGRAM com 'COSGN00C' (programa de login) antes de executar a transferência. Dependências incluem DFHAID (definições de teclas CICS), EIBAID (identificador da tecla pressionada), e o programa de login COSGN00C para redirecionamento.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>
</div>
 

### Construção e Exibição Dinâmica do Menu de Opções

Esta subtarefa constrói e exibe dinamicamente as opções de menu disponíveis para o usuário. O programa itera através de todas as opções disponíveis (WS-IDX de 1 até CDEMO-MENU-OPT-COUNT) e formata cada opção como: '[NÚMERO]. [NOME_OPCAO]'. Por exemplo, se CDEMO-MENU-OPT-NUM(1) = '1' e CDEMO-MENU-OPT-NAME(1) = 'View Account Balance', a saída será '1. View Account Balance'. Cada opção formatada é armazenada em WS-MENU-OPT-TXT e mapeada para o campo de saída correspondente na tela (OPTN001O até OPTN012O), suportando até 12 opções no menu. O programa utiliza STRING com DELIMITED BY SIZE para concatenar o número da opção, um ponto, um espaço e o nome da opção. A estrutura de dados CDEMO-MENU-OPT-NAME contém os nomes das opções, que são truncados no espaço em branco durante a concatenação. O programa também popula informações de cabeçalho incluindo títulos (CCDA-TITLE01, CCDA-TITLE02), nome da transação (WS-TRANID), nome do programa (WS-PGMNAME), data atual (formatada como MM-DD-YY) e hora atual (formatada como HH:MM:SS). A data é extraída de FUNCTION CURRENT-DATE e reformatada para o padrão esperado. Dependências incluem a estrutura de configuração de menu (CDEMO-MENU-OPT-NUM, CDEMO-MENU-OPT-NAME, CDEMO-MENU-OPT-COUNT), a estrutura de mapa CICS (COMEN1AO), e as funções de data/hora do COBOL.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>
</div>
 

### Envio e Recebimento de Dados da Tela CICS

Esta subtarefa gerencia a comunicação entre o programa e a tela do terminal CICS. O programa utiliza dois comandos CICS principais: (1) CICS SEND - envia dados para a tela do usuário usando o mapa 'COMEN1A' do mapset 'COMEN01'. O comando SEND inclui a flag ERASE para limpar a tela antes de exibir novos dados. Os dados são enviados a partir da estrutura COMEN1AO (output). (2) CICS RECEIVE - recebe dados do usuário da tela, armazenando em COMEN1AI (input). O comando RECEIVE inclui tratamento de resposta com RESP(WS-RESP-CD) e RESP2(WS-REAS-CD) para capturar códigos de erro. O programa envia a tela em dois cenários: (1) Na primeira entrada (CDEMO-PGM-REENTER = FALSE), a tela é enviada com LOW-VALUES para inicializar todos os campos; (2) Após processar entrada do usuário, a tela é reenviada com dados atualizados, incluindo mensagens de erro se aplicável. Mensagens de erro são armazenadas em ERRMSGO (campo de mensagem de erro na tela) com código de cor ERRMSGC (DFHRED para erros, DFHGREEN para avisos). O programa aguarda a entrada do usuário através de RECEIVE, que bloqueia até que o usuário pressione uma tecla. Dependências incluem as estruturas de mapa CICS (COMEN1AI, COMEN1AO), o mapset 'COMEN01', e os comandos CICS SEND/RECEIVE.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>
</div>
 

### Retorno à Tela de Login e Encerramento de Sessão

Esta subtarefa implementa o logout do usuário e o retorno à tela de login. Quando o usuário pressiona PF3 ou quando a sessão é encerrada, o programa executa RETURN-TO-SIGNON-SCREEN. Esta rotina verifica se CDEMO-TO-PROGRAM contém um valor válido (não LOW-VALUES e não SPACES); se não contiver, define CDEMO-TO-PROGRAM = 'COSGN00C' (programa de login padrão). Em seguida, executa CICS XCTL para transferir o controle para o programa de login especificado. Diferentemente da transferência para programas de funcionalidade, o retorno ao login não passa COMMAREA, limpando completamente o contexto da sessão anterior. O programa de login (COSGN00C) é responsável por exibir a tela de autenticação e solicitar novas credenciais. Este mecanismo garante que usuários não autenticados não possam acessar funcionalidades do sistema. Dependências incluem CDEMO-TO-PROGRAM (programa destino de logout), CDEMO-FROM-PROGRAM (programa de origem), e o programa de login COSGN00C.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>
</div>
 

### Controle de Fluxo de Transação CICS e Manutenção de Contexto

Esta subtarefa gerencia o ciclo de vida da transação CICS e mantém o contexto entre chamadas. O programa utiliza EXEC CICS RETURN com TRANSID e COMMAREA para manter a transação ativa e preservar o contexto. TRANSID = 'CM00' define que a próxima entrada do usuário será roteada para este mesmo programa. A COMMAREA (CARDDEMO-COMMAREA) é serializada e retornada ao CICS, permitindo que dados de contexto sejam preservados entre invocações. O tamanho da COMMAREA é verificado através de EIBCALEN (Electronic Information Bureau - Communication Area Length). Se EIBCALEN = 0, significa que é a primeira invocação (sem contexto anterior). Se EIBCALEN > 0, os dados anteriores são desserializados: MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA. A flag CDEMO-PGM-REENTER é utilizada para rastrear se é a primeira entrada ou um retorno. Na primeira entrada, CDEMO-PGM-REENTER é definida como TRUE e a tela é enviada. Em retornos subsequentes, a entrada do usuário é processada. Este mecanismo permite que o programa mantenha estado entre múltiplas interações do usuário sem usar arquivos ou banco de dados. Dependências incluem EIBCALEN (tamanho da COMMAREA), DFHCOMMAREA (área de comunicação CICS), CARDDEMO-COMMAREA (estrutura de dados de contexto), e o comando CICS RETURN.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>
</div>
 
 
 