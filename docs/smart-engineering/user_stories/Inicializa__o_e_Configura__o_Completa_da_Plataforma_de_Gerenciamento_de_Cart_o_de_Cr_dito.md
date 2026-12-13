# Inicialização e Configuração Completa da Plataforma de Gerenciamento de Cartão de Crédito

## História de Usuário
Como um administrador de sistema, eu quero configurar e inicializar completamente a plataforma de gerenciamento de cartão de crédito (CardDemo) no ambiente CICS, para que a aplicação esteja pronta para operação com todos os recursos, programas e transações corretamente definidos e acessíveis aos usuários.


## Critérios de Aceitação

1. DADO que o ambiente CICS TS V5.6 está disponível QUANDO o job CBADMCDJ é executado ENTÃO todos os recursos CICS são criados no CSD (CICS System Definition) sob o grupo CARDDEMO sem erros

2. DADO que os parâmetros de compilação estão configurados QUANDO um programa COBOL CICS é compilado ENTÃO o programa é compilado com sucesso utilizando a classe de prioridade A, região de memória ilimitada (0M) e integração DB2 correta

3. DADO que um usuário administrador acessa a aplicação QUANDO a transação CA00 é iniciada ENTÃO a tela de menu de administração (COADM1A) é exibida com cabeçalho contendo título da aplicação, ID da transação, nome do programa, data e hora atuais

4. DADO que o usuário está na tela de menu de administração QUANDO pressiona PF3 ou a COMMAREA está vazia ENTÃO o controle é transferido para o programa de login padrão (COSGN00C) via XCTL

5. DADO que a COMMAREA possui tamanho zero QUANDO o programa COADM01C é acionado ENTÃO o usuário é redirecionado automaticamente para a tela de login sem exibir o menu

6. DADO que todos os mapsets estão definidos no CSD QUANDO a aplicação é iniciada ENTÃO os mapsets para login, menu de contas, visualização, atualização, desativação, gerenciamento de cartões, transações, pagamento e telas de teste estão disponíveis

7. DADO que as transações CICS (CC00, CCAD, CCT1-CCT4) estão configuradas QUANDO uma transação é acionada ENTÃO ela é roteada corretamente para seu programa correspondente

8. DADO que o HLQ (High Level Qualifier) é parametrizável QUANDO o job é executado com diferentes valores de HLQ ENTÃO os recursos são criados nas bibliotecas corretas conforme o parâmetro SET

9. DADO que o programa COADM01C recebe uma reentrada QUANDO dados da tela anterior são processados ENTÃO a entrada do usuário é validada e mensagens de erro são exibidas para opções inválidas

10. DADO que uma tecla inválida é pressionada no menu de administração QUANDO a tela é reenviada ENTÃO a flag de erro (WS-ERR-FLG) é ativada e mensagem 'Please enter a valid option number...' é exibida

11. DADO que o job de definição de recursos é reexecutado QUANDO o comando DELETE GROUP(CARDDEMO) é descomentado ENTÃO as definições anteriores são removidas evitando conflitos de duplicação

12. DADO que o comando LIST GROUP(CARDDEMO) é executado ao final QUANDO a validação é realizada ENTÃO todas as definições de recursos foram criadas corretamente no CSD

13. DADO que o LOADLIB especificado contém os programas compilados QUANDO a aplicação é iniciada ENTÃO todos os programas COBOL estão acessíveis com permissão DA(ANY)

14. DADO que o STEPLIB aponta para a biblioteca CICS correta (OEM.CICSTS.V05R06M0.CICS.SDFHLOAD) QUANDO o job é executado ENTÃO os componentes CICS necessários são localizados e carregados corretamente

15. DADO que o DSN para DFHCSD existe e está acessível QUANDO o programa DFHCSDUP é executado ENTÃO as definições são gravadas no CSD sem erros de acesso

16. DADO que MSGLEVEL=(1,1) está configurado QUANDO o job é executado ENTÃO todos os níveis de mensagem são capturados em SYSOUT e SYSPRINT para análise

