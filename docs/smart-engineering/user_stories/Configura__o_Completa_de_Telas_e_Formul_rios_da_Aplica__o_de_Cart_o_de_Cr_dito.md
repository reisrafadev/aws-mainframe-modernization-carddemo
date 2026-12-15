# Configuração Completa de Telas e Formulários da Aplicação de Cartão de Crédito

## História de Usuário
Como um administrador de sistema, eu quero configurar e compilar todas as telas BMS (Basic Mapping Support) da aplicação de gerenciamento de cartão de crédito, receber e validar entradas do usuário, e exibir as telas formatadas com atributos visuais apropriados, para que os usuários finais possam interagir com a aplicação através de uma interface consistente, responsiva e com feedback visual adequado.


## Critérios de Aceitação

1. DADO que os 16 mapsets CICS estão definidos (COSGN00M, COACT00S, COACTVWS, COACTUPS, COACTDES, COCARD equivalentes, COTRN00S, COTRNVWS, COTRNVDS, COTRNATS, COBIL00S, COADM00S, COTSTP1S, COTSTP2S, COTSTP3S, COTSTP4S) QUANDO o job JCL CBLDBMS é executado ENTÃO cada mapset deve ser compilado com sucesso através do procedimento BUILDBMS e o copybook COBOL correspondente deve ser gerado

2. DADO que um mapset foi compilado com sucesso QUANDO o comando CEMT SET PROG(CICSMAP) NEWCOPY é executado ENTÃO o programa CICS deve ser recarregado na memória sem necessidade de reinicialização do CICS

3. DADO que o usuário insere um ID de conta na tela COACTVW QUANDO a entrada é recebida através de CICS RECEIVE MAP ENTÃO o campo ACCTSIDI deve ser validado quanto a: (1) não estar vazio ou contendo apenas espaços, (2) ser numérico, (3) ser diferente de zero, (4) conter exatamente 11 dígitos

4. DADO que a validação de entrada falha QUANDO o campo está vazio ENTÃO a flag FLG-ACCTFILTER-BLANK deve ser definida como verdadeira e a mensagem de erro 'Account number not provided' deve ser armazenada em WS-RETURN-MSG

5. DADO que a validação de entrada falha QUANDO o valor não é numérico ENTÃO a mensagem de erro 'Account number must be a non zero 11 digit number' deve ser retornada e INPUT-ERROR deve ser definido como verdadeiro

6. DADO que o usuário insere o caractere '*' no campo de ID da conta QUANDO a validação é executada ENTÃO o valor deve ser substituído por LOW-VALUES para indicar uma busca em branco

7. DADO que dados de conta foram encontrados no registro mestre QUANDO a tela CACTVWA é inicializada ENTÃO todos os campos de saída devem ser preenchidos com os valores correspondentes: ACSTTUSO (status), ACURBALO (saldo), ACRDLIMO (limite de crédito), ACSHLIMO (limite de saque), ACRCYCRO (crédito do ciclo), ACRCYDBO (débito do ciclo), ADTOPENO (data de abertura), AEXPDTO (data de expiração), AREISDTO (data de reemissão), AADDGRPO (ID do grupo)

8. DADO que dados de cliente foram encontrados no registro mestre QUANDO a tela CACTVWA é inicializada ENTÃO os campos adicionais devem ser preenchidos: ACSTNUMO (ID do cliente), ACSTSSNO (SSN formatado), ACSTFCOO (FICO score), ACSTDOBO (data de nascimento), ACSFNAMO (primeiro nome), ACSMNAMO (nome do meio), ACSLNAMO (sobrenome), endereço, estado, CEP, país, telefones, ID governamental, ID EFT, indicador de titular

9. DADO que nenhum dado foi encontrado QUANDO a tela é inicializada ENTÃO a tela deve ser exibida em branco com mensagem de prompt apropriada

10. DADO que a tela está sendo preparada para exibição QUANDO a inicialização ocorre ENTÃO todos os campos devem ser limpos com MOVE LOW-VALUES TO CACTVWAO e os campos de cabeçalho devem ser preenchidos com: TITLE01O, TITLE02O, TRNNAMEO ('CAVW'), PGMNAMEO ('COACTVWC')

11. DADO que a tela está sendo preparada QUANDO a data e hora atuais são obtidas ENTÃO a data deve ser formatada como MM-DD-YY em CURDATEO e a hora como HH-MM-SS em CURTIMEO usando FUNCTION CURRENT-DATE

12. DADO que ocorreu um erro de validação QUANDO os atributos do campo ACCTSIDA são configurados ENTÃO a cor deve ser alterada para DFHRED (vermelho) para indicar erro visual ao usuário

