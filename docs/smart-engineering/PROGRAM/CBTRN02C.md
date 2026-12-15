# CBTRN02C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:1-731</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que processa registros de transações diárias do arquivo de transações, realizando validações e atualizações nas bases de dados de transações, contas e saldos por categoria. O programa lê transações sequenciais, valida dados através de consultas em arquivos de referência cruzada (XREF) e contas, atualiza saldos categorizados e gera registros de rejeição para transações que falham na validação, mantendo contadores de processamento para auditoria.


 



## Diagrama
```mermaid
sequenceDiagram
    participant Program as "CBTRN02C"
    participant DailyTran as "DALYTRAN-FILE"
    participant TransFile as "TRANSACT-FILE"
    participant XrefFile as "XREF-FILE"
    participant DailyRejs as "DALYREJS-FILE"
    participant AcctFile as "ACCOUNT-FILE"
    participant TcatFile as "TCATBAL-FILE"

    Program->>Program: DISPLAY START OF EXECUTION
    Program->>DailyTran: PERFORM 0000-DALYTRAN-OPEN
    Program->>TransFile: PERFORM 0100-TRANFILE-OPEN
    Program->>XrefFile: PERFORM 0200-XREFFILE-OPEN
    Program->>DailyRejs: PERFORM 0300-DALYREJS-OPEN
    Program->>AcctFile: PERFORM 0400-ACCTFILE-OPEN
    Program->>TcatFile: PERFORM 0500-TCATBALF-OPEN
    Program->>DailyTran: PERFORM 1000-DALYTRAN-GET-NEXT
```



## Referências
<div class="badges">

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/DALYREJS" class="badge">DALYREJS</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/COPYBOOK/CVTRA01Y" class="badge">CVTRA01Y</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>

  <a href="/COPYBOOK/CVTRA06Y" class="badge">CVTRA06Y</a>

  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:26-62</code></span>
</div>
Define as associações entre arquivos lógicos e físicos utilizados pelo programa de processamento de transações de cartão de crédito. Configura seis arquivos com diferentes organizações e modos de acesso: um arquivo sequencial para transações diárias de entrada (DALYTRAN), três arquivos indexados para consulta e atualização de transações (TRANSACT-FILE), referência cruzada de cartões (XREF-FILE) e contas (ACCOUNT-FILE), um arquivo sequencial para rejeições (DALYREJS-FILE) e um arquivo indexado para saldos por categoria de transação (TCATBAL-FILE). Cada arquivo possui um status associado para tratamento de erros durante operações de leitura, escrita e acesso aos dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.                                                    
       FILE-CONTROL.                                                            
           SELECT DALYTRAN-FILE ASSIGN TO DALYTRAN                              
                  ORGANIZATION IS SEQUENTIAL                                    
                  ACCESS MODE  IS SEQUENTIAL                                    
                  FILE STATUS  IS DALYTRAN-STATUS.                              
                                                                                
           SELECT TRANSACT-FILE ASSIGN TO TRANFILE                              
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-TRANS-ID                                   
                  FILE STATUS  IS TRANFILE-STATUS.                              
                                                                                
           SELECT XREF-FILE ASSIGN TO   XREFFILE                                
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-XREF-CARD-NUM                              
                  FILE STATUS  IS XREFFILE-STATUS.                              
                                                                                
           SELECT DALYREJS-FILE ASSIGN TO DALYREJS                              
                  ORGANIZATION IS SEQUENTIAL                                    
                  ACCESS MODE  IS SEQUENTIAL                                    
                  FILE STATUS  IS DALYREJS-STATUS.                              
                                                                                
           SELECT ACCOUNT-FILE ASSIGN TO ACCTFILE                               
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-ACCT-ID                                    
                  FILE STATUS  IS ACCTFILE-STATUS.                              
                                                                                
           SELECT TCATBAL-FILE ASSIGN TO TCATBALF                               
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-TRAN-CAT-KEY                               
                  FILE STATUS  IS TCATBALF-STATUS.                              
                                                                                
      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:64-96</code></span>
