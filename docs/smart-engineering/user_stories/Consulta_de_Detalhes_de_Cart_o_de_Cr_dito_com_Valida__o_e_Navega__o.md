# Consulta de Detalhes de Cartão de Crédito com Validação e Navegação

## História de Usuário
Como um usuário do sistema de gerenciamento de cartões de crédito, eu quero consultar os detalhes de um cartão de crédito fornecendo número de conta e/ou número de cartão, para que eu possa visualizar informações como nome gravado, data de expiração e status do cartão de forma segura e intuitiva.


## Critérios de Aceitação

1. DADO que o usuário acessa a tela CCRDSLA QUANDO nenhum critério de busca é fornecido ENTÃO a mensagem 'No input received' é exibida e o sistema solicita pelo menos um critério

2. DADO que o usuário fornece um número de conta QUANDO o número contém caracteres não-numéricos ou não possui exatamente 11 dígitos ENTÃO a mensagem 'Account number must be a non zero 11 digit number' é exibida, o campo é destacado em vermelho e o cursor é posicionado no campo

3. DADO que o usuário fornece um número de cartão QUANDO o número contém caracteres não-numéricos ou não possui exatamente 16 dígitos ENTÃO a mensagem 'Card number if supplied must be a 16 digit number' é exibida, o campo é destacado em vermelho e o cursor é posicionado no campo

4. DADO que o usuário fornece campos contendo '*' ou espaços em branco QUANDO o sistema processa a entrada ENTÃO estes campos são tratados como não fornecidos (LOW-VALUES)

5. DADO que o usuário fornece critérios de busca válidos QUANDO o sistema executa a leitura no arquivo CARDDAT ou CARDAIX ENTÃO os dados do cartão são recuperados com sucesso

6. DADO que o sistema executa a leitura do arquivo QUANDO o registro não é encontrado ENTÃO a mensagem apropriada é exibida: 'Did not find this account in cards database' ou 'Did not find cards for this search condition' conforme o tipo de busca

7. DADO que o sistema executa a leitura do arquivo QUANDO ocorre um erro de acesso ao arquivo ENTÃO uma mensagem detalhada é construída no formato 'File Error: [OPERAÇÃO] on [ARQUIVO] returned RESP [CÓDIGO], RESP2 [CÓDIGO2]'

8. DADO que os dados do cartão são encontrados com sucesso QUANDO a tela é preparada para exibição ENTÃO os campos ACCTSIDO, CARDSIDO, CRDNAMEO, EXPMONO, EXPYEARO e CRDSTCDO são populados com os valores recuperados

9. DADO que a tela é inicializada QUANDO nenhuma entrada foi recebida (EIBCALEN = 0) ENTÃO a mensagem 'Please enter Account and Card Number' é exibida

10. DADO que o programa é chamado do programa de listagem COCRDLIC QUANDO a tela é configurada ENTÃO os campos de entrada são protegidos (DFHBMPRF) e a validação é pulada

11. DADO que o programa é chamado de outro contexto QUANDO a tela é configurada ENTÃO os campos de entrada são desprotegidos (DFHBMFSE) para permitir entrada do usuário

12. DADO que a tela é enviada QUANDO há erros de validação ENTÃO o cursor é posicionado no primeiro campo com erro e a cor vermelha (DFHRED) é aplicada

13. DADO que a tela é enviada QUANDO não há erros ENTÃO o cursor é posicionado no campo de conta e a mensagem 'Displaying requested details' é exibida com cor neutra

14. DADO que o usuário pressiona PF03 (Exit) QUANDO nenhum programa de origem foi definido ENTÃO o sistema transfere o controle para o menu principal (COMEN01C/CM00) via XCTL

15. DADO que o usuário pressiona PF03 (Exit) QUANDO um programa de origem foi definido ENTÃO o sistema transfere o controle para o programa de origem armazenado em CDEMO-FROM-TRANID/CDEMO-FROM-PROGRAM via XCTL

