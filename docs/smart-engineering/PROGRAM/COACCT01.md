# COACCT01
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:1-620</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
O programa COACCT01 é um aplicativo CICS que processa requisições de consulta de contas de cartão de crédito através de filas MQ (Message Queue). Ele recupera mensagens de uma fila de entrada, extrai informações da conta (saldo, limite de crédito, datas de validade e outras), e envia as respostas para uma fila de resposta dedicada. O programa gerencia conexões com múltiplas filas MQ (entrada, saída e erro), trata erros de processamento e mantém correlação entre mensagens de requisição e resposta através de identificadores de correlação e ID de mensagem.


 



## Diagrama
```mermaid
sequenceDiagram
    participant COACCT01 as "COACCT01 Program"
    participant CICS as "CICS"
    participant MQ as "MQ"
    
    COACCT01->>COACCT01: Initialize variables
    COACCT01->>COACCT01: 1000-CONTROL start
    COACCT01->>COACCT01: 2100-OPEN-ERROR-QUEUE
    COACCT01->>CICS: RETRIEVE MQTM
    CICS-->>COACCT01: Return queue name
    COACCT01->>COACCT01: Set INPUT-QUEUE-NAME
    COACCT01->>COACCT01: Set REPLY-QUEUE-NAME
    COACCT01->>COACCT01: 2300-OPEN-INPUT-QUEUE
    COACCT01->>MQ: MQOPEN input queue
    COACCT01->>COACCT01: 2400-OPEN-OUTPUT-QUEUE
    COACCT01->>MQ: MQOPEN output queue
    COACCT01->>COACCT01: 3000-GET-REQUEST
    COACCT01->>MQ: Get message from queue
    MQ-->>COACCT01: Return message
    COACCT01->>COACCT01: 4000-MAIN-PROCESS
    COACCT01->>COACCT01: 8000-TERMINATION
```



## Referências
<div class="badges">

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>
 
</div>
 



## Divisão





 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:9-170</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis e estruturas de dados necessárias para gerenciar a comunicação com filas de mensagens MQ (IBM MQ) e processar informações de contas de cartão de crédito. Inclui campos para controlar o status das filas (resposta, erro e reply), códigos de resposta CICS, informações de data/hora, parâmetros de conexão MQ (handles, nomes de filas, buffers de mensagens), e estruturas de dados para armazenar e formatar respostas de contas com detalhes como saldo, limite de crédito, datas de abertura e expiração. As variáveis suportam a integração entre o sistema de cartão de crédito e a infraestrutura de mensageria MQ para processamento assíncrono de requisições.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WORKING-STORAGE SECTION.                                         
                                                                  
 01 WS-MQ-MSG-FLAG                PIC X(01) VALUE 'N'.            
    88  NO-MORE-MSGS              VALUE 'Y'.                      
                                                                  
 01 WS-RESP-QUEUE-STS            PIC X(01) VALUE 'N'.             
    88  RESP-QUEUE-OPEN          VALUE 'Y'.                       
                                                                  
 01 WS-ERR-QUEUE-STS             PIC X(01) VALUE 'N'.             
    88  ERR-QUEUE-OPEN          VALUE 'Y'.                        
                                                                  
 01 WS-REPLY-QUEUE-STS           PIC X(01) VALUE 'N'.             
    88  REPLY-QUEUE-OPEN         VALUE 'Y'.                       
                                                                  
                                                                  
 01 WS-CICS-RESP-CDS.                                             
    05  WS-CICS-RESP1-CD        PIC S9(08) COMP VALUE ZERO.       
    05  WS-CICS-RESP2-CD        PIC S9(08) COMP VALUE ZERO.       
    05  WS-CICS-RESP1-CD-D      PIC 9(08) VALUE ZERO.             
    05  WS-CICS-RESP2-CD-D      PIC 9(08) VALUE ZERO.             
                                                                  
***********************************************                   
**             DATE FIELDS                   **                   
***********************************************                   
 01 WS-DATE-TIME.                                                 
    10 WS-ABS-TIME                  PIC S9(15) COMP-3 VALUE ZERO. 
    10 WS-MMDDYYYY                  PIC X(10) VALUE SPACES.       
    10 WS-TIME                      PIC X(8)  VALUE SPACES.       
