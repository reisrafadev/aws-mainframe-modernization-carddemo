# COPAUS0C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:1-1032</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa CICS/COBOL que apresenta uma visão resumida das mensagens de autorização de cartão de crédito, permitindo consulta de autorizações pendentes por ID de conta. O programa integra-se com o banco de dados IMS para recuperar dados de autorização, conta e cliente, oferecendo navegação entre páginas de resultados e acesso a detalhes específicos de autorização através de seleção de registros. Implementa validação de entrada, tratamento de erros e gerenciamento de estado da sessão via área de comunicação compartilhada (COMMAREA).


 



## Diagrama
```mermaid
sequenceDiagram
    participant User as "User"
    participant CICS as "CICS"
    participant COPAUS0C as "COPAUS0C Program"
    participant Screen as "BMS Screen"
    participant IMS as "IMS Database"

    User->>CICS: Send Transaction CPVS
    CICS->>COPAUS0C: Invoke Program
    
    alt First Entry (EIBCALEN = 0)
        COPAUS0C->>COPAUS0C: Initialize CARDDEMO-COMMAREA
        COPAUS0C->>Screen: Send PAULST Screen (ERASE)
    else Subsequent Entry
        COPAUS0C->>Screen: Receive PAULST Screen
        Screen-->>COPAUS0C: Return Screen Data
        
        alt ENTER Key Pressed
            COPAUS0C->>COPAUS0C: Validate Account ID
            COPAUS0C->>COPAUS0C: Process Selection
            COPAUS0C->>IMS: Gather Authorization Details
            IMS-->>COPAUS0C: Return Auth Data
            COPAUS0C->>Screen: Send PAULST Screen
        else PF3 Key Pressed
            COPAUS0C->>COPAUS0C: Set Program to Menu
            COPAUS0C->>Screen: Send PAULST Screen
        else PF7 Key Pressed
            COPAUS0C->>COPAUS0C: Process PF7 (Previous Page)
            COPAUS0C->>Screen: Send PAULST Screen
        else PF8 Key Pressed
            COPAUS0C->>COPAUS0C: Process PF8 (Next Page)
            COPAUS0C->>Screen: Send PAULST Screen
        else Other Key
            COPAUS0C->>COPAUS0C: Set Error Flag
            COPAUS0C->>Screen: Send Error Message
        end
    end
    
    COPAUS0C->>CICS: Return with COMMAREA
    CICS-->>User: Return to CICS
```



## Referências
<div class="badges">

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>

  <a href="/PROGRAM/COSGN00C" class="badge">COSGN00C</a>

  <a href="/COPYBOOK/CVCUS01Y" class="badge">CVCUS01Y</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/COPYBOOK/CSMSG02Y" class="badge">CSMSG02Y</a>

  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>

  <a href="/COPYBOOK/CIPAUSMY" class="badge">CIPAUSMY</a>

  <a href="/COPYBOOK/CVACT02Y" class="badge">CVACT02Y</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/COPYBOOK/COPAU00" class="badge">COPAU00</a>

  <a href="/COPYBOOK/CIPAUDTY" class="badge">CIPAUDTY</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:26-26</code></span>