13. DADO que o programa está reentrando QUANDO o campo ACCTSIDA está em branco ENTÃO o campo deve ser preenchido com '*' e a cor deve ser definida como DFHRED para indicar entrada obrigatória

14. DADO que o cursor deve ser posicionado em um campo específico QUANDO a tela é formatada ENTÃO MOVE -1 TO ACCTSIDL deve ser executado para forçar o posicionamento do cursor

15. DADO que a tela foi formatada com sucesso QUANDO EXEC CICS SEND MAP é executado ENTÃO os parâmetros devem incluir: MAP('CACTVWA'), MAPSET('COACTVW'), FROM(CACTVWAO), CURSOR, ERASE, FREEKB, RESP(WS-RESP-CD)

16. DADO que CICS SEND MAP foi executado QUANDO WS-RESP-CD retorna DFHRESP(NORMAL) ENTÃO a tela deve ser enviada com sucesso ao terminal do usuário e CDEMO-PGM-REENTER deve ser definido como verdadeiro

17. DADO que a tela foi enviada QUANDO o usuário pressiona uma tecla ENTÃO EIBAID deve ser verificado para determinar a ação: DFHENTER (processar entrada) ou DFHPF3 (retornar ao login)

18. DADO que o usuário pressiona PF3 QUANDO a tecla é processada ENTÃO CDEMO-TO-PROGRAM deve ser definido como 'COSGN00C' e o programa deve retornar à tela de login

19. DADO que o usuário pressiona uma tecla inválida QUANDO a validação de PFKey ocorre ENTÃO WS-ERR-FLG deve ser definido como 'Y', a mensagem de erro deve ser movida para WS-MESSAGE, e a tela deve ser reenviada com a mensagem de erro em ERRMSGO com cor DFHGREEN

20. DADO que o programa está construindo opções de menu QUANDO PERFORM VARYING itera através de CDEMO-ADMIN-OPT-COUNT ENTÃO cada opção deve ser concatenada no formato 'número. nome' (exemplo: '1. Gerenciar Usuários') e mapeada para campos de saída OPTN001O até OPTN010O

21. DADO que existem mais de 10 opções de menu QUANDO o loop PERFORM VARYING continua além de 10 ENTÃO as opções adicionais devem ser ignoradas sem gerar erro (WHEN OTHER CONTINUE)

22. DADO que a tela de menu está sendo preenchida QUANDO os campos de cabeçalho são inicializados ENTÃO TITLE01O e TITLE02O devem receber CCDA-TITLE01 e CCDA-TITLE02, TRNNAMEO deve receber WS-TRANID ('CA00'), PGMNAMEO deve receber WS-PGMNAME ('COADM01C')

23. DADO que a data e hora devem ser exibidas no cabeçalho QUANDO FUNCTION CURRENT-DATE retorna a string de 21 caracteres ENTÃO os componentes devem ser extraídos corretamente: mês (posições 5-6), dia (posições 7-8), ano (últimos 2 dígitos), hora (posições 9-10), minuto (posições 11-12), segundo (posições 13-14)

24. DADO que a data e hora foram extraídas QUANDO a formatação ocorre ENTÃO o resultado deve ser reorganizado em MM-DD-YY para CURDATEO e HH-MM-SS para CURTIMEO

25. DADO que mensagens de informação e erro foram geradas QUANDO a tela é inicializada ENTÃO WS-INFO-MSG deve ser copiada para INFOMSGO e WS-RETURN-MSG deve ser copiada para ERRMSGO

26. DADO que WS-NO-INFO-MESSAGE é verdadeiro QUANDO os atributos de cor da mensagem são configurados ENTÃO INFOMSGC deve ser definido como DFHBMDAR (atributo de campo escuro)

27. DADO que existe uma mensagem de informação a exibir QUANDO os atributos de cor são configurados ENTÃO INFOMSGC deve ser definido como DFHNEUTR (neutro)

28. DADO que o HLQ (High Level Qualifier) é definido como 'AWS.M2' QUANDO o job JCL CBLDBMS é executado ENTÃO o procedimento BUILDBMS deve ser referenciado dinamicamente em &HLQ..CARDDEMO.PRC.UTIL

29. DADO que o job JCL está configurado QUANDO os parâmetros de execução são definidos ENTÃO CLASS deve ser 'A', MSGCLASS deve ser 'H', MSGLEVEL deve ser '(1,1)', REGION deve ser '0M', TIME deve ser '1440'

30. DADO que a compilação de mapset foi concluída QUANDO o MSGCLASS=H captura mensagens ENTÃO todos os erros e avisos devem ser registrados para diagnóstico

