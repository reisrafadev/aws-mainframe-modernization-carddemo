# Gerenciamento Completo de Dados de Cartão de Crédito com Listagem, Filtro e Navegação

## História de Usuário
Como um usuário do sistema de gerenciamento de cartões de crédito, eu quero listar, filtrar, selecionar e navegar através de cartões de crédito com validações apropriadas e controle de acesso baseado em perfil, para que eu possa visualizar detalhes ou atualizar informações de cartões de forma segura e eficiente.


## Critérios de Aceitação

1. DADO que um usuário administrador acessa o programa COCRDLIC sem contexto de conta (EIBCALEN = 0) QUANDO o programa é inicializado ENTÃO todos os cartões do sistema são listados com paginação de 7 linhas por página

2. DADO que um usuário comum acessa o programa COCRDLIC QUANDO o programa é inicializado ENTÃO apenas os cartões associados à sua conta (armazenada em COMMAREA) são exibidos

3. DADO que o usuário fornece critérios de filtro (conta com 11 dígitos numéricos e/ou número de cartão com 16 caracteres) QUANDO os filtros são validados ENTÃO o programa verifica se pelo menos um filtro é válido ou em branco antes de processar a leitura

4. DADO que ambos os filtros de entrada estão inválidos (WS-EDIT-ACCT-FLAG = '0' E WS-EDIT-CARD-FLAG = '0') QUANDO o programa tenta processar ENTÃO a leitura do arquivo é pulada e a mensagem 'INVALID ACTION CODE' é exibida

5. DADO que o programa recupera registros do arquivo CARDDAT usando o índice CARDAIX QUANDO nenhum registro é encontrado ENTÃO a mensagem 'NO RECORDS FOUND FOR THIS SEARCH CONDITION' é exibida na tela

6. DADO que a listagem contém múltiplos registros QUANDO o usuário pressiona PF8 (Page Down) E CA-NEXT-PAGE-EXISTS = 'Y' ENTÃO o programa incrementa WS-CA-SCREEN-NUM e exibe a próxima página de cartões

7. DADO que o usuário está em uma página que não é a primeira QUANDO o usuário pressiona PF7 (Page Up) ENTÃO o programa decrementa WS-CA-SCREEN-NUM e exibe a página anterior de cartões

8. DADO que o usuário está na primeira página QUANDO o usuário pressiona PF7 (Page Up) ENTÃO a lista é reexibida sem mudança de página

9. DADO que o usuário está na última página QUANDO o usuário pressiona PF8 (Page Down) ENTÃO a lista permanece inalterada

10. DADO que o usuário marca um cartão com 'S' (visualizar) ou 'U' (atualizar) na coluna WS-EDIT-SELECT QUANDO apenas uma seleção é feita ENTÃO o programa transfere o contexto para o programa apropriado (COCRDSLC para visualização ou COCRDUPC para atualização) via XCTL

11. DADO que o usuário marca múltiplos cartões para seleção QUANDO o programa valida as entradas ENTÃO a mensagem 'PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE' é exibida e o usuário permanece na tela de listagem

12. DADO que o usuário não marca nenhum cartão QUANDO o usuário pressiona Enter ENTÃO o programa continua exibindo a lista sem executar ação

13. DADO que um valor inválido (diferente de 'S', 'U', espaço em branco ou LOW-VALUES) é inserido no campo de seleção QUANDO o programa valida a entrada ENTÃO WS-ROW-CRDSELECT-ERROR é marcado como '1' e o campo é destacado em vermelho com '*'

14. DADO que o usuário pressiona PF3 (Return) QUANDO o programa processa a tecla de função ENTÃO o programa executa XCTL para o programa COMEN01C (menu principal) passando a COMMAREA atualizada

15. DADO que uma tecla de função inválida é pressionada QUANDO o programa valida a entrada ENTÃO a tecla é convertida para Enter ou ignorada e o usuário é solicitado a tentar novamente

16. DADO que o programa é executado pela primeira vez (EIBCALEN = 0) QUANDO a inicialização ocorre ENTÃO CARDDEMO-COMMAREA é inicializada com WS-CA-SCREEN-NUM = 1, CDEMO-USRTYP-USER = TRUE e CDEMO-PGM-ENTER = TRUE

17. DADO que o programa retorna do mesmo programa (CDEMO-FROM-PROGRAM = LIT-THISPGM) QUANDO a execução ocorre ENTÃO os dados da COMMAREA são recuperados e o contexto anterior é restaurado

18. DADO que o programa é chamado de um programa diferente (CDEMO-FROM-PROGRAM ≠ LIT-THISPGM) QUANDO CDEMO-PGM-ENTER = TRUE ENTÃO o contexto é reinicializado para começar do zero

19. DADO que a COMMAREA está corrompida ou incompleta QUANDO o programa tenta recuperar dados ENTÃO o programa reinicializa automaticamente

20. DADO que a tela de listagem é formatada QUANDO os dados são preparados para envio ENTÃO títulos (CCDA-TITLE01, CCDA-TITLE02), nome da transação, nome do programa, data e hora atuais são incluídos

21. DADO que linhas de dados estão vazias (WS-EACH-CARD = LOW-VALUES) QUANDO a tela é formatada ENTÃO essas linhas não são exibidas

