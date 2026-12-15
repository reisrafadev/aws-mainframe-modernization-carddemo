# CBACT04C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:1-652</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que calcula juros sobre saldos de cartão de crédito, processando registros de transações categorizadas sequencialmente. O programa lê dados de múltiplos arquivos indexados (saldos por categoria, referência cruzada de cartões, grupos de desconto e contas), agrega juros mensais por conta e atualiza os registros de conta com os totais calculados, gerando um arquivo de transações de saída com os juros aplicados.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CVTRA02Y" class="badge">CVTRA02Y</a>

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/COPYBOOK/CVTRA01Y" class="badge">CVTRA01Y</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>

  <a href="/BATCH/DISCGRP" class="badge">DISCGRP</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>

  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
 
</div>
 



## Divisão





 

## PROCEDURE
 



 
 
### 0000-TCATBALF-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:235-252</code></span>
</div>
Abre o arquivo de saldo de categoria de transação (TCATBAL-FILE) e valida o status da operação. Se a abertura for bem-sucedida (status '00'), define o resultado da aplicação como 0; caso contrário, define como 12. Em caso de erro, exibe a mensagem de erro, registra o status de I/O e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT TCATBAL-FILE                                              
           IF  TCATBALF-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING TRANSACTION CATEGORY BALANCE'             
               MOVE TCATBALF-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0100-XREFFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:253-270</code></span>
</div>
Abre o arquivo de referência cruzada (XREF-FILE) para leitura e valida o status da operação. Define o código de resultado da aplicação como 0 em caso de sucesso ou 12 em caso de falha, exibindo mensagens de erro e encerrando o programa se a abertura não for bem-sucedida.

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
               DISPLAY 'ERROR OPENING CROSS REF FILE'   XREFFILE-STATUS         
               MOVE XREFFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0200-DISCGRP-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:271-289</code></span>
</div>
Abre o arquivo DISCGRP-FILE para leitura e valida o status da operação. Define o código de resultado da aplicação como 0 em caso de sucesso ou 12 em caso de falha, exibindo mensagens de erro e encerrando o programa se a abertura não for bem-sucedida.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT DISCGRP-FILE                                              
           IF  DISCGRP-STATUS = '00'                                            
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING DALY REJECTS FILE'                        
               MOVE DISCGRP-STATUS TO IO-STATUS                                 
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0300-ACCTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:290-307</code></span>
</div>
Abre o arquivo de contas (ACCOUNT-FILE) em modo de leitura e escrita (I-O), validando o status da operação. Caso a abertura seja bem-sucedida (status '00'), define o resultado da aplicação como sucesso; caso contrário, registra o erro e executa rotinas de tratamento de exceção para exibir o status de I/O e encerrar o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN I-O ACCOUNT-FILE                                                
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
 



 
 
### 0400-TRANFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:308-325</code></span>
</div>
Abre o arquivo de transações em modo de saída (OUTPUT), validando o status da operação. Se a abertura for bem-sucedida (status '00'), define o código de resultado como 0; caso contrário, atribui o código 12 e executa rotinas de tratamento de erro, incluindo exibição do status de I/O e encerramento do programa.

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
 



 
 
