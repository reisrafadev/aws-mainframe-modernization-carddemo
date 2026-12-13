# CBEXPORT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:1-582</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>CARDDEMO TEAM</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
O programa CBEXPORT é um programa batch que exporta dados completos de clientes do sistema CardDemo para fins de migração de filiais. Ele lê arquivos normalizados contendo informações de clientes, contas, cartões, referências cruzadas e transações, consolidando-os em um arquivo de exportação multi-registro com sequenciamento e timestamp. O programa gera estatísticas de processamento para cada tipo de registro exportado, garantindo rastreabilidade completa da migração de dados através de controles de status de arquivo e contadores de registros processados.


 





## Referências
<div class="badges">

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>

  <a href="/COPYBOOK/CVCUS01Y" class="badge">CVCUS01Y</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/BATCH/CBEXPORT" class="badge">CBEXPORT</a>

  <a href="/BATCH/CARDFILE" class="badge">CARDFILE</a>

  <a href="/COPYBOOK/CVEXPORT" class="badge">CVEXPORT</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/COPYBOOK/CVACT02Y" class="badge">CVACT02Y</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:32-68</code></span>
</div>
Define as associações entre arquivos físicos e lógicos utilizados no sistema de gerenciamento de cartões de crédito. Configura cinco arquivos de entrada indexados (clientes, contas, referência cruzada de cartões, transações e cartões) para acesso sequencial, cada um com sua respectiva chave primária e variável de status de arquivo. Também estabelece um arquivo de saída indexado para exportação de dados, permitindo o rastreamento de operações de I/O e tratamento de erros através das variáveis de status associadas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT CUSTOMER-INPUT ASSIGN TO CUSTFILE
               ORGANIZATION IS INDEXED
               ACCESS MODE IS SEQUENTIAL
               RECORD KEY IS CUST-ID
               FILE STATUS IS WS-CUSTOMER-STATUS.
               
           SELECT ACCOUNT-INPUT ASSIGN TO ACCTFILE
               ORGANIZATION IS INDEXED
               ACCESS MODE IS SEQUENTIAL
               RECORD KEY IS ACCT-ID
               FILE STATUS IS WS-ACCOUNT-STATUS.
               
           SELECT XREF-INPUT ASSIGN TO XREFFILE
               ORGANIZATION IS INDEXED
               ACCESS MODE IS SEQUENTIAL
               RECORD KEY IS XREF-CARD-NUM
               FILE STATUS IS WS-XREF-STATUS.
               
           SELECT TRANSACTION-INPUT ASSIGN TO TRANSACT
               ORGANIZATION IS INDEXED
               ACCESS MODE IS SEQUENTIAL
               RECORD KEY IS TRAN-ID
               FILE STATUS IS WS-TRANSACTION-STATUS.
               
           SELECT CARD-INPUT ASSIGN TO CARDFILE
               ORGANIZATION IS INDEXED
               ACCESS MODE IS SEQUENTIAL
               RECORD KEY IS CARD-NUM
               FILE STATUS IS WS-CARD-STATUS.
               
           SELECT EXPORT-OUTPUT ASSIGN TO EXPFILE
               ORGANIZATION IS INDEXED
               ACCESS MODE IS SEQUENTIAL
               RECORD KEY IS EXPORT-SEQUENCE-NUM
               FILE STATUS IS WS-EXPORT-STATUS.
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:71-91</code></span>
</div>
A seção que define as estruturas de arquivo utilizadas pela aplicação para leitura e escrita de dados. Inclui definições de file descriptors (FD) para cinco arquivos de entrada (clientes, contas, referências cruzadas, transações e cartões) que são carregados através de COPY statements, além de um arquivo de saída para exportação de dados com registros de tamanho fixo de 500 caracteres. Esta seção estabelece o contrato de dados entre o programa e os arquivos do sistema de arquivos mainframe.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.
       
       FD  CUSTOMER-INPUT.
       COPY CVCUS01Y.

       FD  ACCOUNT-INPUT.
       COPY CVACT01Y.

       FD  XREF-INPUT.
       COPY CVACT03Y.

       FD  TRANSACTION-INPUT.
       COPY CVTRA05Y.

       FD  CARD-INPUT.
       COPY CVACT02Y.

       FD  EXPORT-OUTPUT
           RECORDING MODE IS F
           RECORD CONTAINS 500 CHARACTERS.
       01  EXPORT-OUTPUT-RECORD                        PIC X(500).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:91-143</code></span>