22. DADO que um campo contém erro de validação QUANDO a tela é formatada ENTÃO o campo é destacado em vermelho (DFHRED) e marcado com '*'

23. DADO que FLG-PROTECT-SELECT-ROWS-YES = '1' QUANDO a tela é formatada ENTÃO todos os campos de seleção são protegidos (não editáveis)

24. DADO que o usuário preenche a tela e pressiona Enter QUANDO o programa recebe o mapa (2000-RECEIVE-MAP) ENTÃO os valores dos campos de seleção (CRDSEL1I-CRDSEL7I) são recuperados e armazenados em WS-EDIT-SELECT-ARRAY

25. DADO que a leitura progressiva (9000-READ-FORWARD) é executada QUANDO o programa lê do arquivo CARDDAT usando o índice CARDAIX ENTÃO até 7 registros são recuperados e armazenados em WS-SCREEN-ROWS com WS-CA-FIRST-CARD-NUM e WS-CA-LAST-CARD-NUM atualizados

26. DADO que mais de 7 registros são encontrados durante a leitura progressiva QUANDO o programa processa os resultados ENTÃO CA-NEXT-PAGE-EXISTS é definido como 'Y'

27. DADO que a leitura regressiva (9100-READ-BACKWARDS) é executada QUANDO o usuário pressiona PF7 ENTÃO até 7 registros são recuperados em ordem reversa e armazenados em WS-SCREEN-ROWS

28. DADO que um erro de arquivo ocorre durante a leitura (RESP ≠ 0) QUANDO o programa processa a resposta ENTÃO a mensagem de erro é construída em WS-FILE-ERROR-MESSAGE com detalhes da operação, arquivo, RESP e RESP2

29. DADO que o usuário seleciona um cartão com 'S' QUANDO a transferência de contexto ocorre ENTÃO CDEMO-ACCT-ID e CDEMO-CARD-NUM são atualizados com os dados do cartão selecionado e XCTL é executado para COCRDSLC

30. DADO que o usuário seleciona um cartão com 'U' QUANDO a transferência de contexto ocorre ENTÃO CDEMO-ACCT-ID e CDEMO-CARD-NUM são atualizados com os dados do cartão selecionado e XCTL é executado para COCRDUPC

31. DADO que a transferência de contexto é preparada QUANDO o programa atualiza a COMMAREA ENTÃO CDEMO-FROM-TRANID = 'CCLI', CDEMO-FROM-PROGRAM = 'COCRDLIC', CDEMO-LAST-MAPSET = 'COCRDLI' e CDEMO-LAST-MAP = 'CCRDLIA' são definidos

32. DADO que o arquivo CARDDAT está disponível e acessível QUANDO o programa tenta ler registros ENTÃO os dados são recuperados com sucesso do arquivo VSAM KSDS

33. DADO que o arquivo mestre de cartões foi atualizado via job JCL 'CARDFILE.jcl' QUANDO o programa executa a leitura ENTÃO os dados mais recentes de cartões (número, status, data de validade, limite) são refletidos na listagem

34. DADO que o job JCL 'CARDFILE.jcl' é executado QUANDO a atualização de dados de cartão ocorre ENTÃO o arquivo mestre de cartões é sincronizado com informações críticas e cada cartão é validado como associado a uma conta válida

35. DADO que a atualização de dados de conta foi concluída com sucesso QUANDO o job 'CARDFILE.jcl' é executado ENTÃO a atualização de dados de cartão pode prosseguir com garantia de que todas as contas referenciadas existem
 
 


## Cenários de Teste

1. Verificar que um usuário administrador sem contexto de conta vê todos os cartões do sistema quando acessa o programa COCRDLIC pela primeira vez

2. Verificar que um usuário comum vê apenas os cartões associados à sua conta quando acessa o programa COCRDLIC

3. Verificar que a validação de filtro rejeita contas com menos ou mais de 11 dígitos numéricos

4. Verificar que a validação de filtro rejeita números de cartão com menos ou mais de 16 caracteres

5. Verificar que a validação de filtro aceita campos em branco como critério de pesquisa aberta

6. Verificar que quando ambos os filtros são inválidos, a mensagem 'INVALID ACTION CODE' é exibida e nenhuma leitura de arquivo é realizada

7. Verificar que quando nenhum registro é encontrado, a mensagem 'NO RECORDS FOUND FOR THIS SEARCH CONDITION' é exibida

8. Verificar que a listagem exibe no máximo 7 linhas por página

9. Verificar que PF8 (Page Down) avança para a próxima página quando CA-NEXT-PAGE-EXISTS = 'Y'

10. Verificar que PF8 (Page Down) não avança quando está na última página

11. Verificar que PF7 (Page Up) retrocede para a página anterior quando não está na primeira página

12. Verificar que PF7 (Page Up) não retrocede quando está na primeira página

13. Verificar que Enter retorna à primeira página

14. Verificar que o usuário pode selecionar um cartão com 'S' para visualizar detalhes

15. Verificar que o usuário pode selecionar um cartão com 'U' para atualizar

16. Verificar que múltiplas seleções resultam na mensagem 'PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE'

17. Verificar que nenhuma seleção permite que o programa continue exibindo a lista

