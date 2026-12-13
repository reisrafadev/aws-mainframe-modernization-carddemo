# COBTUPDT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:1-237</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa de atualização de tipos de transação que processa registros sequenciais de um arquivo de entrada e executa operações de inserção, atualização ou exclusão na tabela TRANSACTION_TYPE do banco de dados. O programa lê cada registro, valida o tipo de operação (A para adicionar, U para atualizar, D para deletar) e executa o comando SQL correspondente, tratando erros de acesso ao banco de dados e retornando mensagens de status para cada operação realizada.


 




 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:26-28</code></span>
</div>
Seção de configuração do programa COBOL que define os parâmetros e características do ambiente de execução, incluindo especificações de arquivos, dispositivos de entrada/saída e outras configurações necessárias para o funcionamento da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       CONFIGURATION SECTION.                                           00270032
                                                                        00280032
```

</details>
 
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:28-35</code></span>
</div>
Seção que define a configuração de entrada e saída do programa, especificando o arquivo sequencial de registros de transações (TR-RECORD) associado ao dispositivo lógico INPFILE. Utiliza acesso sequencial para leitura dos dados e captura o status da operação de arquivo na variável WS-INF-STATUS para tratamento de erros e validações durante o processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       INPUT-OUTPUT SECTION.                                            00290032
       FILE-CONTROL.                                                    00300032
           SELECT TR-RECORD ASSIGN TO INPFILE                           00310032
                  ORGANIZATION IS SEQUENTIAL                            00311032
                  ACCESS MODE IS SEQUENTIAL                             00312032
                  FILE STATUS IS WS-INF-STATUS.                         00313032
                                                                        00314032
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:37-47</code></span>
</div>
A seção de definição de arquivos que declara a estrutura de registro de entrada (TR-RECORD) utilizada para processar transações do sistema de cartão de crédito. Define as variáveis de entrada necessárias para capturar o tipo de transação, número da transação e descrição, servindo como interface de dados entre o arquivo de entrada e o programa de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       FILE SECTION.                                                    00317032
       FD TR-RECORD RECORDING MODE F.                                   00318032
       01 WS-INPUT-VARS.                                                00319032
          05 INPUT-TYPE                            PIC X(1)             00320032
                                                   VALUE SPACES.        00330032
          05 INPUT-TR-NUMBER                       PIC X(2)             00340032
                                                   VALUE SPACES.        00350032
          05 INPUT-TR-DESC                         PIC X(50)            00360032
                                                   VALUE SPACES.        00370032
                                                                        00380032
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:47-79</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis e estruturas de dados utilizadas pelo programa para processamento de transações de cartão de crédito. Inclui a área de comunicação SQL (SQLCA) para tratamento de erros de banco de dados, flags de controle de fluxo (como indicador de último registro), variáveis de retorno de mensagens, status de informações e estruturas para entrada de dados contendo tipo, número e descrição do registro. Essas variáveis suportam a lógica de validação e processamento das operações de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.                                         00390032
                                                                        00400032
            EXEC SQL                                                    00410032
                INCLUDE SQLCA                                           00420032
            END-EXEC                                                    00430032
                                                                        00440032
            EXEC SQL INCLUDE DCLTRTYP END-EXEC                          00450046
                                                                        00451046
                                                                        00460032
       01 FLAGS.                                                        00470032
         05 LASTREC                                PIC X(1)             00480032
                                                   VALUE SPACES.        00490032
       01 WORKING-VARIABLES.                                            00500032
         05 WS-RETURN-MSG                          PIC X(80)            00510044
                                                   VALUE SPACES.        00520032
                                                                        00530032
       01 WS-MISC-VARS.                                                 00540032
         05 WS-VAR-SQLCODE                     PIC ----9.               00550032
                                                                        00560032
       01  WS-INF-STATUS.                                               00570032
           05  WS-INF-STAT1       PIC X.                                00580032
           05  WS-INF-STAT2       PIC X.                                00590032
                                                                        00590133
       01 WS-INPUT-REC.                                                 00591033
          05 INPUT-REC-TYPE                        PIC X(1)             00592033
                                                   VALUE SPACES.        00593033
          05 INPUT-REC-NUMBER                      PIC X(2)             00594033
                                                   VALUE SPACES.        00595033
          05 INPUT-REC-DESC                        PIC X(50)            00596033
                                                   VALUE SPACES.        00597033
                                                                        00598033
                                                                        00600032
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 0001-OPEN-FILES
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:83-91</code></span>
</div>
Abre o arquivo de entrada TR-RECORD e valida o status da operação, exibindo mensagens de sucesso ou erro conforme o resultado. Este parágrafo é responsável pela inicialização do arquivo de transações utilizado no processamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
OPEN INPUT TR-RECORD.                                        00640032
           IF WS-INF-STATUS = '00' THEN                                 00650032
              DISPLAY 'OPEN FILE OK'                                    00660046
           ELSE                                                         00670032
              DISPLAY 'OPEN FILE NOT OK'                                00680046
           END-IF                                                       00690032
           EXIT.                                                        00700032
                                                                        00710032
```

