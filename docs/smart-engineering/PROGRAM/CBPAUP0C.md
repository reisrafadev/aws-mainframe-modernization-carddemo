# CBPAUP0C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:1-386</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch IMS que processa a limpeza de mensagens de autorização pendentes expiradas do banco de dados CardDemo. O programa lê registros de resumo de autorização, valida cada detalhe de autorização contra um período de expiração configurável, e deleta os registros que ultrapassaram o limite de dias especificado, ajustando os contadores de aprovação e declínio conforme necessário. Implementa checkpoints periódicos para recuperação em caso de falha e fornece relatórios detalhados de processamento ao término da execução.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CIPAUDTY" class="badge">CIPAUDTY</a>

  <a href="/COPYBOOK/CIPAUSMY" class="badge">CIPAUSMY</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:26-26</code></span>
</div>
Seção de configuração do programa COBOL que define os parâmetros e características do ambiente de execução, incluindo especificações de arquivos, dispositivos de entrada/saída e outras configurações necessárias para o funcionamento da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
CONFIGURATION SECTION.
```

</details>
 
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:26-31</code></span>
</div>
Seção responsável pela definição e controle dos arquivos utilizados pelo programa. Estabelece as associações entre os arquivos lógicos do COBOL e os recursos físicos do sistema operacional, permitindo o acesso e manipulação de dados persistidos em disco ou outros dispositivos de armazenamento durante a execução do programa de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
      *
      *----------------------------------------------------------------*
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:34-37</code></span>
</div>
Seção de declaração de arquivos que define as estruturas de dados associadas aos arquivos utilizados pelo programa, incluindo registros de entrada e saída necessários para o processamento de operações do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       FILE SECTION.
      *
      *----------------------------------------------------------------*
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:37-123</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis de controle e estruturas de dados utilizadas pelo programa de processamento de autorizações pendentes. Contém contadores para rastreamento de registros processados, flags de controle de fluxo (fim de arquivo, erro, qualificação para exclusão), variáveis de data para cálculo de expiração de autorizações, e configurações de integração com IMS (PSB, PCB, códigos de retorno). Inclui também estruturas de dados para segmentos IMS de resumo e detalhes de autorizações pendentes, além de parâmetros de entrada como dias de expiração, frequência de checkpoint e flag de debug.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.
      *----------------------------------------------------------------*
       01 WS-VARIABLES.
         05 WS-PGMNAME                 PIC X(08) VALUE 'CBPAUP0C'.
         05 CURRENT-DATE               PIC 9(06).
         05 CURRENT-YYDDD              PIC 9(05).
         05 WS-AUTH-DATE               PIC 9(05).
         05 WS-EXPIRY-DAYS             PIC S9(4) COMP.
         05 WS-DAY-DIFF                PIC S9(4) COMP.
         05 IDX                        PIC S9(4) COMP.
         05 WS-CURR-APP-ID             PIC 9(11).
      *
         05 WS-NO-CHKP                 PIC  9(8) VALUE 0.
         05 WS-AUTH-SMRY-PROC-CNT      PIC  9(8) VALUE 0.
         05 WS-TOT-REC-WRITTEN         PIC S9(8) COMP VALUE 0.
         05 WS-NO-SUMRY-READ           PIC S9(8) COMP VALUE 0.
         05 WS-NO-SUMRY-DELETED        PIC S9(8) COMP VALUE 0.
         05 WS-NO-DTL-READ             PIC S9(8) COMP VALUE 0.
         05 WS-NO-DTL-DELETED          PIC S9(8) COMP VALUE 0.
      *
         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.
           88 ERR-FLG-ON                         VALUE 'Y'.
           88 ERR-FLG-OFF                        VALUE 'N'.
         05 WS-END-OF-AUTHDB-FLAG      PIC X(01) VALUE 'N'.
           88 END-OF-AUTHDB                      VALUE 'Y'.
           88 NOT-END-OF-AUTHDB                  VALUE 'N'.
         05 WS-MORE-AUTHS-FLAG         PIC X(01) VALUE 'N'.
           88 MORE-AUTHS                         VALUE 'Y'.
           88 NO-MORE-AUTHS                      VALUE 'N'.
         05 WS-QUALIFY-DELETE-FLAG     PIC X(01) VALUE 'N'.
           88 QUALIFIED-FOR-DELETE               VALUE 'Y'.
           88 NOT-QUALIFIED-FOR-DELETE           VALUE 'N'.
         05 WS-INFILE-STATUS           PIC X(02) VALUE SPACES.
         05 WS-CUSTID-STATUS           PIC X(02) VALUE SPACES.
            88 END-OF-FILE                       VALUE '10'.
      *
         05 WK-CHKPT-ID.
            10  FILLER              PIC  X(04) VALUE 'RMAD'.
            10  WK-CHKPT-ID-CTR     PIC  9(04) VALUE ZEROES.
      *
       01 WS-IMS-VARIABLES.
          05 PSB-NAME                        PIC X(8) VALUE 'PSBPAUTB'.
          05 PCB-OFFSET.
             10 PAUT-PCB-NUM                 PIC S9(4) COMP VALUE +2.
          05 IMS-RETURN-CODE                 PIC X(02).
             88 STATUS-OK                    VALUE '  ', 'FW'.
             88 SEGMENT-NOT-FOUND            VALUE 'GE'.
             88 DUPLICATE-SEGMENT-FOUND      VALUE 'II'.
             88 WRONG-PARENTAGE              VALUE 'GP'.
             88 END-OF-DB                    VALUE 'GB'.
             88 DATABASE-UNAVAILABLE         VALUE 'BA'.
             88 PSB-SCHEDULED-MORE-THAN-ONCE VALUE 'TC'.
             88 COULD-NOT-SCHEDULE-PSB       VALUE 'TE'.
             88 RETRY-CONDITION              VALUE 'BA', 'FH', 'TE'.
          05 WS-IMS-PSB-SCHD-FLG             PIC X(1).
             88  IMS-PSB-SCHD                VALUE 'Y'.
             88  IMS-PSB-NOT-SCHD            VALUE 'N'.

      *
       01 PRM-INFO.
          05 P-EXPIRY-DAYS          PIC 9(02).
          05 FILLER                 PIC X(01).
          05 P-CHKP-FREQ            PIC X(05).
          05 FILLER                 PIC X(01).
          05 P-CHKP-DIS-FREQ        PIC X(05).
          05 FILLER                 PIC X(01).
          05 P-DEBUG-FLAG           PIC X(01).
             88 DEBUG-ON            VALUE 'Y'.
             88 DEBUG-OFF           VALUE 'N'.
          05 FILLER                 PIC X(01).
      *
      *
      *----------------------------------------------------------------*
      *  IMS SEGMENT LAYOUT
      *----------------------------------------------------------------*

      *- PENDING AUTHORIZATION SUMMARY SEGMENT - ROOT
       01 PENDING-AUTH-SUMMARY.
       COPY CIPAUSMY.

      *- PENDING AUTHORIZATION DETAILS SEGMENT - CHILD
       01 PENDING-AUTH-DETAILS.
       COPY CIPAUDTY.

      *
      *----------------------------------------------------------------*
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:123-130</code></span>
</div>
A seção de ligação que define as máscaras de PCB (Program Communication Block) utilizadas para comunicação entre programas e o banco de dados IMS. Contém as estruturas de controle necessárias para gerenciar a interação com o subsistema de I/O e com outros programas no ambiente mainframe, permitindo a passagem de parâmetros e dados entre componentes da aplicação de gerenciamento de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       LINKAGE SECTION.
      *----------------------------------------------------------------*
      * PCB MASKS FOLLOW
       01 IO-PCB-MASK               PIC X.
       01 PGM-PCB-MASK              PIC X.
      *
      *----------------------------------------------------------------*
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### PGM-PCB-MASK
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:134-136</code></span>
</div>
Parágrafo responsável pelo mascaramento e formatação de dados de PCB (Program Communication Block) para apresentação segura em interfaces de usuário, garantindo que informações sensíveis sejam adequadamente ocultadas ou transformadas conforme as regras de negócio do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*
      *
```

