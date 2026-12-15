# COTRTUPC
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1-1702</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa de negócio responsável por aceitar e processar atualizações de tipos de transação no sistema de gerenciamento de cartões de crédito. Implementa a lógica de validação de entrada, manipulação de dados e interação com a interface CICS/BMS para operações de manutenção (criar, atualizar e deletar) de registros de tipos de transação. O programa gerencia flags de controle, mensagens de feedback ao usuário e coordena a comunicação com programas relacionados de administração e listagem de transações.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CSUSR01Y" class="badge">CSUSR01Y</a>

  <a href="/COPYBOOK/COADM01" class="badge">COADM01</a>

  <a href="/COPYBOOK/CSUTLDWY" class="badge">CSUTLDWY</a>

  <a href="/COPYBOOK/CVCRD01Y" class="badge">CVCRD01Y</a>

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/COPYBOOK/COTRTUP" class="badge">COTRTUP</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/COPYBOOK/CSSTRPFY" class="badge">CSSTRPFY</a>

  <a href="/COPYBOOK/CSSETATY" class="badge">CSSETATY</a>

  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/COPYBOOK/CSMSG02Y" class="badge">CSMSG02Y</a>

  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/PROGRAM/COTRTLIC" class="badge">COTRTLIC</a>

  <a href="/COPYBOOK/COTRTLI" class="badge">COTRTLI</a>
 
</div>
 



