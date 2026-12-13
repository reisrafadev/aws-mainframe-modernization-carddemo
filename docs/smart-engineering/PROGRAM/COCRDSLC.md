# COCRDSLC
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:1-887</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
O programa COCRDSLC é um componente de lógica de negócio que processa requisições de detalhes de cartões de crédito dentro do sistema de gerenciamento de cartões CardDemo. Ele valida os critérios de entrada (número de conta e número de cartão), realiza buscas no arquivo de dados de cartões utilizando índices de acesso, e retorna os detalhes do cartão solicitado para exibição na interface CICS. O programa implementa tratamento de erros para operações de arquivo, validação de entrada e navegação entre transações, permitindo que usuários consultem informações específicas de cartões de crédito associados a contas.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CSUSR01Y" class="badge">CSUSR01Y</a>

  <a href="/COPYBOOK/CVCRD01Y" class="badge">CVCRD01Y</a>

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/COPYBOOK/COCRDLI" class="badge">COCRDLI</a>

  <a href="/COPYBOOK/CVCUS01Y" class="badge">CVCUS01Y</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/COPYBOOK/CSSTRPFY" class="badge">CSSTRPFY</a>

  <a href="/COPYBOOK/COCRDSL" class="badge">COCRDSL</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/COPYBOOK/COMEN01" class="badge">COMEN01</a>

  <a href="/COPYBOOK/CSMSG02Y" class="badge">CSMSG02Y</a>

  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>

  <a href="/COPYBOOK/CVACT02Y" class="badge">CVACT02Y</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:30-30</code></span>
