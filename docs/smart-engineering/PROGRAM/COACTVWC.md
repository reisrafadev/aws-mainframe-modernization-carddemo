# COACTVWC
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:1-941</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa de processamento de requisições de visualização de conta que valida e recupera informações de conta de crédito. Realiza validações de entrada (número de conta e filtros de cliente), consulta arquivos de referência cruzada de cartão-conta e arquivos mestres de conta e cliente para recuperar dados detalhados. Gerencia navegação entre transações relacionadas (listagem de cartões, atualização de cartões e menu principal) através de chamadas CICS, com tratamento robusto de erros de arquivo e mensagens de feedback ao usuário.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CVCRD01Y" class="badge">CVCRD01Y</a>

  <a href="/COPYBOOK/COACTVW" class="badge">COACTVW</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/PROGRAM/COCRDUPC" class="badge">COCRDUPC</a>

  <a href="/COPYBOOK/CSSTRPFY" class="badge">CSSTRPFY</a>

  <a href="/PROGRAM/COCRDSLC" class="badge">COCRDSLC</a>

  <a href="/COPYBOOK/COCRDSL" class="badge">COCRDSL</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/COPYBOOK/CVACT02Y" class="badge">CVACT02Y</a>

  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/COPYBOOK/COCRDUP" class="badge">COCRDUP</a>

  <a href="/COPYBOOK/CSUSR01Y" class="badge">CSUSR01Y</a>

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/COPYBOOK/COCRDLI" class="badge">COCRDLI</a>

  <a href="/COPYBOOK/CVCUS01Y" class="badge">CVCUS01Y</a>

  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/COPYBOOK/COMEN01" class="badge">COMEN01</a>

  <a href="/COPYBOOK/CSMSG02Y" class="badge">CSMSG02Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:29-29</code></span>