</div>
A seção FILE SECTION define as estruturas de dados para cinco arquivos principais do sistema de gerenciamento de cartões de crédito: DALYTRAN-FILE (transações diárias), TRANSACT-FILE (arquivo de transações), XREF-FILE (referência cruzada de cartões), DALYREJS-FILE (rejeições diárias) e ACCOUNT-FILE (dados de contas). Cada arquivo possui registros estruturados contendo identificadores únicos e dados associados, com o TCATBAL-FILE armazenando informações de transações categorizadas por conta, tipo e código de categoria. Essas definições de arquivo suportam o processamento em lote de operações de cartão de crédito, validação de transações e manutenção de dados de contas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.                                                            
       FD  DALYTRAN-FILE.                                                       
       01  FD-TRAN-RECORD.                                                      
           05 FD-TRAN-ID                        PIC X(16).                      
           05 FD-CUST-DATA                      PIC X(334).                     
                                                                                
       FD  TRANSACT-FILE.                                                       
       01  FD-TRANFILE-REC.                                                     
           05 FD-TRANS-ID                       PIC X(16).                      
           05 FD-ACCT-DATA                      PIC X(334).                     
                                                                                
       FD  XREF-FILE.                                                           
       01  FD-XREFFILE-REC.                                                     
           05 FD-XREF-CARD-NUM                  PIC X(16).                      
           05 FD-XREF-DATA                      PIC X(34).                      
                                                                                
       FD  DALYREJS-FILE.                                                       
       01  FD-REJS-RECORD.                                                      
           05 FD-REJECT-RECORD                  PIC X(350).                     
           05 FD-VALIDATION-TRAILER             PIC X(80).                      
                                                                                
       FD  ACCOUNT-FILE.                                                        
       01  FD-ACCTFILE-REC.                                                     
           05 FD-ACCT-ID                        PIC 9(11).                      
           05 FD-ACCT-DATA                      PIC X(289).                     
                                                                                
       FD  TCATBAL-FILE.                                                        
       01  FD-TRAN-CAT-BAL-RECORD.                                              
           05 FD-TRAN-CAT-KEY.                                                  
              10 FD-TRANCAT-ACCT-ID             PIC 9(11).                      
              10 FD-TRANCAT-TYPE-CD             PIC X(02).                      
              10 FD-TRANCAT-CD                  PIC 9(04).                      
           05 FD-FD-TRAN-CAT-DATA               PIC X(33).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:96-191</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados utilizadas pelo programa para gerenciar operações de processamento de transações de cartão de crédito. Inclui variáveis de status de arquivo para múltiplos datasets (transações diárias, arquivo de transações, arquivo de referência cruzada, rejeições diárias e saldo de categoria), estruturas para manipulação de timestamps em formato DB2, contadores para rastreamento de transações processadas e rejeitadas, além de campos para validação e rejeição de registros. As variáveis de trabalho suportam a lógica de processamento em lote, incluindo conversão de dados binários, tratamento de códigos de erro de I/O e manutenção de saldos temporários durante o fluxo de validação e processamento de transações.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
                      
                                                                                
       WORKING-STORAGE SECTION.                                                 
                                                                                
      *****************************************************************         
       COPY CVTRA06Y.                                                           
       01  DALYTRAN-STATUS.                                                     
           05  DALYTRAN-STAT1      PIC X.                                       
           05  DALYTRAN-STAT2      PIC X.                                       
                                                                                
       COPY CVTRA05Y.                                                           
       01  TRANFILE-STATUS.                                                     
           05  TRANFILE-STAT1      PIC X.                                       
           05  TRANFILE-STAT2      PIC X.                                       
                                                                                
       COPY CVACT03Y.                                                           
       01  XREFFILE-STATUS.                                                     
           05  XREFFILE-STAT1      PIC X.                                       
           05  XREFFILE-STAT2      PIC X.                                       
                                                                                
       01  DALYREJS-STATUS.                                                     
           05  DALYREJS-STAT1      PIC X.                                       
           05  DALYREJS-STAT2      PIC X.                                       
                                                                                
       COPY CVACT01Y.                                                           
       01  ACCTFILE-STATUS.                                                     
           05  ACCTFILE-STAT1      PIC X.                                       
           05  ACCTFILE-STAT2      PIC X.                                       
                                                                                
       COPY CVTRA01Y.                                                           
       01  TCATBALF-STATUS.                                                     
           05  TCATBALF-STAT1      PIC X.                                       
           05  TCATBALF-STAT2      PIC X.                                       
                                                                                
       01  IO-STATUS.                                                           
           05  IO-STAT1            PIC X.                                       
           05  IO-STAT2            PIC X.                                       
       01  TWO-BYTES-BINARY        PIC 9(4) BINARY.                             
       01  TWO-BYTES-ALPHA         REDEFINES TWO-BYTES-BINARY.                  
           05  TWO-BYTES-LEFT      PIC X.                                       
           05  TWO-BYTES-RIGHT     PIC X.                                       
       01  IO-STATUS-04.                                                        
           05  IO-STATUS-0401      PIC 9   VALUE 0.                             
           05  IO-STATUS-0403      PIC 999 VALUE 0.                             
                                                                                
       01  APPL-RESULT             PIC S9(9)   COMP.                            
           88  APPL-AOK            VALUE 0.                                     
           88  APPL-EOF            VALUE 16.                                    
                                                                                
       01  END-OF-FILE             PIC X(01)    VALUE 'N'.                      
       01  ABCODE                  PIC S9(9) BINARY.                            
       01  TIMING                  PIC S9(9) BINARY.                            
      * T I M E S T A M P   D B 2  X(26)     EEEE-MM-DD-UU.MM.SS.HH0000         
       01  COBOL-TS.                                                            
           05 COB-YYYY                  PIC X(04).                              
           05 COB-MM                    PIC X(02).                              
           05 COB-DD                    PIC X(02).                              
           05 COB-HH                    PIC X(02).                              
           05 COB-MIN                   PIC X(02).                              
           05 COB-SS                    PIC X(02).                              
           05 COB-MIL                   PIC X(02).                              
           05 COB-REST                  PIC X(05).                              
       01  DB2-FORMAT-TS                PIC X(26).                              
       01  FILLER REDEFINES DB2-FORMAT-TS.                                      
           06 DB2-YYYY                  PIC X(004).                      E      
           06 DB2-STREEP-1              PIC X.                           -      
           06 DB2-MM                    PIC X(002).                      M      
           06 DB2-STREEP-2              PIC X.                           -      
           06 DB2-DD                    PIC X(002).                      D      
           06 DB2-STREEP-3              PIC X.                           -      
           06 DB2-HH                    PIC X(002).                      U      
           06 DB2-DOT-1                 PIC X.                                  
           06 DB2-MIN                   PIC X(002).                             
           06 DB2-DOT-2                 PIC X.                                  
           06 DB2-SS                    PIC X(002).                             
           06 DB2-DOT-3                 PIC X.                                  
           06 DB2-MIL                   PIC 9(002).                             
           06 DB2-REST                  PIC X(04).                              
                                                                                
        01 REJECT-RECORD.                                                       
           05 REJECT-TRAN-DATA          PIC X(350).                             
           05 VALIDATION-TRAILER        PIC X(80).                              
                                                                                
        01 WS-VALIDATION-TRAILER.                                               
           05 WS-VALIDATION-FAIL-REASON      PIC 9(04).                         
           05 WS-VALIDATION-FAIL-REASON-DESC PIC X(76).                         
                                                                                
        01 WS-COUNTERS.                                                         
           05 WS-TRANSACTION-COUNT          PIC 9(09) VALUE 0.                  
           05 WS-REJECT-COUNT               PIC 9(09) VALUE 0.                  
           05 WS-TEMP-BAL                   PIC S9(09)V99.                      
                                                                                
        01 WS-FLAGS.                                                            
           05 WS-CREATE-TRANCAT-REC         PIC X(01) VALUE 'N'.                
                                                                                
      *****************************************************************
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 0000-DALYTRAN-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:236-253</code></span>
</div>
Abre o arquivo de transações diárias (DALYTRAN-FILE) e valida o status da operação. Se a abertura for bem-sucedida, define o código de resultado como 0; caso contrário, atribui o código 12 e exibe uma mensagem de erro com o status I/O antes de encerrar o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT DALYTRAN-FILE                                             
           IF  DALYTRAN-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING DALYTRAN'                                 
               MOVE DALYTRAN-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0100-TRANFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:254-272</code></span>