***********************************************                   
**             MQ FIELDS                     **                   
***********************************************                   
 01 MQ-QUEUE                        PIC X(48).                    
 01 MQ-QUEUE-REPLY                  PIC X(48).                    
 01 MQ-HCONN                        PIC S9(09) BINARY VALUE 0.    
 01 MQ-CONDITION-CODE               PIC S9(09) BINARY VALUE 0.    
 01 MQ-REASON-CODE                  PIC S9(09) BINARY VALUE 0.    
 01 MQ-HOBJ                         PIC S9(09) BINARY VALUE 0.    
 01 MQ-OPTIONS                      PIC S9(09) BINARY VALUE 0.    
 01 MQ-BUFFER-LENGTH                PIC S9(09) BINARY.            
 01 MQ-BUFFER                       PIC X(1000).                  
 01 MQ-DATA-LENGTH                  PIC S9(09) BINARY.            
 01 MQ-CORRELID                     PIC X(24).                    
 01 MQ-MSG-ID                       PIC X(24).                    
 01 MQ-MSG-COUNT                    PIC 9(09).                    
 01 SAVE-CORELID                    PIC X(24).                    
 01 SAVE-MSGID                      PIC X(24).                    
 01 SAVE-REPLY2Q                    PIC X(48).                    
 01 MQ-ERR-DISPLAY.                                               
     05 MQ-ERROR-PARA                   PIC X(25) .               
     05 FILLER                          PIC X(02) VALUE SPACES.   
     05 MQ-APPL-RETURN-MESSAGE          PIC X(25).                
     05 FILLER                          PIC X(02) VALUE SPACES.   
     05 MQ-APPL-CONDITION-CODE          PIC 9(02).                
     05 FILLER                          PIC X(02) VALUE SPACES.   
     05 MQ-APPL-REASON-CODE             PIC 9(05).                
     05 FILLER                          PIC X(02) VALUE SPACES.   
     05 MQ-APPL-QUEUE-NAME              PIC X(48).                
                                                                  
                                                                  
 01 MQ-GET-MESSAGE-OPTIONS.                                       
 COPY CMQGMOV.                                                    
                                                                  
                                                                  
 01 MQ-PUT-MESSAGE-OPTIONS.                                       
 COPY CMQPMOV.                                                    
                                                                  
                                                                  
 01 MQ-MESSAGE-DESCRIPTOR.                                        
 COPY CMQMDV.                                                     
                                                                  
                                                                  
 01 MQ-OBJECT-DESCRIPTOR.                                         
 COPY CMQODV.                                                     
                                                                  
                                                                  
 01 MQ-CONSTANTS.                                                 
 COPY CMQV.                                                       
                                                                  
 01 MQ-GET-QUEUE-MESSAGE.                                         
 COPY CMQTML.                                                     
                                                                  
 01  QUEUE-INFO.                                                  
     05 QMGR-NAME                   PIC X(48) VALUE SPACES.       
     05 INPUT-QUEUE-NAME            PIC X(48) VALUE SPACES.       
     05 REPLY-QUEUE-NAME            PIC X(48) VALUE SPACES.       
     05 ERROR-QUEUE-NAME            PIC X(48) VALUE SPACES.       
                                                                  
 01 INPUT-QUEUE-HANDLE              PIC S9(09) BINARY VALUE 0.    
                                                                  
 01 OUTPUT-QUEUE-HANDLE             PIC S9(09) BINARY VALUE 0.    
                                                                  
 01 ERROR-QUEUE-HANDLE              PIC S9(09) BINARY VALUE 0.    
                                                                  
 01 QMGR-HANDLE-CONN                PIC S9(09) BINARY VALUE 0.    
 01 QUEUE-MESSAGE                   PIC X(1000).                  
 01 REQUEST-MESSAGE                 PIC X(1000).                  
 01 REPLY-MESSAGE                   PIC X(1000).                  
 01 ERROR-MESSAGE                   PIC X(1000).                  
 01 REQUEST-MSG-COPY.                                             
    10 WS-FUNC                      PIC X(04) VALUE SPACES.       
    10 WS-KEY                       PIC 9(11) VALUE ZEROES.       
    10 WS-FILLER                    PIC X(985) VALUE SPACES.      
                                                                  
       01 WS-VARIABLES.                                                 01251000
          05 LIT-ACCTFILENAME                      PIC X(8)             01251100
                                                   VALUE 'ACCTDAT '.    01251200
          05 WS-RESP-CD                          PIC S9(09) COMP        01251300
                                                   VALUE ZEROS.         01251400
          05 WS-REAS-CD                          PIC S9(09) COMP        01251500
                                                   VALUE ZEROS.         01251600
         05  WS-XREF-RID.                                               01251700
           10  WS-CARD-RID-CARDNUM                 PIC X(16).           01252000
           10  WS-CARD-RID-CUST-ID                 PIC 9(09).           01253000
           10  WS-CARD-RID-CUST-ID-X REDEFINES                          01254000
                  WS-CARD-RID-CUST-ID              PIC X(09).           01255000
           10  WS-CARD-RID-ACCT-ID                 PIC 9(11).           01256000
           10  WS-CARD-RID-ACCT-ID-X REDEFINES                          01257000
                  WS-CARD-RID-ACCT-ID              PIC X(11).           01258000
                                                                        01259000
       01 WS-ACCT-RESPONSE.                                             01259107
                                                                        01259207
           05  WS-ACCT-LBL                       PIC X(13) VALUE        01259307
                                                     'ACCOUNT ID : '.   01259407
           05  WS-ACCT-ID                        PIC 9(11) VALUE ZEROES.01259507
           05  WS-STATUS-LBL                     PIC X(17) VALUE        01259608
                                                'ACCOUNT STATUS : '.    01259707
           05  WS-ACCT-ACTIVE-STATUS             PIC X(01) VALUE SPACES.01259807
           05  WS-CURR-BAL-LBL                   PIC X(10) VALUE        01259907
                                                     'BALANCE : '.      01260007
           05  WS-ACCT-CURR-BAL                  PIC S9(10)V99          01260107
                                                           VALUE ZEROES.01260207
           05  WS-CRDT-LMT-LBL                   PIC X(15) VALUE        01260307
                                                 'CREDIT LIMIT : '.     01260407
           05  WS-ACCT-CREDIT-LIMIT              PIC S9(10)V99          01260507
                                                           VALUE ZEROES.01260607
           05  WS-CASH-LIMIT-LBL                 PIC X(13) VALUE        01260707
                                                 'CASH LIMIT : '.       01260807
           05  WS-ACCT-CASH-CREDIT-LIMIT         PIC S9(10)V99          01260909
                                                           VALUE ZEROES.01261007
           05  WS-OPEN-DATE-LBL                  PIC X(12) VALUE        01261107
                                                 'OPEN DATE : '.        01261207
           05  WS-ACCT-OPEN-DATE                 PIC X(10) VALUE SPACES.01261307
           05  WS-EXPR-DATE-LBL                  PIC X(12) VALUE        01261407
                                                 'EXPR DATE : '.        01261507
           05  WS-ACCT-EXPIRAION-DATE            PIC X(10) VALUE SPACES.01261607
           05  WS-REISSUE-DT-LBL                 PIC X(12) VALUE        01261707
                                                 'REIS DATE : '.        01261807
           05  WS-ACCT-REISSUE-DATE              PIC X(10) VALUE SPACES.01261907
           05  WS-CURR-CYC-CREDIT-LBL            PIC X(13) VALUE        01262007
                                                 'CREDIT BAL : '.       01262107
           05  WS-ACCT-CURR-CYC-CREDIT           PIC S9(10)V99          01262207
                                                           VALUE ZEROES.01262307
           05  WS-CURR-CYC-DEBIT-LBL             PIC X(12) VALUE        01262407
                                                 'DEBIT BAL : '.        01262507
           05  WS-ACCT-CURR-CYC-DEBIT            PIC S9(10)V99          01262607
                                                           VALUE ZEROES.01262707
           05  WS-ACCT-GRP-LBL                   PIC X(11) VALUE        01262807
                                                 'GROUP ID : '.         01262907
           05  WS-ACCT-GROUP-ID                  PIC X(10) VALUE SPACES.01263010
      *ACCOUNT RECORD LAYOUT                                            01263107
       COPY CVACT01Y.                                                   01263207
                                                                        01263307
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:170-172</code></span>
</div>
A seção de ligação que define a interface de comunicação entre o programa COBOL e rotinas externas ou chamadores, permitindo a passagem de parâmetros e dados compartilhados entre módulos da aplicação de gerenciamento de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

                                                                  
 LINKAGE SECTION.
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 1000-CONTROL
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:177-220</code></span>
</div>
Parágrafo de controle principal que orquestra o fluxo de processamento da aplicação de gerenciamento de cartões de crédito. Inicializa variáveis de fila de mensagens, recupera o nome da fila de entrada através da API CICS RETRIEVE, abre as filas de erro, entrada e saída, e coordena o processamento de requisições de transações até que não haja mais mensagens disponíveis, finalizando com a terminação da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE SPACES TO                                              
                    INPUT-QUEUE-NAME                              
                    QMGR-NAME                                     
                    QUEUE-MESSAGE                                 
                                                                  
      INITIALIZE MQ-ERR-DISPLAY                                   
                                                                  
     PERFORM 2100-OPEN-ERROR-QUEUE                                