18. Verificar que valores inválidos no campo de seleção (diferentes de 'S', 'U', espaço ou LOW-VALUES) são marcados como erro

19. Verificar que campos com erro são destacados em vermelho e marcados com '*'

20. Verificar que PF3 (Return) executa XCTL para o programa COMEN01C (menu principal)

21. Verificar que a COMMAREA é atualizada corretamente antes da transferência para outro programa

22. Verificar que o contexto é restaurado corretamente quando o programa retorna do mesmo programa

23. Verificar que o contexto é reinicializado quando o programa é chamado de um programa diferente

24. Verificar que a tela de listagem inclui títulos, nome da transação, nome do programa, data e hora atuais

25. Verificar que linhas vazias não são exibidas na tela

26. Verificar que campos protegidos (FLG-PROTECT-SELECT-ROWS-YES = '1') não podem ser editados

27. Verificar que a leitura progressiva recupera até 7 registros do arquivo CARDDAT

28. Verificar que WS-CA-FIRST-CARD-NUM e WS-CA-LAST-CARD-NUM são atualizados corretamente durante a leitura progressiva

29. Verificar que CA-NEXT-PAGE-EXISTS é definido como 'Y' quando mais de 7 registros são encontrados

30. Verificar que a leitura regressiva recupera registros em ordem reversa quando PF7 é pressionado

31. Verificar que erros de arquivo (RESP ≠ 0) resultam em mensagem de erro detalhada com operação, arquivo, RESP e RESP2

32. Verificar que a transferência de contexto para COCRDSLC ocorre quando 'S' é selecionado

33. Verificar que a transferência de contexto para COCRDUPC ocorre quando 'U' é selecionado

34. Verificar que CDEMO-ACCT-ID e CDEMO-CARD-NUM são preenchidos corretamente com dados do cartão selecionado

35. Verificar que o arquivo CARDDAT é acessado através do índice CARDAIX corretamente

36. Verificar que os dados mais recentes do arquivo mestre de cartões são refletidos após a execução do job 'CARDFILE.jcl'

37. Verificar que o job 'CARDFILE.jcl' valida que cada cartão está associado a uma conta válida

38. Verificar que a atualização de dados de cartão só ocorre após a conclusão bem-sucedida da atualização de dados de conta

39. Verificar que o programa trata corretamente a condição de COMMAREA corrompida ou incompleta com reinicialização automática

40. Verificar que apenas uma tecla de função válida (Enter, PF3, PF7, PF8) é processada por vez

41. Verificar que teclas de função inválidas são convertidas para Enter ou ignoradas

42. Verificar que o índice I-SELECTED está entre 1 e 7 quando um cartão é selecionado

43. Verificar que o programa mantém o controle de navegação através de WS-CA-SCREEN-NUM, WS-CA-FIRST-CARD-NUM e WS-CA-LAST-CARD-NUM

44. Verificar que usuários não-administradores não podem visualizar cartões de outras contas

45. Verificar que a data e hora são formatadas corretamente como MM/DD/YY e HH:MM:SS na tela

46. Verificar que o programa diferencia corretamente entre primeira execução, retorno do mesmo programa e entrada de novo programa

47. Verificar que WS-EDIT-SELECT-COUNTER é validado para estar entre 0 e 1

48. Verificar que a rotina 2000-RECEIVE-MAP é executada apenas quando EIBCALEN > 0 e CDEMO-FROM-PROGRAM = LIT-THISPGM

49. Verificar que campos de seleção em branco são aceitos como SELECT-BLANK

50. Verificar que a mensagem de erro é exibida quando há erro de validação e a tela é reexibida

51. Verificar que o programa executa SEND MAP para enviar a tela formatada ao usuário

52. Verificar que o programa valida a conta de filtro (WS-EDIT-ACCT-FLAG) antes de processar

53. Verificar que o programa valida o número do cartão (WS-EDIT-CARD-FLAG) antes de processar

54. Verificar que a regra de negócio de 'apenas um cartão por sessão' é enforçada

55. Verificar que a regra de negócio de 'usuários não-administradores só veem seus cartões' é enforçada

56. Verificar que a regra de negócio de 'primeira página não pode retroceder' é enforçada

57. Verificar que a regra de negócio de 'última página não pode avançar' é enforçada
 
 


