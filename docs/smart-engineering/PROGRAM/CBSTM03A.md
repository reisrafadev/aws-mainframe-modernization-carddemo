# CBSTM03A
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:1-924</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que gera extratos de conta a partir de dados de transações em dois formatos: texto simples e HTML. Processa registros de clientes, contas e transações através de chamadas a um subroutine (CBSTM03B) para leitura de arquivos, acumulando totais de despesas e formatando as informações em linhas de saída estruturadas. Demonstra técnicas de modernização como endereçamento de blocos de controle do mainframe (PSA/TCB/TIOT), uso de COMP/COMP-3, arrays bidimensionais e instruções ALTER/GO TO.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/COPYBOOK/CUSTREC" class="badge">CUSTREC</a>

  <a href="/PROGRAM/CBSTM03B" class="badge">CBSTM03B</a>

  <a href="/COPYBOOK/COSTM01" class="badge">COSTM01</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:36-40</code></span>
</div>
Seção responsável pela definição e controle dos arquivos utilizados pelo programa. Declara dois arquivos principais: STMT-FILE para processamento de extratos de cartão de crédito e HTML-FILE para geração de relatórios em formato HTML. Esta seção estabelece o mapeamento entre os nomes lógicos dos arquivos COBOL e seus identificadores físicos no ambiente de execução.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT STMT-FILE ASSIGN TO STMTFILE.
           SELECT HTML-FILE ASSIGN TO HTMLFILE.
      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:42-46</code></span>