17. DADO que o REGION=0M está definido QUANDO a compilação de programas grandes é realizada ENTÃO memória ilimitada é alocada para completar a compilação com sucesso

18. DADO que TIME=1440 está configurado QUANDO o job é executado ENTÃO o tempo máximo de execução é de 24 horas permitindo compilações complexas

19. DADO que NOTIFY=&SYSUID está ativado QUANDO o job é concluído ENTÃO o usuário que submeteu o job recebe notificação de conclusão

20. DADO que JCLLIB ORDER=&HLQ..PROC.UTIL está configurado QUANDO procedimentos JCL são chamados ENTÃO a ordem de busca é respeitada e procedimentos corretos são localizados

21. DADO que EXPORT SYMLIST=* está ativado QUANDO procedimentos são chamados ENTÃO todos os símbolos JCL são exportados e disponíveis nos procedimentos chamados
 
 


## Cenários de Teste

1. Verificar que o job CBADMCDJ cria a biblioteca de programas (COM2DOLL) apontando corretamente para o LOADLIB da aplicação CardDemo

2. Confirmar que todos os 10 mapsets (login, menu de contas, visualização de contas, atualização de contas, desativação de contas, gerenciamento de cartões, transações, pagamento de contas, menu administrativo e telas de teste) são criados no CSD

3. Validar que as transações CICS (CC00, CCAD, CCT1-CCT4) são mapeadas para seus programas correspondentes e roteiam corretamente

4. Verificar que o programa COADM01C exibe corretamente a data no formato MM-DD-YY e hora no formato HH-MM-SS no cabeçalho da tela

5. Confirmar que o ID da transação 'CA00' e nome do programa 'COADM01C' são exibidos corretamente no cabeçalho do menu de administração

6. Validar que ao pressionar PF3 no menu de administração, o controle é transferido para COSGN00C via XCTL

7. Verificar que quando EIBCALEN = 0, o usuário é redirecionado automaticamente para a tela de login sem exibir o menu

8. Confirmar que uma primeira entrada (CDEMO-PGM-REENTER = FALSE) limpa todos os campos de saída com LOW-VALUES antes de exibir a tela

9. Validar que uma reentrada processa corretamente os dados da tela anterior e valida a entrada do usuário

10. Verificar que teclas inválidas (diferentes de ENTER e PF3) resultam em mensagem de erro e ativação de WS-ERR-FLG = 'Y'

11. Confirmar que o parâmetro HLQ é configurável e permite flexibilidade em diferentes ambientes

12. Validar que cada programa é definido com DA(ANY) permitindo acesso dinâmico

13. Verificar que o comando DELETE GROUP(CARDDEMO) remove corretamente definições anteriores quando descomentado

14. Confirmar que o comando LIST GROUP(CARDDEMO) valida que todas as definições foram criadas corretamente

15. Validar que o DSN para DFHCSD é verificado e deve existir antes da execução

16. Verificar que o LOADLIB especificado contém todos os programas compilados necessários

17. Confirmar que o STEPLIB aponta para OEM.CICSTS.V05R06M0.CICS.SDFHLOAD corretamente

18. Validar que PAGESIZE(60) é aplicado corretamente na configuração

19. Verificar que NOCOMPAT está ativado para modo de compatibilidade desativado

20. Confirmar que mensagens de erro do DFHCSDUP são direcionadas para SYSOUT e SYSPRINT

21. Validar que falhas na execução do DFHCSDUP impedem a operação da aplicação CardDemo

22. Verificar que o procedimento BLDCIDB2 existe e está disponível na biblioteca de procedimentos

23. Confirmar que o SSID corresponde a um subsistema DB2 ativo

24. Validar que MEMNAME é um nome de membro válido (máximo 8 caracteres)

25. Verificar que PLAN é um plano DB2 válido e pré-criado

26. Confirmar que SYSLBLK é um múltiplo válido de tamanho de bloco (3200 é típico)

27. Validar que HLQ não definido resulta em erro de símbolo não definido

28. Verificar que SSID inválido causa falha na pré-compilação DB2

