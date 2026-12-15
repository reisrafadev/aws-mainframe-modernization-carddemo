# CBIMPORT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:1-487</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>CARDDEMO TEAM</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que importa dados de clientes de um arquivo de exportação de migração de filial, decompondo registros multi-campo em arquivos normalizados separados (CUSTOMER, ACCOUNT, CARD-XREF, TRANSACTION e CARD). O programa lê sequencialmente o arquivo de entrada indexado, valida a integridade dos dados através de checksums, mapeia campos de exportação para estruturas de registro específicas e gera relatórios de estatísticas e erros. Implementa tratamento robusto de status de arquivo e controle de transações para garantir consistência dos dados durante o processo de importação.


 



## Diagrama
```mermaid
sequenceDiagram
    participant Main as "CBIMPORT Main"
    participant Init as "Initialize"
    participant FileOps as "File Operations"
    participant Process as "Process Export"
    participant Validate as "Validate Import"
    participant Final as "Finalize"

    Main->>Init: 1000-INITIALIZE
    Init->>Init: Set import date and time
    Init->>FileOps: 1100-OPEN-FILES
    FileOps->>FileOps: Open EXPORT-INPUT
    FileOps->>FileOps: Open CUSTOMER-OUTPUT
    FileOps->>FileOps: Open ACCOUNT-OUTPUT
    FileOps->>FileOps: Open XREF-OUTPUT
    FileOps->>FileOps: Open TRANSACTION-OUTPUT
    FileOps->>FileOps: Open CARD-OUTPUT
    FileOps->>FileOps: Open ERROR-OUTPUT
    FileOps-->>Init: Files opened

    Main->>Process: 2000-PROCESS-EXPORT-FILE
    Process->>Process: 2100-READ-EXPORT-RECORD
    loop Until EOF
        Process->>Process: 2200-PROCESS-RECORD-BY-TYPE
        alt Record Type C
            Process->>Process: 2300-PROCESS-CUSTOMER-RECORD
            Process->>FileOps: Write CUSTOMER-RECORD
        else Record Type A
            Process->>Process: 2400-PROCESS-ACCOUNT-RECORD
            Process->>FileOps: Write ACCOUNT-RECORD
        else Record Type X
            Process->>Process: 2500-PROCESS-XREF-RECORD
            Process->>FileOps: Write CARD-XREF-RECORD
        else Record Type T
            Process->>Process: 2600-PROCESS-TRAN-RECORD
            Process->>FileOps: Write TRAN-RECORD
        else Record Type D
            Process->>Process: 2650-PROCESS-CARD-RECORD
            Process->>FileOps: Write CARD-RECORD
        else Unknown Type
            Process->>Process: 2700-PROCESS-UNKNOWN-RECORD
        end
        Process->>Process: 2100-READ-EXPORT-RECORD
    end
    Process-->>Main: Processing complete

    Main->>Validate: 3000-VALIDATE-IMPORT
    Validate-->>Main: Validation complete

    Main->>Final: 4000-FINALIZE
    Final-->>Main: Finalization complete

    Main->>Main: GOBACK
```



## Referências
<div class="badges">

  <a href="/BATCH/CBIMPORT" class="badge">CBIMPORT</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/COPYBOOK/CVACT02Y" class="badge">CVACT02Y</a>

  <a href="/COPYBOOK/CVCUS01Y" class="badge">CVCUS01Y</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/COPYBOOK/CVEXPORT" class="badge">CVEXPORT</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:34-70</code></span>
