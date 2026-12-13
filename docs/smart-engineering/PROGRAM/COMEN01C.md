# COMEN01C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:1-308</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa CICS que implementa o menu principal para usuários regulares do sistema CardDemo. Exibe uma lista de opções de menu dinamicamente construída, validando a seleção do usuário e verificando permissões de acesso (diferenciando entre usuários comuns e administradores). Ao selecionar uma opção válida, realiza a transferência de controle (XCTL) para o programa correspondente, mantendo o contexto da aplicação através de COMMAREA compartilhada. Trata também a navegação de retorno à tela de login e a exibição de mensagens de erro para opções inválidas ou indisponíveis.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CSUSR01Y" class="badge">CSUSR01Y</a>

  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/PROGRAM/COSGN00C" class="badge">COSGN00C</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/COPYBOOK/COMEN02Y" class="badge">COMEN02Y</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/COPYBOOK/COMEN01" class="badge">COMEN01</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:26-26</code></span>
</div>
Seção de configuração do programa COBOL que define os parâmetros e características do ambiente de execução, incluindo especificações de arquivos, dispositivos de entrada/saída e outras configurações necessárias para o funcionamento da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
CONFIGURATION SECTION.
```

</details>
 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:31-64</code></span>
</div>
Seção de armazenamento de trabalho que define variáveis de controle e estado para o programa COMEN01C, um programa CICS de gerenciamento de cartões de crédito. Contém variáveis para identificação do programa, ID de transação, tratamento de erros, códigos de resposta CICS e opções de menu, além de incluir estruturas de dados compartilhadas através de COPY statements para mensagens, dados de usuário, títulos e informações de segurança. As variáveis são utilizadas para controlar o fluxo de processamento, validação de entrada do usuário e comunicação com recursos CICS.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.

       01 WS-VARIABLES.
         05 WS-PGMNAME                 PIC X(08) VALUE 'COMEN01C'.
         05 WS-TRANID                  PIC X(04) VALUE 'CM00'.
         05 WS-MESSAGE                 PIC X(80) VALUE SPACES.
         05 WS-USRSEC-FILE             PIC X(08) VALUE 'USRSEC  '.
         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.
           88 ERR-FLG-ON                         VALUE 'Y'.
           88 ERR-FLG-OFF                        VALUE 'N'.
         05 WS-RESP-CD                 PIC S9(09) COMP VALUE ZEROS.
         05 WS-REAS-CD                 PIC S9(09) COMP VALUE ZEROS.
         05 WS-OPTION-X                PIC X(02) JUST RIGHT.
         05 WS-OPTION                  PIC 9(02) VALUE 0.
         05 WS-IDX                     PIC S9(04) COMP VALUE ZEROS.
         05 WS-MENU-OPT-TXT            PIC X(40) VALUE SPACES.

       COPY COCOM01Y.
       COPY COMEN02Y.

       COPY COMEN01.

       COPY COTTL01Y.
       COPY CSDAT01Y.
       COPY CSMSG01Y.
       COPY CSUSR01Y.

       COPY DFHAID.
       COPY DFHBMSCA.

      *----------------------------------------------------------------*
      *                        LINKAGE SECTION
      *----------------------------------------------------------------*
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:64-71</code></span>
</div>
A seção de ligação que define a área de comunicação (COMMAREA) utilizada para passar dados entre programas CICS. Contém um buffer de tamanho variável (até 32.767 bytes) que recebe informações do programa chamador, com o tamanho real determinado pelo comprimento da área de entrada (EIBCALEN). Esta estrutura permite a integração entre módulos do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       LINKAGE SECTION.
       01  DFHCOMMAREA.
         05  LK-COMMAREA                           PIC X(01)
             OCCURS 1 TO 32767 TIMES DEPENDING ON EIBCALEN.

      *----------------------------------------------------------------*
      *
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:75-114</code></span>
</div>
Parágrafo principal que controla o fluxo de execução da aplicação de menu de cartão de crédito. Inicializa flags de erro e mensagens, validando se é a primeira entrada do programa ou um retorno; se for primeira entrada, exibe a tela de menu, caso contrário processa a entrada do usuário através da avaliação da tecla pressionada (ENTER para processar ação, PF3 para retornar à tela de login, ou outras teclas geram mensagem de erro). Ao final, retorna o controle ao CICS mantendo o estado da aplicação através da COMMAREA.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET ERR-FLG-OFF TO TRUE

           MOVE SPACES TO WS-MESSAGE
                          ERRMSGO OF COMEN1AO

           IF EIBCALEN = 0
               MOVE 'COSGN00C' TO CDEMO-FROM-PROGRAM
               PERFORM RETURN-TO-SIGNON-SCREEN
           ELSE
               MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
               IF NOT CDEMO-PGM-REENTER
                   SET CDEMO-PGM-REENTER    TO TRUE
                   MOVE LOW-VALUES          TO COMEN1AO
                   PERFORM SEND-MENU-SCREEN
               ELSE
                   PERFORM RECEIVE-MENU-SCREEN
                   EVALUATE EIBAID
                       WHEN DFHENTER
                           PERFORM PROCESS-ENTER-KEY
                       WHEN DFHPF3
                           MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM
                           PERFORM RETURN-TO-SIGNON-SCREEN
                       WHEN OTHER
                           MOVE 'Y'                       TO WS-ERR-FLG
                           MOVE CCDA-MSG-INVALID-KEY      TO WS-MESSAGE
                           PERFORM SEND-MENU-SCREEN
                   END-EVALUATE
               END-IF
           END-IF

           EXEC CICS RETURN
                     TRANSID (WS-TRANID)
                     COMMAREA (CARDDEMO-COMMAREA)
           END-EXEC.

      *----------------------------------------------------------------*
      *                      PROCESS-ENTER-KEY
      *----------------------------------------------------------------*
```

