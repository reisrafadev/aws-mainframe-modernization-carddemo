# CBTRN03C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:1-649</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que gera um relatório detalhado de transações de cartão de crédito, filtrando registros por intervalo de datas e enriquecendo os dados através de consultas em arquivos de referência (XREF, tipo de transação e categoria). O programa processa sequencialmente o arquivo de transações, agrupa dados por número de cartão, calcula totalizações por conta e gerais, e escreve o resultado formatado em arquivo de saída, utilizando lookups em arquivos indexados para obter informações complementares de cada transação.


 



## Diagrama
```mermaid
sequenceDiagram
    participant Program as "CBTRN03C"
    participant TransFile as "TRANSACT-FILE"
    participant ReptFile as "REPORT-FILE"
    participant CardXref as "XREF-FILE"
    participant TranType as "TRANTYPE-FILE"
    participant TranCatg as "TRANCATG-FILE"
    participant DateParm as "DATE-PARMS-FILE"

    Program->>TransFile: OPEN
    Program->>ReptFile: OPEN
    Program->>CardXref: OPEN
    Program->>TranType: OPEN
    Program->>TranCatg: OPEN
    Program->>DateParm: OPEN
    
    Program->>DateParm: READ date parameters
    DateParm-->>Program: WS-START-DATE, WS-END-DATE
    
    loop Until END-OF-FILE
        Program->>TransFile: GET NEXT transaction
        TransFile-->>Program: TRAN-RECORD
        
        alt Date within range
            Program->>CardXref: LOOKUP by TRAN-CARD-NUM
            CardXref-->>Program: Card reference data
            
            Program->>TranType: LOOKUP by TRAN-TYPE-CD
            TranType-->>Program: Transaction type data
            
            Program->>TranCatg: LOOKUP by TRAN-TYPE-CD and TRAN-CAT-CD
            TranCatg-->>Program: Transaction category data
            
            Program->>ReptFile: WRITE transaction report
            Program->>ReptFile: WRITE account totals
            Program->>ReptFile: WRITE page totals
            Program->>ReptFile: WRITE grand totals
        end
    end
```



## Referências
<div class="badges">

  <a href="/BATCH/REPTFILE" class="badge">REPTFILE</a>

  <a href="/COPYBOOK/CVTRA03Y" class="badge">CVTRA03Y</a>

  <a href="/COPYBOOK/CVTRA04Y" class="badge">CVTRA04Y</a>

  <a href="/BATCH/TRANCATG" class="badge">TRANCATG</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>

  <a href="/BATCH/TRANREPT" class="badge">TRANREPT</a>

  <a href="/COPYBOOK/CVTRA07Y" class="badge">CVTRA07Y</a>

  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:26-57</code></span>
</div>
A seção INPUT-OUTPUT define os arquivos utilizados pelo programa de processamento de transações de cartão de crédito. Configura cinco arquivos: TRANSACT-FILE (sequencial para leitura de transações), XREF-FILE (indexado para consulta rápida de referência cruzada de cartões), TRANTYPE-FILE (indexado para validação de tipos de transação), TRANCATG-FILE (indexado para categorização de transações) e REPORT-FILE (sequencial para geração de relatórios). Também inclui DATE-PARMS-FILE para parâmetros de data. Cada arquivo possui seu próprio status de operação para tratamento de erros e controle de acesso.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.                                                    
       FILE-CONTROL.                                                            
           SELECT TRANSACT-FILE ASSIGN TO TRANFILE                              
                  ORGANIZATION IS SEQUENTIAL                                    
                  FILE STATUS  IS TRANFILE-STATUS.                              
                                                                                
           SELECT XREF-FILE ASSIGN TO CARDXREF                                  
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-XREF-CARD-NUM                              
                  FILE STATUS  IS CARDXREF-STATUS.                              
                                                                                
           SELECT TRANTYPE-FILE ASSIGN TO TRANTYPE                              
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-TRAN-TYPE                                  
                  FILE STATUS  IS TRANTYPE-STATUS.                              
                                                                                
           SELECT TRANCATG-FILE ASSIGN TO TRANCATG                              
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS RANDOM                                        
                  RECORD KEY   IS FD-TRAN-CAT-KEY                               
                  FILE STATUS  IS TRANCATG-STATUS.                              
                                                                                
           SELECT REPORT-FILE ASSIGN TO TRANREPT                                
                  ORGANIZATION IS SEQUENTIAL                                    
                  FILE STATUS  IS TRANREPT-STATUS.                              
                                                                                
           SELECT DATE-PARMS-FILE ASSIGN TO DATEPARM                            
                  ORGANIZATION IS SEQUENTIAL                                    
                  FILE STATUS  IS DATEPARM-STATUS.                              
      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:59-87</code></span>