</div>
Abre o arquivo de transações (TRANSACT-FILE) em modo de saída, validando o status da operação. Se a abertura for bem-sucedida (status '00'), define o código de resultado como 0; caso contrário, atribui o código 12 e exibe mensagem de erro com o status I/O antes de encerrar o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN OUTPUT TRANSACT-FILE                                            
           IF  TRANFILE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING TRANSACTION FILE'                         
               MOVE TRANFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0200-XREFFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:273-290</code></span>
</div>
Abre o arquivo de referência cruzada (XREF-FILE) para leitura e valida o status da operação. Se a abertura for bem-sucedida, define o código de resultado da aplicação como zero; caso contrário, atribui código de erro 12 e executa rotinas de tratamento de erro que exibem o status de I/O e encerram o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT XREF-FILE                                                 
           IF  XREFFILE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING CROSS REF FILE'                           
               MOVE XREFFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0300-DALYREJS-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:291-308</code></span>
</div>
Abre o arquivo de rejeições diárias (DALYREJS-FILE) em modo de saída, validando o status da operação. Se a abertura for bem-sucedida, define o resultado da aplicação como 0; caso contrário, atribui o código 12 e exibe mensagem de erro com o status I/O antes de encerrar o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN OUTPUT DALYREJS-FILE                                            
           IF  DALYREJS-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING DALY REJECTS FILE'                        
               MOVE DALYREJS-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0400-ACCTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:309-326</code></span>