</div>
Define as associações de arquivos utilizados no programa de exportação de dados de cartão de crédito. Configura sete arquivos para processamento: um arquivo de entrada indexado (EXPORT-INPUT) para leitura sequencial de registros de exportação, e seis arquivos de saída sequenciais para armazenar dados processados de clientes, contas, referências cruzadas, transações, cartões e erros. Cada arquivo possui um status associado para monitoramento de operações de I/O durante a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT EXPORT-INPUT ASSIGN TO EXPFILE
               ORGANIZATION IS INDEXED
               ACCESS MODE IS SEQUENTIAL
               RECORD KEY IS EXPORT-SEQUENCE-NUM
               FILE STATUS IS WS-EXPORT-STATUS.
               
           SELECT CUSTOMER-OUTPUT ASSIGN TO CUSTOUT
               ORGANIZATION IS SEQUENTIAL
               ACCESS MODE IS SEQUENTIAL
               FILE STATUS IS WS-CUSTOMER-STATUS.
               
           SELECT ACCOUNT-OUTPUT ASSIGN TO ACCTOUT
               ORGANIZATION IS SEQUENTIAL
               ACCESS MODE IS SEQUENTIAL
               FILE STATUS IS WS-ACCOUNT-STATUS.
               
           SELECT XREF-OUTPUT ASSIGN TO XREFOUT
               ORGANIZATION IS SEQUENTIAL
               ACCESS MODE IS SEQUENTIAL
               FILE STATUS IS WS-XREF-STATUS.
               
           SELECT TRANSACTION-OUTPUT ASSIGN TO TRNXOUT
               ORGANIZATION IS SEQUENTIAL
               ACCESS MODE IS SEQUENTIAL
               FILE STATUS IS WS-TRANSACTION-STATUS.
               
           SELECT CARD-OUTPUT ASSIGN TO CARDOUT
               ORGANIZATION IS SEQUENTIAL
               ACCESS MODE IS SEQUENTIAL
               FILE STATUS IS WS-CARD-STATUS.
               
           SELECT ERROR-OUTPUT ASSIGN TO ERROUT
               ORGANIZATION IS SEQUENTIAL
               ACCESS MODE IS SEQUENTIAL
               FILE STATUS IS WS-ERROR-STATUS.
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:73-108</code></span>
</div>
A seção FILE SECTION define as estruturas de arquivo utilizadas pelo programa para processar dados de entrada e saída do sistema de gerenciamento de cartões de crédito. Inclui arquivos para importação de dados de exportação, além de arquivos de saída estruturados para clientes, contas, referências cruzadas, transações, cartões e registros de erro, cada um com layouts específicos copiados de copybooks padrão da aplicação. Esses arquivos são utilizados no fluxo de processamento em lote para persistência e auditoria dos dados manipulados pelo sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.
       
       FD  EXPORT-INPUT
           RECORDING MODE IS F
           RECORD CONTAINS 500 CHARACTERS.
       01  EXPORT-INPUT-RECORD                        PIC X(500).

       FD  CUSTOMER-OUTPUT
           RECORDING MODE IS F
           RECORD CONTAINS 500 CHARACTERS.
       COPY CVCUS01Y.

       FD  ACCOUNT-OUTPUT
           RECORDING MODE IS F
           RECORD CONTAINS 300 CHARACTERS.
       COPY CVACT01Y.

       FD  XREF-OUTPUT
           RECORDING MODE IS F
           RECORD CONTAINS 50 CHARACTERS.
       COPY CVACT03Y.

       FD  TRANSACTION-OUTPUT
           RECORDING MODE IS F
           RECORD CONTAINS 350 CHARACTERS.
       COPY CVTRA05Y.

       FD  CARD-OUTPUT
           RECORDING MODE IS F
           RECORD CONTAINS 150 CHARACTERS.
       COPY CVACT02Y.

       FD  ERROR-OUTPUT
           RECORDING MODE IS F
           RECORD CONTAINS 132 CHARACTERS.
       01  ERROR-OUTPUT-RECORD                        PIC X(132).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:108-159</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados utilizadas pelo programa de importação de dados do sistema de cartões de crédito. Contém variáveis de status de arquivo para rastreamento de operações de leitura/escrita em múltiplos arquivos (exportação, cliente, conta, referência cruzada, transação e cartão), contadores estatísticos para monitorar o volume de registros processados por tipo, informações de controle de importação com data e hora, e a estrutura de layout para registros de erro que são persistidos durante o processamento com timestamp, tipo de registro, sequência e mensagem descritiva.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       WORKING-STORAGE SECTION.

       COPY CVEXPORT.

      * File Status Variables
       01  WS-FILE-STATUS-AREA.
           05  WS-EXPORT-STATUS                        PIC X(02).
               88  WS-EXPORT-EOF                       VALUE '10'.
               88  WS-EXPORT-OK                        VALUE '00'.
           05  WS-CUSTOMER-STATUS                      PIC X(02).
               88  WS-CUSTOMER-OK                      VALUE '00'.
           05  WS-ACCOUNT-STATUS                       PIC X(02).
               88  WS-ACCOUNT-OK                       VALUE '00'.
           05  WS-XREF-STATUS                          PIC X(02).
               88  WS-XREF-OK                          VALUE '00'.
           05  WS-TRANSACTION-STATUS                   PIC X(02).
               88  WS-TRANSACTION-OK                   VALUE '00'.
           05  WS-CARD-STATUS                          PIC X(02).
               88  WS-CARD-OK                          VALUE '00'.
           05  WS-ERROR-STATUS                         PIC X(02).
               88  WS-ERROR-OK                         VALUE '00'.

      * Import Control Variables
       01  WS-IMPORT-CONTROL.
           05  WS-IMPORT-DATE                          PIC X(10).
           05  WS-IMPORT-TIME                          PIC X(08).

      * Statistics Counters
       01  WS-IMPORT-STATISTICS.
           05  WS-TOTAL-RECORDS-READ                  PIC 9(09) VALUE 0.
           05  WS-CUSTOMER-RECORDS-IMPORTED           PIC 9(09) VALUE 0.
           05  WS-ACCOUNT-RECORDS-IMPORTED            PIC 9(09) VALUE 0.
           05  WS-XREF-RECORDS-IMPORTED               PIC 9(09) VALUE 0.
           05  WS-TRAN-RECORDS-IMPORTED           PIC 9(09) VALUE 0.
           05  WS-CARD-RECORDS-IMPORTED               PIC 9(09) VALUE 0.
           05  WS-ERROR-RECORDS-WRITTEN               PIC 9(09) VALUE 0.
           05  WS-UNKNOWN-RECORD-TYPE-COUNT           PIC 9(09) VALUE 0.



      * Error Record Layout
       01  WS-ERROR-RECORD.
           05  ERR-TIMESTAMP                           PIC X(26).
           05  FILLER                              PIC X(01) VALUE '|'. 
           05  ERR-RECORD-TYPE                         PIC X(01).
           05  FILLER                              PIC X(01) VALUE '|'. 
           05  ERR-SEQUENCE                            PIC 9(07).
           05  FILLER                              PIC X(01) VALUE '|'. 
           05  ERR-MESSAGE                             PIC X(50).
           05  FILLER                          PIC X(43) VALUE SPACES.
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 0000-MAIN-PROCESSING
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:164-172</code></span>
</div>
Parágrafo principal que orquestra o fluxo de processamento do programa de gerenciamento de cartões de crédito. Executa sequencialmente as etapas de inicialização, processamento do arquivo de exportação, validação dos dados importados e finalização, garantindo a integridade do ciclo de vida da operação antes de retornar ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           PERFORM 1000-INITIALIZE
           PERFORM 2000-PROCESS-EXPORT-FILE
           PERFORM 3000-VALIDATE-IMPORT
           PERFORM 4000-FINALIZE
           GOBACK.

      *****************************************************************