</div>
A seção que define os arquivos utilizados pelo programa, incluindo o arquivo de extrato (STMT-FILE) com registros de 80 caracteres e o arquivo HTML (HTML-FILE) com registros de 100 caracteres. Estes arquivos são responsáveis pelo armazenamento e processamento de dados de transações e geração de relatórios em formato HTML para o sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.
       FD  STMT-FILE.
       01  FD-STMTFILE-REC         PIC X(80).
       FD  HTML-FILE.
       01  FD-HTMLFILE-REC         PIC X(100).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:46-236</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados utilizadas pelo programa para processar informações de cartões de crédito e transações. Inclui variáveis de contagem e acumuladores para gerenciar transações, estruturas para comunicação com arquivos de dados (M03B), layouts de formatação de extratos em texto e HTML, e tabelas em memória para armazenar dados de cartões e transações. As estruturas de linha de extrato formatam informações de conta, saldo e detalhes de transações, enquanto as tabelas dinâmicas (WS-CARD-TBL e WS-TRAN-TBL) permitem o processamento em lote de múltiplos cartões e suas transações associadas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       WORKING-STORAGE SECTION.

       COPY COSTM01.

       COPY CVACT03Y.

       COPY CUSTREC.

       COPY CVACT01Y.

       01  COMP-VARIABLES          COMP.
           05  CR-CNT              PIC S9(4) VALUE 0.
           05  TR-CNT              PIC S9(4) VALUE 0.
           05  CR-JMP              PIC S9(4) VALUE 0.
           05  TR-JMP              PIC S9(4) VALUE 0.
       01  COMP3-VARIABLES         COMP-3.
           05  WS-TOTAL-AMT        PIC S9(9)V99 VALUE 0.
       01  MISC-VARIABLES.
           05  WS-FL-DD            PIC X(8) VALUE 'TRNXFILE'.
           05  WS-TRN-AMT          PIC S9(9)V99 VALUE 0.
           05  WS-SAVE-CARD VALUE SPACES PIC X(16).
           05  END-OF-FILE         PIC X(01) VALUE 'N'.
       01  WS-M03B-AREA.
           05  WS-M03B-DD          PIC X(08).
           05  WS-M03B-OPER        PIC X(01).
             88  M03B-OPEN       VALUE 'O'.
             88  M03B-CLOSE      VALUE 'C'.
             88  M03B-READ       VALUE 'R'.
             88  M03B-READ-K     VALUE 'K'.
             88  M03B-WRITE      VALUE 'W'.
             88  M03B-REWRITE    VALUE 'Z'.
           05  WS-M03B-RC          PIC X(02).
           05  WS-M03B-KEY         PIC X(25).
           05  WS-M03B-KEY-LN      PIC S9(4).
           05  WS-M03B-FLDT        PIC X(1000).

       01  STATEMENT-LINES.
           05  ST-LINE0.
               10  FILLER  VALUE ALL '*'                PIC X(31).
               10  FILLER  VALUE ALL 'START OF STATEMENT' PIC X(18).
               10  FILLER  VALUE ALL '*'                PIC X(31).
           05  ST-LINE1.
               10  ST-NAME                              PIC X(75).
               10  FILLER  VALUE SPACES                 PIC X(05).
           05  ST-LINE2.
               10  ST-ADD1                              PIC X(50).
               10  FILLER  VALUE SPACES                 PIC X(30).
           05  ST-LINE3.
               10  ST-ADD2                              PIC X(50).
               10  FILLER  VALUE SPACES                 PIC X(30).
           05  ST-LINE4.
               10  ST-ADD3                              PIC X(80).
           05  ST-LINE5.
               10  FILLER  VALUE ALL '-'                PIC X(80).
           05  ST-LINE6.
               10  FILLER  VALUE SPACES                 PIC X(33).
               10  FILLER  VALUE 'Basic Details'        PIC X(14).
               10  FILLER  VALUE SPACES                 PIC X(33).
           05  ST-LINE7.
               10  FILLER  VALUE 'Account ID         :' PIC X(20).
               10  ST-ACCT-ID                           PIC X(20).
               10  FILLER  VALUE SPACES                 PIC X(40).
           05  ST-LINE8.
               10  FILLER  VALUE 'Current Balance    :' PIC X(20).
               10  ST-CURR-BAL                          PIC 9(9).99-.
               10  FILLER  VALUE SPACES                 PIC X(07).
               10  FILLER  VALUE SPACES                 PIC X(40).
           05  ST-LINE9.
               10  FILLER  VALUE 'FICO Score         :' PIC X(20).
               10  ST-FICO-SCORE                        PIC X(20).
               10  FILLER  VALUE SPACES                 PIC X(40).
           05  ST-LINE10.
               10  FILLER  VALUE ALL '-'                PIC X(80).
           05  ST-LINE11.
               10  FILLER  VALUE SPACES                 PIC X(30).
               10  FILLER  VALUE 'TRANSACTION SUMMARY ' PIC X(20).
               10  FILLER  VALUE SPACES                 PIC X(30).
           05  ST-LINE12.
               10  FILLER  VALUE ALL '-'                PIC X(80).
           05  ST-LINE13.
               10  FILLER  VALUE 'Tran ID         '     PIC X(16).
               10  FILLER  VALUE 'Tran Details    '     PIC X(51).
               10  FILLER  VALUE '  Tran Amount'        PIC X(13).
           05  ST-LINE14.
               10  ST-TRANID                            PIC X(16).
               10  FILLER            VALUE ' '          PIC X(01).
               10  ST-TRANDT                            PIC X(49).
               10  FILLER            VALUE '$'          PIC X(01).
               10  ST-TRANAMT                           PIC Z(9).99-.
           05  ST-LINE14A.
               10  FILLER            VALUE 'Total EXP:' PIC X(10).
               10  FILLER            VALUE SPACES       PIC X(56).
               10  FILLER            VALUE '$'          PIC X(01).
               10  ST-TOTAL-TRAMT                       PIC Z(9).99-.
           05  ST-LINE15.
               10  FILLER  VALUE ALL '*'                PIC X(32).
               10  FILLER  VALUE ALL 'END OF STATEMENT' PIC X(16).
               10  FILLER  VALUE ALL '*'                PIC X(32).

       01  HTML-LINES.
           05  HTML-FIXED-LN        PIC X(100).
             88  HTML-L01 VALUE '<!DOCTYPE html>'.
             88  HTML-L02 VALUE '<html lang="en">'.
             88  HTML-L03 VALUE '<head>'.
             88  HTML-L04 VALUE '<meta charset="utf-8">'.
             88  HTML-L05 VALUE '<title>HTML Table Layout</title>'.
             88  HTML-L06 VALUE '</head>'.
             88  HTML-L07 VALUE '<body style="margin:0px;">'.
             88  HTML-L08 VALUE '<table  align="center" frame="box" styl
      -             'e="width:70%; font:12px Segoe UI,sans-serif;">'.
             88  HTML-LTRS VALUE '<tr>'.
             88  HTML-LTRE VALUE '</tr>'.
             88  HTML-LTDS VALUE '<td>'.
             88  HTML-LTDE VALUE '</td>'.
             88  HTML-L10 VALUE '<td colspan="3" style="padding:0px 5px;
      -             'background-color:#1d1d96b3;">'.
             88  HTML-L15 VALUE '<td colspan="3" style="padding:0px 5px;
      -             'background-color:#FFAF33;">'.
             88  HTML-L16
               VALUE '<p style="font-size:16px">Bank of XYZ</p>'.
             88  HTML-L17
               VALUE '<p>410 Terry Ave N</p>'.
             88  HTML-L18
               VALUE '<p>Seattle WA 99999</p>'.
             88  HTML-L22-35
                          VALUE '<td colspan="3" style="padding:0px 5px;
      -              'background-color:#f2f2f2;">'.
             88  HTML-L30-42
                          VALUE '<td colspan="3" style="padding:0px 5px;
      -              'background-color:#33FFD1; text-align:center;">'.
             88  HTML-L31
               VALUE '<p style="font-size:16px">Basic Details</p>'.
             88  HTML-L43
              VALUE '<p style="font-size:16px">Transaction Summary</p>'.
             88  HTML-L47
               VALUE '<td style="width:25%; padding:0px 5px; background-
      -              'color:#33FF5E; text-align:left;">'.
             88  HTML-L48
               VALUE '<p style="font-size:16px">Tran ID</p>'.
             88  HTML-L50
               VALUE '<td style="width:55%; padding:0px 5px; background-
      -              'color:#33FF5E; text-align:left;">'.
             88  HTML-L51
               VALUE '<p style="font-size:16px">Tran Details</p>'.
             88  HTML-L53
               VALUE '<td style="width:20%; padding:0px 5px; background-
      -              'color:#33FF5E; text-align:right;">'.
             88  HTML-L54
               VALUE '<p style="font-size:16px">Amount</p>'.
             88  HTML-L58
               VALUE '<td style="width:25%; padding:0px 5px; background-
      -              'color:#f2f2f2; text-align:left;">'.
             88  HTML-L61
               VALUE '<td style="width:55%; padding:0px 5px; background-
      -              'color:#f2f2f2; text-align:left;">'.
             88  HTML-L64
               VALUE '<td style="width:20%; padding:0px 5px; background-
      -              'color:#f2f2f2; text-align:right;">'.
             88  HTML-L75
               VALUE '<h3>End of Statement</h3>'.
             88  HTML-L78 VALUE '</table>'.
             88  HTML-L79 VALUE '</body>'.
             88  HTML-L80 VALUE '</html>'.
           05  HTML-L11.
               10  FILLER   PIC X(34)
                          VALUE '<h3>Statement for Account Number: '.
               10  L11-ACCT PIC X(20).
               10  FILLER   PIC X(05) VALUE '</h3>'.
           05  HTML-L23.
               10  FILLER   PIC X(26)
                          VALUE '<p style="font-size:16px">'.
               10  L23-NAME PIC X(50).
           05  HTML-ADDR-LN PIC X(100).
           05  HTML-BSIC-LN PIC X(100).
           05  HTML-TRAN-LN PIC X(100).

       01  WS-TRNX-TABLE.
           05  WS-CARD-TBL OCCURS 51 TIMES.
               10  WS-CARD-NUM                          PIC X(16).
               10  WS-TRAN-TBL OCCURS 10 TIMES.
                   15  WS-TRAN-NUM                      PIC X(16).
                   15  WS-TRAN-REST                     PIC X(318).
       01  WS-TRN-TBL-CNTR.
           05  WS-TRN-TBL-CTR OCCURS 51 TIMES.
               10  WS-TRCT               PIC S9(4) COMP.

       01  PSAPTR                  POINTER.
       01  BUMP-TIOT               PIC S9(08) BINARY VALUE ZERO.
       01  TIOT-INDEX              REDEFINES BUMP-TIOT POINTER.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:236-260</code></span>