</div>
Abre o arquivo ACCOUNT-FILE em modo de leitura e escrita (I-O), validando o status da operação. Define o código de resultado da aplicação como 0 em caso de sucesso ou 12 em caso de falha, e encerra o programa com mensagem de erro se a abertura não for bem-sucedida.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN I-O  ACCOUNT-FILE                                               
           IF  ACCTFILE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING ACCOUNT MASTER FILE'                      
               MOVE ACCTFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0500-TCATBALF-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:327-344</code></span>
</div>
Realiza a abertura do arquivo de saldo de transações (TCATBAL-FILE) em modo de leitura e escrita (I-O). Valida o status da operação e, em caso de sucesso, define o resultado da aplicação como zero; caso contrário, atribui código de erro 12. Se a abertura falhar, exibe mensagem de erro com o status I/O correspondente e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN I-O  TCATBAL-FILE                                               
           IF  TCATBALF-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING TRANSACTION BALANCE FILE'                 
               MOVE TCATBALF-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1000-DALYTRAN-GET-NEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:345-369</code></span>
</div>
Realiza a leitura sequencial do arquivo DALYTRAN-FILE, processando o status de I/O retornado. Define o código de resultado da aplicação conforme o status: sucesso (0), fim de arquivo (16) ou erro (12). Em caso de erro de leitura, exibe a mensagem de erro, registra o status de I/O e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ DALYTRAN-FILE INTO DALYTRAN-RECORD.                             
           IF  DALYTRAN-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
      *        DISPLAY DALYTRAN-RECORD                                          
           ELSE                                                                 
               IF  DALYTRAN-STATUS = '10'                                       
                   MOVE 16 TO APPL-RESULT                                       
               ELSE                                                             
                   MOVE 12 TO APPL-RESULT                                       
               END-IF                                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               IF  APPL-EOF                                                     
                   MOVE 'Y' TO END-OF-FILE                                      
               ELSE                                                             
                   DISPLAY 'ERROR READING DALYTRAN FILE'                        
                   MOVE DALYTRAN-STATUS TO IO-STATUS                            
                   PERFORM 9910-DISPLAY-IO-STATUS                               
                   PERFORM 9999-ABEND-PROGRAM                                   
               END-IF                                                           
           END-IF                                                               
           EXIT.
```

</details>
 



 
 
### 1500-VALIDATE-TRAN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:370-379</code></span>
</div>
Parágrafo responsável pela validação de transações do sistema de cartão de crédito. Executa a consulta de referência cruzada (XREF) para verificar a transação e, caso nenhuma falha seja identificada, prossegue com a busca dos dados da conta associada. Estruturado para permitir a adição de validações adicionais conforme necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM 1500-A-LOOKUP-XREF.                                          
           IF WS-VALIDATION-FAIL-REASON = 0                                     
              PERFORM 1500-B-LOOKUP-ACCT                                        
           ELSE                                                                 
              CONTINUE                                                          
           END-IF                                                               
      * ADD MORE VALIDATIONS HERE                                               
           EXIT.
```

</details>
 



 
 
### 1500-A-LOOKUP-XREF
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:380-392</code></span>
</div>
Realiza a busca de um número de cartão no arquivo de referência cruzada (XREF-FILE) para validar sua existência. Se o cartão não for encontrado, define o código de falha de validação como 100 e registra uma mensagem de erro descritiva. Este procedimento é essencial para garantir que apenas cartões válidos sejam processados nas transações subsequentes.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    DISPLAY 'CARD NUMBER: ' DALYTRAN-CARD-NUM                            
           MOVE DALYTRAN-CARD-NUM TO FD-XREF-CARD-NUM                           
           READ XREF-FILE INTO CARD-XREF-RECORD                                 
              INVALID KEY                                                       
                MOVE 100 TO WS-VALIDATION-FAIL-REASON                           
                MOVE 'INVALID CARD NUMBER FOUND'                                
                  TO WS-VALIDATION-FAIL-REASON-DESC                             
              NOT INVALID KEY                                                   
      *           DISPLAY 'ACCOUNT RECORD FOUND'                                
                  CONTINUE                                                      
           END-READ                                                             
           EXIT.
