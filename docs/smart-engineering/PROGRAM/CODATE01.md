# CODATE01
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:1-524</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
O programa CODATE01 é um processador de mensagens MQ (Message Queue) que recupera requisições de fila, processa dados de data/hora e envia respostas através de filas de resposta. Ele estabelece conexões com múltiplas filas MQ (entrada, saída e erro), implementa tratamento robusto de erros com logging em fila de erro, e integra-se com CICS para recuperar informações de contexto de transação. O programa processa mensagens contendo função e chave de conta, aplicando lógica de negócio de cartão de crédito e retornando resultados formatados na fila de resposta designada.


 




 



## Divisão





 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:9-119</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis globais utilizadas para gerenciar a integração com IBM MQ (Message Queue) e processamento de mensagens no sistema de cartão de crédito. Inclui estruturas para controle de filas (request, reply e error), códigos de resposta CICS, informações de data/hora, handles de conexão e buffers de mensagens, além de cópias de estruturas padrão do MQ (CMQGMOV, CMQPMOV, CMQMDV, CMQODV, CMQV e CMQTML) necessárias para operações de enfileiramento e comunicação assíncrona entre componentes da aplicação.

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
                                                                  
       01 WS-VARIABLES.                                                 01140012
          05 LIT-ACCTFILENAME                      PIC X(8)             01150012
                                                   VALUE 'ACCTDAT '.    01160012
          05 WS-RESP-CD                          PIC S9(09) COMP        01170012
                                                   VALUE ZEROS.         01180012
          05 WS-REAS-CD                          PIC S9(09) COMP        01190012
                                                   VALUE ZEROS.         01200012
                                                                        01210012
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:119-121</code></span>
</div>
A seção que define as variáveis compartilhadas entre programas COBOL, permitindo a passagem de parâmetros e dados entre o programa chamador e o programa chamado. Utilizada para estabelecer a interface de comunicação entre módulos da aplicação de gerenciamento de cartão de crédito, facilitando a integração entre diferentes componentes do sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

                                                                  
 LINKAGE SECTION.
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 1000-CONTROL
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:126-169</code></span>
</div>
Parágrafo de controle principal que orquestra o fluxo de processamento da aplicação de gerenciamento de cartões de crédito. Inicializa variáveis de fila de mensagens, recupera o nome da fila que iniciou a transação via CICS RETRIEVE, abre as filas de entrada e saída do MQ (Message Queue), e coordena o processamento de requisições através de chamadas sequenciais aos módulos de obtenção de mensagens e processamento principal, finalizando com a terminação da aplicação.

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
       MOVE 'CARD.DEMO.REPLY.DATE' TO REPLY-QUEUE-NAME            

       MOVE 'CICS RETRIEVE' TO MQ-ERROR-PARA                      
       MOVE WS-CICS-RESP1-CD TO WS-CICS-RESP1-CD-D                
       MOVE WS-CICS-RESP2-CD TO WS-CICS-RESP2-CD                  
       STRING 'RESP: ', WS-CICS-RESP1-CD-D , WS-CICS-RESP2-CD-D,  
              'END' DELIMITED BY
              INTO MQ-APPL-RETURN-MESSAGE                         
       END-STRING                                                 
                                                                  
             PERFORM 9000-ERROR                                         01570012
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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:170-202</code></span>
</div>
Abre uma fila de entrada do IBM MQ para processamento de mensagens de entrada, configurando as opções necessárias para leitura compartilhada com preservação de contexto. Realiza a chamada à API MQOPEN e, em caso de sucesso, armazena o handle da fila aberta; caso contrário, registra o erro e executa o procedimento de encerramento da aplicação.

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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:203-236</code></span>
</div>
Abre uma fila de saída no IBM MQ para operações de envio (PUT) de mensagens. O parágrafo configura o descritor de objeto MQ com as opções necessárias (OUTPUT, PASS-ALL-CONTEXT e FAIL-IF-QUIESCING), invoca a chamada MQOPEN para estabelecer a conexão com a fila de resposta e trata o resultado da operação, armazenando o handle da fila aberta ou executando rotinas de erro e encerramento em caso de falha.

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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:237-272</code></span>
</div>
Abre uma fila de mensagens MQ denominada 'CARD.DEMO.ERROR' para operações de escrita (PUT), configurando as opções necessárias para passar contexto e falhar em caso de quiescência. Caso a abertura seja bem-sucedida, armazena o handle da fila; caso contrário, registra a mensagem de erro e encerra a aplicação.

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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:273-281</code></span>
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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:282-337</code></span>
</div>
Parágrafo responsável por recuperar mensagens da fila de entrada MQ (Message Queue) com timeout de 5 segundos. Configura as opções de GET para sincronização, conversão de dados e espera por mensagens, executando a chamada MQGET para obter a mensagem do buffer. Ao receber uma mensagem com sucesso, extrai os identificadores de mensagem e correlação, salva os dados para processamento posterior e incrementa o contador de mensagens. Em caso de erro ou ausência de mensagens disponíveis, registra a condição de erro e inicia o processo de encerramento.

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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:338-364</code></span>
</div>
Processa a resposta da requisição formatando e exibindo a data e hora do sistema. Obtém o tempo absoluto do CICS, converte-o para formato legível (MM-DD-YYYY e HH:MM:SS), concatena essas informações em uma mensagem de resposta e a envia através da sub-rotina de envio de reply.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE SPACES TO REPLY-MESSAGE                                 
     INITIALIZE WS-DATE-TIME REPLACING NUMERIC BY
                                                                  
     EXEC CICS
          ABSTIME (WS-ABS-TIME)                                   
     END-EXEC                                                     
                                                                  
     EXEC CICS FORMATTIME                                         
          ABSTIME(WS-ABS-TIME)                                    
          MMDDYYYY(WS-MMDDYYYY)                                   
          DATESEP('-')                                            
          TIME(WS-TIME)                                           

     END-EXEC                                                     
                                                                  
     STRING  'SYSTEM DATE : ' WS-MMDDYYYY                         
             'SYSTEM TIME : ' WS-TIME                             
             DELIMITED BY

             REPLY-MESSAGE                                        
     END-STRING                                                   
           PERFORM 4100-PUT-REPLY                                       03610012
                                                                  
                                                                  
     .