## Diagrama
```mermaid
flowchart TD
    A["Usuário<br/>Administrador/Comum"] -->|Acessa COCRDLIC| B["Interface de Listagem<br/>de Cartões"]
    
    B -->|Entrada do Usuário| C["Validação de Entrada"]
    C -->|Filtros e Seleções| D["Lógica de Controle<br/>de Acesso"]
    
    D -->|Verifica Perfil| E{Tipo de Usuário?}
    E -->|Administrador| F["Recupera Todos<br/>os Cartões"]
    E -->|Usuário Comum| G["Recupera Cartões<br/>da Conta"]
    
    F --> H["Validação de Filtros<br/>Conta 11 dígitos<br/>Cartão 16 caracteres"]
    G --> H
    
    H -->|Filtros Válidos| I["Leitura de Arquivo<br/>CARDDAT via CARDAIX"]
    H -->|Filtros Inválidos| J["Mensagem de Erro<br/>INVALID ACTION CODE"]
    
    I -->|Registros Encontrados| K["Paginação<br/>7 linhas por página"]
    I -->|Sem Registros| L["Mensagem<br/>NO RECORDS FOUND"]
    
    K --> M["Formatação de Tela<br/>com Títulos e Data/Hora"]
    L --> M
    J --> M
    
    M --> N["Exibição para Usuário"]
    
    N -->|Navegação| O{Tecla de Função?}
    O -->|PF8 Page Down| P["Próxima Página"]
    O -->|PF7 Page Up| Q["Página Anterior"]
    O -->|PF3 Return| R["Retorna ao Menu<br/>COMEN01C"]
    O -->|Enter| S["Processa Seleção"]
    
    P --> K
    Q --> K
    
    S --> T["Validação de Seleção<br/>S=Visualizar<br/>U=Atualizar"]
    
    T -->|Uma Seleção| U{Ação Selecionada?}
    T -->|Múltiplas Seleções| V["Mensagem de Erro<br/>PLEASE SELECT ONLY ONE"]
    T -->|Nenhuma Seleção| W["Continua Listagem"]
    
    U -->|Visualizar S| X["Transferência de Contexto<br/>XCTL para COCRDSLC"]
    U -->|Atualizar U| Y["Transferência de Contexto<br/>XCTL para COCRDUPC"]
    
    V --> M
    W --> M
    R --> Z["Atualiza COMMAREA<br/>e Retorna Menu"]
    
    X --> AA["Atualiza COMMAREA<br/>CDEMO-ACCT-ID<br/>CDEMO-CARD-NUM"]
    Y --> AA
    
    AA --> AB["Programa Destino<br/>Recebe Contexto"]
    
    H -->|Erro de Validação| AC["Marca Campo com Erro<br/>Destaque Vermelho"]
    AC --> M
    
    I -->|Erro de Arquivo| AD["Constrói Mensagem<br/>Erro com RESP/RESP2"]
    AD --> M
    
    AE["Arquivo Mestre CARDDAT<br/>Sincronizado via<br/>Job CARDFILE.jcl"] -->|Dados Atualizados| I
    
    AF["COMMAREA<br/>Contexto de Sessão"] -.->|Armazena Estado| D
    AF -.->|Recupera Estado| K
    AF -.->|Atualiza Contexto| AA
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style D fill:#f3e5f5
    style I fill:#e8f5e9
    style M fill:#fce4ec
    style N fill:#fff3e0
    style AA fill:#f3e5f5
    style AE fill:#e8f5e9
    style AF fill:#f1f8e9
```
 


## Subtarefas

### Listagem e Filtragem de Cartões de Crédito

Esta subtarefa implementa a lógica principal de listagem de cartões de crédito com filtros baseados no perfil do usuário e contexto de conta. O programa COCRDLIC recupera cartões do arquivo CARDDAT usando o índice CARDAIX (índice por conta). A filtragem funciona em dois modos: (1) Se o usuário é administrador e nenhuma conta está no contexto (EIBCALEN = 0), todos os cartões do sistema são listados; (2) Se o usuário é um usuário comum, apenas os cartões associados à conta (ACCT) armazenada na COMMAREA são exibidos. O programa valida a conta de filtro (WS-EDIT-ACCT-FLAG) e o número do cartão (WS-EDIT-CARD-FLAG) antes de processar. A listagem é paginada com suporte a 7 linhas por página (WS-MAX-SCREEN-LINES = 7). O programa mantém controle de navegação através de WS-CA-SCREEN-NUM (número da página atual), WS-CA-FIRST-CARD-NUM e WS-CA-LAST-CARD-NUM (chaves de início e fim da página). Regra de negócio: usuários não-administradores só podem visualizar cartões de suas próprias contas. Validação: a conta deve ser numérica com 11 dígitos (PIC 9(11)), e o número do cartão deve ter 16 caracteres (PIC X(16)). Tratamento de erros: se nenhum registro for encontrado, a mensagem 'NO RECORDS FOUND FOR THIS SEARCH CONDITION' é exibida. Dependências: arquivo CARDDAT, índice CARDAIX, COMMAREA com dados de autenticação do usuário (CDEMO-USRTYP-USER).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Validação de Entrada de Filtros de Pesquisa

Esta subtarefa valida os critérios de filtro fornecidos pelo usuário antes de executar a leitura do arquivo. O programa verifica dois filtros principais: (1) Filtro de Conta (WS-EDIT-ACCT-FLAG com valores: '0' = não válido, '1' = válido, ' ' = em branco); (2) Filtro de Número de Cartão (WS-EDIT-CARD-FLAG com mesmos valores). A validação estabelece a flag WS-INPUT-FLAG: '0' ou ' ' ou LOW-VALUES = entrada OK, '1' = erro de entrada. Se ambos os filtros estão inválidos (FLG-ACCTFILTER-NOT-OK E FLG-CARDFILTER-NOT-OK), a leitura do arquivo é pulada e uma mensagem de erro é exibida. Regra de negócio: pelo menos um filtro deve ser válido ou em branco para permitir a pesquisa. Validação: campos em branco são aceitos como critério de pesquisa aberta (sem filtro específico). Tratamento de erros: se a entrada contiver valores inválidos, a mensagem 'INVALID ACTION CODE' é exibida e o usuário é solicitado a corrigir. Dependências: flags de validação WS-EDIT-ACCT-FLAG e WS-EDIT-CARD-FLAG, mensagens de erro WS-ERROR-MSG.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Processamento de Seleção de Cartão para Visualização ou Atualização

