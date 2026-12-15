# COPAUS2C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS2C.cbl:1-244</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa CICS que marca mensagens de autorização como fraude no sistema de gerenciamento de cartões de crédito. Recebe dados de transação de autorização através da DFHCOMMAREA, formata timestamp e informações da transação, e insere o registro na tabela AUTHFRDS do DB2. Em caso de violação de chave única (SQLCODE -803), executa um UPDATE para atualizar registros existentes; para outros erros, registra o código SQL e estado para tratamento de exceção.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CIPAUDTY" class="badge">CIPAUDTY</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS2C.cbl:26-26</code></span>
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
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS2C.cbl:29-69</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis locais utilizadas pelo programa COPAUS2C para processamento de autenticação e operações com banco de dados. Contém variáveis para manipulação de timestamps de autorização (data, hora e milissegundos), flags de controle de erro, códigos SQL (SQLCODE e SQLSTATE) e estruturas de dados importadas via COPY para comunicação com o DBMS (SQLCA) e definições de campos de autenticação (AUTHFRDS). As variáveis são organizadas hierarquicamente para facilitar o acesso e a formatação de informações de auditoria e diagnóstico durante a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WORKING-STORAGE SECTION.                                                 
                                                                                
       01 WS-VARIABLES.                                                         
         05 WS-PGMNAME                 PIC X(08) VALUE 'COPAUS2C'.              
         05 WS-LENGTH                  PIC S9(4) COMP VALUE ZERO.               
         05 WS-AUTH-TIME               PIC 9(09).                               
         05 WS-AUTH-TIME-AN REDEFINES WS-AUTH-TIME                              
                                       PIC X(09).                               
         05 WS-AUTH-TS.                                                         
            10 WS-AUTH-YY              PIC X(02).                               
            10 FILLER                  PIC X(01) VALUE '-'.                     
            10 WS-AUTH-MM              PIC X(02).                               
            10 FILLER                  PIC X(01) VALUE '-'.                     
            10 WS-AUTH-DD              PIC X(02).                               
            10 FILLER                  PIC X(01) VALUE ' '.                     
            10 WS-AUTH-HH              PIC X(02).                               
            10 FILLER                  PIC X(01) VALUE '.'.                     
            10 WS-AUTH-MI              PIC X(02).                               
            10 FILLER                  PIC X(01) VALUE '.'.                     
            10 WS-AUTH-SS              PIC X(02).                               
            10 WS-AUTH-SSS             PIC X(03).                               
            10 FILLER                  PIC X(03) VALUE '000'.                   
         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.                     
            88 ERR-FLG-ON                        VALUE 'Y'.                     
            88 ERR-FLG-OF                        VALUE 'N'.                     
         05 WS-SQLCODE                 PIC +9(06).                              
         05 WS-SQLSTATE                PIC +9(09).                              
                                                                                
         05 WS-ABS-TIME                PIC S9(15) COMP-3 VALUE 0.               
         05 WS-CUR-DATE                PIC X(08) VALUE SPACES.                  
                                                                                
      *COPY DFHBMSCA.                                                           
      /****************************************************                     
      * SQL INCLUDE FOR SQLCA                             *                     
      *****************************************************                     
           EXEC SQL                                                             
                INCLUDE SQLCA                                                   
           END-EXEC.                                                            
           EXEC SQL                                                             
                INCLUDE AUTHFRDS                                                
           END-EXEC.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS2C.cbl:69-85</code></span>
</div>
A seção de ligação que define a interface de comunicação entre programas CICS, estabelecendo a estrutura de dados compartilhada (DFHCOMMAREA) para troca de informações sobre contas e clientes. Inclui registros de autenticação de fraude importados de copybook externo e estruturas de status para operações de reporte ou remoção de fraudes, permitindo que programas chamadores transmitam dados de identificação de conta/cliente e recebam confirmações de sucesso ou falha das ações de fraude executadas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
                                                            
                                                                                
                                                                                
       LINKAGE SECTION.                                                         
       01  DFHCOMMAREA.                                                         
           02 WS-ACCT-ID                    PIC 9(11).                          
           02 WS-CUST-ID                    PIC 9(9).                           
           02 WS-FRAUD-AUTH-RECORD.                                             
              COPY CIPAUDTY.                                                    
           02 WS-FRAUD-STATUS-RECORD.                                           
              05 WS-FRD-ACTION              PIC X(01).                          
                 88 WS-REPORT-FRAUD         VALUE 'F'.                          
                 88 WS-REMOVE-FRAUD         VALUE 'R'.                          
              05 WS-FRD-UPDATE-STATUS       PIC X(01).                          
                 88 WS-FRD-UPDT-SUCCESS     VALUE 'S'.                          
                 88 WS-FRD-UPDT-FAILED      VALUE 'F'.                          
              05 WS-FRD-ACT-MSG             PIC X(50).
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS2C.cbl:89-220</code></span>
</div>
Parágrafo responsável por processar e registrar transações de fraude no banco de dados. Obtém a data e hora atual do sistema CICS, formata o timestamp de autenticação e mapeia os dados da transação para variáveis de trabalho. Executa uma operação INSERT na tabela AUTHFRDS com todas as informações da transação, tratando casos de sucesso, duplicação de chave (SQLCODE -803) e erros de banco de dados, registrando mensagens de status apropriadas antes de retornar ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS ASKTIME NOHANDLE                                           
              ABSTIME(WS-ABS-TIME)                                              
              NOHANDLE                                                          
           END-EXEC                                                             
           EXEC CICS FORMATTIME                                                 
             ABSTIME(WS-ABS-TIME)                                               
             MMDDYY(WS-CUR-DATE)                                                
             DATESEP                                                            
             NOHANDLE                                                           
           END-EXEC                                                             
           MOVE WS-CUR-DATE       TO PA-FRAUD-RPT-DATE                          
                                                                                
           MOVE PA-AUTH-ORIG-DATE(1:2) TO WS-AUTH-YY                            
           MOVE PA-AUTH-ORIG-DATE(3:2) TO WS-AUTH-MM                            
           MOVE PA-AUTH-ORIG-DATE(5:2) TO WS-AUTH-DD                            
                                                                                
           COMPUTE WS-AUTH-TIME = 999999999 - PA-AUTH-TIME-9C                   
           MOVE WS-AUTH-TIME-AN(1:2) TO WS-AUTH-HH                              
           MOVE WS-AUTH-TIME-AN(3:2) TO WS-AUTH-MI                              
           MOVE WS-AUTH-TIME-AN(5:2) TO WS-AUTH-SS                              
           MOVE WS-AUTH-TIME-AN(7:3) TO WS-AUTH-SSS                             
                                                                                
           MOVE PA-CARD-NUM          TO CARD-NUM                                
           MOVE WS-AUTH-TS           TO AUTH-TS                                 
           MOVE PA-AUTH-TYPE         TO AUTH-TYPE                               
           MOVE PA-CARD-EXPIRY-DATE  TO CARD-EXPIRY-DATE                        
           MOVE PA-MESSAGE-TYPE      TO MESSAGE-TYPE                            
           MOVE PA-MESSAGE-SOURCE    TO MESSAGE-SOURCE                          
           MOVE PA-AUTH-ID-CODE      TO AUTH-ID-CODE                            
           MOVE PA-AUTH-RESP-CODE    TO AUTH-RESP-CODE                          
           MOVE PA-AUTH-RESP-REASON  TO AUTH-RESP-REASON                        
           MOVE PA-PROCESSING-CODE   TO PROCESSING-CODE                         
           MOVE PA-TRANSACTION-AMT   TO TRANSACTION-AMT                         
           MOVE PA-APPROVED-AMT      TO APPROVED-AMT                            
           MOVE PA-MERCHANT-CATAGORY-CODE                                       
                                     TO MERCHANT-CATAGORY-CODE                  
           MOVE PA-ACQR-COUNTRY-CODE TO ACQR-COUNTRY-CODE                       
           MOVE PA-POS-ENTRY-MODE    TO POS-ENTRY-MODE                          
           MOVE PA-MERCHANT-ID       TO MERCHANT-ID                             
           MOVE LENGTH OF PA-MERCHANT-NAME TO MERCHANT-NAME-LEN                 
           MOVE PA-MERCHANT-NAME     TO MERCHANT-NAME-TEXT                      
           MOVE PA-MERCHANT-CITY     TO MERCHANT-CITY                           
           MOVE PA-MERCHANT-STATE    TO MERCHANT-STATE                          
           MOVE PA-MERCHANT-ZIP      TO MERCHANT-ZIP                            
           MOVE PA-TRANSACTION-ID    TO TRANSACTION-ID                          
           MOVE PA-MATCH-STATUS      TO MATCH-STATUS                            
           MOVE WS-FRD-ACTION        TO AUTH-FRAUD                              
           MOVE WS-ACCT-ID           TO ACCT-ID                                 
           MOVE WS-CUST-ID           TO CUST-ID                                 
                                                                                
           EXEC SQL                                                             
                INSERT INTO CARDDEMO.AUTHFRDS
                      (CARD_NUM                                                 
                      ,AUTH_TS                                                  
                      ,AUTH_TYPE                                                
                      ,CARD_EXPIRY_DATE                                         
                      ,MESSAGE_TYPE                                             
                      ,MESSAGE_SOURCE                                           
                      ,AUTH_ID_CODE                                             
                      ,AUTH_RESP_CODE                                           
                      ,AUTH_RESP_REASON                                         
                      ,PROCESSING_CODE                                          
                      ,TRANSACTION_AMT                                          
                      ,APPROVED_AMT                                             
                      ,MERCHANT_CATAGORY_CODE                                   
                      ,ACQR_COUNTRY_CODE                                        
                      ,POS_ENTRY_MODE                                           
                      ,MERCHANT_ID                                              
                      ,MERCHANT_NAME                                            
                      ,MERCHANT_CITY                                            
                      ,MERCHANT_STATE                                           
                      ,MERCHANT_ZIP                                             
                      ,TRANSACTION_ID                                           
                      ,MATCH_STATUS                                             
                      ,AUTH_FRAUD                                               
                      ,FRAUD_RPT_DATE                                           
                      ,ACCT_ID                                                  
                      ,CUST_ID)                                                 
                  VALUES                                                        
                    ( :CARD-NUM                                                 
                     ,TIMESTAMP_FORMAT (:AUTH-TS,                               
                                        'YY-MM-DD HH24.MI.SSNNNNNN')            
                     ,:AUTH-TYPE                                                
                     ,:CARD-EXPIRY-DATE                                         
                     ,:MESSAGE-TYPE                                             
                     ,:MESSAGE-SOURCE                                           
                     ,:AUTH-ID-CODE                                             
                     ,:AUTH-RESP-CODE                                           
                     ,:AUTH-RESP-REASON                                         
                     ,:PROCESSING-CODE                                          
                     ,:TRANSACTION-AMT                                          
                     ,:APPROVED-AMT                                             
                     ,:MERCHANT-CATAGORY-CODE                                   
                     ,:ACQR-COUNTRY-CODE                                        
                     ,:POS-ENTRY-MODE                                           
                     ,:MERCHANT-ID                                              
                     ,:MERCHANT-NAME                                            
                     ,:MERCHANT-CITY                                            
                     ,:MERCHANT-STATE                                           
                     ,:MERCHANT-ZIP                                             
                     ,:TRANSACTION-ID                                           
                     ,:MATCH-STATUS                                             
                     ,:AUTH-FRAUD                                               
                     ,CURRENT DATE                                              
                     ,:ACCT-ID                                                  
                     ,:CUST-ID                                                  
                    )                                                           
           END-EXEC                                                             
           IF SQLCODE = ZERO                                                    
              SET WS-FRD-UPDT-SUCCESS TO TRUE                                   
              MOVE 'ADD SUCCESS'      TO WS-FRD-ACT-MSG                         
           ELSE                                                                 
              IF SQLCODE = -803                                                 
                 PERFORM FRAUD-UPDATE                                           
              ELSE                                                              
                 SET WS-FRD-UPDT-FAILED  TO TRUE                                
                                                                                
                 MOVE SQLCODE            TO WS-SQLCODE                          
                 MOVE SQLSTATE           TO WS-SQLSTATE                         
                                                                                
                 STRING ' SYSTEM ERROR DB2: CODE:' WS-SQLCODE                   
                        ', STATE: ' WS-SQLSTATE   DELIMITED BY SIZE             
                 INTO WS-FRD-ACT-MSG                                            
                 END-STRING                                                     
              END-IF                                                            
           END-IF                                                               
                                                                                
           EXEC CICS RETURN                                                     
           END-EXEC                                                             
           .
```

</details>
 



 
 
### FRAUD-UPDATE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS2C.cbl:221-244</code></span>
</div>
Atualiza o registro de fraude na tabela AUTHFRDS com o status de fraude e a data do relatório, utilizando o número do cartão e timestamp da autorização como chaves de busca. Valida o resultado da operação SQL, definindo flags de sucesso ou falha e capturando mensagens de erro com código e estado SQL em caso de insucesso.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC SQL                                                             
                UPDATE CARDDEMO.AUTHFRDS
                   SET   AUTH_FRAUD     = :AUTH-FRAUD,                          
                         FRAUD_RPT_DATE = CURRENT DATE                          
                   WHERE CARD_NUM = :CARD-NUM                                   
                     AND AUTH_TS  = TIMESTAMP_FORMAT (:AUTH-TS,                 
                                           'YY-MM-DD HH24.MI.SSNNNNNN')         
           END-EXEC                                                             
           IF SQLCODE = ZERO                                                    
              SET WS-FRD-UPDT-SUCCESS TO TRUE                                   
              MOVE 'UPDT SUCCESS'     TO WS-FRD-ACT-MSG                         
           ELSE                                                                 
              SET WS-FRD-UPDT-FAILED  TO TRUE                                   
                                                                                
              MOVE SQLCODE            TO WS-SQLCODE                             
              MOVE SQLSTATE           TO WS-SQLSTATE                            
                                                                                
              STRING ' UPDT ERROR DB2: CODE:' WS-SQLCODE                        
                     ', STATE: ' WS-SQLSTATE   DELIMITED BY SIZE                
              INTO WS-FRD-ACT-MSG                                               
              END-STRING                                                        
           END-IF                                                               
           .
```

</details>
 
 
 
 
 
 

 