</div>
Seção de configuração de entrada e saída que define os arquivos e dispositivos utilizados pelo programa, estabelecendo a interface entre o programa COBOL e os recursos de I/O do sistema operacional mainframe.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
```

</details>
 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:33-238</code></span>
</div>
A seção de armazenamento de trabalho que define todas as variáveis locais necessárias para o programa de seleção de cartões de crédito. Contém estruturas para processamento CICS (códigos de resposta e transação), validação de entrada (flags para conta e cartão), construção de mensagens de saída, manipulação de arquivos de dados de cartões, e inclusão de copybooks padrão da IBM e da aplicação para layouts de tela, estruturas de dados e variáveis comuns do sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WORKING-STORAGE SECTION.                                                 
       01  WS-MISC-STORAGE.                                                     
      ******************************************************************        
      * General CICS related                                                    
      ******************************************************************        
         05 WS-CICS-PROCESSNG-VARS.                                             
            07 WS-RESP-CD                          PIC S9(09) COMP              
                                                   VALUE ZEROS.                 
            07 WS-REAS-CD                          PIC S9(09) COMP              
                                                   VALUE ZEROS.                 
            07 WS-TRANID                           PIC X(4)                     
                                                   VALUE SPACES.                
      ******************************************************************        
      *      Input edits                                                        
      ******************************************************************        
                                                                                
         05  WS-INPUT-FLAG                         PIC X(1).                    
           88  INPUT-OK                            VALUE '0'.                   
           88  INPUT-ERROR                         VALUE '1'.                   
           88  INPUT-PENDING                       VALUE LOW-VALUES.            
         05  WS-EDIT-ACCT-FLAG                     PIC X(1).                    
           88  FLG-ACCTFILTER-NOT-OK               VALUE '0'.                   
           88  FLG-ACCTFILTER-ISVALID              VALUE '1'.                   
           88  FLG-ACCTFILTER-BLANK                VALUE ' '.                   
         05  WS-EDIT-CARD-FLAG                     PIC X(1).                    
           88  FLG-CARDFILTER-NOT-OK               VALUE '0'.                   
           88  FLG-CARDFILTER-ISVALID             VALUE '1'.                    
           88  FLG-CARDFILTER-BLANK                VALUE ' '.                   
         05  WS-RETURN-FLAG                        PIC X(1).                    
           88  WS-RETURN-FLAG-OFF                  VALUE LOW-VALUES.            
           88  WS-RETURN-FLAG-ON                   VALUE '1'.                   
         05  WS-PFK-FLAG                           PIC X(1).                    
           88  PFK-VALID                           VALUE '0'.                   
           88  PFK-INVALID                         VALUE '1'.                   
      ******************************************************************        
      * Output edits                                                            
      ******************************************************************        
         05 CICS-OUTPUT-EDIT-VARS.                                              
           10  CARD-ACCT-ID-X                      PIC X(11).                   
           10  CARD-ACCT-ID-N REDEFINES CARD-ACCT-ID-X                          
                                                   PIC 9(11).                   
           10  CARD-CVV-CD-X                       PIC X(03).                   
           10  CARD-CVV-CD-N REDEFINES  CARD-CVV-CD-X                           
                                                   PIC 9(03).                   
           10  CARD-CARD-NUM-X                     PIC X(16).                   
           10  CARD-CARD-NUM-N REDEFINES  CARD-CARD-NUM-X                       
                                                   PIC 9(16).                   
           10  CARD-NAME-EMBOSSED-X                PIC X(50).                   
           10  CARD-STATUS-X                       PIC X.                       
           10  CARD-EXPIRAION-DATE-X               PIC X(10).                   
           10  FILLER REDEFINES CARD-EXPIRAION-DATE-X.                          
               20 CARD-EXPIRY-YEAR                 PIC X(4).                    
               20 FILLER                           PIC X(1).                    
               20 CARD-EXPIRY-MONTH                PIC X(2).                    
               20 FILLER                           PIC X(1).                    
               20 CARD-EXPIRY-DAY                  PIC X(2).                    
           10  CARD-EXPIRAION-DATE-N REDEFINES                                  
               CARD-EXPIRAION-DATE-X               PIC 9(10).                   
                                                                                
      ******************************************************************        
      *      File and data Handling                                             
      ******************************************************************        
         05  WS-CARD-RID.                                                       
           10  WS-CARD-RID-CARDNUM                 PIC X(16).                   
           10  WS-CARD-RID-ACCT-ID                 PIC 9(11).                   
           10  WS-CARD-RID-ACCT-ID-X REDEFINES                                  
                  WS-CARD-RID-ACCT-ID              PIC X(11).                   
         05  WS-FILE-ERROR-MESSAGE.                                             
           10  FILLER                              PIC X(12)                    
                                                   VALUE 'File Error: '.        
           10  ERROR-OPNAME                        PIC X(8)                     
                                                   VALUE SPACES.                
           10  FILLER                              PIC X(4)                     
                                                   VALUE ' on '.                
           10  ERROR-FILE                          PIC X(9)                     
                                                   VALUE SPACES.                
           10  FILLER                              PIC X(15)                    
                                                   VALUE                        
                                                   ' returned RESP '.           
           10  ERROR-RESP                          PIC X(10)                    
                                                   VALUE SPACES.                
           10  FILLER                              PIC X(7)                     
                                                   VALUE ',RESP2 '.             
           10  ERROR-RESP2                         PIC X(10)                    
                                                   VALUE SPACES.                
          10  FILLER                               PIC X(5)                     
                                                   VALUE SPACES.                
      ******************************************************************        
      *      Output Message Construction                                        
      ******************************************************************        
         05  WS-LONG-MSG                           PIC X(500).                  
         05  WS-INFO-MSG                           PIC X(40).                   
           88  WS-NO-INFO-MESSAGE                 VALUES                        
                                                  SPACES LOW-VALUES.            
           88  FOUND-CARDS-FOR-ACCOUNT             VALUE                        
               '   Displaying requested details'.                               
           88  WS-PROMPT-FOR-INPUT                 VALUE                        
               'Please enter Account and Card Number'.                          
                                                                                
         05  WS-RETURN-MSG                         PIC X(75).                   
           88  WS-RETURN-MSG-OFF                   VALUE SPACES.                
           88  WS-EXIT-MESSAGE                     VALUE                        
               'PF03 pressed.Exiting              '.                            
           88  WS-PROMPT-FOR-ACCT                  VALUE                        
               'Account number not provided'.                                   
           88  WS-PROMPT-FOR-CARD                  VALUE                        
               'Card number not provided'.                                      
           88  NO-SEARCH-CRITERIA-RECEIVED         VALUE                        
               'No input received'.                                             
           88  SEARCHED-ACCT-ZEROES                VALUE                        
               'Account number must be a non zero 11 digit number'.             
           88  SEARCHED-ACCT-NOT-NUMERIC           VALUE                        
               'Account number must be a non zero 11 digit number'.             
           88  SEARCHED-CARD-NOT-NUMERIC           VALUE                        
               'Card number if supplied must be a 16 digit number'.             
                                                                                
           88  DID-NOT-FIND-ACCT-IN-CARDXREF       VALUE                        
               'Did not find this account in cards database'.                   
           88  DID-NOT-FIND-ACCTCARD-COMBO         VALUE                        
               'Did not find cards for this search condition'.                  
           88  XREF-READ-ERROR                     VALUE                        
               'Error reading Card Data File'.                                  
           88  CODING-TO-BE-DONE                   VALUE                        
               'Looks Good.... so far'.                                         
      ******************************************************************        
      *      Literals and Constants                                             
      ******************************************************************        
       01 WS-LITERALS.                                                          
          05 LIT-THISPGM                           PIC X(8)                     
                                                   VALUE 'COCRDSLC'.            
          05 LIT-THISTRANID                        PIC X(4)                     
                                                   VALUE 'CCDL'.                
          05 LIT-THISMAPSET                        PIC X(8)                     
                                                   VALUE 'COCRDSL '.            
          05 LIT-THISMAP                           PIC X(7)                     
                                                   VALUE 'CCRDSLA'.             
          05 LIT-CCLISTPGM                         PIC X(8)                     
                                                   VALUE 'COCRDLIC'.            
          05 LIT-CCLISTTRANID                      PIC X(4)                     
                                                   VALUE 'CCLI'.                
          05 LIT-CCLISTMAPSET                      PIC X(7)                     
                                                   VALUE 'COCRDLI'.             
          05 LIT-CCLISTMAP                         PIC X(7)                     
                                                   VALUE 'CCRDSLA'.             
          05 LIT-MENUPGM                           PIC X(8)                     
                                                   VALUE 'COMEN01C'.            
          05 LIT-MENUTRANID                        PIC X(4)                     
                                                   VALUE 'CM00'.                
          05 LIT-MENUMAPSET                        PIC X(7)                     
                                                   VALUE 'COMEN01'.             
          05 LIT-MENUMAP                           PIC X(7)                     
                                                   VALUE 'COMEN1A'.             
          05 LIT-CARDFILENAME                      PIC X(8)                     
                                                   VALUE 'CARDDAT '.            
          05 LIT-CARDFILENAME-ACCT-PATH            PIC X(8)                     
                                                   VALUE 'CARDAIX '.            
      ******************************************************************        
      *Other common working storage Variables                                   
      ******************************************************************        
       COPY CVCRD01Y.                                                           
                                                                                
      ******************************************************************        
      *Application Commmarea Copybook                                           
       COPY COCOM01Y.                                                           
                                                                                
       01 WS-THIS-PROGCOMMAREA.                                                 
          05 CA-CALL-CONTEXT.                                                   
             10 CA-FROM-PROGRAM                    PIC X(08).                   
             10 CA-FROM-TRANID                     PIC X(04).                   
                                                                                
       01  WS-COMMAREA                             PIC X(2000).                 
                                                                                
      *IBM SUPPLIED COPYBOOKS                                                   
       COPY DFHBMSCA.                                                           
       COPY DFHAID.                                                             
                                                                                
      *COMMON COPYBOOKS                                                         
      *Screen Titles                                                            
       COPY COTTL01Y.                                                           
      *Credit Card Search Screen Layout                                         
       COPY COCRDSL.                                                            
                                                                                
      *Current Date                                                             
       COPY CSDAT01Y.                                                           
                                                                                
      *Common Messages                                                          
       COPY CSMSG01Y.                                                           
                                                                                
      *Abend Variables                                                          
       COPY CSMSG02Y.                                                           
                                                                                
      *Signed on user data                                                      
       COPY CSUSR01Y.                                                           
                                                                                
      *Dataset layouts                                                          
      *ACCOUNT RECORD LAYOUT                                                    
      *COPY CVACT01Y.                                                           
                                                                                
      *CARD RECORD LAYOUT                                                       
       COPY CVACT02Y.                                                           
                                                                                
      *CARD XREF LAYOUT                                                         
      *COPY CVACT03Y.                                                           
                                                                                
      *CUSTOMER LAYOUT                                                          
       COPY CVCUS01Y.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:238-243</code></span>
</div>
A seção de ligação que define a área de comunicação entre programas CICS (DFHCOMMAREA). Funciona como interface de passagem de dados entre o programa atual e outros programas ou transações CICS, permitindo a transferência de informações através de um buffer de tamanho variável (até 32.767 bytes) conforme determinado pelo comprimento efetivo da área de comunicação (EIBCALEN).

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
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:248-393</code></span>
</div>
Parágrafo principal que inicializa o programa de consulta de cartões de crédito, configurando tratamento de erros CICS, gerenciando a área de trabalho e a comunicação entre programas. Processa a entrada do usuário através de teclas de função (PF3 para sair, Enter para confirmar), validando o contexto de chamada e direcionando o fluxo para leitura de dados, processamento de entrada ou exibição de tela conforme apropriado. Implementa navegação entre programas via XCTL, mantendo rastreabilidade de origem e destino através da COMMAREA compartilhada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS HANDLE ABEND                                               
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
           SET WS-RETURN-MSG-OFF  TO TRUE                                       
      *****************************************************************         
      * Store passed data if  any                *                              
      *****************************************************************         
           IF EIBCALEN IS EQUAL TO 0                                            
               OR (CDEMO-FROM-PROGRAM = LIT-MENUPGM
               AND NOT CDEMO-PGM-REENTER)                               
              INITIALIZE CARDDEMO-COMMAREA                                      
                         WS-THIS-PROGCOMMAREA                                   
           ELSE                                                                 
              MOVE DFHCOMMAREA (1:LENGTH OF CARDDEMO-COMMAREA)  TO              
                                CARDDEMO-COMMAREA                               
              MOVE DFHCOMMAREA(LENGTH OF CARDDEMO-COMMAREA + 1:                 
                               LENGTH OF WS-THIS-PROGCOMMAREA ) TO              
                                WS-THIS-PROGCOMMAREA                            
           END-IF                                                               
      *****************************************************************         
      * Remap PFkeys as needed.                                                 
      * Store the Mapped PF Key                                                 
      *****************************************************************         
           PERFORM YYYY-STORE-PFKEY                                             
              THRU YYYY-STORE-PFKEY-EXIT                                        
      *****************************************************************         
      * Check the AID to see if its valid at this point               *         
      * F3 - Exit                                                               
      * Enter show screen again                                                 
      *****************************************************************         
           SET PFK-INVALID TO TRUE                                              
           IF CCARD-AID-ENTER OR                                                
              CCARD-AID-PFK03                                                   
              SET PFK-VALID TO TRUE                                             
           END-IF                                                               
                                                                                
           IF PFK-INVALID                                                       
              SET CCARD-AID-ENTER TO TRUE                                       
           END-IF                                                               
                                                                                
      *****************************************************************         
      * Decide what to do based on inputs received                              
      *****************************************************************         
           EVALUATE TRUE                                                        
              WHEN CCARD-AID-PFK03                                              
      ******************************************************************        
      *            XCTL TO CALLING PROGRAM OR MAIN MENU                         
      ******************************************************************        
                   IF CDEMO-FROM-TRANID    EQUAL LOW-VALUES                     
                   OR CDEMO-FROM-TRANID    EQUAL SPACES                         
                      MOVE LIT-MENUTRANID  TO CDEMO-TO-TRANID                   
                   ELSE                                                         
                      MOVE CDEMO-FROM-TRANID  TO CDEMO-TO-TRANID                
                   END-IF                                                       
                                                                                
                   IF CDEMO-FROM-PROGRAM   EQUAL LOW-VALUES                     
                   OR CDEMO-FROM-PROGRAM   EQUAL SPACES                         
                      MOVE LIT-MENUPGM     TO CDEMO-TO-PROGRAM                  
                   ELSE                                                         
                      MOVE CDEMO-FROM-PROGRAM TO CDEMO-TO-PROGRAM               
                   END-IF                                                       
                                                                                
                   MOVE LIT-THISTRANID     TO CDEMO-FROM-TRANID                 
                   MOVE LIT-THISPGM        TO CDEMO-FROM-PROGRAM                
                                                                                
                   SET  CDEMO-USRTYP-USER  TO TRUE                              
                   SET  CDEMO-PGM-ENTER    TO TRUE                              
                   MOVE LIT-THISMAPSET     TO CDEMO-LAST-MAPSET                 
                   MOVE LIT-THISMAP        TO CDEMO-LAST-MAP                    
      *                                                                         
                   EXEC CICS XCTL                                               
                             PROGRAM (CDEMO-TO-PROGRAM)                         
                             COMMAREA(CARDDEMO-COMMAREA)                        
                   END-EXEC                                                     
      ******************************************************************        
      *            COMING FROM CREDIT CARD LIST SCREEN                          
      *            SELECTION CRITERIA ALREADY VALIDATED                         
      ******************************************************************        
              WHEN CDEMO-PGM-ENTER                                              
               AND CDEMO-FROM-PROGRAM  EQUAL LIT-CCLISTPGM                      
                   SET INPUT-OK TO TRUE                                         
                   MOVE CDEMO-ACCT-ID       TO CC-ACCT-ID-N                     
                   MOVE CDEMO-CARD-NUM      TO CC-CARD-NUM-N                    
                   PERFORM 9000-READ-DATA                                       
                      THRU 9000-READ-DATA-EXIT                                  
                   PERFORM 1000-SEND-MAP                                        
                     THRU 1000-SEND-MAP-EXIT                                    
                   GO TO COMMON-RETURN                                          
              WHEN CDEMO-PGM-ENTER                                              
      ******************************************************************        
      *            COMING FROM SOME OTHER CONTEXT                               
      *            SELECTION CRITERIA TO BE GATHERED                            
      ******************************************************************        
                   PERFORM 1000-SEND-MAP THRU                                   
                           1000-SEND-MAP-EXIT                                   
                   GO TO COMMON-RETURN                                          
              WHEN CDEMO-PGM-REENTER                                            
                   PERFORM 2000-PROCESS-INPUTS                                  
                      THRU 2000-PROCESS-INPUTS-EXIT                             
                   IF INPUT-ERROR                                               
                      PERFORM 1000-SEND-MAP                                     
                         THRU 1000-SEND-MAP-EXIT                                
                      GO TO COMMON-RETURN                                       
                   ELSE                                                         
                      PERFORM 9000-READ-DATA                                    
                         THRU 9000-READ-DATA-EXIT                               
                      PERFORM 1000-SEND-MAP                                     
                         THRU 1000-SEND-MAP-EXIT                                
                      GO TO COMMON-RETURN                                       
                                                                                
                   END-IF                                                       
                                                                                
              WHEN OTHER                                                        
                   MOVE LIT-THISPGM    TO ABEND-CULPRIT                         
                   MOVE '0001'         TO ABEND-CODE                            
                   MOVE SPACES         TO ABEND-REASON                          
                   MOVE 'UNEXPECTED DATA SCENARIO'                              
                                       TO WS-RETURN-MSG                         
                   PERFORM SEND-PLAIN-TEXT                                      
                      THRU SEND-PLAIN-TEXT-EXIT                                 
           END-EVALUATE                                                         
                                                                                
                                                                                
      * If we had an error setup error message that slipped through             
      * Display and return                                                      
           IF INPUT-ERROR                                                       
              MOVE WS-RETURN-MSG  TO CCARD-ERROR-MSG                            
              PERFORM 1000-SEND-MAP                                             
                 THRU 1000-SEND-MAP-EXIT                                        
              GO TO COMMON-RETURN                                               
           END-IF                                                               
           .
```

