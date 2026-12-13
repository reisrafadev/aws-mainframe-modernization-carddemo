# CBTRN01C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:1-494</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que processa e valida transações diárias de cartão de crédito contra múltiplos arquivos indexados. O programa lê sequencialmente registros do arquivo de transações diárias, valida cada número de cartão consultando a tabela de referência cruzada (XREF), recupera a conta associada e verifica sua existência no arquivo de contas. Implementa tratamento robusto de erros com validação de status de arquivo e encerramento controlado em caso de falhas de I/O.


 



## Diagrama
```mermaid
sequenceDiagram
    participant CBTRN01C as "CBTRN01C Program"
    participant DailyTran as "Daily Transaction File"
    participant XRef as "Cross Reference File"
    participant Account as "Account File"

    CBTRN01C->>DailyTran: Open Input
    CBTRN01C->>XRef: Open Input
    CBTRN01C->>Account: Open Input

    loop Until End of Daily Transaction File
        CBTRN01C->>DailyTran: Read Next Record
        alt Record Read Successfully
            CBTRN01C->>CBTRN01C: Extract Card Number
            CBTRN01C->>XRef: Lookup Card Number
            alt Card Found in XRef
                CBTRN01C->>CBTRN01C: Extract Account ID
                CBTRN01C->>Account: Read Account Record
                alt Account Found
                    CBTRN01C->>CBTRN01C: Display Success
                else Account Not Found
                    CBTRN01C->>CBTRN01C: Display Account Not Found
                end
            else Card Not Found in XRef
                CBTRN01C->>CBTRN01C: Display Card Verification Failed
            end
        else End of File
            CBTRN01C->>CBTRN01C: Set End Flag
        end
    end

    CBTRN01C->>DailyTran: Close File
    CBTRN01C->>XRef: Close File
    CBTRN01C->>Account: Close File
```



## Referências
<div class="badges">

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>

  <a href="/COPYBOOK/CVCUS01Y" class="badge">CVCUS01Y</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/BATCH/CARDFILE" class="badge">CARDFILE</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/COPYBOOK/CVACT02Y" class="badge">CVACT02Y</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>

  <a href="/COPYBOOK/CVTRA06Y" class="badge">CVTRA06Y</a>

  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:26-62</code></span>
</div>
Define as estruturas de acesso aos arquivos de dados do sistema de gerenciamento de cartões de crédito. Configura cinco arquivos indexados para acesso aleatório (cliente, referência cruzada de cartão, cartão, conta e transação) e um arquivo sequencial para processamento de transações diárias, cada um com seu respectivo indicador de status para tratamento de erros e validação de operações de leitura/escrita.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT DALYTRAN-FILE ASSIGN TO DALYTRAN
                  ORGANIZATION IS SEQUENTIAL
                  ACCESS MODE  IS SEQUENTIAL
                  FILE STATUS  IS DALYTRAN-STATUS.

           SELECT CUSTOMER-FILE ASSIGN TO   CUSTFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS RANDOM
                  RECORD KEY   IS FD-CUST-ID
                  FILE STATUS  IS CUSTFILE-STATUS.

           SELECT XREF-FILE ASSIGN TO   XREFFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS RANDOM
                  RECORD KEY   IS FD-XREF-CARD-NUM
                  FILE STATUS  IS XREFFILE-STATUS.

           SELECT CARD-FILE ASSIGN TO   CARDFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS RANDOM
                  RECORD KEY   IS FD-CARD-NUM
                  FILE STATUS  IS CARDFILE-STATUS.

           SELECT ACCOUNT-FILE ASSIGN TO   ACCTFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS RANDOM
                  RECORD KEY   IS FD-ACCT-ID
                  FILE STATUS  IS ACCTFILE-STATUS.

           SELECT TRANSACT-FILE ASSIGN TO   TRANFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS RANDOM
                  RECORD KEY   IS FD-TRANS-ID
                  FILE STATUS  IS TRANFILE-STATUS.
      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:64-93</code></span>