```

</details>
 



 
 
### 1500-B-LOOKUP-ACCT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:393-423</code></span>
</div>
Realiza a busca de um registro de conta no arquivo ACCOUNT-FILE e valida a transação contra as regras de negócio. O parágrafo verifica três critérios: existência da conta, limite de crédito disponível (comparando o saldo atual com o limite e adicionando o valor da transação) e data de validade do cartão. Caso alguma validação falhe, atribui um código de erro e descrição correspondente ao registro de trabalho para tratamento posterior.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE XREF-ACCT-ID TO FD-ACCT-ID                                      
           READ ACCOUNT-FILE INTO ACCOUNT-RECORD                                
              INVALID KEY                                                       
                MOVE 101 TO WS-VALIDATION-FAIL-REASON                           
                MOVE 'ACCOUNT RECORD NOT FOUND'                                 
                  TO WS-VALIDATION-FAIL-REASON-DESC                             
              NOT INVALID KEY                                                   
      *         DISPLAY 'ACCT-CREDIT-LIMIT:' ACCT-CREDIT-LIMIT                  
      *         DISPLAY 'TRAN-AMT         :' DALYTRAN-AMT                       
                COMPUTE WS-TEMP-BAL = ACCT-CURR-CYC-CREDIT                      
                                    - ACCT-CURR-CYC-DEBIT                       
                                    + DALYTRAN-AMT                              
                                                                                
                IF ACCT-CREDIT-LIMIT >= WS-TEMP-BAL                             
                  CONTINUE                                                      
                ELSE                                                            
                  MOVE 102 TO WS-VALIDATION-FAIL-REASON                         
                  MOVE 'OVERLIMIT TRANSACTION'                                  
                    TO WS-VALIDATION-FAIL-REASON-DESC                           
                END-IF                                                          
                IF ACCT-EXPIRAION-DATE >= DALYTRAN-ORIG-TS (1:10)               
                  CONTINUE                                                      
                ELSE                                                            
                  MOVE 103 TO WS-VALIDATION-FAIL-REASON                         
                  MOVE 'TRANSACTION RECEIVED AFTER ACCT EXPIRATION'             
                    TO WS-VALIDATION-FAIL-REASON-DESC                           
                END-IF                                                          
           END-READ                                                             
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 2000-POST-TRANSACTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:424-445</code></span>
</div>
Realiza o pós-processamento de uma transação de cartão de crédito, transferindo dados da estrutura de entrada (DALYTRAN) para a estrutura de saída (TRAN) e executando as operações necessárias. O parágrafo formata o timestamp da transação em formato DB2, atualiza o saldo da categoria de transação, atualiza o registro de conta do cliente e registra a transação no arquivo de histórico.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE  DALYTRAN-ID            TO    TRAN-ID                           
           MOVE  DALYTRAN-TYPE-CD       TO    TRAN-TYPE-CD                      
           MOVE  DALYTRAN-CAT-CD        TO    TRAN-CAT-CD                       
           MOVE  DALYTRAN-SOURCE        TO    TRAN-SOURCE                       
           MOVE  DALYTRAN-DESC          TO    TRAN-DESC                         
           MOVE  DALYTRAN-AMT           TO    TRAN-AMT                          
           MOVE  DALYTRAN-MERCHANT-ID   TO    TRAN-MERCHANT-ID                  
           MOVE  DALYTRAN-MERCHANT-NAME TO    TRAN-MERCHANT-NAME                
           MOVE  DALYTRAN-MERCHANT-CITY TO    TRAN-MERCHANT-CITY                
           MOVE  DALYTRAN-MERCHANT-ZIP  TO    TRAN-MERCHANT-ZIP                 
           MOVE  DALYTRAN-CARD-NUM      TO    TRAN-CARD-NUM                     
           MOVE  DALYTRAN-ORIG-TS       TO    TRAN-ORIG-TS                      
           PERFORM Z-GET-DB2-FORMAT-TIMESTAMP                                   
           MOVE  DB2-FORMAT-TS          TO    TRAN-PROC-TS                      
                                                                                
           PERFORM 2700-UPDATE-TCATBAL                                          
           PERFORM 2800-UPDATE-ACCOUNT-REC                                      
           PERFORM 2900-WRITE-TRANSACTION-FILE                                  
                                                                                
           EXIT.
```

</details>
 



 
 