## Divisão





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:29-29</code></span>
</div>
Seção responsável pela declaração e configuração de arquivos e dispositivos de entrada e saída utilizados pelo programa. Define as associações entre arquivos lógicos COBOL e recursos físicos do sistema, estabelecendo os parâmetros necessários para operações de leitura e escrita de dados durante a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
```

</details>
 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:32-334</code></span>
</div>
A seção de armazenamento de trabalho que define todas as variáveis locais necessárias para o programa de manutenção de tipos de transação (COTRTUPC). Contém variáveis de processamento CICS (códigos de resposta e razão, ID de transação), estruturas para validação de entrada (edições genéricas e específicas do programa), flags de controle de fluxo (dados alterados, entrada válida, teclas de função), variáveis de saída formatadas (datas, moedas), mensagens informativas e de erro contextualizadas, constantes literais para identificação de programas e mapas relacionados, e inclusões de copybooks para estruturas SQL (tabelas TRTYP e TRCAT), layouts de tela, dados do usuário autenticado e área de comunicação da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WORKING-STORAGE SECTION.                                         
 01  WS-MISC-STORAGE.                                             
******************************************************************
* General CICS related                                            
******************************************************************
   05 WS-CICS-PROCESSNG-VARS.                                     
      07 WS-RESP-CD                          PIC S9(09)
                                             VALUE ZEROS.         
      07 WS-REAS-CD                          PIC S9(09)
                                             VALUE ZEROS.         
      07 WS-TRANID                           PIC X(4)             
                                             VALUE SPACES.        
      07 WS-UCTRANS                          PIC X(4)             
                                             VALUE SPACES.        
******************************************************************
*      Input edits                                                
******************************************************************
*  Generic Input Edits                                            
   05  WS-GENERIC-EDITS.                                          
     10 WS-EDIT-VARIABLE-NAME                PIC X(25).           
                                                                  
     10 WS-EDIT-ALPHANUM-ONLY                PIC X(256).          
     10 WS-EDIT-ALPHANUM-LENGTH              PIC S9(4) COMP-3.    
                                                                  
     10 WS-EDIT-ALPHANUM-ONLY-FLAGS          PIC X(1).            
        88  FLG-ALPHNANUM-ISVALID            VALUE LOW-VALUES.    
        88  FLG-ALPHNANUM-NOT-OK             VALUE '0'.           
        88  FLG-ALPHNANUM-BLANK              VALUE 'B'.           
                                                                  
                                                                  
******************************************************************
*    Work variables                                               
******************************************************************
    05 WS-MISC-VARS.                                              
      10 WS-DISP-SQLCODE                    PIC ----9.            
      10 WS-STRING-MID                      PIC 9(3) VALUE 0.     
      10 WS-STRING-LEN                      PIC 9(3) VALUE 0.     
      10 WS-STRING-OUT                      PIC X(40).            
                                                                  
******************************************************************
*    Generic date edit variables
******************************************************************
     COPY 'CSUTLDWY'.                                             
******************************************************************
   05  WS-DATACHANGED-FLAG                   PIC X(1).            
     88  NO-CHANGES-FOUND                    VALUE '0'.           
     88  CHANGE-HAS-OCCURRED                 VALUE '1'.           
   05  WS-INPUT-FLAG                         PIC X(1).            
     88  INPUT-OK                            VALUE '0'.           
     88  INPUT-ERROR                         VALUE '1'.           
     88  INPUT-PENDING                       VALUE LOW-VALUES.    
   05  WS-RETURN-FLAG                        PIC X(1).            
     88  WS-RETURN-FLAG-OFF                  VALUE LOW-VALUES.    
     88  WS-RETURN-FLAG-ON                   VALUE '1'.           
   05  WS-PFK-FLAG                           PIC X(1).            
     88  PFK-VALID                           VALUE '0'.           
     88  PFK-INVALID                         VALUE '1'.           
                                                                  
*  Program specific edits                                         
*                                                                 
   05  WS-EDIT-TTYP-FLAG                     PIC X(1).            
     88  FLG-TRANFILTER-ISVALID              VALUE LOW-VALUES.    
     88  FLG-TRANFILTER-NOT-OK               VALUE '0'.           
     88  FLG-TRANFILTER-BLANK                VALUE 'B'.           
                                                                  
   05 WS-NON-KEY-FLAGS.                                           
     10  WS-EDIT-DESC-FLAGS                  PIC X(1).            
         88  FLG-DESCRIPTION-ISVALID          VALUE LOW-VALUES.   
         88  FLG-DESCRIPTION-NOT-OK           VALUE '0'.          
         88  FLG-DESCRIPTION-BLANK            VALUE 'B'.          
******************************************************************
* Output edits                                                    
******************************************************************
   05 CICS-OUTPUT-EDIT-VARS.                                      
     10  WS-EDIT-DATE-X                      PIC X(10).           
     10  FILLER REDEFINES WS-EDIT-DATE-X.                         
         20 WS-EDIT-DATE-X-YEAR              PIC X(4).            
         20 FILLER                           PIC X(1).            
         20 WS-EDIT-DATE-MONTH               PIC X(2).            
         20 FILLER                           PIC X(1).            
         20 WS-EDIT-DATE-DAY                 PIC X(2).            
     10  WS-EDIT-DATE-X REDEFINES                                 
         WS-EDIT-DATE-X                      PIC 9(10).           
     10  WS-EDIT-CURRENCY-9-2                PIC X(15).           
     10  WS-EDIT-CURRENCY-9-2-F              PIC +ZZZ,ZZZ,ZZZ.99. 
     10  WS-EDIT-NUMERIC-2                   PIC 9(02).           
     10  WS-EDIT-ALPHANUMERIC-2              PIC X(02).           
                                                                  
******************************************************************
*      File and data Handling                                     
******************************************************************
   05  WS-TABLE-READ-FLAGS.                                       
     10 WS-TRANTYPE-MASTER-READ-FLAG         PIC X(1).            
        88 FOUND-TRANTYPE-IN-TABLE          VALUE '1'.            
*  Alpha variables for editing numerics                           
*                                                                 
    05 TTYP-UPDATE-RECORD.                                        
***************************************************************** 
*    Data-structure for  TRANSACTION TYPE (RECLN 60)              
***************************************************************** 
         15  TTUP-UPDATE-TTYP-TYPE               PIC X(02).       
         15  TTUP-UPDATE-TTYP-TYPE-DESC          PIC X(50).       
         15  FILLER                              PIC X(08).       
                                                                  
                                                                  
******************************************************************
*      Output Message Construction                                
******************************************************************
   05  WS-INFO-MSG                           PIC X(40).           
     88  WS-NO-INFO-MESSAGE
                                            SPACES LOW-VALUES.    
     88  FOUND-TRANTYPE-DATA
         'Selected transaction type shown above'.                 
     88  PROMPT-FOR-SEARCH-KEYS
         'Enter transaction type to be maintained'.               
     88  PROMPT-CREATE-NEW-RECORD
         'Press F05 to add. F12 to cancel'.                       
     88  PROMPT-DELETE-CONFIRM
         'Delete this record ? Press F4 to confirm'.              
     88  CONFIRM-DELETE-SUCCESS
         'Delete successful.'.                                    
     88  PROMPT-FOR-CHANGES
         'Update transaction type details shown.'.                
     88  PROMPT-FOR-NEWDATA
         'Enter new transaction type details.'.                   
                                                                  
     88  PROMPT-FOR-CONFIRMATION
         'Changes validated.Press F5 to save'.                    
     88  CONFIRM-UPDATE-SUCCESS
         'Changes committed to database'.                         
     88  INFORM-FAILURE
         'Changes unsuccessful'.                                  
                                                                  
   05  WS-RETURN-MSG                         PIC X(75).           
     88  WS-RETURN-MSG-OFF                   VALUE SPACES.        
     88  WS-EXIT-MESSAGE
         'PF03 pressed.Exiting              '.                    
     88  WS-INVALID-KEY
         'Invalid Key pressed. '.                                 
     88  WS-NAME-MUST-BE-ALPHA
         'Name can only contain alphabets and spaces'.            
     88  WS-RECORD-NOT-FOUND
         'No record found for this key in database' .             
     88  NO-SEARCH-CRITERIA-RECEIVED
         'No input received'.                                     
     88  NO-CHANGES-DETECTED
         'No change detected with respect to values fetched.'.    
     88  COULD-NOT-LOCK-REC-FOR-UPDATE
         'Could not lock record for update'.                      
     88  DATA-WAS-CHANGED-BEFORE-UPDATE
         'Record changed by some one else. Please review'.        
     88  WS-UPDATE-WAS-CANCELLED
         'Update was cancelled'.                                  
     88  TABLE-UPDATE-FAILED
         'Update of record failed'.                               
     88  RECORD-DELETE-FAILED
         'Delete of record failed'.                               
     88  WS-DELETE-WAS-CANCELLED
         'Delete was cancelled'.                                  
     88  WS-INVALID-KEY-PRESSED
         'Invalid key pressed'.                                   
     88  CODING-TO-BE-DONE
         'Looks Good.... so far'.                                 
******************************************************************
*      Literals and Constants                                     
******************************************************************
 01 WS-LITERALS.                                                  
    05 LIT-THISPGM                           PIC X(8)             
                                             VALUE 'COTRTUPC'.    
    05 LIT-THISTRANID                        PIC X(4)             
                                             VALUE 'CTTU'.        
    05 LIT-THISMAPSET                        PIC X(8)             
                                             VALUE 'COTRTUP '.    
    05 LIT-THISMAP                           PIC X(7)             
                                             VALUE 'CTRTUPA'.     
    05 LIT-ADMINPGM                           PIC X(8)            
                                             VALUE 'COADM01C'.    
    05 LIT-ADMINTRANID                        PIC X(4)            
                                             VALUE 'CA00'.        
    05 LIT-ADMINMAPSET                        PIC X(7)            
                                             VALUE 'COADM01'.     
    05 LIT-ADMINMAP                           PIC X(7)            
                                             VALUE 'COADM1A'.     
    05 LIT-LISTTPGM                           PIC X(8)            
                                             VALUE 'COTRTLIC'.    
    05 LIT-LISTTTRANID                        PIC X(4)            
                                             VALUE 'CTLI'.        
    05 LIT-LISTTMAPSET                        PIC X(7)            
                                             VALUE 'COTRTLI'.     
    05 LIT-LISTTMAP                           PIC X(7)            
                                             VALUE 'CTRTLIA'.     
                                                                  
                                                                  
******************************************************************
* Literals for use in INSPECT statements                          
******************************************************************
    05 LIT-ALL-ALPHANUM-FROM-X.                                   
       10 LIT-ALL-ALPHA-FROM-X.                                   
          15 LIT-UPPER                       PIC X(26)            
                           VALUE 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.    
          15 LIT-LOWER                       PIC X(26)            
                           VALUE 'abcdefghijklmnopqrstuvwxyz'.    
       10 LIT-NUMBERS                        PIC X(10)            
                           VALUE '0123456789'.                    
******************************************************************
*Other common working storage Variables                           
******************************************************************
 COPY CVCRD01Y.                                                   
******************************************************************
*Lookups                                                          
******************************************************************
                                                                  
******************************************************************
* Variables for use in INSPECT statements                         
******************************************************************
 01  LIT-ALL-ALPHA-FROM     PIC X(52) VALUE SPACES.               
 01  LIT-ALL-ALPHANUM-FROM  PIC X(62) VALUE SPACES.               
 01  LIT-ALL-NUM-FROM       PIC X(10) VALUE SPACES.               
 77  LIT-ALPHA-SPACES-TO    PIC X(52) VALUE SPACES.               
 77  LIT-ALPHANUM-SPACES-TO PIC X(62) VALUE SPACES.               
 77  LIT-NUM-SPACES-TO      PIC X(10) VALUE SPACES.               
                                                                  
*IBM SUPPLIED COPYBOOKS                                           
 COPY DFHBMSCA.                                                   
 COPY DFHAID.                                                     
                                                                  
*COMMON COPYBOOKS                                                 
*Screen Titles                                                    
 COPY COTTL01Y.                                                   
                                                                  
*Transaction Type Update Screen Layout                            
 COPY COTRTUP.                                                    
                                                                  
*Current Date                                                     
 COPY CSDAT01Y.                                                   
                                                                  
*Common Messages                                                  
 COPY CSMSG01Y.                                                   
                                                                  
*Abend Variables                                                  
 COPY CSMSG02Y.                                                   
                                                                  
*Signed on user data                                              
 COPY CSUSR01Y.                                                   
                                                                  
******************************************************************
* Relational Database stuff                                       
******************************************************************
      EXEC SQL                                                    
          INCLUDE
      END-EXEC                                                    
                                                                  
      EXEC SQL INCLUDE DCLTRTYP END-EXEC                          
                                                                  
      EXEC SQL INCLUDE DCLTRCAT END-EXEC                          
                                                                  
******************************************************************
*Application Commmarea Copybook                                   
 COPY COCOM01Y.                                                   
                                                                  
 01 WS-THIS-PROGCOMMAREA.                                         
    05 TTUP-UPDATE-SCREEN-DATA.                                   
       10 TTUP-CHANGE-ACTION                     PIC X(1)         
                                                 VALUE LOW-VALUES.
          88 TTUP-DETAILS-NOT-FETCHED
                                                 LOW-VALUES,      
                                                 SPACES.          
          88 TTUP-INVALID-SEARCH-KEYS            VALUE 'K'.       
          88 TTUP-DETAILS-NOT-FOUND              VALUE 'X'.       
          88 TTUP-SHOW-DETAILS                   VALUE 'S'.       
*                                                                 
          88 TTUP-CREATE-NEW-RECORD              VALUE 'R'.       
          88 TTUP-REVIEW-NEW-RECORD              VALUE 'V'.       
          88 TTUP-DELETE-IN-PROGRESS             VALUES '9'       
                                                      , '8', '7'  
                                                      , '6'.      
          88 TTUP-CONFIRM-DELETE                 VALUE '9'.       
          88 TTUP-START-DELETE                   VALUE '8'.       
          88 TTUP-DELETE-DONE                    VALUE '7'.       
          88 TTUP-DELETE-FAILED                  VALUE '6'.       
***                                                               
          88 TTUP-CHANGES-MADE                   VALUES 'E', 'N'  
                                                      , 'L'       
                                                      , 'F'.      
          88 TTUP-CHANGES-NOT-OK                 VALUE 'E'.       
          88 TTUP-CHANGES-OK-NOT-CONFIRMED       VALUE 'N'.       
                                                                  
***                                                               
          88 TTUP-CHANGES-FAILED                 VALUES 'L', 'F'. 
          88 TTUP-CHANGES-OKAYED-LOCK-ERROR      VALUE 'L'.       
          88 TTUP-CHANGES-OKAYED-BUT-FAILED      VALUE 'F'.       
                                                                  
          88 TTUP-CHANGES-OKAYED-AND-DONE        VALUE 'C'.       
          88 TTUP-CHANGES-BACKED-OUT             VALUE 'B'.       
    05 TTUP-OLD-DETAILS.                                          
       10 TTUP-OLD-TTYP-DATA.                                     
          15  TTUP-OLD-TTYP-TYPE                 PIC X(02).       
          15  TTUP-OLD-TTYP-TYPE-DESC            PIC X(50).       
    05 TTUP-NEW-DETAILS.                                          
       10 TTUP-NEW-TTYP-DATA.                                     
          15  TTUP-NEW-TTYP-TYPE                 PIC X(02).       
          15  TTUP-NEW-TTYP-TYPE-DESC            PIC X(50).       
 01  WS-COMMAREA                                 PIC X(2000).
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:334-340</code></span>
</div>
A seção de ligação que define a área de comunicação (DFHCOMMAREA) utilizada para passar dados entre programas CICS. Funciona como interface de entrada e saída, permitindo que o programa receba parâmetros de programas chamadores e retorne resultados através de um buffer de tamanho variável, controlado pelo comprimento efetivo da área de comunicação (EIBCALEN).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
     
                                                                  
                                                                  
 LINKAGE SECTION.                                                 
 01  DFHCOMMAREA.                                                 
   05  FILLER                                PIC X(1)             
       OCCURS 1 TO 32767 TIMES DEPENDING ON EIBCALEN.
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 0000-MAIN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:345-558</code></span>
</div>
Parágrafo principal do programa que orquestra o fluxo de controle da aplicação de gerenciamento de cartões de crédito. Inicializa áreas de trabalho, processa teclas de função (PF keys) pressionadas pelo usuário e direciona o fluxo para diferentes operações como busca de registros, criação, modificação, exclusão e navegação entre programas. Implementa lógica de validação de entrada, tratamento de estados da aplicação e sincronização de pontos de controle CICS, garantindo que as transições entre telas e operações ocorram de forma consistente e controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS HANDLE
               LABEL(ABEND-ROUTINE)                               
     END-EXEC                                                     
                                                                  
     INITIALIZE CC-WORK-AREA                                      
                WS-MISC-STORAGE                                   
                WS-COMMAREA                                       
***************************************************************** 
* Store our context                                               
***************************************************************** 
     MOVE LIT-THISTRANID       TO WS-TRANID                       
***************************************************************** 
* Ensure error message is cleared                               * 
***************************************************************** 
     SET WS-RETURN-MSG-OFF  TO
***************************************************************** 
* Store passed data if  any                *                      
***************************************************************** 
     IF EIBCALEN IS EQUAL TO 0                                    
         OR (CDEMO-FROM-PROGRAM = LIT-ADMINPGM                    
         AND NOT CDEMO-PGM-REENTER)                               
         OR (CDEMO-FROM-PROGRAM = LIT-LISTTPGM                    
         AND NOT CDEMO-PGM-REENTER)                               
        INITIALIZE CARDDEMO-COMMAREA                              
                   WS-THIS-PROGCOMMAREA                           
        SET CDEMO-PGM-ENTER TO
        SET TTUP-DETAILS-NOT-FETCHED TO

        MOVE DFHCOMMAREA (1:LENGTH OF CARDDEMO-COMMAREA)  TO      
                          CARDDEMO-COMMAREA                       
        MOVE DFHCOMMAREA(LENGTH OF CARDDEMO-COMMAREA + 1:         
                         LENGTH OF WS-THIS-PROGCOMMAREA ) TO      
                          WS-THIS-PROGCOMMAREA                    
     END-IF                                                       
***************************************************************** 
* Store the Mapped PF Key                                         
* Remap PFkeys as needed.                                         
***************************************************************** 
     PERFORM YYYY-STORE-PFKEY                                     
        THRU YYYY-STORE-PFKEY-EXIT                                
                                                                  
***************************************************************** 
* Check the AID to see if its valid at this point               * 
* Change the key to some valid value if possible                  
* F3 - Exit                                                       
* Enter show screen again                                         
* F4 - Delete                                                     
* F5 - Save                                                       
* F12 - Cancel                                                    
***************************************************************** 
     SET PFK-INVALID TO
                                                                  
     PERFORM 0001-CHECK-PFKEYS                                    
        THRU 0001-CHECK-PFKEYS-EXIT                               
***************************************************************** 
*       Simulate initial entry if the following flags are set     
***************************************************************** 
     EVALUATE
        WHEN CCARD-AID-PFK12                                      
         AND (TTUP-SHOW-DETAILS                                   
          OR  TTUP-CREATE-NEW-RECORD                              
          OR  TTUP-DETAILS-NOT-FOUND)                             
        WHEN TTUP-CHANGES-OKAYED-AND-DONE                         
        WHEN TTUP-CHANGES-FAILED                                  
        WHEN TTUP-CHANGES-BACKED-OUT                              
         AND  (TTUP-OLD-DETAILS EQUAL LOW-VALUES                  
          OR   TTUP-OLD-DETAILS EQUAL SPACES)                     
        WHEN TTUP-DELETE-DONE                                     
        WHEN TTUP-DELETE-FAILED                                   
             SET CDEMO-PGM-ENTER          TO
             SET TTUP-DETAILS-NOT-FETCHED TO
     END-EVALUATE                                                 
***************************************************************** 
* Decide what to do based on PF KEY PRESSED AND
***************************************************************** 
     EVALUATE
******************************************************************
*       USER PRESSES PF03 TO
*  OR   USER IS DONE WITH
*            XCTL TO CALLING PROGRAM OR MAIN
******************************************************************
        WHEN CCARD-AID-PFK03                                      
                                                                  
             IF CDEMO-FROM-TRANID    EQUAL LOW-VALUES             
             OR CDEMO-FROM-TRANID    EQUAL
                MOVE LIT-ADMINTRANID   TO CDEMO-TO-TRANID         

                MOVE CDEMO-FROM-TRANID TO CDEMO-TO-TRANID         
             END-IF                                               
                                                                  
             IF CDEMO-FROM-PROGRAM   EQUAL LOW-VALUES             
             OR CDEMO-FROM-PROGRAM   EQUAL
                MOVE LIT-ADMINPGM     TO CDEMO-TO-PROGRAM         

                MOVE CDEMO-FROM-PROGRAM TO CDEMO-TO-PROGRAM       
             END-IF                                               
                                                                  
             MOVE LIT-THISTRANID     TO CDEMO-FROM-TRANID         
             MOVE LIT-THISPGM        TO CDEMO-FROM-PROGRAM        
                                                                  
             SET  CDEMO-USRTYP-ADMIN TO
             SET  CDEMO-PGM-ENTER    TO
             MOVE LIT-THISMAPSET     TO CDEMO-LAST-MAPSET         
             MOVE LIT-THISMAP        TO CDEMO-LAST-MAP            
                                                                  
             EXEC
                  SYNCPOINT                                       
             END-EXEC                                             
                                                                  
             EXEC CICS
                  PROGRAM (CDEMO-TO-PROGRAM)                      
                  COMMAREA(CARDDEMO-COMMAREA)                     
             END-EXEC                                             
******************************************************************
*       CLEAR SCREEN, CLEAR SAVED
*       ASK USER FOR SEARCH
******************************************************************
        WHEN NOT CDEMO-PGM-REENTER                                
         AND CDEMO-FROM-PROGRAM   EQUAL LIT-ADMINPGM              
        WHEN NOT CDEMO-PGM-REENTER                                
         AND CDEMO-FROM-PROGRAM   EQUAL LIT-LISTTPGM              
        WHEN CDEMO-PGM-ENTER                                      
         AND TTUP-DETAILS-NOT-FETCHED                             
             INITIALIZE WS-THIS-PROGCOMMAREA                      
                        WS-MISC-STORAGE                           
                        CDEMO-ACCT-ID                             
             PERFORM 3000-SEND-MAP
                     3000-SEND-MAP-EXIT                           
             SET CDEMO-PGM-REENTER        TO
             SET TTUP-DETAILS-NOT-FETCHED TO
             GO TO COMMON-RETURN                                  
******************************************************************
*       USER PRESSED F04 AFTER BEING ASKED TO VERIFY
******************************************************************
        WHEN CCARD-AID-PFK04                                      
         AND TTUP-CONFIRM-DELETE                                  
             SET TTUP-START-DELETE                TO
             PERFORM 9800-DELETE-PROCESSING                       
                THRU 9800-DELETE-PROCESSING-EXIT                  
             PERFORM 3000-SEND-MAP
                     3000-SEND-MAP-EXIT                           
             GO TO COMMON-RETURN                                  
******************************************************************
*       USER PRESSED F04.ASK FOR DELETE CONFIRMATION              
******************************************************************
        WHEN CCARD-AID-PFK04                                      
         AND TTUP-SHOW-DETAILS                                    
             SET TTUP-CONFIRM-DELETE              TO
             PERFORM 3000-SEND-MAP
                     3000-SEND-MAP-EXIT                           
             GO TO COMMON-RETURN                                  
******************************************************************
*       USER PRESSED F05. WHEN NO RECORD WAS FOUND.               
*       ASK TO CONFIRM NEW RECORD
******************************************************************
        WHEN CCARD-AID-PFK05                                      
         AND TTUP-DETAILS-NOT-FOUND                               
            SET TTUP-CREATE-NEW-RECORD TO
             PERFORM 3000-SEND-MAP
                     3000-SEND-MAP-EXIT                           
             GO TO COMMON-RETURN                                  
******************************************************************
*       USER PRESSED F05 AND CONFIRMED THAT CHANGES CAN BE
*       EDITS HAVE
*       SO SAVE THE
******************************************************************
        WHEN CCARD-AID-PFK05                                      
         AND TTUP-CHANGES-OK-NOT-CONFIRMED                        
           PERFORM 9600-WRITE-PROCESSING                          
              THRU 9600-WRITE-PROCESSING-EXIT                     
             PERFORM 3000-SEND-MAP                                
                THRU 3000-SEND-MAP-EXIT                           
             GO TO COMMON-RETURN                                  
******************************************************************
*       USER PRESSED F12. CANCEL THE
******************************************************************
         WHEN CCARD-AID-PFK12                                     
         AND (TTUP-CHANGES-OK-NOT-CONFIRMED                       
          OR  TTUP-CONFIRM-DELETE                                 
          OR  TTUP-SHOW-DETAILS)                                  
             SET FOUND-TRANTYPE-IN-TABLE  TO
             PERFORM 2000-DECIDE-ACTION                           
                THRU 2000-DECIDE-ACTION-EXIT                      
             PERFORM 3000-SEND-MAP                                
                THRU 3000-SEND-MAP-EXIT                           
             GO TO COMMON-RETURN                                  
******************************************************************
*       CHECK THE USER
*       DECIDE WHAT TO DO                                         
*       PRESENT NEXT STEPS TO
******************************************************************
        WHEN WS-INVALID-KEY-PRESSED                               
             PERFORM 3000-SEND-MAP                                
                THRU 3000-SEND-MAP-EXIT                           
             GO TO COMMON-RETURN                                  
******************************************************************
*       CHECK THE USER
*       DECIDE WHAT TO DO                                         
*       PRESENT NEXT STEPS TO
******************************************************************
        WHEN
             PERFORM 1000-PROCESS-INPUTS                          
                THRU 1000-PROCESS-INPUTS-EXIT                     
             PERFORM 2000-DECIDE-ACTION                           
                THRU 2000-DECIDE-ACTION-EXIT                      
             PERFORM 3000-SEND-MAP                                
                THRU 3000-SEND-MAP-EXIT                           
             GO TO COMMON-RETURN                                  
     END-EVALUATE                                                 
     .
```