</details>
 



 
 
### COMMON-RETURN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:394-407</code></span>
</div>
Rotina responsável por preparar e retornar o controle ao CICS com a mensagem de erro e dados de contexto. Copia a mensagem de retorno para a área de erro da estrutura de dados, consolida a COMMAREA com informações do programa atual e executa o comando CICS RETURN para transferir o controle de volta à transação, mantendo o estado da aplicação através da COMMAREA.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE WS-RETURN-MSG     TO CCARD-ERROR-MSG                            
                                                                                
           MOVE  CARDDEMO-COMMAREA    TO WS-COMMAREA                            
           MOVE  WS-THIS-PROGCOMMAREA TO                                        
                  WS-COMMAREA(LENGTH OF CARDDEMO-COMMAREA + 1:                  
                               LENGTH OF WS-THIS-PROGCOMMAREA )                 
                                                                                
           EXEC CICS RETURN                                                     
                TRANSID (LIT-THISTRANID)                                        
                COMMAREA (WS-COMMAREA)                                          
                LENGTH(LENGTH OF WS-COMMAREA)                                   
           END-EXEC                                                             
           .
```

</details>
 



 
 
### 0000-MAIN-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:408-411</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo a saída controlada da divisão PROCEDURE e retorno ao sistema operacional.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 1000-SEND-MAP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:412-422</code></span>
</div>
Parágrafo responsável pela orquestração do envio de telas para o usuário. Coordena a sequência de inicialização da tela, configuração de variáveis de dados, aplicação de atributos visuais e transmissão da MAP para o terminal, garantindo que todos os componentes da interface sejam preparados corretamente antes da exibição.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM 1100-SCREEN-INIT                                             
              THRU 1100-SCREEN-INIT-EXIT                                        
           PERFORM 1200-SETUP-SCREEN-VARS                                       
              THRU 1200-SETUP-SCREEN-VARS-EXIT                                  
           PERFORM 1300-SETUP-SCREEN-ATTRS                                      
              THRU 1300-SETUP-SCREEN-ATTRS-EXIT                                 
           PERFORM 1400-SEND-SCREEN                                             
              THRU 1400-SEND-SCREEN-EXIT                                        
           .
```