### 2500-WRITE-REJECT-REC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:446-466</code></span>
</div>
Parágrafo responsável por escrever registros de transações rejeitadas no arquivo de rejeições. Realiza a transferência dos dados da transação diária para a estrutura de registro de rejeição, executa a operação de escrita no arquivo e valida o status da operação. Em caso de sucesso, define o código de resultado como zero; caso contrário, registra o erro, exibe o status de I/O e interrompe a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE DALYTRAN-RECORD TO REJECT-TRAN-DATA                             
           MOVE WS-VALIDATION-TRAILER TO VALIDATION-TRAILER                     
      *     DISPLAY '***' REJECT-RECORD                                         
           MOVE 8 TO APPL-RESULT                                                
           WRITE FD-REJS-RECORD FROM REJECT-RECORD                              
           IF DALYREJS-STATUS = '00'                                            
               MOVE 0 TO  APPL-RESULT                                           
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR WRITING TO REJECTS FILE'                          
               MOVE DALYREJS-STATUS  TO IO-STATUS                               
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 2700-UPDATE-TCATBAL
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:467-502</code></span>
</div>
Realiza a leitura e atualização dos saldos no arquivo de balanceamento de categorias de transações (TCATBAL). O parágrafo tenta localizar um registro existente usando a chave composta por ID da conta, código de tipo de transação e código de categoria; caso o registro não seja encontrado, marca para criação de um novo registro, caso contrário, executa a atualização do registro existente. Inclui tratamento de erros para falhas na leitura do arquivo, interrompendo a execução do programa em caso de status de erro.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* Update the balances in transaction balance file.                        
           MOVE XREF-ACCT-ID TO FD-TRANCAT-ACCT-ID                              
           MOVE DALYTRAN-TYPE-CD TO FD-TRANCAT-TYPE-CD                          
           MOVE DALYTRAN-CAT-CD TO FD-TRANCAT-CD                                
                                                                                
           MOVE 'N' TO WS-CREATE-TRANCAT-REC                                    
           READ TCATBAL-FILE INTO TRAN-CAT-BAL-RECORD                           
              INVALID KEY                                                       
                DISPLAY 'TCATBAL record not found for key : '                   
                   FD-TRAN-CAT-KEY '.. Creating.'                               
                MOVE 'Y' TO WS-CREATE-TRANCAT-REC                               
           END-READ.                                                            
                                                                                
           IF  TCATBALF-STATUS = '00'  OR '23'                                  
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR READING TRANSACTION BALANCE FILE'                 
               MOVE TCATBALF-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF.                                                              
                                                                                
           IF WS-CREATE-TRANCAT-REC = 'Y'                                       
              PERFORM 2700-A-CREATE-TCATBAL-REC                                 
           ELSE                                                                 
              PERFORM 2700-B-UPDATE-TCATBAL-REC                                 
           END-IF                                                               
                                                                                
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 2700-A-CREATE-TCATBAL-REC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:503-525</code></span>
</div>
Cria e escreve um registro de saldo de transação por categoria no arquivo de transações categorizadas. O parágrafo inicializa o registro com dados da transação atual (ID da conta, código de tipo e categoria, e valor), acumula o montante no saldo da categoria e persiste o registro no arquivo. Caso a operação de escrita falhe, o programa exibe uma mensagem de erro, registra o status de I/O e encerra a execução.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INITIALIZE TRAN-CAT-BAL-RECORD                                       
           MOVE XREF-ACCT-ID TO TRANCAT-ACCT-ID                                 
           MOVE DALYTRAN-TYPE-CD TO TRANCAT-TYPE-CD                             
           MOVE DALYTRAN-CAT-CD TO TRANCAT-CD                                   
           ADD DALYTRAN-AMT TO TRAN-CAT-BAL                                     
                                                                                
           WRITE FD-TRAN-CAT-BAL-RECORD FROM TRAN-CAT-BAL-RECORD                
                                                                                
           IF  TCATBALF-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR WRITING TRANSACTION BALANCE FILE'                 
               MOVE TCATBALF-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF.                                                              
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 2700-B-UPDATE-TCATBAL-REC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:526-544</code></span>
</div>
Atualiza o saldo de transações por categoria (TRAN-CAT-BAL) adicionando o valor da transação diária e reescreve o registro no arquivo de saldo de categorias de transação. Valida o status da operação de reescrita e, em caso de sucesso, define o resultado da aplicação como zero; caso contrário, registra um erro e executa procedimentos de tratamento de falha incluindo exibição do status de I/O e encerramento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD DALYTRAN-AMT TO TRAN-CAT-BAL                                     
           REWRITE FD-TRAN-CAT-BAL-RECORD FROM TRAN-CAT-BAL-RECORD              
                                                                                
           IF  TCATBALF-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR REWRITING TRANSACTION BALANCE FILE'               
               MOVE TCATBALF-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF.                                                              
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 2800-UPDATE-ACCOUNT-REC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:545-561</code></span>
</div>
Atualiza os saldos do registro de conta para refletir as transações postadas. Adiciona o valor da transação diária ao saldo atual da conta e, dependendo do sinal do valor, classifica-o como crédito ou débito do ciclo atual. Reescreve o registro atualizado no arquivo de contas, tratando erros de validação caso o registro não seja encontrado.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* Update the balances in account record to reflect posted trans.          
           ADD DALYTRAN-AMT  TO ACCT-CURR-BAL                                   
           IF DALYTRAN-AMT >= 0                                                 
              ADD DALYTRAN-AMT TO ACCT-CURR-CYC-CREDIT                          
           ELSE                                                                 
              ADD DALYTRAN-AMT TO ACCT-CURR-CYC-DEBIT                           
           END-IF                                                               
                                                                                
           REWRITE FD-ACCTFILE-REC FROM  ACCOUNT-RECORD                         
              INVALID KEY                                                       
                MOVE 109 TO WS-VALIDATION-FAIL-REASON                           
                MOVE 'ACCOUNT RECORD NOT FOUND'                                 
                  TO WS-VALIDATION-FAIL-REASON-DESC                             
           END-REWRITE.                                                         
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 2900-WRITE-TRANSACTION-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:562-581</code></span>
</div>
Parágrafo responsável por escrever registros de transação no arquivo de transações. Executa a operação de escrita do registro de transação (TRAN-RECORD) no arquivo FD-TRANFILE-REC e valida o status da operação. Em caso de sucesso (status '00'), define o resultado da aplicação como 0; caso contrário, define como 12 e dispara tratamento de erro que exibe a mensagem de falha, registra o status de I/O e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO  APPL-RESULT.                                              
           WRITE FD-TRANFILE-REC FROM TRAN-RECORD                               
                                                                                
           IF  TRANFILE-STATUS = '00'                                           
               MOVE 0 TO  APPL-RESULT                                           
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR WRITING TO TRANSACTION FILE'                      
               MOVE TRANFILE-STATUS  TO IO-STATUS                               
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9000-DALYTRAN-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:582-599</code></span>
</div>
Encerra o arquivo DALYTRAN-FILE e valida o status de fechamento. Define o código de resultado da aplicação (APPL-RESULT) como 0 em caso de sucesso ou 12 em caso de falha. Se o fechamento falhar, exibe mensagem de erro, registra o status de I/O e aborta o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO  APPL-RESULT.                                              
           CLOSE DALYTRAN-FILE                                                  
           IF  DALYTRAN-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING DALYTRAN FILE'                            
               MOVE DALYTRAN-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9100-TRANFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:600-618</code></span>