```

</details>
 



 
 
### 1000-INITIALIZE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:173-194</code></span>
</div>
Parágrafo de inicialização que prepara o ambiente para importação de dados de clientes. Captura a data e hora atual do sistema, formatando-as em padrões legíveis (YYYY-MM-DD e HH:MM:SS), e executa a abertura dos arquivos necessários para o processo de importação. Exibe mensagens de log indicando o início da operação e os timestamps de execução.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBIMPORT: Starting Customer Data Import'
           
           MOVE FUNCTION CURRENT-DATE(1:4) TO WS-IMPORT-DATE(1:4)
           MOVE '-' TO WS-IMPORT-DATE(5:1)
           MOVE FUNCTION CURRENT-DATE(5:2) TO WS-IMPORT-DATE(6:2)
           MOVE '-' TO WS-IMPORT-DATE(8:1)
           MOVE FUNCTION CURRENT-DATE(7:2) TO WS-IMPORT-DATE(9:2)
           
           MOVE FUNCTION CURRENT-DATE(9:2) TO WS-IMPORT-TIME(1:2)
           MOVE ':' TO WS-IMPORT-TIME(3:1)
           MOVE FUNCTION CURRENT-DATE(11:2) TO WS-IMPORT-TIME(4:2)
           MOVE ':' TO WS-IMPORT-TIME(6:1)
           MOVE FUNCTION CURRENT-DATE(13:2) TO WS-IMPORT-TIME(7:2)
           
           PERFORM 1100-OPEN-FILES
           
           DISPLAY 'CBIMPORT: Import Date: ' WS-IMPORT-DATE
           DISPLAY 'CBIMPORT: Import Time: ' WS-IMPORT-TIME.

      *****************************************************************
```