</details>
 



 
 
### 1000-SEND-MAP-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:423-426</code></span>
</div>
Parágrafo de saída que encerra o fluxo de processamento após o envio de uma MAP (tela) para o usuário, retornando o controle ao programa chamador ou finalizando a transação CICS.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 1100-SCREEN-INIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:427-452</code></span>
</div>
Inicializa a tela de gerenciamento de cartões de crédito limpando todos os campos e preenchendo informações de cabeçalho, incluindo títulos, identificadores de transação e programa, além de data e hora atual formatadas. Este parágrafo prepara a MAP CCRDSLAO para exibição ao usuário, garantindo que todos os campos de controle e timestamp estejam atualizados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LOW-VALUES TO CCRDSLAO                                          
                                                                                
           MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA                       
                                                                                
           MOVE CCDA-TITLE01           TO TITLE01O OF CCRDSLAO                  
           MOVE CCDA-TITLE02           TO TITLE02O OF CCRDSLAO                  
           MOVE LIT-THISTRANID         TO TRNNAMEO OF CCRDSLAO                  
           MOVE LIT-THISPGM            TO PGMNAMEO OF CCRDSLAO                  
                                                                                
           MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA                       
                                                                                
           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM                         
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD                         
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY                         
                                                                                
           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF CCRDSLAO                  
                                                                                
           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH                         
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM                         
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS                         
                                                                                
           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF CCRDSLAO                  
                                                                                
           .
```

</details>
 



 
 
### 1100-SCREEN-INIT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:453-456</code></span>
</div>
Parágrafo de saída que encerra o fluxo de inicialização da tela, retornando o controle para o ponto de chamada anterior na sequência de processamento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 1200-SETUP-SCREEN-VARS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:457-498</code></span>
</div>
Parágrafo responsável por inicializar as variáveis de tela e critérios de busca da aplicação de cartões de crédito. Verifica se há dados de entrada (ID da conta e número do cartão) e popula os campos da tela correspondentes com os valores recuperados, incluindo nome do titular, data de expiração e status do cartão. Também gerencia a exibição de mensagens de erro e informação na interface, determinando se deve solicitar entrada do usuário ou utilizar dados pré-existentes.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    INITIALIZE SEARCH CRITERIA                                           
           IF EIBCALEN = 0                                                      
              SET  WS-PROMPT-FOR-INPUT TO TRUE                                  
           ELSE                                                                 
              IF CDEMO-ACCT-ID = 0                                              
                 MOVE LOW-VALUES   TO ACCTSIDO OF CCRDSLAO                      
              ELSE                                                              
                 MOVE CC-ACCT-ID   TO ACCTSIDO OF CCRDSLAO                      
              END-IF                                                            
                                                                                
              IF CDEMO-CARD-NUM = 0                                             
                MOVE LOW-VALUES   TO CARDSIDO OF CCRDSLAO                       
              ELSE                                                              
                MOVE CC-CARD-NUM  TO CARDSIDO OF CCRDSLAO                       
              END-IF                                                            
                                                                                
              IF FOUND-CARDS-FOR-ACCOUNT                                        
                 MOVE CARD-EMBOSSED-NAME                                        
                                        TO CRDNAMEO OF CCRDSLAO                 
                 MOVE CARD-EXPIRAION-DATE                                       
                                        TO CARD-EXPIRAION-DATE-X                
                                                                                
                 MOVE CARD-EXPIRY-MONTH TO EXPMONO  OF CCRDSLAO                 
                                                                                
                 MOVE CARD-EXPIRY-YEAR  TO EXPYEARO OF CCRDSLAO                 
                                                                                
                 MOVE CARD-ACTIVE-STATUS TO CRDSTCDO OF CCRDSLAO                
              END-IF                                                            
            END-IF                                                              
                                                                                
                                                                                
      *    SETUP MESSAGE                                                        
           IF WS-NO-INFO-MESSAGE                                                
             SET WS-PROMPT-FOR-INPUT TO TRUE                                    
           END-IF                                                               
                                                                                
           MOVE WS-RETURN-MSG          TO ERRMSGO OF CCRDSLAO                   
                                                                                
           MOVE WS-INFO-MSG            TO INFOMSGO OF CCRDSLAO                  
           .
```

