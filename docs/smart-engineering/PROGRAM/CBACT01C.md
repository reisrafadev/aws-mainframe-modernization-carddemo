# CBACT01C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:1-430</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que processa registros de contas de cartão de crédito de um arquivo VSAM indexado, transformando e distribuindo os dados em múltiplos arquivos de saída. O programa lê sequencialmente cada registro de conta, extrai informações como ID, saldo, limite de crédito e datas, formata as datas através de uma rotina assembler externa (COBDATFT), e escreve os dados processados em três arquivos distintos: um arquivo de contas formatado, um arquivo com estrutura de array contendo múltiplas ocorrências de saldos e débitos, e um arquivo de registros de comprimento variável (VBRC) com informações resumidas. Inclui tratamento robusto de erros de I/O com validação de status de arquivo e encerramento controlado em caso de falhas.


 



## Diagrama
```mermaid
sequenceDiagram
    participant Program as "CBACT01C"
    participant AcctFile as "ACCTFILE-FILE"
    participant OutFile as "OUT-FILE"
    participant ArryFile as "ARRY-FILE"
    participant VbrcFile as "VBRC-FILE"
    participant CobDatFt as "COBDATFT"

    Program->>Program: DISPLAY START OF EXECUTION
    Program->>AcctFile: OPEN INPUT
    Program->>OutFile: OPEN OUTPUT
    Program->>ArryFile: OPEN OUTPUT
    Program->>VbrcFile: OPEN OUTPUT

    loop UNTIL END-OF-FILE = Y
        Program->>AcctFile: READ ACCTFILE-FILE
        alt Status = 00
            Program->>Program: DISPLAY ACCOUNT-RECORD
            Program->>Program: POPUL-ACCT-RECORD
            Program->>CobDatFt: CALL COBDATFT
            CobDatFt-->>Program: Return formatted date
            Program->>OutFile: WRITE OUT-ACCT-REC
            Program->>Program: POPUL-ARRAY-RECORD
            Program->>ArryFile: WRITE ARR-ARRAY-REC
            Program->>Program: POPUL-VBRC-RECORD
            Program->>VbrcFile: WRITE VBR-REC (VB1)
            Program->>VbrcFile: WRITE VBR-REC (VB2)
        else Status = 10
            Program->>Program: Set END-OF-FILE = Y
        else Other Status
            Program->>Program: DISPLAY ERROR READING ACCOUNT FILE
            Program->>Program: ABEND-PROGRAM
        end
    end

    Program->>AcctFile: CLOSE ACCTFILE-FILE
    Program->>Program: DISPLAY END OF EXECUTION
    Program->>Program: GOBACK
```



## Referências
<div class="badges">

  <a href="/COPYBOOK/CODATECN" class="badge">CODATECN</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:26-48</code></span>
</div>
A seção de controle de arquivos que define as associações entre os arquivos lógicos utilizados pela aplicação e seus respectivos dispositivos físicos. Configura quatro arquivos: ACCTFILE como um arquivo indexado de acesso sequencial contendo dados de contas (com chave primária FD-ACCT-ID), OUT-FILE para saída sequencial de relatórios, ARRY-FILE para processamento de dados em array e VBRC-FILE para dados de validação, cada um com seu respectivo status de operação para tratamento de erros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT ACCTFILE-FILE ASSIGN TO ACCTFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS SEQUENTIAL
                  RECORD KEY   IS FD-ACCT-ID
                  FILE STATUS  IS ACCTFILE-STATUS.
      *
           SELECT OUT-FILE ASSIGN TO OUTFILE
                  ORGANIZATION IS SEQUENTIAL
                  ACCESS MODE IS SEQUENTIAL
                  FILE STATUS IS OUTFILE-STATUS.
      *
           SELECT ARRY-FILE ASSIGN TO ARRYFILE
                  ORGANIZATION IS SEQUENTIAL
                  ACCESS MODE IS SEQUENTIAL
                  FILE STATUS IS ARRYFILE-STATUS.
      *
           SELECT VBRC-FILE ASSIGN TO VBRCFILE
                  ORGANIZATION IS SEQUENTIAL
                  ACCESS MODE IS SEQUENTIAL
                  FILE STATUS IS VBRCFILE-STATUS.
      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:50-84</code></span>