</div>
A seção de armazenamento de trabalho que define variáveis de controle para o processamento de exportação de dados do sistema de cartão de crédito. Inclui variáveis de status de arquivo para rastreamento de operações de leitura em múltiplos arquivos (cliente, conta, referência cruzada, transação e cartão), variáveis de controle de exportação com timestamp e sequência, campos de data/hora para captura de informações temporais, e contadores de estatísticas para monitorar a quantidade de registros exportados por tipo de entidade e total geral.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       WORKING-STORAGE SECTION.

       COPY CVEXPORT.

      * File Status Variables
       01  WS-FILE-STATUS-AREA.
           05  WS-CUSTOMER-STATUS                      PIC X(02).
               88  WS-CUSTOMER-EOF                     VALUE '10'.
               88  WS-CUSTOMER-OK                      VALUE '00'.
           05  WS-ACCOUNT-STATUS                       PIC X(02).
               88  WS-ACCOUNT-EOF                      VALUE '10'.
               88  WS-ACCOUNT-OK                       VALUE '00'.
           05  WS-XREF-STATUS                          PIC X(02).
               88  WS-XREF-EOF                         VALUE '10'.
               88  WS-XREF-OK                          VALUE '00'.
           05  WS-TRANSACTION-STATUS                   PIC X(02).
               88  WS-TRANSACTION-EOF                  VALUE '10'.
               88  WS-TRANSACTION-OK                   VALUE '00'.
           05  WS-CARD-STATUS                          PIC X(02).
               88  WS-CARD-EOF                         VALUE '10'.
               88  WS-CARD-OK                          VALUE '00'.
           05  WS-EXPORT-STATUS                        PIC X(02).
               88  WS-EXPORT-OK                        VALUE '00'.

      * Export Control Variables
       01  WS-EXPORT-CONTROL.
           05  WS-EXPORT-DATE                          PIC X(10).
           05  WS-EXPORT-TIME                          PIC X(08).
           05  WS-FORMATTED-TIMESTAMP                  PIC X(26).
           05  WS-SEQUENCE-COUNTER                    PIC 9(09) VALUE 0.

      * Timestamp Variables
       01  WS-TIMESTAMP-FIELDS.
           05  WS-CURRENT-DATE.
               10  WS-CURR-YEAR                        PIC 9(04).
               10  WS-CURR-MONTH                       PIC 9(02).
               10  WS-CURR-DAY                         PIC 9(02).
           05  WS-CURRENT-TIME.
               10  WS-CURR-HOUR                        PIC 9(02).
               10  WS-CURR-MINUTE                      PIC 9(02).
               10  WS-CURR-SECOND                      PIC 9(02).
               10  WS-CURR-HUNDREDTH                   PIC 9(02).

      * Statistics Counters
       01  WS-EXPORT-STATISTICS.
           05  WS-CUSTOMER-RECORDS-EXPORTED           PIC 9(09) VALUE 0.
           05  WS-ACCOUNT-RECORDS-EXPORTED            PIC 9(09) VALUE 0.
           05  WS-XREF-RECORDS-EXPORTED               PIC 9(09) VALUE 0.
           05  WS-TRAN-RECORDS-EXPORTED        PIC 9(09) VALUE 0.
           05  WS-CARD-RECORDS-EXPORTED               PIC 9(09) VALUE 0.
           05  WS-TOTAL-RECORDS-EXPORTED              PIC 9(09) VALUE 0.
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 0000-MAIN-PROCESSING
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:148-159</code></span>
</div>
Parágrafo de processamento principal que orquestra o fluxo de exportação de dados do sistema de cartões de crédito. Executa sequencialmente as etapas de inicialização, exportação de clientes, contas, referências cruzadas, transações e cartões, finalizando com a limpeza de recursos antes de retornar ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           PERFORM 1000-INITIALIZE
           PERFORM 2000-EXPORT-CUSTOMERS
           PERFORM 3000-EXPORT-ACCOUNTS
           PERFORM 4000-EXPORT-XREFS
           PERFORM 5000-EXPORT-TRANSACTIONS
           PERFORM 5500-EXPORT-CARDS
           PERFORM 6000-FINALIZE
           GOBACK.

      *****************************************************************
```

</details>
 



 
 
### 1000-INITIALIZE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:160-170</code></span>
</div>
Inicializa o processo de exportação de dados de clientes gerando um timestamp e abrindo os arquivos necessários. Exibe mensagens de status informando a data e hora da exportação para fins de auditoria e rastreamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBEXPORT: Starting Customer Data Export'
           
           PERFORM 1050-GENERATE-TIMESTAMP
           PERFORM 1100-OPEN-FILES
           
           DISPLAY 'CBEXPORT: Export Date: ' WS-EXPORT-DATE
           DISPLAY 'CBEXPORT: Export Time: ' WS-EXPORT-TIME.

      *****************************************************************
```