</div>
Encerra o arquivo de transações (TRANSACT-FILE) e valida o status de fechamento. Define o código de resultado da aplicação (APPL-RESULT) como 0 em caso de sucesso ou 12 em caso de falha. Se o fechamento falhar, exibe mensagem de erro, registra o status de I/O e aborta o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO  APPL-RESULT.                                              
           CLOSE TRANSACT-FILE                                                  
           IF  TRANFILE-STATUS = '00'                                           
               MOVE 0 TO  APPL-RESULT                                           
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING TRANSACTION FILE'                         
               MOVE TRANFILE-STATUS  TO IO-STATUS                               
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9200-XREFFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:619-636</code></span>
</div>
Encerra o arquivo de referência cruzada (XREF-FILE) e valida o status da operação. Define o código de resultado da aplicação como 0 em caso de sucesso (status '00') ou 12 em caso de falha, exibindo mensagens de erro e acionando o encerramento do programa se a operação não for bem-sucedida.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE XREF-FILE                                                      
           IF  XREFFILE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING CROSS REF FILE'                           
               MOVE XREFFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9300-DALYREJS-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:637-654</code></span>
</div>
Encerra o arquivo de rejeições diárias (DALYREJS-FILE) e valida o status de fechamento. Define o código de resultado da aplicação como 0 em caso de sucesso ou 12 em caso de falha, exibindo mensagens de erro e acionando o encerramento do programa se o fechamento não for bem-sucedido.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE DALYREJS-FILE                                                  
           IF  DALYREJS-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING DAILY REJECTS FILE'                       
               MOVE XREFFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9400-ACCTFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:655-673</code></span>