</div>
A seção de definição de arquivos que declara as estruturas de dados para três arquivos utilizados no processamento de contas de cartão de crédito. Define o arquivo de entrada ACCTFILE-FILE contendo identificador de conta e dados brutos, o arquivo de saída OUT-FILE com informações detalhadas da conta incluindo saldo, limites de crédito e datas, e o arquivo ARRY-FILE com estrutura de array para armazenar múltiplos ciclos de débito e crédito por conta. Inclui também um arquivo de registro variável VBRC-FILE para processamento de dados com tamanho dinâmico.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.
       FD  ACCTFILE-FILE.
       01  FD-ACCTFILE-REC.
           05 FD-ACCT-ID                        PIC 9(11).
           05 FD-ACCT-DATA                      PIC X(289).
       FD OUT-FILE.
       01 OUT-ACCT-REC.
          05  OUT-ACCT-ID                PIC 9(11).
          05  OUT-ACCT-ACTIVE-STATUS     PIC X(01).
          05  OUT-ACCT-CURR-BAL          PIC S9(10)V99.
          05  OUT-ACCT-CREDIT-LIMIT      PIC S9(10)V99.
          05  OUT-ACCT-CASH-CREDIT-LIMIT PIC S9(10)V99.
          05  OUT-ACCT-OPEN-DATE         PIC X(10).
          05  OUT-ACCT-EXPIRAION-DATE    PIC X(10).
          05  OUT-ACCT-REISSUE-DATE      PIC X(10).
          05  OUT-ACCT-CURR-CYC-CREDIT   PIC S9(10)V99.
          05  OUT-ACCT-CURR-CYC-DEBIT    PIC S9(10)V99
                                         USAGE IS COMP-3.
          05  OUT-ACCT-GROUP-ID          PIC X(10).
      *
       FD ARRY-FILE.
       01 ARR-ARRAY-REC.
          05  ARR-ACCT-ID                PIC 9(11).
          05  ARR-ACCT-BAL OCCURS 5  TIMES.
            10  ARR-ACCT-CURR-BAL        PIC S9(10)V99.
            10  ARR-ACCT-CURR-CYC-DEBIT  PIC S9(10)V99
                                         USAGE IS COMP-3.
          05  ARR-FILLER                 PIC X(04).
      *
       FD VBRC-FILE
                  RECORDING MODE IS V
                  RECORD IS VARYING IN SIZE
                  FROM 10 TO 80 DEPENDING
                  ON WS-RECD-LEN.
       01 VBR-REC                        PIC X(80).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:84-138</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados necessárias para o processamento de contas de cartão de crédito. Inclui status de arquivo para múltiplos datasets (ACCTFILE, OUTFILE, ARRYFILE, VBRCFILE), variáveis de controle de I/O, flags de fim de arquivo e registros de dados estruturados para armazenar informações de conta (ID, status ativo, saldo atual, limite de crédito e data de reemissão). Também incorpora copybooks externos (CVACT01Y e CODATECN) que contêm definições de dados compartilhadas entre programas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.

      ****0************************************************************
       COPY CVACT01Y.
       COPY CODATECN.
       01  ACCTFILE-STATUS.
           05  ACCTFILE-STAT1      PIC X.
           05  ACCTFILE-STAT2      PIC X.
       01  OUTFILE-STATUS.
           05  OUTFILE-STAT1       PIC X.
           05  OUTFILE-STAT2       PIC X.
       01  ARRYFILE-STATUS.
           05  ARRYFILE-STAT1      PIC X.
           05  ARRYFILE-STAT2      PIC X.
       01  VBRCFILE-STATUS.
           05  VBRCFILE-STAT1      PIC X.
           05  VBRCFILE-STAT2      PIC X.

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
       01  WS-RECD-LEN             PIC  9(04).
       01 VBRC-REC1.
          05  VB1-ACCT-ID                PIC 9(11).
          05  VB1-ACCT-ACTIVE-STATUS     PIC X(01).
       01 VBRC-REC2.
          05  VB2-ACCT-ID                PIC 9(11).
          05  VB2-ACCT-CURR-BAL          PIC S9(10)V99.
          05  VB2-ACCT-CREDIT-LIMIT      PIC S9(10)V99.
          05  VB2-ACCT-REISSUE-YYYY      PIC X(04).
       01 WS-ACCT-REISSUE-DATE.
          05  WS-ACCT-REISSUE-YYYY       PIC X(04).
          05  WS-FILLER-1                PIC X(01).
          05  WS-ACCT-REISSUE-MM         PIC X(02).
          05  WS-FILLER-2                PIC X(01).
          05  WS-ACCT-REISSUE-DD         PIC X(02).
       01 WS-REISSUE-DATE REDEFINES WS-ACCT-REISSUE-DATE  PIC X(10).

      *****************************************************************
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 1000-ACCTFILE-GET-NEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:165-199</code></span>
</div>
Lê o próximo registro do arquivo de contas e processa os dados através de uma sequência de operações: exibe o registro lido, popula e escreve registros nas estruturas de dados de conta, array e variable block records (VB1 e VB2). Em caso de sucesso, define o resultado da aplicação como zero; se atingir o fim do arquivo, marca o indicador de EOF; caso contrário, exibe mensagem de erro e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ ACCTFILE-FILE INTO ACCOUNT-RECORD.
           IF  ACCTFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
               INITIALIZE ARR-ARRAY-REC
               PERFORM 1100-DISPLAY-ACCT-RECORD
               PERFORM 1300-POPUL-ACCT-RECORD
               PERFORM 1350-WRITE-ACCT-RECORD
               PERFORM 1400-POPUL-ARRAY-RECORD
               PERFORM 1450-WRITE-ARRY-RECORD
               INITIALIZE VBRC-REC1
               PERFORM 1500-POPUL-VBRC-RECORD
               PERFORM 1550-WRITE-VB1-RECORD
               PERFORM 1575-WRITE-VB2-RECORD
           ELSE
               IF  ACCTFILE-STATUS = '10'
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
                   DISPLAY 'ERROR READING ACCOUNT FILE'
                   MOVE ACCTFILE-STATUS TO IO-STATUS
                   PERFORM 9910-DISPLAY-IO-STATUS
                   PERFORM 9999-ABEND-PROGRAM
               END-IF
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1100-DISPLAY-ACCT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:200-214</code></span>
</div>
Exibe os detalhes completos de um registro de conta de cartão de crédito, apresentando informações como identificador da conta, status de ativação, saldos, limites de crédito, datas importantes e movimentações do ciclo atual. Este parágrafo é utilizado para visualização de dados de conta durante operações de consulta e gerenciamento no sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY 'ACCT-ID                 :'   ACCT-ID
           DISPLAY 'ACCT-ACTIVE-STATUS      :'   ACCT-ACTIVE-STATUS
           DISPLAY 'ACCT-CURR-BAL           :'   ACCT-CURR-BAL
           DISPLAY 'ACCT-CREDIT-LIMIT       :'   ACCT-CREDIT-LIMIT
           DISPLAY 'ACCT-CASH-CREDIT-LIMIT  :'   ACCT-CASH-CREDIT-LIMIT
           DISPLAY 'ACCT-OPEN-DATE          :'   ACCT-OPEN-DATE
           DISPLAY 'ACCT-EXPIRAION-DATE     :'   ACCT-EXPIRAION-DATE
           DISPLAY 'ACCT-REISSUE-DATE       :'   ACCT-REISSUE-DATE
           DISPLAY 'ACCT-CURR-CYC-CREDIT    :'   ACCT-CURR-CYC-CREDIT
           DISPLAY 'ACCT-CURR-CYC-DEBIT     :'   ACCT-CURR-CYC-DEBIT
           DISPLAY 'ACCT-GROUP-ID           :'   ACCT-GROUP-ID
           DISPLAY '-------------------------------------------------'
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1300-POPUL-ACCT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:215-223</code></span>
</div>
Popula os campos de saída com as informações da conta de crédito, transferindo dados como identificador da conta, status de atividade, saldo atual, limites de crédito e datas relevantes (abertura, expiração e reemissão) do registro interno para a estrutura de saída destinada ao processamento ou apresentação posterior.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE   ACCT-ID                 TO   OUT-ACCT-ID.
           MOVE   ACCT-ACTIVE-STATUS      TO   OUT-ACCT-ACTIVE-STATUS.
           MOVE   ACCT-CURR-BAL           TO   OUT-ACCT-CURR-BAL.
           MOVE   ACCT-CREDIT-LIMIT       TO   OUT-ACCT-CREDIT-LIMIT.
           MOVE   ACCT-CASH-CREDIT-LIMIT  TO OUT-ACCT-CASH-CREDIT-LIMIT.
           MOVE   ACCT-OPEN-DATE          TO   OUT-ACCT-OPEN-DATE.
           MOVE   ACCT-EXPIRAION-DATE     TO   OUT-ACCT-EXPIRAION-DATE.
           MOVE   ACCT-REISSUE-DATE       TO   CODATECN-INP-DATE