</details>
 



 
 
### 1050-GENERATE-TIMESTAMP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:171-196</code></span>
</div>
Obtém a data e hora atual do sistema e as formata em padrões específicos para uso em registros de exportação. Realiza a conversão da data para o formato YYYY-MM-DD e da hora para HH:MM:SS, combinando-as em um timestamp de 26 caracteres (YYYY-MM-DD HH:MM:SS.00) utilizado nos registros de exportação da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
      *    Get current date and time
           ACCEPT WS-CURRENT-DATE FROM DATE YYYYMMDD
           ACCEPT WS-CURRENT-TIME FROM TIME
           
      *    Format date as YYYY-MM-DD
           STRING WS-CURR-YEAR '-' WS-CURR-MONTH '-' WS-CURR-DAY
               DELIMITED BY SIZE
               INTO WS-EXPORT-DATE
           END-STRING
           
      *    Format time as HH:MM:SS
           STRING WS-CURR-HOUR ':' WS-CURR-MINUTE ':' WS-CURR-SECOND
               DELIMITED BY SIZE
               INTO WS-EXPORT-TIME
           END-STRING
           
      *    Create 26-character timestamp for export records
           STRING WS-EXPORT-DATE ' ' WS-EXPORT-TIME '.00'
               DELIMITED BY SIZE
               INTO WS-FORMATTED-TIMESTAMP
           END-STRING
           .

      *****************************************************************
```

</details>
 



 
 
### 1100-OPEN-FILES
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:197-241</code></span>
</div>
Realiza a abertura de cinco arquivos de entrada (CUSTOMER-INPUT, ACCOUNT-INPUT, XREF-INPUT, TRANSACTION-INPUT e CARD-INPUT) e um arquivo de saída (EXPORT-OUTPUT), validando o status de cada operação. Caso algum arquivo não seja aberto com sucesso, exibe uma mensagem de erro com o código de status correspondente e encerra o programa de forma anormal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           OPEN INPUT CUSTOMER-INPUT
           IF NOT WS-CUSTOMER-OK
               DISPLAY 'ERROR: Cannot open CUSTOMER-INPUT, Status: '
                       WS-CUSTOMER-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN INPUT ACCOUNT-INPUT
           IF NOT WS-ACCOUNT-OK
               DISPLAY 'ERROR: Cannot open ACCOUNT-INPUT, Status: '
                       WS-ACCOUNT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN INPUT XREF-INPUT
           IF NOT WS-XREF-OK
               DISPLAY 'ERROR: Cannot open XREF-INPUT, Status: '
                       WS-XREF-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN INPUT TRANSACTION-INPUT
           IF NOT WS-TRANSACTION-OK
               DISPLAY 'ERROR: Cannot open TRANSACTION-INPUT, Status: '
                       WS-TRANSACTION-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN INPUT CARD-INPUT
           IF NOT WS-CARD-OK
               DISPLAY 'ERROR: Cannot open CARD-INPUT, Status: '
                       WS-CARD-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN OUTPUT EXPORT-OUTPUT
           IF NOT WS-EXPORT-OK
               DISPLAY 'ERROR: Cannot open EXPORT-OUTPUT, Status: '
                       WS-EXPORT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

      *****************************************************************
```

</details>
 



 
 
### 2000-EXPORT-CUSTOMERS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:242-253</code></span>
</div>
Processa e exporta registros de clientes do sistema de cartão de crédito. O parágrafo lê sequencialmente cada registro de cliente do arquivo de origem e cria registros de exportação formatados até atingir o final do arquivo. Exibe mensagens de progresso no início e ao final do processamento, informando a quantidade total de clientes exportados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBEXPORT: Processing customer records'
           
           PERFORM 2100-READ-CUSTOMER-RECORD
           
           PERFORM UNTIL WS-CUSTOMER-EOF
               PERFORM 2200-CREATE-CUSTOMER-EXP-REC                     
               PERFORM 2100-READ-CUSTOMER-RECORD
           END-PERFORM
           
           DISPLAY 'CBEXPORT: Customers exported: '
```

</details>
 



 
 
### WS-CUSTOMER-RECORDS-EXPORTED
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:254-256</code></span>
</div>
Parágrafo de procedimento responsável pelo processamento e exportação de registros de clientes. Este segmento marca uma seção crítica do fluxo de negócio onde os dados de clientes são preparados e exportados para sistemas externos ou arquivos de saída, fazendo parte da integração de dados do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
```