</details>
 



 
 
### 1200-SETUP-SCREEN-VARS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:499-501</code></span>
</div>
Parágrafo de saída que encerra o processamento de configuração das variáveis de tela, retornando o controle ao parágrafo chamador após a inicialização dos componentes de interface do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 1300-SETUP-SCREEN-ATTRS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:502-558</code></span>
</div>
Configura os atributos visuais e de interação dos campos de filtro na tela de cartões de crédito, incluindo proteção/desprotecção de campos, posicionamento do cursor e aplicação de cores baseado no contexto de navegação e validação. Define campos como protegidos quando retornando da lista de cartões, posiciona o cursor em campos com erro ou em branco, e aplica cores vermelhas para indicar validações falhadas ou campos obrigatórios não preenchidos durante reentrada do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    PROTECT OR UNPROTECT BASED ON CONTEXT                                
           IF  CDEMO-LAST-MAPSET  EQUAL LIT-CCLISTMAPSET 
           AND CDEMO-FROM-PROGRAM EQUAL LIT-CCLISTPGM                           
              MOVE DFHBMPRF     TO ACCTSIDA OF CCRDSLAI                         
              MOVE DFHBMPRF     TO CARDSIDA OF CCRDSLAI                         
           ELSE                                                                 
              MOVE DFHBMFSE      TO ACCTSIDA OF CCRDSLAI                        
              MOVE DFHBMFSE      TO CARDSIDA OF CCRDSLAI                        
           END-IF                                                               
                                                                                
      *    POSITION CURSOR                                                      
           EVALUATE TRUE                                                        
              WHEN FLG-ACCTFILTER-NOT-OK                                        
              WHEN FLG-ACCTFILTER-BLANK                                         
                   MOVE -1             TO ACCTSIDL OF CCRDSLAI                  
              WHEN FLG-CARDFILTER-NOT-OK                                        
              WHEN FLG-CARDFILTER-BLANK                                         
                   MOVE -1             TO CARDSIDL OF CCRDSLAI                  
              WHEN OTHER                                                        
                   MOVE -1             TO ACCTSIDL OF CCRDSLAI                  
           END-EVALUATE                                                         
                                                                                
      *    SETUP COLOR                                                          
           IF  CDEMO-LAST-MAPSET   EQUAL LIT-CCLISTMAPSET
           AND CDEMO-FROM-PROGRAM  EQUAL LIT-CCLISTPGM                          
              MOVE DFHDFCOL     TO ACCTSIDC OF CCRDSLAO                         
              MOVE DFHDFCOL     TO CARDSIDC OF CCRDSLAO                         
           END-IF                                                               
                                                                                
           IF FLG-ACCTFILTER-NOT-OK                                             
              MOVE DFHRED              TO ACCTSIDC OF CCRDSLAO                  
           END-IF                                                               
                                                                                
           IF FLG-CARDFILTER-NOT-OK                                             
              MOVE DFHRED              TO CARDSIDC OF CCRDSLAO                  
           END-IF                                                               
                                                                                
           IF  FLG-ACCTFILTER-BLANK                                             
           AND CDEMO-PGM-REENTER                                                
               MOVE '*'                TO ACCTSIDO OF CCRDSLAO                  
               MOVE DFHRED             TO ACCTSIDC OF CCRDSLAO                  
           END-IF                                                               
                                                                                
           IF  FLG-CARDFILTER-BLANK                                             
           AND CDEMO-PGM-REENTER                                                
               MOVE '*'                TO CARDSIDO OF CCRDSLAO                  
               MOVE DFHRED             TO CARDSIDC OF CCRDSLAO                  
           END-IF                                                               
                                                                                
           IF  WS-NO-INFO-MESSAGE                                               
               MOVE DFHBMDAR           TO INFOMSGC OF CCRDSLAO                  
           ELSE                                                                 
               MOVE DFHNEUTR           TO INFOMSGC OF CCRDSLAO                  
           END-IF                                                               
           .
```

</details>
 



 
 
### 1300-SETUP-SCREEN-ATTRS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:559-562</code></span>
</div>
Ponto de saída do parágrafo responsável pela configuração dos atributos da tela, retornando o controle ao fluxo principal do programa após a inicialização das propriedades visuais da interface.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
```

</details>
 



 
 
### 1400-SEND-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:563-577</code></span>
</div>
Envia a tela de cartão de crédito para o terminal do usuário, preparando o mapa e os dados para exibição. Utiliza o comando CICS SEND MAP para transmitir a estrutura de dados (CCRDSLAO) com limpeza de tela e liberação do teclado, permitindo que o usuário interaja com a interface de gerenciamento de cartões.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LIT-THISMAPSET         TO CCARD-NEXT-MAPSET                     
           MOVE LIT-THISMAP            TO CCARD-NEXT-MAP                        
           SET  CDEMO-PGM-REENTER TO TRUE                                       
                                                                                
           EXEC CICS SEND MAP(CCARD-NEXT-MAP)                                   
                          MAPSET(CCARD-NEXT-MAPSET)                             
                          FROM(CCRDSLAO)                                        
                          CURSOR                                                
                          ERASE                                                 
                          FREEKB                                                
                          RESP(WS-RESP-CD)                                      
           END-EXEC                                                             
           .