</div>
A seção FILE SECTION define as estruturas de dados para cinco arquivos utilizados no sistema de gerenciamento de cartões de crédito. O arquivo TRANSACT-FILE armazena registros de transações com dados da operação e timestamp de processamento. O arquivo XREF-FILE mantém uma referência cruzada entre números de cartão e dados associados. O arquivo TRANTYPE-FILE contém informações sobre tipos de transação com seus respectivos dados. O arquivo TRANCATG-FILE armazena categorias de transação indexadas por tipo e código de categoria. Os arquivos REPORT-FILE e DATE-PARMS-FILE são utilizados para saída de relatórios e parâmetros de data, respectivamente, suportando o processamento e geração de relatórios do sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.                                                            
       FD  TRANSACT-FILE.                                                       
       01 FD-TRANFILE-REC.                                                      
          05 FD-TRANS-DATA      PIC X(304).                                     
          05 FD-TRAN-PROC-TS    PIC X(26).                                      
          05 FD-FILLER          PIC X(20).                                      
                                                                                
       FD  XREF-FILE.                                                           
       01  FD-CARDXREF-REC.                                                     
           05 FD-XREF-CARD-NUM                  PIC X(16).                      
           05 FD-XREF-DATA                      PIC X(34).                      
                                                                                
       FD  TRANTYPE-FILE.                                                       
       01 FD-TRANTYPE-REC.                                                      
          05 FD-TRAN-TYPE       PIC X(02).                                      
          05 FD-TRAN-DATA       PIC X(58).                                      
                                                                                
       FD  TRANCATG-FILE.                                                       
       01 FD-TRAN-CAT-RECORD.                                                   
           05  FD-TRAN-CAT-KEY.                                                 
              10  FD-TRAN-TYPE-CD                         PIC X(02).            
              10  FD-TRAN-CAT-CD                          PIC 9(04).            
           05  FD-TRAN-CAT-DATA                           PIC X(54).            
                                                                                
       FD  REPORT-FILE.                                                         
       01 FD-REPTFILE-REC       PIC X(133).                                     
                                                                                
       FD  DATE-PARMS-FILE.                                                     
       01 FD-DATEPARM-REC       PIC X(80).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:87-157</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados utilizadas pelo programa de relatório de transações de cartão de crédito. Contém definições de status para múltiplos arquivos (transações, referência de cartões, tipos de transação, categorias e relatórios), variáveis de controle de relatório (contadores de linha, tamanho de página, totalizadores), parâmetros de data para filtros de período, e estruturas auxiliares para manipulação de I/O e conversão de dados binários. Essas variáveis suportam o processamento de transações, geração de relatórios paginados e cálculo de totalizações por conta e geral.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
                                      
                                                                                
       WORKING-STORAGE SECTION.                                                 
                                                                                
      *****************************************************************         
       COPY CVTRA05Y.                                                           
       01 TRANFILE-STATUS.                                                      
          05 TRANFILE-STAT1     PIC X.                                          
          05 TRANFILE-STAT2     PIC X.                                          
                                                                                
       COPY CVACT03Y.                                                           
       01  CARDXREF-STATUS.                                                     
           05  CARDXREF-STAT1      PIC X.                                       
           05  CARDXREF-STAT2      PIC X.                                       
                                                                                
       COPY CVTRA03Y.                                                           
       01  TRANTYPE-STATUS.                                                     
           05  TRANTYPE-STAT1      PIC X.                                       
           05  TRANTYPE-STAT2      PIC X.                                       
                                                                                
       COPY CVTRA04Y.                                                           
       01  TRANCATG-STATUS.                                                     
           05  TRANCATG-STAT1      PIC X.                                       
           05  TRANCATG-STAT2      PIC X.                                       
                                                                                
       COPY CVTRA07Y.                                                           
       01 TRANREPT-STATUS.                                                      
           05 REPTFILE-STAT1     PIC X.                                         
           05 REPTFILE-STAT2     PIC X.                                         
                                                                                
       01 DATEPARM-STATUS.                                                      
           05 DATEPARM-STAT1     PIC X.                                         
           05 DATEPARM-STAT2     PIC X.                                         
                                                                                
       01 WS-DATEPARM-RECORD.                                                   
           05 WS-START-DATE      PIC X(10).                                     
           05 FILLER             PIC X(01).                                     
           05 WS-END-DATE        PIC X(10).                                     
                                                                                
       01 WS-REPORT-VARS.                                                       
           05 WS-FIRST-TIME      PIC X      VALUE 'Y'.                          
           05 WS-LINE-COUNTER    PIC 9(09) COMP-3                               
                                            VALUE 0.                            
           05 WS-PAGE-SIZE       PIC 9(03) COMP-3                               
                                            VALUE 20.                           
           05 WS-BLANK-LINE      PIC X(133) VALUE SPACES.                       
           05 WS-PAGE-TOTAL      PIC S9(09)V99 VALUE 0.                         
           05 WS-ACCOUNT-TOTAL   PIC S9(09)V99 VALUE 0.                         
           05 WS-GRAND-TOTAL     PIC S9(09)V99 VALUE 0.                         
           05 WS-CURR-CARD-NUM   PIC X(16) VALUE SPACES.                        
                                                                                
       01 IO-STATUS.                                                            
          05 IO-STAT1           PIC X.                                          
          05 IO-STAT2           PIC X.                                          
       01 TWO-BYTES-BINARY      PIC 9(4) BINARY.                                
       01 TWO-BYTES-ALPHA REDEFINES TWO-BYTES-BINARY.                           
          05 TWO-BYTES-LEFT     PIC X.                                          
          05 TWO-BYTES-RIGHT    PIC X.                                          
       01 IO-STATUS-04.                                                         
          05 IO-STATUS-0401     PIC 9      VALUE 0.                             
          05 IO-STATUS-0403     PIC 999    VALUE 0.                             
                                                                                
       01 APPL-RESULT           PIC S9(9) COMP.                                 
          88 APPL-AOK                      VALUE 0.                             
          88 APPL-EOF                      VALUE 16.                            
                                                                                
       01 END-OF-FILE           PIC X(01)  VALUE 'N'.                           
       01 ABCODE                PIC S9(9) BINARY.                               
       01 TIMING                PIC S9(9) BINARY.                               
                                                                                
      *****************************************************************
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 9500-DATEPARM-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:605-625</code></span>
</div>
Encerra o arquivo de parâmetros de data (DATE-PARMS-FILE) e valida o status de fechamento. Define o código de resultado da aplicação (APPL-RESULT) como 0 em caso de sucesso ou 12 em caso de falha. Se o fechamento falhar, exibe uma mensagem de erro, registra o status de I/O e aborta o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE DATE-PARMS-FILE                                                
           IF  DATEPARM-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING DATE PARM FILE'                           
               MOVE DATEPARM-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.