</details>
 



 
 
### 2100-READ-CUSTOMER-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:257-267</code></span>
</div>
Realiza a leitura de um registro do arquivo CUSTOMER-INPUT, validando o status da operação. Caso ocorra um erro durante a leitura (quando o registro não foi lido com sucesso e não atingiu o final do arquivo), exibe uma mensagem de erro com o código de status e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           READ CUSTOMER-INPUT
           
           IF NOT WS-CUSTOMER-OK AND NOT WS-CUSTOMER-EOF
               DISPLAY 'ERROR: Reading CUSTOMER-INPUT, Status: '
                       WS-CUSTOMER-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

      *****************************************************************
```

</details>
 



 
 
### 2200-CREATE-CUSTOMER-EXP-REC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:268-310</code></span>
</div>
Parágrafo responsável por preparar e exportar registros de clientes para um arquivo de saída. Inicializa o registro de exportação com metadados como tipo de registro, timestamp formatado e número sequencial, em seguida mapeia todos os campos de dados do cliente (identificação, nome, endereço, contatos e informações de crédito) para a estrutura de exportação. Após a escrita bem-sucedida do registro, incrementa os contadores de registros exportados; em caso de falha na operação de escrita, interrompe a execução do programa com mensagem de erro.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE EXPORT-RECORD
           
      *    Set record type and common fields
           MOVE 'C' TO EXPORT-REC-TYPE
           MOVE WS-FORMATTED-TIMESTAMP TO EXPORT-TIMESTAMP
           ADD 1 TO WS-SEQUENCE-COUNTER
           MOVE WS-SEQUENCE-COUNTER TO EXPORT-SEQUENCE-NUM
           MOVE '0001' TO EXPORT-BRANCH-ID
           MOVE 'NORTH' TO EXPORT-REGION-CODE
           
      *    Map customer fields to export record
           MOVE CUST-ID TO EXP-CUST-ID
           MOVE CUST-FIRST-NAME TO EXP-CUST-FIRST-NAME
           MOVE CUST-MIDDLE-NAME TO EXP-CUST-MIDDLE-NAME
           MOVE CUST-LAST-NAME TO EXP-CUST-LAST-NAME
           MOVE CUST-ADDR-LINE-1 TO EXP-CUST-ADDR-LINE(1)
           MOVE CUST-ADDR-LINE-2 TO EXP-CUST-ADDR-LINE(2)
           MOVE CUST-ADDR-LINE-3 TO EXP-CUST-ADDR-LINE(3)
           MOVE CUST-ADDR-STATE-CD TO EXP-CUST-ADDR-STATE-CD
           MOVE CUST-ADDR-COUNTRY-CD TO EXP-CUST-ADDR-COUNTRY-CD
           MOVE CUST-ADDR-ZIP TO EXP-CUST-ADDR-ZIP
           MOVE CUST-PHONE-NUM-1 TO EXP-CUST-PHONE-NUM(1)
           MOVE CUST-PHONE-NUM-2 TO EXP-CUST-PHONE-NUM(2)
           MOVE CUST-SSN TO EXP-CUST-SSN
           MOVE CUST-GOVT-ISSUED-ID TO EXP-CUST-GOVT-ISSUED-ID
           MOVE CUST-DOB-YYYY-MM-DD TO EXP-CUST-DOB-YYYY-MM-DD
           MOVE CUST-EFT-ACCOUNT-ID TO EXP-CUST-EFT-ACCOUNT-ID
           MOVE CUST-PRI-CARD-HOLDER-IND TO EXP-CUST-PRI-CARD-HOLDER-IND
           MOVE CUST-FICO-CREDIT-SCORE TO EXP-CUST-FICO-CREDIT-SCORE
           
           WRITE EXPORT-OUTPUT-RECORD FROM EXPORT-RECORD
           
           IF NOT WS-EXPORT-OK
               DISPLAY 'ERROR: Writing export record, Status: '
                       WS-EXPORT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-CUSTOMER-RECORDS-EXPORTED
           ADD 1 TO WS-TOTAL-RECORDS-EXPORTED.    
  *****************************************************************
```

</details>
 



 
 
