# CBSTM03B
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:1-230</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Subrotina de processamento de arquivos para geração de relatório de transações. Fornece operações de manipulação de arquivos indexados (TRNX-FILE, XREF-FILE, CUST-FILE e ACCT-FILE) através de uma interface parametrizada que suporta operações de abertura, leitura sequencial, leitura por chave e fechamento. Retorna o status de cada operação de arquivo ao programa chamador, permitindo integração com o fluxo de processamento de extrato de conta.


 



## Diagrama
```mermaid
sequenceDiagram
    participant Caller
    participant CBSTM03B
    participant TRNX as "TRNX-FILE"
    participant XREF as "XREF-FILE"
    participant CUST as "CUST-FILE"
    participant ACCT as "ACCT-FILE"

    Caller->>CBSTM03B: Call with LK-M03B-AREA
    
    alt DD equals TRNXFILE
        CBSTM03B->>CBSTM03B: Evaluate LK-M03B-DD
        alt OPER is OPEN
            CBSTM03B->>TRNX: OPEN INPUT
        else OPER is READ
            CBSTM03B->>TRNX: READ INTO LK-M03B-FLDT
        else OPER is CLOSE
            CBSTM03B->>TRNX: CLOSE
        end
        CBSTM03B->>CBSTM03B: Move TRNXFILE-STATUS to LK-M03B-RC
    else DD equals XREFFILE
        CBSTM03B->>CBSTM03B: Evaluate LK-M03B-DD
        alt OPER is OPEN
            CBSTM03B->>XREF: OPEN INPUT
        else OPER is READ
            CBSTM03B->>XREF: READ INTO LK-M03B-FLDT
        else OPER is CLOSE
            CBSTM03B->>XREF: CLOSE
        end
        CBSTM03B->>CBSTM03B: Move XREFFILE-STATUS to LK-M03B-RC
    else DD equals CUSTFILE
        CBSTM03B->>CBSTM03B: Evaluate LK-M03B-DD
        alt OPER is OPEN
            CBSTM03B->>CUST: OPEN INPUT
        else OPER is READ-K
            CBSTM03B->>CBSTM03B: Move LK-M03B-KEY to FD-CUST-ID
            CBSTM03B->>CUST: READ INTO LK-M03B-FLDT
        else OPER is CLOSE
            CBSTM03B->>CUST: CLOSE
        end
        CBSTM03B->>CBSTM03B: Move CUSTFILE-STATUS to LK-M03B-RC
    else DD equals ACCTFILE
        CBSTM03B->>CBSTM03B: Evaluate LK-M03B-DD
        alt OPER is OPEN
            CBSTM03B->>ACCT: OPEN INPUT
        else OPER is READ-K
            CBSTM03B->>CBSTM03B: Move LK-M03B-KEY to FD-ACCT-ID
            CBSTM03B->>ACCT: READ INTO LK-M03B-FLDT
        else OPER is CLOSE
            CBSTM03B->>ACCT: CLOSE
        end
        CBSTM03B->>CBSTM03B: Move ACCTFILE-STATUS to LK-M03B-RC
    end
    
    CBSTM03B->>Caller: GOBACK
```



## Referências
<div class="badges">

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:28-54</code></span>
</div>
A seção de configuração de arquivos que define os quatro arquivos indexados utilizados pelo sistema de gerenciamento de cartões de crédito. Estabelece as associações entre os nomes lógicos dos arquivos (TRNX-FILE, XREF-FILE, CUST-FILE e ACCT-FILE) e seus respectivos recursos físicos, especificando o modo de acesso (sequencial para transações e referência cruzada, aleatório para clientes e contas) e as chaves de registro para cada arquivo. Inclui tratamento de status de arquivo para monitoramento de operações de I/O.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT TRNX-FILE ASSIGN TO TRNXFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS SEQUENTIAL
                  RECORD KEY   IS FD-TRNXS-ID
                  FILE STATUS  IS TRNXFILE-STATUS.

           SELECT XREF-FILE ASSIGN TO   XREFFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS SEQUENTIAL
                  RECORD KEY   IS FD-XREF-CARD-NUM
                  FILE STATUS  IS XREFFILE-STATUS.

           SELECT CUST-FILE ASSIGN TO CUSTFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS RANDOM
                  RECORD KEY   IS FD-CUST-ID
                  FILE STATUS  IS CUSTFILE-STATUS.

           SELECT ACCT-FILE ASSIGN TO ACCTFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS RANDOM
                  RECORD KEY   IS FD-ACCT-ID
                  FILE STATUS  IS ACCTFILE-STATUS.

      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:56-77</code></span>