29. Confirmar que MEMNAME inexistente retorna erro de arquivo não encontrado

30. Validar que PLAN inexistente causa falha na linkedição

31. Verificar que CDEMO-TO-PROGRAM vazio é substituído por 'COSGN00C' padrão

32. Confirmar que CDEMO-TO-PROGRAM com LOW-VALUES é tratado como vazio

33. Validar que CDEMO-TO-PROGRAM com SPACES é tratado como vazio

34. Verificar que o grupo CARDDEMO agrupa logicamente todos os recursos relacionados

35. Confirmar que a estrutura de definições segue o padrão de grupo para facilitar gerenciamento

36. Validar que CLASS=A atribui alta prioridade ao job de compilação

37. Verificar que MSGCLASS=H direciona mensagens de erro corretamente

38. Confirmar que REGION=0M aloca memória ilimitada para compilação de programas grandes

39. Validar que TIME=1440 permite até 24 horas de execução para compilações complexas

40. Verificar que a integração DB2 funciona corretamente durante a compilação COBOL CICS

41. Confirmar que todos os programas COBOL mencionados estão compilados e disponíveis no LOADLIB antes da execução

42. Validar que o job CBADMCDJ deve ser executado antes de qualquer operação da aplicação CardDemo

43. Verificar que CICS TS V5.6 ou compatível está disponível no ambiente

44. Confirmar que o CSD (CICS System Definition) existe previamente antes da execução do job
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Sistema"]
    
    Admin -->|Executa Job| JobExec["Job CBADMCDJ<br/>Inicialização da Plataforma"]
    
    JobExec -->|Configura| CSDDef["CSD - CICS System Definition<br/>Grupo CARDDEMO"]
    
    CSDDef -->|Define| Programs["Programas COBOL CICS<br/>COADM01C, COSGN00C, etc"]
    CSDDef -->|Define| Mapsets["Mapsets<br/>Login, Menu, Contas, Cartões, etc"]
    CSDDef -->|Define| Transactions["Transações CICS<br/>CA00, CC00, CCAD, CCT1-CCT4"]
    CSDDef -->|Define| Resources["Recursos CICS<br/>COM2DOLL Library, DA ANY"]
    
    Programs -->|Compilação| Compiler["Compilador COBOL CICS<br/>Classe A, REGION=0M<br/>Integração DB2"]
    Compiler -->|Gera| LoadLib["LOADLIB<br/>Programas Compilados"]
    
    Transactions -->|Roteamento| Router["Roteador de Transações CICS"]
    Router -->|CA00| AdminMenu["Tela Menu Administração<br/>COADM1A"]
    Router -->|CC00, CCAD, CCT1-CCT4| AppScreens["Telas da Aplicação<br/>Contas, Cartões, Transações"]
    
    Mapsets -->|Renderização| UILayer["Camada de Interface<br/>Apresentação de Telas"]
    
    AdminMenu -->|Validação| InputValidation["Validação de Entrada<br/>Opções, Teclas, COMMAREA"]
    
    InputValidation -->|Entrada Válida| Processing["Processamento<br/>Lógica de Negócio"]
    InputValidation -->|Entrada Inválida| ErrorHandler["Tratamento de Erros<br/>Mensagens de Erro"]
    ErrorHandler -->|Reexibe| AdminMenu
    
    InputValidation -->|PF3 ou COMMAREA Vazia| LoginRedirect["Redirecionamento<br/>XCTL para COSGN00C"]
    LoginRedirect -->|Login| UILayer
    
    Processing -->|Acesso| DB2["DB2<br/>Dados de Contas e Cartões"]
    Processing -->|Atualiza Estado| CICSState["Estado CICS<br/>COMMAREA, Flags"]
    
    CICSState -->|Próxima Transação| Router
    
    LoadLib -->|Carregamento| CICSRuntime["Runtime CICS TS V5.6<br/>Execução de Programas"]
    CICSRuntime -->|Executa| Programs
    
    JobExec -->|Validação Final| Verification["Verificação<br/>LIST GROUP CARDDEMO<br/>Confirmação de Recursos"]
    
    Verification -->|Sucesso| Ready["Plataforma Pronta<br/>Para Operação"]
    Verification -->|Erro| Rollback["Rollback<br/>DELETE GROUP CARDDEMO"]
    Rollback -->|Reexecuta| JobExec
    
    Ready -->|Acesso de Usuários| Admin
    
    style JobExec fill:#4A90E2
    style CSDDef fill:#7B68EE
    style Ready fill:#50C878
    style ErrorHandler fill:#FF6B6B
    style LoginRedirect fill:#FFB84D