</div>
Seção de configuração do programa COBOL que define os parâmetros e características do ambiente de execução, incluindo definições de arquivos, dispositivos de entrada/saída e outras configurações necessárias para o funcionamento da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
CONFIGURATION SECTION.
```

</details>
 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:29-168</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis e estruturas de dados utilizadas pelo programa de visualização de autorizações pendentes de cartão de crédito. Contém variáveis de controle para navegação entre telas (CICS), nomes de arquivos de dados (contas, clientes e cartões), flags de processamento para rastreamento de estados (leitura de referência cruzada, registros mestres, fim de arquivo), e estruturas de dados para manipulação de informações de autorização, incluindo layouts de segmentos IMS para resumo e detalhes de autorizações pendentes. Também incorpora copybooks compartilhados para títulos de tela, mensagens comuns, registros de conta/cliente e definições de códigos de retorno CICS/BMS.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WORKING-STORAGE SECTION.                                                 
                                                                                
       01 WS-VARIABLES.                                                         
         05 WS-PGM-AUTH-SMRY           PIC X(08) VALUE 'COPAUS0C'.              
         05 WS-PGM-AUTH-DTL            PIC X(08) VALUE 'COPAUS1C'.              
         05 WS-PGM-MENU                PIC X(08) VALUE 'COMEN01C'.              
         05 WS-CICS-TRANID             PIC X(04) VALUE 'CPVS'.                  
         05 WS-MESSAGE                 PIC X(80) VALUE SPACES.                  
         05 WS-ACCTFILENAME            PIC X(8)  VALUE 'ACCTDAT '.              
         05 WS-CUSTFILENAME            PIC X(8)  VALUE 'CUSTDAT '.              
         05 WS-CARDFILENAME            PIC X(8)  VALUE 'CARDDAT '.              
         05 WS-CARDXREFNAME-ACCT-PATH  PIC X(8)  VALUE 'CXACAIX '.              
         05 WS-CCXREF-FILE             PIC X(08) VALUE 'CCXREF  '.              
                                                                                
         05 WS-ACCT-ID                 PIC  X(11).                              
         05 WS-AUTH-KEY-SAVE           PIC  X(08).                              
         05 WS-AUTH-APRV-STAT          PIC  X(01).                              
         05 WS-RESP-CD                 PIC S9(09) COMP VALUE ZEROS.             
         05 WS-REAS-CD                 PIC S9(09) COMP VALUE ZEROS.             
         05 WS-RESP-CD-DIS             PIC  9(09).                              
         05 WS-REAS-CD-DIS             PIC  9(09).                              
         05 WS-REC-COUNT               PIC S9(04) COMP VALUE ZEROS.             
         05 WS-IDX                     PIC S9(04) COMP VALUE ZEROS.             
         05 WS-PAGE-NUM                PIC S9(04) COMP VALUE ZEROS.             
                                                                                
         05 WS-AUTH-AMT                PIC -zzzzzzz9.99.                        
         05 WS-DISPLAY-AMT12           PIC -zzzzzzz9.99.                        
         05 WS-DISPLAY-AMT9            PIC -zzzz9.99.                           
         05 WS-DISPLAY-COUNT           PIC 9(03).                               
         05 WS-AUTH-DATE               PIC X(08) VALUE '00/00/00'.              
         05 WS-AUTH-TIME               PIC X(08) VALUE '00:00:00'.              
                                                                                
      ******************************************************************        
      *      File and data Handling                                             
      ******************************************************************        
         05 WS-XREF-RID.                                                        
           10  WS-CARD-RID-CARDNUM                 PIC X(16).                   
           10  WS-CARD-RID-CUST-ID                 PIC 9(09).                   
           10  WS-CARD-RID-CUST-ID-X REDEFINES                                  
                  WS-CARD-RID-CUST-ID              PIC X(09).                   
           10  WS-CARD-RID-ACCT-ID                 PIC 9(11).                   
           10  WS-CARD-RID-ACCT-ID-X REDEFINES                                  
                  WS-CARD-RID-ACCT-ID              PIC X(11).                   
                                                                                
       01 WS-IMS-VARIABLES.
          05 PSB-NAME                        PIC X(8) VALUE 'PSBPAUTB'.
          05 PCB-OFFSET.
             10 PAUT-PCB-NUM                 PIC S9(4) COMP VALUE +1.
          05 IMS-RETURN-CODE                 PIC X(02).
             88 STATUS-OK                    VALUE '  ', 'FW'.                  
             88 SEGMENT-NOT-FOUND            VALUE 'GE'.                        
             88 DUPLICATE-SEGMENT-FOUND      VALUE 'II'.                        
             88 WRONG-PARENTAGE              VALUE 'GP'.                        
             88 END-OF-DB                    VALUE 'GB'.                        
             88 DATABASE-UNAVAILABLE         VALUE 'BA'.                        
             88 PSB-SCHEDULED-MORE-THAN-ONCE VALUE 'TC'.                        
             88 COULD-NOT-SCHEDULE-PSB       VALUE 'TE'.                        
             88 RETRY-CONDITION              VALUE 'BA', 'FH', 'TE'.            
          05 WS-IMS-PSB-SCHD-FLG             PIC X(1).                          
             88  IMS-PSB-SCHD                VALUE 'Y'.                         
             88  IMS-PSB-NOT-SCHD            VALUE 'N'.                         
                                                                                
                                                                                
       01  WS-SWITCHES.                                                         
           05 WS-XREF-READ-FLG           PIC X(1).                              
              88 ACCT-NFOUND-XREF                  VALUE 'N'.                   
              88 ACCT-FOUND-XREF                   VALUE 'Y'.                   
           05 WS-ACCT-MASTER-READ-FLG    PIC X(1).                              
              88 FOUND-ACCT-IN-MSTR                VALUE 'Y'.                   
              88 NFOUND-ACCT-IN-MSTR               VALUE 'N'.                   
           05 WS-CUST-MASTER-READ-FLG    PIC X(1).                              
              88 FOUND-CUST-IN-MSTR                VALUE 'Y'.                   
              88 NFOUND-CUST-IN-MSTR               VALUE 'N'.                   
           05 WS-PAUT-SMRY-SEG-FLG       PIC X(1).                              
              88 FOUND-PAUT-SMRY-SEG               VALUE 'Y'.                   
              88 NFOUND-PAUT-SMRY-SEG              VALUE 'N'.                   
           05 WS-ERR-FLG                 PIC X(1)  VALUE 'N'.                   
              88 ERR-FLG-ON                        VALUE 'Y'.                   
              88 ERR-FLG-OFF                       VALUE 'N'.                   
           05 WS-AUTHS-EOF               PIC X(1)  VALUE 'N'.                   
              88 AUTHS-EOF                         VALUE 'Y'.                   
              88 AUTHS-NOT-EOF                     VALUE 'N'.                   
           05 WS-SEND-ERASE-FLG          PIC X(1)  VALUE 'Y'.                   
              88 SEND-ERASE-YES                    VALUE 'Y'.                   
              88 SEND-ERASE-NO                     VALUE 'N'.                   
                                                                                
       COPY COCOM01Y.                                                           
          05 CDEMO-CPVS-INFO.                                                   
             10 CDEMO-CPVS-PAU-SEL-FLG     PIC X(01).                           
             10 CDEMO-CPVS-PAU-SELECTED    PIC X(08).                           
             10 CDEMO-CPVS-PAUKEY-PREV-PG  PIC X(08) OCCURS 20 TIMES.           
             10 CDEMO-CPVS-PAUKEY-LAST     PIC X(08).                           
             10 CDEMO-CPVS-PAGE-NUM        PIC S9(04) COMP.                     
             10 CDEMO-CPVS-NEXT-PAGE-FLG   PIC X(01) VALUE 'N'.                 
                88 NEXT-PAGE-YES                     VALUE 'Y'.                 
                88 NEXT-PAGE-NO                      VALUE 'N'.                 
             10 CDEMO-CPVS-AUTH-KEYS       PIC X(08) OCCURS 5 TIMES.            
                                                                                
      *BMS Copybook
       COPY COPAU00.

      *Screen Titles
       COPY COTTL01Y.

      *Current Date
       COPY CSDAT01Y.

      *Common Messages
       COPY CSMSG01Y.

      *Abend Variables
       COPY CSMSG02Y.

      *ACCOUNT RECORD LAYOUT
       COPY CVACT01Y.

      *CUSTOMER RECORD LAYOUT
       COPY CVACT02Y.

      *CARD XREF LAYOUT
       COPY CVACT03Y.

      *CUSTOMER LAYOUT
       COPY CVCUS01Y.

      *----------------------------------------------------------------*
      *  IMS SEGMENT LAYOUT
      *----------------------------------------------------------------*

      *- PENDING AUTHORIZATION SUMMARY SEGMENT - ROOT
       01 PENDING-AUTH-SUMMARY.
       COPY CIPAUSMY.

      *- PENDING AUTHORIZATION DETAILS SEGMENT - CHILD
       01 PENDING-AUTH-DETAILS.
       COPY CIPAUDTY.


       COPY DFHAID.
       COPY DFHBMSCA.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:168-173</code></span>
</div>
A seção de ligação que define a área de comunicação (COMMAREA) utilizada para passar dados entre programas CICS. Contém um buffer de tamanho variável (até 32.767 bytes) que recebe informações do programa chamador, permitindo a troca de dados entre transações e programas no ambiente de processamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       LINKAGE SECTION.
       01  DFHCOMMAREA.
         05  LK-COMMAREA                           PIC X(01)
             OCCURS 1 TO 32767 TIMES DEPENDING ON EIBCALEN.
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:178-260</code></span>
</div>
Parágrafo principal do programa que gerencia a exibição e processamento da tela de resumo de autorizações de conta. Inicializa variáveis de controle e, dependendo da presença de COMMAREA, executa o fluxo de entrada inicial ou processa as interações do usuário (teclas Enter, PF3, PF7 e PF8). Valida o ID da conta recebido, coleta detalhes da autorização e retorna à transação CICS com a COMMAREA atualizada para manter o estado da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           SET ERR-FLG-OFF TO TRUE
           SET AUTHS-NOT-EOF TO TRUE
           SET NEXT-PAGE-NO TO TRUE
           SET SEND-ERASE-YES TO TRUE

           MOVE SPACES TO WS-MESSAGE ERRMSGO OF COPAU0AO

           MOVE -1       TO ACCTIDL OF COPAU0AI

           IF EIBCALEN = 0
               INITIALIZE CARDDEMO-COMMAREA
               MOVE WS-PGM-AUTH-SMRY    TO CDEMO-TO-PROGRAM

               SET CDEMO-PGM-REENTER    TO TRUE
               MOVE LOW-VALUES          TO COPAU0AO
               MOVE -1                  TO ACCTIDL OF COPAU0AI

              PERFORM SEND-PAULST-SCREEN
           ELSE
               MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA

               IF NOT CDEMO-PGM-REENTER
                  SET CDEMO-PGM-REENTER     TO TRUE

                  MOVE LOW-VALUES           TO COPAU0AO

                  IF CDEMO-ACCT-ID IS NUMERIC
                     MOVE CDEMO-ACCT-ID     TO WS-ACCT-ID
                                               ACCTIDO OF COPAU0AO
                  ELSE
                     MOVE SPACE             TO ACCTIDO OF COPAU0AO
                     MOVE LOW-VALUES        TO WS-ACCT-ID
                  END-IF

                  PERFORM GATHER-DETAILS

                  SET SEND-ERASE-YES TO TRUE

                  PERFORM SEND-PAULST-SCREEN

               ELSE
                  PERFORM RECEIVE-PAULST-SCREEN

                  EVALUATE EIBAID
                     WHEN DFHENTER
                       PERFORM PROCESS-ENTER-KEY

                       IF WS-ACCT-ID = LOW-VALUES
                          MOVE SPACE           TO ACCTIDO   OF COPAU0AO
                       ELSE
                          MOVE WS-ACCT-ID      TO ACCTIDO   OF COPAU0AO
                       END-IF

                       PERFORM SEND-PAULST-SCREEN
                     WHEN DFHPF3
                       MOVE WS-PGM-MENU        TO CDEMO-TO-PROGRAM
                       PERFORM RETURN-TO-PREV-SCREEN
                       PERFORM SEND-PAULST-SCREEN
                     WHEN DFHPF7
                       PERFORM PROCESS-PF7-KEY
                       PERFORM SEND-PAULST-SCREEN
                     WHEN DFHPF8
                       PERFORM PROCESS-PF8-KEY
                       PERFORM SEND-PAULST-SCREEN
                     WHEN OTHER
                       MOVE 'Y'              TO WS-ERR-FLG
                       MOVE -1               TO ACCTIDL OF COPAU0AI
                       MOVE CCDA-MSG-INVALID-KEY  TO WS-MESSAGE
                       PERFORM SEND-PAULST-SCREEN
                  END-EVALUATE
               END-IF
           END-IF

           EXEC CICS RETURN
                     TRANSID (WS-CICS-TRANID)
                     COMMAREA (CARDDEMO-COMMAREA)
           END-EXEC.


      *****************************************************************
```