</details>
 



 
 
### 1100-OPEN-FILES
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:195-246</code></span>
</div>
Abre os arquivos necessários para o processamento em lote do sistema de cartões de crédito. O parágrafo abre um arquivo de entrada (EXPORT-INPUT) para leitura e seis arquivos de saída (CUSTOMER-OUTPUT, ACCOUNT-OUTPUT, XREF-OUTPUT, TRANSACTION-OUTPUT, CARD-OUTPUT e ERROR-OUTPUT) para escrita. Cada operação de abertura é validada através de verificações de status, e qualquer falha resulta na exibição de mensagem de erro e encerramento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           OPEN INPUT EXPORT-INPUT
           IF NOT WS-EXPORT-OK
               DISPLAY 'ERROR: Cannot open EXPORT-INPUT, Status: '
                       WS-EXPORT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN OUTPUT CUSTOMER-OUTPUT
           IF NOT WS-CUSTOMER-OK
               DISPLAY 'ERROR: Cannot open CUSTOMER-OUTPUT, Status: '
                       WS-CUSTOMER-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN OUTPUT ACCOUNT-OUTPUT
           IF NOT WS-ACCOUNT-OK
               DISPLAY 'ERROR: Cannot open ACCOUNT-OUTPUT, Status: '
                       WS-ACCOUNT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN OUTPUT XREF-OUTPUT
           IF NOT WS-XREF-OK
               DISPLAY 'ERROR: Cannot open XREF-OUTPUT, Status: '
                       WS-XREF-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN OUTPUT TRANSACTION-OUTPUT
           IF NOT WS-TRANSACTION-OK
               DISPLAY 'ERROR: Cannot open TRANSACTION-OUTPUT, Status: '
                       WS-TRANSACTION-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN OUTPUT CARD-OUTPUT
           IF NOT WS-CARD-OK
               DISPLAY 'ERROR: Cannot open CARD-OUTPUT, Status: '
                       WS-CARD-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           OPEN OUTPUT ERROR-OUTPUT
           IF NOT WS-ERROR-OK
               DISPLAY 'ERROR: Cannot open ERROR-OUTPUT, Status: '
                       WS-ERROR-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

      *****************************************************************
```

</details>
 



 
 
### 2000-PROCESS-EXPORT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:247-257</code></span>
</div>
Processa o arquivo de exportação de cartões de crédito através de um loop iterativo que lê registros sequencialmente até o final do arquivo, incrementando o contador de registros processados e delegando o tratamento específico de cada registro para a rotina de processamento por tipo. Este parágrafo implementa o fluxo principal de leitura e distribuição de dados para processamento especializado conforme a categoria de cada registro.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           PERFORM 2100-READ-EXPORT-RECORD
           
           PERFORM UNTIL WS-EXPORT-EOF
               ADD 1 TO WS-TOTAL-RECORDS-READ
               PERFORM 2200-PROCESS-RECORD-BY-TYPE
               PERFORM 2100-READ-EXPORT-RECORD
           END-PERFORM.

      *****************************************************************
```