******************************************************************
* GET THE QUEUE NAME WHICH STARTED THE TRANSACTION               *
******************************************************************
     EXEC CICS
       INTO(MQTM)                                                 
       RESP(WS-CICS-RESP1-CD)                                     
       RESP2(WS-CICS-RESP2-CD)                                    
     END-EXEC                                                     
     IF WS-CICS-RESP1-CD =  DFHRESP(NORMAL)                       
       MOVE MQTM-QNAME  TO INPUT-QUEUE-NAME                       
       MOVE 'CARD.DEMO.REPLY.ACCT' TO REPLY-QUEUE-NAME            

       MOVE 'CICS RETREIVE' TO MQ-ERROR-PARA                      
       MOVE WS-CICS-RESP1-CD TO WS-CICS-RESP1-CD-D                
       MOVE WS-CICS-RESP2-CD TO WS-CICS-RESP2-CD                  
       STRING 'RESP: ', WS-CICS-RESP1-CD-D , WS-CICS-RESP2-CD-D,  
              'END' DELIMITED BY
              INTO MQ-APPL-RETURN-MESSAGE                         
       END-STRING                                                 
                                                                  
             PERFORM 9000-ERROR                                         01329207
       PERFORM 8000-TERMINATION                                   
     END-IF                                                       
                                                                  
     PERFORM 2300-OPEN-INPUT-QUEUE                                
     PERFORM 2400-OPEN-OUTPUT-QUEUE                               
     PERFORM 3000-GET-REQUEST                                     
     PERFORM 4000-MAIN-PROCESS
             NO-MORE-MSGS                                         
                                                                  
     PERFORM 8000-TERMINATION.                                    
                                                                  
     .