</details>
 



 
 
### COMMON-RETURN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:559-572</code></span>
</div>
Parágrafo responsável por preparar e retornar o controle para a transação CICS atual, consolidando a mensagem de erro e os dados da área de comunicação (COMMAREA). O parágrafo copia a mensagem de retorno para o campo de erro, mescla a COMMAREA da aplicação com dados específicos do programa e executa uma chamada CICS TRANSID para reiniciar a transação com o contexto atualizado.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE WS-RETURN-MSG     TO CCARD-ERROR-MSG                    
                                                                  
     MOVE  CARDDEMO-COMMAREA    TO WS-COMMAREA                    
     MOVE  WS-THIS-PROGCOMMAREA TO                                
            WS-COMMAREA(LENGTH OF CARDDEMO-COMMAREA + 1:          
                         LENGTH OF WS-THIS-PROGCOMMAREA )         
                                                                  
     EXEC CICS
          TRANSID (LIT-THISTRANID)                                
          COMMAREA (WS-COMMAREA)                                  
          LENGTH(LENGTH OF WS-COMMAREA)                           
     END-EXEC                                                     
     .
```

</details>
 



 
 
### 0000-MAIN-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:573-576</code></span>
</div>
Parágrafo de encerramento do programa que finaliza a execução e retorna o controle ao sistema operacional. Utilizado como ponto de saída único para garantir uma terminação limpa e ordenada da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 0001-CHECK-PFKEYS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:577-620</code></span>
</div>
Valida as teclas de função (PFKeys) pressionadas pelo usuário, verificando se a ação solicitada é permitida no contexto atual da aplicação. O parágrafo implementa regras de negócio que determinam quais PFKeys são válidas em cada estado da tela, como visualização de detalhes, confirmação de exclusão ou criação de novo registro, garantindo que operações inválidas sejam bloqueadas e mensagens de erro apropriadas sejam exibidas quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Should mirror logic in PFKey attribut para                   
*    3391-PFKEY-ATTRS                                             
                                                                  
     IF (CCARD-AID-PFK03)                                         
     OR (CCARD-AID-ENTER AND NOT TTUP-CONFIRM-DELETE)             
     OR (CCARD-AID-PFK04 AND (TTUP-SHOW-DETAILS                   
                        OR   TTUP-CONFIRM-DELETE )                
        )                                                         
                                                                  
     OR (CCARD-AID-PFK05 AND (                                    
                             TTUP-CHANGES-OK-NOT-CONFIRMED        
                        OR   TTUP-DETAILS-NOT-FOUND               
                        OR   TTUP-DELETE-IN-PROGRESS              
                             )                                    
        )                                                         
     OR (CCARD-AID-PFK12 AND (                                    
                             TTUP-CHANGES-OK-NOT-CONFIRMED        
                        OR   TTUP-SHOW-DETAILS                    
                        OR   TTUP-DETAILS-NOT-FOUND               
                        OR   TTUP-CONFIRM-DELETE                  
                        OR   TTUP-CREATE-NEW-RECORD               
                             )                                    
       )                                                          
        SET PFK-VALID                  TO

        SET PFK-INVALID                TO
        IF WS-RETURN-MSG-OFF                                      
           SET WS-INVALID-KEY-PRESSED  TO
        END-IF                                                    
     END-IF                                                       
                                                                  
                                                                  
*    IF PFK-INVALID                                               
*      SET WS-INVALID-KEY  TO
*      SET CCARD-AID-ENTER TO
*
*
*    END-IF                                                       
                                                                  
     .
```

</details>
 



 
 
### 0001-CHECK-PFKEYS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:621-624</code></span>
</div>
Parágrafo responsável por validar e processar as teclas de função (PF keys) pressionadas pelo usuário, determinando se a entrada corresponde a uma ação de saída do programa ou se deve ser rejeitada como inválida.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1000-PROCESS-INPUTS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:625-637</code></span>
</div>
Parágrafo responsável pela orquestração do fluxo de processamento de entradas do usuário na aplicação de cartão de crédito. Coordena a recepção dos dados do mapa CICS, armazena as informações em estruturas de trabalho, valida os inputs através de regras de negócio e prepara as variáveis de controle de navegação para a próxima tela, incluindo mensagens de erro e referências ao programa e mapset a serem exibidos.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM 1100-RECEIVE-MAP                                     
        THRU 1100-RECEIVE-MAP-EXIT                                
     PERFORM 1150-STORE-MAP-IN-NEW                                
        THRU 1150-STORE-MAP-IN-NEW-EXIT                           
     PERFORM 1200-EDIT-MAP-INPUTS                                 
        THRU 1200-EDIT-MAP-INPUTS-EXIT                            
     MOVE WS-RETURN-MSG  TO CCARD-ERROR-MSG                       
     MOVE LIT-THISPGM    TO CCARD-NEXT-PROG                       
     MOVE LIT-THISMAPSET TO CCARD-NEXT-MAPSET                     
     MOVE LIT-THISMAP    TO CCARD-NEXT-MAP                        
     .                                                            
*
```

</details>
 



 
 
### 1000-PROCESS-INPUTS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:638-640</code></span>
</div>
Parágrafo de encerramento da seção de processamento de entradas, responsável por finalizar o fluxo de validação e preparação dos dados de entrada antes de prosseguir para as etapas subsequentes do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1100-RECEIVE-MAP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:641-648</code></span>
</div>
Recebe os dados da tela MAP do usuário através da interface CICS, armazenando as informações capturadas na estrutura de dados CTRTUPAI e registrando o código de resposta e motivo da operação para tratamento de erros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE MAP(LIT-THISMAP)                           
               MAPSET(LIT-THISMAPSET)                             
               INTO(CTRTUPAI)                                     
               RESP(WS-RESP-CD)                                   
               RESP2(WS-REAS-CD)                                  
     END-EXEC                                                     
     .
```

</details>
 



 
 
### 1100-RECEIVE-MAP-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:649-651</code></span>
</div>
Ponto de saída do parágrafo que processa o recebimento do mapa de entrada, permitindo o retorno controlado ao fluxo principal do programa após a conclusão do tratamento da interação com o usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
```

</details>
 



 
 
### 1150-STORE-MAP-IN-NEW
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:652-685</code></span>
</div>
Parágrafo responsável por validar e armazenar os dados de um novo tipo de transação no mapa de entrada. Verifica se o tipo de transação já existe e se não foi acionada a tecla de função PFK05, evitando duplicação de registros. Processa o código e descrição do tipo de transação, substituindo valores especiais (asterisco ou espaços em branco) por LOW-VALUES e normalizando os dados através da função TRIM antes de armazená-los na estrutura de detalhes do novo tipo de transação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF  TTUP-DETAILS-NOT-FOUND                                   
     AND NOT CCARD-AID-PFK05                                      
     AND FUNCTION TRIM(TRTYPCDI OF CTRTUPAI)                      
           = TTUP-NEW-TTYP-TYPE                                   
         GO TO 1150-STORE-MAP-IN-NEW-EXIT                         


     END-IF                                                       
                                                                  
     INITIALIZE TTUP-NEW-DETAILS                                  
******************************************************************
*    Transaction Type                                             
******************************************************************
     IF  TRTYPCDI OF CTRTUPAI = '*'                               
     OR  TRTYPCDI OF CTRTUPAI =
         MOVE LOW-VALUES           TO TTUP-NEW-TTYP-TYPE          

         MOVE FUNCTION TRIM(TRTYPCDI OF CTRTUPAI)                 
                                   TO TTUP-NEW-TTYP-TYPE          
     END-IF                                                       
                                                                  
******************************************************************
*    Transaction Desc                                             
******************************************************************
     IF  TRTYDSCI OF CTRTUPAI = '*'                               
     OR  TRTYDSCI OF CTRTUPAI =
         MOVE LOW-VALUES           TO TTUP-NEW-TTYP-TYPE-DESC     

         MOVE FUNCTION TRIM(TRTYDSCI OF CTRTUPAI)                 
                                   TO TTUP-NEW-TTYP-TYPE-DESC     
     END-IF                                                       
     .
```