</div>
Seção de configuração de entrada e saída que define os arquivos e dispositivos utilizados pelo programa, estabelecendo a conexão entre os recursos lógicos do COBOL e os arquivos físicos do sistema de arquivos do mainframe.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
```

</details>
 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:32-252</code></span>
</div>
A seção de armazenamento de trabalho que define todas as variáveis locais necessárias para o programa de visualização de contas de cartão de crédito. Contém variáveis de processamento CICS (códigos de resposta e razão), flags de validação para entrada de dados (conta e cliente), estruturas para leitura de arquivos de referência cruzada e mestres, construção de mensagens de saída, e literais para identificação de programas, transações, mapsets e nomes de arquivos. Inclui também cópias de copybooks padrão IBM CICS e copybooks de aplicação para títulos de tela, estruturas de dados de cartão, datas e mensagens comuns.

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
         05  WS-PFK-FLAG                           PIC X(1).                    
           88  PFK-VALID                           VALUE '0'.                   
           88  PFK-INVALID                         VALUE '1'.                   
           88  INPUT-PENDING                       VALUE LOW-VALUES.            
         05  WS-EDIT-ACCT-FLAG                     PIC X(1).                    
           88  FLG-ACCTFILTER-NOT-OK               VALUE '0'.                   
           88  FLG-ACCTFILTER-ISVALID              VALUE '1'.                   
           88  FLG-ACCTFILTER-BLANK                VALUE ' '.                   
         05  WS-EDIT-CUST-FLAG                     PIC X(1).                    
           88  FLG-CUSTFILTER-NOT-OK               VALUE '0'.                   
           88  FLG-CUSTFILTER-ISVALID              VALUE '1'.                   
           88  FLG-CUSTFILTER-BLANK                VALUE ' '.                   
      ******************************************************************        
      * Output edits                                                            
      ******************************************************************        
      *  05  EDIT-FIELD-9-2                PIC +ZZZ,ZZZ,ZZZ.99.                 
      ******************************************************************        
      *      File and data Handling                                             
      ******************************************************************        
         05  WS-XREF-RID.                                                       
           10  WS-CARD-RID-CARDNUM                 PIC X(16).                   
           10  WS-CARD-RID-CUST-ID                 PIC 9(09).                   
           10  WS-CARD-RID-CUST-ID-X REDEFINES                                  
                  WS-CARD-RID-CUST-ID              PIC X(09).                   
           10  WS-CARD-RID-ACCT-ID                 PIC 9(11).                   
           10  WS-CARD-RID-ACCT-ID-X REDEFINES                                  
                  WS-CARD-RID-ACCT-ID              PIC X(11).                   
         05  WS-FILE-READ-FLAGS. 
           10 WS-ACCOUNT-MASTER-READ-FLAG          PIC X(1).
              88 FOUND-ACCT-IN-MASTER              VALUE '1'.
           10 WS-CUST-MASTER-READ-FLAG             PIC X(1).
              88 FOUND-CUST-IN-MASTER              VALUE '1'.                   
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
           88  WS-PROMPT-FOR-INPUT                 VALUE                        
               'Enter or update id of account to display'.
           88  WS-INFORM-OUTPUT                    VALUE
               'Displaying details of given Account'.                           
         05  WS-RETURN-MSG                         PIC X(75).                   
           88  WS-RETURN-MSG-OFF                   VALUE SPACES.                
           88  WS-EXIT-MESSAGE                     VALUE                        
               'PF03 pressed.Exiting              '.                            
           88  WS-PROMPT-FOR-ACCT                  VALUE                        
               'Account number not provided'.                                   
           88  NO-SEARCH-CRITERIA-RECEIVED         VALUE                        
               'No input received'.                                             
           88  SEARCHED-ACCT-ZEROES                VALUE                        
               'Account number must be a non zero 11 digit number'.             
           88  SEARCHED-ACCT-NOT-NUMERIC           VALUE                        
               'Account number must be a non zero 11 digit number'.             
           88  DID-NOT-FIND-ACCT-IN-CARDXREF       VALUE                        
               'Did not find this account in account card xref file'.           
           88  DID-NOT-FIND-ACCT-IN-ACCTDAT        VALUE                        
               'Did not find this account in account master file'.              
           88  DID-NOT-FIND-CUST-IN-CUSTDAT        VALUE                        
               'Did not find associated customer in master file'.               
           88  XREF-READ-ERROR                     VALUE                        
               'Error reading account card xref File'.                          
           88  CODING-TO-BE-DONE                   VALUE                        
               'Looks Good.... so far'.                                         
      *****************************************************************         
      *      Literals and Constants                                             
      ******************************************************************        
       01 WS-LITERALS.                                                          
          05 LIT-THISPGM                           PIC X(8)                     
                                                   VALUE 'COACTVWC'.            
          05 LIT-THISTRANID                        PIC X(4)                     
                                                   VALUE 'CAVW'.                
          05 LIT-THISMAPSET                        PIC X(8)                     
                                                   VALUE 'COACTVW '.            
          05 LIT-THISMAP                           PIC X(7)                     
                                                   VALUE 'CACTVWA'.             
          05 LIT-CCLISTPGM                         PIC X(8)                     
                                                   VALUE 'COCRDLIC'.            
          05 LIT-CCLISTTRANID                      PIC X(4)                     
                                                   VALUE 'CCLI'.                
          05 LIT-CCLISTMAPSET                      PIC X(7)                     
                                                   VALUE 'COCRDLI'.             
          05 LIT-CCLISTMAP                         PIC X(7)                     
                                                   VALUE 'CCRDSLA'.             
          05 LIT-CARDUPDATEPGM                           PIC X(8)               
                                                   VALUE 'COCRDUPC'.            
          05 LIT-CARDUDPATETRANID                        PIC X(4)               
                                                   VALUE 'CCUP'.                
          05 LIT-CARDUPDATEMAPSET                        PIC X(8)               
                                                   VALUE 'COCRDUP '.            
          05 LIT-CARDUPDATEMAP                           PIC X(7)               
                                                   VALUE 'CCRDUPA'.             
                                                                                
          05 LIT-MENUPGM                           PIC X(8)                     
                                                   VALUE 'COMEN01C'.            
          05 LIT-MENUTRANID                        PIC X(4)                     
                                                   VALUE 'CM00'.                
          05 LIT-MENUMAPSET                        PIC X(7)                     
                                                   VALUE 'COMEN01'.             
          05 LIT-MENUMAP                           PIC X(7)                     
                                                   VALUE 'COMEN1A'.             
          05  LIT-CARDDTLPGM                       PIC X(8)                     
                                                   VALUE 'COCRDSLC'.            
          05  LIT-CARDDTLTRANID                    PIC X(4)                     
                                                   VALUE 'CCDL'.                
          05  LIT-CARDDTLMAPSET                    PIC X(7)                     
                                                   VALUE 'COCRDSL'.             
          05  LIT-CARDDTLMAP                       PIC X(7)                     
                                                   VALUE 'CCRDSLA'.             
          05 LIT-ACCTFILENAME                      PIC X(8)                     
                                                   VALUE 'ACCTDAT '.            
          05 LIT-CARDFILENAME                      PIC X(8)                     
                                                   VALUE 'CARDDAT '.            
          05 LIT-CUSTFILENAME                      PIC X(8)                     
                                                   VALUE 'CUSTDAT '.            
          05 LIT-CARDFILENAME-ACCT-PATH            PIC X(8)                     
                                                   VALUE 'CARDAIX '.            
          05 LIT-CARDXREFNAME-ACCT-PATH            PIC X(8)                     
                                                   VALUE 'CXACAIX '.            
          05 LIT-ALL-ALPHA-FROM                    PIC X(52)                    
             VALUE                                                              
             'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz'.            
          05 LIT-ALL-SPACES-TO                     PIC X(52)                    
                                                   VALUE SPACES.                
          05 LIT-UPPER                             PIC X(26)                    
                                 VALUE 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.            
          05 LIT-LOWER                             PIC X(26)                    
                                 VALUE 'abcdefghijklmnopqrstuvwxyz'.            
                                                                                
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
                                                                                
      *BMS Copybook                                                             
       COPY COACTVW.                                                            
                                                                                
      *Current Date                                                             
       COPY CSDAT01Y.                                                           
                                                                                
      *Common Messages                                                          
       COPY CSMSG01Y.                                                           
                                                                                
      *Abend Variables                                                          
       COPY CSMSG02Y.                                                           
                                                                                
      *Signed on user data                                                      
       COPY CSUSR01Y.                                                           
                                                                                
      *ACCOUNT RECORD LAYOUT                                                    
       COPY CVACT01Y.                                                           
                                                                                
                                                                                
      *CUSTOMER RECORD LAYOUT                                                   
       COPY CVACT02Y.                                                           
                                                                                
      *CARD XREF LAYOUT                                                         
       COPY CVACT03Y.                                                           
                                                                                
      *CUSTOMER LAYOUT                                                          
       COPY CVCUS01Y.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:252-257</code></span>
</div>
A seção de ligação que define a área de comunicação (DFHCOMMAREA) utilizada para troca de dados entre programas CICS. Funciona como interface de passagem de parâmetros, permitindo que dados sejam transmitidos entre o programa chamador e o programa chamado através de uma estrutura de tamanho variável, cujo comprimento é determinado dinamicamente pelo campo EIBCALEN do ambiente CICS.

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
 



 
 
### 9300-GETACCTDATA-BYACCT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:821-824</code></span>
</div>
Ponto de saída do parágrafo que recupera dados de conta por número de conta. Este parágrafo marca o fim da lógica de busca de informações de conta no sistema de gerenciamento de cartão de crédito, permitindo o retorno controlado ao código chamador após a conclusão do processamento de dados da conta.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 9400-GETCUSTDATA-BYCUST
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:825-869</code></span>
</div>
Realiza a leitura de um registro de cliente no arquivo master de clientes (VSAM) utilizando o ID do cliente como chave de acesso. O parágrafo trata três cenários: sucesso na leitura (marcando o cliente como encontrado), falha por cliente não encontrado (registrando erro e gerando mensagem descritiva) e outros erros de acesso ao arquivo (capturando códigos de resposta CICS para diagnóstico). A lógica valida a disponibilidade dos dados do cliente antes de prosseguir com operações subsequentes no fluxo de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS READ                                                       
                DATASET   (LIT-CUSTFILENAME)                                    
                RIDFLD    (WS-CARD-RID-CUST-ID-X)                               
                KEYLENGTH (LENGTH OF WS-CARD-RID-CUST-ID-X)                     
                INTO      (CUSTOMER-RECORD)                                     
                LENGTH    (LENGTH OF CUSTOMER-RECORD)                           
                RESP      (WS-RESP-CD)                                          
                RESP2     (WS-REAS-CD)                                          
           END-EXEC                                                             
                                                                                
           EVALUATE WS-RESP-CD                                                  
               WHEN DFHRESP(NORMAL)                                             
                  SET FOUND-CUST-IN-MASTER        TO TRUE                       
               WHEN DFHRESP(NOTFND)                                             
                  SET INPUT-ERROR                 TO TRUE                       
                  SET FLG-CUSTFILTER-NOT-OK       TO TRUE                       
      *           SET DID-NOT-FIND-CUST-IN-CUSTDAT TO TRUE                      
                  MOVE WS-RESP-CD               TO ERROR-RESP                   
                  MOVE WS-REAS-CD               TO ERROR-RESP2                  
                  IF WS-RETURN-MSG-OFF                                          
                    STRING                                                      
                    'CustId:'                                                   
                     WS-CARD-RID-CUST-ID-X                                      
                    ' not found'                                                
                    ' in customer master.Resp: '                                
                    ERROR-RESP                                                  
                    ' REAS:'                                                    
                    ERROR-RESP2                                                 
                    DELIMITED BY SIZE                                           
                    INTO WS-RETURN-MSG                                          
                    END-STRING                                                  
                  END-IF                                                        
               WHEN OTHER                                                       
                  SET INPUT-ERROR                 TO TRUE                       
                  SET FLG-CUSTFILTER-NOT-OK                TO TRUE              
                  MOVE 'READ'                     TO ERROR-OPNAME               
                  MOVE LIT-CUSTFILENAME           TO ERROR-FILE                 
                  MOVE WS-RESP-CD                 TO ERROR-RESP                 
                  MOVE WS-REAS-CD                 TO ERROR-RESP2                
                  MOVE WS-FILE-ERROR-MESSAGE      TO WS-RETURN-MSG              
      *                                              WS-LONG-MSG                
      *           PERFORM SEND-LONG-TEXT                                        
           END-EVALUATE                                                         
           .
```