### 1000-TCATBALF-GET-NEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:326-350</code></span>
</div>
Lê o próximo registro do arquivo de categorias de transações (TCATBAL-FILE) e processa o status da operação de leitura. Valida o resultado da leitura, definindo o código de resultado da aplicação (APPL-RESULT) conforme o status retornado: sucesso (00), fim de arquivo (10) ou erro (outros). Em caso de erro, exibe mensagem de diagnóstico e encerra o programa; quando fim de arquivo é atingido, marca o indicador END-OF-FILE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ TCATBAL-FILE INTO TRAN-CAT-BAL-RECORD.                          
           IF  TCATBALF-STATUS  = '00'                                          
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               IF  TCATBALF-STATUS  = '10'                                      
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
                   DISPLAY 'ERROR READING TRANSACTION CATEGORY FILE'            
                   MOVE TCATBALF-STATUS TO IO-STATUS                            
                   PERFORM 9910-DISPLAY-IO-STATUS                               
                   PERFORM 9999-ABEND-PROGRAM                                   
               END-IF                                                           
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1050-UPDATE-ACCOUNT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:351-372</code></span>
</div>
Atualiza o saldo da conta para refletir as transações postadas, adicionando os juros totais ao saldo atual e zerando os créditos e débitos do ciclo corrente. Em seguida, reescreve o registro da conta no arquivo de contas, validando o status da operação e tratando erros de I/O com exibição de mensagens de diagnóstico e encerramento do programa em caso de falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* Update the balances in account record to reflect posted trans.          
           ADD WS-TOTAL-INT  TO ACCT-CURR-BAL                                   
           MOVE 0 TO ACCT-CURR-CYC-CREDIT                                       
           MOVE 0 TO ACCT-CURR-CYC-DEBIT                                        
                                                                                
           REWRITE FD-ACCTFILE-REC FROM  ACCOUNT-RECORD                         
           IF  ACCTFILE-STATUS  = '00'                                          
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR RE-WRITING ACCOUNT FILE'                          
               MOVE ACCTFILE-STATUS  TO IO-STATUS                               
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1100-GET-ACCT-DATA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:373-393</code></span>
</div>
Realiza a leitura de um registro de conta no arquivo de contas (ACCOUNT-FILE) utilizando o identificador da conta (FD-ACCT-ID). Valida o status da operação de leitura e, em caso de sucesso, define o resultado da aplicação como zero; caso contrário, atribui código de erro 12. Se a leitura falhar, exibe mensagem de erro, registra o status de I/O e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ ACCOUNT-FILE INTO ACCOUNT-RECORD                                
               INVALID KEY                                                      
                  DISPLAY 'ACCOUNT NOT FOUND: ' FD-ACCT-ID                      
           END-READ                                                             
                                                                                
           IF  ACCTFILE-STATUS  = '00'                                          
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR READING ACCOUNT FILE'                             
               MOVE ACCTFILE-STATUS  TO IO-STATUS                               
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1110-GET-XREF-DATA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:394-415</code></span>
</div>
Realiza a leitura de um registro de referência cruzada (XREF) do arquivo de contas usando a chave de identificação da conta. Valida o status da operação de leitura e, em caso de sucesso, define o resultado da aplicação como zero; caso contrário, atribui código de erro 12. Se ocorrer falha na leitura, exibe mensagem de erro, registra o status de I/O e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ XREF-FILE INTO CARD-XREF-RECORD                                 
            KEY IS FD-XREF-ACCT-ID                                              
               INVALID KEY                                                      
                  DISPLAY 'ACCOUNT NOT FOUND: ' FD-XREF-ACCT-ID                 
           END-READ                                                             
                                                                                
           IF  XREFFILE-STATUS   = '00'                                         
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR READING XREF FILE'                                
               MOVE XREFFILE-STATUS  TO IO-STATUS                               
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1200-GET-INTEREST-RATE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:416-443</code></span>
</div>
Recupera a taxa de juros aplicável a uma conta de cartão de crédito consultando o arquivo de grupos de divulgação (DISCGRP-FILE). Trata casos de registro não encontrado (status '23') utilizando um grupo padrão e valida o status de leitura do arquivo, encerrando o programa em caso de erro crítico. Define o resultado da operação (APPL-RESULT) conforme o sucesso ou falha da leitura.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ DISCGRP-FILE INTO DIS-GROUP-RECORD                              
                INVALID KEY                                                     
                   DISPLAY 'DISCLOSURE GROUP RECORD MISSING'                    
                   DISPLAY 'TRY WITH DEFAULT GROUP CODE'                        
           END-READ.                                                            
                                                                                
           IF  DISCGRP-STATUS  = '00'  OR '23'                                  
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
                                                                                
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR READING DISCLOSURE GROUP FILE'                    
               MOVE DISCGRP-STATUS  TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           IF  DISCGRP-STATUS  = '23'                                           
               MOVE 'DEFAULT' TO FD-DIS-ACCT-GROUP-ID                           
               PERFORM 1200-A-GET-DEFAULT-INT-RATE                              
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1200-A-GET-DEFAULT-INT-RATE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:444-462</code></span>
</div>
Recupera a taxa de juros padrão do arquivo de grupos de divulgação (DISCGRP-FILE), validando o status da operação de leitura. Se a leitura for bem-sucedida (status '00'), define o resultado da aplicação como sucesso; caso contrário, registra um erro e executa rotinas de tratamento de exceção, incluindo exibição do status de I/O e encerramento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ DISCGRP-FILE INTO DIS-GROUP-RECORD                              
                                                                                
           IF  DISCGRP-STATUS  = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
                                                                                
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR READING DEFAULT DISCLOSURE GROUP'                 
               MOVE DISCGRP-STATUS  TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1300-COMPUTE-INTEREST
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:463-473</code></span>
</div>
Calcula os juros mensais sobre o saldo da categoria de transação aplicando a taxa de juros anualizada, acumula o valor no total de juros e registra a transação no arquivo de saída.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
COMPUTE WS-MONTHLY-INT                                               
            = ( TRAN-CAT-BAL * DIS-INT-RATE) / 1200                             
                                                                                
           ADD WS-MONTHLY-INT  TO WS-TOTAL-INT                                  
           PERFORM 1300-B-WRITE-TX.                                             
                                                                                
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1300-B-WRITE-TX
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:474-518</code></span>
</div>
Parágrafo responsável por registrar uma transação de juros mensais no arquivo de transações. Constrói um registro de transação com identificador único (combinando data e sufixo sequencial), classifica-o como transação de juros (tipo '01', categoria '05'), popula os dados da transação incluindo valor dos juros, número do cartão e timestamps no formato DB2, e escreve o registro no arquivo de transações (FD-TRANFILE-REC). Valida o status da operação de escrita e interrompe o programa em caso de falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 1 TO WS-TRANID-SUFFIX                                            
                                                                                
           STRING PARM-DATE,                                                    
                  WS-TRANID-SUFFIX                                              
             DELIMITED BY SIZE                                                  
             INTO TRAN-ID                                                       
           END-STRING.                                                          
                                                                                
           MOVE '01'                 TO TRAN-TYPE-CD                            
           MOVE '05'                 TO TRAN-CAT-CD                             
           MOVE 'System'             TO TRAN-SOURCE                             
           STRING 'Int. for a/c ' ,                                             
                  ACCT-ID                                                       
                  DELIMITED BY SIZE                                             
            INTO TRAN-DESC                                                      
           END-STRING                                                           
           MOVE WS-MONTHLY-INT       TO TRAN-AMT                                
           MOVE 0                    TO TRAN-MERCHANT-ID                        
           MOVE SPACES               TO TRAN-MERCHANT-NAME                      
           MOVE SPACES               TO TRAN-MERCHANT-CITY                      
           MOVE SPACES               TO TRAN-MERCHANT-ZIP                       
           MOVE XREF-CARD-NUM        TO TRAN-CARD-NUM                           
           PERFORM Z-GET-DB2-FORMAT-TIMESTAMP                                   
           MOVE DB2-FORMAT-TS        TO TRAN-ORIG-TS                            
           MOVE DB2-FORMAT-TS        TO TRAN-PROC-TS                            
                                                                                
           WRITE FD-TRANFILE-REC FROM TRAN-RECORD                               
           IF  TRANFILE-STATUS   = '00'                                         
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
                                                                                
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR WRITING TRANSACTION RECORD'                       
               MOVE TRANFILE-STATUS   TO IO-STATUS                              
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1400-COMPUTE-FEES
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:519-522</code></span>
</div>
Parágrafo reservado para implementação futura da lógica de cálculo de taxas e encargos associados às operações de cartão de crédito. Atualmente contém apenas uma instrução EXIT, aguardando desenvolvimento da funcionalidade de processamento de fees.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
* To be implemented                                                       
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9000-TCATBALF-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:523-541</code></span>
</div>
Parágrafo responsável pelo encerramento seguro do arquivo de saldo de transações (TCATBAL-FILE). Realiza o fechamento do arquivo e valida o status da operação, retornando código de sucesso (0) ou erro (12) conforme o resultado. Em caso de falha no fechamento, exibe mensagem de erro, registra o status de I/O e interrompe a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO  APPL-RESULT.                                              
           CLOSE TCATBAL-FILE                                                   
           IF  TCATBALF-STATUS = '00'                                           
               MOVE 0 TO  APPL-RESULT                                           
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
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9100-XREFFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:542-559</code></span>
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
 



 
 