```

</details>
 



 
 
### 1400-SEND-SCREEN-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:578-581</code></span>
</div>
Parágrafo de saída que encerra a execução do programa, retornando o controle ao ambiente de chamada ou finalizando a aplicação de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 2000-PROCESS-INPUTS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:582-592</code></span>
</div>
Parágrafo responsável por orquestrar o fluxo de processamento de entradas do usuário na tela. Recebe os dados do mapa CICS, valida as informações inseridas e prepara as variáveis de controle de navegação (programa, mapset e mapa seguintes) para manter o contexto da aplicação durante a interação com o usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM 2100-RECEIVE-MAP                                             
              THRU 2100-RECEIVE-MAP-EXIT                                        
           PERFORM 2200-EDIT-MAP-INPUTS                                         
              THRU 2200-EDIT-MAP-INPUTS-EXIT                                    
           MOVE WS-RETURN-MSG  TO CCARD-ERROR-MSG                               
           MOVE LIT-THISPGM    TO CCARD-NEXT-PROG                               
           MOVE LIT-THISMAPSET TO CCARD-NEXT-MAPSET                             
           MOVE LIT-THISMAP    TO CCARD-NEXT-MAP                                
           .
```

</details>
 



 
 
### 2000-PROCESS-INPUTS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:593-595</code></span>
</div>
Ponto de saída do parágrafo de processamento de entradas, utilizado para encerrar o fluxo de validação e tratamento dos dados de entrada antes de prosseguir para as etapas subsequentes do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 2100-RECEIVE-MAP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:596-604</code></span>
</div>
Recebe os dados do mapa CICS da tela do usuário, armazenando as informações capturadas na estrutura de dados CCRDSLAI para processamento subsequente. Utiliza tratamento de erros através dos códigos de resposta para validar a operação de recebimento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE MAP(LIT-THISMAP)                                   
                     MAPSET(LIT-THISMAPSET)                                     
                     INTO(CCRDSLAI)                                             
                     RESP(WS-RESP-CD)                                           
                     RESP2(WS-REAS-CD)                                          
           END-EXEC                                                             
           .
```

</details>
 



 
 
### 2100-RECEIVE-MAP-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:605-607</code></span>
</div>
Ponto de saída do parágrafo que processa o retorno do mapa de entrada de dados, permitindo que o controle do programa retorne ao fluxo principal após a interação com a tela de recebimento de informações do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 2200-EDIT-MAP-INPUTS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:608-642</code></span>
</div>
Valida e processa os filtros de entrada do usuário da tela de pesquisa de cartões de crédito. O parágrafo normaliza os valores de ID de conta e número de cartão, convertendo asteriscos e espaços em LOW-VALUES para representar critérios de busca em branco, e executa validações individuais de cada campo seguidas de validações cruzadas para garantir que pelo menos um critério de pesquisa foi fornecido.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET INPUT-OK                  TO TRUE                                
           SET FLG-CARDFILTER-ISVALID    TO TRUE                                
           SET FLG-ACCTFILTER-ISVALID    TO TRUE                                
                                                                                
      *    REPLACE * WITH LOW-VALUES                                            
           IF  ACCTSIDI OF CCRDSLAI = '*'                                       
           OR  ACCTSIDI OF CCRDSLAI = SPACES                                    
               MOVE LOW-VALUES           TO  CC-ACCT-ID                         
           ELSE                                                                 
               MOVE ACCTSIDI OF CCRDSLAI TO  CC-ACCT-ID                         
           END-IF                                                               
                                                                                
           IF  CARDSIDI OF CCRDSLAI = '*'                                       
           OR  CARDSIDI OF CCRDSLAI = SPACES                                    
               MOVE LOW-VALUES           TO  CC-CARD-NUM                        
           ELSE                                                                 
               MOVE CARDSIDI OF CCRDSLAI TO  CC-CARD-NUM                        
           END-IF                                                               
                                                                                
      *    INDIVIDUAL FIELD EDITS                                               
           PERFORM 2210-EDIT-ACCOUNT                                            
              THRU 2210-EDIT-ACCOUNT-EXIT                                       
                                                                                
           PERFORM 2220-EDIT-CARD                                               
              THRU 2220-EDIT-CARD-EXIT                                          
                                                                                
      *    CROSS FIELD EDITS                                                    
           IF  FLG-ACCTFILTER-BLANK                                             
           AND FLG-CARDFILTER-BLANK                                             
               SET NO-SEARCH-CRITERIA-RECEIVED TO TRUE                          
           END-IF                                                               
           .
```

</details>
 



 
 
### 2200-EDIT-MAP-INPUTS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:643-646</code></span>
</div>
Ponto de saída do parágrafo de validação de entradas do mapa, utilizado para retornar o controle após a conclusão do processamento de edição dos dados de entrada da tela de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 2210-EDIT-ACCOUNT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:647-680</code></span>
</div>
Valida o identificador da conta de crédito fornecido pelo usuário, verificando se está em branco, se possui formato numérico válido e se contém exatamente 11 dígitos. Caso o valor seja inválido, define flags de erro apropriadas e exibe mensagens de validação; se válido, armazena o identificador da conta para uso posterior no processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET FLG-ACCTFILTER-NOT-OK TO TRUE                                    
                                                                                
      *    Not supplied                                                         
           IF CC-ACCT-ID   EQUAL LOW-VALUES                                     
           OR CC-ACCT-ID   EQUAL SPACES                                         
           OR CC-ACCT-ID-N EQUAL ZEROS                                          
              SET INPUT-ERROR           TO TRUE                                 
              SET FLG-ACCTFILTER-BLANK  TO TRUE                                 
              IF WS-RETURN-MSG-OFF                                              
                 SET WS-PROMPT-FOR-ACCT TO TRUE                                 
              END-IF                                                            
              MOVE ZEROES       TO CDEMO-ACCT-ID                                
              GO TO  2210-EDIT-ACCOUNT-EXIT                                     
           END-IF                                                               
      *                                                                         
      *    Not numeric                                                          
      *    Not 11 characters                                                    
           IF CC-ACCT-ID  IS NOT NUMERIC                                        
              SET INPUT-ERROR TO TRUE                                           
              SET FLG-ACCTFILTER-NOT-OK TO TRUE                                 
              IF WS-RETURN-MSG-OFF                                              
                MOVE                                                            
              'ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER'            
                              TO WS-RETURN-MSG                                  
              END-IF                                                            
              MOVE ZERO       TO CDEMO-ACCT-ID                                  
              GO TO 2210-EDIT-ACCOUNT-EXIT                                      
           ELSE                                                                 
              MOVE CC-ACCT-ID TO CDEMO-ACCT-ID                                  
              SET FLG-ACCTFILTER-ISVALID TO TRUE                                
           END-IF                                                               
           .