</div>
A seção de ligação que define as estruturas de dados para acesso aos blocos de controle do sistema operacional z/OS, incluindo PSA (Program Status Area), TCB (Task Control Block) e TIOT (Task Input/Output Table). Essas estruturas permitem que o programa acesse informações críticas sobre a tarefa em execução, como nomes de jobs, steps e dispositivos de entrada/saída associados, facilitando a interação com o ambiente mainframe e a recuperação de metadados do sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       LINKAGE SECTION.
       01  ALIGN-PSA        PIC 9(16) BINARY.
       01  PSA-BLOCK.
           05  FILLER       PIC X(536).
           05  TCB-POINT    POINTER.
       01  TCB-BLOCK.
           05  FILLER       PIC X(12).
           05  TIOT-POINT   POINTER.
       01  TIOT-BLOCK.
           05  TIOTNJOB     PIC X(08).
           05  TIOTJSTP     PIC X(08).
           05  TIOTPSTP     PIC X(08).
       01  TIOT-ENTRY.
           05  TIOT-SEG.
               10  TIO-LEN  PIC X(01).
               10  FILLER   PIC X(03).
               10  TIOCDDNM PIC X(08).
               10  FILLER   PIC X(05).
               10  UCB-ADDR PIC X(03).
                   88 NULL-UCB    VALUES LOW-VALUES.
           05  FILLER       PIC X(04).
             88  END-OF-TIOT      VALUE LOW-VALUES.
      *****************************************************************
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 0000-START
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:296-315</code></span>
</div>
Parágrafo de controle que roteia o fluxo de execução do programa com base no tipo de operação especificado em WS-FL-DD. Utiliza EVALUATE para direcionar para diferentes seções de abertura de arquivos (TRNXFILE, XREFFILE, CUSTFILE, ACCTFILE) ou para leitura de transações (READTRNX), empregando ALTER para modificar dinamicamente o ponto de desvio do programa. Caso nenhuma condição seja atendida, encerra o programa retornando ao ponto de chamada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EVALUATE WS-FL-DD
             WHEN 'TRNXFILE'
               ALTER 8100-FILE-OPEN TO PROCEED TO 8100-TRNXFILE-OPEN
               GO TO 8100-FILE-OPEN
             WHEN 'XREFFILE'
               ALTER 8100-FILE-OPEN TO PROCEED TO 8200-XREFFILE-OPEN
               GO TO 8100-FILE-OPEN
             WHEN 'CUSTFILE'
               ALTER 8100-FILE-OPEN TO PROCEED TO 8300-CUSTFILE-OPEN
               GO TO 8100-FILE-OPEN
             WHEN 'ACCTFILE'
               ALTER 8100-FILE-OPEN TO PROCEED TO 8400-ACCTFILE-OPEN
               GO TO 8100-FILE-OPEN
             WHEN 'READTRNX'
               GO TO 8500-READTRNX-READ
             WHEN OTHER
               GO TO 9999-GOBACK.