```

</details>
 



 
 
### WS-REISSUE-DATE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:224-241</code></span>
</div>
Processa a data de reemissão da conta de cartão de crédito, formatando-a através de um programa Assembler externo (COBDATFT) e populando os campos de saída com informações da conta, incluindo crédito do ciclo atual, débito do ciclo atual (com valor padrão de 2525.00 se zero) e ID do grupo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE   '2'                     TO   CODATECN-TYPE.
           MOVE   '2'                     TO   CODATECN-OUTTYPE.

      *---------------------------------------------------------------*
      *CALL ASSEMBLER PROGRAM FOR DATE FORMATTING                     *
      *---------------------------------------------------------------*
           CALL 'COBDATFT'       USING CODATECN-REC.

           MOVE   CODATECN-0UT-DATE       TO   OUT-ACCT-REISSUE-DATE.

           MOVE   ACCT-CURR-CYC-CREDIT    TO   OUT-ACCT-CURR-CYC-CREDIT.
           IF  ACCT-CURR-CYC-DEBIT EQUAL TO ZERO
               MOVE 2525.00         TO   OUT-ACCT-CURR-CYC-DEBIT
           END-IF.
           MOVE   ACCT-GROUP-ID           TO   OUT-ACCT-GROUP-ID.
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1350-WRITE-ACCT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:242-252</code></span>
</div>
Realiza a escrita de um registro de conta no arquivo de saída, validando o status da operação. Caso a escrita falhe (status diferente de '00' ou '10'), exibe a mensagem de erro, registra o status de I/O e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WRITE OUT-ACCT-REC.

           IF OUTFILE-STATUS NOT = '00' AND OUTFILE-STATUS NOT = '10'
              DISPLAY 'ACCOUNT FILE WRITE STATUS IS:'  OUTFILE-STATUS
              MOVE OUTFILE-STATUS  TO IO-STATUS
              PERFORM 9910-DISPLAY-IO-STATUS
              PERFORM 9999-ABEND-PROGRAM
           END-IF.
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1400-POPUL-ARRAY-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:253-262</code></span>
</div>
Popula um array com dados de transações de cartão de crédito para múltiplos ciclos de faturamento, atribuindo o ID da conta e simulando saldos e débitos do ciclo atual em três posições distintas do array para fins de teste e demonstração do sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE   ACCT-ID         TO   ARR-ACCT-ID.
           MOVE   ACCT-CURR-BAL   TO   ARR-ACCT-CURR-BAL(1).
           MOVE   1005.00         TO   ARR-ACCT-CURR-CYC-DEBIT(1).
           MOVE   ACCT-CURR-BAL   TO   ARR-ACCT-CURR-BAL(2).
           MOVE   1525.00         TO   ARR-ACCT-CURR-CYC-DEBIT(2).
           MOVE   -1025.00        TO   ARR-ACCT-CURR-BAL(3).
           MOVE   -2500.00        TO   ARR-ACCT-CURR-CYC-DEBIT(3).
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1450-WRITE-ARRY-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:263-275</code></span>
</div>
Realiza a escrita de um registro de array no arquivo de contas, validando o status da operação. Caso a escrita não seja bem-sucedida (status diferente de '00' ou '10'), exibe a mensagem de erro, registra o status de I/O e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WRITE ARR-ARRAY-REC.

           IF ARRYFILE-STATUS NOT = '00'
                        AND ARRYFILE-STATUS NOT = '10'
              DISPLAY 'ACCOUNT FILE WRITE STATUS IS:'
                                        ARRYFILE-STATUS
              MOVE ARRYFILE-STATUS TO IO-STATUS
              PERFORM 9910-DISPLAY-IO-STATUS
              PERFORM 9999-ABEND-PROGRAM
           END-IF.
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1500-POPUL-VBRC-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:276-277</code></span>
</div>
Parágrafo responsável por popular o campo de identificação da conta (VB1-ACCT-ID) no registro de controle de validação de cartão de crédito, transferindo o valor do identificador de conta (ACCT-ID) para a estrutura de dados de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE   ACCT-ID            TO VB1-ACCT-ID
```