31. DADO que um mapset não foi encontrado no LOADLIB QUANDO a transação correspondente tenta exibir a tela ENTÃO a transação deve falhar com mensagem de erro apropriada

32. DADO que ocorreu um erro de compilação de mapset QUANDO o job é reexecutado ENTÃO o erro deve ser corrigido antes da próxima execução

33. DADO que os mapsets devem ser compilados QUANDO o ciclo de desenvolvimento ocorre ENTÃO os mapsets devem estar disponíveis no LOADLIB referenciado antes dos programas que os utilizam

34. DADO que os nomes de mapset seguem a convenção CICS QUANDO os mapsets são definidos ENTÃO os nomes não podem exceder 8 caracteres e devem seguir o padrão: CO (prefixo) + identificador funcional (SGN, ACT, TRN, BIL, ADM, TST) + operação (00, VW, UP, DE, AT, S)

35. DADO que os mapsets são agrupados logicamente QUANDO a aplicação é estruturada ENTÃO cada mapset deve corresponder a uma operação específica (visualizar, atualizar, desativar) e estar organizado por funcionalidade (contas, cartões, transações, administração)
 
 


## Cenários de Teste

1. Verificar que o job JCL CBLDBMS compila com sucesso o mapset COSGN00M (tela de login) e gera o copybook COBOL correspondente

2. Confirmar que após a compilação bem-sucedida, o comando CEMT SET PROG(COSGN00M) NEWCOPY recarrega o programa na memória do CICS sem reinicialização

3. Validar que quando um usuário insere um ID de conta vazio no campo ACCTSIDI, a flag FLG-ACCTFILTER-BLANK é definida e a mensagem 'Account number not provided' é exibida

4. Validar que quando um usuário insere um valor não numérico no campo ACCTSIDI, a mensagem 'Account number must be a non zero 11 digit number' é retornada

5. Validar que quando um usuário insere zero no campo ACCTSIDI, a validação falha e INPUT-ERROR é definido como verdadeiro

6. Validar que quando um usuário insere o caractere '*' no campo ACCTSIDI, o valor é substituído por LOW-VALUES para indicar busca em branco

7. Verificar que quando dados de conta são encontrados, todos os campos de saída (ACSTTUSO, ACURBALO, ACRDLIMO, etc.) são preenchidos corretamente na tela CACTVWA

8. Verificar que quando dados de cliente são encontrados, todos os campos adicionais (ACSTNUMO, ACSTSSNO, ACSTFCOO, etc.) são preenchidos corretamente

9. Verificar que quando nenhum dado é encontrado, a tela CACTVWA é exibida em branco com mensagem de prompt apropriada

10. Confirmar que todos os campos de saída são limpos com MOVE LOW-VALUES TO CACTVWAO antes da inicialização da tela

11. Confirmar que os campos de cabeçalho (TITLE01O, TITLE02O, TRNNAMEO, PGMNAMEO) são preenchidos corretamente durante a inicialização

12. Verificar que a data é formatada corretamente como MM-DD-YY em CURDATEO usando FUNCTION CURRENT-DATE

13. Verificar que a hora é formatada corretamente como HH-MM-SS em CURTIMEO usando FUNCTION CURRENT-DATE

14. Validar que quando ocorre um erro de validação, o campo ACCTSIDA é exibido em cor vermelha (DFHRED) para indicar erro visual

15. Validar que quando o programa reentra com campo em branco, o campo ACCTSIDA é preenchido com '*' e exibido em vermelho (DFHRED)

16. Validar que o cursor é posicionado corretamente no campo ACCTSIDA através de MOVE -1 TO ACCTSIDL

17. Confirmar que EXEC CICS SEND MAP é executado com os parâmetros corretos: MAP('CACTVWA'), MAPSET('COACTVW'), FROM(CACTVWAO), CURSOR, ERASE, FREEKB

18. Confirmar que quando WS-RESP-CD retorna DFHRESP(NORMAL), a tela é enviada com sucesso e CDEMO-PGM-REENTER é definido como verdadeiro

19. Validar que quando o usuário pressiona ENTER, EIBAID é verificado e a entrada é processada corretamente

20. Validar que quando o usuário pressiona PF3, CDEMO-TO-PROGRAM é definido como 'COSGN00C' e o programa retorna à tela de login

21. Validar que quando o usuário pressiona uma tecla inválida (não ENTER ou PF3), WS-ERR-FLG é definido como 'Y' e a mensagem de erro é exibida

22. Verificar que a mensagem de erro é exibida em ERRMSGO com cor DFHGREEN quando uma tecla inválida é pressionada

23. Confirmar que o loop PERFORM VARYING itera corretamente através de CDEMO-ADMIN-OPT-COUNT para construir opções de menu