</details>
 



 
 
### PROCESS-ENTER-KEY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:261-341</code></span>
</div>
Processa a entrada do usuário na tela de seleção de autorização de conta, validando o ID da conta (obrigatório e numérico) e a seleção de uma opção de autorização. Quando uma seleção válida é detectada (marcada com 'S' ou 's'), o parágrafo transfere o controle para o programa de detalhes de autorização correspondente via XCTL, passando os dados da conta e contexto através da COMMAREA. Exibe mensagens de erro apropriadas para entradas inválidas ou ausentes, posicionando o cursor no campo de ID da conta para correção.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           IF ACCTIDI OF COPAU0AI = SPACES OR LOW-VALUES
              MOVE LOW-VALUES                 TO WS-ACCT-ID

              MOVE 'Y'                        TO WS-ERR-FLG
              MOVE
              'Please enter Acct Id...'       TO WS-MESSAGE

              MOVE -1                         TO ACCTIDL OF COPAU0AI
           ELSE
              IF ACCTIDI OF COPAU0AI IS NOT NUMERIC
                MOVE LOW-VALUES               TO WS-ACCT-ID

                MOVE 'Y'                      TO WS-ERR-FLG
                MOVE
                'Acct Id must be Numeric ...' TO WS-MESSAGE

                MOVE -1                       TO ACCTIDL OF COPAU0AI

              ELSE
                MOVE ACCTIDI OF COPAU0AI      TO WS-ACCT-ID
                                                 CDEMO-ACCT-ID
                EVALUATE TRUE
                  WHEN SEL0001I OF COPAU0AI NOT = SPACES AND LOW-VALUES
                   MOVE SEL0001I OF COPAU0AI TO CDEMO-CPVS-PAU-SEL-FLG
                   MOVE CDEMO-CPVS-AUTH-KEYS(1)
                                             TO CDEMO-CPVS-PAU-SELECTED
                  WHEN SEL0002I OF COPAU0AI NOT = SPACES AND LOW-VALUES
                   MOVE SEL0002I OF COPAU0AI TO CDEMO-CPVS-PAU-SEL-FLG
                   MOVE CDEMO-CPVS-AUTH-KEYS(2)
                                             TO CDEMO-CPVS-PAU-SELECTED
                  WHEN SEL0003I OF COPAU0AI NOT = SPACES AND LOW-VALUES
                   MOVE SEL0003I OF COPAU0AI TO CDEMO-CPVS-PAU-SEL-FLG
                   MOVE CDEMO-CPVS-AUTH-KEYS(3)
                                             TO CDEMO-CPVS-PAU-SELECTED
                  WHEN SEL0004I OF COPAU0AI NOT = SPACES AND LOW-VALUES
                   MOVE SEL0004I OF COPAU0AI TO CDEMO-CPVS-PAU-SEL-FLG
                   MOVE CDEMO-CPVS-AUTH-KEYS(4)
                                             TO CDEMO-CPVS-PAU-SELECTED
                  WHEN SEL0005I OF COPAU0AI NOT = SPACES AND LOW-VALUES
                   MOVE SEL0005I OF COPAU0AI TO CDEMO-CPVS-PAU-SEL-FLG
                   MOVE CDEMO-CPVS-AUTH-KEYS(5)
                                             TO CDEMO-CPVS-PAU-SELECTED
                  WHEN OTHER
                   MOVE SPACES   TO CDEMO-CPVS-PAU-SEL-FLG
                   MOVE SPACES   TO CDEMO-CPVS-PAU-SELECTED
                END-EVALUATE
                IF (CDEMO-CPVS-PAU-SEL-FLG NOT = SPACES AND LOW-VALUES)
                   AND
                   (CDEMO-CPVS-PAU-SELECTED NOT = SPACES AND LOW-VALUES)
                   EVALUATE CDEMO-CPVS-PAU-SEL-FLG
                     WHEN 'S'
                     WHEN 's'
                        MOVE WS-PGM-AUTH-DTL  TO CDEMO-TO-PROGRAM
                        MOVE WS-CICS-TRANID   TO CDEMO-FROM-TRANID
                        MOVE WS-PGM-AUTH-SMRY TO CDEMO-FROM-PROGRAM
                        MOVE 0                TO CDEMO-PGM-CONTEXT
                        SET CDEMO-PGM-ENTER   TO TRUE

                        EXEC CICS
                            XCTL PROGRAM(CDEMO-TO-PROGRAM)
                            COMMAREA(CARDDEMO-COMMAREA)
                        END-EXEC
                     WHEN OTHER
                       MOVE
                       'Invalid selection. Valid value is S'
                                              TO WS-MESSAGE
                       MOVE -1                TO ACCTIDL OF COPAU0AI
                   END-EVALUATE
                END-IF

              END-IF
           END-IF

           PERFORM GATHER-DETAILS
           .


      *****************************************************************