</details>
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:137-183</code></span>
</div>
Parágrafo principal que orquestra o processamento em lote de autorizações de cartão de crédito expiradas. Inicializa o programa e itera através de registros de resumo de autorização, localizando e deletando detalhes de autorização expirados enquanto mantém contadores de processamento. Implementa checkpoints periódicos baseados em frequência configurável e deleta registros de resumo sem autorizações aprovadas. Ao final, exibe estatísticas consolidadas de leitura e exclusão de registros processados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*
           PERFORM 1000-INITIALIZE                THRU 1000-EXIT
      *
           PERFORM 2000-FIND-NEXT-AUTH-SUMMARY    THRU 2000-EXIT

           PERFORM UNTIL ERR-FLG-ON OR END-OF-AUTHDB

              PERFORM 3000-FIND-NEXT-AUTH-DTL     THRU 3000-EXIT

              PERFORM UNTIL NO-MORE-AUTHS
                 PERFORM 4000-CHECK-IF-EXPIRED    THRU 4000-EXIT

                 IF QUALIFIED-FOR-DELETE
                    PERFORM 5000-DELETE-AUTH-DTL  THRU 5000-EXIT
                 END-IF

                 PERFORM 3000-FIND-NEXT-AUTH-DTL  THRU 3000-EXIT
              END-PERFORM

              IF PA-APPROVED-AUTH-CNT <= 0 AND PA-APPROVED-AUTH-CNT <= 0
                 PERFORM 6000-DELETE-AUTH-SUMMARY THRU 6000-EXIT
              END-IF

              IF WS-AUTH-SMRY-PROC-CNT > P-CHKP-FREQ
                 PERFORM 9000-TAKE-CHECKPOINT     THRU 9000-EXIT

                 MOVE 0                         TO WS-AUTH-SMRY-PROC-CNT
              END-IF
              PERFORM 2000-FIND-NEXT-AUTH-SUMMARY THRU 2000-EXIT

           END-PERFORM
      *
           PERFORM 9000-TAKE-CHECKPOINT           THRU 9000-EXIT
      *
           DISPLAY ' '
           DISPLAY '*-------------------------------------*'
           DISPLAY '# TOTAL SUMMARY READ  :' WS-NO-SUMRY-READ
           DISPLAY '# SUMMARY REC DELETED :' WS-NO-SUMRY-DELETED
           DISPLAY '# TOTAL DETAILS READ  :' WS-NO-DTL-READ
           DISPLAY '# DETAILS REC DELETED :' WS-NO-DTL-DELETED
           DISPLAY '*-------------------------------------*'
           DISPLAY ' '
      *
           GOBACK.
      *
      *----------------------------------------------------------------*