```

</details>
 



 
 
### 9999-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:626-632</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma anormal (ABEND). Exibe uma mensagem de notificação, limpa o contador de timing e invoca a rotina de encerramento do COBOL runtime (CEE3ABD) com código de erro 999, simulando uma condição de falha crítica no sistema de gerenciamento de cartões de crédito.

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
 



 
 
### 0550-DATEPARM-READ
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:220-247</code></span>
</div>
Lê o arquivo de parâmetros de data (DATE-PARMS-FILE) e processa o status da operação, definindo o código de resultado da aplicação conforme o resultado obtido. Se a leitura for bem-sucedida, exibe o intervalo de datas de relatório; caso contrário, trata condições de fim de arquivo ou erros de I/O, acionando rotinas de diagnóstico e encerramento do programa quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ DATE-PARMS-FILE INTO WS-DATEPARM-RECORD                         
           EVALUATE DATEPARM-STATUS                                             
             WHEN '00'                                                          
                 MOVE 0 TO APPL-RESULT                                          
             WHEN '10'                                                          
                 MOVE 16 TO APPL-RESULT                                         
             WHEN OTHER                                                         
                 MOVE 12 TO APPL-RESULT                                         
           END-EVALUATE                                                         
                                                                                
           IF APPL-AOK                                                          
              DISPLAY 'Reporting from ' WS-START-DATE                           
                 ' to ' WS-END-DATE                                             
           ELSE                                                                 
              IF APPL-EOF                                                       
                 MOVE 'Y' TO END-OF-FILE                                        
              ELSE                                                              
                 DISPLAY 'ERROR READING DATEPARM FILE'                          
                 MOVE DATEPARM-STATUS TO IO-STATUS                              
                 PERFORM 9910-DISPLAY-IO-STATUS                                 
                 PERFORM 9999-ABEND-PROGRAM                                     
              END-IF                                                            
           .                                                                    
                                                                                
      *****************************************************************         
      * I/O ROUTINES TO ACCESS A KSDS, VSAM DATA SET...               *         
      *****************************************************************
```