24. Verificar que cada opção de menu é concatenada no formato correto 'número. nome' (exemplo: '1. Gerenciar Usuários')

25. Verificar que cada opção de menu é mapeada para o campo de saída correto (OPTN001O até OPTN010O) usando EVALUATE WS-IDX

26. Validar que quando existem mais de 10 opções de menu, as opções adicionais são ignoradas sem gerar erro

27. Confirmar que TITLE01O e TITLE02O recebem CCDA-TITLE01 e CCDA-TITLE02 durante o preenchimento do cabeçalho

28. Confirmar que TRNNAMEO recebe WS-TRANID ('CA00') e PGMNAMEO recebe WS-PGMNAME ('COADM01C')

29. Verificar que FUNCTION CURRENT-DATE retorna uma string de 21 caracteres e os componentes são extraídos nas posições corretas

30. Verificar que a data é reorganizada corretamente em formato MM-DD-YY para CURDATEO

31. Verificar que a hora é reorganizada corretamente em formato HH-MM-SS para CURTIMEO

32. Confirmar que WS-INFO-MSG é copiada para INFOMSGO e WS-RETURN-MSG é copiada para ERRMSGO

33. Validar que quando WS-NO-INFO-MESSAGE é verdadeiro, INFOMSGC é definido como DFHBMDAR (atributo de campo escuro)

34. Validar que quando existe uma mensagem de informação, INFOMSGC é definido como DFHNEUTR (neutro)

35. Verificar que o HLQ 'AWS.M2' é utilizado corretamente para referenciar o procedimento BUILDBMS em &HLQ..CARDDEMO.PRC.UTIL

36. Confirmar que os parâmetros de execução do job JCL estão configurados corretamente: CLASS=A, MSGCLASS=H, MSGLEVEL=(1,1), REGION=0M, TIME=1440

37. Verificar que MSGCLASS=H captura todos os erros e avisos durante a compilação de mapset

38. Validar que quando um mapset não é encontrado no LOADLIB, a transação correspondente falha com mensagem de erro apropriada

39. Validar que quando ocorre um erro de compilação de mapset, o erro é corrigido antes da reexecução do job

40. Confirmar que os mapsets estão disponíveis no LOADLIB referenciado antes dos programas que os utilizam

41. Validar que os nomes de mapset não excedem 8 caracteres e seguem a convenção CICS

42. Validar que os nomes de mapset seguem o padrão: CO (prefixo) + identificador funcional + operação

43. Verificar que os mapsets são agrupados logicamente por funcionalidade (contas, cartões, transações, administração)

44. Verificar que cada mapset corresponde a uma operação específica (visualizar, atualizar, desativar)

45. Testar o fluxo completo: compilação de mapset → recarregamento CICS → recebimento de entrada → validação → inicialização de tela → formatação de atributos → envio de tela → processamento de PFKey

46. Testar o cenário de erro: entrada inválida → validação falha → mensagem de erro exibida em vermelho → usuário corrige entrada → reprocessamento bem-sucedido

47. Testar o cenário de navegação: usuário pressiona PF3 → programa retorna à tela de login → CDEMO-TO-PROGRAM é definido como 'COSGN00C'

48. Testar o cenário de menu: opções são construídas dinamicamente → cada opção é exibida no campo correto → usuário seleciona opção → programa processa seleção

49. Testar o cenário de dados não encontrados: usuário insere ID de conta válido → nenhum dado é encontrado → tela é exibida em branco com mensagem de prompt

50. Testar o cenário de dados encontrados: usuário insere ID de conta válido → dados são encontrados → todos os campos são preenchidos corretamente → tela é exibida com dados
 
 