```

</details>
 



 
 
### 1000-INITIALIZE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:184-212</code></span>
</div>
Inicializa o programa CBPAUP0C capturando a data/hora do sistema e os parâmetros de entrada (SYSIN), exibindo informações de startup. Valida e estabelece valores padrão para os parâmetros de configuração: dias de expiração (padrão 5), frequência de checkpoint (padrão 5), frequência de exibição de checkpoint (padrão 10) e flag de debug, garantindo que o programa possua valores válidos para sua execução.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*
      *
           ACCEPT CURRENT-DATE     FROM DATE
           ACCEPT CURRENT-YYDDD    FROM DAY

           ACCEPT PRM-INFO FROM SYSIN
           DISPLAY 'STARTING PROGRAM CBPAUP0C::'
           DISPLAY '*-------------------------------------*'
           DISPLAY 'CBPAUP0C PARM RECEIVED :' PRM-INFO
           DISPLAY 'TODAYS DATE            :' CURRENT-YYDDD
           DISPLAY ' '

           IF P-EXPIRY-DAYS IS NUMERIC
              MOVE P-EXPIRY-DAYS     TO WS-EXPIRY-DAYS
           ELSE
              MOVE 5                 TO WS-EXPIRY-DAYS
           END-IF
           IF P-CHKP-FREQ = SPACES OR 0 OR LOW-VALUES
              MOVE 5                 TO P-CHKP-FREQ
           END-IF
           IF P-CHKP-DIS-FREQ = SPACES OR 0 OR LOW-VALUES
              MOVE 10                TO P-CHKP-DIS-FREQ
           END-IF
           IF P-DEBUG-FLAG NOT = 'Y'
              MOVE 'N'               TO P-DEBUG-FLAG
           END-IF
           .
      *
```

</details>
 



 
 
### 1000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:213-216</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada da divisão PROCEDURE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
      *
      *----------------------------------------------------------------*
```

</details>
 



 
 
### 2000-FIND-NEXT-AUTH-SUMMARY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:217-243</code></span>
</div>
Realiza a leitura sequencial do próximo registro de resumo de autorização do banco de dados IMS/DLI, utilizando a operação GN (Get Next) no segmento PAUTSUM0. Processa o status da operação, incrementando contadores de leitura e registros processados em caso de sucesso, definindo flags de controle de fim de dados quando apropriado, e acionando rotina de encerramento anormal em caso de erro na leitura.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*
      *
            IF DEBUG-ON
               DISPLAY 'DEBUG: AUTH SMRY READ : ' WS-NO-SUMRY-READ
            END-IF

            EXEC DLI GN USING PCB(PAUT-PCB-NUM)
                 SEGMENT (PAUTSUM0)
                 INTO (PENDING-AUTH-SUMMARY)
            END-EXEC

            EVALUATE DIBSTAT
               WHEN '  '
                    SET NOT-END-OF-AUTHDB TO TRUE
                    ADD 1                 TO WS-NO-SUMRY-READ
                    ADD 1                 TO WS-AUTH-SMRY-PROC-CNT
                    MOVE PA-ACCT-ID       TO WS-CURR-APP-ID
               WHEN 'GB'
                    SET END-OF-AUTHDB     TO TRUE
               WHEN OTHER
                    DISPLAY 'AUTH SUMMARY READ FAILED  :' DIBSTAT
                    DISPLAY 'SUMMARY READ BEFORE ABEND :'
                                                        WS-NO-SUMRY-READ
                    PERFORM 9999-ABEND
            END-EVALUATE
            .
```