```

</details>
 



 
 
### 1000-MAINLINE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:316-340</code></span>
</div>
Processa o fluxo principal de geração de extratos de cartão de crédito, iterando sobre registros de referência cruzada até o final do arquivo. Para cada registro válido, recupera dados do cliente, conta e transações, acumula totais de transações e gera o extrato correspondente. Ao final, encerra todos os arquivos de entrada e saída de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM UNTIL END-OF-FILE = 'Y'
               IF  END-OF-FILE = 'N'
                   PERFORM 1000-XREFFILE-GET-NEXT
                   IF  END-OF-FILE = 'N'
                       PERFORM 2000-CUSTFILE-GET
                       PERFORM 3000-ACCTFILE-GET
                       PERFORM 5000-CREATE-STATEMENT
                       MOVE 1 TO CR-JMP
                       MOVE ZERO TO WS-TOTAL-AMT
                       PERFORM 4000-TRNXFILE-GET
                   END-IF
               END-IF
           END-PERFORM.

           PERFORM 9100-TRNXFILE-CLOSE.

           PERFORM 9200-XREFFILE-CLOSE.

           PERFORM 9300-CUSTFILE-CLOSE.

           PERFORM 9400-ACCTFILE-CLOSE.

           CLOSE STMT-FILE HTML-FILE.
```

</details>
 



 
 
### 9999-GOBACK
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:341-344</code></span>
</div>
Parágrafo de encerramento que retorna o controle ao programa chamador ou finaliza a execução do programa principal, encerrando o fluxo de processamento de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
GOBACK.

      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1000-XREFFILE-GET-NEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:345-367</code></span>
</div>
Realiza a leitura do próximo registro do arquivo XREFFILE através da chamada ao módulo CBSTM03B, tratando os códigos de retorno para identificar sucesso, fim de arquivo ou erros. O registro lido é movido para a estrutura CARD-XREF-RECORD para processamento subsequente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'XREFFILE' TO WS-M03B-DD.
           SET M03B-READ TO TRUE.
           MOVE ZERO TO WS-M03B-RC.
           MOVE SPACES TO WS-M03B-FLDT.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           EVALUATE WS-M03B-RC
             WHEN '00'
               CONTINUE
             WHEN '10'
               MOVE 'Y' TO END-OF-FILE
             WHEN OTHER
               DISPLAY 'ERROR READING XREFFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-EVALUATE.

           MOVE WS-M03B-FLDT TO CARD-XREF-RECORD.

           EXIT.
```

</details>
 



 
 
### 2000-CUSTFILE-GET
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:368-391</code></span>
</div>
Realiza a leitura de um registro de cliente no arquivo CUSTFILE utilizando a chave de identificação do cliente (XREF-CUST-ID). O parágrafo invoca o módulo CBSTM03B para executar a operação de busca, valida o código de retorno e, em caso de sucesso, transfere os dados recuperados para a estrutura CUSTOMER-RECORD. Caso ocorra erro na leitura, exibe mensagens de diagnóstico e encerra o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'CUSTFILE' TO WS-M03B-DD.
           SET M03B-READ-K TO TRUE.
           MOVE XREF-CUST-ID TO WS-M03B-KEY.
           MOVE ZERO TO WS-M03B-KEY-LN.
           COMPUTE WS-M03B-KEY-LN = LENGTH OF XREF-CUST-ID.
           MOVE ZERO TO WS-M03B-RC.
           MOVE SPACES TO WS-M03B-FLDT.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           EVALUATE WS-M03B-RC
             WHEN '00'
               CONTINUE
             WHEN OTHER
               DISPLAY 'ERROR READING CUSTFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-EVALUATE.

           MOVE WS-M03B-FLDT TO CUSTOMER-RECORD.

           EXIT.
```

</details>
 



 
 
### 3000-ACCTFILE-GET
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:392-415</code></span>
</div>
Realiza a leitura de um registro de conta no arquivo ACCTFILE através de uma chamada ao módulo CBSTM03B, utilizando o identificador de conta (XREF-ACCT-ID) como chave de busca. O parágrafo prepara os parâmetros necessários, executa a operação de leitura e valida o código de retorno, encerrando o programa em caso de erro. Ao final, transfere os dados recuperados para a estrutura ACCOUNT-RECORD para processamento subsequente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'ACCTFILE' TO WS-M03B-DD.
           SET M03B-READ-K TO TRUE.
           MOVE XREF-ACCT-ID TO WS-M03B-KEY.
           MOVE ZERO TO WS-M03B-KEY-LN.
           COMPUTE WS-M03B-KEY-LN = LENGTH OF XREF-ACCT-ID.
           MOVE ZERO TO WS-M03B-RC.
           MOVE SPACES TO WS-M03B-FLDT.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           EVALUATE WS-M03B-RC
             WHEN '00'
               CONTINUE
             WHEN OTHER
               DISPLAY 'ERROR READING ACCTFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-EVALUATE.

           MOVE WS-M03B-FLDT TO ACCOUNT-RECORD.

           EXIT.