### 3000-EXPORT-ACCOUNTS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:311-322</code></span>
</div>
Processa e exporta registros de contas do sistema de cartão de crédito. O parágrafo lê sequencialmente cada registro de conta do arquivo de origem e cria registros de exportação formatados até atingir o final do arquivo, exibindo mensagens de progresso e o total de contas exportadas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBEXPORT: Processing account records'
           
           PERFORM 3100-READ-ACCOUNT-RECORD
           
           PERFORM UNTIL WS-ACCOUNT-EOF
               PERFORM 3200-CREATE-ACCOUNT-EXP-REC                      
               PERFORM 3100-READ-ACCOUNT-RECORD
           END-PERFORM
           
           DISPLAY 'CBEXPORT: Accounts exported: '
```

</details>
 



 
 
### WS-ACCOUNT-RECORDS-EXPORTED
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:323-325</code></span>
</div>
Parágrafo que marca o ponto de conclusão do processamento de exportação de registros de contas, servindo como seção de encerramento dentro da divisão de procedimentos do programa de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
```

</details>
 



 
 
### 3100-READ-ACCOUNT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:326-336</code></span>
</div>
Lê um registro do arquivo de entrada de contas (ACCOUNT-INPUT) e valida o status da operação. Caso ocorra um erro na leitura e o arquivo não tenha atingido o final, exibe uma mensagem de erro com o código de status e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           READ ACCOUNT-INPUT
           
           IF NOT WS-ACCOUNT-OK AND NOT WS-ACCOUNT-EOF
               DISPLAY 'ERROR: Reading ACCOUNT-INPUT, Status: '
                       WS-ACCOUNT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

      *****************************************************************
```

</details>
 



 
 
### 3200-CREATE-ACCOUNT-EXP-REC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:337-374</code></span>
</div>
Parágrafo responsável por preparar e exportar um registro de conta para o arquivo de saída. Inicializa o registro de exportação com metadados padrão (tipo de registro, timestamp, sequência, branch e região), mapeia todos os campos da conta de origem para a estrutura de exportação e escreve o registro no arquivo de output. Caso ocorra erro na escrita, o programa é abortado; caso contrário, incrementa os contadores de registros exportados para auditoria e rastreamento do processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE EXPORT-RECORD
           
      *    Set record type and common fields
           MOVE 'A' TO EXPORT-REC-TYPE
           MOVE WS-FORMATTED-TIMESTAMP TO EXPORT-TIMESTAMP
           ADD 1 TO WS-SEQUENCE-COUNTER
           MOVE WS-SEQUENCE-COUNTER TO EXPORT-SEQUENCE-NUM
           MOVE '0001' TO EXPORT-BRANCH-ID
           MOVE 'NORTH' TO EXPORT-REGION-CODE
           
      *    Map account fields to export record
           MOVE ACCT-ID TO EXP-ACCT-ID
           MOVE ACCT-ACTIVE-STATUS TO EXP-ACCT-ACTIVE-STATUS
           MOVE ACCT-CURR-BAL TO EXP-ACCT-CURR-BAL
           MOVE ACCT-CREDIT-LIMIT TO EXP-ACCT-CREDIT-LIMIT
           MOVE ACCT-CASH-CREDIT-LIMIT TO EXP-ACCT-CASH-CREDIT-LIMIT
           MOVE ACCT-OPEN-DATE TO EXP-ACCT-OPEN-DATE
           MOVE ACCT-EXPIRAION-DATE TO EXP-ACCT-EXPIRAION-DATE
           MOVE ACCT-REISSUE-DATE TO EXP-ACCT-REISSUE-DATE
           MOVE ACCT-CURR-CYC-CREDIT TO EXP-ACCT-CURR-CYC-CREDIT
           MOVE ACCT-CURR-CYC-DEBIT TO EXP-ACCT-CURR-CYC-DEBIT
           MOVE ACCT-ADDR-ZIP TO EXP-ACCT-ADDR-ZIP
           MOVE ACCT-GROUP-ID TO EXP-ACCT-GROUP-ID
           
           WRITE EXPORT-OUTPUT-RECORD FROM EXPORT-RECORD
           
           IF NOT WS-EXPORT-OK
               DISPLAY 'ERROR: Writing export record, Status: '
                       WS-EXPORT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-ACCOUNT-RECORDS-EXPORTED
           ADD 1 TO WS-TOTAL-RECORDS-EXPORTED.

      *****************************************************************
```

</details>
 



 
 