Esta subtarefa gerencia a seleção de um cartão específico da lista para ações subsequentes (visualização de detalhes ou atualização). O usuário marca um cartão com 'S' (para visualização de detalhes) ou 'U' (para atualização) na coluna WS-EDIT-SELECT (array de 7 elementos, um por linha). O programa valida que apenas uma seleção seja feita por vez através do contador WS-EDIT-SELECT-COUNTER. Regra de negócio: apenas uma ação por sessão é permitida; múltiplas seleções resultam na mensagem 'PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE'. Validação: valores aceitos são 'S' (VIEW-REQUESTED-ON), 'U' (UPDATE-REQUESTED-ON), ' ' (SELECT-BLANK), ou LOW-VALUES. Qualquer outro valor é marcado como erro (WS-ROW-CRDSELECT-ERROR = '1'). Tratamento de erros: se múltiplas seleções forem detectadas, o programa exibe erro e retorna à tela de listagem. Se nenhuma seleção for feita, o programa continua exibindo a lista. Dependências: array WS-EDIT-SELECT-ARRAY (7 ocorrências), variável I-SELECTED (índice da linha selecionada), flags de ação VIEW-REQUESTED-ON e UPDATE-REQUESTED-ON, dados da linha selecionada (WS-ROW-ACCTNO, WS-ROW-CARD-NUM) que são transferidos para CDEMO-ACCT-ID e CDEMO-CARD-NUM na COMMAREA.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Navegação de Páginas (Avanço e Retrocesso)

Esta subtarefa implementa a navegação paginada através dos resultados da listagem de cartões. O programa suporta três operações de navegação: (1) PF8 (Page Down) - avança para a próxima página se CA-NEXT-PAGE-EXISTS = 'Y'; (2) PF7 (Page Up) - retrocede para a página anterior se NOT CA-FIRST-PAGE; (3) Enter - retorna à primeira página. A navegação funciona através de chaves de posicionamento: WS-CA-FIRST-CARD-NUM (número do cartão no início da página atual) e WS-CA-LAST-CARD-NUM (número do cartão no final da página atual). Quando o usuário pressiona PF8, o programa incrementa WS-CA-SCREEN-NUM (ADD +1 TO WS-CA-SCREEN-NUM) e inicia a leitura a partir de WS-CA-LAST-CARD-NUM. Quando pressiona PF7, o programa decrementa WS-CA-SCREEN-NUM (SUBTRACT 1 FROM WS-CA-SCREEN-NUM) e executa leitura regressiva (9100-READ-BACKWARDS). Regra de negócio: a primeira página não pode retroceder (CA-FIRST-PAGE = 1 impede PF7); a última página não pode avançar (CA-NEXT-PAGE-EXISTS = LOW-VALUES impede PF8). Validação: WS-CA-SCREEN-NUM é validado para estar entre 1 e o número máximo de páginas. Tratamento de erros: se o usuário pressionar PF7 na primeira página, a lista é reexibida sem mudança. Se pressionar PF8 na última página, a lista permanece inalterada. Dependências: variáveis de contexto WS-THIS-PROGCOMMAREA (WS-CA-SCREEN-NUM, WS-CA-FIRST-CARD-NUM, WS-CA-LAST-CARD-NUM, WS-CA-NEXT-PAGE-IND), rotinas 9000-READ-FORWARD e 9100-READ-BACKWARDS, flags de tecla de função CCARD-AID-PFK07 e CCARD-AID-PFK08.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Gerenciamento de Contexto e Estado da Sessão

Esta subtarefa gerencia o contexto de sessão do usuário através da COMMAREA (Communication Area) e variáveis de programa persistentes. O programa diferencia entre três cenários: (1) Primeira execução (EIBCALEN = 0): inicializa CARDDEMO-COMMAREA e WS-THIS-PROGCOMMAREA com valores padrão, define CDEMO-USRTYP-USER = TRUE, CDEMO-PGM-ENTER = TRUE, WS-CA-SCREEN-NUM = 1, WS-CA-LAST-PAGE-NOT-SHOWN = 9; (2) Retorno do mesmo programa: recupera dados da COMMAREA (MOVE DFHCOMMAREA (1:LENGTH OF CARDDEMO-COMMAREA) TO CARDDEMO-COMMAREA); (3) Entrada de novo programa: se CDEMO-PGM-ENTER = TRUE e CDEMO-FROM-PROGRAM ≠ LIT-THISPGM, reinicializa o contexto para começar do zero. Regra de negócio: cada programa mantém seu próprio contexto; ao retornar de outro programa, o contexto anterior é restaurado. Validação: EIBCALEN (tamanho da COMMAREA) é verificado para determinar se há dados persistidos. Tratamento de erros: se a COMMAREA estiver corrompida ou incompleta, o programa reinicializa automaticamente. Dependências: CARDDEMO-COMMAREA (copybook COCOM01Y com campos CDEMO-FROM-TRANID, CDEMO-FROM-PROGRAM, CDEMO-USRTYP-USER, CDEMO-PGM-ENTER, CDEMO-LAST-MAP, CDEMO-LAST-MAPSET, CDEMO-ACCT-ID, CDEMO-CARD-NUM), WS-THIS-PROGCOMMAREA (contexto específico do programa com WS-CA-LAST-CARDKEY, WS-CA-FIRST-CARDKEY, WS-CA-SCREEN-NUM, WS-CA-LAST-PAGE-DISPLAYED, WS-CA-NEXT-PAGE-IND, WS-RETURN-FLAG), EIBCALEN (tamanho da área de comunicação CICS).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Tratamento de Teclas de Função e Navegação de Menu