</details>
 



 
 
### 1150-STORE-MAP-IN-NEW-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:686-688</code></span>
</div>
Parágrafo vazio utilizado como ponto de saída alternativo no fluxo de processamento da divisão PROCEDURE, servindo como marcador para possíveis extensões futuras ou tratamento de casos especiais no contexto do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1200-EDIT-MAP-INPUTS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:689-778</code></span>
</div>
Parágrafo responsável pela validação e edição dos dados de entrada do mapa de transações. Realiza verificações sequenciais incluindo: validação de critérios de busca (detectando chaves duplicadas e campos em branco), comparação entre valores antigos e novos para identificar alterações, e validação de campos individuais como descrição da transação. Define flags de status apropriadas (como TTUP-CHANGES-OK-NOT-CONFIRMED ou FLG-TRANFILTER-ISVALID) para controlar o fluxo de processamento e determinar se as alterações podem prosseguir para confirmação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET INPUT-OK                  TO
******************************************************************
*    VALIDATE THE SEARCH
******************************************************************
*    The key  was not in database. User sent the same key. So     
*    dont edit again. Set tran filter to valid and skip           
*    rest of edits                                                
*                                                                 
     IF  TTUP-DETAILS-NOT-FOUND                                   
     AND FUNCTION TRIM(TRTYPCDI OF CTRTUPAI)                      
           = TTUP-NEW-TTYP-TYPE                                   
         IF CCARD-AID-PFK05                                       


            SET TTUP-DETAILS-NOT-FETCHED    TO
         END-IF                                                   
         SET FLG-TRANFILTER-ISVALID         TO
         GO TO 1200-EDIT-MAP-INPUTS-EXIT                          


     END-IF                                                       
                                                                  
     IF  TTUP-CREATE-NEW-RECORD                                   
     OR  TTUP-CHANGES-OK-NOT-CONFIRMED                            


         PERFORM 1210-EDIT-TRANTYPE                               
            THRU 1210-EDIT-TRANTYPE-EXIT                          
                                                                  
*        IF THE SEARCH CONDITIONS HAVE PROBLEMS FLAG
         IF  FLG-TRANFILTER-BLANK                                 
             IF WS-RETURN-MSG-OFF                                 
                SET NO-SEARCH-CRITERIA-RECEIVED TO
             END-IF                                               
             SET TTUP-DETAILS-NOT-FETCHED       TO
             GO TO 1200-EDIT-MAP-INPUTS-EXIT                      
         END-IF                                                   
                                                                  
         IF  FLG-TRANFILTER-NOT-OK                                
             SET TTUP-INVALID-SEARCH-KEYS       TO
             SET TTUP-DETAILS-NOT-FETCHED       TO
             GO TO 1200-EDIT-MAP-INPUTS-EXIT                      
         END-IF                                                   
                                                                  
         IF TTUP-DETAILS-NOT-FETCHED                              
            GO TO 1200-EDIT-MAP-INPUTS-EXIT                       
         END-IF                                                   
     END-IF                                                       
******************************************************************
*    SEARCH KEYS ALREADY VALIDATED. CHECK OTHER
******************************************************************
     SET FLG-TRANFILTER-ISVALID    TO
*                                                                 
     PERFORM 1205-COMPARE-OLD-NEW                                 
        THRU 1205-COMPARE-OLD-NEW-EXIT                            
                                                                  
     IF  NO-CHANGES-FOUND                                         
     OR  TTUP-CHANGES-OK-NOT-CONFIRMED                            
     OR  TTUP-CHANGES-OKAYED-AND-DONE                             
         MOVE LOW-VALUES           TO WS-NON-KEY-FLAGS            
         GO TO 1200-EDIT-MAP-INPUTS-EXIT                          
     END-IF                                                       
                                                                  
     SET TTUP-CHANGES-NOT-OK       TO
                                                                  
******************************************************************
*    Edit Description                                             
******************************************************************
     MOVE 'Transaction Desc'       TO WS-EDIT-VARIABLE-NAME       
     MOVE TTUP-NEW-TTYP-TYPE-DESC  TO WS-EDIT-ALPHANUM-ONLY       
     MOVE 50                       TO WS-EDIT-ALPHANUM-LENGTH     
     PERFORM 1230-EDIT-ALPHANUM-REQD                              
        THRU 1230-EDIT-ALPHANUM-REQD-EXIT                         
     MOVE WS-EDIT-ALPHANUM-ONLY-FLAGS                             
                                   TO WS-EDIT-DESC-FLAGS          
                                                                  
*    Cross field edits begin here                                 
*                                                                 
*       No cross edits in this program so far                     
                                                                  
*    Set green light for confirmation if no errors found          
                                                                  
     IF INPUT-ERROR                                               


        SET TTUP-CHANGES-OK-NOT-CONFIRMED TO
     END-IF                                                       
     .
```

</details>
 



 
 
### 1200-EDIT-MAP-INPUTS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:779-782</code></span>
</div>
Parágrafo de saída utilizado para finalizar o processamento de validação dos dados de entrada do mapa de tela, retornando o controle ao fluxo principal após a conclusão das verificações de edição.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1205-COMPARE-OLD-NEW
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:783-813</code></span>
</div>
Compara os dados antigos e novos de um tipo de transação (tipo, descrição e comprimento) para detectar alterações. Se nenhuma diferença for encontrada, define o indicador de "sem mudanças"; caso contrário, marca que uma alteração ocorreu e encerra o parágrafo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET NO-CHANGES-FOUND           TO
                                                                  
     IF  FUNCTION UPPER-CASE (                                    
         TTUP-NEW-TTYP-TYPE)    =                                 
         FUNCTION UPPER-CASE (                                    
         TTUP-OLD-TTYP-TYPE)                                      
     AND FUNCTION UPPER-CASE (                                    
         FUNCTION TRIM (TTUP-NEW-TTYP-TYPE-DESC))=                
         FUNCTION UPPER-CASE (                                    
         FUNCTION TRIM (TTUP-OLD-TTYP-TYPE-DESC))                 
     AND FUNCTION LENGTH (                                        
         FUNCTION TRIM (TTUP-NEW-TTYP-TYPE-DESC))=                
         FUNCTION LENGTH (                                        
         FUNCTION TRIM (TTUP-OLD-TTYP-TYPE-DESC))                 
                                                                  
         IF WS-RETURN-MSG-OFF                                     
            SET NO-CHANGES-DETECTED   TO


         END-IF                                                   

         IF WS-RETURN-MSG-OFF                                     
            SET CHANGE-HAS-OCCURRED   TO


         END-IF                                                   
         GO TO 1205-COMPARE-OLD-NEW-EXIT                          
     END-IF                                                       
     .
```

</details>
 



 
 
### 1205-COMPARE-OLD-NEW-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:814-819</code></span>
</div>
Parágrafo de saída utilizado para encerrar o processo de comparação entre dados antigos e novos, retornando o controle ao fluxo principal da aplicação após validação ou processamento de alterações nos registros de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.                                                            
                                                                  
                                                                  
*
```

</details>
 



 
 
### 1210-EDIT-TRANTYPE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:820-844</code></span>
</div>
Valida e formata o código de tipo de transação (TTYP) inserido pelo usuário, garantindo que contenha exatamente 2 caracteres alfanuméricos. Após validação bem-sucedida, converte o valor para numérico, remove espaços em branco e armazena o resultado formatado no campo de entrada da transação. Define flags de validação para indicar se o código atende aos critérios de aceitação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET FLG-TRANFILTER-NOT-OK    TO
                                                                  
******************************************************************
*    Edit Tran Type code                                          
******************************************************************
     MOVE 'Tran Type code'         TO WS-EDIT-VARIABLE-NAME       
     MOVE TTUP-NEW-TTYP-TYPE       TO WS-EDIT-ALPHANUM-ONLY       
     MOVE 2                        TO WS-EDIT-ALPHANUM-LENGTH     
     PERFORM 1245-EDIT-NUM-REQD                                   
        THRU 1245-EDIT-NUM-REQD-EXIT                              
     MOVE WS-EDIT-ALPHANUM-ONLY-FLAGS                             
                                   TO WS-EDIT-TTYP-FLAG           
                                                                  
     IF FLG-TRANFILTER-ISVALID                                    
        COMPUTE WS-EDIT-NUMERIC-2                                 
             = FUNCTION NUMVAL(TTUP-NEW-TTYP-TYPE)                
        END-COMPUTE                                               
        MOVE WS-EDIT-NUMERIC-2      TO WS-EDIT-ALPHANUMERIC-2     
        INSPECT WS-EDIT-ALPHANUMERIC-2                            
                REPLACING ALL SPACES BY
        MOVE WS-EDIT-ALPHANUMERIC-2 TO TTUP-NEW-TTYP-TYPE         
     END-IF                                                       
     .
```

</details>
 



 
 
### 1210-EDIT-TRANTYPE-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:845-848</code></span>
</div>
Parágrafo de saída utilizado para encerrar o processamento de validação do tipo de transação, retornando o controle ao fluxo principal após a conclusão das verificações de edição.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1230-EDIT-ALPHANUM-REQD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:849-902</code></span>
</div>
Parágrafo de validação que verifica se um campo contém apenas caracteres alfanuméricos (letras, números e espaços). O procedimento primeiro valida se o campo foi preenchido, retornando erro se estiver vazio ou contiver apenas espaços em branco. Em seguida, utiliza a instrução INSPECT para converter todos os caracteres alfanuméricos válidos em espaços e verifica se algo permanece após a conversão; caso contrário, indica que o campo contém caracteres inválidos. Quando a validação é bem-sucedida, define a flag de validação como verdadeira e retorna mensagens de erro descritivas quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Initialize                                                   
     SET FLG-ALPHNANUM-NOT-OK          TO
                                                                  
*    Not supplied                                                 
     IF WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)          
                                       EQUAL LOW-VALUES           
     OR WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)          
         EQUAL
     OR FUNCTION LENGTH(FUNCTION TRIM(                            
        WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH))) = 0    
                                                                  
        SET INPUT-ERROR                TO
        SET FLG-ALPHNANUM-BLANK        TO
        IF WS-RETURN-MSG-OFF                                      

             FUNCTION TRIM(WS-EDIT-VARIABLE-NAME)                 
             ' must be supplied.'                                 
             DELIMITED BY
             INTO WS-RETURN-MSG                                   
           END-STRING                                             
        END-IF                                                    
                                                                  
        GO TO  1230-EDIT-ALPHANUM-REQD-EXIT                       
     END-IF                                                       
                                                                  