### 4000-EXPORT-XREFS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:375-386</code></span>
</div>
Processa e exporta registros de referência cruzada do sistema de cartão de crédito. O parágrafo lê sequencialmente cada registro de referência cruzada e cria um registro de exportação correspondente até atingir o final do arquivo, exibindo mensagens de progresso no início e fim do processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBEXPORT: Processing cross-reference records'
           
           PERFORM 4100-READ-XREF-RECORD
           
           PERFORM UNTIL WS-XREF-EOF
               PERFORM 4200-CREATE-XREF-EXPORT-RECORD
               PERFORM 4100-READ-XREF-RECORD
           END-PERFORM
           
           DISPLAY 'CBEXPORT: Cross-references exported: '
```

</details>
 



 
 
### WS-XREF-RECORDS-EXPORTED
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:387-389</code></span>
</div>
Parágrafo de procedimento responsável pelo processamento e exportação de registros de referência cruzada (cross-reference) dentro do fluxo de gerenciamento de cartões de crédito, integrando dados de transações e clientes para fins de auditoria e rastreabilidade do sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
```

</details>
 



 
 
### 4100-READ-XREF-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:390-400</code></span>
</div>
Lê um registro do arquivo de referência cruzada (XREF-INPUT) e valida o status da operação. Caso ocorra um erro na leitura que não seja fim de arquivo, exibe a mensagem de erro com o código de status e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           READ XREF-INPUT
           
           IF NOT WS-XREF-OK AND NOT WS-XREF-EOF
               DISPLAY 'ERROR: Reading XREF-INPUT, Status: '
                       WS-XREF-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

      *****************************************************************
```

</details>
 



 
 
### 4200-CREATE-XREF-EXPORT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:401-429</code></span>
</div>
Parágrafo responsável por criar e exportar registros de referência cruzada (xref) para um arquivo de saída. Inicializa um registro de exportação com tipo 'X', timestamp formatado, número sequencial e informações de branch/região, mapeando os campos de referência cruzada (número do cartão, ID do cliente e ID da conta) para o registro de exportação. Após escrever o registro no arquivo de saída, valida o status da operação e incrementa os contadores de registros exportados; em caso de erro, aborta o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE EXPORT-RECORD
           
      *    Set record type and common fields
           MOVE 'X' TO EXPORT-REC-TYPE
           MOVE WS-FORMATTED-TIMESTAMP TO EXPORT-TIMESTAMP
           ADD 1 TO WS-SEQUENCE-COUNTER
           MOVE WS-SEQUENCE-COUNTER TO EXPORT-SEQUENCE-NUM
           MOVE '0001' TO EXPORT-BRANCH-ID
           MOVE 'NORTH' TO EXPORT-REGION-CODE
           
      *    Map xref fields to export record
           MOVE XREF-CARD-NUM TO EXP-XREF-CARD-NUM
           MOVE XREF-CUST-ID TO EXP-XREF-CUST-ID
           MOVE XREF-ACCT-ID TO EXP-XREF-ACCT-ID
           
           WRITE EXPORT-OUTPUT-RECORD FROM EXPORT-RECORD
           
           IF NOT WS-EXPORT-OK
               DISPLAY 'ERROR: Writing export record, Status: '
                       WS-EXPORT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-XREF-RECORDS-EXPORTED
           ADD 1 TO WS-TOTAL-RECORDS-EXPORTED.

      *****************************************************************
```

</details>
 



 
 
### 5000-EXPORT-TRANSACTIONS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:430-441</code></span>
</div>
Processa e exporta registros de transações de cartão de crédito, lendo sequencialmente cada transação do arquivo de origem e transformando-a em um formato de registro de exportação até atingir o final do arquivo. Exibe mensagens de progresso indicando o início do processamento e a quantidade total de transações exportadas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBEXPORT: Processing transaction records'
           
           PERFORM 5100-READ-TRANSACTION-RECORD
           
           PERFORM UNTIL WS-TRANSACTION-EOF
               PERFORM 5200-CREATE-TRAN-EXP-REC                         
               PERFORM 5100-READ-TRANSACTION-RECORD
           END-PERFORM
           
           DISPLAY 'CBEXPORT: Transactions exported: '
```

</details>
 



 
 
### WS-TRAN-RECORDS-EXPORTED
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:442-444</code></span>
</div>
Parágrafo que marca o ponto de conclusão do processamento de registros de transações exportados, servindo como um marcador lógico no fluxo de execução do programa de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
```

</details>
 



 
 
### 5100-READ-TRANSACTION-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:445-455</code></span>
</div>
Realiza a leitura de um registro do arquivo de transações (TRANSACTION-INPUT) e valida o status da operação. Caso ocorra um erro de leitura que não seja fim de arquivo, exibe a mensagem de erro com o código de status e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           READ TRANSACTION-INPUT
           
           IF NOT WS-TRANSACTION-OK AND NOT WS-TRANSACTION-EOF
               DISPLAY 'ERROR: Reading TRANSACTION-INPUT, Status: '
                       WS-TRANSACTION-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

      *****************************************************************