Esta subtarefa processa as teclas de função pressionadas pelo usuário e executa as ações correspondentes. O programa mapeia as seguintes teclas: (1) Enter (CCARD-AID-ENTER) - executa ação de seleção (visualizar ou atualizar cartão); (2) PF3 (CCARD-AID-PFK03) - retorna ao menu principal (COMEN01C); (3) PF7 (CCARD-AID-PFK07) - página anterior; (4) PF8 (CCARD-AID-PFK08) - próxima página. O programa valida se a tecla pressionada é válida no contexto atual (SET PFK-INVALID TO TRUE, depois SET PFK-VALID TO TRUE se a tecla for válida). Se uma tecla inválida for detectada, o programa força Enter (SET CCARD-AID-ENTER TO TRUE). Quando PF3 é pressionado, o programa executa XCTL (eXecute Transfer Language) para o programa COMEN01C (menu principal), passando a COMMAREA atualizada. Regra de negócio: PF3 sempre retorna ao menu, independentemente do estado atual. Validação: apenas as quatro teclas acima são válidas; qualquer outra tecla é ignorada ou convertida para Enter. Tratamento de erros: se uma tecla inválida for pressionada, a mensagem de erro é exibida e o usuário é solicitado a tentar novamente. Dependências: variáveis de tecla de função CCARD-AID-ENTER, CCARD-AID-PFK03, CCARD-AID-PFK07, CCARD-AID-PFK08 (copybook DFHAID), rotina YYYY-STORE-PFKEY, programa de menu COMEN01C, COMMAREA para transferência de contexto.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Formatação e Envio de Tela de Listagem

Esta subtarefa formata e envia a tela de listagem de cartões ao usuário através de CICS BMS (Basic Mapping Support). O programa executa várias etapas: (1) Inicialização da tela (1100-SCREEN-INIT): limpa a tela (MOVE LOW-VALUES TO CCRDLIAO), insere títulos (CCDA-TITLE01, CCDA-TITLE02), nome da transação (LIT-THISTRANID), nome do programa (LIT-THISPGM), data e hora atuais (FUNCTION CURRENT-DATE); (2) Preenchimento do array de dados (1200-SCREEN-ARRAY-INIT): copia dados de WS-SCREEN-ROWS (7 linhas) para campos de saída da tela (CRDSEL1O-CRDSEL7O para seleção, ACCTNO1O-ACCTNO7O para número de conta, CRDNUM1O-CRDNUM7O para número de cartão, CRDSTS1O-CRDSTS7O para status); (3) Configuração de atributos (1250-SETUP-ARRAY-ATTRIBS): define proteção de campos (DFHBMPRF = protegido, DFHBMFSE = sem proteção), cores de erro (DFHRED para campos com erro), e marca erros com '*'; (4) Configuração de mensagens (1400-SETUP-MESSAGE): exibe mensagens informativas (WS-INFO-MSG) ou de erro (WS-ERROR-MSG); (5) Envio da tela (1500-SEND-SCREEN): executa EXEC CICS SEND MAP. Regra de negócio: linhas vazias (WS-EACH-CARD = LOW-VALUES) não são exibidas; campos com erro são destacados em vermelho. Validação: data e hora são formatadas como MM/DD/YY e HH:MM:SS. Tratamento de erros: se FLG-PROTECT-SELECT-ROWS-YES = '1', todos os campos de seleção são protegidos (não editáveis). Dependências: copybook COCRDLI (layout da tela), copybook DFHBMSCA (constantes BMS), variáveis de data/hora (WS-CURDATE-DATA, WS-CURTIME-HOURS, WS-CURTIME-MINUTE, WS-CURTIME-SECOND), array WS-SCREEN-ROWS com dados de cartão, flags de erro WS-EDIT-SELECT-ERROR-FLAGS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Recebimento e Validação de Entrada do Usuário