</details>
 



 
 
### 9400-GETCUSTDATA-BYCUST-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:870-876</code></span>
</div>
Ponto de saída do parágrafo de busca de dados do cliente por identificação. Este é um marcador de encerramento utilizado para finalizar o fluxo de processamento de recuperação de informações do cliente, permitindo retorno ao código chamador ou continuação do programa principal.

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
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:877-887</code></span>
</div>
Envia uma mensagem de texto simples ao terminal do usuário, limpando a tela anterior e liberando o teclado, seguido pelo retorno do controle à transação CICS. Utilizado para comunicar respostas simples ao usuário sem formatação de mapa.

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
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:888-895</code></span>
</div>
Parágrafo de saída que encerra a execução do programa após exibir texto longo. Destinado principalmente para fins de depuração e não deve ser utilizado durante a operação normal do sistema de gerenciamento de cartões de crédito.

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
 



 
 
### 0000-MAIN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:262-393</code></span>
</div>
Parágrafo principal que inicializa e controla o fluxo de processamento da transação de consulta de contas de cartão de crédito. Estabelece tratamento de abend, inicializa áreas de trabalho, processa a tecla de função pressionada (Enter ou F3) e direciona o fluxo para as operações apropriadas: exibição da tela inicial, processamento de entrada do usuário ou retorno ao menu principal. Valida dados de entrada e gerencia mensagens de erro, garantindo navegação consistente entre programas através de XCTL.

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
      *****************************************************************         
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
                      PERFORM 9000-READ-ACCT                                    
                         THRU 9000-READ-ACCT-EXIT                               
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
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:394-407</code></span>
</div>
Parágrafo responsável por preparar e retornar o controle ao CICS com a mensagem de erro e dados da área de comunicação. Transfere a mensagem de retorno para o campo de erro, consolida a área de comunicação com informações do programa atual e executa o comando CICS RETURN para encerrar a transação, mantendo o contexto da aplicação através da COMMAREA.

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
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:408-410</code></span>
</div>
Parágrafo de encerramento do programa que finaliza a execução da divisão PROCEDURE, retornando o controle ao sistema operacional ou ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 1000-SEND-MAP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:416-426</code></span>
</div>
Parágrafo orquestrador responsável por preparar e enviar a tela (MAP) para o usuário. Executa sequencialmente a inicialização da tela, configuração de variáveis de dados, definição de atributos visuais e transmissão da MAP ao terminal, garantindo que todos os elementos da interface sejam adequadamente preparados antes da exibição.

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
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:427-430</code></span>
</div>
Parágrafo de saída que encerra o fluxo de processamento do programa após o envio da tela (MAP) ao usuário, retornando o controle para a rotina chamadora.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 1100-SCREEN-INIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:431-456</code></span>
</div>
Inicializa a tela de atividades do cliente (CACTVWAO) preparando os campos de apresentação com informações do sistema. O parágrafo limpa a área de trabalho, popula títulos e identificadores de transação/programa, e formata a data e hora atuais (MM-DD-YY e HH-MM-SS) para exibição na interface.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LOW-VALUES             TO CACTVWAO                              
                                                                                
           MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA                       
                                                                                
           MOVE CCDA-TITLE01           TO TITLE01O OF CACTVWAO                  
           MOVE CCDA-TITLE02           TO TITLE02O OF CACTVWAO                  
           MOVE LIT-THISTRANID         TO TRNNAMEO OF CACTVWAO                  
           MOVE LIT-THISPGM            TO PGMNAMEO OF CACTVWAO                  
                                                                                
           MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA                       
                                                                                
           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM                         
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD                         
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY                         
                                                                                
           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF CACTVWAO                  
                                                                                
           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH                         
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM                         
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS                         
                                                                                
           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF CACTVWAO                  
                                                                                
           .