</details>
 



 
 
### PROCESS-ENTER-KEY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:115-195</code></span>
</div>
Processa a entrada do usuário quando uma tecla é pressionada no menu principal, validando a opção selecionada quanto ao formato numérico, intervalo permitido e permissões de acesso baseadas no tipo de usuário. Caso a opção seja válida, transfere o controle para o programa correspondente via XCTL, passando a área de comunicação compartilhada; caso contrário, exibe mensagens de erro apropriadas e retorna à tela do menu.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM VARYING WS-IDX
                   FROM LENGTH OF OPTIONI OF COMEN1AI BY -1 UNTIL
                   OPTIONI OF COMEN1AI(WS-IDX:1) NOT = SPACES OR
                   WS-IDX = 1
           END-PERFORM
           MOVE OPTIONI OF COMEN1AI(1:WS-IDX) TO WS-OPTION-X
           INSPECT WS-OPTION-X REPLACING ALL ' ' BY '0'
           MOVE WS-OPTION-X              TO WS-OPTION
           MOVE WS-OPTION                TO OPTIONO OF COMEN1AO

           IF WS-OPTION IS NOT NUMERIC OR
              WS-OPTION > CDEMO-MENU-OPT-COUNT OR
              WS-OPTION = ZEROS
               MOVE 'Y'     TO WS-ERR-FLG
               MOVE 'Please enter a valid option number...' TO
                               WS-MESSAGE
               PERFORM SEND-MENU-SCREEN
           END-IF

           IF CDEMO-USRTYP-USER AND
              CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A'
               SET ERR-FLG-ON          TO TRUE
               MOVE SPACES             TO WS-MESSAGE
               MOVE 'No access - Admin Only option... ' TO
                                       WS-MESSAGE
               PERFORM SEND-MENU-SCREEN
           END-IF

           IF NOT ERR-FLG-ON
              EVALUATE TRUE
                WHEN CDEMO-MENU-OPT-PGMNAME(WS-OPTION) = 'COPAUS0C'
                   EXEC CICS INQUIRE
                       PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION))
                       NOHANDLE
                   END-EXEC
                   IF EIBRESP = DFHRESP(NORMAL)
                      MOVE WS-TRANID    TO CDEMO-FROM-TRANID
                      MOVE WS-PGMNAME   TO CDEMO-FROM-PROGRAM
                      MOVE ZEROS        TO CDEMO-PGM-CONTEXT
                      EXEC CICS XCTL
                          PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION))
                          COMMAREA(CARDDEMO-COMMAREA)
                      END-EXEC
                   ELSE
                      MOVE SPACES             TO WS-MESSAGE
                      MOVE DFHRED             TO ERRMSGC  OF COMEN1AO
                      STRING 'This option '       DELIMITED BY SIZE
                               CDEMO-MENU-OPT-NAME(WS-OPTION)
                                          DELIMITED BY '  '
                            ' is not installed...'   DELIMITED BY SIZE
                          INTO WS-MESSAGE
                     END-IF
                  WHEN CDEMO-MENU-OPT-PGMNAME(WS-OPTION)(1:5) = 'DUMMY'
                     MOVE SPACES             TO WS-MESSAGE
                     MOVE DFHGREEN           TO ERRMSGC  OF COMEN1AO
                     STRING 'This option '       DELIMITED BY SIZE
                             CDEMO-MENU-OPT-NAME(WS-OPTION)
                                         DELIMITED BY SPACE
                            'is coming soon ...'   DELIMITED BY SIZE
                       INTO WS-MESSAGE
                  WHEN OTHER
                     MOVE WS-TRANID    TO CDEMO-FROM-TRANID
                     MOVE WS-PGMNAME   TO CDEMO-FROM-PROGRAM
                     MOVE WS-PGMNAME   TO CDEMO-FROM-PROGRAM
      *              MOVE WS-USER-ID   TO CDEMO-USER-ID
      *              MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE
                     MOVE ZEROS        TO CDEMO-PGM-CONTEXT
                     EXEC CICS
                         XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION))
                         COMMAREA(CARDDEMO-COMMAREA)
                     END-EXEC
              END-EVALUATE

              PERFORM SEND-MENU-SCREEN
           END-IF.

      *----------------------------------------------------------------*
      *                      RETURN-TO-SIGNON-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RETURN-TO-SIGNON-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:196-207</code></span>