</details>
 



 
 
### 2000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:244-248</code></span>
</div>
Parágrafo de encerramento que marca o ponto de saída do programa, permitindo o retorno controlado do fluxo de execução para o chamador ou finalizando a execução do programa de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
      *
      *
      *----------------------------------------------------------------*
```

</details>
 



 
 
### 3000-FIND-NEXT-AUTH-DTL
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:249-273</code></span>
</div>
Realiza a leitura sequencial do próximo registro de detalhe de autorização (PAUTDTL1) do banco de dados IMS/DLI, utilizando a operação GNP (Get Next Parent) para navegar pela hierarquia de segmentos. Avalia o status da operação (DIBSTAT) para determinar se há mais registros disponíveis, incrementa o contador de leituras em caso de sucesso, ou encerra o programa com ABEND em caso de erro, exibindo informações de diagnóstico incluindo o ID da conta e a quantidade de registros lidos antes da falha.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*
      *
            IF DEBUG-ON
               DISPLAY 'DEBUG: AUTH DTL READ : ' WS-NO-DTL-READ
            END-IF

            EXEC DLI GNP USING PCB(PAUT-PCB-NUM)
                 SEGMENT (PAUTDTL1)
                 INTO (PENDING-AUTH-DETAILS)
            END-EXEC
            EVALUATE DIBSTAT
               WHEN '  '
                    SET MORE-AUTHS       TO TRUE
                    ADD 1                TO WS-NO-DTL-READ
               WHEN 'GE'
               WHEN 'GB'
                    SET NO-MORE-AUTHS    TO TRUE
               WHEN OTHER
                    DISPLAY 'AUTH DETAIL READ FAILED  :' DIBSTAT
                    DISPLAY 'SUMMARY AUTH APP ID      :' PA-ACCT-ID
                    DISPLAY 'DETAIL READ BEFORE ABEND :' WS-NO-DTL-READ
                    PERFORM 9999-ABEND
            END-EVALUATE
            .
```

</details>
 



 
 
### 3000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:274-277</code></span>
</div>
Parágrafo de encerramento do programa que finaliza a execução da divisão PROCEDURE, retornando o controle ao sistema operacional ou ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
      *
      *----------------------------------------------------------------*
```

</details>
 



 
 
### 4000-CHECK-IF-EXPIRED
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:278-299</code></span>
</div>
Verifica se uma transação de autorização expirou comparando a diferença de dias entre a data atual e a data de autorização com o período de validade configurado. Caso expirada, marca o registro para exclusão e ajusta os contadores e valores acumulados de transações aprovadas ou recusadas conforme o código de resposta da autorização.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*
      *
            COMPUTE WS-AUTH-DATE = 99999 - PA-AUTH-DATE-9C

            COMPUTE WS-DAY-DIFF = CURRENT-YYDDD - WS-AUTH-DATE

            IF WS-DAY-DIFF >= WS-EXPIRY-DAYS
               SET QUALIFIED-FOR-DELETE       TO TRUE

               IF PA-AUTH-RESP-CODE = '00'
                  SUBTRACT 1                  FROM PA-APPROVED-AUTH-CNT
                  SUBTRACT PA-APPROVED-AMT    FROM PA-APPROVED-AUTH-AMT
               ELSE
                  SUBTRACT 1                  FROM PA-DECLINED-AUTH-CNT
                  SUBTRACT PA-TRANSACTION-AMT FROM PA-DECLINED-AUTH-AMT
               END-IF
            ELSE
               SET NOT-QUALIFIED-FOR-DELETE   TO TRUE
            END-IF

            .
```

</details>
 



 
 
### 4000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:300-303</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada e ordenada da divisão PROCEDURE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
      *
      *----------------------------------------------------------------*