```

</details>
 



 
 
### 1100-SCREEN-INIT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:457-459</code></span>
</div>
Parágrafo de saída que encerra o fluxo de inicialização da tela, retornando o controle ao ponto de chamada após a conclusão das operações de setup da interface de usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 1200-SETUP-SCREEN-VARS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:460-536</code></span>
</div>
Parágrafo responsável pela inicialização e população das variáveis de tela da aplicação de visualização de contas. Verifica se há critérios de filtro de conta e, quando dados são encontrados nos arquivos mestres de conta e cliente, mapeia os campos de informações de conta (saldo, limite de crédito, datas) e dados demográficos do cliente (nome, endereço, telefone, SSN formatado) para os campos de saída da tela CACTVWAO. Também gerencia a exibição de mensagens de erro e informação na interface.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    INITIALIZE SEARCH CRITERIA                                           
           IF EIBCALEN = 0                                                      
              SET  WS-PROMPT-FOR-INPUT TO TRUE                                  
           ELSE
              IF FLG-ACCTFILTER-BLANK  
                 MOVE LOW-VALUES   TO ACCTSIDO OF CACTVWAO                      
              ELSE                                                              
                 MOVE CC-ACCT-ID   TO ACCTSIDO OF CACTVWAO                      
              END-IF                                                            
                                                                                
              IF FOUND-ACCT-IN-MASTER                                           
              OR FOUND-CUST-IN-MASTER                                           
                 MOVE ACCT-ACTIVE-STATUS  TO ACSTTUSO OF CACTVWAO               
                                                                                
                 MOVE ACCT-CURR-BAL       TO ACURBALO OF CACTVWAO               
                                                                                
                 MOVE ACCT-CREDIT-LIMIT   TO ACRDLIMO OF CACTVWAO               
                                                                                
                 MOVE ACCT-CASH-CREDIT-LIMIT
                                          TO ACSHLIMO OF CACTVWAO               
                                                                                
                 MOVE ACCT-CURR-CYC-CREDIT          
                                          TO ACRCYCRO OF CACTVWAO               
                                                                                
                 MOVE ACCT-CURR-CYC-DEBIT TO ACRCYDBO OF CACTVWAO               
                                                                                
                 MOVE ACCT-OPEN-DATE      TO ADTOPENO OF CACTVWAO               
                 MOVE ACCT-EXPIRAION-DATE TO AEXPDTO  OF CACTVWAO               
                 MOVE ACCT-REISSUE-DATE   TO AREISDTO OF CACTVWAO               
                 MOVE ACCT-GROUP-ID       TO AADDGRPO OF CACTVWAO               
              END-IF                                                            
                                                                                
              IF FOUND-CUST-IN-MASTER                                           
                MOVE CUST-ID              TO ACSTNUMO OF CACTVWAO               
      *         MOVE CUST-SSN             TO ACSTSSNO OF CACTVWAO       
                STRING 
                    CUST-SSN(1:3)
                    '-'                 
                    CUST-SSN(4:2)
                    '-'
                    CUST-SSN(6:4)
                    DELIMITED BY SIZE
                    INTO ACSTSSNO OF CACTVWAO
                END-STRING                                                      
                MOVE CUST-FICO-CREDIT-SCORE                                     
                                          TO ACSTFCOO OF CACTVWAO               
                MOVE CUST-DOB-YYYY-MM-DD  TO ACSTDOBO OF CACTVWAO               
                MOVE CUST-FIRST-NAME      TO ACSFNAMO OF CACTVWAO               
                MOVE CUST-MIDDLE-NAME     TO ACSMNAMO OF CACTVWAO               
                MOVE CUST-LAST-NAME       TO ACSLNAMO OF CACTVWAO               
                MOVE CUST-ADDR-LINE-1     TO ACSADL1O OF CACTVWAO               
                MOVE CUST-ADDR-LINE-2     TO ACSADL2O OF CACTVWAO               
                MOVE CUST-ADDR-LINE-3     TO ACSCITYO OF CACTVWAO               
                MOVE CUST-ADDR-STATE-CD   TO ACSSTTEO OF CACTVWAO               
                MOVE CUST-ADDR-ZIP        TO ACSZIPCO OF CACTVWAO               
                MOVE CUST-ADDR-COUNTRY-CD TO ACSCTRYO OF CACTVWAO               
                MOVE CUST-PHONE-NUM-1     TO ACSPHN1O OF CACTVWAO               
                MOVE CUST-PHONE-NUM-2     TO ACSPHN2O OF CACTVWAO               
                MOVE CUST-GOVT-ISSUED-ID  TO ACSGOVTO OF CACTVWAO               
                MOVE CUST-EFT-ACCOUNT-ID  TO ACSEFTCO OF CACTVWAO               
                MOVE CUST-PRI-CARD-HOLDER-IND                                   
                                          TO ACSPFLGO OF CACTVWAO               
              END-IF                                                            
                                                                                
            END-IF                                                              
                                                                                
      *    SETUP MESSAGE                                                        
           IF WS-NO-INFO-MESSAGE                                                
             SET WS-PROMPT-FOR-INPUT TO TRUE                                    
           END-IF                                                               
                                                                                
           MOVE WS-RETURN-MSG          TO ERRMSGO OF CACTVWAO                   
                                                                                
           MOVE WS-INFO-MSG            TO INFOMSGO OF CACTVWAO                  
           .
```