</div>
Realiza a transferência de controle para a tela de login do sistema. Se nenhum programa de destino foi especificado, utiliza o programa padrão de autenticação (COSGN00C). Executa uma transferência CICS (XCTL) para o programa designado, encerrando a execução do programa atual e iniciando o novo fluxo de autenticação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF CDEMO-TO-PROGRAM = LOW-VALUES OR SPACES
               MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM
           END-IF
           EXEC CICS
               XCTL PROGRAM(CDEMO-TO-PROGRAM)
           END-EXEC.

      *----------------------------------------------------------------*
      *                      SEND-MENU-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### SEND-MENU-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:208-224</code></span>
</div>
Envia a tela de menu principal para o usuário, preparando e exibindo as informações de cabeçalho e opções de menu disponíveis. Utiliza CICS SEND para transmitir o mapa COMEN1A com as mensagens e dados formatados, limpando a tela anterior (ERASE) para apresentar uma interface atualizada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM POPULATE-HEADER-INFO
           PERFORM BUILD-MENU-OPTIONS

           MOVE WS-MESSAGE TO ERRMSGO OF COMEN1AO

           EXEC CICS SEND
                     MAP('COMEN1A')
                     MAPSET('COMEN01')
                     FROM(COMEN1AO)
                     ERASE
           END-EXEC.

      *----------------------------------------------------------------*
      *                      RECEIVE-MENU-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RECEIVE-MENU-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:225-237</code></span>