</details>
 



 
 
### 1000-TRANFILE-GET-NEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:248-273</code></span>
</div>
Realiza a leitura do próximo registro do arquivo de transações (TRANSACT-FILE) e processa o status de I/O resultante. Avalia o código de status do arquivo para determinar se a leitura foi bem-sucedida (status '00'), se atingiu o fim do arquivo (status '10') ou se ocorreu um erro, acionando tratamento de erro apropriado com exibição de mensagens e encerramento do programa em caso de falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ TRANSACT-FILE INTO TRAN-RECORD.                                 
                                                                                
           EVALUATE TRANFILE-STATUS                                             
             WHEN '00'                                                          
                 MOVE 0 TO APPL-RESULT                                          
             WHEN '10'                                                          
                 MOVE 16 TO APPL-RESULT                                         
             WHEN OTHER                                                         
                 MOVE 12 TO APPL-RESULT                                         
           END-EVALUATE                                                         
                                                                                
           IF APPL-AOK                                                          
              CONTINUE                                                          
           ELSE                                                                 
              IF APPL-EOF                                                       
                 MOVE 'Y' TO END-OF-FILE                                        
              ELSE                                                              
                 DISPLAY 'ERROR READING TRANSACTION FILE'                       
                 MOVE TRANFILE-STATUS TO IO-STATUS                              
                 PERFORM 9910-DISPLAY-IO-STATUS                                 
                 PERFORM 9999-ABEND-PROGRAM                                     
              END-IF                                                            
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1100-WRITE-TRANSACTION-REPORT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:274-292</code></span>
</div>
Parágrafo responsável pela escrita de linhas de detalhe no relatório de transações. Controla a formatação do relatório através da detecção de primeira execução (inicializando cabeçalhos e datas), verificação de quebra de página (acionando totalizações e reescrita de cabeçalhos) e acumulação de totais por página e por conta. Cada transação é registrada com seus valores agregados aos totalizadores correspondentes antes da escrita do detalhe.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF WS-FIRST-TIME = 'Y'                                               
              MOVE 'N' TO WS-FIRST-TIME                                         
              MOVE WS-START-DATE TO REPT-START-DATE                             
              MOVE WS-END-DATE TO REPT-END-DATE                                 
              PERFORM 1120-WRITE-HEADERS                                        
           END-IF                                                               
                                                                                
           IF FUNCTION MOD(WS-LINE-COUNTER, WS-PAGE-SIZE) = 0                   
              PERFORM 1110-WRITE-PAGE-TOTALS                                    
              PERFORM 1120-WRITE-HEADERS                                        
           END-IF                                                               
                                                                                
           ADD TRAN-AMT TO WS-PAGE-TOTAL                                        
                           WS-ACCOUNT-TOTAL                                     
           PERFORM 1120-WRITE-DETAIL                                            
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1110-WRITE-PAGE-TOTALS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:293-305</code></span>
</div>
Escreve os totais acumulados da página no arquivo de relatório, transferindo o valor do total da página para o registro de saída, persistindo o registro formatado e reinicializando o acumulador de página para o próximo ciclo de processamento. Também incrementa o contador de linhas e escreve um cabeçalho de separação, mantendo o total geral atualizado para posterior consolidação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE WS-PAGE-TOTAL TO REPT-PAGE-TOTAL                                
           MOVE REPORT-PAGE-TOTALS TO FD-REPTFILE-REC                           
           PERFORM 1111-WRITE-REPORT-REC                                        
           ADD WS-PAGE-TOTAL TO WS-GRAND-TOTAL                                  
           MOVE 0 TO WS-PAGE-TOTAL                                              
           ADD 1 TO WS-LINE-COUNTER                                             
           MOVE TRANSACTION-HEADER-2 TO FD-REPTFILE-REC                         
           PERFORM 1111-WRITE-REPORT-REC                                        
           ADD 1 TO WS-LINE-COUNTER                                             
                                                                                
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1120-WRITE-ACCOUNT-TOTALS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:306-317</code></span>
</div>
Escreve os totais acumulados de uma conta no arquivo de relatório, transferindo o valor total para o registro de saída, gravando o registro formatado e reiniciando o acumulador. Em seguida, incrementa o contador de linhas e escreve um cabeçalho de transação para separar os dados de contas subsequentes.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE WS-ACCOUNT-TOTAL   TO REPT-ACCOUNT-TOTAL                        
           MOVE REPORT-ACCOUNT-TOTALS TO FD-REPTFILE-REC                        
           PERFORM 1111-WRITE-REPORT-REC                                        
           MOVE 0 TO WS-ACCOUNT-TOTAL                                           
           ADD 1 TO WS-LINE-COUNTER                                             
           MOVE TRANSACTION-HEADER-2 TO FD-REPTFILE-REC                         
           PERFORM 1111-WRITE-REPORT-REC                                        
           ADD 1 TO WS-LINE-COUNTER                                             
                                                                                
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1110-WRITE-GRAND-TOTALS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:318-323</code></span>
</div>
Parágrafo responsável por finalizar o relatório, transferindo o grand total acumulado para o registro de saída e gravando-o no arquivo de relatório através do procedimento de escrita padrão.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE WS-GRAND-TOTAL TO REPT-GRAND-TOTAL                              
           MOVE REPORT-GRAND-TOTALS TO FD-REPTFILE-REC                          
           PERFORM 1111-WRITE-REPORT-REC                                        
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1120-WRITE-HEADERS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:324-342</code></span>
</div>
Escreve os cabeçalhos do relatório no arquivo de saída, incluindo o nome do relatório, uma linha em branco e duas linhas de cabeçalho de transações. Incrementa o contador de linhas a cada escrita para controlar a paginação do relatório.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE REPORT-NAME-HEADER TO FD-REPTFILE-REC                           
           PERFORM 1111-WRITE-REPORT-REC                                        
           ADD 1 TO WS-LINE-COUNTER                                             
                                                                                
           MOVE WS-BLANK-LINE TO FD-REPTFILE-REC                                
           PERFORM 1111-WRITE-REPORT-REC                                        
           ADD 1 TO WS-LINE-COUNTER                                             
                                                                                
           MOVE TRANSACTION-HEADER-1 TO FD-REPTFILE-REC                         
           PERFORM 1111-WRITE-REPORT-REC                                        
           ADD 1 TO WS-LINE-COUNTER                                             
                                                                                
           MOVE TRANSACTION-HEADER-2 TO FD-REPTFILE-REC                         
           PERFORM 1111-WRITE-REPORT-REC                                        
           ADD 1 TO WS-LINE-COUNTER                                             
                                                                                
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1111-WRITE-REPORT-REC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:343-360</code></span>
</div>
Realiza a escrita de um registro no arquivo de relatório (FD-REPTFILE-REC), validando o status da operação de I/O. Caso a escrita seja bem-sucedida (status '00'), define o resultado da aplicação como sucesso; caso contrário, atribui um código de erro. Se a operação falhar, exibe uma mensagem de erro, captura o status de I/O e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WRITE FD-REPTFILE-REC                                                
           IF TRANREPT-STATUS = '00'                                            
              MOVE 0 TO APPL-RESULT                                             
           ELSE                                                                 
              MOVE 12 TO APPL-RESULT                                            
           END-IF                                                               
           IF APPL-AOK                                                          
              CONTINUE                                                          
           ELSE                                                                 
              DISPLAY 'ERROR WRITING REPTFILE'                                  
              MOVE TRANREPT-STATUS TO IO-STATUS                                 
              PERFORM 9910-DISPLAY-IO-STATUS                                    
              PERFORM 9999-ABEND-PROGRAM                                        
           END-IF                                                               
           EXIT.