</div>
A seção de definição de arquivos que declara as estruturas de dados para quatro arquivos principais do sistema de gerenciamento de cartões de crédito: arquivo de transações (TRNX-FILE) contendo identificadores de cartão e transação com dados associados; arquivo de referência cruzada (XREF-FILE) mapeando números de cartão para dados relacionados; arquivo de clientes (CUST-FILE) armazenando informações de identificação e dados do cliente; e arquivo de contas (ACCT-FILE) mantendo identificadores de conta numéricos com dados de conta detalhados. Cada arquivo define seu registro de entrada (FD) com a estrutura de campos correspondente para processamento de dados durante operações de leitura e escrita.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.
       FD  TRNX-FILE.
       01  FD-TRNXFILE-REC.
           05 FD-TRNXS-ID.
              10  FD-TRNX-CARD                  PIC X(16).
              10  FD-TRNX-ID                    PIC X(16).
           05 FD-ACCT-DATA                      PIC X(318).

       FD  XREF-FILE.
       01  FD-XREFFILE-REC.
           05 FD-XREF-CARD-NUM                  PIC X(16).
           05 FD-XREF-DATA                      PIC X(34).

       FD  CUST-FILE.
       01  FD-CUSTFILE-REC.
           05 FD-CUST-ID                        PIC X(09).
           05 FD-CUST-DATA                      PIC X(491).

       FD  ACCT-FILE.
       01  FD-ACCTFILE-REC.
           05 FD-ACCT-ID                        PIC 9(11).
           05 FD-ACCT-DATA                      PIC X(289).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:77-96</code></span>
</div>
Seção de armazenamento de trabalho que define variáveis de status para monitoramento das operações de arquivo. Contém estruturas de dois dígitos para rastreamento de códigos de retorno de quatro arquivos principais do sistema: arquivo de transações (TRNXFILE), arquivo de referência cruzada (XREFFILE), arquivo de clientes (CUSTFILE) e arquivo de contas (ACCTFILE). Cada status é dividido em dois componentes (STAT1 e STAT2) para capturar informações detalhadas sobre o resultado de operações de I/O, permitindo tratamento de erros e validação de acesso aos dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       WORKING-STORAGE SECTION.

      *****************************************************************
       01  TRNXFILE-STATUS.
           05  TRNXFILE-STAT1      PIC X.
           05  TRNXFILE-STAT2      PIC X.

       01  XREFFILE-STATUS.
           05  XREFFILE-STAT1      PIC X.
           05  XREFFILE-STAT2      PIC X.

       01  CUSTFILE-STATUS.
           05  CUSTFILE-STAT1      PIC X.
           05  CUSTFILE-STAT2      PIC X.

       01  ACCTFILE-STATUS.
           05  ACCTFILE-STAT1      PIC X.
           05  ACCTFILE-STAT2      PIC X.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:96-111</code></span>