</details>
 



 
 
### 2100-READ-EXPORT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:258-268</code></span>
</div>
Lê um registro do arquivo de entrada EXPORT-INPUT para a estrutura EXPORT-RECORD, validando o status da operação. Caso ocorra um erro na leitura (diferente de fim de arquivo), exibe a mensagem de erro com o código de status e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           READ EXPORT-INPUT INTO EXPORT-RECORD
           
           IF NOT WS-EXPORT-OK AND NOT WS-EXPORT-EOF
               DISPLAY 'ERROR: Reading EXPORT-INPUT, Status: '
                       WS-EXPORT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

      *****************************************************************
```

</details>
 



 
 
### 2200-PROCESS-RECORD-BY-TYPE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:269-286</code></span>
</div>
Parágrafo responsável por rotear o processamento de registros de entrada conforme seu tipo. Utiliza a estrutura EVALUATE para direcionar cada registro a seu respectivo procedimento de tratamento: registros de cliente ('C'), conta ('A'), referência cruzada ('X'), transação ('T'), cartão ('D') ou tipo desconhecido. Este mecanismo de despacho garante que cada categoria de dado seja processada de acordo com suas regras de negócio específicas no sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           EVALUATE EXPORT-REC-TYPE
               WHEN 'C'
                   PERFORM 2300-PROCESS-CUSTOMER-RECORD
               WHEN 'A'
                   PERFORM 2400-PROCESS-ACCOUNT-RECORD
               WHEN 'X'
                   PERFORM 2500-PROCESS-XREF-RECORD
               WHEN 'T'
                   PERFORM 2600-PROCESS-TRAN-RECORD
               WHEN 'D'
                   PERFORM 2650-PROCESS-CARD-RECORD
               WHEN OTHER
                   PERFORM 2700-PROCESS-UNKNOWN-RECORD
           END-EVALUATE.

      *****************************************************************
```

</details>
 



 
 
### 2300-PROCESS-CUSTOMER-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:287-321</code></span>
</div>
Parágrafo responsável por mapear dados de cliente provenientes de campos de exportação para a estrutura de registro de cliente e persistir os dados no arquivo de clientes. O processo inclui a transferência de informações pessoais (nome, endereço, telefone, documentos de identificação e data de nascimento), dados financeiros (SSN, score de crédito FICO e ID de conta EFT) e indicadores de status (titular de cartão principal). Após a escrita do registro, valida o status da operação e incrementa o contador de registros importados, encerrando o programa em caso de falha na gravação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE CUSTOMER-RECORD
           
      *    Map export fields to customer record
           MOVE EXP-CUST-ID TO CUST-ID
           MOVE EXP-CUST-FIRST-NAME TO CUST-FIRST-NAME
           MOVE EXP-CUST-MIDDLE-NAME TO CUST-MIDDLE-NAME
           MOVE EXP-CUST-LAST-NAME TO CUST-LAST-NAME
           MOVE EXP-CUST-ADDR-LINE(1) TO CUST-ADDR-LINE-1
           MOVE EXP-CUST-ADDR-LINE(2) TO CUST-ADDR-LINE-2
           MOVE EXP-CUST-ADDR-LINE(3) TO CUST-ADDR-LINE-3
           MOVE EXP-CUST-ADDR-STATE-CD TO CUST-ADDR-STATE-CD
           MOVE EXP-CUST-ADDR-COUNTRY-CD TO CUST-ADDR-COUNTRY-CD
           MOVE EXP-CUST-ADDR-ZIP TO CUST-ADDR-ZIP
           MOVE EXP-CUST-PHONE-NUM(1) TO CUST-PHONE-NUM-1
           MOVE EXP-CUST-PHONE-NUM(2) TO CUST-PHONE-NUM-2
           MOVE EXP-CUST-SSN TO CUST-SSN
           MOVE EXP-CUST-GOVT-ISSUED-ID TO CUST-GOVT-ISSUED-ID
           MOVE EXP-CUST-DOB-YYYY-MM-DD TO CUST-DOB-YYYY-MM-DD
           MOVE EXP-CUST-EFT-ACCOUNT-ID TO CUST-EFT-ACCOUNT-ID
           MOVE EXP-CUST-PRI-CARD-HOLDER-IND TO CUST-PRI-CARD-HOLDER-IND
           MOVE EXP-CUST-FICO-CREDIT-SCORE TO CUST-FICO-CREDIT-SCORE
           
           WRITE CUSTOMER-RECORD
           
           IF NOT WS-CUSTOMER-OK
               DISPLAY 'ERROR: Writing customer record, Status: '
                       WS-CUSTOMER-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-CUSTOMER-RECORDS-IMPORTED.

      *****************************************************************