```

</details>
 



 
 
### GATHER-DETAILS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:342-361</code></span>
</div>
Parágrafo responsável por preparar e exibir os detalhes da conta do cliente na tela de autorização. Inicializa o campo de entrada de ID da conta, reseta a numeração de páginas e, quando um ID de conta válido é fornecido, executa a busca dos dados da conta, inicializa as informações de autorização e processa a navegação para a próxima página se os dados do sumário de autorização forem encontrados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           MOVE -1       TO ACCTIDL OF COPAU0AI

           MOVE 0        TO CDEMO-CPVS-PAGE-NUM

           IF WS-ACCT-ID NOT = LOW-VALUES
              PERFORM GATHER-ACCOUNT-DETAILS

              PERFORM INITIALIZE-AUTH-DATA

              IF FOUND-PAUT-SMRY-SEG
                 PERFORM PROCESS-PAGE-FORWARD
              END-IF
           END-IF
           .


      *****************************************************************
```

</details>
 



 
 
### PROCESS-PF7-KEY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:362-387</code></span>
</div>
Processa a ação da tecla PF7 (página anterior) na tela de autorização de cartão de crédito. Quando acionada, decrementa o número da página atual, recupera os dados de autorização da página anterior armazenados em cache, reinicializa os campos de dados e reexibe a tela. Se o usuário já estiver na primeira página, exibe uma mensagem informativa impedindo a navegação para trás.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           IF CDEMO-CPVS-PAGE-NUM > 1
              COMPUTE CDEMO-CPVS-PAGE-NUM = CDEMO-CPVS-PAGE-NUM - 1

              MOVE CDEMO-CPVS-PAUKEY-PREV-PG(CDEMO-CPVS-PAGE-NUM)
                                           TO WS-AUTH-KEY-SAVE
              PERFORM GET-AUTH-SUMMARY

              SET SEND-ERASE-NO            TO TRUE

              SET NEXT-PAGE-YES            TO TRUE
              MOVE -1                      TO ACCTIDL OF COPAU0AI

              PERFORM INITIALIZE-AUTH-DATA

              PERFORM PROCESS-PAGE-FORWARD
           ELSE
              MOVE 'You are already at the top of the page...' TO
                               WS-MESSAGE
              SET SEND-ERASE-NO            TO TRUE
           END-IF
           .

      *****************************************************************
```

</details>
 



 
 
### PROCESS-PF8-KEY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:388-414</code></span>
</div>
Processa a ação da tecla PF8 (página seguinte) na tela de autorizações de cartão de crédito. Recupera a última chave de autorização salva e, se existir, obtém o resumo de autorizações e reposiciona os dados. Caso haja próxima página disponível, inicializa os dados de autorização e avança para a página seguinte; caso contrário, exibe mensagem informando que já se encontra no final da listagem.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           IF CDEMO-CPVS-PAUKEY-LAST = SPACES OR LOW-VALUES
               MOVE LOW-VALUES             TO WS-AUTH-KEY-SAVE
           ELSE
               MOVE CDEMO-CPVS-PAUKEY-LAST TO WS-AUTH-KEY-SAVE

               PERFORM GET-AUTH-SUMMARY
               PERFORM REPOSITION-AUTHORIZATIONS
           END-IF

           MOVE -1                         TO ACCTIDL OF COPAU0AI

           SET SEND-ERASE-NO               TO TRUE

           IF NEXT-PAGE-YES
               PERFORM INITIALIZE-AUTH-DATA

               PERFORM PROCESS-PAGE-FORWARD
           ELSE
               MOVE 'You are already at the bottom of the page...'
                                           TO WS-MESSAGE
           END-IF
           .

      *****************************************************************
```

</details>
 



 
 
### PROCESS-PAGE-FORWARD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:415-457</code></span>
</div>
Processa a navegação para a próxima página de autorizações de cartão de crédito. O parágrafo recupera até 5 registros de autorização, populando a lista de exibição e rastreando a chave da última autorização processada para cada página. Quando a tecla PF7 é pressionada na primeira linha, repositiona os dados; caso contrário, busca novos registros. Ao final, verifica se existem mais registros disponíveis para determinar se há próxima página a ser exibida, permitindo navegação eficiente através de grandes volumes de dados de autorização.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           IF ERR-FLG-OFF

               MOVE 1             TO  WS-IDX

               MOVE LOW-VALUES    TO CDEMO-CPVS-PAUKEY-LAST

               PERFORM UNTIL WS-IDX > 5 OR AUTHS-EOF OR ERR-FLG-ON
                   IF EIBAID = DFHPF7 AND WS-IDX = 1
                      PERFORM REPOSITION-AUTHORIZATIONS
                   ELSE
                      PERFORM GET-AUTHORIZATIONS
                   END-IF
                   IF AUTHS-NOT-EOF AND ERR-FLG-OFF
                       PERFORM POPULATE-AUTH-LIST
                       COMPUTE WS-IDX = WS-IDX + 1

                       MOVE PA-AUTHORIZATION-KEY TO
                                             CDEMO-CPVS-PAUKEY-LAST
                       IF WS-IDX = 2
                          COMPUTE CDEMO-CPVS-PAGE-NUM =
                                  CDEMO-CPVS-PAGE-NUM + 1
                          MOVE PA-AUTHORIZATION-KEY TO
                          CDEMO-CPVS-PAUKEY-PREV-PG(CDEMO-CPVS-PAGE-NUM)
                       END-IF
                   END-IF
               END-PERFORM

               IF AUTHS-NOT-EOF AND ERR-FLG-OFF
                   PERFORM GET-AUTHORIZATIONS
                   IF AUTHS-NOT-EOF AND ERR-FLG-OFF
                       SET NEXT-PAGE-YES TO TRUE
                   ELSE
                       SET NEXT-PAGE-NO TO TRUE
                   END-IF
               END-IF

           END-IF.


      *****************************************************************
```

</details>
 



 
 
### GET-AUTHORIZATIONS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:458-487</code></span>
</div>
Realiza a leitura de registros de autorizações pendentes do banco de dados IMS utilizando a chamada DLI GNP (Get Next Parent). O parágrafo processa o status retornado pela operação, definindo flags de controle para indicar se há mais registros disponíveis ou se o final do banco de dados foi atingido. Em caso de erro durante a leitura, captura o código de erro, monta uma mensagem descritiva e envia a tela de status para o usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           EXEC DLI GNP USING PCB(PAUT-PCB-NUM)
               SEGMENT (PAUTDTL1)
               INTO (PENDING-AUTH-DETAILS)
           END-EXEC

           MOVE DIBSTAT                          TO IMS-RETURN-CODE
           EVALUATE TRUE
               WHEN STATUS-OK
                  SET AUTHS-NOT-EOF              TO TRUE
               WHEN SEGMENT-NOT-FOUND
               WHEN END-OF-DB
                  SET AUTHS-EOF                  TO TRUE
               WHEN OTHER
                  MOVE 'Y'     TO WS-ERR-FLG

                  STRING
                  ' System error while reading AUTH Details: Code:'
                  IMS-RETURN-CODE
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  MOVE -1       TO ACCTIDL OF COPAU0AI
                  PERFORM SEND-PAULST-SCREEN
           END-EVALUATE

           .
      *****************************************************************
```

</details>
 



 
 