</details>
 



 
 
### 1200-SETUP-SCREEN-VARS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:537-540</code></span>
</div>
Parágrafo de saída que encerra o processamento de configuração das variáveis de tela, retornando o controle ao parágrafo chamador após a inicialização dos componentes de interface.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 1300-SETUP-SCREEN-ATTRS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:541-573</code></span>
</div>
Configura os atributos visuais e de proteção dos campos da tela de atividade de conta, incluindo proteção de campo, posicionamento do cursor, aplicação de cores (vermelho para erros, padrão para campos normais) e marcação de campos em branco quando há reentrada de dados. Também gerencia a cor da mensagem informativa baseada no estado de validação dos dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    PROTECT OR UNPROTECT BASED ON CONTEXT                                
           MOVE DFHBMFSE               TO ACCTSIDA OF CACTVWAI                  
                                                                                
      *    POSITION CURSOR                                                      
           EVALUATE TRUE                                                        
              WHEN FLG-ACCTFILTER-NOT-OK                                        
              WHEN FLG-ACCTFILTER-BLANK                                         
                   MOVE -1             TO ACCTSIDL OF CACTVWAI                  
              WHEN OTHER                                                        
                   MOVE -1             TO ACCTSIDL OF CACTVWAI                  
           END-EVALUATE                                                         
                                                                                
      *    SETUP COLOR                                                          
           MOVE DFHDFCOL               TO ACCTSIDC OF CACTVWAO                  
                                                                                
           IF FLG-ACCTFILTER-NOT-OK                                             
              MOVE DFHRED              TO ACCTSIDC OF CACTVWAO                  
           END-IF                                                               
                                                                                
           IF  FLG-ACCTFILTER-BLANK                                             
           AND CDEMO-PGM-REENTER                                                
               MOVE '*'                TO ACCTSIDO OF CACTVWAO                  
               MOVE DFHRED             TO ACCTSIDC OF CACTVWAO                  
           END-IF                                                               
                                                                                
           IF  WS-NO-INFO-MESSAGE                                               
               MOVE DFHBMDAR           TO INFOMSGC OF CACTVWAO                  
           ELSE                                                                 
               MOVE DFHNEUTR           TO INFOMSGC OF CACTVWAO                  
           END-IF                                                               
           .