16. DADO que o usuário pressiona PF03 QUANDO a transferência de controle é executada ENTÃO o contexto é atualizado com CDEMO-FROM-TRANID='CCDL', CDEMO-FROM-PROGRAM='COCRDSLC', CDEMO-LAST-MAPSET='COCRDSL' e CDEMO-LAST-MAP='CCRDSLA'

17. DADO que o usuário pressiona ENTER QUANDO critérios válidos foram fornecidos ENTÃO o programa processa os dados de entrada, valida os critérios e lê os dados do arquivo

18. DADO que o usuário pressiona qualquer tecla diferente de ENTER e PF03 QUANDO o sistema processa a entrada ENTÃO a tecla é tratada como ENTER

19. DADO que a tela é inicializada QUANDO o sistema obtém data/hora atual ENTÃO a data é formatada no padrão MM/DD/YY e a hora no padrão HH:MM:SS

20. DADO que a tela é inicializada QUANDO os títulos são populados ENTÃO TITLE01O e TITLE02O recebem os valores apropriados, TRNNAMEO recebe 'CCDL' e PGMNAMEO recebe 'COCRDSLC'

21. DADO que o programa é chamado do programa de listagem QUANDO os critérios de busca já foram validados ENTÃO o programa pula a validação e vai diretamente para leitura de dados

22. DADO que o programa é chamado de outro contexto QUANDO a entrada é recebida ENTÃO o programa exibe a tela para coleta de critérios

23. DADO que a leitura do arquivo é executada por número de cartão QUANDO a chave primária é utilizada ENTÃO o arquivo CARDDAT é acessado com RIDFLD contendo o número de cartão de 16 dígitos

24. DADO que a leitura do arquivo é executada por ID de conta QUANDO o índice alternativo é utilizado ENTÃO o arquivo CARDAIX é acessado com RIDFLD contendo o ID de conta de 11 dígitos

25. DADO que a leitura do arquivo retorna DFHRESP(NORMAL) QUANDO os dados são recuperados ENTÃO a flag FOUND-CARDS-FOR-ACCOUNT é ativada e os dados do cartão são extraídos

26. DADO que a leitura do arquivo retorna DFHRESP(NOTFND) QUANDO o registro não é encontrado ENTÃO as flags INPUT-ERROR e FLG-ACCTFILTER-NOT-OK são ativadas

27. DADO que a leitura do arquivo retorna qualquer outro código de resposta QUANDO um erro de arquivo ocorre ENTÃO a mensagem de erro detalhada é construída incluindo nome da operação, arquivo, código de resposta e código de razão

28. DADO que o sistema gerencia mensagens QUANDO apenas uma mensagem deve ser exibida por vez ENTÃO se WS-RETURN-MSG-OFF (espaços), a mensagem apropriada é selecionada; caso contrário, não é sobrescrita

29. DADO que uma mensagem de erro é exibida QUANDO o campo CCARD-ERROR-MSG é populado ENTÃO a cor vermelha (DFHRED) é aplicada para erros e cor neutra (DFHNEUTR) para informações
 
 


## Cenários de Teste

1. Verificar que o sistema exibe 'No input received' quando nenhum número de conta ou cartão é fornecido

2. Verificar que o sistema exibe 'No input received' quando ambos os campos contêm apenas '*' ou espaços em branco

3. Confirmar que campos contendo '*' ou espaços em branco são tratados como LOW-VALUES

4. Validar que um número de conta com menos de 11 dígitos retorna erro de validação

5. Validar que um número de conta com mais de 11 dígitos retorna erro de validação

6. Validar que um número de conta com caracteres não-numéricos retorna a mensagem 'Account number must be a non zero 11 digit number'

7. Validar que um número de conta válido (11 dígitos numéricos não-zero) passa na validação

8. Validar que um número de cartão com menos de 16 dígitos retorna erro de validação