### REPOSITION-AUTHORIZATIONS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:488-521</code></span>
</div>
Repositiona o cursor no banco de dados IMS para recuperar os detalhes de autorizações pendentes usando a chave de autorização armazenada. O parágrafo executa uma operação DLI GNP (Get Next Parent) no segmento PAUTDTL1, tratando diferentes códigos de retorno: sucesso indica registros disponíveis, enquanto "segment not found" ou "end of database" sinalizam fim da lista. Em caso de erro, a rotina define a flag de erro e exibe uma mensagem de diagnóstico na tela de autorização.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           MOVE WS-AUTH-KEY-SAVE          TO PA-AUTHORIZATION-KEY

           EXEC DLI GNP USING PCB(PAUT-PCB-NUM)
               SEGMENT (PAUTDTL1)
               INTO (PENDING-AUTH-DETAILS)
               WHERE (PAUT9CTS = PA-AUTHORIZATION-KEY)
           END-EXEC

           MOVE DIBSTAT                          TO IMS-RETURN-CODE
           EVALUATE TRUE
               WHEN STATUS-OK
                  SET AUTHS-NOT-EOF              TO TRUE
               WHEN SEGMENT-NOT-FOUND
               WHEN END-OF-DB
                  SET AUTHS-EOF                  TO TRUE
               WHEN OTHER
                  MOVE 'Y'     TO WS-ERR-FLG

                  STRING
                  ' System error while repos. AUTH Details: Code:'
                  IMS-RETURN-CODE
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  MOVE -1       TO ACCTIDL OF COPAU0AI
                  PERFORM SEND-PAULST-SCREEN
           END-EVALUATE

           .

      *****************************************************************
```

</details>
 



 
 
### POPULATE-AUTH-LIST
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:522-607</code></span>
</div>
Popula os dados de autorização de transação em uma estrutura de mapa CICS, formatando e transformando informações de autorização (valor aprovado, data, hora, tipo e status) a partir de registros de autorização. O parágrafo processa até cinco autorizações distintas, mapeando cada uma para campos específicos do mapa COPAU0AI e armazenando as chaves de autorização em um array CDEMO-CPVS-AUTH-KEYS, com o status de aprovação determinado pelo código de resposta da autorização.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           MOVE PA-APPROVED-AMT           TO WS-AUTH-AMT

           MOVE PA-AUTH-ORIG-TIME(1:2)    TO WS-AUTH-TIME(1:2)
           MOVE PA-AUTH-ORIG-TIME(3:2)    TO WS-AUTH-TIME(4:2)
           MOVE PA-AUTH-ORIG-TIME(5:2)    TO WS-AUTH-TIME(7:2)

           MOVE PA-AUTH-ORIG-DATE(1:2)    TO WS-CURDATE-YY
           MOVE PA-AUTH-ORIG-DATE(3:2)    TO WS-CURDATE-MM
           MOVE PA-AUTH-ORIG-DATE(5:2)    TO WS-CURDATE-DD
           MOVE WS-CURDATE-MM-DD-YY       TO WS-AUTH-DATE

           IF PA-AUTH-RESP-CODE = '00'
              MOVE 'A'               TO WS-AUTH-APRV-STAT
           ELSE
              MOVE 'D'               TO WS-AUTH-APRV-STAT
           END-IF

           EVALUATE WS-IDX
               WHEN 1
                   MOVE PA-AUTHORIZATION-KEY
                                          TO CDEMO-CPVS-AUTH-KEYS(1)

                   MOVE PA-TRANSACTION-ID TO TRNID01I OF COPAU0AI
                   MOVE WS-AUTH-DATE      TO PDATE01I OF COPAU0AI
                   MOVE WS-AUTH-TIME      TO PTIME01I OF COPAU0AI
                   MOVE PA-AUTH-TYPE      TO PTYPE01I OF COPAU0AI
                   MOVE WS-AUTH-APRV-STAT TO PAPRV01I OF COPAU0AI
                   MOVE PA-MATCH-STATUS   TO PSTAT01I OF COPAU0AI
                   MOVE WS-AUTH-AMT       TO PAMT001I OF COPAU0AI
                   MOVE DFHBMUNP          TO SEL0001A OF COPAU0AI
               WHEN 2
                   MOVE PA-AUTHORIZATION-KEY
                                          TO CDEMO-CPVS-AUTH-KEYS(2)

                   MOVE PA-TRANSACTION-ID TO TRNID02I OF COPAU0AI
                   MOVE WS-AUTH-DATE      TO PDATE02I OF COPAU0AI
                   MOVE WS-AUTH-TIME      TO PTIME02I OF COPAU0AI
                   MOVE PA-AUTH-TYPE      TO PTYPE02I OF COPAU0AI
                   MOVE WS-AUTH-APRV-STAT TO PAPRV02I OF COPAU0AI
                   MOVE PA-MATCH-STATUS   TO PSTAT02I OF COPAU0AI
                   MOVE WS-AUTH-AMT       TO PAMT002I OF COPAU0AI
                   MOVE DFHBMUNP          TO SEL0002A OF COPAU0AI
               WHEN 3
                   MOVE PA-AUTHORIZATION-KEY
                                          TO CDEMO-CPVS-AUTH-KEYS(3)

                   MOVE PA-TRANSACTION-ID TO TRNID03I OF COPAU0AI
                   MOVE WS-AUTH-DATE      TO PDATE03I OF COPAU0AI
                   MOVE WS-AUTH-TIME      TO PTIME03I OF COPAU0AI
                   MOVE PA-AUTH-TYPE      TO PTYPE03I OF COPAU0AI
                   MOVE WS-AUTH-APRV-STAT TO PAPRV03I OF COPAU0AI
                   MOVE PA-MATCH-STATUS   TO PSTAT03I OF COPAU0AI
                   MOVE WS-AUTH-AMT       TO PAMT003I OF COPAU0AI
                   MOVE DFHBMUNP          TO SEL0003A OF COPAU0AI
               WHEN 4
                   MOVE PA-AUTHORIZATION-KEY
                                          TO CDEMO-CPVS-AUTH-KEYS(4)

                   MOVE PA-TRANSACTION-ID TO TRNID04I OF COPAU0AI
                   MOVE WS-AUTH-DATE      TO PDATE04I OF COPAU0AI
                   MOVE WS-AUTH-TIME      TO PTIME04I OF COPAU0AI
                   MOVE PA-AUTH-TYPE      TO PTYPE04I OF COPAU0AI
                   MOVE WS-AUTH-APRV-STAT TO PAPRV04I OF COPAU0AI
                   MOVE PA-MATCH-STATUS   TO PSTAT04I OF COPAU0AI
                   MOVE WS-AUTH-AMT       TO PAMT004I OF COPAU0AI
                   MOVE DFHBMUNP          TO SEL0004A OF COPAU0AI
               WHEN 5
                   MOVE PA-AUTHORIZATION-KEY
                                          TO CDEMO-CPVS-AUTH-KEYS(5)

                   MOVE PA-TRANSACTION-ID TO TRNID05I OF COPAU0AI
                   MOVE WS-AUTH-DATE      TO PDATE05I OF COPAU0AI
                   MOVE WS-AUTH-TIME      TO PTIME05I OF COPAU0AI
                   MOVE PA-AUTH-TYPE      TO PTYPE05I OF COPAU0AI
                   MOVE WS-AUTH-APRV-STAT TO PAPRV05I OF COPAU0AI
                   MOVE PA-MATCH-STATUS   TO PSTAT05I OF COPAU0AI
                   MOVE WS-AUTH-AMT       TO PAMT005I OF COPAU0AI
                   MOVE DFHBMUNP          TO SEL0005A OF COPAU0AI
               WHEN OTHER
                   CONTINUE
           END-EVALUATE.

      *****************************************************************
```