## Diagrama
```mermaid
flowchart TD
    A["Administrador de Sistema"] -->|Executa Job JCL| B["Compilador BMS<br/>CBLDBMS"]
    
    B -->|Compila 16 Mapsets| C["Mapsets CICS<br/>COSGN00M, COACT00S,<br/>COACTVWS, COACTUPS,<br/>COACTDES, COCARD*,<br/>COTRN00S, COTRNVWS,<br/>COTRNVDS, COTRNATS,<br/>COBIL00S, COADM00S,<br/>COTSTP1S-4S"]
    
    C -->|Gera Copybooks| D["Copybooks COBOL<br/>CACTVWA, COSGN00M,<br/>etc."]
    
    B -->|Armazena em| E["LOADLIB CICS<br/>Biblioteca de Programas"]
    
    F["Gerenciador CICS<br/>CEMT"] -->|Recarrega| E
    F -->|SET PROG NEWCOPY| G["Programas CICS<br/>em Memória"]
    
    H["Usuário Final"] -->|Interage com| I["Interface BMS<br/>Telas Formatadas"]
    
    I -->|CICS RECEIVE MAP| J["Receptor de Entrada<br/>Validação de Campos"]
    
    J -->|Valida| K["Regras de Validação<br/>- Não vazio<br/>- Numérico<br/>- Diferente de zero<br/>- 11 dígitos<br/>- Caractere '*'"]
    
    K -->|Sucesso| L["Processador de Lógica<br/>Busca em Banco de Dados"]
    K -->|Erro| M["Gerador de Mensagens<br/>de Erro"]
    
    L -->|Consulta| N["Banco de Dados Mestre<br/>Registros de Conta<br/>Registros de Cliente"]
    
    N -->|Retorna Dados| O["Formatador de Tela<br/>Preenchimento de Campos<br/>Atributos Visuais"]
    
    M -->|Retorna Erro| O
    
    O -->|Inicializa Campos<br/>LOW-VALUES| P["Construtor de Saída<br/>Cabeçalhos, Data/Hora,<br/>Mensagens, Cores"]
    
    P -->|Define Atributos<br/>DFHRED, DFHGREEN,<br/>DFHNEUTR| Q["Formatador de Atributos<br/>Cores e Indicadores<br/>Posicionamento de Cursor"]
    
    Q -->|CICS SEND MAP| I
    
    I -->|Exibe Tela| H
    
    H -->|Pressiona Tecla| R["Processador de PFKey<br/>EIBAID"]
    
    R -->|ENTER| J
    R -->|PF3| S["Navegador de Programa<br/>Retorno ao Login"]
    R -->|Tecla Inválida| M
    
    S -->|Define CDEMO-TO-PROGRAM| T["Gerenciador de Transações<br/>COSGN00C"]
    
    L -->|Sem Dados| U["Inicializador de Tela<br/>Branco com Prompt"]
    U -->|Exibe| I
    
    L -->|Com Dados| V["Preenchedor de Campos<br/>Conta e Cliente"]
    V -->|Mapeia Valores| O
    
    P -->|Constrói Menu| W["Construtor de Opções<br/>Dinâmicas<br/>Até 10 Opções"]
    W -->|Formata| Q
    
    style A fill:#e1f5ff
    style H fill:#e1f5ff
    style I fill:#fff3e0
    style E fill:#f3e5f5
    style G fill:#f3e5f5
    style N fill:#e8f5e9
    style J fill:#fce4ec
    style K fill:#fce4ec
    style O fill:#fff9c4
    style Q fill:#fff9c4
```
 


## Subtarefas

### Definição de Mapsets para Interface de Usuário

Este subtask define todos os mapsets CICS que representam as telas de interface com o usuário da aplicação CardDemo. Mapsets são definições de mapa que descrevem o layout, campos de entrada/saída e atributos de exibição das telas. O componente define 16 mapsets distintos organizados por funcionalidade: (1) COSGN00M - Tela de login para autenticação de usuários; (2) COACT00S - Menu principal de contas; (3) COACTVWS - Tela para visualização de detalhes da conta; (4) COACTUPS - Tela para atualização de informações da conta; (5) COACTDES - Tela para desativação de conta; (6) Mapsets equivalentes para gerenciamento de cartões (COACT00S, COACTVWS, COACTUPS, COACTDES); (7) COTRN00S - Menu de transações; (8) COTRNVWS - Relatório de transações; (9) COTRNVDS - Detalhes de transações específicas; (10) COTRNATS - Tela para adição de novas transações; (11) COBIL00S - Configuração de pagamento de contas; (12) COADM00S - Menu administrativo; (13) COTSTP1S, COTSTP2S, COTSTP3S, COTSTP4S - Telas de teste para validação de programas. Cada mapset é definido com uma descrição clara indicando seu propósito. Regras de negócio: (1) Mapsets são agrupados logicamente por funcionalidade (contas, cartões, transações, administração); (2) Cada mapset corresponde a uma operação específica (visualizar, atualizar, desativar); (3) Os nomes seguem uma convenção: CO (prefixo CardDemo), seguido de identificador funcional (SGN=sign-in, ACT=account, TRN=transaction, BIL=billing, ADM=admin, TST=test), seguido de operação (00=menu, VW=view, UP=update, DE=deactivate, AT=add, S=screen). Validação: (1) Cada mapset deve ser compilado antes da definição no CSD; (2) Os mapsets devem estar disponíveis no LOADLIB referenciado; (3) Nomes de mapset não podem exceder 8 caracteres (padrão CICS). Tratamento de erros: (1) Se um mapset não for encontrado no LOADLIB, a transação correspondente falhará ao tentar exibir a tela; (2) Erros de compilação de mapset devem ser corrigidos antes da reexecução do job. Dependências: (1) Requer que os mapsets sejam compilados usando o compilador CICS BMS (Basic Mapping Support); (2) Depende da disponibilidade do LOADLIB; (3) Mapsets devem ser definidos antes dos programas que os utilizam.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBADMCDJ" class="badge">CBADMCDJ</a>
</div>
 