9. Validar que um número de cartão com mais de 16 dígitos retorna erro de validação

10. Validar que um número de cartão com caracteres não-numéricos retorna a mensagem 'Card number if supplied must be a 16 digit number'

11. Validar que um número de cartão válido (16 dígitos numéricos) passa na validação

12. Confirmar que quando apenas o número de conta é fornecido, o sistema utiliza o arquivo CARDAIX para busca

13. Confirmar que quando apenas o número de cartão é fornecido, o sistema utiliza o arquivo CARDDAT para busca

14. Confirmar que quando ambos os critérios são fornecidos, o sistema utiliza o número de cartão como chave primária

15. Verificar que quando um cartão é encontrado, os campos ACCTSIDO, CARDSIDO, CRDNAMEO, EXPMONO, EXPYEARO e CRDSTCDO são populados corretamente

16. Verificar que quando um cartão não é encontrado por número de conta, a mensagem 'Did not find this account in cards database' é exibida

17. Verificar que quando um cartão não é encontrado por combinação de critérios, a mensagem 'Did not find cards for this search condition' é exibida

18. Verificar que quando ocorre erro de leitura do arquivo, a mensagem de erro detalhada é construída com formato correto incluindo código RESP e RESP2

19. Confirmar que o campo com erro de validação é destacado em vermelho (DFHRED)

20. Confirmar que o cursor é posicionado no campo com erro de validação

21. Confirmar que quando chamado do programa COCRDLIC, os campos de entrada são protegidos (DFHBMPRF)

22. Confirmar que quando chamado de outro contexto, os campos de entrada são desprotegidos (DFHBMFSE)

23. Confirmar que quando chamado do programa COCRDLIC, a validação é pulada e o programa vai diretamente para leitura de dados

24. Verificar que a data é formatada no padrão MM/DD/YY na tela

25. Verificar que a hora é formatada no padrão HH:MM:SS na tela

26. Verificar que TRNNAMEO recebe 'CCDL' durante inicialização da tela

27. Verificar que PGMNAMEO recebe 'COCRDSLC' durante inicialização da tela

28. Verificar que quando PF03 é pressionado e nenhum programa de origem foi definido, o sistema transfere para COMEN01C/CM00

29. Verificar que quando PF03 é pressionado e um programa de origem foi definido, o sistema transfere para o programa de origem

30. Verificar que quando PF03 é pressionado, o contexto é atualizado com CDEMO-FROM-TRANID='CCDL' e CDEMO-FROM-PROGRAM='COCRDSLC'

31. Verificar que quando PF03 é pressionado, CDEMO-LAST-MAPSET recebe 'COCRDSL' e CDEMO-LAST-MAP recebe 'CCRDSLA'

32. Verificar que quando ENTER é pressionado com critérios válidos, o programa processa os dados e lê do arquivo

33. Verificar que quando qualquer tecla diferente de ENTER e PF03 é pressionada, o sistema trata como ENTER

34. Verificar que quando nenhuma entrada foi recebida (EIBCALEN = 0), a mensagem 'Please enter Account and Card Number' é exibida

35. Verificar que quando dados são encontrados com sucesso, a mensagem 'Displaying requested details' é exibida

36. Verificar que apenas uma mensagem é exibida por vez no campo CCARD-ERROR-MSG

37. Verificar que mensagens de erro são exibidas com cor vermelha (DFHRED)

38. Verificar que mensagens informativas são exibidas com cor neutra (DFHNEUTR)

39. Verificar que o comando CICS READ utiliza parâmetros corretos: FILE, RIDFLD, KEYLENGTH, INTO, LENGTH, RESP e RESP2

40. Verificar que a flag FOUND-CARDS-FOR-ACCOUNT é ativada quando DFHRESP(NORMAL) é retornado

41. Verificar que as flags INPUT-ERROR e FLG-ACCTFILTER-NOT-OK são ativadas quando DFHRESP(NOTFND) é retornado