*    Only Alphabets,numbers and space allowed                     
     MOVE LIT-ALL-ALPHANUM-FROM-X TO LIT-ALL-ALPHANUM-FROM        
                                                                  
     INSPECT WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)     
       CONVERTING LIT-ALL-ALPHANUM-FROM                           
               TO LIT-ALPHANUM-SPACES-TO                          
                                                                  
     IF FUNCTION LENGTH(                                          
             FUNCTION TRIM(                                       
             WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)     
                            )) = 0                                


        SET INPUT-ERROR           TO
        SET FLG-ALPHNANUM-NOT-OK  TO
        IF WS-RETURN-MSG-OFF                                      

             FUNCTION TRIM(WS-EDIT-VARIABLE-NAME)                 
             ' can have numbers or alphabets only.'               
             DELIMITED BY
             INTO WS-RETURN-MSG                                   
           END-STRING                                             
        END-IF                                                    
        GO TO  1230-EDIT-ALPHANUM-REQD-EXIT                       
     END-IF                                                       
                                                                  
     SET FLG-ALPHNANUM-ISVALID    TO
     .
```

</details>
 



 
 
### 1230-EDIT-ALPHANUM-REQD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:903-906</code></span>
</div>
Parágrafo de saída que valida e processa campos alfanuméricos obrigatórios, garantindo que os dados inseridos atendam aos critérios de validação antes de prosseguir com o fluxo de processamento do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1245-EDIT-NUM-REQD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:907-973</code></span>
</div>
Realiza validação de campo numérico obrigatório, verificando se o valor foi fornecido, se contém apenas dígitos e se não é zero. Quando uma validação falha, define flags de erro apropriadas e constrói mensagens de retorno descritivas para comunicar o motivo da falha ao usuário ou ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Initialize                                                   
     SET FLG-ALPHNANUM-NOT-OK          TO
                                                                  
*    Not supplied                                                 
     IF WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)          
                                       EQUAL LOW-VALUES           
     OR WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)          
         EQUAL
     OR FUNCTION LENGTH(FUNCTION TRIM(                            
        WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH))) = 0    
                                                                  
        SET INPUT-ERROR                TO
        SET FLG-ALPHNANUM-BLANK        TO
        IF WS-RETURN-MSG-OFF                                      

             FUNCTION TRIM(WS-EDIT-VARIABLE-NAME)                 
             ' must be supplied.'                                 
             DELIMITED BY
             INTO WS-RETURN-MSG                                   
           END-STRING                                             
        END-IF                                                    
        GO TO  1245-EDIT-NUM-REQD-EXIT                            
     END-IF                                                       
                                                                  
*    Only all numeric allowed                                     
                                                                  
     IF FUNCTION TEST-NUMVAL(WS-EDIT-ALPHANUM-ONLY(1:             
                             WS-EDIT-ALPHANUM-LENGTH)) = 0        


        SET INPUT-ERROR           TO
        SET FLG-ALPHNANUM-NOT-OK  TO
        IF WS-RETURN-MSG-OFF                                      

             FUNCTION TRIM(WS-EDIT-VARIABLE-NAME)                 
             ' must be numeric.'                                  
             DELIMITED BY
             INTO WS-RETURN-MSG                                   
           END-STRING                                             
        END-IF                                                    
        GO TO  1245-EDIT-NUM-REQD-EXIT                            
     END-IF                                                       
*                                                                 
                                                                  
*    Must not be zero                                             
                                                                  
     IF FUNCTION NUMVAL(WS-EDIT-ALPHANUM-ONLY(1:                  
                        WS-EDIT-ALPHANUM-LENGTH)) = 0             
        SET INPUT-ERROR           TO
        SET FLG-ALPHNANUM-NOT-OK  TO
        IF WS-RETURN-MSG-OFF                                      

             FUNCTION TRIM(WS-EDIT-VARIABLE-NAME)                 
             ' must not be zero.'                                 
             DELIMITED BY
             INTO WS-RETURN-MSG                                   
           END-STRING                                             
        END-IF                                                    
        GO TO  1245-EDIT-NUM-REQD-EXIT                            


     END-IF                                                       
                                                                  
                                                                  
     SET FLG-ALPHNANUM-ISVALID    TO
     .
```

</details>
 



 
 
### 1245-EDIT-NUM-REQD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:974-977</code></span>
</div>
Parágrafo de saída utilizado para validação de campos numéricos obrigatórios, interrompendo o processamento quando um valor numérico requerido não é fornecido ou está inválido no contexto do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 2000-DECIDE-ACTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:978-1082</code></span>
</div>
Parágrafo de controle de fluxo que gerencia as transições de estado da interface de gerenciamento de cartões de crédito. Implementa uma máquina de estados que processa ações do usuário (como confirmação de exclusão, validação de alterações e busca de registros) e determina qual tela ou operação deve ser exibida em seguida. Valida filtros de transação, verifica erros de entrada, detecta alterações nos dados e coordena confirmações do usuário antes de operações críticas como atualização ou exclusão de registros. Em caso de cenário de dados inesperado, aciona rotina de abend para tratamento de erro.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EVALUATE
******************************************************************
*       NO DETAILS SHOWN.                                         
*       SO GET THEM AND SETUP DETAIL EDIT
******************************************************************
        WHEN TTUP-DETAILS-NOT-FETCHED                             
******************************************************************
*       CHANGES MADE. BUT USER
******************************************************************
        WHEN CCARD-AID-PFK12                                      
           IF  FLG-TRANFILTER-ISVALID                             
               SET WS-RETURN-MSG-OFF               TO
               PERFORM 9000-READ-TRANTYPE                         
                  THRU 9000-READ-TRANTYPE-EXIT                    
               IF FOUND-TRANTYPE-IN-TABLE                         
                  SET TTUP-SHOW-DETAILS            TO

                  SET TTUP-DETAILS-NOT-FOUND       TO
               END-IF                                             

               EVALUATE
                  WHEN TTUP-CONFIRM-DELETE                        
                   SET WS-DELETE-WAS-CANCELLED     TO
                   SET TTUP-DETAILS-NOT-FETCHED    TO
                  WHEN TTUP-CHANGES-OK-NOT-CONFIRMED              
                   SET WS-UPDATE-WAS-CANCELLED     TO
                   SET TTUP-CHANGES-BACKED-OUT     TO
                  WHEN
                   SET TTUP-DETAILS-NOT-FETCHED    TO
               END-EVALUATE                                       
                                                                  
           END-IF                                                 
******************************************************************
*       DETAILS
*       BUT USER PRESSES F4 FOR
*       ASK THE USER TO CONFIRM THE
******************************************************************
        WHEN TTUP-CONFIRM-DELETE                                  
         AND CCARD-AID-PFK12                                      
           SET TTUP-CONFIRM-DELETE                 TO
******************************************************************
*       DETAILS
*       CHECK CHANGES AND ASK CONFIRMATION IF
******************************************************************
        WHEN TTUP-SHOW-DETAILS                                    
           IF INPUT-ERROR                                         
           OR NO-CHANGES-DETECTED                                 
           OR WS-INVALID-KEY                                      


              SET TTUP-CHANGES-OK-NOT-CONFIRMED TO
           END-IF                                                 
******************************************************************
*       DETAILS
*       BUT INPUT EDIT ERRORS
******************************************************************
        WHEN TTUP-CHANGES-NOT-OK                                  

******************************************************************
*       CHANGES BACKED OUT                                        
*       GO BACK TO CHANGES NOT OK
******************************************************************
        WHEN TTUP-CHANGES-BACKED-OUT                              
            SET TTUP-CHANGES-NOT-OK            TO
******************************************************************
*       PROBLEMS FOUND IN SEARCH
******************************************************************
        WHEN TTUP-INVALID-SEARCH-KEYS                             

******************************************************************
*       SEARCH KEY WAS VALID.                                     
*       BUT DATA WAS NOT FOUND IN
*       CUSTOMER DECIDES TO CONTINUE AND ADD
******************************************************************
        WHEN CCARD-AID-PFK05                                      
         AND TTUP-DETAILS-NOT-FOUND                               
            SET TTUP-CREATE-NEW-RECORD TO
******************************************************************
*       DETAILS EDITED , FOUND OK, CONFIRM SAVE REQUESTED         
*       CONFIRMATION NOT GIVEN. SO SHOW DETAILS
******************************************************************
        WHEN TTUP-CHANGES-OK-NOT-CONFIRMED                        

******************************************************************
*       SHOW CONFIRMATION. GO BACK TO SQUARE 1                    
******************************************************************
        WHEN TTUP-CHANGES-OKAYED-AND-DONE                         
            SET TTUP-SHOW-DETAILS TO
            IF CDEMO-FROM-TRANID    EQUAL LOW-VALUES              
            OR CDEMO-FROM-TRANID    EQUAL
               MOVE ZEROES       TO CDEMO-ACCT-ID                 
                                    CDEMO-CARD-NUM                
               MOVE LOW-VALUES   TO CDEMO-ACCT-STATUS             
            END-IF                                                
        WHEN
             MOVE LIT-THISPGM    TO ABEND-CULPRIT                 
             MOVE '0001'         TO ABEND-CODE                    
             MOVE SPACES         TO ABEND-REASON                  
             MOVE 'UNEXPECTED DATA SCENARIO'                      
                                 TO ABEND-MSG                     
             PERFORM ABEND-ROUTINE                                
                THRU ABEND-ROUTINE-EXIT                           
     END-EVALUATE                                                 
     .
```

</details>
 



 
 
### 2000-DECIDE-ACTION-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1083-1088</code></span>
</div>
Parágrafo de controle que marca o ponto de saída da lógica de decisão de ações, servindo como destino para transferências de controle (PERFORM ou GO TO) após a avaliação e execução de ações específicas no fluxo de processamento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3000-SEND-MAP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1089-1105</code></span>
</div>
Orquestra o envio de uma tela CICS ao usuário, executando uma sequência de operações de preparação. Inicializa a tela, configura variáveis de dados, mensagens informativas e atributos visuais (campos, mensagens e teclas de função), finalizando com o envio da MAP ao terminal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM 3100-SCREEN-INIT                                     
        THRU 3100-SCREEN-INIT-EXIT                                
     PERFORM 3200-SETUP-SCREEN-VARS                               
        THRU 3200-SETUP-SCREEN-VARS-EXIT                          
     PERFORM 3250-SETUP-INFOMSG                                   
        THRU 3250-SETUP-INFOMSG-EXIT                              
     PERFORM 3300-SETUP-SCREEN-ATTRS                              
        THRU 3300-SETUP-SCREEN-ATTRS-EXIT                         
     PERFORM 3390-SETUP-INFOMSG-ATTRS                             
        THRU 3390-SETUP-INFOMSG-ATTRS-EXIT                        
     PERFORM 3391-SETUP-PFKEY-ATTRS                               
        THRU 3391-SETUP-PFKEY-ATTRS-EXIT                          
     PERFORM 3400-SEND-SCREEN                                     
        THRU 3400-SEND-SCREEN-EXIT                                
     .
```

</details>
 



 
 