### Compilação de Mapa BMS CICS

Esta subtarefa é responsável pela compilação de mapas BMS (Basic Mapping Support) do CICS, que definem a estrutura e layout das telas de interface do usuário da aplicação de gerenciamento de cartão de crédito. O componente CBLDBMS executa um job JCL que invoca o procedimento BUILDBMS para compilar um mapa BMS especificado (identificado pela variável CICSMAP) e gerar o copybook correspondente em COBOL. O processo implementa as seguintes regras de negócio: (1) Parametrização flexível através da variável HLQ (High Level Qualifier) definida como 'AWS.M2' para organizar os datasets de forma hierárquica; (2) Referência dinâmica ao procedimento de compilação localizado em &HLQ..CARDDEMO.PRC.UTIL; (3) Suporte a múltiplos mapas através da substituição da variável CICSMAP em todo o JCL. O job é configurado com CLASS=A (prioridade de execução), MSGCLASS=H (classe de mensagens), MSGLEVEL=(1,1) (nível de mensagens detalhado), REGION=0M (região de memória ilimitada) e TIME=1440 (timeout de 24 horas) para garantir tempo suficiente de compilação. A validação de entrada ocorre através da verificação do nome do mapa (CICSMAP) que deve ser substituído em todos os locais do JCL antes da execução. O tratamento de erros é realizado através do MSGCLASS=H que captura todas as mensagens de erro e aviso durante a compilação. A dependência principal é o procedimento BUILDBMS que deve estar disponível na biblioteca de procedimentos especificada. Após a compilação bem-sucedida, o job executa um comando SDSF para modificar o programa CICS (CICSAWSA) e executar 'CEMT SET PROG(CICSMAP) NEWCOPY', que recarrega o programa compilado na memória do CICS sem necessidade de reinicialização, garantindo que as alterações nas telas sejam imediatamente disponibilizadas aos usuários finais. Este mecanismo é crítico para o ciclo de desenvolvimento e manutenção das interfaces de usuário da plataforma de gerenciamento de cartão de crédito.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBLDBMS" class="badge">CBLDBMS</a>
</div>
 

### Recebimento e Validação de Entrada de Mapa CICS

Esta subtarefa é responsável por receber dados do usuário através da tela BMS (Basic Mapping Support) COACTVW e validar a entrada antes do processamento. O componente executa CICS RECEIVE MAP para capturar o ID da conta inserido pelo usuário no campo ACCTSIDI. A validação inclui: (1) Verificação se o campo está vazio ou contém apenas espaços - se verdadeiro, define FLG-ACCTFILTER-BLANK e retorna erro 'Account number not provided'; (2) Verificação se o valor é numérico - se não for, retorna erro 'Account number must be a non zero 11 digit number'; (3) Verificação se o valor é diferente de zero - se for zero, retorna erro de validação; (4) Verificação se o caractere '*' foi inserido - neste caso, substitui por LOW-VALUES para indicar busca em branco. O campo CC-ACCT-ID é preenchido com o valor validado (11 dígitos numéricos). Em caso de erro, INPUT-ERROR é definido como verdadeiro e a mensagem de erro apropriada é armazenada em WS-RETURN-MSG. A resposta CICS (WS-RESP-CD) e código de razão (WS-REAS-CD) são capturados para diagnóstico de falhas.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Inicialização e Formatação de Tela de Visualização de Conta