42. Verificar que o comando CICS SEND MAP utiliza parâmetros corretos: MAP, MAPSET, FROM, CURSOR, ERASE, FREEKB e RESP

43. Verificar que o comando XCTL preserva a COMMAREA com contexto durante transferência de controle

44. Verificar que as flags de validação (FLG-ACCTFILTER-ISVALID, FLG-CARDFILTER-ISVALID, FLG-ACCTFILTER-BLANK, FLG-CARDFILTER-BLANK) rastreiam corretamente o estado de cada campo

45. Verificar que o copybook COCRDSL é utilizado corretamente para estrutura da tela

46. Verificar que o copybook CVCRD01Y é utilizado corretamente para variáveis de trabalho do cartão

47. Verificar que o copybook COCOM01Y é utilizado corretamente para estrutura de contexto de aplicação

48. Verificar que o copybook CVACT02Y é utilizado corretamente para estrutura do registro de cartão

49. Verificar que o copybook DFHAID é utilizado corretamente para constantes de teclas de função
 
 


## Diagrama
```mermaid
flowchart TD
    A["Usuário"] -->|Acessa Tela CCRDSLA| B["Interface de Consulta de Cartão"]
    
    B -->|Fornece Critérios| C["Validador de Entrada"]
    
    C -->|Valida Número de Conta<br/>11 dígitos numéricos| D{Entrada Válida?}
    C -->|Valida Número de Cartão<br/>16 dígitos numéricos| D
    C -->|Trata * e Espaços<br/>como LOW-VALUES| D
    
    D -->|Inválida| E["Exibidor de Erros"]
    E -->|Destaca Campo<br/>em Vermelho| B
    
    D -->|Válida| F["Processador de Busca"]
    
    F -->|Por Número de Cartão<br/>Chave Primária| G["Arquivo CARDDAT"]
    F -->|Por ID de Conta<br/>Índice Alternativo| H["Arquivo CARDAIX"]
    
    G -->|READ CICS| I["Leitor de Dados"]
    H -->|READ CICS| I
    
    I -->|Registro Encontrado| J["Extrator de Dados"]
    I -->|Registro Não Encontrado| K["Gerador de Mensagem<br/>Não Encontrado"]
    I -->|Erro de Arquivo| L["Gerador de Mensagem<br/>Erro Detalhado"]
    
    J -->|Popula Campos<br/>ACCTSIDO, CARDSIDO,<br/>CRDNAMEO, EXPMONO,<br/>EXPYEARO, CRDSTCDO| M["Formatador de Tela"]
    
    K -->|Mensagem Apropriada| M
    L -->|Mensagem com RESP/RESP2| M
    
    M -->|Formata Data MM/DD/YY<br/>Hora HH:MM:SS| N["Renderizador de Interface"]
    
    N -->|Exibe com Cor Neutra| B
    E -->|Exibe com Cor Vermelha| B
    
    B -->|PF03 - Exit| O["Gerenciador de Contexto"]
    B -->|ENTER| F
    
    O -->|Programa de Origem<br/>Definido| P["Transferência XCTL<br/>para Programa Origem"]
    O -->|Sem Programa de Origem| Q["Transferência XCTL<br/>para Menu Principal"]
    
    P -->|Atualiza CDEMO-FROM-TRANID<br/>CDEMO-FROM-PROGRAM<br/>CDEMO-LAST-MAPSET<br/>CDEMO-LAST-MAP| R["Sistema de Contexto"]
    Q -->|Atualiza Contexto| R
    
    R -->|Preserva COMMAREA| S["Próximo Programa"]
```
 


## Subtarefas

### Recebimento e Validação de Critérios de Busca de Cartão