### 9200-DISCGRP-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:560-577</code></span>
</div>
Parágrafo responsável pelo encerramento seguro do arquivo DISCGRP-FILE, verificando o status da operação de fechamento e tratando erros apropriadamente. Caso o fechamento seja bem-sucedido (status '00'), define o resultado da aplicação como 0; caso contrário, define como 12 e dispara rotinas de tratamento de erro que exibem mensagens de diagnóstico e encerram o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE DISCGRP-FILE                                                   
           IF  DISCGRP-STATUS = '00'                                            
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING DISCLOSURE GROUP FILE'                    
               MOVE DISCGRP-STATUS TO IO-STATUS                                 
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9300-ACCTFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:578-595</code></span>
</div>
Encerra o arquivo de contas (ACCOUNT-FILE) e valida o status da operação de fechamento. Define o código de resultado da aplicação (APPL-RESULT) como 0 em caso de sucesso ou 12 em caso de falha. Se o fechamento falhar, exibe uma mensagem de erro com o status I/O e interrompe a execução do programa.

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
```

</details>
 



 
 
### 9400-TRANFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:596-613</code></span>
</div>
Parágrafo responsável por encerrar o arquivo de transações (TRANSACT-FILE) de forma controlada. Realiza o fechamento do arquivo e valida o status da operação através do código de retorno TRANFILE-STATUS, definindo o resultado da aplicação (APPL-RESULT) como 0 para sucesso ou 12 para falha. Em caso de erro, exibe mensagem de diagnóstico com o status I/O e interrompe a execução do programa através de rotina de encerramento anormal (ABEND).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE TRANSACT-FILE                                                  
           IF  TRANFILE-STATUS  = '00'                                          
               MOVE 0 TO APPL-RESULT                                            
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
```