```

</details>
 



 
 
### 2300-OPEN-INPUT-QUEUE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:221-253</code></span>
</div>
Abre uma fila de entrada do IBM MQ para processamento de mensagens recebidas, configurando as opções necessárias para leitura compartilhada com preservação de contexto. Realiza a chamada à API MQOPEN e, em caso de sucesso, armazena o handle da fila para uso posterior; se ocorrer erro, registra as informações de diagnóstico e executa o procedimento de encerramento da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* OPEN-INPUT WILL OPEN A QUEUE FOR GET PROCESSING                 
                                                                  
                                                                  
     MOVE SPACES           TO MQOD-OBJECTQMGRNAME                 
     MOVE INPUT-QUEUE-NAME TO MQOD-OBJECTNAME                     
                                                                  
     COMPUTE MQ-OPTIONS = MQOO-INPUT-SHARED                       
                        + MQOO-SAVE-ALL-CONTEXT                   
                        + MQOO-FAIL-IF-QUIESCING                  
                                                                  
     CALL 'MQOPEN' USING QMGR-HANDLE-CONN                         
                         MQ-OBJECT-DESCRIPTOR                     
                         MQ-OPTIONS                               
                         MQ-HOBJ                                  
                         MQ-CONDITION-CODE                        
                         MQ-REASON-CODE                           
                                                                  
     EVALUATE MQ-CONDITION-CODE                                   
         WHEN MQCC-OK                                             
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE MQ-HOBJ           TO INPUT-QUEUE-HANDLE        
              SET  REPLY-QUEUE-OPEN  TO
         WHEN
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE INPUT-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME        
              MOVE 'INP MQOPEN ERR'  TO MQ-APPL-RETURN-MESSAGE    
              PERFORM 9000-ERROR                                  
              PERFORM 8000-TERMINATION                            
     END-EVALUATE.
```

</details>
 



 
 
### 2400-OPEN-OUTPUT-QUEUE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:254-287</code></span>
</div>
Abre uma fila de saída no IBM MQ para operações de envio de mensagens (PUT). O parágrafo configura o descritor de objeto com o nome da fila de resposta, define as opções de abertura (saída, contexto de passagem e falha em quiescência) e invoca a chamada MQOPEN. Caso a abertura seja bem-sucedida, armazena o handle da fila; em caso de erro, registra os códigos de condição e razão, executa tratamento de erro e encerra a aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* OPEN-OUTPUT WILL OPEN A QUEUE FOR PUT PROCESSING                
                                                                  
                                                                  
     MOVE SPACES            TO MQOD-OBJECTQMGRNAME                
     MOVE REPLY-QUEUE-NAME  TO MQOD-OBJECTNAME                    
                                                                  
     COMPUTE MQ-OPTIONS = MQOO-OUTPUT                             
                        + MQOO-PASS-ALL-CONTEXT                   
                        + MQOO-FAIL-IF-QUIESCING                  
                                                                  
     CALL 'MQOPEN' USING QMGR-HANDLE-CONN                         
                         MQ-OBJECT-DESCRIPTOR                     
                         MQ-OPTIONS                               
                         MQ-HOBJ                                  
                         MQ-CONDITION-CODE                        
                         MQ-REASON-CODE                           
                                                                  
     EVALUATE MQ-CONDITION-CODE                                   
         WHEN MQCC-OK                                             
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE MQ-HOBJ           TO OUTPUT-QUEUE-HANDLE       
              SET  RESP-QUEUE-OPEN   TO
         WHEN
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE REPLY-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME        
              MOVE 'OUT MQOPEN ERR'  TO MQ-APPL-RETURN-MESSAGE    
              PERFORM 9000-ERROR                                  
              PERFORM 8000-TERMINATION                            
     END-EVALUATE.