```

</details>
 



 
 
### 4000-TRNXFILE-GET
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:416-457</code></span>
</div>
Parágrafo responsável por recuperar e processar transações de um cartão de crédito específico. O código percorre a lista de cartões em memória, localiza o cartão correspondente ao número de referência (XREF-CARD-NUM) e itera sobre todas as transações associadas, escrevendo cada transação no arquivo de saída e acumulando o valor total. Após processar todas as transações, gera registros de formatação HTML e escreve linhas de fechamento no arquivo de extrato (statement file), finalizando a geração do documento de transações.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM VARYING CR-JMP FROM 1 BY 1
             UNTIL CR-JMP > CR-CNT
             OR (WS-CARD-NUM (CR-JMP) > XREF-CARD-NUM)
               IF XREF-CARD-NUM = WS-CARD-NUM (CR-JMP)
                   MOVE WS-CARD-NUM (CR-JMP) TO TRNX-CARD-NUM
                   PERFORM VARYING TR-JMP FROM 1 BY 1
                     UNTIL (TR-JMP > WS-TRCT (CR-JMP))
                       MOVE WS-TRAN-NUM (CR-JMP, TR-JMP)
                         TO TRNX-ID
                       MOVE WS-TRAN-REST (CR-JMP, TR-JMP)
                         TO TRNX-REST
                       PERFORM 6000-WRITE-TRANS
                       ADD TRNX-AMT TO WS-TOTAL-AMT
                   END-PERFORM
               END-IF
           END-PERFORM.
           MOVE WS-TOTAL-AMT TO WS-TRN-AMT.
           MOVE WS-TRN-AMT TO ST-TOTAL-TRAMT.
           WRITE FD-STMTFILE-REC FROM ST-LINE12.
           WRITE FD-STMTFILE-REC FROM ST-LINE14A.
           WRITE FD-STMTFILE-REC FROM ST-LINE15.

           SET HTML-LTRS TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L10 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L75 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L78 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L79 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L80 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.

           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 5000-CREATE-STATEMENT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:458-505</code></span>
</div>
Parágrafo responsável pela geração de extratos de cartão de crédito em formato HTML. Realiza a inicialização das linhas do extrato, concatena informações do cliente (nome e endereço completo), popula dados da conta (ID, saldo atual e score de crédito) e escreve sequencialmente os registros formatados no arquivo de saída, incluindo cabeçalho HTML e seções de identificação do cliente e detalhes da conta.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INITIALIZE STATEMENT-LINES.
           WRITE FD-STMTFILE-REC FROM ST-LINE0.
           PERFORM 5100-WRITE-HTML-HEADER THRU 5100-EXIT.
           STRING CUST-FIRST-NAME DELIMITED BY ' '
                  ' ' DELIMITED BY SIZE
                  CUST-MIDDLE-NAME DELIMITED BY ' '
                  ' ' DELIMITED BY SIZE
                  CUST-LAST-NAME DELIMITED BY ' '
                  ' ' DELIMITED BY SIZE
                  INTO ST-NAME
           END-STRING.
           MOVE CUST-ADDR-LINE-1 TO ST-ADD1.
           MOVE CUST-ADDR-LINE-2 TO ST-ADD2.
           STRING CUST-ADDR-LINE-3 DELIMITED BY ' '
                  ' ' DELIMITED BY SIZE
                  CUST-ADDR-STATE-CD DELIMITED BY ' '
                  ' ' DELIMITED BY SIZE
                  CUST-ADDR-COUNTRY-CD DELIMITED BY ' '
                  ' ' DELIMITED BY SIZE
                  CUST-ADDR-ZIP DELIMITED BY ' '
                  ' ' DELIMITED BY SIZE
                  INTO ST-ADD3
           END-STRING.

           MOVE ACCT-ID TO ST-ACCT-ID.
           MOVE ACCT-CURR-BAL TO ST-CURR-BAL.
           MOVE CUST-FICO-CREDIT-SCORE TO ST-FICO-SCORE.
           PERFORM 5200-WRITE-HTML-NMADBS THRU 5200-EXIT.

           WRITE FD-STMTFILE-REC FROM ST-LINE1.
           WRITE FD-STMTFILE-REC FROM ST-LINE2.
           WRITE FD-STMTFILE-REC FROM ST-LINE3.
           WRITE FD-STMTFILE-REC FROM ST-LINE4.
           WRITE FD-STMTFILE-REC FROM ST-LINE5.
           WRITE FD-STMTFILE-REC FROM ST-LINE6.
           WRITE FD-STMTFILE-REC FROM ST-LINE5.
           WRITE FD-STMTFILE-REC FROM ST-LINE7.
           WRITE FD-STMTFILE-REC FROM ST-LINE8.
           WRITE FD-STMTFILE-REC FROM ST-LINE9.
           WRITE FD-STMTFILE-REC FROM ST-LINE10.
           WRITE FD-STMTFILE-REC FROM ST-LINE11.
           WRITE FD-STMTFILE-REC FROM ST-LINE12.
           WRITE FD-STMTFILE-REC FROM ST-LINE13.
           WRITE FD-STMTFILE-REC FROM ST-LINE12.

           EXIT.
```

</details>
 



 
 
### 5100-WRITE-HTML-HEADER
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:506-553</code></span>
</div>
Gera o cabeçalho HTML do arquivo de saída, escrevendo uma série de linhas pré-formatadas que estabelecem a estrutura inicial da página. O parágrafo ativa indicadores específicos para cada linha de template HTML e escreve o registro correspondente no arquivo de saída, incluindo a inserção do ID da conta na linha de cabeçalho apropriada. Este processo prepara o documento HTML com tags de abertura, formatação e informações de identificação da conta.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET HTML-L01 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L02 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L03 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L04 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L05 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L06 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L07 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L08 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRS TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L10 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.

           MOVE ACCT-ID TO L11-ACCT.
           WRITE FD-HTMLFILE-REC FROM HTML-L11.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRS TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L15 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L16 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L17 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L18 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRS TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L22-35 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