</details>
 



 
 
### 1001-READ-NEXT-RECORDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:92-100</code></span>
</div>
Parágrafo responsável pelo processamento sequencial de registros de cartão de crédito até o final do arquivo. Executa a leitura de cada registro através do parágrafo 1002-READ-RECORDS e aplica o tratamento específico via parágrafo 1003-TREAT-RECORD em um loop contínuo, finalizando com o fechamento de recursos e encerramento do programa quando o indicador LASTREC é acionado.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM 1002-READ-RECORDS                                00740443
            PERFORM UNTIL LASTREC = 'Y'                                 00740543
               PERFORM 1003-TREAT-RECORD                                00740743
               PERFORM 1002-READ-RECORDS                                00740843
            END-PERFORM.                                                00740943
            PERFORM 2001-CLOSE-STOP                                     00742041
            EXIT.                                                       00780032
            STOP RUN.                                                   00790041
```

</details>
 



 
 
### 1002-READ-RECORDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:101-109</code></span>
</div>
Lê o próximo registro da tabela de transações (TR-RECORD) para a área de trabalho (WS-INPUT-REC) e define um indicador de fim de arquivo quando não há mais registros disponíveis. Exibe o registro processado na tela para fins de monitoramento, permitindo rastreamento visual do fluxo de dados durante a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ TR-RECORD NEXT RECORD INTO WS-INPUT-REC                 00850033
           AT END MOVE 'Y' TO LASTREC                                   00860032
           END-READ.                                                    00870032
           IF LASTREC NOT EQUAL TO 'Y' THEN                             00870144
              DISPLAY 'PROCESSING   ' WS-INPUT-REC                      00871044
           END-IF.                                                      00872044
           EXIT.                                                        00880032
                                                                        00890032
```

</details>
 



 
 
### 1003-TREAT-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:110-132</code></span>
</div>
Processa registros de entrada de acordo com seu tipo, executando operações específicas no banco de dados. Avalia o tipo de registro (Adicionar, Atualizar, Deletar ou Comentário) e invoca o procedimento correspondente para manipular os dados. Em caso de tipo inválido, gera uma mensagem de erro e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EVALUATE INPUT-REC-TYPE                                      00910033
               WHEN 'A'                                                 00920034
                   DISPLAY 'ADDING RECORD'                              00921034
                   PERFORM 10031-INSERT-DB                              00930032
               WHEN 'U'                                                 00940032
                   DISPLAY 'UPDATING RECORD'                            00941034
                   PERFORM 10032-UPDATE-DB                              00950032
               WHEN 'D'                                                 00960032
                   DISPLAY 'DELETING RECORD'                            00961034
                   PERFORM 10033-DELETE-DB                              00970032
               WHEN '*'                                                 00971045
                   DISPLAY 'IGNORING COMMENTED LINE'                    00972045
               WHEN OTHER                                               00980032
                  STRING                                                00990032
                  'ERROR: TYPE NOT VALID'                               01000041
                  DELIMITED BY SIZE                                     01020032
                  INTO WS-RETURN-MSG                                    01030032
                  END-STRING                                            01040032
                  PERFORM 9999-ABEND                                    01050032
           END-EVALUATE.                                                01060032
           EXIT.                                                        01070032
                                                                        01080041