</details>
 



 
 
### INITIALIZE-AUTH-DATA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:608-664</code></span>
</div>
Inicializa os campos de dados de autenticação na tela de transações de cartão de crédito, limpando e preparando cinco linhas de entrada para exibição de informações de transações. O parágrafo itera através de cada linha, definindo o atributo de proteção DFHBMPRO e limpando os campos de ID de transação, data, hora, tipo, aprovação, status e valor para cada uma das cinco posições de transação na MAP COPAU0AI.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           PERFORM VARYING WS-IDX FROM 1 BY 1 UNTIL WS-IDX > 5
             EVALUATE WS-IDX
               WHEN 1
                   MOVE DFHBMPRO TO SEL0001A OF COPAU0AI
                   MOVE SPACES   TO TRNID01I OF COPAU0AI
                   MOVE SPACES   TO PDATE01I OF COPAU0AI
                   MOVE SPACES   TO PTIME01I OF COPAU0AI
                   MOVE SPACES   TO PTYPE01I OF COPAU0AI
                   MOVE SPACES   TO PAPRV01I OF COPAU0AI
                   MOVE SPACES   TO PSTAT01I OF COPAU0AI
                   MOVE SPACES   TO PAMT001I OF COPAU0AI
               WHEN 2
                   MOVE DFHBMPRO TO SEL0002A OF COPAU0AI
                   MOVE SPACES   TO TRNID02I OF COPAU0AI
                   MOVE SPACES   TO PDATE02I OF COPAU0AI
                   MOVE SPACES   TO PTIME02I OF COPAU0AI
                   MOVE SPACES   TO PTYPE02I OF COPAU0AI
                   MOVE SPACES   TO PAPRV02I OF COPAU0AI
                   MOVE SPACES   TO PSTAT02I OF COPAU0AI
                   MOVE SPACES   TO PAMT002I OF COPAU0AI
               WHEN 3
                   MOVE DFHBMPRO TO SEL0003A OF COPAU0AI
                   MOVE SPACES   TO TRNID03I OF COPAU0AI
                   MOVE SPACES   TO PDATE03I OF COPAU0AI
                   MOVE SPACES   TO PTIME03I OF COPAU0AI
                   MOVE SPACES   TO PTYPE03I OF COPAU0AI
                   MOVE SPACES   TO PAPRV03I OF COPAU0AI
                   MOVE SPACES   TO PSTAT03I OF COPAU0AI
                   MOVE SPACES   TO PAMT003I OF COPAU0AI
               WHEN 4
                   MOVE DFHBMPRO TO SEL0004A OF COPAU0AI
                   MOVE SPACES   TO TRNID04I OF COPAU0AI
                   MOVE SPACES   TO PDATE04I OF COPAU0AI
                   MOVE SPACES   TO PTIME04I OF COPAU0AI
                   MOVE SPACES   TO PTYPE04I OF COPAU0AI
                   MOVE SPACES   TO PAPRV04I OF COPAU0AI
                   MOVE SPACES   TO PSTAT04I OF COPAU0AI
                   MOVE SPACES   TO PAMT004I OF COPAU0AI
               WHEN 5
                   MOVE DFHBMPRO TO SEL0005A OF COPAU0AI
                   MOVE SPACES   TO TRNID05I OF COPAU0AI
                   MOVE SPACES   TO PDATE05I OF COPAU0AI
                   MOVE SPACES   TO PTIME05I OF COPAU0AI
                   MOVE SPACES   TO PTYPE05I OF COPAU0AI
                   MOVE SPACES   TO PAPRV05I OF COPAU0AI
                   MOVE SPACES   TO PSTAT05I OF COPAU0AI
                   MOVE SPACES   TO PAMT005I OF COPAU0AI
               WHEN OTHER
                   CONTINUE
             END-EVALUATE
           END-PERFORM
           .

      *****************************************************************
```

</details>
 



 
 
### RETURN-TO-PREV-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:665-680</code></span>
</div>
Realiza a transferência de controle para o programa anterior na sequência de navegação da aplicação. Se nenhum programa de destino foi especificado, retorna para a tela de login (COSGN00C). Antes da transferência, atualiza as informações de contexto da aplicação, incluindo o ID da transação CICS atual e o programa de origem, e utiliza XCTL para passar o controle com a área de comunicação compartilhada (COMMAREA) preservando o estado da sessão.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           IF CDEMO-TO-PROGRAM = LOW-VALUES OR SPACES
               MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM
           END-IF
           MOVE WS-CICS-TRANID  TO CDEMO-FROM-TRANID
           MOVE WS-PGM-AUTH-SMRY TO CDEMO-FROM-PROGRAM
           MOVE ZEROS           TO CDEMO-PGM-CONTEXT
           EXEC CICS
               XCTL PROGRAM(CDEMO-TO-PROGRAM)
               COMMAREA(CARDDEMO-COMMAREA)
           END-EXEC.


      *****************************************************************
```

</details>
 



 
 
### SEND-PAULST-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:681-711</code></span>
</div>
Realiza o envio da tela de gerenciamento de cartões (COPAU0A) para o terminal do usuário, gerenciando o sincronismo com IMS quando necessário e controlando a limpeza da tela através da opção de apagamento. Popula as informações de cabeçalho e exibe mensagens de status ou erro na interface CICS.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           IF IMS-PSB-SCHD
              SET IMS-PSB-NOT-SCHD      TO TRUE
              EXEC CICS SYNCPOINT
              END-EXEC
           END-IF

           PERFORM POPULATE-HEADER-INFO

           MOVE WS-MESSAGE TO ERRMSGO OF COPAU0AO

           IF SEND-ERASE-YES
               EXEC CICS SEND
                         MAP('COPAU0A')
                         MAPSET('COPAU00')
                         FROM(COPAU0AO)
                         ERASE
                         CURSOR
               END-EXEC
           ELSE
               EXEC CICS SEND
                         MAP('COPAU0A')
                         MAPSET('COPAU00')
                         FROM(COPAU0AO)
                         CURSOR
               END-EXEC
           END-IF.

      *****************************************************************
```

</details>
 



 
 
### RECEIVE-PAULST-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:712-725</code></span>
</div>
Recebe dados da tela de gerenciamento de Paulo (COPAU0A) através do CICS, armazenando as informações de entrada no buffer COPAU0AI e capturando códigos de resposta e razão para tratamento de erros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           EXEC CICS RECEIVE
                     MAP('COPAU0A')
                     MAPSET('COPAU00')
                     INTO(COPAU0AI)
                     RESP(WS-RESP-CD)
                     RESP2(WS-REAS-CD)
           END-EXEC
           .


      *****************************************************************
```

