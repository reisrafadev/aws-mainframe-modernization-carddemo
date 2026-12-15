# CBCUS01C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBCUS01C.cbl:1-178</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que realiza leitura sequencial de um arquivo VSAM indexado de clientes (CUSTFILE) e exibe os registros de dados do cliente. O programa abre o arquivo, processa cada registro até o final do arquivo, exibindo as informações de cada cliente, e encerra com tratamento de erros para operações de I/O, incluindo validação de status de arquivo e encerramento anormal em caso de falhas.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CVCUS01Y" class="badge">CVCUS01Y</a>

  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBCUS01C.cbl:26-33</code></span>
</div>
Seção de configuração de entrada e saída que define o arquivo de clientes (CUSTFILE) como um arquivo indexado com acesso sequencial, utilizando o ID do cliente como chave primária e capturando o status da operação em uma variável de controle para tratamento de erros durante as operações de leitura e escrita.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT CUSTFILE-FILE ASSIGN TO   CUSTFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS SEQUENTIAL
                  RECORD KEY   IS FD-CUST-ID
                  FILE STATUS  IS CUSTFILE-STATUS.
      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBCUS01C.cbl:35-39</code></span>
</div>
A seção que define a estrutura de arquivo para o arquivo de clientes (CUSTFILE-FILE), contendo registros com identificador único do cliente (9 dígitos) e dados associados do cliente (491 caracteres). Esta seção estabelece o layout físico dos registros que serão lidos e processados durante as operações de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.
       FD  CUSTFILE-FILE.
       01  FD-CUSTFILE-REC.
           05 FD-CUST-ID                        PIC 9(09).
           05 FD-CUST-DATA                      PIC X(491).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBCUS01C.cbl:39-68</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados utilizadas durante a execução do programa para gerenciar operações de arquivo e controle de fluxo. Inclui variáveis para status de I/O de arquivo de clientes, códigos de resultado de aplicação, indicadores de fim de arquivo e variáveis de controle de timing e tratamento de erros necessárias para o processamento de transações de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       WORKING-STORAGE SECTION.

      *****************************************************************
       COPY CVCUS01Y.
       01  CUSTFILE-STATUS.
           05  CUSTFILE-STAT1      PIC X.
           05  CUSTFILE-STAT2      PIC X.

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

      *****************************************************************
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 1000-CUSTFILE-GET-NEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBCUS01C.cbl:92-117</code></span>
</div>
Realiza a leitura sequencial do arquivo de clientes (CUSTFILE-FILE) e processa o resultado da operação. Define códigos de resultado específicos baseado no status da leitura: sucesso (0), fim de arquivo (16) ou erro (12). Em caso de erro, exibe a mensagem de status I/O e encerra o programa; quando fim de arquivo é atingido, sinaliza através da variável END-OF-FILE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ CUSTFILE-FILE INTO CUSTOMER-RECORD.
           IF  CUSTFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
               DISPLAY CUSTOMER-RECORD 
           ELSE
               IF  CUSTFILE-STATUS = '10'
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
                   DISPLAY 'ERROR READING CUSTOMER FILE'
                   MOVE CUSTFILE-STATUS TO IO-STATUS
                   PERFORM Z-DISPLAY-IO-STATUS
                   PERFORM Z-ABEND-PROGRAM
               END-IF
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0000-CUSTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBCUS01C.cbl:118-135</code></span>
</div>
Realiza a abertura do arquivo CUSTFILE em modo de leitura, validando o status da operação e tratando erros. Caso a abertura seja bem-sucedida, define o código de resultado para zero; caso contrário, registra o código de erro e executa rotinas de exibição de status e encerramento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.
           OPEN INPUT CUSTFILE-FILE
           IF  CUSTFILE-STATUS = '00'
               MOVE 0 TO APPL-RESULT
           ELSE
               MOVE 12 TO APPL-RESULT
           END-IF
           IF  APPL-AOK
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING CUSTFILE'
               MOVE CUSTFILE-STATUS TO IO-STATUS
               PERFORM Z-DISPLAY-IO-STATUS
               PERFORM Z-ABEND-PROGRAM
           END-IF
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9000-CUSTFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBCUS01C.cbl:136-153</code></span>
</div>
Parágrafo responsável pelo encerramento seguro do arquivo de clientes (CUSTFILE-FILE), verificando o status de fechamento e tratando erros. Caso o arquivo seja fechado com sucesso (status '00'), o resultado da aplicação é zerado; caso contrário, um código de erro é atribuído. Se ocorrer falha no fechamento, a rotina exibe mensagem de erro, registra o status de I/O e ativa o procedimento de encerramento anormal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.
           CLOSE CUSTFILE-FILE
           IF  CUSTFILE-STATUS = '00'
               SUBTRACT APPL-RESULT FROM APPL-RESULT
           ELSE
               ADD 12 TO ZERO GIVING APPL-RESULT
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
```

</details>
 



 
 
### Z-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBCUS01C.cbl:154-160</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma controlada através de um abend (abnormal end). Executa uma chamada à rotina do sistema operacional CEE3ABD, passando um código de erro (999) e parâmetro de timing, simulando uma condição de falha para fins de teste e validação de tratamento de erros na aplicação de cartão de crédito.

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
  <span class="badge"><strong>Fonte</strong>: <code>CBCUS01C.cbl:161-178</code></span>
</div>
Parágrafo responsável por processar e exibir o status de operações de arquivo (FILE STATUS). Valida se o status é numérico e, em caso de erro (código iniciado com '9'), converte o segundo byte do status em formato binário de dois bytes para exibição detalhada. Caso contrário, formata o status padrão extraindo os dois últimos dígitos. A mensagem de status é então exibida no console para fins de diagnóstico e rastreamento de operações de I/O.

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
 
 
 
 
 
 

 