</div>
A seção FILE SECTION define as estruturas de dados para seis arquivos principais do sistema de gerenciamento de cartões de crédito: arquivo de transações diárias (DALYTRAN-FILE), arquivo de clientes (CUSTOMER-FILE), arquivo de referência cruzada de cartões (XREF-FILE), arquivo de cartões (CARD-FILE), arquivo de contas (ACCOUNT-FILE) e arquivo de transações (TRANSACT-FILE). Cada arquivo possui um File Descriptor (FD) com sua respectiva estrutura de registro, contendo identificadores únicos e campos de dados variáveis que armazenam informações detalhadas sobre transações, clientes, cartões e contas. Essas definições estabelecem o contrato de entrada/saída para operações de leitura e escrita de dados nos programas batch que processam as operações do sistema de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.
       FD  DALYTRAN-FILE.
       01  FD-TRAN-RECORD.
           05 FD-TRAN-ID                        PIC X(16).
           05 FD-CUST-DATA                      PIC X(334).

       FD  CUSTOMER-FILE.
       01  FD-CUSTFILE-REC.
           05 FD-CUST-ID                        PIC 9(09).
           05 FD-CUST-DATA                      PIC X(491).

       FD  XREF-FILE.
       01  FD-XREFFILE-REC.
           05 FD-XREF-CARD-NUM                  PIC X(16).
           05 FD-XREF-DATA                      PIC X(34).

       FD  CARD-FILE.
       01  FD-CARDFILE-REC.
           05 FD-CARD-NUM                       PIC X(16).
           05 FD-CARD-DATA                      PIC X(134).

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
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:93-152</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados utilizadas pelo programa para gerenciar operações de arquivo e status de I/O. Inclui variáveis de status para múltiplos arquivos de dados (transações diárias, clientes, referência cruzada, cartões, contas e transações), além de variáveis auxiliares para conversão de dados binários, tratamento de erros de I/O e controle de fluxo de processamento. Essas estruturas suportam a lógica de validação e manipulação de dados do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       WORKING-STORAGE SECTION.

      *****************************************************************
       COPY CVTRA06Y.
       01  DALYTRAN-STATUS.
           05  DALYTRAN-STAT1      PIC X.
           05  DALYTRAN-STAT2      PIC X.

       COPY CVCUS01Y.
       01  CUSTFILE-STATUS.
           05  CUSTFILE-STAT1      PIC X.
           05  CUSTFILE-STAT2      PIC X.

       COPY CVACT03Y.
       01  XREFFILE-STATUS.
           05  XREFFILE-STAT1      PIC X.
           05  XREFFILE-STAT2      PIC X.

       COPY CVACT02Y.
       01  CARDFILE-STATUS.
           05  CARDFILE-STAT1      PIC X.
           05  CARDFILE-STAT2      PIC X.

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

       01  END-OF-DAILY-TRANS-FILE             PIC X(01)    VALUE 'N'.
       01  ABCODE                  PIC S9(9) BINARY.
       01  TIMING                  PIC S9(9) BINARY.
       01  WS-MISC-VARIABLES.
           05 WS-XREF-READ-STATUS  PIC 9(04).
           05 WS-ACCT-READ-STATUS  PIC 9(04).

      *****************************************************************
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:155-201</code></span>
</div>
Parágrafo principal que orquestra o fluxo de processamento de transações diárias do programa CBTRN01C. Realiza a abertura sequencial de cinco arquivos (transações diárias, clientes, referência cruzada, cartões e contas), processa cada transação do arquivo de transações diárias através de validações de número de cartão e consulta de dados de conta, e finaliza com o fechamento de todos os arquivos. A lógica valida cada cartão consultando a tabela de referência cruzada e, se encontrado, recupera os dados da conta associada; transações com cartões não verificados são ignoradas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY 'START OF EXECUTION OF PROGRAM CBTRN01C'.
           PERFORM 0000-DALYTRAN-OPEN.
           PERFORM 0100-CUSTFILE-OPEN.
           PERFORM 0200-XREFFILE-OPEN.
           PERFORM 0300-CARDFILE-OPEN.
           PERFORM 0400-ACCTFILE-OPEN.
           PERFORM 0500-TRANFILE-OPEN.

           PERFORM UNTIL END-OF-DAILY-TRANS-FILE = 'Y'
               IF  END-OF-DAILY-TRANS-FILE = 'N'
                   PERFORM 1000-DALYTRAN-GET-NEXT
                   IF  END-OF-DAILY-TRANS-FILE = 'N'
                       DISPLAY DALYTRAN-RECORD
                   END-IF
                   MOVE 0                 TO WS-XREF-READ-STATUS
                   MOVE DALYTRAN-CARD-NUM TO XREF-CARD-NUM
                   PERFORM 2000-LOOKUP-XREF
                   IF WS-XREF-READ-STATUS = 0
                     MOVE 0            TO WS-ACCT-READ-STATUS
                     MOVE XREF-ACCT-ID TO ACCT-ID
                     PERFORM 3000-READ-ACCOUNT
                     IF WS-ACCT-READ-STATUS NOT = 0
                         DISPLAY 'ACCOUNT ' ACCT-ID ' NOT FOUND'
                     END-IF
                   ELSE
                     DISPLAY 'CARD NUMBER ' DALYTRAN-CARD-NUM
                     ' COULD NOT BE VERIFIED. SKIPPING TRANSACTION ID-'
                     DALYTRAN-ID
                   END-IF
               END-IF
           END-PERFORM.

           PERFORM 9000-DALYTRAN-CLOSE.
           PERFORM 9100-CUSTFILE-CLOSE.
           PERFORM 9200-XREFFILE-CLOSE.
           PERFORM 9300-CARDFILE-CLOSE.
           PERFORM 9400-ACCTFILE-CLOSE.
           PERFORM 9500-TRANFILE-CLOSE.

           DISPLAY 'END OF EXECUTION OF PROGRAM CBTRN01C'.

           GOBACK.

      *****************************************************************
      * READS FILE                                                    *
      *****************************************************************