```

</details>
 



 
 
### 2210-EDIT-ACCOUNT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:681-684</code></span>
</div>
Parágrafo de saída que encerra o fluxo de processamento da edição de conta, retornando o controle para o parágrafo chamador ou finalizando a seção de validação de dados da conta.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 2220-EDIT-CARD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:685-721</code></span>
</div>
Valida o número do cartão de crédito fornecido pelo usuário, verificando se está em branco, se contém apenas dígitos numéricos e se possui exatamente 16 caracteres. Caso o número seja válido, armazena-o na variável CDEMO-CARD-NUM e marca a flag de validação; caso contrário, define flags de erro e exibe mensagem apropriada ao usuário para reentrada dos dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Not numeric                                                          
      *    Not 16 characters                                                    
           SET FLG-CARDFILTER-NOT-OK TO TRUE                                    
                                                                                
      *    Not supplied                                                         
           IF CC-CARD-NUM   EQUAL LOW-VALUES                                    
           OR CC-CARD-NUM   EQUAL SPACES                                        
           OR CC-CARD-NUM-N EQUAL ZEROS                                         
              SET INPUT-ERROR           TO TRUE                                 
              SET FLG-CARDFILTER-BLANK  TO TRUE                                 
              IF WS-RETURN-MSG-OFF                                              
                 SET WS-PROMPT-FOR-CARD TO TRUE                                 
              END-IF                                                            
                                                                                
              MOVE ZEROES       TO CDEMO-CARD-NUM                               
              GO TO  2220-EDIT-CARD-EXIT                                        
           END-IF                                                               
      *                                                                         
      *    Not numeric                                                          
      *    Not 16 characters                                                    
           IF CC-CARD-NUM  IS NOT NUMERIC                                       
              SET INPUT-ERROR TO TRUE                                           
              SET FLG-CARDFILTER-NOT-OK TO TRUE                                 
              IF WS-RETURN-MSG-OFF                                              
                 MOVE                                                           
              'CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER'            
                              TO WS-RETURN-MSG                                  
              END-IF                                                            
              MOVE ZERO       TO CDEMO-CARD-NUM                                 
              GO TO 2220-EDIT-CARD-EXIT                                         
           ELSE                                                                 
              MOVE CC-CARD-NUM-N TO CDEMO-CARD-NUM                              
              SET FLG-CARDFILTER-ISVALID TO TRUE                                
           END-IF                                                               
           .
```

</details>
 



 
 
### 2220-EDIT-CARD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:722-725</code></span>
</div>
Parágrafo de saída que encerra o fluxo de processamento da edição de cartão, retornando o controle para a seção chamadora após a conclusão das operações de validação e atualização dos dados do cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 9000-READ-DATA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:726-731</code></span>
</div>
Parágrafo responsável por orquestrar a leitura de dados de cartão de crédito, invocando a rotina de busca que recupera informações do cartão baseado nos identificadores de conta e número do cartão. Funciona como ponto de entrada para o fluxo de processamento de dados no programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM 9100-GETCARD-BYACCTCARD                                      
              THRU 9100-GETCARD-BYACCTCARD-EXIT                                 
           .
```

</details>
 



 
 
### 9000-READ-DATA-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:732-735</code></span>
</div>
Ponto de saída do parágrafo de leitura de dados, utilizado para encerrar o processamento da seção de leitura e retornar o controle ao fluxo principal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 9100-GETCARD-BYACCTCARD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:736-774</code></span>
</div>
Realiza a leitura de um registro de cartão no arquivo CARD utilizando CICS, buscando pelo número do cartão como chave. Processa a resposta da operação, definindo flags de sucesso quando o cartão é encontrado ou sinalizando erros de entrada e filtro quando o registro não existe ou ocorrem falhas na leitura, com tratamento específico de mensagens de erro para operações que retornam status anormal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Read the Card file                                                   
      *                                                                         
      *    MOVE CC-ACCT-ID-N      TO WS-CARD-RID-ACCT-ID                        
           MOVE CC-CARD-NUM       TO WS-CARD-RID-CARDNUM                        
                                                                                
           EXEC CICS READ                                                       
                FILE      (LIT-CARDFILENAME)                                    
                RIDFLD    (WS-CARD-RID-CARDNUM)                                 
                KEYLENGTH (LENGTH OF WS-CARD-RID-CARDNUM)                       
                INTO      (CARD-RECORD)                                         
                LENGTH    (LENGTH OF CARD-RECORD)                               
                RESP      (WS-RESP-CD)                                          
                RESP2     (WS-REAS-CD)                                          
           END-EXEC                                                             
                                                                                
           EVALUATE WS-RESP-CD                                                  
               WHEN DFHRESP(NORMAL)                                             
                  SET FOUND-CARDS-FOR-ACCOUNT TO TRUE                           
               WHEN DFHRESP(NOTFND)                                             
                  SET INPUT-ERROR                    TO TRUE                    
                  SET FLG-ACCTFILTER-NOT-OK          TO TRUE                    
                  SET FLG-CARDFILTER-NOT-OK          TO TRUE                    
                  IF  WS-RETURN-MSG-OFF                                         
                      SET DID-NOT-FIND-ACCTCARD-COMBO TO TRUE                   
                  END-IF                                                        
               WHEN OTHER                                                       
                  SET INPUT-ERROR                    TO TRUE                    
                  IF  WS-RETURN-MSG-OFF                                         
                      SET FLG-ACCTFILTER-NOT-OK      TO TRUE                    
                  END-IF                                                        
                  MOVE 'READ'                        TO ERROR-OPNAME            
                  MOVE LIT-CARDFILENAME                TO ERROR-FILE            
                  MOVE WS-RESP-CD                    TO ERROR-RESP              
                  MOVE WS-REAS-CD                    TO ERROR-RESP2             
                  MOVE WS-FILE-ERROR-MESSAGE         TO WS-RETURN-MSG           
           END-EVALUATE                                                         
           .
```

</details>
 



 
 