</div>
Parágrafo responsável pelo encerramento seguro do arquivo de contas (ACCOUNT-FILE). Realiza o fechamento do arquivo e valida o status da operação através do código de retorno ACCTFILE-STATUS, definindo o resultado da aplicação como sucesso (0) ou falha (12). Em caso de erro, exibe mensagem de diagnóstico com o status I/O e interrompe a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE ACCOUNT-FILE                                                   
           IF  ACCTFILE-STATUS  = '00'                                          
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING ACCOUNT FILE'                             
               MOVE ACCTFILE-STATUS  TO IO-STATUS                               
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9500-TCATBALF-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:674-691</code></span>
</div>
Encerra o arquivo de saldo de transações (TCATBAL-FILE) e valida o status de fechamento. Define o código de resultado da aplicação (APPL-RESULT) como 0 em caso de sucesso ou 12 em caso de falha. Se o fechamento falhar, exibe uma mensagem de erro, registra o status de I/O e interrompe a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE TCATBAL-FILE                                                   
           IF  TCATBALF-STATUS  = '00'                                          
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING TRANSACTION BALANCE FILE'                 
               MOVE TCATBALF-STATUS  TO IO-STATUS                               
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.
```

</details>
 



 
 
### Z-GET-DB2-FORMAT-TIMESTAMP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:692-706</code></span>
</div>
Extrai a data e hora atual do sistema e formata os componentes individuais (ano, mês, dia, hora, minuto, segundo e milissegundos) para o padrão de timestamp do DB2, incluindo separadores de hífen e ponto conforme esperado pelo banco de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE FUNCTION CURRENT-DATE TO COBOL-TS                               
           MOVE COB-YYYY TO DB2-YYYY                                            
           MOVE COB-MM   TO DB2-MM                                              
           MOVE COB-DD   TO DB2-DD                                              
           MOVE COB-HH   TO DB2-HH                                              
           MOVE COB-MIN  TO DB2-MIN                                             
           MOVE COB-SS   TO DB2-SS                                              
           MOVE COB-MIL  TO DB2-MIL                                             
           MOVE '0000'   TO DB2-REST                                            
           MOVE '-' TO DB2-STREEP-1 DB2-STREEP-2 DB2-STREEP-3                   
           MOVE '.' TO DB2-DOT-1 DB2-DOT-2 DB2-DOT-3                            
      *    DISPLAY 'DB2-TIMESTAMP = ' DB2-FORMAT-TS                             
           EXIT.
```

</details>
 



 
 
### 9999-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:707-713</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma anormalmente controlada. Exibe uma mensagem de aviso, zera o contador de timing e invoca a rotina de abend do COBOL (CEE3ABD) com código de erro 999, permitindo tratamento de situações críticas ou testes de recuperação de falhas no sistema de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY 'ABENDING PROGRAM'                                           
           MOVE 0 TO TIMING                                                     
           MOVE 999 TO ABCODE                                                   
           CALL 'CEE3ABD' USING ABCODE, TIMING.                                 
                                                                                
      *****************************************************************
```

</details>
 



 
 
### 9910-DISPLAY-IO-STATUS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN02C.cbl:714-731</code></span>
</div>
Parágrafo responsável por diagnosticar e exibir o status de operações de I/O de arquivo. Valida se o status é numérico e trata erros críticos (código '9') convertendo o segundo byte do status em um valor binário de dois bytes para melhor interpretação. Exibe o status formatado em um campo de quatro dígitos para fins de auditoria e depuração de operações de arquivo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF  IO-STATUS NOT NUMERIC                                            
           OR  IO-STAT1 = '9'                                                   
               MOVE IO-STAT1 TO IO-STATUS-04(1:1)                               
               MOVE 0        TO TWO-BYTES-BINARY                                
               MOVE IO-STAT2 TO TWO-BYTES-RIGHT                                 
               MOVE TWO-BYTES-BINARY TO IO-STATUS-0403                          
               DISPLAY 'FILE STATUS IS: NNNN' IO-STATUS-04                      
           ELSE                                                                 
               MOVE '0000' TO IO-STATUS-04                                      
               MOVE IO-STATUS TO IO-STATUS-04(3:2)                              
               DISPLAY 'FILE STATUS IS: NNNN' IO-STATUS-04                      
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *
      * Ver: CardDemo_v2.0-25-gdb72e6b-235 Date: 2025-04-29 11:01:29 CDT
      *
```

</details>
 
 
 
 
 
 

 