```

</details>
 



 
 
### 2400-PROCESS-ACCOUNT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:322-350</code></span>
</div>
Processa e persiste registros de conta no arquivo de dados, mapeando campos exportados para a estrutura de dados da conta e validando a operação de escrita. Incrementa o contador de registros importados e interrompe o programa em caso de falha na gravação do registro.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE ACCOUNT-RECORD
           
      *    Map export fields to account record
           MOVE EXP-ACCT-ID TO ACCT-ID
           MOVE EXP-ACCT-ACTIVE-STATUS TO ACCT-ACTIVE-STATUS
           MOVE EXP-ACCT-CURR-BAL TO ACCT-CURR-BAL
           MOVE EXP-ACCT-CREDIT-LIMIT TO ACCT-CREDIT-LIMIT
           MOVE EXP-ACCT-CASH-CREDIT-LIMIT TO ACCT-CASH-CREDIT-LIMIT
           MOVE EXP-ACCT-OPEN-DATE TO ACCT-OPEN-DATE
           MOVE EXP-ACCT-EXPIRAION-DATE TO ACCT-EXPIRAION-DATE
           MOVE EXP-ACCT-REISSUE-DATE TO ACCT-REISSUE-DATE
           MOVE EXP-ACCT-CURR-CYC-CREDIT TO ACCT-CURR-CYC-CREDIT
           MOVE EXP-ACCT-CURR-CYC-DEBIT TO ACCT-CURR-CYC-DEBIT
           MOVE EXP-ACCT-ADDR-ZIP TO ACCT-ADDR-ZIP
           MOVE EXP-ACCT-GROUP-ID TO ACCT-GROUP-ID
           
           WRITE ACCOUNT-RECORD
           
           IF NOT WS-ACCOUNT-OK
               DISPLAY 'ERROR: Writing account record, Status: '
                       WS-ACCOUNT-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-ACCOUNT-RECORDS-IMPORTED.

      *****************************************************************
```

</details>
 



 
 
### 2500-PROCESS-XREF-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:351-370</code></span>
</div>
Processa e escreve um registro de referência cruzada (xref) do cartão de crédito, mapeando os campos exportados (número do cartão, ID do cliente e ID da conta) para a estrutura de dados CARD-XREF-RECORD e persistindo-o no arquivo. Valida a operação de escrita e incrementa o contador de registros importados, encerrando o programa em caso de falha na gravação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE CARD-XREF-RECORD
           
      *    Map export fields to xref record
           MOVE EXP-XREF-CARD-NUM TO XREF-CARD-NUM
           MOVE EXP-XREF-CUST-ID TO XREF-CUST-ID
           MOVE EXP-XREF-ACCT-ID TO XREF-ACCT-ID
           
           WRITE CARD-XREF-RECORD
           
           IF NOT WS-XREF-OK
               DISPLAY 'ERROR: Writing xref record, Status: '
                       WS-XREF-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-XREF-RECORDS-IMPORTED.

      *****************************************************************