Esta subtarefa recebe dados da tela preenchida pelo usuário e valida as entradas antes de processar. O programa executa a rotina 2000-RECEIVE-MAP quando EIBCALEN > 0 e CDEMO-FROM-PROGRAM = LIT-THISPGM (retorno do mesmo programa). A recepção recupera os valores dos campos de seleção (CRDSEL1I-CRDSEL7I) e os armazena em WS-EDIT-SELECT-ARRAY. Validação: cada campo de seleção é verificado para conter apenas valores válidos ('S', 'U', ' ', ou LOW-VALUES). Se um valor inválido for encontrado, WS-ROW-CRDSELECT-ERROR é marcado como '1' e WS-INPUT-FLAG é definido como '1' (INPUT-ERROR). O programa também valida que apenas uma seleção seja feita (WS-EDIT-SELECT-COUNTER deve ser 0 ou 1). Regra de negócio: múltiplas seleções resultam em erro 'PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE'. Validação: campos em branco são aceitos (SELECT-BLANK); qualquer outro caractere além de 'S' ou 'U' é rejeitado. Tratamento de erros: campos com erro são marcados com '*' na tela e destacados em vermelho (DFHRED). Se houver erro, a tela é reexibida com mensagem de erro. Dependências: rotina 2000-RECEIVE-MAP, campos de entrada CRDSEL1I-CRDSEL7I (copybook COCRDLI), array WS-EDIT-SELECT-ARRAY, flags WS-INPUT-FLAG e WS-EDIT-SELECT-ERROR-FLAGS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Leitura Progressiva de Registros de Cartão

Esta subtarefa implementa a leitura progressiva (forward) de registros de cartão do arquivo CARDDAT usando o índice CARDAIX (índice por conta). A rotina 9000-READ-FORWARD inicia a leitura a partir de uma chave de posicionamento (WS-CARD-RID contendo WS-CARD-RID-CARDNUM e WS-CARD-RID-ACCT-ID). O programa executa EXEC CICS READ com RIDFLD (Record ID Field) para posicionar no arquivo, depois executa READNEXT em loop para recuperar até 7 registros (WS-MAX-SCREEN-LINES). Para cada registro lido, o programa verifica se deve ser incluído na listagem através de filtros de conta (se usuário não-admin, apenas cartões da conta atual são incluídos). Os dados do cartão são armazenados em WS-SCREEN-ROWS (array de 7 linhas com WS-ROW-ACCTNO, WS-ROW-CARD-NUM, WS-ROW-CARD-STATUS). O programa mantém WS-CA-FIRST-CARD-NUM (primeiro cartão da página) e WS-CA-LAST-CARD-NUM (último cartão da página) para navegação. Se mais de 7 registros forem encontrados, CA-NEXT-PAGE-EXISTS é definido como 'Y'. Regra de negócio: apenas cartões com status ativo ou relevante são exibidos (filtro por WS-ROW-CARD-STATUS). Validação: a chave de leitura deve ser válida (WS-CARD-RID-CARDNUM não pode ser vazio). Tratamento de erros: se nenhum registro for encontrado (RESP = DFHRESP(NOTFND)), a mensagem 'NO RECORDS FOUND FOR THIS SEARCH CONDITION' é exibida. Se ocorrer erro de arquivo (RESP ≠ 0), a mensagem de erro é construída em WS-FILE-ERROR-MESSAGE com detalhes da operação, arquivo, RESP e RESP2. Dependências: arquivo CARDDAT, índice CARDAIX, copybook CVACT02Y (layout do registro de cartão), variáveis CICS WS-RESP-CD e WS-REAS-CD, rotina de tratamento de erro para construir mensagem.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Leitura Regressiva de Registros de Cartão

Esta subtarefa implementa a leitura regressiva (backward) de registros de cartão do arquivo CARDDAT para suportar a navegação para página anterior (PF7). A rotina 9100-READ-BACKWARDS inicia a leitura a partir de WS-CA-FIRST-CARD-NUM (primeiro cartão da página atual) e lê para trás até 7 registros. O programa executa EXEC CICS READ com RIDFLD para posicionar no arquivo, depois executa READPREV em loop para recuperar registros em ordem reversa. Os dados são armazenados em WS-SCREEN-ROWS na ordem correta (não invertida). O programa atualiza WS-CA-FIRST-CARD-NUM e WS-CA-LAST-CARD-NUM para refletir a nova página. Se houver registros antes da página atual, CA-NEXT-PAGE-EXISTS é definido como 'Y' (indicando que há uma página anterior). Regra de negócio: a leitura regressiva é usada apenas quando o usuário pressiona PF7 (página anterior). Validação: a chave de leitura deve ser válida. Tratamento de erros: se nenhum registro for encontrado ao ler para trás, a página anterior não existe e o programa permanece na página atual. Se ocorrer erro de arquivo, a mensagem de erro é construída em WS-FILE-ERROR-MESSAGE. Dependências: arquivo CARDDAT, índice CARDAIX, copybook CVACT02Y, variáveis CICS WS-RESP-CD e WS-REAS-CD, variáveis de contexto WS-CA-FIRST-CARD-NUM e WS-CA-LAST-CARD-NUM.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Transferência de Contexto para Programas de Detalhe e Atualização