```

</details>
 



 
 
### 1120-WRITE-DETAIL
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:361-375</code></span>
</div>
Parágrafo responsável por preparar e escrever um registro de detalhe de transação no arquivo de relatório. Inicializa a estrutura de dados do relatório, popula os campos com informações da transação (ID, conta, tipo, categoria, fonte e valor), e invoca a rotina de escrita do registro no arquivo de saída, incrementando o contador de linhas do relatório.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INITIALIZE TRANSACTION-DETAIL-REPORT                                 
           MOVE TRAN-ID TO TRAN-REPORT-TRANS-ID                                 
           MOVE XREF-ACCT-ID TO TRAN-REPORT-ACCOUNT-ID                          
           MOVE TRAN-TYPE-CD OF TRAN-RECORD TO TRAN-REPORT-TYPE-CD              
           MOVE TRAN-TYPE-DESC TO TRAN-REPORT-TYPE-DESC                         
           MOVE TRAN-CAT-CD OF TRAN-RECORD  TO TRAN-REPORT-CAT-CD               
           MOVE TRAN-CAT-TYPE-DESC TO TRAN-REPORT-CAT-DESC                      
           MOVE TRAN-SOURCE TO TRAN-REPORT-SOURCE                               
           MOVE TRAN-AMT TO TRAN-REPORT-AMT                                     
           MOVE TRANSACTION-DETAIL-REPORT TO FD-REPTFILE-REC                    
           PERFORM 1111-WRITE-REPORT-REC                                        
           ADD 1 TO WS-LINE-COUNTER                                             
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0000-TRANFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:376-393</code></span>
</div>
Abre o arquivo de transações (TRANSACT-FILE) para leitura e valida o status da operação. Se a abertura for bem-sucedida, define o código de resultado como 0; caso contrário, atribui o código 12 e executa rotinas de tratamento de erro, incluindo exibição do status de I/O e encerramento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT TRANSACT-FILE                                             
           IF TRANFILE-STATUS = '00'                                            
              MOVE 0 TO APPL-RESULT                                             
           ELSE                                                                 
              MOVE 12 TO APPL-RESULT                                            
           END-IF                                                               
           IF APPL-AOK                                                          
              CONTINUE                                                          
           ELSE                                                                 
              DISPLAY 'ERROR OPENING TRANFILE'                                  
              MOVE TRANFILE-STATUS TO IO-STATUS                                 
              PERFORM 9910-DISPLAY-IO-STATUS                                    
              PERFORM 9999-ABEND-PROGRAM                                        
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0100-REPTFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:394-411</code></span>
</div>
Abre o arquivo de relatório (REPORT-FILE) em modo de saída, validando o status da operação. Se a abertura for bem-sucedida, define o código de resultado da aplicação como 0; caso contrário, atribui o código 12 e executa rotinas de tratamento de erro, incluindo exibição do status de I/O e encerramento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN OUTPUT REPORT-FILE                                              
           IF TRANREPT-STATUS = '00'                                            
              MOVE 0 TO APPL-RESULT                                             
           ELSE                                                                 
              MOVE 12 TO APPL-RESULT                                            
           END-IF                                                               
           IF APPL-AOK                                                          
              CONTINUE                                                          
           ELSE                                                                 
              DISPLAY 'ERROR OPENING REPTFILE'                                  
              MOVE TRANREPT-STATUS TO IO-STATUS                                 
              PERFORM 9910-DISPLAY-IO-STATUS                                    
              PERFORM 9999-ABEND-PROGRAM                                        
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0200-CARDXREF-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:412-429</code></span>
</div>
Abre o arquivo de referência cruzada (XREF-FILE) para leitura e valida o status da operação. Se a abertura for bem-sucedida (status '00'), define o resultado da aplicação como sucesso; caso contrário, registra o erro e encerra o programa com uma mensagem de diagnóstico.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT XREF-FILE                                                 
           IF  CARDXREF-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING CROSS REF FILE'                           
               MOVE CARDXREF-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0300-TRANTYPE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:430-447</code></span>
</div>
Abre o arquivo TRANTYPE-FILE para leitura e valida o status da operação. Define o código de resultado da aplicação como 0 em caso de sucesso ou 12 em caso de falha, exibindo mensagens de erro e encerrando o programa se a abertura falhar.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT TRANTYPE-FILE                                             
           IF  TRANTYPE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING TRANSACTION TYPE FILE'                    
               MOVE TRANTYPE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0400-TRANCATG-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:448-465</code></span>
</div>
Realiza a abertura do arquivo de categorias de transações (TRANCATG-FILE) em modo de leitura, validando o status da operação. Define o código de resultado da aplicação como 0 em caso de sucesso ou 12 em caso de falha, e executa tratamento de erro com exibição de mensagem e encerramento do programa se a abertura falhar.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT TRANCATG-FILE                                             
           IF  TRANCATG-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING TRANSACTION CATG FILE'                    
               MOVE TRANCATG-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0500-DATEPARM-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:466-483</code></span>
</div>
Abre o arquivo de parâmetros de data (DATE-PARMS-FILE) e valida o status da operação. Define o código de resultado da aplicação como 0 em caso de sucesso ou 12 em caso de falha, exibindo mensagens de erro e encerrando o programa se a abertura não for bem-sucedida.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT DATE-PARMS-FILE                                           
           IF  DATEPARM-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING DATE PARM FILE'                           
               MOVE DATEPARM-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1500-A-LOOKUP-XREF
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:484-493</code></span>
</div>
Realiza a leitura do arquivo de referência cruzada (XREF-FILE) para obter informações associadas a um número de cartão. Em caso de número de cartão inválido, exibe mensagem de erro, define o status de I/O como 23 e encerra o programa com tratamento de erro.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ XREF-FILE INTO CARD-XREF-RECORD                                 
              INVALID KEY                                                       
                 DISPLAY 'INVALID CARD NUMBER : '  FD-XREF-CARD-NUM             
                 MOVE 23 TO IO-STATUS                                           
                 PERFORM 9910-DISPLAY-IO-STATUS                                 
                 PERFORM 9999-ABEND-PROGRAM                                     
           END-READ                                                             
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1500-B-LOOKUP-TRANTYPE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:494-503</code></span>
</div>
Realiza a busca de um tipo de transação no arquivo TRANTYPE-FILE, recuperando o registro correspondente para a variável TRAN-TYPE-RECORD. Em caso de chave inválida, exibe mensagem de erro, registra o status de I/O e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ TRANTYPE-FILE INTO TRAN-TYPE-RECORD                             
              INVALID KEY                                                       
                 DISPLAY 'INVALID TRANSACTION TYPE : '  FD-TRAN-TYPE            
                 MOVE 23 TO IO-STATUS                                           
                 PERFORM 9910-DISPLAY-IO-STATUS                                 
                 PERFORM 9999-ABEND-PROGRAM                                     
           END-READ                                                             
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 1500-C-LOOKUP-TRANCATG
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:504-513</code></span>
</div>
Realiza a leitura de um registro de categoria de transação do arquivo TRANCATG-FILE utilizando a chave FD-TRAN-CAT-KEY. Em caso de chave inválida, exibe uma mensagem de erro, define o status de I/O como 23 e encerra o programa após exibir o status de erro.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ TRANCATG-FILE INTO TRAN-CAT-RECORD                              
              INVALID KEY                                                       
                 DISPLAY 'INVALID TRAN CATG KEY : '  FD-TRAN-CAT-KEY            
                 MOVE 23 TO IO-STATUS                                           
                 PERFORM 9910-DISPLAY-IO-STATUS                                 
                 PERFORM 9999-ABEND-PROGRAM                                     
           END-READ                                                             
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9000-TRANFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:514-531</code></span>
</div>
Encerra o arquivo de transações (TRANSACT-FILE) e valida o status de fechamento. Se o fechamento for bem-sucedido (status '00'), define o código de resultado da aplicação como sucesso; caso contrário, atribui um código de erro. Em caso de falha, exibe uma mensagem de erro com o status I/O e interrompe a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.                                    
           CLOSE TRANSACT-FILE                                                  
           IF TRANFILE-STATUS = '00'                                            
              SUBTRACT APPL-RESULT FROM APPL-RESULT                             
           ELSE                                                                 
              ADD 12 TO ZERO GIVING APPL-RESULT                                 
           END-IF                                                               
           IF APPL-AOK                                                          
              CONTINUE                                                          
           ELSE                                                                 
              DISPLAY 'ERROR CLOSING POSTED TRANSACTION FILE'                   
              MOVE TRANFILE-STATUS TO IO-STATUS                                 
              PERFORM 9910-DISPLAY-IO-STATUS                                    
              PERFORM 9999-ABEND-PROGRAM                                        
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9100-REPTFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:532-550</code></span>
</div>
Parágrafo responsável por encerrar o arquivo de relatório (REPORT-FILE) de forma segura. Verifica o status da operação de fechamento e, em caso de sucesso, define o código de resultado da aplicação como zero; caso contrário, atribui o código 12 para indicar erro. Se a operação falhar, exibe mensagem de erro, registra o status de I/O e ativa o procedimento de encerramento anormal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.                                    
           CLOSE REPORT-FILE                                                    
           IF TRANREPT-STATUS = '00'                                            
              SUBTRACT APPL-RESULT FROM APPL-RESULT                             
           ELSE                                                                 
              ADD 12 TO ZERO GIVING APPL-RESULT                                 
           END-IF                                                               
           IF APPL-AOK                                                          
              CONTINUE                                                          
           ELSE                                                                 
              DISPLAY 'ERROR CLOSING REPORT FILE'                               
              MOVE TRANREPT-STATUS TO IO-STATUS                                 
              PERFORM 9910-DISPLAY-IO-STATUS                                    
              PERFORM 9999-ABEND-PROGRAM                                        
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9200-CARDXREF-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:551-568</code></span>
</div>
Encerra o arquivo de referência cruzada (XREF-FILE) e valida o status de fechamento. Define o código de resultado da aplicação como 0 em caso de sucesso (status '00') ou 12 em caso de falha, exibindo mensagem de erro e acionando rotina de encerramento anormal se o fechamento não for bem-sucedido.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE XREF-FILE                                                      
           IF  CARDXREF-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING CROSS REF FILE'                           
               MOVE CARDXREF-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9300-TRANTYPE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:569-586</code></span>
</div>
Encerra o arquivo de tipos de transação (TRANTYPE-FILE) e valida o status de fechamento. Define o código de resultado da aplicação (APPL-RESULT) como 0 em caso de sucesso ou 12 em caso de falha. Se o fechamento falhar, exibe uma mensagem de erro, registra o status de I/O e aborta o programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE TRANTYPE-FILE                                                  
           IF  TRANTYPE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING TRANSACTION TYPE FILE'                    
               MOVE TRANTYPE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9400-TRANCATG-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:587-604</code></span>
</div>
Encerra o arquivo de categorias de transações (TRANCATG-FILE) e valida o status de fechamento. Define o código de resultado da aplicação como 0 em caso de sucesso ou 12 em caso de falha, exibindo mensagens de erro e acionando o encerramento do programa se o fechamento não for bem-sucedido.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           CLOSE TRANCATG-FILE                                                  
           IF  TRANCATG-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING TRANSACTION CATG FILE'                    
               MOVE TRANCATG-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9910-DISPLAY-IO-STATUS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBTRN03C.cbl:633-649</code></span>
</div>
Exibe o status de operações de arquivo (FILE STATUS) em formato padronizado. O parágrafo valida se o status é numérico e, caso contrário ou quando o primeiro dígito for '9', converte o segundo dígito para formato binário de dois bytes antes da exibição. Para status válidos, formata a saída com zeros à esquerda, garantindo uma apresentação consistente das condições de erro ou sucesso nas operações de I/O.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF IO-STATUS NOT NUMERIC                                             
              OR IO-STAT1 = '9'                                                 
              MOVE IO-STAT1 TO IO-STATUS-04(1:1)                                
              MOVE 0 TO TWO-BYTES-BINARY                                        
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
 
 
 
 
 
 

 