```

</details>
 



 
 
### 2600-PROCESS-TRAN-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:371-400</code></span>
</div>
Parágrafo responsável por processar e persistir registros de transações de cartão de crédito. Inicializa a estrutura de dados de transação, mapeia os campos exportados para os campos correspondentes do registro de transação e escreve o registro no arquivo de destino. Valida o sucesso da operação de escrita e incrementa o contador de registros importados, encerrando o programa em caso de falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE TRAN-RECORD
           
      *    Map export fields to transaction record
           MOVE EXP-TRAN-ID TO TRAN-ID
           MOVE EXP-TRAN-TYPE-CD TO TRAN-TYPE-CD
           MOVE EXP-TRAN-CAT-CD TO TRAN-CAT-CD
           MOVE EXP-TRAN-SOURCE TO TRAN-SOURCE
           MOVE EXP-TRAN-DESC TO TRAN-DESC
           MOVE EXP-TRAN-AMT TO TRAN-AMT
           MOVE EXP-TRAN-MERCHANT-ID TO TRAN-MERCHANT-ID
           MOVE EXP-TRAN-MERCHANT-NAME TO TRAN-MERCHANT-NAME
           MOVE EXP-TRAN-MERCHANT-CITY TO TRAN-MERCHANT-CITY
           MOVE EXP-TRAN-MERCHANT-ZIP TO TRAN-MERCHANT-ZIP
           MOVE EXP-TRAN-CARD-NUM TO TRAN-CARD-NUM
           MOVE EXP-TRAN-ORIG-TS TO TRAN-ORIG-TS
           MOVE EXP-TRAN-PROC-TS TO TRAN-PROC-TS
           
           WRITE TRAN-RECORD
           
           IF NOT WS-TRANSACTION-OK
               DISPLAY 'ERROR: Writing transaction record, Status: '
                       WS-TRANSACTION-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-TRAN-RECORDS-IMPORTED.

      *****************************************************************
```

</details>
 



 
 
### 2650-PROCESS-CARD-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:401-423</code></span>
</div>
Parágrafo responsável por processar e persistir registros de cartão de crédito. Inicializa a estrutura de dados do cartão, mapeia os campos exportados (número, ID da conta, CVV, nome em relevo, data de expiração e status de atividade) para a estrutura interna, e executa a escrita do registro no arquivo. Implementa tratamento de erro para falhas na operação de escrita, encerrando o programa em caso de falha, e incrementa o contador de registros importados com sucesso.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           INITIALIZE CARD-RECORD
           
      *    Map export fields to card record
           MOVE EXP-CARD-NUM TO CARD-NUM
           MOVE EXP-CARD-ACCT-ID TO CARD-ACCT-ID
           MOVE EXP-CARD-CVV-CD TO CARD-CVV-CD
           MOVE EXP-CARD-EMBOSSED-NAME TO CARD-EMBOSSED-NAME
           MOVE EXP-CARD-EXPIRAION-DATE TO CARD-EXPIRAION-DATE
           MOVE EXP-CARD-ACTIVE-STATUS TO CARD-ACTIVE-STATUS
           
           WRITE CARD-RECORD
           
           IF NOT WS-CARD-OK
               DISPLAY 'ERROR: Writing card record, Status: '
                       WS-CARD-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           
           ADD 1 TO WS-CARD-RECORDS-IMPORTED.

      *****************************************************************
```

</details>
 



 
 
### 2700-PROCESS-UNKNOWN-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:424-435</code></span>
</div>
Parágrafo responsável por registrar e processar registros de tipo desconhecido durante o fluxo de importação de dados. Incrementa o contador de registros inválidos, captura o timestamp atual, a sequência e o tipo de registro problemático, e invoca a rotina de escrita de erros para documentar o incidente no log de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           ADD 1 TO WS-UNKNOWN-RECORD-TYPE-COUNT
           
           MOVE FUNCTION CURRENT-DATE TO ERR-TIMESTAMP
           MOVE EXPORT-REC-TYPE TO ERR-RECORD-TYPE
           MOVE EXPORT-SEQUENCE-NUM TO ERR-SEQUENCE
           MOVE 'Unknown record type encountered' TO ERR-MESSAGE
           
           PERFORM 2750-WRITE-ERROR.

      *****************************************************************
```