### 9100-GETCARD-BYACCTCARD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:775-778</code></span>
</div>
Ponto de saída do parágrafo que recupera informações de cartão de crédito baseado nos dados de conta e número do cartão. Este parágrafo marca o término da lógica de busca e retorno ao fluxo de controle principal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 9150-GETCARD-BYACCT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:779-809</code></span>
</div>
Realiza a leitura de um registro de cartão no arquivo CARD utilizando o índice alternativo ACCTID (identificador de conta). O parágrafo executa um comando CICS READ e avalia o código de resposta para determinar se o cartão foi encontrado com sucesso, se a conta não existe no arquivo de referência cruzada, ou se ocorreu um erro de acesso ao arquivo, populando as flags e variáveis de erro correspondentes.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Read the Card file. Access via alternate index ACCTID                
      *                                                                         
           EXEC CICS READ                                                       
                FILE      (LIT-CARDFILENAME-ACCT-PATH)                          
                RIDFLD    (WS-CARD-RID-ACCT-ID)                                 
                KEYLENGTH (LENGTH OF WS-CARD-RID-ACCT-ID)                       
                INTO      (CARD-RECORD)                                         
                LENGTH    (LENGTH OF CARD-RECORD)                               
                RESP      (WS-RESP-CD)                                          
                RESP2     (WS-REAS-CD)                                          
           END-EXEC                                                             
                                                                                
           EVALUATE WS-RESP-CD                                                  
               WHEN DFHRESP(NORMAL)                                             
                  SET FOUND-CARDS-FOR-ACCOUNT TO TRUE                           
               WHEN DFHRESP(NOTFND)                                             
                  SET INPUT-ERROR                 TO TRUE                       
                  SET FLG-ACCTFILTER-NOT-OK                TO TRUE              
                  SET DID-NOT-FIND-ACCT-IN-CARDXREF TO TRUE                     
               WHEN OTHER                                                       
                  SET INPUT-ERROR                 TO TRUE                       
                  SET FLG-ACCTFILTER-NOT-OK                TO TRUE              
                  MOVE 'READ'                     TO ERROR-OPNAME               
                  MOVE LIT-CARDFILENAME-ACCT-PATH TO ERROR-FILE                 
                  MOVE WS-RESP-CD                 TO ERROR-RESP                 
                  MOVE WS-REAS-CD                 TO ERROR-RESP2                
                  MOVE WS-FILE-ERROR-MESSAGE      TO WS-RETURN-MSG              
           END-EVALUATE                                                         
           .
```

</details>
 



 
 
### 9150-GETCARD-BYACCT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:810-819</code></span>
</div>
Ponto de saída do parágrafo de busca de cartões por conta, utilizado principalmente para fins de depuração e exibição de texto longo. Este ponto de saída não deve ser utilizado no fluxo regular de operação da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .                                                                    
                                                                                
                                                                                
      *****************************************************************         
      * Display Long text and exit                                    *         
      * This is primarily for debugging and should not be used in     *         
      * regular course                                                *         
      *****************************************************************
```

</details>
 



 
 
### SEND-LONG-TEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:820-830</code></span>
</div>
Envia uma mensagem de texto longa para o terminal do usuário, limpando a tela anterior e liberando o teclado, seguido pelo retorno do controle ao CICS. Este parágrafo é utilizado para exibir mensagens informativas ou de status ao operador durante a interação com o sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS SEND TEXT                                                  
                     FROM(WS-LONG-MSG)                                          
                     LENGTH(LENGTH OF WS-LONG-MSG)                              
                     ERASE                                                      
                     FREEKB                                                     
           END-EXEC                                                             
                                                                                
           EXEC CICS RETURN                                                     
           END-EXEC                                                             
           .
```

</details>
 



 
 
### SEND-LONG-TEXT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:831-837</code></span>
</div>
Ponto de saída do programa que encerra a execução após o envio de texto longo. Este é um mecanismo de controle de fluxo simples destinado apenas a fins de demonstração e testes, não sendo adequado para ambientes de produção.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .                                                                    
                                                                                
      *****************************************************************         
      * Plain text exit - Dont use in production                      *         
      *****************************************************************
```

</details>
 



 
 
### SEND-PLAIN-TEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:838-848</code></span>
</div>
Envia uma mensagem de texto simples ao terminal do usuário, limpando a tela e liberando o teclado, e em seguida retorna o controle à CICS. Este parágrafo é utilizado para exibir respostas ou mensagens de status ao usuário final de forma simples e direta.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS SEND TEXT                                                  
                     FROM(WS-RETURN-MSG)                                        
                     LENGTH(LENGTH OF WS-RETURN-MSG)                            
                     ERASE                                                      
                     FREEKB                                                     
           END-EXEC                                                             
                                                                                
           EXEC CICS RETURN                                                     
           END-EXEC                                                             
           .
```

</details>
 



 
 
### SEND-PLAIN-TEXT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:849-856</code></span>
</div>
Parágrafo de saída que encerra o processamento da divisão PROCEDURE, incluindo a cópia de código comum para armazenamento da tecla de função (PFKey) pressionada pelo usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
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
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSLC.cbl:857-887</code></span>
</div>
Rotina de tratamento de erros críticos que captura e processa condições de abend (abnormal end) no programa. Quando acionada, verifica se uma mensagem de erro foi fornecida; caso contrário, atribui uma mensagem padrão. Em seguida, envia os dados do abend para o terminal CICS, cancela o tratamento de abend e finaliza o programa com código de abend '9999', garantindo que o erro seja registrado e o programa seja encerrado de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF ABEND-MSG EQUAL LOW-VALUES                                        
              MOVE 'UNEXPECTED ABEND OCCURRED.' TO ABEND-MSG                    
           END-IF                                                               
                                                                                
           MOVE LIT-THISPGM       TO ABEND-CULPRIT                              
                                                                                
           EXEC CICS SEND                                                       
                            FROM (ABEND-DATA)                                   
                            LENGTH(LENGTH OF ABEND-DATA)                        
                            NOHANDLE                                            
           END-EXEC                                                             
                                                                                
           EXEC CICS HANDLE ABEND                                               
                CANCEL                                                          
           END-EXEC                                                             
                                                                                
           EXEC CICS ABEND                                                      
                ABCODE('9999')                                                  
           END-EXEC                                                             
           .                                                                    
                                                                                
                                                                                
                                                                                
                                                                                
                                                                                
                                                                                
      *
      * Ver: CardDemo_v1.0-15-g27d6c6f-68 Date: 2022-07-19 23:12:33 CDT
      *
```

</details>
 
 
 
 
 
 

 