Esta subtarefa gerencia a transferência de contexto e dados para programas subsequentes quando o usuário seleciona um cartão para visualização ou atualização. Quando o usuário marca um cartão com 'S' (visualizar), o programa executa XCTL para COCRDSLC (programa de detalhe de cartão) com transação CCDL. Quando marca com 'U' (atualizar), executa XCTL para COCRDUPC (programa de atualização de cartão) com transação CCUP. Antes da transferência, o programa atualiza a COMMAREA com: (1) CDEMO-FROM-TRANID = LIT-THISTRANID (CCLI); (2) CDEMO-FROM-PROGRAM = LIT-THISPGM (COCRDLIC); (3) CDEMO-USRTYP-USER = TRUE; (4) CDEMO-PGM-ENTER = TRUE; (5) CDEMO-LAST-MAPSET = LIT-THISMAPSET (COCRDLI); (6) CDEMO-LAST-MAP = LIT-THISMAP (CCRDLIA); (7) CDEMO-ACCT-ID = WS-ROW-ACCTNO(I-SELECTED) (número da conta do cartão selecionado); (8) CDEMO-CARD-NUM = WS-ROW-CARD-NUM(I-SELECTED) (número do cartão selecionado). O programa então executa EXEC CICS XCTL PROGRAM(CCARD-NEXT-PROG) COMMAREA(CARDDEMO-COMMAREA). Regra de negócio: apenas um cartão pode ser selecionado por vez; múltiplas seleções resultam em erro. Validação: I-SELECTED (índice da linha selecionada) deve estar entre 1 e 7. Tratamento de erros: se nenhum cartão for selecionado, o programa permanece na tela de listagem. Se múltiplos cartões forem selecionados, a mensagem 'PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE' é exibida. Dependências: programas COCRDSLC (detalhe) e COCRDUPC (atualização), COMMAREA com campos CDEMO-FROM-TRANID, CDEMO-FROM-PROGRAM, CDEMO-ACCT-ID, CDEMO-CARD-NUM, variável I-SELECTED, flags VIEW-REQUESTED-ON e UPDATE-REQUESTED-ON.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>
</div>
 

### Leitura de Arquivo VSAM de Dados de Cartão

Esta subtarefa é responsável por ler e processar o arquivo VSAM (Virtual Storage Access Method) KSDS (Key Sequenced Data Set) que contém os dados mestres de cartões de crédito. O componente READCARD executa o programa COBOL CBACT02C que acessa o arquivo de dados de cartão armazenado em AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS.

Funcionalidades principais:
- Acesso sequencial e direto aos registros de cartão através da estrutura KSDS, que permite busca por chave primária (número do cartão)
- Leitura de registros mestres contendo informações como número do cartão, status do cartão, limite de crédito, saldo atual, data de vencimento, e dados do titular
- Processamento em lote dos dados de cartão para operações de consulta, validação e relatórios

Regras de negócio implementadas:
- Apenas registros de cartões ativos e válidos são processados
- Os dados são lidos em ordem sequencial pela chave primária (número do cartão)
- O arquivo é compartilhado (DISP=SHR), permitindo acesso simultâneo de múltiplos processos

Validação de entrada:
- O arquivo CARDFILE deve estar disponível e acessível no dataset AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS
- O programa CBACT02C deve estar presente na biblioteca de carregamento (LOADLIB)
- Permissões de acesso adequadas devem estar configuradas para leitura do arquivo VSAM

Tratamento de erros:
- Se o arquivo VSAM não estiver disponível, o job falha com erro de alocação de dataset
- Se o programa CBACT02C não for encontrado na LOADLIB, o job termina com erro de execução
- Erros de I/O durante a leitura do VSAM são registrados em SYSPRINT
- Condições de fim de arquivo (EOF) são tratadas normalmente pelo programa COBOL

Dependências:
- Programa COBOL compilado: CBACT02C (localizado em AWS.M2.CARDDEMO.LOADLIB)
- Arquivo VSAM KSDS: AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS
- Sistema de arquivos VSAM do mainframe z/OS
- Classe de job A e prioridade de processamento apropriada

Saída e relatórios:
- Os resultados da leitura são enviados para SYSOUT (saída padrão do job)
- Mensagens de diagnóstico e rastreamento são enviadas para SYSPRINT
- Os dados lidos podem ser utilizados por outros componentes do sistema para processamento subsequente
 

#### Referências
<div class="badges">
  <a href="/BATCH/READCARD" class="badge">READCARD</a>
</div>
 

### Atualização do Arquivo Mestre de Cartões

Subtarefa que executa o job JCL 'CARDFILE.jcl' para atualizar o arquivo mestre de cartões de crédito no mainframe. Este job sincroniza informações críticas de cartões incluindo números de cartão, status de cartão (ativo, bloqueado, cancelado), datas de validade, limites de cartão individual e outras propriedades de cartão. O job é processado como um trabalho JES no mainframe. A atualização do arquivo mestre de cartões é fundamental para operações de autorização de transações, validação de cartão e processamento de transações. A subtarefa depende do fechamento prévio de arquivos CICS e é uma dependência para a subtarefa de atualização de referência cruzada de cartões que utiliza dados deste arquivo para manter relacionamentos entre cartões e contas.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Atualização de Dados de Cartão

Executa o job JCL 'CARDFILE.jcl' para atualizar o arquivo mestre de cartões de crédito. Este job sincroniza informações de cartões incluindo número do cartão, data de validade, status (ativo/inativo/bloqueado), tipo de cartão e associação com contas. O job valida que cada cartão está associado a uma conta válida e que os dados de cartão estão consistentes com os dados de conta. Dependências: Depende da conclusão bem-sucedida da atualização de dados de conta (ACCTFILE.jcl) para garantir que todas as contas referenciadas existem.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 
 
 