```

</details>
 



 
 
### 5200-CREATE-TRAN-EXP-REC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:456-494</code></span>
</div>
Parágrafo responsável por construir e exportar registros de transações para um arquivo de saída. Inicializa o registro de exportação com metadados padrão (tipo de registro, timestamp formatado, sequência e identificadores de filial/região), mapeia os campos da transação de origem para a estrutura de exportação e escreve o registro no arquivo de saída. Incrementa contadores de controle para rastreamento de transações exportadas e trata erros de escrita encerrando o programa em caso de falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE EXPORT-RECORD
           
      *    Set record type and common fields
           MOVE 'T' TO EXPORT-REC-TYPE
           MOVE WS-FORMATTED-TIMESTAMP TO EXPORT-TIMESTAMP
           ADD 1 TO WS-SEQUENCE-COUNTER
           MOVE WS-SEQUENCE-COUNTER TO EXPORT-SEQUENCE-NUM
           MOVE '0001' TO EXPORT-BRANCH-ID
           MOVE 'NORTH' TO EXPORT-REGION-CODE
           
      *    Map transaction fields to export record
           MOVE TRAN-ID TO EXP-TRAN-ID
           MOVE TRAN-TYPE-CD TO EXP-TRAN-TYPE-CD
           MOVE TRAN-CAT-CD TO EXP-TRAN-CAT-CD
           MOVE TRAN-SOURCE TO EXP-TRAN-SOURCE
           MOVE TRAN-DESC TO EXP-TRAN-DESC
           MOVE TRAN-AMT TO EXP-TRAN-AMT
           MOVE TRAN-MERCHANT-ID TO EXP-TRAN-MERCHANT-ID
           MOVE TRAN-MERCHANT-NAME TO EXP-TRAN-MERCHANT-NAME
           MOVE TRAN-MERCHANT-CITY TO EXP-TRAN-MERCHANT-CITY
           MOVE TRAN-MERCHANT-ZIP TO EXP-TRAN-MERCHANT-ZIP
           MOVE TRAN-CARD-NUM TO EXP-TRAN-CARD-NUM
           MOVE TRAN-ORIG-TS TO EXP-TRAN-ORIG-TS
           MOVE TRAN-PROC-TS TO EXP-TRAN-PROC-TS
           
           WRITE EXPORT-OUTPUT-RECORD FROM EXPORT-RECORD
           
           IF NOT WS-EXPORT-OK
               DISPLAY 'ERROR: Writing export record, Status: '
                       WS-EXPORT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-TRAN-RECORDS-EXPORTED                            
           ADD 1 TO WS-TOTAL-RECORDS-EXPORTED.

      *****************************************************************
```

</details>
 



 
 
### 5500-EXPORT-CARDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:495-506</code></span>
</div>
Processa e exporta registros de cartões de crédito do arquivo de origem, lendo sequencialmente cada registro de cartão e criando registros formatados para exportação até atingir o final do arquivo. Exibe mensagens de progresso indicando o início do processamento e a quantidade total de cartões exportados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBEXPORT: Processing card records'
           
           PERFORM 5600-READ-CARD-RECORD
           
           PERFORM UNTIL WS-CARD-EOF
               PERFORM 5700-CREATE-CARD-EXPORT-RECORD
               PERFORM 5600-READ-CARD-RECORD
           END-PERFORM
           
           DISPLAY 'CBEXPORT: Cards exported: '
```

</details>
 



 
 
### WS-CARD-RECORDS-EXPORTED
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:507-509</code></span>
</div>
Parágrafo que marca a seção de processamento relacionada à exportação de registros de cartões de crédito. Utilizado como ponto de controle no fluxo de procedimentos para organizar a lógica de manipulação e saída de dados de cartões no sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
```

</details>
 



 
 
### 5600-READ-CARD-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:510-520</code></span>
</div>
Realiza a leitura de um registro do arquivo de entrada de cartões (CARD-INPUT) e valida o status da operação. Caso ocorra um erro na leitura e o arquivo não tenha atingido o final, exibe uma mensagem de erro com o código de status e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           READ CARD-INPUT
           
           IF NOT WS-CARD-OK AND NOT WS-CARD-EOF
               DISPLAY 'ERROR: Reading CARD-INPUT, Status: '
                       WS-CARD-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

      *****************************************************************