```
 


## Subtarefas

### Definição de Recursos CICS para Aplicação CardDemo

Este subtask é responsável pela criação e configuração de todos os recursos CICS (Customer Information Control System) necessários para a operação da aplicação CardDemo. O componente CBADMCDJ é um job JCL (Job Control Language) que executa o programa DFHCSDUP para definir recursos no CSD (CICS System Definition). As definições incluem: (1) Biblioteca de programas (COM2DOLL) apontando para o LOADLIB da aplicação; (2) Mapsets que definem as telas de interface do usuário para diferentes funcionalidades (login, menu de contas, visualização de contas, atualização de contas, desativação de contas, gerenciamento de cartões, transações, pagamento de contas, menu administrativo e telas de teste); (3) Programas COBOL que implementam a lógica de negócio para cada funcionalidade; (4) Transações CICS que mapeiam identificadores de transação (como CC00, CCAD, CCT1-CCT4) para seus respectivos programas. O job utiliza parâmetros específicos: REGION=0M (região de memória ilimitada), PAGESIZE(60) para tamanho de página, e NOCOMPAT para modo de compatibilidade desativado. A estrutura segue um padrão de grupo (CARDDEMO) que agrupa logicamente todos os recursos relacionados. Regras de negócio implementadas incluem: (1) Todas as definições são organizadas sob o grupo CARDDEMO para facilitar gerenciamento; (2) O HLQ (High Level Qualifier) é configurável via parâmetro SET para permitir flexibilidade em diferentes ambientes; (3) Cada programa é definido com DA(ANY) permitindo acesso dinâmico; (4) Transações específicas (CC00, CCAD, CCT1-CCT4) são mapeadas para programas específicos para roteamento correto de requisições. Tratamento de casos especiais: (1) O job inclui comentários indicando que se for reexecutado, o comando DELETE GROUP(CARDDEMO) deve ser descomentado para remover definições anteriores e evitar conflitos; (2) O comando LIST GROUP(CARDDEMO) ao final valida que todas as definições foram criadas corretamente. Validação de entrada: (1) O DSN (Data Set Name) para DFHCSD deve existir e estar acessível; (2) O LOADLIB especificado deve conter os programas compilados; (3) O STEPLIB deve apontar para a biblioteca CICS correta (OEM.CICSTS.V05R06M0.CICS.SDFHLOAD). Tratamento de erros: (1) Mensagens de erro são direcionadas para SYSOUT e SYSPRINT para análise; (2) O job possui MSGLEVEL=(1,1) para capturar todos os níveis de mensagem; (3) Falhas na execução do DFHCSDUP impedirão a operação da aplicação. Dependências: (1) Requer CICS TS V5.6 ou compatível; (2) Depende da existência prévia do CSD (CICS System Definition); (3) Requer que todos os programas COBOL mencionados estejam compilados e disponíveis no LOADLIB; (4) Deve ser executado antes de qualquer operação da aplicação CardDemo.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBADMCDJ" class="badge">CBADMCDJ</a>
</div>
 

### Configuração de Parâmetros de Compilação e Ambiente

Esta subtarefa gerencia a configuração de todos os parâmetros necessários para a compilação correta de programas COBOL CICS com integração DB2. Ela estabelece o ambiente de compilação, define as bibliotecas de entrada e saída, e configura os parâmetros de otimização.

Parâmetros de Configuração:
- JOB NAME: 'Compile CICS DB2 PGM' - Identifica o propósito do job no sistema
- CLASS=A: Classe de prioridade do job (alta prioridade)
- MSGCLASS=H: Classe de mensagem para saída de erros
- MSGLEVEL=(1,1): Nível de mensagens (1=todas as mensagens, 1=todas as mensagens de alocação)
- REGION=0M: Região de memória (0M = memória ilimitada, necessária para compilação de programas grandes)
- NOTIFY=&SYSUID: Notificação ao usuário que submeteu o job
- TIME=1440: Tempo máximo de execução em minutos (1440 minutos = 24 horas)

Configurações de Biblioteca:
- JCLLIB ORDER=&HLQ..PROC.UTIL: Define a ordem de busca para procedimentos JCL
- EXPORT SYMLIST=*: Exporta todos os símbolos JCL para que possam ser utilizados em procedimentos chamados

Validações de Configuração:
- Validação de Qualificador HLQ: Deve ser um qualificador válido no sistema de arquivos mainframe (máximo 44 caracteres)
- Validação de SSID: Deve corresponder a um subsistema DB2 ativo
- Validação de MEMNAME: Deve ser um nome de membro válido (máximo 8 caracteres)
- Validação de PLAN: Deve ser um plano DB2 válido e pré-criado
- Validação de SYSLBLK: Deve ser um múltiplo válido de tamanho de bloco (3200 é um valor típico)

Tratamento de Erros:
- Se HLQ não for definido, o job falha com erro de símbolo não definido
- Se SSID não for válido, a pré-compilação DB2 falha
- Se MEMNAME não existir, o compilador retorna erro de arquivo não encontrado
- Se PLAN não existir, a linkedição falha

Dependências:
- Depende da existência de procedimento BLDCIDB2 na biblioteca de procedimentos
- Depende da configuração correta do ambiente mainframe
- Depende da disponibilidade de espaço em disco para armazenar o programa compilado
 

#### Referências
<div class="badges">
  <a href="/BATCH/CIDBCMP" class="badge">CIDBCMP</a>
</div>
 

### Apresentação do Menu de Administração

Responsável pela exibição da tela de menu principal para usuários administradores. O programa recebe a comunicação da aplicação através da COMMAREA (área de comunicação CICS) e verifica se é a primeira entrada (CDEMO-PGM-REENTER = FALSE) ou uma reentrada. Na primeira entrada, limpa todos os campos de saída (LOW-VALUES) e envia a tela do menu. Em reentradas, recebe os dados da tela anterior e processa a entrada do usuário. A tela exibe informações de cabeçalho incluindo: título da aplicação (CCDA-TITLE01 e CCDA-TITLE02), ID da transação (WS-TRANID = 'CA00'), nome do programa (WS-PGMNAME = 'COADM01C'), data atual (formatada como MM-DD-YY) e hora atual (formatada como HH-MM-SS). O programa utiliza o mapa COADM1A do mapset COADM01 para renderizar a interface. Regra de negócio: se EIBCALEN (tamanho da COMMAREA) for zero, o usuário é redirecionado para a tela de login (COSGN00C). Tratamento de erro: qualquer tecla pressionada que não seja ENTER ou PF3 resulta em mensagem de erro 'Please enter a valid option number...' e a tela é reenviada com a flag de erro ativada (WS-ERR-FLG = 'Y').
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>
</div>
 

### Retorno à Tela de Login

Responsável por rotear o usuário de volta à tela de login quando solicitado (via PF3 ou EIBCALEN = 0). O programa verifica se CDEMO-TO-PROGRAM contém um valor válido (não LOW-VALUES e não SPACES); se não, define CDEMO-TO-PROGRAM = 'COSGN00C' (programa padrão de login). Em seguida, executa EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) para transferir o controle para o programa de login. Regra de negócio: se CDEMO-TO-PROGRAM for vazio ou nulo, o programa assume que o destino é 'COSGN00C'. Isso garante que o usuário sempre retorne a um programa de login válido. Dependência: requer que CDEMO-TO-PROGRAM seja preenchido pela aplicação chamadora ou use o padrão 'COSGN00C'.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>
</div>
 
 
 