```

</details>
 



 
 
### 1000-DALYTRAN-GET-NEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:202-226</code></span>
</div>
Realiza a leitura do próximo registro do arquivo de transações diárias (DALYTRAN-FILE), interpretando o status de I/O retornado e definindo o código de resultado da aplicação (APPL-RESULT) conforme apropriado. Quando o fim do arquivo é atingido, marca o indicador END-OF-DAILY-TRANS-FILE; em caso de erro de leitura, exibe a mensagem de status e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ DALYTRAN-FILE INTO DALYTRAN-RECORD.
           IF  DALYTRAN-STATUS = '00'
               MOVE 0 TO APPL-RESULT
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
                   MOVE 'Y' TO END-OF-DAILY-TRANS-FILE
               ELSE
                   DISPLAY 'ERROR READING DAILY TRANSACTION FILE'
                   MOVE DALYTRAN-STATUS TO IO-STATUS
                   PERFORM Z-DISPLAY-IO-STATUS
                   PERFORM Z-ABEND-PROGRAM
               END-IF
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 2000-LOOKUP-XREF
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:227-240</code></span>
</div>
Realiza a consulta de um cartão de crédito no arquivo de referência cruzada (XREF) utilizando o número do cartão como chave de busca. Ao localizar o registro, extrai informações associadas como ID da conta e ID do cliente; em caso de falha na leitura, registra o status de erro e exibe mensagem de validação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE XREF-CARD-NUM TO FD-XREF-CARD-NUM
           READ XREF-FILE  RECORD INTO CARD-XREF-RECORD
           KEY IS FD-XREF-CARD-NUM
                INVALID KEY
                  DISPLAY 'INVALID CARD NUMBER FOR XREF'
                  MOVE 4 TO WS-XREF-READ-STATUS
                NOT INVALID KEY
                  DISPLAY 'SUCCESSFUL READ OF XREF'
                  DISPLAY 'CARD NUMBER: ' XREF-CARD-NUM
                  DISPLAY 'ACCOUNT ID : ' XREF-ACCT-ID
                  DISPLAY 'CUSTOMER ID: ' XREF-CUST-ID
           END-READ.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 3000-READ-ACCOUNT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:241-251</code></span>
</div>
Realiza a leitura de um registro de conta no arquivo ACCOUNT-FILE utilizando o identificador da conta como chave de acesso. Caso a conta seja encontrada, o registro é carregado na estrutura ACCOUNT-RECORD; se não existir, um código de erro é atribuído a WS-ACCT-READ-STATUS e uma mensagem de falha é exibida.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE ACCT-ID TO FD-ACCT-ID
           READ ACCOUNT-FILE RECORD INTO ACCOUNT-RECORD
           KEY IS FD-ACCT-ID
                INVALID KEY
                  DISPLAY 'INVALID ACCOUNT NUMBER FOUND'
                  MOVE 4 TO WS-ACCT-READ-STATUS
                NOT INVALID KEY
                  DISPLAY 'SUCCESSFUL READ OF ACCOUNT FILE'
           END-READ.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0000-DALYTRAN-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:252-270</code></span>
</div>
Abre o arquivo de transações diárias (DALYTRAN-FILE) para leitura, validando o status de abertura e tratando erros. Se a operação falhar, exibe mensagem de erro, registra o status de I/O e encerra o programa de forma controlada.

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
               DISPLAY 'ERROR OPENING DAILY TRANSACTION FILE'
               MOVE DALYTRAN-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.

      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0100-CUSTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:271-288</code></span>
</div>
Realiza a abertura do arquivo de clientes (CUSTOMER-FILE) em modo de leitura, validando o status da operação. Caso a abertura seja bem-sucedida (status '00'), define o código de resultado como 0; caso contrário, atribui o código 12 e executa procedimentos de tratamento de erro, incluindo exibição do status de I/O e encerramento da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.
           OPEN INPUT CUSTOMER-FILE
           IF  CUSTFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING CUSTOMER FILE'
               MOVE CUSTFILE-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0200-XREFFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:289-306</code></span>
</div>
Parágrafo responsável pela abertura do arquivo de referência cruzada (XREF-FILE) em modo de leitura. Inicializa o código de resultado da aplicação e valida o status da operação de abertura, exibindo mensagens de erro e acionando o encerramento do programa caso a abertura falhe.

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
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0300-CARDFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:307-324</code></span>
</div>
Realiza a abertura do arquivo de cartões de crédito (CARD-FILE) em modo de leitura, validando o status da operação. Caso a abertura seja bem-sucedida (status '00'), define o código de resultado da aplicação como 0; caso contrário, atribui o código 12 e executa tratamento de erro com exibição do status de I/O e encerramento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.
           OPEN INPUT CARD-FILE
           IF  CARDFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING CARD FILE'
               MOVE CARDFILE-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0400-ACCTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:325-342</code></span>
</div>
Realiza a abertura do arquivo de contas (ACCOUNT-FILE) em modo de leitura, validando o status da operação. Se a abertura for bem-sucedida (status '00'), define o resultado da aplicação como sucesso; caso contrário, registra o erro, exibe a mensagem de status de I/O e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.
           OPEN INPUT ACCOUNT-FILE
           IF  ACCTFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING ACCOUNT FILE'
               MOVE ACCTFILE-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0500-TRANFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:343-360</code></span>
</div>
Realiza a abertura do arquivo de transações (TRANSACT-FILE) em modo de leitura, validando o status da operação. Se a abertura for bem-sucedida (status '00'), define o código de resultado da aplicação como 0; caso contrário, atribui o código 12 e executa tratamento de erro que exibe a mensagem de status e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.
           OPEN INPUT TRANSACT-FILE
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
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9000-DALYTRAN-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:361-378</code></span>
</div>
Parágrafo responsável pelo encerramento seguro do arquivo de transações diárias (DALYTRAN-FILE). Valida o status de fechamento do arquivo e, em caso de sucesso, retorna código de resultado zero; caso contrário, retorna código de erro 12. Se ocorrer falha no fechamento, exibe mensagem de erro, registra o status de I/O e executa procedimento de encerramento anormal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.
           CLOSE DALYTRAN-FILE
           IF  DALYTRAN-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING CUSTOMER FILE'
               MOVE CUSTFILE-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9100-CUSTFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:379-396</code></span>
</div>
Encerra o arquivo de clientes (CUSTOMER-FILE) e valida o status da operação de fechamento. Se o fechamento for bem-sucedido (status '00'), define o código de resultado da aplicação como 0; caso contrário, atribui o valor 12 para indicar erro. Em caso de falha, exibe uma mensagem de erro, registra o status de I/O e aborta a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.
           CLOSE CUSTOMER-FILE
           IF  CUSTFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING CUSTOMER FILE'
               MOVE CUSTFILE-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9200-XREFFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:397-414</code></span>
</div>
Parágrafo responsável pelo encerramento seguro do arquivo de referência cruzada (XREF-FILE). Realiza o fechamento do arquivo e valida o status da operação, retornando código de sucesso (0) ou erro (12) conforme o resultado. Em caso de falha, exibe mensagem de erro, registra o status de I/O e aciona o procedimento de encerramento anormal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.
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
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9300-CARDFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:415-432</code></span>
</div>
Encerra o arquivo de cartões de crédito (CARD-FILE) e valida o sucesso da operação. Verifica o status de fechamento do arquivo e, em caso de erro, exibe a mensagem de erro, registra o status de I/O e aborta o programa. Define o código de resultado da aplicação (APPL-RESULT) como 0 para sucesso ou 12 para falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.
           CLOSE CARD-FILE
           IF  CARDFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING CARD FILE'
               MOVE CARDFILE-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9400-ACCTFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:433-450</code></span>
</div>
Encerra o arquivo de contas (ACCOUNT-FILE) e valida o status da operação de fechamento. Se o fechamento for bem-sucedido (status '00'), define o código de resultado da aplicação como 0; caso contrário, atribui o valor 12 para indicar erro. Em caso de falha, exibe uma mensagem de erro, registra o status de I/O e aborta a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.
           CLOSE ACCOUNT-FILE
           IF  ACCTFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING ACCOUNT FILE'
               MOVE ACCTFILE-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9500-TRANFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:451-468</code></span>
</div>
Realiza o fechamento seguro do arquivo de transações (TRANSACT-FILE), validando o status da operação e tratando erros. Se o fechamento for bem-sucedido (status '00'), define o código de resultado como 0; caso contrário, atribui o código 12 para indicar falha. Em caso de erro, exibe mensagem de diagnóstico, registra o status de I/O e aciona o procedimento de encerramento anormal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.
           CLOSE TRANSACT-FILE
           IF  TRANFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING TRANSACTION FILE'
               MOVE TRANFILE-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
```

</details>
 



 
 
### Z-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:469-475</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma controlada através de uma chamada à rotina de abend do COBOL (CEE3ABD). Exibe uma mensagem de notificação, configura o código de abend como 999 e o tempo de espera como zero antes de invocar a função de encerramento anormal, permitindo simular cenários de falha para testes de tratamento de erros na aplicação de gerenciamento de cartões de crédito.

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
 



 
 
### Z-DISPLAY-IO-STATUS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN01C.cbl:476-494</code></span>
</div>
Parágrafo responsável por exibir o status de operações de arquivo (FILE STATUS) em formato legível. Valida se o status é numérico e formata a saída apropriadamente: quando o status não é numérico ou começa com '9' (indicando erro), converte o código de erro para formato hexadecimal de dois bytes; caso contrário, exibe o status padrão com zeros à esquerda. O resultado formatado é então exibido para fins de diagnóstico e rastreamento de operações de I/O.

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
 
 
 
 
 
 

 