### 3000-SEND-MAP-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1106-1109</code></span>
</div>
Parágrafo de encerramento que finaliza o processamento de envio de mapas (telas) para o usuário, marcando o ponto de saída do fluxo de exibição de interface gráfica.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3100-SCREEN-INIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1110-1135</code></span>
</div>
Inicializa os elementos visuais da tela de apresentação do sistema de cartão de crédito. O parágrafo limpa campos de entrada, obtém a data e hora atual do sistema, formata-as nos padrões MM/DD/YY e HH:MM:SS, e popula os campos de saída da interface com títulos, identificadores de transação e programa, além das informações temporais formatadas para exibição ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LOW-VALUES                TO
                                                                  
     MOVE FUNCTION CURRENT-DATE     TO WS-CURDATE-DATA            
                                                                  
     MOVE CCDA-TITLE01              TO TITLE01O OF
     MOVE CCDA-TITLE02              TO TITLE02O OF
     MOVE LIT-THISTRANID            TO TRNNAMEO OF
     MOVE LIT-THISPGM               TO PGMNAMEO OF
                                                                  
     MOVE FUNCTION CURRENT-DATE     TO WS-CURDATE-DATA            
                                                                  
     MOVE WS-CURDATE-MONTH          TO WS-CURDATE-MM              
     MOVE WS-CURDATE-DAY            TO WS-CURDATE-DD              
     MOVE WS-CURDATE-YEAR(3:2)      TO WS-CURDATE-YY              
                                                                  
     MOVE WS-CURDATE-MM-DD-YY       TO CURDATEO OF
                                                                  
     MOVE WS-CURTIME-HOURS          TO WS-CURTIME-HH              
     MOVE WS-CURTIME-MINUTE         TO WS-CURTIME-MM              
     MOVE WS-CURTIME-SECOND         TO WS-CURTIME-SS              
                                                                  
     MOVE WS-CURTIME-HH-MM-SS       TO CURTIMEO OF
                                                                  
     .
```

</details>
 



 
 
### 3100-SCREEN-INIT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1136-1139</code></span>
</div>
Parágrafo de finalização que encerra o processamento da inicialização de tela, liberando recursos e retornando o controle ao fluxo principal do programa de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3200-SETUP-SCREEN-VARS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1140-1171</code></span>
</div>
Parágrafo responsável por inicializar e gerenciar as variáveis de tela durante a interação do usuário com a funcionalidade de manutenção de registros. Avalia o estado atual da operação (busca inicial, exibição de detalhes, confirmação de exclusão, alterações realizadas, etc.) e executa o procedimento apropriado para popular os campos da tela com os valores iniciais, originais ou atualizados, garantindo que a interface reflita corretamente o contexto da transação em andamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    INITIALIZE SEARCH
     IF CDEMO-PGM-ENTER                                           


        EVALUATE
         WHEN TTUP-DETAILS-NOT-FETCHED                            
            PERFORM 3201-SHOW-INITIAL-VALUES                      
               THRU 3201-SHOW-INITIAL-VALUES-EXIT                 
         WHEN TTUP-SHOW-DETAILS                                   
         WHEN TTUP-CONFIRM-DELETE                                 
         WHEN TTUP-DELETE-FAILED                                  
         WHEN TTUP-DELETE-DONE                                    
         WHEN TTUP-CHANGES-BACKED-OUT                             
            INITIALIZE TTUP-NEW-DETAILS                           
            PERFORM 3202-SHOW-ORIGINAL-VALUES                     
               THRU 3202-SHOW-ORIGINAL-VALUES-EXIT                
         WHEN TTUP-CHANGES-MADE                                   
         WHEN TTUP-CHANGES-NOT-OK                                 
         WHEN TTUP-DETAILS-NOT-FOUND                              
         WHEN TTUP-INVALID-SEARCH-KEYS                            
         WHEN TTUP-CREATE-NEW-RECORD                              
         WHEN TTUP-CHANGES-OKAYED-AND-DONE                        
            PERFORM 3203-SHOW-UPDATED-VALUES                      
               THRU 3203-SHOW-UPDATED-VALUES-EXIT                 
         WHEN
            INITIALIZE TTUP-NEW-DETAILS                           
            PERFORM 3202-SHOW-ORIGINAL-VALUES                     
               THRU 3202-SHOW-ORIGINAL-VALUES-EXIT                
        END-EVALUATE                                              
      END-IF                                                      
     .
```

</details>
 



 
 
### 3200-SETUP-SCREEN-VARS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1172-1175</code></span>
</div>
Parágrafo de finalização que encerra o processamento de configuração das variáveis de tela, liberando recursos e retornando o controle ao fluxo principal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3201-SHOW-INITIAL-VALUES
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1176-1180</code></span>
</div>
Inicializa os campos de tipo de transação com valores baixos, preparando as estruturas de dados para receber novos valores de entrada do usuário na tela de gerenciamento de transações.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LOW-VALUES                     TO  TRTYPCDO OF
                                             TRTYPCDO OF
     .
```

</details>
 



 
 
### 3201-SHOW-INITIAL-VALUES-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1181-1184</code></span>
</div>
Parágrafo de saída que finaliza o processamento de exibição dos valores iniciais, marcando o ponto de conclusão da operação de inicialização e retorno do controle ao fluxo principal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3202-SHOW-ORIGINAL-VALUES
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1185-1193</code></span>
</div>
Restaura os valores originais dos campos de tipo de transação (código e descrição) para o estado anterior à modificação, limpando simultaneamente os sinalizadores de campos não-chave para preparar a interface para exibição dos dados originais.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LOW-VALUES                     TO WS-NON-KEY-FLAGS      
                                                                  
     MOVE TTUP-OLD-TTYP-TYPE             TO TRTYPCDO OF
     MOVE TTUP-OLD-TTYP-TYPE-DESC        TO TRTYDSCO OF
                                                                  
     .
```

</details>
 



 
 
### 3202-SHOW-ORIGINAL-VALUES-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1194-1196</code></span>
</div>
Parágrafo de saída que encerra o processamento de exibição dos valores originais, retornando o controle ao fluxo principal do programa após a apresentação das informações de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3203-SHOW-UPDATED-VALUES
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1197-1202</code></span>
</div>
Parágrafo responsável por atualizar os valores de tipo de transação na estrutura de dados de resposta. Realiza a transferência do novo tipo de transação (código e descrição) para os campos correspondentes do registro de retorno, garantindo que as informações mais recentes sejam refletidas na resposta ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE TTUP-NEW-TTYP-TYPE             TO TRTYPCDO OF
     MOVE TTUP-NEW-TTYP-TYPE-DESC        TO TRTYDSCO OF
     .
```

</details>
 



 
 
### 3203-SHOW-UPDATED-VALUES-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1203-1209</code></span>
</div>
Parágrafo de saída que finaliza o processamento após exibição dos valores atualizados no sistema de gerenciamento de cartões de crédito, retornando o controle ao fluxo principal da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3250-SETUP-INFOMSG
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1210-1265</code></span>
</div>
Parágrafo responsável por configurar e exibir mensagens informativas na tela de gerenciamento de tipos de transação. Avalia o estado atual da operação (busca, criação, atualização ou exclusão de registros) através de flags de controle e define a mensagem apropriada a ser apresentada ao usuário. Realiza o alinhamento centralizado do texto da mensagem antes de enviá-la para o campo de saída na MAP, garantindo uma apresentação visual consistente na interface.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    SETUP INFORMATION
                                                                  
         EVALUATE
         WHEN CDEMO-PGM-ENTER                                     
              SET  PROMPT-FOR-SEARCH-KEYS    TO
         WHEN TTUP-DETAILS-NOT-FETCHED                            
         WHEN TTUP-INVALID-SEARCH-KEYS                            
              SET PROMPT-FOR-SEARCH-KEYS     TO
         WHEN TTUP-DETAILS-NOT-FOUND                              
              SET PROMPT-CREATE-NEW-RECORD   TO
         WHEN TTUP-SHOW-DETAILS                                   
         WHEN TTUP-CHANGES-BACKED-OUT                             
         AND (TTUP-OLD-TTYP-TYPE    = LOW-VALUES                  
         OR   TTUP-OLD-TTYP-TYPE    = SPACES)                     
              SET  PROMPT-FOR-SEARCH-KEYS    TO
         WHEN TTUP-CHANGES-BACKED-OUT                             
         WHEN TTUP-CHANGES-NOT-OK                                 
              SET PROMPT-FOR-CHANGES         TO
         WHEN TTUP-CONFIRM-DELETE                                 
              SET PROMPT-DELETE-CONFIRM      TO
         WHEN TTUP-DELETE-FAILED                                  
              SET INFORM-FAILURE             TO
         WHEN TTUP-DELETE-DONE                                    
              SET CONFIRM-DELETE-SUCCESS     TO
         WHEN TTUP-CREATE-NEW-RECORD                              
              SET PROMPT-FOR-NEWDATA         TO
         WHEN TTUP-CHANGES-OK-NOT-CONFIRMED                       
              SET PROMPT-FOR-CONFIRMATION    TO
         WHEN TTUP-CHANGES-OKAYED-AND-DONE                        
              SET CONFIRM-UPDATE-SUCCESS     TO
         WHEN TTUP-CHANGES-OKAYED-LOCK-ERROR                      
              SET INFORM-FAILURE             TO
         WHEN TTUP-CHANGES-OKAYED-BUT-FAILED                      
              SET INFORM-FAILURE             TO
         WHEN WS-NO-INFO-MESSAGE                                  
             SET PROMPT-FOR-SEARCH-KEYS      TO
     END-EVALUATE                                                 
                                                                  
* Center justify the text                                         
*                                                                 
     COMPUTE WS-STRING-LEN =                                      
             FUNCTION LENGTH(                                     
                      FUNCTION TRIM(WS-INFO-MSG)                  
                            )                                     
     COMPUTE WS-STRING-MID =                                      
            (FUNCTION LENGTH(WS-INFO-MSG)                         
                          - WS-STRING-LEN) / 2 + 1                
     MOVE WS-INFO-MSG(1:WS-STRING-LEN)                            
       TO WS-STRING-OUT(WS-STRING-MID:                            
                        WS-STRING-LEN)                            
                                                                  
     MOVE WS-STRING-OUT                  TO INFOMSGO OF
                                                                  
     MOVE WS-RETURN-MSG                  TO ERRMSGO  OF
     .
```

</details>
 



 
 
### 3250-SETUP-INFOMSG-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1266-1268</code></span>
</div>
Parágrafo de saída que finaliza o processamento de mensagens informativas na tela 3250, liberando recursos e retornando o controle ao programa chamador após a exibição de informações ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3300-SETUP-SCREEN-ATTRS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1269-1363</code></span>
</div>
Parágrafo responsável por configurar os atributos de proteção e posicionamento do cursor na tela de gerenciamento de tipos de transação. Protege todos os campos inicialmente e, em seguida, desprotege campos específicos conforme o estado da aplicação (busca de detalhes, criação de novo registro, confirmação de alterações, etc.). Posiciona o cursor no campo apropriado baseado na situação atual e aplica formatação visual (cores, indicadores de erro) aos campos de código de tipo de transação e descrição conforme as validações e flags de status.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    PROTECT ALL
     PERFORM 3310-PROTECT-ALL-ATTRS                               
        THRU 3310-PROTECT-ALL-ATTRS-EXIT                          
                                                                  
*    UNPROTECT BASED ON
     EVALUATE
        WHEN TTUP-DETAILS-NOT-FETCHED                             
        WHEN TTUP-INVALID-SEARCH-KEYS                             
        WHEN TTUP-DETAILS-NOT-FOUND                               
        WHEN TTUP-CHANGES-BACKED-OUT                              
         AND (TTUP-OLD-TTYP-TYPE    = LOW-VALUES                  
         OR   TTUP-OLD-TTYP-TYPE    = SPACES)                     
*            Make Search Keys editable                            
             MOVE DFHBMFSE      TO TRTYPCDA OF
        WHEN TTUP-SHOW-DETAILS                                    
        WHEN TTUP-CHANGES-NOT-OK                                  
        WHEN TTUP-CREATE-NEW-RECORD                               
        WHEN TTUP-CHANGES-BACKED-OUT                              
             PERFORM 3320-UNPROTECT-FEW-ATTRS                     
                THRU 3320-UNPROTECT-FEW-ATTRS-EXIT                
        WHEN TTUP-CHANGES-OK-NOT-CONFIRMED                        
        WHEN TTUP-CHANGES-OKAYED-AND-DONE                         
        WHEN TTUP-DELETE-IN-PROGRESS                              