```

</details>
 



 
 
### 2100-OPEN-ERROR-QUEUE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:288-323</code></span>
</div>
Abre uma fila de mensagens MQ denominada 'CARD.DEMO.ERROR' para operações de envio (PUT), configurando as opções necessárias para passar contexto e falhar em caso de quiescência. Caso a abertura seja bem-sucedida, armazena o handle da fila; caso contrário, registra o erro e encerra a aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* OPEN-OUTPUT WILL OPEN A QUEUE FOR PUT PROCESSING                
                                                                  
                                                                  
     MOVE 'CARD.DEMO.ERROR' TO ERROR-QUEUE-NAME                   
     MOVE SPACES            TO MQOD-OBJECTQMGRNAME                
     MOVE ERROR-QUEUE-NAME  TO MQOD-OBJECTNAME                    
                                                                  
     COMPUTE MQ-OPTIONS = MQOO-OUTPUT                             
                        + MQOO-PASS-ALL-CONTEXT                   
                        + MQOO-FAIL-IF-QUIESCING                  
                                                                  
     CALL 'MQOPEN' USING QMGR-HANDLE-CONN                         
                         MQ-OBJECT-DESCRIPTOR                     
                         MQ-OPTIONS                               
                         MQ-HOBJ                                  
                         MQ-CONDITION-CODE                        
                         MQ-REASON-CODE                           
                                                                  
     EVALUATE MQ-CONDITION-CODE                                   
         WHEN MQCC-OK                                             
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE MQ-HOBJ           TO ERROR-QUEUE-HANDLE        
              SET  ERR-QUEUE-OPEN   TO
         WHEN
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE ERROR-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME        
              MOVE 'ERR MQOPEN ERR'  TO MQ-APPL-RETURN-MESSAGE    
              DISPLAY MQ-ERR-DISPLAY                              
              PERFORM 8000-TERMINATION                            
     END-EVALUATE.
```

</details>
 



 
 
### 4000-MAIN-PROCESS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:324-332</code></span>
</div>
Parágrafo responsável pelo fluxo principal de processamento da aplicação, que executa um ponto de sincronização (SYNCPOINT) para garantir a integridade transacional e, em seguida, invoca a rotina de obtenção de requisições do cliente para iniciar o ciclo de processamento de operações de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC
          SYNCPOINT                                               
     END-EXEC                                                     
                                                                  
     PERFORM 3000-GET-REQUEST                                     
     .
```

</details>
 



 
 
### 3000-GET-REQUEST
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:333-388</code></span>
</div>
Parágrafo responsável por recuperar mensagens da fila de entrada MQ (Message Queue) com timeout de 5 segundos. Configura as opções de GET para sincronização, conversão de dados e espera por mensagens, executando a chamada MQGET para obter dados do buffer. Ao receber uma mensagem com sucesso, extrai os identificadores de mensagem, correlação e fila de resposta, armazenando-os em variáveis de trabalho e acionando o processamento da requisição. Em caso de erro ou indisponibilidade de mensagens, registra a condição de erro e inicia o procedimento de encerramento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* GET WILL GET A MESSAGE FROM THE
*** ADDED 5000 MS (5 SECS) AS THE WAIT INTERVAL FOR GET           
     MOVE 5000                            TO MQGMO-WAITINTERVAL   
     MOVE SPACES                          TO MQ-CORRELID          
     MOVE SPACES                          TO MQ-MSG-ID            
     MOVE INPUT-QUEUE-NAME                TO MQ-QUEUE             
     MOVE INPUT-QUEUE-HANDLE              TO MQ-HOBJ              
     MOVE 1000                            TO MQ-BUFFER-LENGTH     
     MOVE MQMI-NONE         TO MQMD-MSGID                         
     MOVE MQCI-NONE         TO MQMD-CORRELID                      
     INITIALIZE REQUEST-MSG-COPY  REPLACING NUMERIC BY
                                                                  
     COMPUTE MQGMO-OPTIONS = MQGMO-SYNCPOINT                      
                           + MQGMO-FAIL-IF-QUIESCING              
                           + MQGMO-CONVERT                        
                           + MQGMO-WAIT                           
                                                                  
     CALL 'MQGET'  USING MQ-HCONN                                 
                         MQ-HOBJ                                  
                         MQ-MESSAGE-DESCRIPTOR                    
                         MQ-GET-MESSAGE-OPTIONS                   
                         MQ-BUFFER-LENGTH                         
                         MQ-BUFFER                                
                         MQ-DATA-LENGTH                           
                         MQ-CONDITION-CODE                        
                         MQ-REASON-CODE                           
                                                                  
                                                                  
     IF MQ-CONDITION-CODE = MQCC-OK                               
        MOVE MQMD-MSGID        TO MQ-MSG-ID                       
        MOVE MQMD-CORRELID     TO MQ-CORRELID                     
        MOVE MQMD-REPLYTOQ     TO MQ-QUEUE-REPLY                  
        MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE          
        MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE             
        MOVE MQ-BUFFER         TO REQUEST-MESSAGE                 
        MOVE MQ-CORRELID       TO SAVE-CORELID                    
        MOVE MQ-QUEUE-REPLY    TO SAVE-REPLY2Q                    
        MOVE MQ-MSG-ID         TO SAVE-MSGID                      
        MOVE REQUEST-MESSAGE   TO REQUEST-MSG-COPY                
        PERFORM 4000-PROCESS-REQUEST-REPLY                        
        ADD  1                 TO MQ-MSG-COUNT                    

        IF MQ-REASON-CODE  =  MQRC-NO-MSG-AVAILABLE               
          SET NO-MORE-MSGS             TO
                                                                  

           MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE       
           MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE          
           MOVE INPUT-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME           
           MOVE 'INP MQGET ERR:'  TO MQ-APPL-RETURN-MESSAGE       
           PERFORM 9000-ERROR                                     
           PERFORM 8000-TERMINATION                               
       END-IF                                                     
     END-IF.
```