</details>
 



 
 
### VB2-ACCT-ID
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:278-286</code></span>
</div>
Parágrafo responsável por transferir dados da conta de crédito para as variáveis de visualização (VB2), incluindo status ativo, saldo atual, limite de crédito e ano de reemissão. Após as transferências, exibe os registros de controle (VBRC-REC1 e VBRC-REC2) para fins de auditoria ou depuração antes de encerrar o parágrafo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE   ACCT-ACTIVE-STATUS TO VB1-ACCT-ACTIVE-STATUS.
           MOVE   ACCT-CURR-BAL           TO  VB2-ACCT-CURR-BAL.
           MOVE   ACCT-CREDIT-LIMIT       TO  VB2-ACCT-CREDIT-LIMIT.
           MOVE   WS-ACCT-REISSUE-YYYY    TO  VB2-ACCT-REISSUE-YYYY.
           DISPLAY 'VBRC-REC1:' VBRC-REC1.
           DISPLAY 'VBRC-REC2:' VBRC-REC2.
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1550-WRITE-VB1-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:287-301</code></span>
</div>
Escreve um registro de conta no arquivo de dados de cartão de crédito (VBR-REC), movendo os dados do registro de entrada (VBRC-REC1) com comprimento fixo de 12 bytes. Valida o status da operação de escrita, exibindo mensagens de erro e encerrando o programa caso o status não seja '00' (sucesso) ou '10' (fim de arquivo).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 12 TO WS-RECD-LEN.
           MOVE VBRC-REC1 TO VBR-REC(1:WS-RECD-LEN).
           WRITE VBR-REC.

           IF VBRCFILE-STATUS NOT = '00'
                        AND VBRCFILE-STATUS NOT = '10'
              DISPLAY 'ACCOUNT FILE WRITE STATUS IS:'
                                        VBRCFILE-STATUS
              MOVE VBRCFILE-STATUS TO IO-STATUS
              PERFORM 9910-DISPLAY-IO-STATUS
              PERFORM 9999-ABEND-PROGRAM
           END-IF.
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1575-WRITE-VB2-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:302-316</code></span>
</div>
Escreve um registro de conta no arquivo de dados VB (Variable Block), movendo o conteúdo do registro VBRC-REC2 para o buffer de saída com comprimento fixo de 39 bytes. Valida o status da operação de escrita e, em caso de erro (status diferente de '00' ou '10'), exibe a mensagem de erro, registra o status de I/O e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 39 TO WS-RECD-LEN.
           MOVE VBRC-REC2 TO VBR-REC(1:WS-RECD-LEN).
           WRITE VBR-REC.

           IF VBRCFILE-STATUS NOT = '00'
                        AND VBRCFILE-STATUS NOT = '10'
              DISPLAY 'ACCOUNT FILE WRITE STATUS IS:'
                                        VBRCFILE-STATUS
              MOVE VBRCFILE-STATUS TO IO-STATUS
              PERFORM 9910-DISPLAY-IO-STATUS
              PERFORM 9999-ABEND-PROGRAM
           END-IF.
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0000-ACCTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:317-333</code></span>
</div>
Parágrafo responsável por abrir o arquivo de contas (ACCTFILE) em modo de leitura, validando o status da operação e tratando erros. Define o código de resultado da aplicação (APPL-RESULT) como 0 em caso de sucesso ou 12 em caso de falha, exibindo mensagens de erro e encerrando o programa anormalmente se a abertura falhar.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.
           OPEN INPUT ACCTFILE-FILE
           IF  ACCTFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING ACCTFILE'
               MOVE ACCTFILE-STATUS TO IO-STATUS
               PERFORM 9910-DISPLAY-IO-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           EXIT.