```

</details>
 



 
 
### 1300-SETUP-SCREEN-ATTRS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:574-576</code></span>
</div>
Parágrafo de saída que encerra o processamento de configuração dos atributos da tela, retornando o controle ao parágrafo chamador após a conclusão da inicialização visual dos componentes da interface.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 1400-SEND-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:577-591</code></span>
</div>
Envia a tela de visualização de atividades do cartão de crédito para o terminal do usuário, utilizando o comando CICS SEND MAP para exibir o mapa CACTVWAO com limpeza da tela anterior e liberação do teclado. Define o indicador de reentrada do programa e posiciona o cursor conforme configurado, capturando o código de resposta da operação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LIT-THISMAPSET         TO CCARD-NEXT-MAPSET                     
           MOVE LIT-THISMAP            TO CCARD-NEXT-MAP                        
           SET  CDEMO-PGM-REENTER TO TRUE                                       
                                                                                
           EXEC CICS SEND MAP(CCARD-NEXT-MAP)                                   
                          MAPSET(CCARD-NEXT-MAPSET)                             
                          FROM(CACTVWAO)                                        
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
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:592-595</code></span>
</div>
Parágrafo de encerramento que finaliza a execução do programa, retornando o controle ao ambiente de chamada ou encerrando a aplicação de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 2000-PROCESS-INPUTS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:596-606</code></span>
</div>
Orquestra o fluxo de processamento de entradas do usuário, recebendo dados da tela através do MAP, validando os campos de entrada e preparando as informações de navegação (programa, mapset e mapa) para a próxima transação. Também transfere mensagens de erro ou status para a área de comunicação compartilhada (CCARD).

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
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:607-609</code></span>
</div>
Ponto de saída do parágrafo de processamento de entradas, utilizado para encerrar o fluxo de validação e tratamento dos dados de entrada antes de prosseguir para as próximas etapas de processamento da aplicação de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 2100-RECEIVE-MAP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:610-618</code></span>
</div>
Recebe os dados do mapa CICS da tela do usuário, armazenando as informações capturadas na área de trabalho CACTVWAI para processamento subsequente. Utiliza tratamento de erros através dos códigos de resposta para validar a operação de recebimento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE MAP(LIT-THISMAP)                                   
                     MAPSET(LIT-THISMAPSET)                                     
                     INTO(CACTVWAI)                                             
                     RESP(WS-RESP-CD)                                           
                     RESP2(WS-REAS-CD)                                          
           END-EXEC                                                             
           .
```

</details>
 



 
 
### 2100-RECEIVE-MAP-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:619-621</code></span>
</div>
Ponto de saída do parágrafo que processa o retorno do mapa de entrada de dados, permitindo que o controle do programa retorne ao chamador após a conclusão do tratamento da tela de recebimento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 2200-EDIT-MAP-INPUTS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:622-644</code></span>
</div>
Parágrafo responsável pela validação e normalização dos dados de entrada do mapa de consulta de contas. Processa o identificador de conta, convertendo caracteres especiais (asterisco ou espaços) em LOW-VALUES para permitir buscas genéricas, e executa validações individuais de campo através da rotina de edição de conta. Realiza também validações cruzadas entre campos para garantir que critérios de busca válidos foram fornecidos.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET INPUT-OK                  TO TRUE                                
           SET FLG-ACCTFILTER-ISVALID    TO TRUE                                
                                                                                
      *    REPLACE * WITH LOW-VALUES                                            
           IF  ACCTSIDI OF CACTVWAI = '*'                                       
           OR  ACCTSIDI OF CACTVWAI = SPACES                                    
               MOVE LOW-VALUES           TO  CC-ACCT-ID                         
           ELSE                                                                 
               MOVE ACCTSIDI OF CACTVWAI TO  CC-ACCT-ID                         
           END-IF                                                               
                                                                                
      *    INDIVIDUAL FIELD EDITS                                               
           PERFORM 2210-EDIT-ACCOUNT                                            
              THRU 2210-EDIT-ACCOUNT-EXIT                                       
                                                                                
      *    CROSS FIELD EDITS                                                    
           IF  FLG-ACCTFILTER-BLANK                                             
               SET NO-SEARCH-CRITERIA-RECEIVED TO TRUE                          
           END-IF                                                               
           .