Esta subtarefa é responsável por receber os critérios de busca do usuário através da tela CCRDSLA (mapa de entrada) e validar os dados fornecidos. O componente recebe dois campos de entrada: número de conta (11 dígitos) e número de cartão (16 dígitos). A validação implementa as seguintes regras de negócio: (1) Ambos os campos são opcionais, mas pelo menos um deve ser fornecido - se nenhum for fornecido, a mensagem 'No input received' é exibida; (2) Se o número de conta for fornecido, deve ser numérico e conter exatamente 11 dígitos não-zero - exemplo válido: 12345678901; (3) Se o número de cartão for fornecido, deve ser numérico e conter exatamente 16 dígitos - exemplo válido: 1234567890123456; (4) Campos contendo '*' ou espaços em branco são tratados como não fornecidos (LOW-VALUES); (5) Se o número de conta contiver caracteres não-numéricos, a mensagem 'Account number must be a non zero 11 digit number' é retornada; (6) Se o número de cartão contiver caracteres não-numéricos, a mensagem 'Card number if supplied must be a 16 digit number' é retornada. O componente utiliza flags de validação (FLG-ACCTFILTER-ISVALID, FLG-CARDFILTER-ISVALID, FLG-ACCTFILTER-BLANK, FLG-CARDFILTER-BLANK) para rastrear o estado de cada campo. Em caso de erro de validação, o campo é destacado em vermelho (DFHRED) na tela e o cursor é posicionado no campo inválido (MOVE -1 TO field length). A subtarefa depende do copybook COCRDSL para a estrutura da tela e do copybook CVCRD01Y para as variáveis de trabalho do cartão.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDSLC" class="badge">COCRDSLC</a>
</div>
 

### Processamento de Contexto de Navegação entre Programas

Esta subtarefa gerencia o fluxo de navegação entre diferentes programas e transações no sistema. O componente implementa lógica de contexto que rastreia: (1) O programa de origem (CA-FROM-PROGRAM) e ID de transação de origem (CA-FROM-TRANID) - exemplo: se chamado de COCRDLIC (programa de listagem de cartões) com transação CCLI, este contexto é armazenado; (2) Determina o destino apropriado quando o usuário pressiona PF3 (Exit) - se nenhum programa de origem for definido, retorna ao menu principal (COMEN01C/CM00), caso contrário retorna ao programa de origem; (3) Diferencia entre três contextos de entrada: CDEMO-PGM-ENTER (primeira entrada), CDEMO-PGM-REENTER (retorno após processamento) e CDEMO-FROM-PROGRAM = LIT-CCLISTPGM (chamada do programa de listagem); (4) Quando chamado do programa de listagem (COCRDLIC), os critérios de busca já foram validados, portanto pula a validação e vai diretamente para leitura de dados; (5) Quando chamado de outro contexto, exibe a tela para coleta de critérios; (6) Utiliza XCTL (eXecute Cross-Task Link) para transferência de controle entre programas, passando a COMMAREA com contexto preservado. A subtarefa depende do copybook COCOM01Y para a estrutura de contexto de aplicação e gerencia flags como CDEMO-PGM-ENTER, CDEMO-PGM-REENTER e CDEMO-USRTYP-USER.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDSLC" class="badge">COCRDSLC</a>
</div>
 

### Leitura de Dados de Cartão do Arquivo