</details>
 



 
 
### 4000-PROCESS-REQUEST-REPLY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:389-460</code></span>
</div>
Processa requisições de consulta de conta de cartão de crédito através de CICS, realizando leitura no arquivo de contas (ACCTFILE) baseada no ID da conta fornecido. Valida os parâmetros de entrada (função 'INQA' e chave válida) e, em caso de sucesso, extrai dados da conta como saldo atual, limite de crédito, datas de abertura e expiração, além de informações do ciclo de faturamento, movimentando-os para a estrutura de resposta. Em caso de erro (conta não encontrada ou falha na leitura), constrói mensagem de erro descritiva e executa rotinas de tratamento de exceção e encerramento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE SPACES TO REPLY-MESSAGE                                 
     INITIALIZE WS-DATE-TIME REPLACING NUMERIC BY
     IF WS-FUNC = 'INQA' AND WS-KEY >
              MOVE WS-KEY       TO  WS-CARD-RID-ACCT-ID                 03700106
                                                                        03700206
           EXEC CICS READ                                               03700306
                DATASET   (LIT-ACCTFILENAME)                            03700406
                RIDFLD    (WS-CARD-RID-ACCT-ID-X)                       03700506
                KEYLENGTH (LENGTH OF WS-CARD-RID-ACCT-ID-X)             03700606
                INTO      (ACCOUNT-RECORD)                              03700706
                LENGTH    (LENGTH OF ACCOUNT-RECORD)                    03700806
                RESP      (WS-RESP-CD)                                  03700906
                RESP2     (WS-REAS-CD)                                  03701006
           END-EXEC                                                     03701106
                                                                        03701206
           EVALUATE WS-RESP-CD                                          03701306
               WHEN DFHRESP(NORMAL)                                     03701406
                    MOVE ACCT-ID          TO WS-ACCT-ID                 03701510
                    MOVE ACCT-ACTIVE-STATUS                             03701610
                                          TO WS-ACCT-ACTIVE-STATUS      03701710
                    MOVE ACCT-CURR-BAL    TO WS-ACCT-CURR-BAL           03701810
                    MOVE ACCT-CREDIT-LIMIT                              03701910
                                          TO WS-ACCT-CREDIT-LIMIT       03702110
                    MOVE ACCT-CASH-CREDIT-LIMIT                         03702210
                                          TO WS-ACCT-CASH-CREDIT-LIMIT  03702310
                    MOVE ACCT-OPEN-DATE   TO WS-ACCT-OPEN-DATE          03702410
                    MOVE ACCT-EXPIRAION-DATE                            03702510
                                          TO WS-ACCT-EXPIRAION-DATE     03702610
                    MOVE ACCT-REISSUE-DATE                              03702710
                                          TO WS-ACCT-REISSUE-DATE       03702810
                    MOVE ACCT-CURR-CYC-CREDIT                           03702910
                                          TO WS-ACCT-CURR-CYC-CREDIT    03703010
                    MOVE ACCT-CURR-CYC-DEBIT                            03703110
                                          TO WS-ACCT-CURR-CYC-DEBIT     03703210
                    MOVE ACCT-GROUP-ID    TO WS-ACCT-GROUP-ID           03703310
                    MOVE WS-ACCT-RESPONSE TO REPLY-MESSAGE              03703510
                    PERFORM 4100-PUT-REPLY                              03703610
               WHEN DFHRESP(NOTFND)                                     03703710
                    STRING 'INVALID REQUEST PARAMETERS '                03703810
                           'ACCT ID : 'WS-KEY                           03703910
                           DELIMITED BY SIZE                            03704010
                           INTO                                         03704110
                           REPLY-MESSAGE                                03704210
                    END-STRING                                          03704310
                    PERFORM 4100-PUT-REPLY                              03704410
      *                                                                 03704510
               WHEN OTHER                                               03704610
                                                                  
           MOVE WS-RESP-CD        TO MQ-APPL-CONDITION-CODE       
           MOVE WS-REAS-CD        TO MQ-APPL-REASON-CODE          
           MOVE INPUT-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME           
           MOVE 'ERROR WHILE READING ACCTFILE'                    
                                  TO MQ-APPL-RETURN-MESSAGE       
                  PERFORM 9000-ERROR                                    03705407
            PERFORM 8000-TERMINATION                              
      *           PERFORM SEND-LONG-TEXT                                03705603
           END-EVALUATE                                                 03705703
           ELSE                                                         03705805
                    STRING 'INVALID REQUEST PARAMETERS '                03705905
                           'ACCT ID : 'WS-KEY                           03706005
                           'FUNCTION : 'WS-FUNC                         03706105
                           DELIMITED BY SIZE                            03706205
                           INTO                                         03706305
                           REPLY-MESSAGE                                03706405
                    END-STRING                                          03706505
                    PERFORM 4100-PUT-REPLY                              03706610
     END-IF                                                       
                                                                  
                                                                  
     .