*            Keep all fields protected                            

        WHEN
             MOVE DFHBMFSE      TO TRTYPCDA OF
     END-EVALUATE                                                 
                                                                  
******************************************************************
*    POSITION CURSOR - ORDER BASED ON SCREEN
******************************************************************
     EVALUATE
        WHEN TTUP-DETAILS-NOT-FETCHED                             
        WHEN TTUP-DETAILS-NOT-FOUND                               
        WHEN TTUP-INVALID-SEARCH-KEYS                             
        WHEN FLG-TRANFILTER-NOT-OK                                
        WHEN FLG-TRANFILTER-BLANK                                 
        WHEN TTUP-CHANGES-OKAYED-AND-DONE                         
        WHEN TTUP-CHANGES-BACKED-OUT                              
         AND (TTUP-OLD-TTYP-TYPE    = LOW-VALUES                  
         OR   TTUP-OLD-TTYP-TYPE    = SPACES)                     
             MOVE -1             TO TRTYPCDL OF
*    Description                                                  
        WHEN TTUP-CREATE-NEW-RECORD                               
        WHEN NO-CHANGES-DETECTED                                  
        WHEN FLG-DESCRIPTION-NOT-OK                               
        WHEN FLG-DESCRIPTION-BLANK                                
        WHEN TTUP-CHANGES-MADE                                    
        WHEN TTUP-CHANGES-BACKED-OUT                              
        WHEN TTUP-SHOW-DETAILS                                    
            MOVE -1              TO TRTYDSCL OF
        WHEN
            MOVE -1              TO TRTYPCDL OF
      END-EVALUATE                                                
                                                                  
******************************************************************
*    SETUP
******************************************************************
*    Transaction Type code filer                                  
     IF FLG-TRANFILTER-NOT-OK                                     
     OR TTUP-DELETE-FAILED                                        
        MOVE DFHRED              TO TRTYPCDC OF
     END-IF                                                       
                                                                  
     IF  FLG-TRANFILTER-BLANK                                     
     AND CDEMO-PGM-REENTER                                        
         MOVE '*'                TO TRTYPCDO OF
         MOVE DFHRED             TO TRTYPCDC OF
     END-IF                                                       
                                                                  
     IF TTUP-DETAILS-NOT-FETCHED                                  
     OR TTUP-DETAILS-NOT-FOUND                                    
     OR TTUP-INVALID-SEARCH-KEYS                                  
     OR FLG-TRANFILTER-BLANK                                      
     OR FLG-TRANFILTER-NOT-OK                                     
        GO TO 3300-SETUP-SCREEN-ATTRS-EXIT                        


     END-IF                                                       
                                                                  
******************************************************************
*    Using Copy replacing to set attribs for remaining vars       
*    Write specific code only if rules differ                     
******************************************************************
                                                                  
*    Transaction Description Status                               
     COPY CSSETATY REPLACING                                      
       ==(TESTVAR1)== BY ==DESCRIPTION==                          
       ==(SCRNVAR2)== BY ==TRTYDSC==                              
       ==(MAPNAME3)== BY ==CTRTUPA== .                            
                                                                  
     .
```

</details>
 



 
 
### 3300-SETUP-SCREEN-ATTRS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1364-1367</code></span>
</div>
Parágrafo de encerramento que finaliza o processamento de configuração dos atributos de tela, marcando o ponto de saída da rotina de inicialização de apresentação visual da interface do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3310-PROTECT-ALL-ATTRS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1368-1372</code></span>
</div>
Parágrafo que aplica proteção de atributos a múltiplos campos de tela, movendo a constante DFHBMPRF (que representa o atributo de proteção BMS - Basic Mapping Support) para os campos de tipo de transação, tipo de dados e mensagem de informação, impedindo que o usuário modifique esses elementos na interface.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE DFHBMPRF              TO TRTYPCDA OF
                                   TRTYDSCA OF
                                   INFOMSGA OF
     .
```

</details>
 



 
 
### 3310-PROTECT-ALL-ATTRS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1373-1376</code></span>
</div>
Parágrafo de saída que finaliza o processamento de proteção de atributos, retornando o controle ao programa chamador após a conclusão das operações de salvaguarda de dados sensíveis da aplicação de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3320-UNPROTECT-FEW-ATTRS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1377-1381</code></span>
</div>
Parágrafo que desprotege atributos específicos de campos na tela, permitindo a edição de elementos da interface. Utiliza constantes DFHBMFSE e DFHBMPRF para remover proteções de exibição e mensagens, facilitando a interação do usuário com campos previamente bloqueados no mapa de tela.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE DFHBMFSE              TO TRTYDSCA OF
     MOVE DFHBMPRF              TO INFOMSGA OF
     .
```

</details>
 



 
 
### 3320-UNPROTECT-FEW-ATTRS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1382-1385</code></span>
</div>
Parágrafo de saída que desprotege um conjunto limitado de atributos de campo na tela, permitindo que o usuário interaja com elementos específicos da interface enquanto mantém outros campos protegidos. Utilizado em rotinas de controle de exibição para gerenciar a acessibilidade seletiva de componentes da GUI.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3390-SETUP-INFOMSG-ATTRS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1386-1392</code></span>
</div>
Configura os atributos de exibição da mensagem informativa na tela, alternando entre modo oculto (DFHBMDAR) e modo visível com destaque (DFHBMASB) conforme a presença de mensagens a serem apresentadas ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF  WS-NO-INFO-MESSAGE                                       
         MOVE DFHBMDAR           TO INFOMSGA OF

         MOVE DFHBMASB           TO INFOMSGA OF
     END-IF                                                       
     .
```

</details>
 



 
 
### 3390-SETUP-INFOMSG-ATTRS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1393-1396</code></span>
</div>
Parágrafo responsável pela configuração dos atributos de mensagens informativas relacionadas ao setup do dispositivo de armazenamento 3390, preparando as propriedades visuais e de formatação para exibição de mensagens no ambiente de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3391-SETUP-PFKEY-ATTRS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1397-1423</code></span>
</div>
Configura os atributos de exibição das teclas de função (PF keys) na tela, controlando quais botões aparecem habilitados ou desabilitados conforme o estado atual da aplicação. O parágrafo avalia as condições de negócio (como confirmação de exclusão, detalhes visíveis ou mudanças pendentes) e aplica os atributos visuais apropriados (DFHBMDAR para destacado, DFHBMASB para normal) a cada tecla de função, garantindo que apenas as operações válidas para o estado atual fiquem disponíveis ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Should reflect in 0001-CHECK-PFKEYS                          
*    Enter key                                                    
     IF TTUP-CONFIRM-DELETE                                       
        MOVE DFHBMDAR            TO FKEYSA   OF

        MOVE DFHBMASB            TO FKEYSA   OF
     END-IF                                                       
*    F4                                                           
     IF TTUP-SHOW-DETAILS                                         
     OR TTUP-CONFIRM-DELETE                                       
         MOVE DFHBMASB           TO FKEY04A  OF
     END-IF                                                       
*    F5                                                           
     IF TTUP-CHANGES-OK-NOT-CONFIRMED                             
     OR TTUP-DETAILS-NOT-FOUND                                    
         MOVE DFHBMASB           TO FKEY05A  OF
     END-IF                                                       
*    F12                                                          
     IF TTUP-CHANGES-OK-NOT-CONFIRMED                             
     OR TTUP-SHOW-DETAILS                                         
     OR TTUP-DETAILS-NOT-FOUND                                    
     OR TTUP-CONFIRM-DELETE                                       
     OR TTUP-CREATE-NEW-RECORD                                    
         MOVE DFHBMASB           TO FKEY12A  OF
     END-IF                                                       
     .
```

</details>
 



 
 
### 3391-SETUP-PFKEY-ATTRS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1424-1427</code></span>
</div>
Parágrafo responsável pela configuração dos atributos das teclas de função (PF keys) na aplicação. Este parágrafo estabelece as propriedades e comportamentos das teclas de função utilizadas na interface do usuário, permitindo a customização de como cada tecla de função se comporta durante a interação com as telas do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 3400-SEND-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1428-1441</code></span>
</div>
Envia a tela de gerenciamento de cartão de crédito para o terminal do usuário utilizando o comando CICS SEND MAP. O parágrafo prepara o nome do mapa e do mapset a serem transmitidos, carrega os dados da área de trabalho (CTRTUPAO) e captura o código de resposta da operação para tratamento de erros subsequente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LIT-THISMAPSET         TO CCARD-NEXT-MAPSET             
     MOVE LIT-THISMAP            TO CCARD-NEXT-MAP                
                                                                  
     EXEC CICS SEND MAP(CCARD-NEXT-MAP)                           
                    MAPSET(CCARD-NEXT-MAPSET)                     
                    FROM(CTRTUPAO)                                



                    RESP(WS-RESP-CD)                              
     END-EXEC                                                     
     .
```

</details>
 



 
 
### 3400-SEND-SCREEN-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1442-1446</code></span>
</div>
Parágrafo de encerramento que finaliza a exibição de telas e prepara o programa para saída. Responsável por limpar recursos e encerrar a sessão de interação com o usuário de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9000-READ-TRANTYPE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1447-1465</code></span>
</div>
Parágrafo responsável por inicializar os detalhes antigos da transação e recuperar o tipo de transação através de uma consulta. Valida se o filtro de transação foi aplicado corretamente e, em caso de sucesso, armazena os dados obtidos para processamento subsequente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INITIALIZE TTUP-OLD-DETAILS                                  
                                                                  
     SET  WS-NO-INFO-MESSAGE      TO
                                                                  
     PERFORM 9100-GET-TRANSACTION-TYPE                            
        THRU 9100-GET-TRANSACTION-TYPE-EXIT                       
                                                                  
     IF FLG-TRANFILTER-NOT-OK                                     
        GO TO 9000-READ-TRANTYPE-EXIT                             
     END-IF                                                       
                                                                  
                                                                  
     PERFORM 9500-STORE-FETCHED-DATA                              
        THRU 9500-STORE-FETCHED-DATA-EXIT                         
     .
```

</details>
 



 
 
### 9000-READ-TRANTYPE-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1466-1468</code></span>
</div>
Parágrafo de saída utilizado para encerrar o processamento de leitura do tipo de transação, retornando o controle ao programa chamador após a conclusão da validação e interpretação do tipo de transação processado.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9100-GET-TRANSACTION-TYPE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1469-1511</code></span>
</div>
Parágrafo responsável por recuperar informações de tipo de transação do banco de dados através de consulta SQL. Executa uma busca na tabela TRANSACTION_TYPE utilizando o tipo de transação fornecido como critério, retornando a descrição correspondente. Trata diferentes cenários de resultado: sucesso na localização, registro não encontrado (SQLCODE +100) e erros de acesso ao banco de dados (SQLCODE negativo), definindo flags e mensagens de erro apropriadas para cada situação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Read the Card file. Access via alternate index
*                                                                 
     MOVE TTUP-NEW-TTYP-TYPE TO DCL-TR-TYPE                       
                                                                  
     EXEC SQL                                                     
          SELECT TR_TYPE                                          
                ,TR_DESCRIPTION                                   
            INTO :DCL-TR-TYPE                                     
                ,:DCL-TR-DESCRIPTION                              
            FROM CARDDEMO.TRANSACTION_TYPE                        
           WHERE TR_TYPE = :DCL-TR-TYPE                           
     END-EXEC                                                     
                                                                  
     MOVE SQLCODE                            TO WS-DISP-SQLCODE   
                                                                  
     EVALUATE
         WHEN SQLCODE =
            SET FOUND-TRANTYPE-IN-TABLE     TO
         WHEN SQLCODE = +100                                      
            SET INPUT-ERROR                 TO
            SET FLG-TRANFILTER-NOT-OK       TO
            IF WS-RETURN-MSG-OFF                                  
              SET WS-RECORD-NOT-FOUND       TO
            END-IF                                                
         WHEN SQLCODE < 0                                         
            SET INPUT-ERROR                 TO
            SET FLG-TRANFILTER-NOT-OK       TO
            IF WS-RETURN-MSG-OFF                                  

              'Error accessing:'                                  
              ' TRANSACTION_TYPE table. SQLCODE:'                 
              WS-DISP-SQLCODE                                     
              ':'                                                 
              SQLERRM OF
              DELIMITED BY
              INTO WS-RETURN-MSG                                  
              END-STRING                                          
            END-IF                                                
     END-EVALUATE                                                 

     .
```