Esta subtarefa executa a leitura dos dados do cartão de crédito do arquivo CARDDAT usando os critérios de busca validados. O componente implementa dois métodos de acesso: (1) Acesso por número de cartão (chave primária) - utiliza o arquivo CARDDAT com a chave RIDFLD contendo o número de cartão de 16 dígitos; (2) Acesso por ID de conta (índice alternativo) - utiliza o arquivo CARDAIX (índice alternativo) com a chave RIDFLD contendo o ID de conta de 11 dígitos. A leitura é executada através do comando CICS READ com os seguintes parâmetros: FILE (nome do arquivo), RIDFLD (chave de busca), KEYLENGTH (comprimento da chave), INTO (buffer de destino CARD-RECORD), LENGTH (comprimento do registro), RESP e RESP2 (códigos de resposta). O tratamento de resposta implementa: (1) DFHRESP(NORMAL) - leitura bem-sucedida, flag FOUND-CARDS-FOR-ACCOUNT é ativada e os dados do cartão são extraídos (nome gravado, data de expiração, status); (2) DFHRESP(NOTFND) - registro não encontrado, flags INPUT-ERROR e FLG-ACCTFILTER-NOT-OK são ativadas, mensagem 'Did not find cards for this search condition' ou 'Did not find this account in cards database' é retornada conforme o tipo de busca; (3) Qualquer outro código de resposta - erro de arquivo, mensagem de erro detalhada é construída incluindo nome da operação ('READ'), nome do arquivo (CARDDAT ou CARDAIX), código de resposta (WS-RESP-CD) e código de razão (WS-REAS-CD). A subtarefa depende do copybook CVACT02Y para a estrutura do registro de cartão (CARD-RECORD) e gerencia as variáveis WS-CARD-RID-CARDNUM e WS-CARD-RID-ACCT-ID para construir a chave de busca.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDSLC" class="badge">COCRDSLC</a>
</div>
 

### Construção e Envio da Tela de Detalhes do Cartão

Esta subtarefa é responsável por preparar e enviar a tela de detalhes do cartão de crédito para o usuário. O processo envolve várias etapas: (1) Inicialização da tela (1100-SCREEN-INIT) - limpa todos os campos com LOW-VALUES, obtém data/hora atual usando FUNCTION CURRENT-DATE, formata data no padrão MM/DD/YY e hora no padrão HH:MM:SS, popula títulos (TITLE01O, TITLE02O), nome da transação (TRNNAMEO = 'CCDL'), nome do programa (PGMNAMEO = 'COCRDSLC'); (2) Configuração de variáveis da tela (1200-SETUP-SCREEN-VARS) - se nenhuma entrada foi recebida (EIBCALEN = 0), exibe mensagem 'Please enter Account and Card Number'; se dados foram encontrados, popula campos de saída: ACCTSIDO (número de conta), CARDSIDO (número de cartão), CRDNAMEO (nome gravado no cartão), EXPMONO (mês de expiração), EXPYEARO (ano de expiração), CRDSTCDO (status do cartão); (3) Configuração de atributos da tela (1300-SETUP-SCREEN-ATTRS) - determina proteção de campos: se chamado do programa de listagem (COCRDLIC), campos de entrada são protegidos (DFHBMPRF); caso contrário, campos são desprotegidos (DFHBMFSE) para permitir entrada do usuário; posiciona cursor (MOVE -1 TO field length) no primeiro campo com erro ou no campo de conta se nenhum erro; aplica cores: campos com erro recebem cor vermelha (DFHRED), campos protegidos recebem cor padrão (DFHDFCOL), mensagens informativas recebem cor neutra (DFHNEUTR) ou escura (DFHBMDAR) conforme contexto; (4) Envio da tela (1400-SEND-SCREEN) - executa comando CICS SEND MAP com parâmetros: MAP (CCRDSLA), MAPSET (COCRDSL), FROM (CCRDSLAO - buffer de saída), CURSOR (posiciona cursor), ERASE (limpa tela), FREEKB (libera teclado), RESP (captura código de resposta). A subtarefa depende do copybook COCRDSL para a estrutura da tela, COTTL01Y para títulos, CSDAT01Y para data/hora, e gerencia flags como CDEMO-PGM-REENTER para indicar que a tela foi enviada.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDSLC" class="badge">COCRDSLC</a>
</div>
 

### Tratamento de Teclas de Função e Navegação