Esta subtarefa prepara a tela BMS CACTVWA para exibição ao usuário, inicializando todos os campos e atributos. O processo começa com MOVE LOW-VALUES TO CACTVWAO para limpar todos os campos de saída. Em seguida, preenche os campos de cabeçalho: TITLE01O e TITLE02O com valores de CCDA-TITLE01 e CCDA-TITLE02, TRNNAMEO com LIT-THISTRANID ('CAVW'), PGMNAMEO com LIT-THISPGM ('COACTVWC'). A data e hora atuais são obtidas via FUNCTION CURRENT-DATE e formatadas: data como MM-DD-YY em CURDATEO, hora como HH-MM-SS em CURTIMEO. Se dados de conta foram encontrados (FOUND-ACCT-IN-MASTER = verdadeiro), os campos de saída são preenchidos com os valores do registro: ACSTTUSO (status), ACURBALO (saldo atual), ACRDLIMO (limite de crédito), ACSHLIMO (limite de saque), ACRCYCRO (crédito do ciclo), ACRCYDBO (débito do ciclo), ADTOPENO (data de abertura), AEXPDTO (data de expiração), AREISDTO (data de reemissão), AADDGRPO (ID do grupo). Se dados de cliente foram encontrados (FOUND-CUST-IN-MASTER = verdadeiro), campos adicionais são preenchidos: ACSTNUMO (ID do cliente), ACSTSSNO (SSN formatado), ACSTFCOO (FICO score), ACSTDOBO (data de nascimento), ACSFNAMO (primeiro nome), ACSMNAMO (nome do meio), ACSLNAMO (sobrenome), ACSADL1O/ACSADL2O/ACSCITYO (endereço), ACSSTTEO (estado), ACSZIPCO (CEP), ACSCTRYO (país), ACSPHN1O/ACSPHN2O (telefones), ACSGOVTO (ID governamental), ACSEFTCO (ID EFT), ACSPFLGO (indicador de titular). Se nenhum dado foi encontrado, a tela é exibida em branco com mensagem de prompt. A mensagem de informação (WS-INFO-MSG) e mensagem de erro (WS-RETURN-MSG) são copiadas para INFOMSGO e ERRMSGO respectivamente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Configuração de Atributos e Cores de Campo de Tela

Esta subtarefa configura os atributos visuais e comportamentais dos campos da tela BMS. O campo ACCTSIDA (Account ID input) é configurado com DFHBMFSE (atributo de campo protegido) para indicar que é um campo de entrada. O cursor é posicionado em ACCTSIDA com MOVE -1 TO ACCTSIDL (comprimento negativo força posicionamento do cursor). A cor padrão é DFHDFCOL (cor padrão). Se FLG-ACCTFILTER-NOT-OK = verdadeiro (erro de validação), a cor é alterada para DFHRED (vermelho) para indicar erro ao usuário. Se FLG-ACCTFILTER-BLANK = verdadeiro E CDEMO-PGM-REENTER = verdadeiro (reentrada do programa), o campo é preenchido com '*' e a cor é definida como DFHRED para indicar que entrada é obrigatória. O campo INFOMSGC (cor da mensagem de informação) é configurado como DFHBMDAR (atributo de campo escuro) se WS-NO-INFO-MESSAGE = verdadeiro (sem mensagem), ou DFHNEUTR (neutro) se houver mensagem a exibir. Estes atributos fornecem feedback visual ao usuário sobre o estado da validação e campos obrigatórios.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Envio de Tela BMS ao Terminal do Usuário

Esta subtarefa envia a tela formatada ao terminal do usuário através de CICS. O processo executa EXEC CICS SEND MAP com os seguintes parâmetros: MAP(CCARD-NEXT-MAP) = 'CACTVWA', MAPSET(CCARD-NEXT-MAPSET) = 'COACTVW', FROM(CACTVWAO) (dados de saída), CURSOR (posiciona cursor conforme definido em ACCTSIDL), ERASE (limpa a tela antes de enviar), FREEKB (libera o teclado para entrada do usuário), RESP(WS-RESP-CD) (captura código de resposta). Antes do envio, CDEMO-PGM-REENTER é definido como verdadeiro para indicar que o programa está aguardando reentrada do usuário. Se WS-RESP-CD retornar DFHRESP(NORMAL), a tela é enviada com sucesso. Qualquer outro código de resposta indica erro de comunicação CICS. Esta subtarefa é o ponto final de cada ciclo de processamento, apresentando os dados ao usuário e aguardando sua próxima ação.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Mapeamento e Remapeamento de Teclas de Função (PFKeys)

Esta subtarefa gerencia o mapeamento de teclas de função (PFKeys) do terminal CICS. O programa executa PERFORM YYYY-STORE-PFKEY para capturar qual tecla foi pressionada pelo usuário. O EIBAID (AID - Attention Identifier) é verificado para determinar a ação: CCARD-AID-ENTER (tecla Enter) ou CCARD-AID-PFK03 (tecla F3). Se uma tecla inválida é pressionada (não Enter ou F3), o programa força CCARD-AID-ENTER = verdadeiro para reprocessar como entrada normal. Se PFK03 é pressionado, o programa navega para o programa anterior ou menu principal conforme descrito na subtarefa de navegação. Se Enter é pressionado, o programa processa os inputs do usuário. O mapeamento de PFKeys permite que o programa responda a diferentes ações do usuário de forma consistente. Flags como PFK-VALID e PFK-INVALID controlam o fluxo de validação. Esta subtarefa implementa o padrão de controle de entrada do CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Construção Dinâmica de Opções do Menu