```

</details>
 



 
 
### 5100-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:554-557</code></span>
</div>
Parágrafo de encerramento que marca o ponto final da execução do programa, permitindo que o controle retorne ao chamador ou ao sistema operacional de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.

      *---------------------------------------------------------------*
```

</details>
 



 
 
### 5200-WRITE-HTML-NMADBS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:558-670</code></span>
</div>
Parágrafo responsável por gerar e escrever registros HTML contendo informações de clientes do sistema de cartão de crédito. Formata dados de endereço (nome, rua, complemento) e informações básicas da conta (ID da conta, saldo atual e score FICO) em tags HTML com estilos CSS, estruturando a saída em linhas formatadas que são sequencialmente gravadas no arquivo HTML de destino através de operações STRING e WRITE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE ST-NAME TO L23-NAME.
           MOVE SPACES TO FD-HTMLFILE-REC
           STRING '<p style="font-size:16px">' DELIMITED BY '*'
                  L23-NAME DELIMITED BY '  '
                  '  ' DELIMITED BY SIZE
                  '</p>' DELIMITED BY '*'
                  INTO FD-HTMLFILE-REC
           END-STRING.
           WRITE FD-HTMLFILE-REC.
           MOVE SPACES TO HTML-ADDR-LN.
           STRING '<p>' DELIMITED BY '*'
                  ST-ADD1 DELIMITED BY '  '
                  '  ' DELIMITED BY SIZE
                  '</p>' DELIMITED BY '*'
                  INTO HTML-ADDR-LN
           END-STRING.
           WRITE FD-HTMLFILE-REC FROM HTML-ADDR-LN.
           MOVE SPACES TO HTML-ADDR-LN.
           STRING '<p>' DELIMITED BY '*'
                  ST-ADD2 DELIMITED BY '  '
                  '  ' DELIMITED BY SIZE
                  '</p>' DELIMITED BY '*'
                  INTO HTML-ADDR-LN
           END-STRING.
           WRITE FD-HTMLFILE-REC FROM HTML-ADDR-LN.
           MOVE SPACES TO HTML-ADDR-LN.
           STRING '<p>' DELIMITED BY '*'
                  ST-ADD3 DELIMITED BY '  '
                  '  ' DELIMITED BY SIZE
                  '</p>' DELIMITED BY '*'
                  INTO HTML-ADDR-LN
           END-STRING.
           WRITE FD-HTMLFILE-REC FROM HTML-ADDR-LN.

           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRS TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L30-42 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L31 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRS TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L22-35 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.

           MOVE SPACES TO HTML-BSIC-LN.
           STRING '<p>Account ID         : ' DELIMITED BY '*'
                  ST-ACCT-ID DELIMITED BY '*'
                  '</p>' DELIMITED BY '*'
                  INTO HTML-BSIC-LN
           END-STRING.
           WRITE FD-HTMLFILE-REC FROM HTML-BSIC-LN.
           MOVE SPACES TO HTML-BSIC-LN.
           STRING '<p>Current Balance    : ' DELIMITED BY '*'
                  ST-CURR-BAL DELIMITED BY '*'
                  '</p>' DELIMITED BY '*'
                  INTO HTML-BSIC-LN
           END-STRING.
           WRITE FD-HTMLFILE-REC FROM HTML-BSIC-LN.
           MOVE SPACES TO HTML-BSIC-LN.
           STRING '<p>FICO Score         : ' DELIMITED BY '*'
                  ST-FICO-SCORE DELIMITED BY '*'
                  '</p>' DELIMITED BY '*'
                  INTO HTML-BSIC-LN
           END-STRING.
           WRITE FD-HTMLFILE-REC FROM HTML-BSIC-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRS TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L30-42 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L43 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRS TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L47 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L48 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L50 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L51 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L53 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-L54 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           SET HTML-LTRE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
```

</details>
 



 
 
### 5200-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:671-674</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo que o controle retorne ao chamador ou ao sistema operacional de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.

      *---------------------------------------------------------------*
```

</details>
 



 
 