```

</details>
 



 
 
### 10031-INSERT-DB
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:133-166</code></span>
</div>
Parágrafo responsável por inserir um novo registro de tipo de transação na tabela CARDDEMO.TRANSACTION_TYPE através de SQL embarcado. O parágrafo captura o SQLCODE da operação e avalia o resultado: se bem-sucedido (SQLCODE = 0), exibe mensagem de confirmação; se houver erro (SQLCODE < 0), constrói mensagem de erro detalhada com o código SQL e dispara rotina de encerramento anormal (ABEND).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
******************************************************************01100032
      * SQL TO INSERT THE RECORD                                        01110032
      ******************************************************************01120032
      *                                                                 01130032
           EXEC SQL                                                     01140032
                INSERT INTO CARDDEMO.TRANSACTION_TYPE                   01150032
                (                                                       01160032
                TR_TYPE,                                                01170032
                TR_DESCRIPTION                                          01180032
                )                                                       01190032
                VALUES                                                  01200032
                (                                                       01210032
                :INPUT-REC-NUMBER,                                      01220033
                :INPUT-REC-DESC                                         01230033
                )                                                       01240032
           END-EXEC.                                                    01250034
           MOVE SQLCODE TO WS-VAR-SQLCODE                               01260032
                                                                        01270032
           EVALUATE TRUE                                                01310032
               WHEN SQLCODE = ZERO                                      01320032
                  DISPLAY 'RECORD INSERTED SUCCESSFULLY'                01330044
               WHEN SQLCODE < 0                                         01340032
                  STRING                                                01350032
                  'Error accessing:'                                    01360032
                  ' TRANSACTION_TYPE table. SQLCODE:'                   01370032
                  WS-VAR-SQLCODE                                        01380044
                  DELIMITED BY SIZE                                     01410032
                  INTO WS-RETURN-MSG                                    01420032
                  END-STRING                                            01430032
                  PERFORM 9999-ABEND                                    01440032
           END-EVALUATE                                                 01450032
           EXIT.                                                        01460032
                                                                        01470032
```

</details>
 



 
 
### 10032-UPDATE-DB
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:167-196</code></span>
</div>
Parágrafo responsável por atualizar registros na tabela TRANSACTION_TYPE do banco de dados. Executa um comando SQL UPDATE para modificar a descrição de um tipo de transação baseado em seu identificador, com tratamento de erros que valida o sucesso da operação, detecta registros não encontrados (SQLCODE +100) e captura falhas de acesso ao banco de dados (SQLCODE negativo), acionando rotina de encerramento em caso de anomalias.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
******************************************************************01490032
      * SQL TO UPDATE THE RECORD                                        01500032
      ******************************************************************01510032
      *                                                                 01520032
           EXEC SQL                                                     01522037
                UPDATE CARDDEMO.TRANSACTION_TYPE                        01523040
                   SET TR_DESCRIPTION = :INPUT-REC-DESC                 01524041
                 WHERE TR_TYPE = :INPUT-REC-NUMBER                      01525041
           END-EXEC                                                     01526037
           MOVE SQLCODE TO WS-VAR-SQLCODE                               01580032
           EVALUATE TRUE                                                01630032
               WHEN SQLCODE = ZERO                                      01640032
                  DISPLAY 'RECORD UPDATED SUCCESSFULLY'                 01650044
               WHEN SQLCODE = +100                                      01660032
                  STRING 'No records found.' DELIMITED BY SIZE          01670041
                     INTO WS-RETURN-MSG                                 01680041
                  END-STRING                                            01690041
                  PERFORM 9999-ABEND                                    01700041
               WHEN SQLCODE < 0                                         01710032
                  STRING                                                01711044
                  'Error accessing:'                                    01712044
                  ' TRANSACTION_TYPE table. SQLCODE:'                   01713044
                  WS-VAR-SQLCODE                                        01714044
                  DELIMITED BY SIZE                                     01717044
                  INTO WS-RETURN-MSG                                    01718044
                  END-STRING                                            01719044
                  PERFORM 9999-ABEND                                    01719144
           END-EVALUATE                                                 01820032
           EXIT.                                                        01830032