```

</details>
 



 
 
### 4100-PUT-REPLY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:461-499</code></span>
</div>
Parágrafo responsável por enviar uma mensagem de resposta para a fila MQ (Message Queue). Configura os atributos da mensagem, incluindo ID da mensagem, ID de correlação e formato, além de definir opções de PUT como sincronização de ponto e contexto padrão. Realiza a chamada à API MQPUT para colocar a mensagem na fila de saída e trata o resultado da operação, executando rotinas de erro caso a operação falhe.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* PUT WILL PUT A MESSAGE ON THE QUEUE AND CONVERT IT TO A
                                                                  
                                                                  
     MOVE REPLY-MESSAGE                TO MQ-BUFFER               
     MOVE 1000                         TO MQ-BUFFER-LENGTH        
     MOVE SAVE-MSGID                   TO MQMD-MSGID              
     MOVE SAVE-CORELID                 TO MQMD-CORRELID           
     MOVE MQFMT-STRING                 TO MQMD-FORMAT             
                                                                  
     COMPUTE MQMD-CODEDCHARSETID      =  MQCCSI-Q-MGR             
                                                                  
     COMPUTE MQPMO-OPTIONS = MQPMO-SYNCPOINT                      
                           + MQPMO-DEFAULT-CONTEXT                
                           + MQPMO-FAIL-IF-QUIESCING              
                                                                  
     CALL 'MQPUT'  USING MQ-HCONN                                 
                         OUTPUT-QUEUE-HANDLE                      
                         MQ-MESSAGE-DESCRIPTOR                    
                         MQ-PUT-MESSAGE-OPTIONS                   
                         MQ-BUFFER-LENGTH                         
                         MQ-BUFFER                                
                         MQ-CONDITION-CODE                        
                         MQ-REASON-CODE                           
                                                                  
     EVALUATE MQ-CONDITION-CODE                                   
         WHEN MQCC-OK                                             
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
         WHEN
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE REPLY-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME        
              MOVE 'MQPUT ERR'       TO MQ-APPL-RETURN-MESSAGE    
              PERFORM 9000-ERROR                                  
              PERFORM 8000-TERMINATION                            
     END-EVALUATE.
```

</details>
 



 
 
### 9000-ERROR
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:500-536</code></span>
</div>
Parágrafo responsável por enviar mensagens de erro para uma fila MQ (Message Queue). Formata a mensagem de erro, configura os parâmetros de envio (sincronização, contexto padrão e opções de falha) e executa a chamada MQPUT para colocar a mensagem na fila de erros. Avalia o código de condição retornado: se bem-sucedido, armazena os códigos de condição e razão; caso contrário, registra os detalhes do erro, exibe a mensagem e executa o procedimento de encerramento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* PUT WILL PUT A MESSAGE ON THE QUEUE AND CONVERT IT TO A
                                                                  
                                                                  
     MOVE MQ-ERR-DISPLAY               TO ERROR-MESSAGE,          
     MOVE ERROR-MESSAGE                TO MQ-BUFFER               
     MOVE 1000                         TO MQ-BUFFER-LENGTH        
     MOVE MQFMT-STRING                 TO MQMD-FORMAT             
                                                                  
     COMPUTE MQMD-CODEDCHARSETID      =  MQCCSI-Q-MGR             
                                                                  
     COMPUTE MQPMO-OPTIONS = MQPMO-SYNCPOINT                      
                           + MQPMO-DEFAULT-CONTEXT                
                           + MQPMO-FAIL-IF-QUIESCING              
                                                                  
     CALL 'MQPUT'  USING MQ-HCONN                                 
                         ERROR-QUEUE-HANDLE                       
                         MQ-MESSAGE-DESCRIPTOR                    
                         MQ-PUT-MESSAGE-OPTIONS                   
                         MQ-BUFFER-LENGTH                         
                         MQ-BUFFER                                
                         MQ-CONDITION-CODE                        
                         MQ-REASON-CODE                           
                                                                  
     EVALUATE MQ-CONDITION-CODE                                   
         WHEN MQCC-OK                                             
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
         WHEN
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE ERROR-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME        
              MOVE 'MQPUT ERR'       TO MQ-APPL-RETURN-MESSAGE    
              DISPLAY MQ-ERR-DISPLAY                              
              PERFORM 8000-TERMINATION                            
     END-EVALUATE.                                                
     .