### 6000-WRITE-TRANS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:675-725</code></span>
</div>
Escreve os dados de uma transação em dois formatos de saída: um arquivo de extrato (statement) e um arquivo HTML. O parágrafo transfere o identificador, descrição e valor da transação para estruturas de dados intermediárias, grava o registro no arquivo de extrato e, em seguida, formata e escreve os mesmos dados em tags HTML (parágrafos) no arquivo HTML, com linhas de separação entre cada campo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE TRNX-ID TO ST-TRANID.
           MOVE TRNX-DESC TO ST-TRANDT.
           MOVE TRNX-AMT TO ST-TRANAMT.
           WRITE FD-STMTFILE-REC FROM ST-LINE14.

           SET HTML-LTRS TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.

           SET HTML-L58 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           MOVE SPACES TO HTML-TRAN-LN.
           STRING '<p>' DELIMITED BY '*'
                  ST-TRANID DELIMITED BY '*'
                  '</p>' DELIMITED BY '*'
                  INTO HTML-TRAN-LN
           END-STRING.
           WRITE FD-HTMLFILE-REC FROM HTML-TRAN-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.

           SET HTML-L61 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           MOVE SPACES TO HTML-TRAN-LN.
           STRING '<p>' DELIMITED BY '*'
                  ST-TRANDT DELIMITED BY '*'
                  '</p>' DELIMITED BY '*'
                  INTO HTML-TRAN-LN
           END-STRING.
           WRITE FD-HTMLFILE-REC FROM HTML-TRAN-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.

           SET HTML-L64 TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.
           MOVE SPACES TO HTML-TRAN-LN.
           STRING '<p>' DELIMITED BY '*'
                  ST-TRANAMT DELIMITED BY '*'
                  '</p>' DELIMITED BY '*'
                  INTO HTML-TRAN-LN
           END-STRING.
           WRITE FD-HTMLFILE-REC FROM HTML-TRAN-LN.
           SET HTML-LTDE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.

           SET HTML-LTRE TO TRUE.
           WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN.

           EXIT.

      *---------------------------------------------------------------*
```

</details>
 



 
 
### 8100-FILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:726-729</code></span>
</div>
Parágrafo de controle que direciona o fluxo de execução para a abertura do arquivo de transações. Funciona como um ponto de entrada centralizado para inicializar o acesso aos dados de transações do sistema de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
GO TO 8100-TRNXFILE-OPEN
           .
```

</details>
 



 
 
### 8100-TRNXFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:730-764</code></span>
</div>
Realiza a abertura e leitura inicial do arquivo de transações (TRNXFILE) através da chamada ao módulo CBSTM03B. O parágrafo executa a operação de open do arquivo, valida o código de retorno, e em seguida realiza a primeira leitura para obter o registro inicial de transação. Os dados do primeiro registro são movidos para a estrutura TRNX-RECORD, inicializa-se os contadores de registros e cartões, e transfere o controle para o início do processamento principal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'TRNXFILE' TO WS-M03B-DD.
           SET M03B-OPEN TO TRUE.
           MOVE ZERO TO WS-M03B-RC.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           IF WS-M03B-RC = '00' OR '04'
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING TRNXFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

           SET M03B-READ TO TRUE.
           MOVE SPACES TO WS-M03B-FLDT.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           IF WS-M03B-RC = '00' OR '04'
               CONTINUE
           ELSE
               DISPLAY 'ERROR READING TRNXFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

           MOVE WS-M03B-FLDT TO TRNX-RECORD.
           MOVE TRNX-CARD-NUM TO WS-SAVE-CARD.
           MOVE 1 TO CR-CNT.
           MOVE 0 TO TR-CNT.
           MOVE 'READTRNX' TO WS-FL-DD.
           GO TO 0000-START.
           EXIT.

      *---------------------------------------------------------------*
```

</details>
 



 
 
### 8200-XREFFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:765-782</code></span>
</div>
Parágrafo responsável pela abertura do arquivo XREFFILE através de uma chamada ao módulo CBSTM03B. Valida o código de retorno da operação, permitindo continuação apenas se o resultado for '00' (sucesso) ou '04' (aviso), caso contrário encerra o programa com erro. Após a abertura bem-sucedida, prepara o próximo arquivo (CUSTFILE) para processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'XREFFILE' TO WS-M03B-DD.
           SET M03B-OPEN TO TRUE.
           MOVE ZERO TO WS-M03B-RC.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           IF WS-M03B-RC = '00' OR '04'
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING XREFFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

           MOVE 'CUSTFILE' TO WS-FL-DD.
           GO TO 0000-START.
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 8300-CUSTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:783-800</code></span>
</div>
Abre o arquivo CUSTFILE através de uma chamada ao módulo CBSTM03B, validando o código de retorno e encerrando o programa em caso de erro. Após a abertura bem-sucedida, prepara a próxima operação com o arquivo ACCTFILE e retorna ao fluxo principal de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'CUSTFILE' TO WS-M03B-DD.
           SET M03B-OPEN TO TRUE.
           MOVE ZERO TO WS-M03B-RC.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           IF WS-M03B-RC = '00' OR '04'
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING CUSTFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

           MOVE 'ACCTFILE' TO WS-FL-DD.
           GO TO 0000-START.
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 8400-ACCTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:801-817</code></span>
</div>
Abre o arquivo de contas (ACCTFILE) através de uma chamada ao módulo CBSTM03B, validando o código de retorno para garantir a operação bem-sucedida. Caso o arquivo não seja aberto corretamente (códigos de retorno diferentes de '00' ou '04'), o programa exibe uma mensagem de erro e encerra a execução.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'ACCTFILE' TO WS-M03B-DD.
           SET M03B-OPEN TO TRUE.
           MOVE ZERO TO WS-M03B-RC.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           IF WS-M03B-RC = '00' OR '04'
               CONTINUE
           ELSE
               DISPLAY 'ERROR OPENING ACCTFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

           GO TO 1000-MAINLINE.
           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 8500-READTRNX-READ
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:818-848</code></span>
</div>
Parágrafo responsável pela leitura sequencial de registros de transações do arquivo TRNXFILE, agrupando-os por número de cartão de crédito e contabilizando a quantidade de transações por cartão. Para cada registro lido, valida se pertence ao mesmo cartão anterior; caso contrário, armazena a contagem de transações do cartão anterior e inicia um novo grupo. Invoca o módulo CBSTM03B para ler o próximo registro do arquivo, tratando os códigos de retorno (sucesso, fim de arquivo ou erro) e abortando o programa em caso de falha na leitura.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF WS-SAVE-CARD = TRNX-CARD-NUM
               ADD 1 TO TR-CNT
           ELSE
               MOVE TR-CNT TO WS-TRCT (CR-CNT)
               ADD 1 TO CR-CNT
               MOVE 1 TO TR-CNT
           END-IF.

           MOVE TRNX-CARD-NUM TO WS-CARD-NUM (CR-CNT).
           MOVE TRNX-ID TO WS-TRAN-NUM (CR-CNT, TR-CNT).
           MOVE TRNX-REST TO WS-TRAN-REST (CR-CNT, TR-CNT).
           MOVE TRNX-CARD-NUM TO WS-SAVE-CARD.

           MOVE 'TRNXFILE' TO WS-M03B-DD.
           SET M03B-READ TO TRUE.
           MOVE SPACES TO WS-M03B-FLDT.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           EVALUATE WS-M03B-RC
             WHEN '00'
               MOVE WS-M03B-FLDT TO TRNX-RECORD
               GO TO 8500-READTRNX-READ
             WHEN '10'
               GO TO 8599-EXIT
             WHEN OTHER
               DISPLAY 'ERROR READING TRNXFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-EVALUATE.
```