</details>
 



 
 
### Z-GET-DB2-FORMAT-TIMESTAMP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:614-628</code></span>
</div>
Extrai a data e hora atual do sistema e formata os componentes individuais (ano, mês, dia, hora, minuto, segundo e milissegundos) para o padrão de timestamp do DB2, incluindo separadores de hífen e ponto conforme exigido pelo banco de dados.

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
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:629-635</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma anormal (ABEND). Exibe uma mensagem de notificação, zera o contador de timing e invoca a rotina de sistema CEE3ABD com código de erro 999, forçando a interrupção controlada da execução do programa para fins de tratamento de erros críticos ou cenários de teste.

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
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:636-653</code></span>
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
      * Ver: CardDemo_v2.0-25-gdb72e6b-235 Date: 2025-04-29 11:01:28 CDT
      *
```

</details>
 
 
 





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:25-57</code></span>
</div>
Define as configurações de entrada e saída do programa, especificando cinco arquivos indexados e sequenciais utilizados no sistema de gerenciamento de cartões de crédito. Os arquivos incluem: TCATBAL-FILE (saldos por categoria de transação, acesso sequencial), XREF-FILE (referência cruzada entre número de cartão e ID de conta, acesso aleatório com chaves primária e alternativa), ACCOUNT-FILE (dados de contas, acesso aleatório), DISCGRP-FILE (grupos de desconto, acesso aleatório) e TRANSACT-FILE (transações, acesso sequencial). Cada arquivo possui um status de arquivo associado para tratamento de erros e validação de operações.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.                                                    
       FILE-CONTROL.                                                            
           SELECT TCATBAL-FILE ASSIGN TO TCATBALF                               
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS SEQUENTIAL                                    
                  RECORD KEY   IS FD-TRAN-CAT-KEY                               
                  FILE STATUS  IS TCATBALF-STATUS.                              
                                                                                
           SELECT XREF-FILE ASSIGN TO   XREFFILE                                
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-XREF-CARD-NUM                              
                  ALTERNATE RECORD KEY IS FD-XREF-ACCT-ID                       
                  FILE STATUS  IS XREFFILE-STATUS.                              
                                                                                
           SELECT ACCOUNT-FILE ASSIGN TO ACCTFILE                               
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-ACCT-ID                                    
                  FILE STATUS  IS ACCTFILE-STATUS.                              
                                                                                
           SELECT DISCGRP-FILE ASSIGN TO DISCGRP                                
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-DISCGRP-KEY                                
                  FILE STATUS  IS DISCGRP-STATUS.                               
                                                                                
           SELECT TRANSACT-FILE ASSIGN TO TRANSACT                              
                  ORGANIZATION IS SEQUENTIAL                                    
                  ACCESS MODE  IS SEQUENTIAL                                    
                  FILE STATUS  IS TRANFILE-STATUS.                              
                                                                                
      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:59-91</code></span>
</div>
A seção de definição de arquivos que declara as estruturas de dados para cinco arquivos principais do sistema de gerenciamento de cartões de crédito: TCATBAL-FILE (transações por categoria de saldo), XREF-FILE (referência cruzada entre cartão, cliente e conta), DISCGRP-FILE (grupos de desconto por conta e tipo de transação), ACCOUNT-FILE (dados da conta) e TRANSACT-FILE (registros de transações). Cada arquivo possui sua respectiva File Descriptor (FD) com a estrutura de registro correspondente, definindo as chaves de acesso e campos de dados necessários para as operações de processamento de transações e consultas de saldo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.                                                            
       FD  TCATBAL-FILE.                                                        
       01  FD-TRAN-CAT-BAL-RECORD.                                              
           05 FD-TRAN-CAT-KEY.                                                  
              10 FD-TRANCAT-ACCT-ID             PIC 9(11).                      
              10 FD-TRANCAT-TYPE-CD             PIC X(02).                      
              10 FD-TRANCAT-CD                  PIC 9(04).                      
           05 FD-FD-TRAN-CAT-DATA               PIC X(33).                      
                                                                                
       FD  XREF-FILE.                                                           
       01  FD-XREFFILE-REC.                                                     
           05 FD-XREF-CARD-NUM                  PIC X(16).                      
           05 FD-XREF-CUST-NUM                  PIC 9(09).                      
           05 FD-XREF-ACCT-ID                   PIC 9(11).                      
           05 FD-XREF-FILLER                    PIC X(14).                      
                                                                                
       FD  DISCGRP-FILE.                                                        
       01  FD-DISCGRP-REC.                                                      
           05 FD-DISCGRP-KEY.                                                   
              10 FD-DIS-ACCT-GROUP-ID           PIC X(10).                      
              10 FD-DIS-TRAN-TYPE-CD            PIC X(02).                      
              10 FD-DIS-TRAN-CAT-CD             PIC 9(04).                      
           05 FD-DISCGRP-DATA                   PIC X(34).                      
                                                                                
       FD  ACCOUNT-FILE.                                                        
       01  FD-ACCTFILE-REC.                                                     
           05 FD-ACCT-ID                        PIC 9(11).                      
           05 FD-ACCT-DATA                      PIC X(289).                     
                                                                                
       FD  TRANSACT-FILE.                                                       
       01  FD-TRANFILE-REC.                                                     
           05 FD-TRANS-ID                       PIC X(16).                      
           05 FD-ACCT-DATA                      PIC X(334).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:91-172</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados utilizadas pelo programa para gerenciar operações de cartão de crédito. Inclui status de arquivo para múltiplos arquivos de dados (transações, contas, grupos de desconto e referência cruzada), variáveis de controle de I/O, estruturas de timestamp para compatibilidade com DB2, e contadores para rastreamento de registros e transações. As variáveis de trabalho armazenam informações como número da última conta processada, juros mensais e totais, além de flags de controle de fluxo necessárias para o processamento em lote de operações de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
                     
                                                                                
       WORKING-STORAGE SECTION.                                                 
                                                                                
      *****************************************************************         
       COPY CVTRA01Y.                                                           
       01  TCATBALF-STATUS.                                                     
           05  TCATBALF-STAT1      PIC X.                                       
           05  TCATBALF-STAT2      PIC X.                                       
                                                                                
       COPY CVACT03Y.                                                           
       01  XREFFILE-STATUS.                                                     
           05  XREFFILE-STAT1      PIC X.                                       
           05  XREFFILE-STAT2      PIC X.                                       
                                                                                
       COPY CVTRA02Y.                                                           
       01  DISCGRP-STATUS.                                                      
           05 DISCGRP-STAT1        PIC X.                                       
           05 DISCGRP-STAT2        PIC X.                                       
                                                                                
       COPY CVACT01Y.                                                           
       01  ACCTFILE-STATUS.                                                     
           05  ACCTFILE-STAT1      PIC X.                                       
           05  ACCTFILE-STAT2      PIC X.                                       
                                                                                
       COPY CVTRA05Y.                                                           
       01  TRANFILE-STATUS.                                                     
           05  TRANFILE-STAT1      PIC X.                                       
           05  TRANFILE-STAT2      PIC X.                                       
                                                                                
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
       01 WS-MISC-VARS.                                                         
           05 WS-LAST-ACCT-NUM          PIC X(11) VALUE SPACES.                 
           05 WS-MONTHLY-INT            PIC S9(09)V99.                          
           05 WS-TOTAL-INT              PIC S9(09)V99.                          
           05 WS-FIRST-TIME             PIC X(01) VALUE 'Y'.                    
       01 WS-COUNTERS.                                                          
           05 WS-RECORD-COUNT           PIC 9(09) VALUE 0.                      
           05 WS-TRANID-SUFFIX          PIC 9(06) VALUE 0.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT04C.cbl:172-178</code></span>
</div>
A seção de ligação que define os parâmetros externos recebidos pelo programa, incluindo o comprimento do parâmetro e a data no formato texto (10 caracteres). Estes dados são utilizados para comunicação entre programas COBOL e o ambiente de chamada, permitindo que informações sejam passadas dinamicamente ao programa durante sua execução.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
                      
                                                                                
       LINKAGE SECTION.                                                         
       01  EXTERNAL-PARMS.                                                      
           05  PARM-LENGTH         PIC S9(04) COMP.                             
           05  PARM-DATE           PIC X(10).                                   
      *****************************************************************
```

</details>
 
 
 
 
 
 
 

 