</div>
Recebe dados da tela de menu do usuário através de uma transação CICS, capturando a entrada no mapa COMEN1A do mapset COMEN01 e armazenando-a na estrutura COMEN1AI, com tratamento de erros através dos códigos de resposta.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE
                     MAP('COMEN1A')
                     MAPSET('COMEN01')
                     INTO(COMEN1AI)
                     RESP(WS-RESP-CD)
                     RESP2(WS-REAS-CD)
           END-EXEC.

      *----------------------------------------------------------------*
      *                      POPULATE-HEADER-INFO
      *----------------------------------------------------------------*
```

</details>
 



 
 
### POPULATE-HEADER-INFO
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:238-261</code></span>
</div>
Popula os campos de cabeçalho da tela com informações do sistema, incluindo data e hora atual, títulos da aplicação, identificador da transação e nome do programa. Extrai componentes individuais da data e hora do sistema para formatação e exibe-os nos campos de saída do mapa COMEN1AO.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA

           MOVE CCDA-TITLE01           TO TITLE01O OF COMEN1AO
           MOVE CCDA-TITLE02           TO TITLE02O OF COMEN1AO
           MOVE WS-TRANID              TO TRNNAMEO OF COMEN1AO
           MOVE WS-PGMNAME             TO PGMNAMEO OF COMEN1AO

           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY

           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF COMEN1AO

           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS

           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF COMEN1AO.

      *----------------------------------------------------------------*
      *                      BUILD-MENU-OPTIONS
      *----------------------------------------------------------------*
```

</details>
 



 
 
### BUILD-MENU-OPTIONS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COMEN01C.cbl:262-308</code></span>
</div>
Constrói dinamicamente as opções de menu para exibição na tela, iterando sobre o array de opções disponíveis e formatando cada uma com seu número e descrição. Para cada opção, concatena o número da opção com um ponto e o nome correspondente, atribuindo o texto formatado aos campos de saída da MAP (OPTN001O até OPTN012O) através de um EVALUATE que mapeia o índice para o campo de tela apropriado.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM VARYING WS-IDX FROM 1 BY 1 UNTIL
                           WS-IDX > CDEMO-MENU-OPT-COUNT

               MOVE SPACES             TO WS-MENU-OPT-TXT

               STRING CDEMO-MENU-OPT-NUM(WS-IDX)  DELIMITED BY SIZE
                      '. '                         DELIMITED BY SIZE
                      CDEMO-MENU-OPT-NAME(WS-IDX) DELIMITED BY SIZE
                 INTO WS-MENU-OPT-TXT

               EVALUATE WS-IDX
                   WHEN 1
                       MOVE WS-MENU-OPT-TXT TO OPTN001O
                   WHEN 2
                       MOVE WS-MENU-OPT-TXT TO OPTN002O
                   WHEN 3
                       MOVE WS-MENU-OPT-TXT TO OPTN003O
                   WHEN 4
                       MOVE WS-MENU-OPT-TXT TO OPTN004O
                   WHEN 5
                       MOVE WS-MENU-OPT-TXT TO OPTN005O
                   WHEN 6
                       MOVE WS-MENU-OPT-TXT TO OPTN006O
                   WHEN 7
                       MOVE WS-MENU-OPT-TXT TO OPTN007O
                   WHEN 8
                       MOVE WS-MENU-OPT-TXT TO OPTN008O
                   WHEN 9
                       MOVE WS-MENU-OPT-TXT TO OPTN009O
                   WHEN 10
                       MOVE WS-MENU-OPT-TXT TO OPTN010O
                   WHEN 11
                       MOVE WS-MENU-OPT-TXT TO OPTN011O
                   WHEN 12
                       MOVE WS-MENU-OPT-TXT TO OPTN012O
                   WHEN OTHER
                       CONTINUE
               END-EVALUATE

           END-PERFORM.


      *
      * Ver: CardDemo_v1.0-15-g27d6c6f-68 Date: 2022-07-19 23:12:33 CDT
      *
```

</details>
 
 
 
 
 
 

 