Responsável por construir e exibir dinamicamente as opções de menu disponíveis para o usuário administrador. O programa itera através de um array de opções administrativas (CDEMO-ADMIN-OPT-COUNT) utilizando um loop PERFORM VARYING que incrementa WS-IDX de 1 até CDEMO-ADMIN-OPT-COUNT. Para cada opção, concatena o número da opção (CDEMO-ADMIN-OPT-NUM) com um ponto e espaço ('.' + ' ') seguido pelo nome da opção (CDEMO-ADMIN-OPT-NAME) em uma string de 40 caracteres (WS-ADMIN-OPT-TXT). Cada opção é então mapeada para um campo de saída específico da tela (OPTN001O até OPTN010O) usando EVALUATE WS-IDX. Exemplo: se CDEMO-ADMIN-OPT-NUM(1) = '1' e CDEMO-ADMIN-OPT-NAME(1) = 'Gerenciar Usuários', o resultado será '1. Gerenciar Usuários' exibido em OPTN001O. O programa suporta até 10 opções de menu (WHEN 1 até WHEN 10). Validação: se WS-IDX exceder 10, o programa continua sem erro (WHEN OTHER CONTINUE), ignorando opções adicionais. Dependência: requer que CDEMO-ADMIN-OPT-COUNT seja preenchido corretamente pela aplicação chamadora.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>
</div>
 

### Tratamento de Teclas de Função e Navegação

Responsável por processar as teclas de função pressionadas pelo usuário e executar as ações correspondentes. O programa utiliza EVALUATE EIBAID (identificador da tecla pressionada) para determinar a ação: (1) DFHENTER: processa a entrada do usuário chamando PERFORM PROCESS-ENTER-KEY; (2) DFHPF3: retorna à tela de login definindo CDEMO-TO-PROGRAM = 'COSGN00C' e chamando PERFORM RETURN-TO-SIGNON-SCREEN; (3) Qualquer outra tecla (WHEN OTHER): define WS-ERR-FLG = 'Y', move mensagem de erro CCDA-MSG-INVALID-KEY para WS-MESSAGE, e reenvia a tela com a mensagem de erro. Regra de negócio: PF3 é a tecla de saída padrão que sempre retorna ao menu de login. ENTER é a única tecla que processa a seleção de opção. Qualquer outra tecla (PF1, PF2, PF4-PF24, etc.) é considerada inválida. Tratamento de erro: mensagens de erro são armazenadas em WS-MESSAGE e exibidas no campo ERRMSGO OF COADM1AO com cor verde (DFHGREEN). Dependência: requer que CCDA-MSG-INVALID-KEY seja definido na copybook COCOM01Y.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>
</div>
 

### Preenchimento de Informações de Cabeçalho da Tela

Responsável por preencher os campos de cabeçalho da tela de menu com informações do sistema e data/hora atual. O programa obtém a data e hora atual usando MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA, que retorna uma string de 21 caracteres no formato YYYYMMDDHHMMSSNNNNNN (ano, mês, dia, hora, minuto, segundo, centésimos de segundo). Em seguida, extrai e formata os componentes: (1) Mês: WS-CURDATE-MONTH (posições 5-6 de WS-CURDATE-DATA); (2) Dia: WS-CURDATE-DAY (posições 7-8); (3) Ano: WS-CURDATE-YEAR(3:2) (últimos 2 dígitos do ano); (4) Hora: WS-CURTIME-HOURS (posições 9-10); (5) Minuto: WS-CURTIME-MINUTE (posições 11-12); (6) Segundo: WS-CURTIME-SECOND (posições 13-14). Os valores são reorganizados em formato MM-DD-YY (WS-CURDATE-MM-DD-YY) e HH-MM-SS (WS-CURTIME-HH-MM-SS). Exemplo: se FUNCTION CURRENT-DATE retorna '20240315143045000000', então: Mês=03, Dia=15, Ano=24, Hora=14, Minuto=30, Segundo=45, resultando em data '03-15-24' e hora '14-30-45'. Os campos de saída são preenchidos: (1) TITLE01O e TITLE02O recebem CCDA-TITLE01 e CCDA-TITLE02 (títulos da aplicação); (2) TRNNAMEO recebe WS-TRANID ('CA00'); (3) PGMNAMEO recebe WS-PGMNAME ('COADM01C'); (4) CURDATEO recebe data formatada; (5) CURTIMEO recebe hora formatada. Dependência: requer que CCDA-TITLE01 e CCDA-TITLE02 sejam definidos na copybook COCOM01Y.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>
</div>
 
 
 