Esta subtarefa gerencia o processamento de teclas de função (PF keys) pressionadas pelo usuário. O componente implementa: (1) Mapeamento de teclas - a tecla pressionada é capturada através da variável EIBAID (Environment Information Block - AID - Attention Identifier); (2) Validação de teclas - apenas ENTER e PF03 são consideradas válidas neste contexto (PFK-VALID é ativado); qualquer outra tecla é tratada como ENTER (SET CCARD-AID-ENTER TO TRUE); (3) Processamento de PF03 (Exit) - quando pressionada, o programa determina o destino: se nenhum programa de origem foi definido (CDEMO-FROM-TRANID = LOW-VALUES ou SPACES), transfere para o menu principal (COMEN01C/CM00); caso contrário, transfere para o programa de origem armazenado em CDEMO-FROM-TRANID/CDEMO-FROM-PROGRAM; antes de transferir, atualiza o contexto: CDEMO-FROM-TRANID recebe 'CCDL', CDEMO-FROM-PROGRAM recebe 'COCRDSLC', CDEMO-USRTYP-USER é ativado, CDEMO-PGM-ENTER é ativado, CDEMO-LAST-MAPSET recebe 'COCRDSL', CDEMO-LAST-MAP recebe 'CCRDSLA'; executa XCTL para transferência de controle; (4) Processamento de ENTER - quando pressionada, o programa processa os dados de entrada através de 2000-PROCESS-INPUTS, valida os critérios, e se válidos, lê os dados do arquivo e exibe os detalhes; se houver erro de validação, reexibe a tela com mensagens de erro. A subtarefa depende do copybook DFHAID para constantes de teclas de função (DFHPF03, DFHENTER) e gerencia flags como PFK-VALID e PFK-INVALID.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDSLC" class="badge">COCRDSLC</a>
</div>
 

### Gerenciamento de Mensagens de Erro e Informação

Esta subtarefa é responsável por gerenciar e exibir mensagens de erro e informação ao usuário. O componente implementa um sistema de mensagens com as seguintes características: (1) Variáveis de mensagem - WS-RETURN-MSG (mensagem de erro de 75 caracteres), WS-INFO-MSG (mensagem informativa de 40 caracteres), WS-LONG-MSG (mensagem longa de 500 caracteres para erros de arquivo); (2) Mensagens de erro pré-definidas com flags 88-level: 'PF03 pressed. Exiting' (quando PF03 é pressionado), 'Account number not provided' (quando conta não é fornecida), 'Card number not provided' (quando cartão não é fornecido), 'No input received' (quando nenhum critério é fornecido), 'Account number must be a non zero 11 digit number' (validação de conta), 'Card number if supplied must be a 16 digit number' (validação de cartão), 'Did not find this account in cards database' (conta não encontrada), 'Did not find cards for this search condition' (combinação conta/cartão não encontrada), 'Error reading Card Data File' (erro de leitura de arquivo); (3) Construção de mensagens de erro de arquivo - quando ocorre erro na leitura do arquivo, a mensagem é construída dinamicamente: 'File Error: [OPERAÇÃO] on [ARQUIVO] returned RESP [CÓDIGO], RESP2 [CÓDIGO2]' - exemplo: 'File Error: READ on CARDDAT returned RESP 16, RESP2 0'; (4) Lógica de prioridade de mensagens - apenas uma mensagem é exibida por vez; se WS-RETURN-MSG-OFF (espaços), a mensagem apropriada é selecionada; se já houver uma mensagem, não é sobrescrita; (5) Exibição de mensagens - mensagens são movidas para CCARD-ERROR-MSG (campo de saída da tela) e exibidas com cor apropriada (DFHRED para erro, DFHNEUTR para informação); (6) Mensagens informativas - 'Displaying requested details' é exibida quando dados são encontrados com sucesso. A subtarefa depende do copybook CSMSG01Y para mensagens comuns e gerencia flags como WS-RETURN-MSG-OFF, WS-NO-INFO-MESSAGE, INPUT-ERROR.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COCRDSLC" class="badge">COCRDSLC</a>
</div>
 
 
 