```

</details>
 



 
 
### 10033-DELETE-DB
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:197-230</code></span>
</div>
Parágrafo responsável por executar a exclusão de um registro da tabela TRANSACTION_TYPE através de um comando SQL DELETE. O parágrafo valida o resultado da operação através do SQLCODE, exibindo mensagem de sucesso quando o registro é deletado com êxito, tratando casos de registro não encontrado (SQLCODE +100) e erros de acesso ao banco de dados (SQLCODE negativo), acionando o procedimento de encerramento anormal em caso de falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
******************************************************************01860032
      * SQL TO DELETE THE RECORD                                        01870032
      ******************************************************************01880032
      *                                                                 01890032
           EXEC SQL                                                     01900032
                DELETE FROM CARDDEMO.TRANSACTION_TYPE                   01910032
                 WHERE TR_TYPE = :INPUT-REC-NUMBER                      01920033
           END-EXEC.                                                    01930034
           MOVE SQLCODE TO WS-VAR-SQLCODE                               01940032
                                                                        01950032
           EVALUATE TRUE                                                01990032
               WHEN SQLCODE = ZERO                                      02000032
                  DISPLAY 'RECORD DELETED SUCCESSFULLY'                 02010032
               WHEN SQLCODE = +100                                      02020032
               STRING 'No records found.' DELIMITED BY SIZE             02030032
               INTO WS-RETURN-MSG                                       02040032
               END-STRING                                               02050032
               PERFORM 9999-ABEND                                       02060032
                                                                        02070032
               WHEN SQLCODE < 0                                         02080032
                  STRING                                                02090032
                  'Error accessing:'                                    02100032
                  ' TRANSACTION_TYPE table. SQLCODE:'                   02110032
                  WS-VAR-SQLCODE                                        02120032
                  DELIMITED BY SIZE                                     02150032
                  INTO WS-RETURN-MSG                                    02160032
                  END-STRING                                            02170032
                  PERFORM 9999-ABEND                                    02180032
           END-EVALUATE                                                 02190032
           EXIT.                                                        02200032
                                                                        02210032
                                                                        02220032
                                                                        02230032
```

</details>
 



 
 
### 9999-ABEND
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:231-234</code></span>
</div>
Parágrafo responsável por exibir mensagens de erro e encerrar o programa com código de retorno 4, indicando uma condição de abend (abnormal end). Utilizado para tratamento de erros críticos que impedem a continuação da execução normal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY WS-RETURN-MSG.                                       02250032
           MOVE 4 TO RETURN-CODE                                        02251044
           EXIT.                                                        02260032
```

</details>
 



 
 
### 2001-CLOSE-STOP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBTUPDT.cbl:235-238</code></span>
</div>
Parágrafo responsável por encerrar o arquivo de transações (TR-RECORD) e finalizar a execução do programa. Realiza o fechamento adequado dos recursos utilizados antes da conclusão do processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
CLOSE TR-RECORD.                                             02262041
           EXIT.                                                        02264041
                                                                        02270032
```

</details>
 
 
 
 
 
 

 