```

</details>
 



 
 
### 5000-DELETE-AUTH-DTL
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:304-324</code></span>
</div>
Realiza a exclusão de um registro de detalhe de autorização pendente do banco de dados IMS através de uma operação DLI DLET. O parágrafo valida o status da operação e incrementa um contador de registros deletados em caso de sucesso, ou dispara um ABEND se a exclusão falhar, com exibição de mensagens de erro para diagnóstico.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*
      *
            IF DEBUG-ON
               DISPLAY 'DEBUG: AUTH DTL DLET : ' PA-ACCT-ID
            END-IF

            EXEC DLI DLET USING PCB(PAUT-PCB-NUM)
                 SEGMENT (PAUTDTL1)
                 FROM (PENDING-AUTH-DETAILS)
            END-EXEC

            IF DIBSTAT = SPACES
               ADD 1                     TO WS-NO-DTL-DELETED
            ELSE
               DISPLAY 'AUTH DETAIL DELETE FAILED :' DIBSTAT
               DISPLAY 'AUTH APP ID               :' PA-ACCT-ID
               PERFORM 9999-ABEND
            END-IF

            .
```

</details>
 



 
 
### 5000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:325-328</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada e ordenada da lógica de processamento principal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
      *
      *----------------------------------------------------------------*
```

</details>
 



 
 
### 6000-DELETE-AUTH-SUMMARY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:329-348</code></span>
</div>
Realiza a exclusão de um registro de resumo de autorização pendente do banco de dados IMS através de uma operação DLI (Data Language Interface). O parágrafo valida o status da operação e incrementa um contador de registros deletados em caso de sucesso, ou dispara um encerramento anormal (ABEND) se a exclusão falhar. Inclui suporte a debug para rastreamento de operações.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*
      *
            IF DEBUG-ON
               DISPLAY 'DEBUG: AUTH SMRY DLET : ' PA-ACCT-ID
            END-IF

            EXEC DLI DLET USING PCB(PAUT-PCB-NUM)
                 SEGMENT (PAUTSUM0)
                 FROM (PENDING-AUTH-SUMMARY)
            END-EXEC

            IF DIBSTAT = SPACES
               ADD 1                     TO WS-NO-SUMRY-DELETED
            ELSE
               DISPLAY 'AUTH SUMMARY DELETE FAILED :' DIBSTAT
               DISPLAY 'AUTH APP ID                :' PA-ACCT-ID
               PERFORM 9999-ABEND
            END-IF
            .
```

</details>
 



 
 
### 6000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:349-352</code></span>
</div>
Parágrafo de encerramento do programa que marca o ponto de saída da divisão PROCEDURE, permitindo o término controlado da execução do programa CardDemo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
      *
      *----------------------------------------------------------------*
```

</details>
 



 
 
### 9000-TAKE-CHECKPOINT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:353-373</code></span>
</div>
Executa um checkpoint (ponto de recuperação) no IMS DLI para persistir o estado de processamento durante a leitura de registros de autorização. Valida o status da operação e incrementa um contador de checkpoints, exibindo mensagens de sucesso ou falha com informações de diagnóstico (contagem de registros e ID da aplicação). Em caso de erro, ativa o procedimento de encerramento anormal (ABEND).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*
      *
           EXEC DLI CHKP ID(WK-CHKPT-ID)
           END-EXEC
      *
           IF DIBSTAT = SPACES
              ADD 1                      TO WS-NO-CHKP
              IF WS-NO-CHKP >= P-CHKP-DIS-FREQ
                 MOVE 0                  TO WS-NO-CHKP
                 DISPLAY 'CHKP SUCCESS: AUTH COUNT - ' WS-NO-SUMRY-READ
                      ', APP ID - ' WS-CURR-APP-ID
              END-IF
           ELSE
              DISPLAY 'CHKP FAILED: DIBSTAT - ' DIBSTAT
                      ', REC COUNT - ' WS-NO-SUMRY-READ
                      ', APP ID - ' WS-CURR-APP-ID
              PERFORM 9999-ABEND
           END-IF
      *
            .
```

</details>
 



 
 
### 9000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:374-377</code></span>
</div>
Parágrafo de encerramento do programa que finaliza a execução da divisão PROCEDURE, retornando o controle ao sistema operacional ou ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
      *
      *----------------------------------------------------------------*
```

</details>
 



 
 
### 9999-ABEND
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:378-385</code></span>
</div>
Parágrafo responsável pelo encerramento anormal do programa CBPAUP0C. Define o código de retorno como 16 e retorna o controle ao programa chamador, sinalizando uma condição de erro crítico no processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*
      *
           DISPLAY 'CBPAUP0C ABENDING ...'

           MOVE 16 TO RETURN-CODE
           GOBACK.
      *
```

</details>
 



 
 
### 9999-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0C.cbl:386-387</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada e ordenada da lógica de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.
```

</details>
 
 
 
 
 
 

 