```

</details>
 



 
 
### 4100-PUT-REPLY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:365-403</code></span>
</div>
Parágrafo responsável por enviar uma mensagem de resposta para a fila MQ (Message Queue). Configura os atributos da mensagem, incluindo ID da mensagem, ID de correlação e formato, além de definir as opções de PUT com sincronização de ponto. Realiza a chamada ao serviço MQPUT para colocar a mensagem na fila de saída e trata o resultado da operação, executando rotinas de erro caso a operação falhe.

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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:404-440</code></span>
</div>
Parágrafo responsável por enviar mensagens de erro para uma fila MQ (Message Queue). Formata a mensagem de erro, configura os parâmetros de envio com opções de sincronização e contexto padrão, e executa a chamada MQPUT para colocar a mensagem na fila de erros. Avalia o código de condição retornado: se bem-sucedido, armazena os códigos de condição e razão; caso contrário, registra os detalhes do erro, exibe a mensagem e inicia o procedimento de encerramento da aplicação.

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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:441-454</code></span>
</div>
Parágrafo responsável pelo encerramento controlado da aplicação, garantindo o fechamento adequado de todas as filas de mensagens (entrada, saída e erro) antes de retornar o controle ao CICS. Verifica o status de abertura de cada fila e executa os procedimentos de fechamento correspondentes, assegurando a liberação correta de recursos antes da finalização do programa.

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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:455-476</code></span>
</div>
Encerra a conexão com a fila de entrada MQ (Message Queue) através da chamada à API MQCLOSE, passando o handle do objeto e as opções de fechamento. Avalia o código de condição retornado e, em caso de sucesso, registra os códigos de condição e razão; caso contrário, armazena informações de erro e executa o procedimento de encerramento da aplicação.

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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:477-499</code></span>
</div>
Encerra a conexão com a fila de saída do MQ (Message Queue) chamando a API MQCLOSE. O parágrafo move o handle da fila de saída para as variáveis de controle do MQ, executa o fechamento com opções padrão e avalia o código de condição retornado. Em caso de sucesso, registra os códigos de condição e razão; em caso de erro, captura as informações de erro, define uma mensagem de retorno e executa o procedimento de terminação da aplicação.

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
  <span class="badge"><strong>Fonte</strong>: <code>CODATE01.cbl:500-522</code></span>
</div>
Encerra a conexão com a fila de erros do MQ (Message Queue) através da chamada à API MQCLOSE, passando o handle da fila e as opções de fechamento. Avalia o código de condição retornado e, em caso de sucesso, armazena os códigos de condição e razão; caso contrário, registra a mensagem de erro, executa o tratamento de erro e procede com a terminação da aplicação.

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
 
 
 
 
 
 

 