</details>
 



 
 
### 8599-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:849-855</code></span>
</div>
Parágrafo de encerramento que finaliza o processamento de transações, armazenando a contagem de registros processados e retornando ao ponto de início do programa para reinicialização do ciclo de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE TR-CNT TO WS-TRCT (CR-CNT).
           MOVE 'XREFFILE' TO WS-FL-DD.
           GO TO 0000-START.
           EXIT.

      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9100-TRNXFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:856-872</code></span>
</div>
Encerra o arquivo de transações (TRNXFILE) através da chamada ao módulo CBSTM03B, que gerencia operações de arquivo. O parágrafo valida o código de retorno e, em caso de erro (diferente de '00' ou '04'), exibe mensagens de diagnóstico e ativa o procedimento de encerramento anormal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'TRNXFILE' TO WS-M03B-DD.
           SET M03B-CLOSE TO TRUE.
           MOVE ZERO TO WS-M03B-RC.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           IF WS-M03B-RC = '00' OR '04'
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING TRNXFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

           EXIT.

      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9200-XREFFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:873-888</code></span>
</div>
Parágrafo responsável por encerrar o arquivo XREFFILE através da chamada do módulo CBSTM03B com a flag de fechamento ativada. Valida o código de retorno da operação e, em caso de erro (códigos diferentes de '00' ou '04'), exibe mensagens de diagnóstico e ativa o procedimento de encerramento anormal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'XREFFILE' TO WS-M03B-DD.
           SET M03B-CLOSE TO TRUE.
           MOVE ZERO TO WS-M03B-RC.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           IF WS-M03B-RC = '00' OR '04'
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING XREFFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9300-CUSTFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:889-904</code></span>
</div>
Parágrafo responsável por encerrar o arquivo de clientes (CUSTFILE) através de uma chamada ao módulo de gerenciamento de dados CBSTM03B. Valida o código de retorno da operação de fechamento e, em caso de erro (códigos diferentes de '00' ou '04'), exibe mensagens de diagnóstico e ativa o procedimento de encerramento anormal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'CUSTFILE' TO WS-M03B-DD.
           SET M03B-CLOSE TO TRUE.
           MOVE ZERO TO WS-M03B-RC.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           IF WS-M03B-RC = '00' OR '04'
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING CUSTFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

           EXIT.
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9400-ACCTFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:905-920</code></span>
</div>
Encerra a conexão com o arquivo de contas (ACCTFILE) através de uma chamada ao módulo CBSTM03B, passando os parâmetros necessários na área de trabalho WS-M03B-AREA. Valida o código de retorno esperado (00 ou 04) e, em caso de erro, exibe mensagens de diagnóstico antes de abortar o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 'ACCTFILE' TO WS-M03B-DD.
           SET M03B-CLOSE TO TRUE.
           MOVE ZERO TO WS-M03B-RC.
           CALL 'CBSTM03B' USING WS-M03B-AREA.

           IF WS-M03B-RC = '00' OR '04'
               CONTINUE
           ELSE
               DISPLAY 'ERROR CLOSING ACCTFILE'
               DISPLAY 'RETURN CODE: ' WS-M03B-RC
               PERFORM 9999-ABEND-PROGRAM
           END-IF.

           EXIT.
```

</details>
 



 
 
### 9999-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBSTM03A.CBL:921-923</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma anormal. Exibe uma mensagem de aviso e invoca a rotina de abend do COBOL (CEE3ABD) para interromper a execução com status de erro, utilizado em cenários de tratamento de exceções críticas ou validações que impedem a continuidade do processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY 'ABENDING PROGRAM'
           CALL 'CEE3ABD'.
```

</details>
 
 
 
 
 
 

 