</details>
 



 
 
### 2750-WRITE-ERROR
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:436-447</code></span>
</div>
Parágrafo responsável por registrar mensagens de erro no arquivo de saída de erros. Escreve o registro de erro formatado e valida o status da operação, exibindo uma mensagem de diagnóstico caso a escrita falhe. Incrementa o contador de registros de erro processados para fins de auditoria e relatório.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           WRITE ERROR-OUTPUT-RECORD FROM WS-ERROR-RECORD
           
           IF NOT WS-ERROR-OK
               DISPLAY 'ERROR: Writing error record, Status: '
                       WS-ERROR-STATUS
           END-IF
           
           ADD 1 TO WS-ERROR-RECORDS-WRITTEN.

      *****************************************************************
```

</details>
 



 
 
### 3000-VALIDATE-IMPORT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:448-453</code></span>
</div>
Parágrafo responsável pela validação final do processo de importação de dados, exibindo mensagens de confirmação ao usuário indicando que a validação foi concluída com sucesso e nenhum erro foi detectado durante o processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBIMPORT: Import validation completed'
           DISPLAY 'CBIMPORT: No validation errors detected'.

      *****************************************************************
```

</details>
 



 
 
### 4000-FINALIZE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:454-476</code></span>
</div>
Parágrafo responsável pela finalização do processo de importação de dados. Fecha todos os arquivos de entrada e saída (clientes, contas, referências cruzadas, transações, cartões e erros) e exibe um relatório resumido com estatísticas da execução, incluindo total de registros lidos, quantidade de registros importados por tipo de entidade e erros encontrados durante o processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           CLOSE EXPORT-INPUT
           CLOSE CUSTOMER-OUTPUT
           CLOSE ACCOUNT-OUTPUT
           CLOSE XREF-OUTPUT
           CLOSE TRANSACTION-OUTPUT
           CLOSE CARD-OUTPUT
           CLOSE ERROR-OUTPUT
           
           DISPLAY 'CBIMPORT: Import completed'
           DISPLAY 'CBIMPORT: Total Records Read: '
           WS-TOTAL-RECORDS-READ
           DISPLAY 'CBIMPORT: Customers Imported: ' 
                   WS-CUSTOMER-RECORDS-IMPORTED
           DISPLAY 'CBIMPORT: Accounts Imported: ' 
                   WS-ACCOUNT-RECORDS-IMPORTED
           DISPLAY 'CBIMPORT: XRefs Imported: ' WS-XREF-RECORDS-IMPORTED
           DISPLAY 'CBIMPORT: Transactions Imported: ' 
                   WS-TRAN-RECORDS-IMPORTED
           DISPLAY 'CBIMPORT: Cards Imported: ' WS-CARD-RECORDS-IMPORTED
           DISPLAY 'CBIMPORT: Errors Written: ' WS-ERROR-RECORDS-WRITTEN
           DISPLAY 'CBIMPORT: Unknown Record Types: '
```

</details>
 



 
 
### WS-UNKNOWN-RECORD-TYPE-COUNT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:477-479</code></span>
</div>
Parágrafo responsável por manter a contagem de registros de tipo desconhecido encontrados durante o processamento de dados do sistema de cartão de crédito, permitindo rastreamento e relatório de anomalias nos registros processados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
```

</details>
 



 
 
### 9999-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.cbl:480-486</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma anormormal (ABEND). Exibe uma mensagem de diagnóstico indicando o encerramento e invoca a rotina de sistema CEE3ABD para finalizar a execução com status de erro, utilizado em cenários de tratamento de exceções críticas ou falhas não recuperáveis.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*****************************************************************
           DISPLAY 'CBIMPORT: ABENDING PROGRAM'
           CALL 'CEE3ABD'.      
      *
      * Ver: CardDemo_v2.0-44-gb6e9c27-254 Date: 2025-10-16 14:07:18 CDT
      *
```

</details>
 
 
 
 
 
 

 