</details>
 



 
 
### POPULATE-HEADER-INFO
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:726-749</code></span>
</div>
Parágrafo responsável por popular os campos de cabeçalho da tela com informações do sistema. Extrai a data e hora atual do sistema, formata-as nos padrões MM/DD/YY e HH:MM:SS, e transfere os dados para os campos de saída da MAP (COPAU0AO), incluindo títulos, nome da transação CICS, nome do programa e autenticação do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA

           MOVE CCDA-TITLE01           TO TITLE01O OF COPAU0AO
           MOVE CCDA-TITLE02           TO TITLE02O OF COPAU0AO
           MOVE WS-CICS-TRANID         TO TRNNAMEO OF COPAU0AO
           MOVE WS-PGM-AUTH-SMRY       TO PGMNAMEO OF COPAU0AO

           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY

           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF COPAU0AO

           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS

           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF COPAU0AO
           .

      *****************************************************************
```

</details>
 



 
 
### GATHER-ACCOUNT-DETAILS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:750-811</code></span>
</div>
Parágrafo responsável por consolidar e formatar os dados detalhados de uma conta de cartão de crédito para apresentação na interface. Executa consultas sequenciais para obter referência cruzada do cartão, dados da conta e informações do cliente, depois formata e move os dados para campos de saída, incluindo nome completo do cliente, endereço, telefone, limites de crédito e resumo de autorizações (contagem e valores de transações aprovadas e recusadas). Caso o resumo de autorizações não seja encontrado, inicializa os campos de saída com zeros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           PERFORM GETCARDXREF-BYACCT
           PERFORM GETACCTDATA-BYACCT
           PERFORM GETCUSTDATA-BYCUST

           MOVE CUST-ID                TO CUSTIDO
           STRING CUST-FIRST-NAME DELIMITED BY SPACES
                  ' ' DELIMITED BY SIZE
                  CUST-MIDDLE-NAME(1:1) DELIMITED BY SIZE
                  ' ' DELIMITED BY SIZE
                  CUST-LAST-NAME DELIMITED BY SPACES
                  INTO CNAMEO
           END-STRING

           STRING CUST-ADDR-LINE-1 DELIMITED BY '  '
                  ',' DELIMITED BY SIZE
                  CUST-ADDR-LINE-2 DELIMITED BY '  '
                  INTO ADDR001O
           END-STRING
           STRING CUST-ADDR-LINE-3 DELIMITED BY '  '
                  ',' DELIMITED BY SIZE
                  CUST-ADDR-STATE-CD DELIMITED BY SIZE
                  ',' DELIMITED BY SIZE
                  CUST-ADDR-ZIP(1:5) DELIMITED BY SIZE
                  INTO ADDR002O
           END-STRING

           MOVE CUST-PHONE-NUM-1       TO PHONE1O
           MOVE ACCT-CREDIT-LIMIT      TO WS-DISPLAY-AMT12
           MOVE WS-DISPLAY-AMT12       TO CREDLIMO
           MOVE ACCT-CASH-CREDIT-LIMIT TO WS-DISPLAY-AMT9
           MOVE WS-DISPLAY-AMT9        TO CASHLIMO

           PERFORM GET-AUTH-SUMMARY

           IF FOUND-PAUT-SMRY-SEG
              MOVE PA-APPROVED-AUTH-CNT   TO WS-DISPLAY-COUNT
              MOVE WS-DISPLAY-COUNT       TO APPRCNTO
              MOVE PA-DECLINED-AUTH-CNT   TO WS-DISPLAY-COUNT
              MOVE WS-DISPLAY-COUNT       TO DECLCNTO
              MOVE PA-CREDIT-BALANCE      TO WS-DISPLAY-AMT12
              MOVE WS-DISPLAY-AMT12       TO CREDBALO
              MOVE PA-CASH-BALANCE        TO WS-DISPLAY-AMT9
              MOVE WS-DISPLAY-AMT9        TO CASHBALO
              MOVE PA-APPROVED-AUTH-AMT   TO WS-DISPLAY-AMT9
              MOVE WS-DISPLAY-AMT9        TO APPRAMTO
              MOVE PA-DECLINED-AUTH-AMT   TO WS-DISPLAY-AMT9
              MOVE WS-DISPLAY-AMT9        TO DECLAMTO
           ELSE
              MOVE ZERO                   TO APPRCNTO
                                             DECLCNTO
                                             CREDBALO
                                             CASHBALO
                                             APPRAMTO
                                             DECLAMTO
           END-IF
           .


      *****************************************************************
```

</details>
 



 
 
### GETCARDXREF-BYACCT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:812-864</code></span>
</div>
Realiza a leitura do arquivo de referência cruzada de cartões (CARD XREF) utilizando o índice alternativo ACCTID para recuperar informações do cliente e número do cartão associados a uma conta específica. O parágrafo trata três cenários: sucesso na leitura (retornando os dados), registro não encontrado e erros de sistema, exibindo mensagens apropriadas na tela em caso de falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

      *    Read the Card file. Access via alternate index ACCTID
      *
           MOVE WS-ACCT-ID          TO WS-CARD-RID-ACCT-ID-X
           EXEC CICS READ
                DATASET   (WS-CARDXREFNAME-ACCT-PATH)
                RIDFLD    (WS-CARD-RID-ACCT-ID-X)
                KEYLENGTH (LENGTH OF WS-CARD-RID-ACCT-ID-X)
                INTO      (CARD-XREF-RECORD)
                LENGTH    (LENGTH OF CARD-XREF-RECORD)
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                  MOVE XREF-CUST-ID               TO CDEMO-CUST-ID
                  MOVE XREF-CARD-NUM              TO CDEMO-CARD-NUM
               WHEN DFHRESP(NOTFND)
                  MOVE WS-RESP-CD        TO WS-RESP-CD-DIS
                  MOVE WS-REAS-CD        TO WS-REAS-CD-DIS

                  STRING
                  'Account:'
                   WS-ACCT-ID
                  ' not found in XREF file. Resp:' WS-RESP-CD-DIS
                  ' Reas:' WS-REAS-CD-DIS
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  MOVE -1       TO ACCTIDL OF COPAU0AI
                  PERFORM SEND-PAULST-SCREEN
               WHEN OTHER
                  MOVE 'Y'     TO WS-ERR-FLG
                  MOVE WS-RESP-CD        TO WS-RESP-CD-DIS
                  MOVE WS-REAS-CD        TO WS-REAS-CD-DIS

                  STRING
                  'Account:'
                   WS-CARD-RID-ACCT-ID-X
                  ' System error while reading XREF file. Resp:'
                  WS-RESP-CD-DIS ' Reas:' WS-REAS-CD-DIS
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  MOVE -1       TO ACCTIDL OF COPAU0AI
                  PERFORM SEND-PAULST-SCREEN
           END-EVALUATE
           .

      *****************************************************************