</div>
A seção de ligação que define a interface de comunicação entre programas para operações de gerenciamento de dados. Estrutura os parâmetros necessários para executar operações CRUD (Create, Read, Update, Delete) em arquivos, incluindo identificação do arquivo de dados (DD), tipo de operação (OPEN, CLOSE, READ, WRITE, REWRITE), código de retorno, chave de acesso e área de dados de até 1000 bytes. Funciona como contrato de entrada/saída para rotinas de acesso a dados compartilhadas no sistema de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       LINKAGE SECTION.
       01  LK-M03B-AREA.
           05  LK-M03B-DD          PIC X(08).
           05  LK-M03B-OPER        PIC X(01).
             88  M03B-OPEN       VALUE 'O'.
             88  M03B-CLOSE      VALUE 'C'.
             88  M03B-READ       VALUE 'R'.
             88  M03B-READ-K     VALUE 'K'.
             88  M03B-WRITE      VALUE 'W'.
             88  M03B-REWRITE    VALUE 'Z'.
           05  LK-M03B-RC          PIC X(02).
           05  LK-M03B-KEY         PIC X(25).
           05  LK-M03B-KEY-LN      PIC S9(4).
           05  LK-M03B-FLDT        PIC X(1000).
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 0000-START
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:117-130</code></span>
</div>
Parágrafo de entrada principal que direciona o fluxo de processamento com base no tipo de arquivo especificado em LK-M03B-DD. Utiliza uma estrutura EVALUATE para rotear a execução para diferentes seções de processamento: transações (TRNXFILE), referências cruzadas (XREFFILE), clientes (CUSTFILE) ou contas (ACCTFILE), ou encerra o programa caso nenhuma opção válida seja fornecida.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EVALUATE LK-M03B-DD
             WHEN 'TRNXFILE'
               PERFORM 1000-TRNXFILE-PROC THRU 1999-EXIT
             WHEN 'XREFFILE'
               PERFORM 2000-XREFFILE-PROC THRU 2999-EXIT
             WHEN 'CUSTFILE'
               PERFORM 3000-CUSTFILE-PROC THRU 3999-EXIT
             WHEN 'ACCTFILE'
               PERFORM 4000-ACCTFILE-PROC THRU 4999-EXIT
             WHEN OTHER
               GO TO 9999-GOBACK.
```

</details>
 



 
 
### 9999-GOBACK
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:131-133</code></span>
</div>
Parágrafo de encerramento que retorna o controle para o programa chamador, finalizando a execução do programa atual e restaurando o contexto de execução anterior.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
GOBACK.
```

</details>
 



 
 
### 1000-TRNXFILE-PROC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:134-151</code></span>
</div>
Parágrafo responsável pelo gerenciamento do ciclo de vida do arquivo de transações (TRNX-FILE). Implementa operações de abertura, leitura e fechamento do arquivo conforme sinalizadores de controle, transferindo os dados lidos para a área de trabalho LK-M03B-FLDT. Utiliza estrutura condicional para direcionar o fluxo de execução para a saída após cada operação completada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF M03B-OPEN
               OPEN INPUT TRNX-FILE
               GO TO 1900-EXIT
           END-IF.

           IF M03B-READ
               READ TRNX-FILE INTO LK-M03B-FLDT
               END-READ
               GO TO 1900-EXIT
           END-IF.

           IF M03B-CLOSE
               CLOSE TRNX-FILE
               GO TO 1900-EXIT
           END-IF.
```

</details>
 



 
 
### 1900-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:152-154</code></span>
</div>
Parágrafo responsável por finalizar o processamento da transação, transferindo o status do arquivo de transações (TRNXFILE-STATUS) para o código de retorno da mensagem de resposta (LK-M03B-RC), permitindo que o status da operação seja comunicado ao chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE TRNXFILE-STATUS TO LK-M03B-RC.
```

</details>
 



 
 
### 1999-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:155-157</code></span>
</div>
Parágrafo de saída que encerra a execução do programa de forma controlada, permitindo o retorno ao ponto de chamada ou ao sistema operacional.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
```

</details>
 



 
 
### 2000-XREFFILE-PROC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:158-175</code></span>
</div>
Parágrafo responsável pelo gerenciamento do ciclo de vida do arquivo de referência cruzada (XREF-FILE), executando operações de abertura, leitura e fechamento conforme indicado pelas flags de controle. Realiza a leitura dos dados do arquivo para a área de trabalho LK-M03B-FLDT, permitindo o acesso aos registros de referência cruzada necessários para o processamento de transações de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF M03B-OPEN
               OPEN INPUT XREF-FILE
               GO TO 2900-EXIT
           END-IF.

           IF M03B-READ
               READ XREF-FILE INTO LK-M03B-FLDT
               END-READ
               GO TO 2900-EXIT
           END-IF.

           IF M03B-CLOSE
               CLOSE XREF-FILE
               GO TO 2900-EXIT
           END-IF.
```