```

</details>
 



 
 
### 5700-CREATE-CARD-EXPORT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:521-552</code></span>
</div>
Parágrafo responsável por criar e exportar registros de cartão de crédito para um arquivo de saída. Inicializa os campos do registro de exportação com informações de controle (tipo de registro, timestamp, sequência, branch e região), mapeia os dados do cartão (número, ID da conta, CVV, nome embossado, data de expiração e status) para a estrutura de exportação e escreve o registro no arquivo de saída. Incrementa os contadores de registros exportados e trata erros de escrita, encerrando o programa em caso de falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE EXPORT-RECORD
           
      *    Set record type and common fields
           MOVE 'D' TO EXPORT-REC-TYPE
           MOVE WS-FORMATTED-TIMESTAMP TO EXPORT-TIMESTAMP
           ADD 1 TO WS-SEQUENCE-COUNTER
           MOVE WS-SEQUENCE-COUNTER TO EXPORT-SEQUENCE-NUM
           MOVE '0001' TO EXPORT-BRANCH-ID
           MOVE 'NORTH' TO EXPORT-REGION-CODE
           
      *    Map card fields to export record
           MOVE CARD-NUM TO EXP-CARD-NUM
           MOVE CARD-ACCT-ID TO EXP-CARD-ACCT-ID
           MOVE CARD-CVV-CD TO EXP-CARD-CVV-CD
           MOVE CARD-EMBOSSED-NAME TO EXP-CARD-EMBOSSED-NAME
           MOVE CARD-EXPIRAION-DATE TO EXP-CARD-EXPIRAION-DATE
           MOVE CARD-ACTIVE-STATUS TO EXP-CARD-ACTIVE-STATUS
           
           WRITE EXPORT-OUTPUT-RECORD FROM EXPORT-RECORD
           
           IF NOT WS-EXPORT-OK
               DISPLAY 'ERROR: Writing export record, Status: '
                       WS-EXPORT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-CARD-RECORDS-EXPORTED
           ADD 1 TO WS-TOTAL-RECORDS-EXPORTED.

      *****************************************************************
```

</details>
 



 
 
### 6000-FINALIZE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:553-571</code></span>
</div>
Parágrafo de finalização que encerra todos os arquivos de entrada e saída do processo de exportação, exibindo um resumo detalhado das estatísticas de processamento. Apresenta a contagem total de registros exportados por tipo de entidade (clientes, contas, referências cruzadas, transações e cartões), fornecendo visibilidade sobre o volume de dados processados durante a execução do programa de exportação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           CLOSE CUSTOMER-INPUT
           CLOSE ACCOUNT-INPUT
           CLOSE XREF-INPUT
           CLOSE TRANSACTION-INPUT
           CLOSE CARD-INPUT
           CLOSE EXPORT-OUTPUT
           
           DISPLAY 'CBEXPORT: Export completed'
           DISPLAY 'CBEXPORT: Customers Exported: ' 
                   WS-CUSTOMER-RECORDS-EXPORTED
           DISPLAY 'CBEXPORT: Accounts Exported: ' 
                   WS-ACCOUNT-RECORDS-EXPORTED
           DISPLAY 'CBEXPORT: XRefs Exported: ' WS-XREF-RECORDS-EXPORTED
           DISPLAY 'CBEXPORT: Transactions Exported: ' 
                   WS-TRAN-RECORDS-EXPORTED
           DISPLAY 'CBEXPORT: Cards Exported: ' WS-CARD-RECORDS-EXPORTED
           DISPLAY 'CBEXPORT: Total Records Exported: '
```

</details>
 



 
 
### WS-TOTAL-RECORDS-EXPORTED
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:572-574</code></span>
</div>
Parágrafo responsável por finalizar o processamento de exportação de registros, marcando o término da operação de extração de dados de cartões de crédito e consolidando as métricas totais de registros processados durante a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
```

</details>
 



 
 
### 9999-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.cbl:575-581</code></span>
</div>
Parágrafo responsável por encerrar anormalmente o programa exibindo uma mensagem de diagnóstico e invocando a rotina de ABEND do COBOL (CEE3ABD). Utilizado em cenários de erro crítico onde o programa não pode continuar sua execução normal, facilitando a captura de informações de depuração durante testes de modernização da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBEXPORT: ABENDING PROGRAM'
           CALL 'CEE3ABD'.      
      *
      * Ver: CardDemo_v2.0-44-gb6e9c27-254 Date: 2025-10-16 14:07:18 CDT
      *
```

</details>
 
 
 
 
 
 

 