```

</details>
 



 
 
### 2000-OUTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:334-351</code></span>
</div>
Abre o arquivo de saída (OUT-FILE) para escrita e valida o status da operação. Se a abertura for bem-sucedida (status '00'), define o código de resultado da aplicação como 0; caso contrário, atribui o código 12 e executa tratamento de erro que exibe a mensagem de status e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.
           OPEN OUTPUT OUT-FILE
           IF   OUTFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING OUTFILE'  OUTFILE-STATUS
               MOVE  OUTFILE-STATUS TO IO-STATUS
               PERFORM 9910-DISPLAY-IO-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 3000-ARRFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:352-369</code></span>
</div>
Abre o arquivo ARRY-FILE em modo de saída, validando o status da operação e tratando erros. Se a abertura for bem-sucedida (status '00'), define o resultado da aplicação como sucesso; caso contrário, registra o erro, exibe a mensagem de status de I/O e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.
           OPEN OUTPUT ARRY-FILE
           IF   ARRYFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING ARRAYFILE'  ARRYFILE-STATUS
               MOVE  ARRYFILE-STATUS TO IO-STATUS
               PERFORM 9910-DISPLAY-IO-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 4000-VBRFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:370-387</code></span>
</div>
Abre o arquivo de saída VBRC (Variable Block Record) para gravação, validando o status da operação. Se a abertura for bem-sucedida, define o código de resultado como 0; caso contrário, registra o erro, exibe a mensagem de status de I/O e encerra o programa. Este parágrafo é essencial para inicializar o arquivo de dados de cartão de crédito antes do processamento de transações.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.
           OPEN OUTPUT VBRC-FILE
           IF   VBRCFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING VBRC FILE'  VBRCFILE-STATUS
               MOVE  VBRCFILE-STATUS TO IO-STATUS
               PERFORM 9910-DISPLAY-IO-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9000-ACCTFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:388-405</code></span>
</div>
Parágrafo responsável pelo encerramento seguro do arquivo de contas (ACCTFILE-FILE), validando o status de fechamento e tratando erros. Caso o arquivo seja fechado com sucesso (status '00'), o resultado da aplicação é zerado; caso contrário, um código de erro é atribuído. Se ocorrer falha no fechamento, a rotina exibe mensagem de erro, registra o status de I/O e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.
           CLOSE ACCTFILE-FILE
           IF  ACCTFILE-STATUS = '00'
               SUBTRACT APPL-RESULT FROM APPL-RESULT
           ELSE
               ADD 12 TO ZERO GIVING APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING ACCOUNT FILE'
               MOVE ACCTFILE-STATUS TO IO-STATUS
               PERFORM 9910-DISPLAY-IO-STATUS
               PERFORM 9999-ABEND-PROGRAM
           END-IF
           EXIT.
```

</details>
 



 
 
### 9999-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:406-412</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma controlada através de uma chamada à rotina de abend do COBOL (CEE3ABD). Exibe uma mensagem de notificação, configura o código de abend como 999 e o tempo de espera como zero antes de invocar a rotina de encerramento anormal, permitindo que o programa termine com um código de erro específico para fins de diagnóstico e tratamento de exceções.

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
  <span class="badge"><strong>Fonte</strong>: <code>CBACT01C.cbl:413-430</code></span>
</div>
Processa e exibe o status de operações de arquivo (FILE STATUS) em formato padronizado. O parágrafo valida se o status é numérico e, em caso de erro (primeiro dígito '9'), reconstrói o código de status de dois bytes para apresentação; caso contrário, formata o status existente com zeros à esquerda. O resultado é exibido em um formato consistente de quatro dígitos para fins de diagnóstico e auditoria de operações de I/O.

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
      * Ver: CardDemo_v2.0-25-gdb72e6b-235 Date: 2025-04-29 11:01:27 CDT
      *
```

</details>
 
 
 
 
 
 

 