```

</details>
 



 
 
### 2200-EDIT-MAP-INPUTS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:645-648</code></span>
</div>
Ponto de saída do parágrafo de validação de entradas do mapa, utilizado para retornar o controle após a conclusão do processamento de edição dos dados de entrada da interface de usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 2210-EDIT-ACCOUNT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:649-682</code></span>
</div>
Valida o identificador da conta de crédito fornecido pelo usuário, verificando se está em branco, se é numérico e se não é zero. Em caso de falha em qualquer validação, define flags de erro apropriadas e exibe mensagens de retorno ao usuário; se válido, armazena o ID da conta para uso posterior no processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET FLG-ACCTFILTER-NOT-OK TO TRUE                                    
                                                                                
      *    Not supplied                                                         
           IF CC-ACCT-ID   EQUAL LOW-VALUES                                     
           OR CC-ACCT-ID   EQUAL SPACES                                         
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
           OR CC-ACCT-ID  EQUAL ZEROES                                          
              SET INPUT-ERROR TO TRUE                                           
              SET FLG-ACCTFILTER-NOT-OK TO TRUE                                 
              IF WS-RETURN-MSG-OFF                                              
                MOVE                                                            
              'Account Filter must  be a non-zero 11 digit number'      00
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
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:683-686</code></span>
</div>
Parágrafo de saída que encerra o fluxo de processamento da edição de conta, retornando o controle para o parágrafo chamador ou finalizando a seção de procedimento de validação e manipulação de dados da conta.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 9000-READ-ACCT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:687-719</code></span>
</div>
Realiza a leitura e validação de dados de conta de cartão de crédito através de múltiplas consultas sequenciais. O parágrafo executa três operações principais: verifica a existência da conta no arquivo de referência cruzada (CARDXREF), recupera os dados da conta no arquivo de dados de contas (ACCTDAT) e obtém as informações do cliente associado (CUSTDAT). Caso qualquer uma das consultas não localize os registros esperados, o processamento é interrompido e o controle é transferido para a saída do parágrafo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET  WS-NO-INFO-MESSAGE  TO TRUE
           
           MOVE CDEMO-ACCT-ID TO WS-CARD-RID-ACCT-ID                            
                                                                                
           PERFORM 9200-GETCARDXREF-BYACCT                                      
              THRU 9200-GETCARDXREF-BYACCT-EXIT                                 
                                                                                
      *    IF DID-NOT-FIND-ACCT-IN-CARDXREF                                     
           IF FLG-ACCTFILTER-NOT-OK                                             
              GO TO 9000-READ-ACCT-EXIT                                         
           END-IF                                                               
                                                                                
           PERFORM 9300-GETACCTDATA-BYACCT                                      
              THRU 9300-GETACCTDATA-BYACCT-EXIT                                 
                                                                                
           IF DID-NOT-FIND-ACCT-IN-ACCTDAT                                      
              GO TO 9000-READ-ACCT-EXIT                                         
           END-IF                                                               
                                                                                
           MOVE CDEMO-CUST-ID TO WS-CARD-RID-CUST-ID                            
                                                                                
           PERFORM 9400-GETCUSTDATA-BYCUST                                      
              THRU 9400-GETCUSTDATA-BYCUST-EXIT                                 
                                                                                
           IF DID-NOT-FIND-CUST-IN-CUSTDAT                                      
              GO TO 9000-READ-ACCT-EXIT                                         
           END-IF                                                               
                                                                                
                                                                                
           .
```

</details>
 



 
 
### 9000-READ-ACCT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:720-722</code></span>
</div>
Ponto de saída do parágrafo de leitura de conta que encerra o fluxo de processamento de dados da conta de crédito, retornando o controle para a seção chamadora.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 9200-GETCARDXREF-BYACCT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:723-770</code></span>
</div>
Realiza a leitura de um registro no arquivo de referência cruzada de cartões (CARD-XREF) utilizando o índice alternativo ACCTID, buscando informações de cliente e número de cartão associados a uma conta específica. O parágrafo trata os diferentes cenários de resposta da operação CICS READ: em caso de sucesso, popula os campos de ID do cliente e número do cartão; quando o registro não é encontrado, sinaliza erro de filtro de conta e constrói mensagem descritiva; para outros erros, registra detalhes da falha incluindo código de resposta e razão para diagnóstico.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Read the Card file. Access via alternate index ACCTID                
      *                                                                         
           EXEC CICS READ                                                       
                DATASET   (LIT-CARDXREFNAME-ACCT-PATH)                          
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
                  SET INPUT-ERROR                 TO TRUE                       
                  SET FLG-ACCTFILTER-NOT-OK       TO TRUE                       
                  IF WS-RETURN-MSG-OFF                                          
                    MOVE WS-RESP-CD               TO ERROR-RESP                 
                    MOVE WS-REAS-CD               TO ERROR-RESP2                
                    STRING                                                      
                    'Account:'                                                  
                     WS-CARD-RID-ACCT-ID-X                                      
                    ' not found in'                                             
                    ' Cross ref file.  Resp:'                                   
                    ERROR-RESP                                                  
                    ' Reas:'                                                    
                    ERROR-RESP2                                                 
                    DELIMITED BY SIZE                                           
                    INTO WS-RETURN-MSG                                          
                    END-STRING                                                  
                  END-IF                                                        
               WHEN OTHER                                                       
                  SET INPUT-ERROR                 TO TRUE                       
                  SET FLG-ACCTFILTER-NOT-OK                TO TRUE              
                  MOVE 'READ'                     TO ERROR-OPNAME               
                  MOVE LIT-CARDXREFNAME-ACCT-PATH TO ERROR-FILE                 
                  MOVE WS-RESP-CD                 TO ERROR-RESP                 
                  MOVE WS-REAS-CD                 TO ERROR-RESP2                
                  MOVE WS-FILE-ERROR-MESSAGE      TO WS-RETURN-MSG              
      *                                              WS-LONG-MSG                
      *          PERFORM SEND-LONG-TEXT                                         
           END-EVALUATE                                                         
           .