```

</details>
 



 
 
### 8000-TERMINATION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:537-550</code></span>
</div>
Parágrafo responsável pela finalização controlada do programa, garantindo o encerramento adequado de todos os recursos. Realiza o fechamento de três filas de mensagens (entrada, saída e erro) caso estejam abertas, antes de retornar o controle ao CICS e encerrar a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF REPLY-QUEUE-OPEN                                          
        PERFORM 5000-CLOSE-INPUT-QUEUE                            
     END-IF                                                       
     IF RESP-QUEUE-OPEN                                           
        PERFORM 5100-CLOSE-OUTPUT-QUEUE                           
     END-IF                                                       
     IF ERR-QUEUE-OPEN                                            
        PERFORM 5200-CLOSE-ERROR-QUEUE                            
     END-IF                                                       
     EXEC CICS RETURN END-EXEC                                    
     GOBACK.
```

</details>
 



 
 
### 5000-CLOSE-INPUT-QUEUE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:551-572</code></span>
</div>
Encerra a conexão com a fila de entrada MQ (Message Queue) através da chamada à API MQCLOSE, passando o handle do objeto e as opções de fechamento. Avalia o código de condição retornado e, em caso de sucesso, armazena os códigos de condição e razão nas variáveis de aplicação; em caso de erro, registra a mensagem de falha e executa o procedimento de encerramento da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE INPUT-QUEUE-NAME           TO MQ-QUEUE                  
     MOVE INPUT-QUEUE-HANDLE         TO MQ-HOBJ                   
     COMPUTE MQ-OPTIONS = MQCO-NONE                               
                                                                  
     CALL 'MQCLOSE' USING MQ-HCONN                                
                          MQ-HOBJ                                 
                          MQ-OPTIONS                              
                          MQ-CONDITION-CODE                       
                          MQ-REASON-CODE                          
                                                                  
     EVALUATE MQ-CONDITION-CODE                                   
         WHEN MQCC-OK                                             
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
         WHEN
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE INPUT-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME        
              MOVE 'MQCLOSE ERR'     TO MQ-APPL-RETURN-MESSAGE    
              PERFORM 8000-TERMINATION                            
     END-EVALUATE.
```

</details>
 



 
 
### 5100-CLOSE-OUTPUT-QUEUE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:573-595</code></span>
</div>
Encerra a conexão com a fila de saída do MQ (Message Queue) chamando a API MQCLOSE. O parágrafo move o identificador da fila para as variáveis de controle do MQ, executa o fechamento com opções padrão e avalia o código de condição retornado. Em caso de sucesso, registra os códigos de retorno; em caso de erro, armazena a mensagem de erro e executa o procedimento de encerramento da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE REPLY-QUEUE-NAME            TO MQ-QUEUE                 
     MOVE OUTPUT-QUEUE-HANDLE         TO MQ-HOBJ                  
     COMPUTE MQ-OPTIONS = MQCO-NONE                               
                                                                  
     CALL 'MQCLOSE' USING MQ-HCONN                                
                          MQ-HOBJ                                 
                          MQ-OPTIONS                              
                          MQ-CONDITION-CODE                       
                          MQ-REASON-CODE                          
                                                                  
     EVALUATE MQ-CONDITION-CODE                                   
         WHEN MQCC-OK                                             
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
         WHEN
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE INPUT-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME        
              MOVE 'MQCLOSE ERR'     TO MQ-APPL-RETURN-MESSAGE    
              PERFORM 8000-TERMINATION                            
     END-EVALUATE.
```

</details>
 



 
 
### 5200-CLOSE-ERROR-QUEUE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COACCT01.cbl:596-618</code></span>
</div>
Encerra a conexão com a fila de erros do MQ (Message Queue) através da chamada à API MQCLOSE, passando o handle da fila e as opções de fechamento. Avalia o código de condição retornado e, em caso de sucesso, armazena os códigos de condição e razão; caso contrário, registra a mensagem de erro, executa o tratamento de erro e encerra a aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE ERROR-QUEUE-NAME          TO MQ-QUEUE                   
     MOVE ERROR-QUEUE-HANDLE         TO MQ-HOBJ                   
     COMPUTE MQ-OPTIONS = MQCO-NONE                               
                                                                  
     CALL 'MQCLOSE' USING MQ-HCONN                                
                          MQ-HOBJ                                 
                          MQ-OPTIONS                              
                          MQ-CONDITION-CODE                       
                          MQ-REASON-CODE                          
                                                                  
     EVALUATE MQ-CONDITION-CODE                                   
         WHEN MQCC-OK                                             
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
         WHEN
              MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE    
              MOVE MQ-REASON-CODE    TO MQ-APPL-REASON-CODE       
              MOVE ERROR-QUEUE-NAME  TO MQ-APPL-QUEUE-NAME        
              MOVE 'MQCLOSE ERR'     TO MQ-APPL-RETURN-MESSAGE    
              PERFORM 9000-ERROR                                  
              PERFORM 8000-TERMINATION                            
     END-EVALUATE.
```

</details>
 
 
 
 
 
 

 