```

</details>
 



 
 
### GETACCTDATA-BYACCT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:865-914</code></span>
</div>
Realiza a leitura de dados de conta no arquivo ACCT através de CICS, utilizando o ID da conta como chave de acesso. Trata três cenários de resposta: sucesso na leitura, conta não encontrada e erros de sistema, exibindo mensagens apropriadas na tela quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           MOVE XREF-ACCT-ID            TO WS-CARD-RID-ACCT-ID
           EXEC CICS READ
                DATASET   (WS-ACCTFILENAME)
                RIDFLD    (WS-CARD-RID-ACCT-ID-X)
                KEYLENGTH (LENGTH OF WS-CARD-RID-ACCT-ID-X)
                INTO      (ACCOUNT-RECORD)
                LENGTH    (LENGTH OF ACCOUNT-RECORD)
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                  continue
               WHEN DFHRESP(NOTFND)
                  MOVE WS-RESP-CD        TO WS-RESP-CD-DIS
                  MOVE WS-REAS-CD        TO WS-REAS-CD-DIS

                  STRING
                  'Account:'
                   WS-CARD-RID-ACCT-ID-X
                  ' not found in ACCT file. Resp:' WS-RESP-CD-DIS
                  ' Reas:' WS-REAS-CD-DIS
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  MOVE -1       TO ACCTIDL OF COPAU0AI
                  PERFORM SEND-PAULST-SCREEN
               WHEN OTHER
                  MOVE 'Y'     TO WS-ERR-FLG
                  MOVE WS-RESP-CD        TO WS-RESP-CD-DIS
                  MOVE WS-REAS-CD        TO WS-REAS-CD-DIS

                  STRING
                  'Account:'
                   WS-CARD-RID-ACCT-ID-X
                  ' System error while reading ACCT file. Resp:'
                  WS-RESP-CD-DIS ' Reas:' WS-REAS-CD-DIS
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  MOVE -1       TO ACCTIDL OF COPAU0AI
                  PERFORM SEND-PAULST-SCREEN
           END-EVALUATE
           .

      *****************************************************************
```

</details>
 



 
 
### GETCUSTDATA-BYCUST
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:915-965</code></span>
</div>
Realiza a leitura de dados do cliente a partir do arquivo CUST utilizando CICS, buscando o registro pelo identificador do cliente. Trata três cenários: sucesso na leitura, cliente não encontrado e erros de sistema, construindo mensagens de erro apropriadas e exibindo a tela de status quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           MOVE XREF-CUST-ID              TO WS-CARD-RID-CUST-ID

           EXEC CICS READ
                DATASET   (WS-CUSTFILENAME)
                RIDFLD    (WS-CARD-RID-CUST-ID-X)
                KEYLENGTH (LENGTH OF WS-CARD-RID-CUST-ID-X)
                INTO      (CUSTOMER-RECORD)
                LENGTH    (LENGTH OF CUSTOMER-RECORD)
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                  CONTINUE
               WHEN DFHRESP(NOTFND)
                  MOVE WS-RESP-CD        TO WS-RESP-CD-DIS
                  MOVE WS-REAS-CD        TO WS-REAS-CD-DIS

                  STRING
                  'Customer:'
                   WS-CARD-RID-CUST-ID-X
                  ' not found in CUST file. Resp:' WS-RESP-CD-DIS
                  ' Reas:' WS-REAS-CD-DIS
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  MOVE -1       TO ACCTIDL OF COPAU0AI
                  PERFORM SEND-PAULST-SCREEN
               WHEN OTHER
                  MOVE 'Y'     TO WS-ERR-FLG
                  MOVE WS-RESP-CD        TO WS-RESP-CD-DIS
                  MOVE WS-REAS-CD        TO WS-REAS-CD-DIS

                  STRING
                  'Customer:'
                   WS-CARD-RID-CUST-ID-X
                  ' System error while reading CUST file. Resp:'
                  WS-RESP-CD-DIS ' Reas:' WS-REAS-CD-DIS
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  MOVE -1       TO ACCTIDL OF COPAU0AI
                  PERFORM SEND-PAULST-SCREEN
           END-EVALUATE
           .

      *****************************************************************
```

</details>
 



 
 
### GET-AUTH-SUMMARY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:966-1000</code></span>
</div>
Recupera o resumo de autorizações pendentes de um cliente específico através de uma chamada DLI (Data Language Interface) ao segmento PAUTSUM0 do banco de dados IMS. O parágrafo trata os possíveis retornos da operação: sucesso na localização do segmento, segmento não encontrado ou erro de sistema, exibindo mensagens de erro apropriadas quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************

           PERFORM SCHEDULE-PSB

           MOVE CDEMO-ACCT-ID                   TO PA-ACCT-ID
      *    MOVE XREF-ACCT-ID                    TO PA-ACCT-ID
           EXEC DLI GU USING PCB(PAUT-PCB-NUM)
               SEGMENT (PAUTSUM0)
               INTO (PENDING-AUTH-SUMMARY)
               WHERE (ACCNTID = PA-ACCT-ID)
           END-EXEC

           MOVE DIBSTAT                          TO IMS-RETURN-CODE
           EVALUATE TRUE
               WHEN STATUS-OK
                  SET FOUND-PAUT-SMRY-SEG        TO TRUE
               WHEN SEGMENT-NOT-FOUND
                  SET NFOUND-PAUT-SMRY-SEG       TO TRUE
               WHEN OTHER
                  MOVE 'Y'     TO WS-ERR-FLG

                  STRING
                  ' System error while reading AUTH Summary: Code:'
                  IMS-RETURN-CODE
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  MOVE -1       TO ACCTIDL OF COPAU0AI
                  PERFORM SEND-PAULST-SCREEN
           END-EVALUATE
           .
      *****************************************************************
      * SCHEDULE PSB                                                  *
      *****************************************************************
```

</details>
 



 
 
### SCHEDULE-PSB
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS0C.cbl:1001-1031</code></span>
</div>
Realiza o agendamento (scheduling) de um PSB (Program Specification Block) no IMS, com tratamento de re-agendamento quando necessário. O parágrafo executa o comando DLI SCHD para ativar o PSB, captura o código de status da operação e, caso o PSB já tenha sido agendado anteriormente, executa um TERM antes de reagendar. Se o agendamento for bem-sucedido, define a flag de PSB agendado como verdadeira; caso contrário, registra a mensagem de erro e envia a tela de status para o usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC DLI SCHD
                PSB((PSB-NAME))
                NODHABEND
           END-EXEC
           MOVE DIBSTAT        TO IMS-RETURN-CODE
           IF PSB-SCHEDULED-MORE-THAN-ONCE
              EXEC DLI TERM
              END-EXEC

              EXEC DLI SCHD
                   PSB((PSB-NAME))
                   NODHABEND
              END-EXEC
              MOVE DIBSTAT     TO IMS-RETURN-CODE
           END-IF
           IF STATUS-OK
              SET IMS-PSB-SCHD           TO TRUE
           ELSE
              MOVE 'Y'     TO WS-ERR-FLG

              STRING
                  ' System error while scheduling PSB: Code:'
              IMS-RETURN-CODE
              DELIMITED BY SIZE
              INTO WS-MESSAGE
              END-STRING
              MOVE -1       TO ACCTIDL OF COPAU0AI
              PERFORM SEND-PAULST-SCREEN
           END-IF
           .
```

</details>
 
 
 
 
 
 

 