```

</details>
 



 
 
### 9200-GETCARDXREF-BYACCT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:771-773</code></span>
</div>
Ponto de saída do parágrafo que recupera referências cruzadas de cartões por conta. Este parágrafo marca o término da lógica de busca de cartões associados a uma conta específica, permitindo o retorno controlado ao fluxo principal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .
```

</details>
 



 
 
### 9300-GETACCTDATA-BYACCT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:774-820</code></span>
</div>
Parágrafo responsável por recuperar dados de conta do arquivo master de contas através de uma operação CICS READ, utilizando o ID da conta como chave de busca. Processa a resposta da leitura, definindo flags de sucesso quando o registro é encontrado ou sinalizando erros de validação e tratando exceções de acesso ao arquivo, incluindo a construção de mensagens de erro detalhadas com códigos de resposta CICS.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS READ                                                       
                DATASET   (LIT-ACCTFILENAME)                                    
                RIDFLD    (WS-CARD-RID-ACCT-ID-X)                               
                KEYLENGTH (LENGTH OF WS-CARD-RID-ACCT-ID-X)                     
                INTO      (ACCOUNT-RECORD)                                      
                LENGTH    (LENGTH OF ACCOUNT-RECORD)                            
                RESP      (WS-RESP-CD)                                          
                RESP2     (WS-REAS-CD)                                          
           END-EXEC                                                             
                                                                                
           EVALUATE WS-RESP-CD                                                  
               WHEN DFHRESP(NORMAL)                                             
                  SET FOUND-ACCT-IN-MASTER        TO TRUE                       
               WHEN DFHRESP(NOTFND)                                             
                  SET INPUT-ERROR                 TO TRUE                       
                  SET FLG-ACCTFILTER-NOT-OK       TO TRUE                       
      *           SET DID-NOT-FIND-ACCT-IN-ACCTDAT TO TRUE                      
                  IF WS-RETURN-MSG-OFF                                          
                    MOVE WS-RESP-CD               TO ERROR-RESP                 
                    MOVE WS-REAS-CD               TO ERROR-RESP2                
                    STRING                                                      
                    'Account:'                                                  
                     WS-CARD-RID-ACCT-ID-X                                      
                    ' not found in'                                             
                    ' Acct Master file.Resp:'                                   
                    ERROR-RESP                                                  
                    ' Reas:'                                                    
                    ERROR-RESP2                                                 
                    DELIMITED BY SIZE                                           
                    INTO WS-RETURN-MSG                                          
                    END-STRING                                                  
                  END-IF                                                        
      *                                                                         
               WHEN OTHER                                                       
                  SET INPUT-ERROR                 TO TRUE                       
                  SET FLG-ACCTFILTER-NOT-OK                TO TRUE              
                  MOVE 'READ'                     TO ERROR-OPNAME               
                  MOVE LIT-ACCTFILENAME           TO ERROR-FILE                 
                  MOVE WS-RESP-CD                 TO ERROR-RESP                 
                  MOVE WS-REAS-CD                 TO ERROR-RESP2                
                  MOVE WS-FILE-ERROR-MESSAGE      TO WS-RETURN-MSG              
      *                                              WS-LONG-MSG                
      *           PERFORM SEND-LONG-TEXT                                        
           END-EVALUATE                                                         
           .
```

</details>
 



 
 
### SEND-LONG-TEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:896-906</code></span>
</div>
Envia uma mensagem de texto longa para o terminal do usuário, limpando a tela anterior e liberando o teclado, seguido pelo retorno do controle ao CICS. Este parágrafo é utilizado para exibir mensagens informativas ou de erro ao operador durante a interação com o sistema de gerenciamento de cartões de crédito.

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
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:907-915</code></span>
</div>
Parágrafo responsável por finalizar o processamento de texto longo e armazenar a tecla de função (PFKey) pressionada pelo usuário. Utiliza rotina comum copiada (CSSTRPFY) para registrar a entrada do usuário antes de encerrar a execução do parágrafo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           . 
      *****************************************************************         
      *Common code to store PFKey
      ******************************************************************
       COPY 'CSSTRPFY'
           .
```

</details>
 



 
 
### ABEND-ROUTINE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACTVWC.cbl:916-941</code></span>
</div>
Rotina de tratamento de encerramento anormal (ABEND) que captura erros não esperados no programa. Valida se uma mensagem de erro foi fornecida, caso contrário atribui uma mensagem padrão, e envia os dados de ABEND para o terminal CICS antes de finalizar o programa com código de erro '9999'. Utiliza CICS HANDLE ABEND para cancelar o processamento e garantir o encerramento controlado da aplicação.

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
      * Ver: CardDemo_v1.0-15-g27d6c6f-68 Date: 2022-07-19 23:12:32 CDT
      *
```

</details>
 
 
 
 
 
 

 