</details>
 



 
 
### 2900-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:176-178</code></span>
</div>
Parágrafo responsável por finalizar o processamento, transferindo o status da operação do arquivo XREFFILE para a variável de retorno LK-M03B-RC, permitindo que o programa chamador identifique o resultado da execução.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE XREFFILE-STATUS TO LK-M03B-RC.
```

</details>
 



 
 
### 2999-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:179-181</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada e ordenada da divisão PROCEDURE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
```

</details>
 



 
 
### 3000-CUSTFILE-PROC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:182-200</code></span>
</div>
Parágrafo responsável pelo gerenciamento do arquivo de clientes (CUST-FILE) no sistema de cartões de crédito. Implementa operações de arquivo baseadas em flags de controle: abertura do arquivo em modo leitura, leitura de registros de cliente utilizando chave primária e fechamento do arquivo. Cada operação é executada condicionalmente conforme a flag correspondente (M03B-OPEN, M03B-READ-K ou M03B-CLOSE) e retorna ao ponto de saída após conclusão.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF M03B-OPEN
               OPEN INPUT CUST-FILE
               GO TO 3900-EXIT
           END-IF.

           IF M03B-READ-K
               MOVE LK-M03B-KEY (1:LK-M03B-KEY-LN) TO FD-CUST-ID
               READ CUST-FILE INTO LK-M03B-FLDT
               END-READ
               GO TO 3900-EXIT
           END-IF.

           IF M03B-CLOSE
               CLOSE CUST-FILE
               GO TO 3900-EXIT
           END-IF.
```

</details>
 



 
 
### 3900-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:201-203</code></span>
</div>
Parágrafo responsável por finalizar o processamento, transferindo o status da operação do arquivo de clientes (CUSTFILE-STATUS) para o código de retorno da tela de manutenção de clientes (LK-M03B-RC), permitindo que a aplicação comunique o resultado da operação ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE CUSTFILE-STATUS TO LK-M03B-RC.
```

</details>
 



 
 
### 3999-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:204-206</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada da divisão PROCEDURE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
```

</details>
 



 
 
### 4000-ACCTFILE-PROC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:207-225</code></span>
</div>
Parágrafo responsável pelo gerenciamento do arquivo de contas (ACCT-FILE) no sistema de cartão de crédito. Implementa operações de controle de arquivo incluindo abertura, leitura por chave e fechamento, permitindo que o programa acesse dados de contas de clientes conforme necessário durante o processamento de transações. A lógica utiliza flags de controle (M03B-OPEN, M03B-READ-K, M03B-CLOSE) para determinar qual operação executar em cada invocação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF M03B-OPEN
               OPEN INPUT ACCT-FILE
               GO TO 4900-EXIT
           END-IF.

           IF M03B-READ-K
               MOVE LK-M03B-KEY (1:LK-M03B-KEY-LN) TO FD-ACCT-ID
               READ ACCT-FILE INTO LK-M03B-FLDT
               END-READ
               GO TO 4900-EXIT
           END-IF.

           IF M03B-CLOSE
               CLOSE ACCT-FILE
               GO TO 4900-EXIT
           END-IF.
```

</details>
 



 
 
### 4900-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:226-228</code></span>
</div>
Parágrafo responsável por finalizar o processamento, transferindo o status da operação do arquivo de contas para a variável de retorno do módulo, permitindo que o programa chamador identifique o resultado da execução.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE ACCTFILE-STATUS TO LK-M03B-RC.
```

</details>
 



 
 
### 4999-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03B.CBL:229-230</code></span>
</div>
Parágrafo de encerramento que marca o ponto de saída do programa, permitindo o retorno controlado do fluxo de execução para o chamador ou finalizando a execução do programa de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
```

</details>
 
 
 
 
 
 

 