</details>
 



 
 
### 9100-GET-TRANSACTION-TYPE-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1512-1516</code></span>
</div>
Parágrafo de saída que encerra o processamento de obtenção do tipo de transação, retornando o controle ao programa chamador após a conclusão da lógica de identificação e classificação do tipo de transação no sistema de gerenciamento de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9500-STORE-FETCHED-DATA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1517-1527</code></span>
</div>
Armazena os dados de transação recuperados do banco de dados na estrutura de trabalho TTUP-OLD-DETAILS. O parágrafo inicializa a estrutura e popula os campos de tipo de transação (tipo e descrição) a partir das variáveis DCL-TR-TYPE e DCL-TR-DESCRIPTION-TEXT, preparando os dados para processamento subsequente ou comparação com valores atualizados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INITIALIZE TTUP-OLD-DETAILS                                  
******************************************************************
*    Transaction Type data                                        
******************************************************************
     MOVE DCL-TR-TYPE         TO TTUP-OLD-TTYP-TYPE               
     MOVE DCL-TR-DESCRIPTION-TEXT(1: DCL-TR-DESCRIPTION-LEN)      
                              TO TTUP-OLD-TTYP-TYPE-DESC          
                                                                  
     .
```

</details>
 



 
 
### 9500-STORE-FETCHED-DATA-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1528-1530</code></span>
</div>
Ponto de saída do procedimento que armazena dados obtidos durante o processamento de transações de cartão de crédito. Este parágrafo marca o encerramento da lógica de persistência de dados, permitindo retorno controlado ao fluxo principal da aplicação após a conclusão das operações de armazenamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9600-WRITE-PROCESSING
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1531-1592</code></span>
</div>
Parágrafo responsável por processar a atualização de um tipo de transação no banco de dados. Realiza a atualização da descrição do tipo de transação na tabela TRANSACTION_TYPE através de SQL dinâmico, seguida pela avaliação do SQLCODE para determinar o sucesso da operação. Trata diferentes cenários de resultado, incluindo sucesso (com SYNCPOINT), registro não encontrado (disparando inserção), conflitos de lock (-911) e erros gerais, definindo flags de status apropriadas para comunicar o resultado ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
***************************************************************** 
* Update Transaction Type *                                       
***************************************************************** 
*    Issue Update                                                 
*                                                                 
     MOVE TTUP-NEW-TTYP-TYPE TO DCL-TR-TYPE                       
     MOVE FUNCTION TRIM(TTUP-NEW-TTYP-TYPE-DESC)                  
                             TO DCL-TR-DESCRIPTION-TEXT           
     COMPUTE DCL-TR-DESCRIPTION-LEN                               
      = FUNCTION LENGTH(TTUP-NEW-TTYP-TYPE-DESC)                  
                                                                  
     EXEC SQL                                                     
          UPDATE CARDDEMO.TRANSACTION_TYPE                        
             SET TR_DESCRIPTION = :DCL-TR-DESCRIPTION             
           WHERE TR_TYPE = :DCL-TR-TYPE                           
     END-EXEC                                                     
                                                                  
***************************************************************** 
* Did Transaction Type update succeed ?  *                        
***************************************************************** 
     MOVE SQLCODE                       TO WS-DISP-SQLCODE        
                                                                  
     EVALUATE
         WHEN SQLCODE =
            EXEC CICS SYNCPOINT END-EXEC                          
         WHEN SQLCODE = +100                                      
            PERFORM 9700-INSERT-RECORD                            
               THRU 9700-INSERT-RECORD-EXIT                       
         WHEN SQLCODE = -911                                      
            SET INPUT-ERROR                    TO
            IF  WS-RETURN-MSG-OFF                                 
                SET COULD-NOT-LOCK-REC-FOR-UPDATE                 
                                               TO
            END-IF                                                
         WHEN SQLCODE < 0                                         
            SET TABLE-UPDATE-FAILED            TO

              'Error updating:'                                   
              ' TRANSACTION_TYPE Table. SQLCODE:'                 
              WS-DISP-SQLCODE                                     
              ':'                                                 
              SQLERRM OF
              DELIMITED BY
              INTO WS-RETURN-MSG                                  
              END-STRING                                          
     END-EVALUATE                                                 
                                                                  
     EVALUATE
        WHEN COULD-NOT-LOCK-REC-FOR-UPDATE                        
             SET TTUP-CHANGES-OKAYED-LOCK-ERROR TO
        WHEN TABLE-UPDATE-FAILED                                  
             SET TTUP-CHANGES-OKAYED-BUT-FAILED TO
        WHEN DATA-WAS-CHANGED-BEFORE-UPDATE                       
             SET TTUP-SHOW-DETAILS              TO
        WHEN
           SET TTUP-CHANGES-OKAYED-AND-DONE     TO
     END-EVALUATE                                                 
                                                                  

     .
```

</details>
 



 
 
### 9600-WRITE-PROCESSING-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1593-1595</code></span>
</div>
Parágrafo de saída do processamento de escrita que marca o ponto de encerramento da rotina de processamento de registros. Serve como ponto de retorno para o fluxo de controle após a conclusão das operações de gravação de dados no sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9700-INSERT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1596-1620</code></span>
</div>
Insere um novo registro de tipo de transação na tabela CARDDEMO.TRANSACTION_TYPE com o tipo e descrição fornecidos. Após a execução do INSERT, valida o SQLCODE: se bem-sucedido, executa um SYNCPOINT CICS para confirmar a transação; caso contrário, constrói uma mensagem de erro contendo o código SQL e a descrição do erro (SQLERRM) e desvia para o tratamento de saída.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC SQL                                                     
          INSERT INTO CARDDEMO.TRANSACTION_TYPE                   
                     (TR_TYPE, TR_DESCRIPTION)                    
             VALUES ( :DCL-TR-TYPE                                
                     ,:DCL-TR-DESCRIPTION)                        
     END-EXEC                                                     
                                                                  
     EVALUATE
         WHEN SQLCODE =
            EXEC CICS SYNCPOINT END-EXEC                          
         WHEN
            SET TABLE-UPDATE-FAILED            TO

              'Error inserting record into:'                      
              ' TRANSACTION_TYPE Table. SQLCODE:'                 
              WS-DISP-SQLCODE                                     
              ':'                                                 
              SQLERRM OF
              DELIMITED BY
              INTO WS-RETURN-MSG                                  
              END-STRING                                          
            GO TO 9700-INSERT-RECORD-EXIT                         
     END-EVALUATE                                                 
     .
```

</details>
 



 
 
### 9700-INSERT-RECORD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1621-1623</code></span>
</div>
Ponto de saída do procedimento de inserção de registros, utilizado para finalizar o processamento e retornar o controle ao programa chamador após a conclusão da operação de inserção de dados no sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9800-DELETE-PROCESSING
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1624-1663</code></span>
</div>
Parágrafo responsável por processar a exclusão de registros de tipo de transação do banco de dados. Executa um comando DELETE SQL contra a tabela TRANSACTION_TYPE e avalia o resultado através do SQLCODE, tratando cenários de sucesso (sincronizando o ponto de confirmação), violação de integridade referencial (SQLCODE -532) e outros erros, populando mensagens de retorno apropriadas para cada situação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE TTUP-OLD-TTYP-TYPE TO DCL-TR-TYPE                       
                                                                  
     EXEC SQL                                                     
          DELETE FROM CARDDEMO.TRANSACTION_TYPE                   
           WHERE TR_TYPE = :DCL-TR-TYPE                           
     END-EXEC                                                     
                                                                  
     MOVE SQLCODE                             TO WS-DISP-SQLCODE  
                                                                  
     EVALUATE
         WHEN SQLCODE =
            SET TTUP-DELETE-DONE              TO
            EXEC CICS SYNCPOINT END-EXEC                          
         WHEN SQLCODE = -532                                      
            SET RECORD-DELETE-FAILED          TO

              'Please delete associated child records first:'     
              'SQLCODE :'                                         
              WS-DISP-SQLCODE                                     
              ':'                                                 
              SQLERRM OF
              SQLERRM OF
              DELIMITED BY
              INTO WS-RETURN-MSG                                  
              END-STRING                                          
         WHEN
            SET RECORD-DELETE-FAILED          TO
            SET TTUP-DELETE-FAILED            TO

              'Delete failed with message:'                       
              'SQLCODE :'                                         
              WS-DISP-SQLCODE                                     
              ':'                                                 
              SQLERRM OF
              DELIMITED BY
              INTO WS-RETURN-MSG                                  
              END-STRING                                          
     END-EVALUATE                                                 
     .
```

</details>
 



 
 
### 9800-DELETE-PROCESSING-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1664-1674</code></span>
</div>
Parágrafo responsável por processar a saída da operação de exclusão, armazenando a tecla de função (PFKey) pressionada pelo usuário através de um módulo compartilhado de tratamento de entrada. Este código é executado como ponto de saída comum para operações de deleção, garantindo o registro consistente das ações do usuário no sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.                                                            
                                                                  
******************************************************************
*Common code to store PFKey                                       
******************************************************************
 COPY 'CSSTRPFY'                                                  
     .
```

</details>
 



 
 
### ABEND-ROUTINE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1675-1698</code></span>
</div>
Rotina de tratamento de erros críticos que captura e registra condições de encerramento anormal (ABEND) no sistema CICS. Quando acionada, a rotina valida a mensagem de erro, identifica o programa culpado, registra os dados do ABEND através de uma transação CICS e finaliza a execução com um código de erro padronizado (9999), garantindo que falhas inesperadas sejam devidamente documentadas antes do encerramento da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF ABEND-MSG EQUAL LOW-VALUES                                
        MOVE 'UNEXPECTED ABEND OCCURRED.' TO ABEND-MSG            
     END-IF                                                       
                                                                  
     MOVE LIT-THISPGM       TO ABEND-CULPRIT                      
     MOVE '9999'            TO ABEND-CODE                         
                                                                  
     EXEC CICS
                      FROM (ABEND-DATA)                           
                      LENGTH(LENGTH OF ABEND-DATA)                


     END-EXEC                                                     
                                                                  
     EXEC CICS HANDLE

     END-EXEC                                                     
                                                                  
     EXEC CICS
          ABCODE(ABEND-CODE)                                      
     END-EXEC                                                     
     .
```

</details>
 



 
 
### ABEND-ROUTINE-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUPC.cbl:1699-1701</code></span>
</div>
Parágrafo de encerramento que finaliza a execução do programa após tratamento de erros críticos. Responsável por garantir a limpeza de recursos e o encerramento controlado da aplicação quando condições de abend (abnormal end) são detectadas no sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 
 
 





 
 
 
 
 
 
 

 