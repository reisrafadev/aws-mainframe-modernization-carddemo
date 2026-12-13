# DBUNLDGS
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:1-366</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que realiza a extração e descarregamento de dados de autorização de cartão de crédito do banco de dados IMS. O programa lê segmentos de resumo de autorização pendente (PAUTSUM0) e seus segmentos filhos de detalhes (PAUTDTL1), processando registros com base em critérios de expiração e gerando estatísticas de processamento. Implementa checkpoints periódicos para recuperação em caso de falha e mantém contadores de registros lidos, deletados e escritos durante o ciclo de descarregamento.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/PAUTBPCB" class="badge">PAUTBPCB</a>

  <a href="/COPYBOOK/CIPAUSMY" class="badge">CIPAUSMY</a>

  <a href="/COPYBOOK/PASFLPCB" class="badge">PASFLPCB</a>

  <a href="/COPYBOOK/IMSFUNCS" class="badge">IMSFUNCS</a>

  <a href="/COPYBOOK/PADFLPCB" class="badge">PADFLPCB</a>

  <a href="/COPYBOOK/CIPAUDTY" class="badge">CIPAUDTY</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:21-23</code></span>
</div>
Seção de configuração do programa COBOL que define os parâmetros e características do ambiente de execução, incluindo especificações de arquivos, dispositivos de entrada/saída e outras configurações necessárias para o funcionamento da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       CONFIGURATION SECTION.                                           00060000
                                                                        00070000
```

</details>
 
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:23-38</code></span>
</div>
Seção de configuração de entrada e saída que define as associações entre arquivos lógicos e dispositivos físicos. Embora as definições de arquivo estejam comentadas, esta seção estabelece a estrutura para potencial manipulação de arquivos sequenciais (OPFILE1 e OPFILE2) com monitoramento de status de operação, permitindo que o programa processe dados de entrada e gere saídas em arquivos externos conforme necessário para a simulação do sistema de gerenciamento de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       INPUT-OUTPUT SECTION.                                            00080000
       FILE-CONTROL.                                                    00090000
      *    SELECT OPFILE1 ASSIGN TO OUTFIL1                             00100000
      *    ORGANIZATION IS SEQUENTIAL                                   00110000
      *    ACCESS MODE  IS SEQUENTIAL                                   00120000
      *    FILE STATUS IS WS-OUTFL1-STATUS.                             00130000
                                                                        00140000
      *                                                                 00150000
      *    SELECT OPFILE2 ASSIGN TO OUTFIL2                             00160000
      *    ORGANIZATION IS SEQUENTIAL                                   00170000
      *    ACCESS MODE  IS SEQUENTIAL                                   00180000
      *    FILE STATUS IS WS-OUTFL2-STATUS.                             00190000
                                                                        00200000
      *                                                                 00210000
      *----------------------------------------------------------------*00220000
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:42-50</code></span>
</div>
A seção de definição de arquivos que declara as estruturas de registros para operações de entrada/saída. Embora atualmente comentada, esta seção estava originalmente configurada para processar dois arquivos: um arquivo simples com registros de 100 caracteres e um arquivo hierárquico contendo segmentos raiz com chave numérica e registros de segmentos filhos de até 200 caracteres. Esta estrutura reflete a arquitetura típica de sistemas legados de cartão de crédito que utilizam arquivos sequenciais e hierárquicos para armazenar dados de transações e relacionamentos de clientes.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.                                                    00260000
      *FD OPFILE1.                                                      00270000
      *01 OPFIL1-REC                    PIC X(100).                     00280000
      *FD OPFILE2.                                                      00290000
      *01 OPFIL2-REC.                                                   00300000
      *   05 ROOT-SEG-KEY               PIC S9(11) COMP-3.              00310000
      *   05 CHILD-SEG-REC              PIC X(200).                     00320000
      *                                                                 00330000
      *----------------------------------------------------------------*00340000
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:50-150</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados e variáveis utilizadas pelo programa IMSUNLOD para processar autorizações pendentes de cartão de crédito. Contém registros de entrada/saída para manipulação de segmentos IMS (root e child), variáveis de controle para contagem de registros processados, flags de status para gerenciamento de fluxo de dados, e estruturas para interação com o banco de dados IMS, incluindo códigos de retorno e parâmetros de configuração como frequência de checkpoint e dias de expiração de autorização.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.                                         00350000
      *----------------------------------------------------------------*00360000
       01 OPFIL1-REC                    PIC X(100).                     00361000
       01 OPFIL2-REC.                                                   00362000
          05 ROOT-SEG-KEY               PIC S9(11) COMP-3.              00363000
          05 CHILD-SEG-REC              PIC X(200).                     00364000
       01 WS-VARIABLES.                                                 00370000
         05 WS-PGMNAME                 PIC X(08) VALUE 'IMSUNLOD'.      00380000
         05 CURRENT-DATE               PIC 9(06).                       00390000
         05 CURRENT-YYDDD              PIC 9(05).                       00400000
         05 WS-AUTH-DATE               PIC 9(05).                       00410000
         05 WS-EXPIRY-DAYS             PIC S9(4) COMP.                  00420000
         05 WS-DAY-DIFF                PIC S9(4) COMP.                  00430000
         05 IDX                        PIC S9(4) COMP.                  00440000
         05 WS-CURR-APP-ID             PIC 9(11).                       00450000
      *                                                                 00460000
         05 WS-NO-CHKP                 PIC  9(8) VALUE 0.               00470000
         05 WS-AUTH-SMRY-PROC-CNT      PIC  9(8) VALUE 0.               00480000
         05 WS-TOT-REC-WRITTEN         PIC S9(8) COMP VALUE 0.          00490000
         05 WS-NO-SUMRY-READ           PIC S9(8) COMP VALUE 0.          00500000
         05 WS-NO-SUMRY-DELETED        PIC S9(8) COMP VALUE 0.          00510000
         05 WS-NO-DTL-READ             PIC S9(8) COMP VALUE 0.          00520000
         05 WS-NO-DTL-DELETED          PIC S9(8) COMP VALUE 0.          00530000
      *                                                                 00540000
         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.             00550000
           88 ERR-FLG-ON                         VALUE 'Y'.             00560000
           88 ERR-FLG-OFF                        VALUE 'N'.             00570000
         05 WS-END-OF-AUTHDB-FLAG      PIC X(01) VALUE 'N'.             00580000
           88 END-OF-AUTHDB                      VALUE 'Y'.             00590000
           88 NOT-END-OF-AUTHDB                  VALUE 'N'.             00600000
         05 WS-MORE-AUTHS-FLAG         PIC X(01) VALUE 'N'.             00610000
           88 MORE-AUTHS                         VALUE 'Y'.             00620000
           88 NO-MORE-AUTHS                      VALUE 'N'.             00630000
         05 WS-END-OF-ROOT-SEG         PIC X(01) VALUE SPACES.          00640000
         05 WS-END-OF-CHILD-SEG        PIC X(01) VALUE SPACES.          00650000
         05 WS-INFILE-STATUS           PIC X(02) VALUE SPACES.          00660000
         05 WS-OUTFL1-STATUS           PIC X(02) VALUE SPACES.          00670000
         05 WS-OUTFL2-STATUS           PIC X(02) VALUE SPACES.          00680000
         05 WS-CUSTID-STATUS           PIC X(02) VALUE SPACES.          00690000
            88 END-OF-FILE                       VALUE '10'.            00700000
      *                                                                 00710000
         05 WK-CHKPT-ID.                                                00720000
            10  FILLER              PIC  X(04) VALUE 'RMAD'.            00730000
            10  WK-CHKPT-ID-CTR     PIC  9(04) VALUE ZEROES.            00740000
      *                                                                 00750000
       01 WS-IMS-VARIABLES.                                             00760000
      *   05 PSB-NAME                        PIC X(8) VALUE 'IMSUNLOD'. 00770000
      *   05 PCB-OFFSET.                                                00780000
      *      10 PAUT-PCB-NUM                 PIC S9(4) COMP VALUE +2.   00790000
          05 IMS-RETURN-CODE                 PIC X(02).                 00800000
             88 STATUS-OK                    VALUE '  ', 'FW'.          00810000
             88 SEGMENT-NOT-FOUND            VALUE 'GE'.                00820000
             88 DUPLICATE-SEGMENT-FOUND      VALUE 'II'.                00830000
             88 WRONG-PARENTAGE              VALUE 'GP'.                00840000
             88 END-OF-DB                    VALUE 'GB'.                00850000
             88 DATABASE-UNAVAILABLE         VALUE 'BA'.                00860000
             88 PSB-SCHEDULED-MORE-THAN-ONCE VALUE 'TC'.                00870000
             88 COULD-NOT-SCHEDULE-PSB       VALUE 'TE'.                00880000
             88 RETRY-CONDITION              VALUE 'BA', 'FH', 'TE'.    00890000
          05 WS-IMS-PSB-SCHD-FLG             PIC X(1).                  00900000
             88  IMS-PSB-SCHD                VALUE 'Y'.                 00910000
             88  IMS-PSB-NOT-SCHD            VALUE 'N'.                 00920000
                                                                        00930000
      *                                                                 00940000
       01 ROOT-UNQUAL-SSA.                                              00950000
          05 FILLER                 PIC X(08) VALUE 'PAUTSUM0'.         00960000
          05 FILLER                 PIC X(01) VALUE ' '.                00970000
      *                                                                 00980000
       01 CHILD-UNQUAL-SSA.                                             00990000
          05 FILLER                 PIC X(08) VALUE 'PAUTDTL1'.         01000000
          05 FILLER                 PIC X(01) VALUE ' '.                01010000
      *                                                                 01020000
       01 PRM-INFO.                                                     01030000
          05 P-EXPIRY-DAYS          PIC 9(02).                          01040000
          05 FILLER                 PIC X(01).                          01050000
          05 P-CHKP-FREQ            PIC X(05).                          01060000
          05 FILLER                 PIC X(01).                          01070000
          05 P-CHKP-DIS-FREQ        PIC X(05).                          01080000
          05 FILLER                 PIC X(01).                          01090000
          05 P-DEBUG-FLAG           PIC X(01).                          01100000
             88 DEBUG-ON            VALUE 'Y'.                          01110000
             88 DEBUG-OFF           VALUE 'N'.                          01120000
          05 FILLER                 PIC X(01).                          01130000
      *                                                                 01140000
      *                                                                 01150000
       COPY IMSFUNCS.                                                   01160000
      *----------------------------------------------------------------*01170000
      *  IMS SEGMENT LAYOUT                                             01180000
      *----------------------------------------------------------------*01190000
                                                                        01200000
      *- PENDING AUTHORIZATION SUMMARY SEGMENT - ROOT                   01210000
       01 PENDING-AUTH-SUMMARY.                                         01220000
       COPY CIPAUSMY.                                                   01230000
                                                                        01240000
      *- PENDING AUTHORIZATION DETAILS SEGMENT - CHILD                  01250000
       01 PENDING-AUTH-DETAILS.                                         01260000
       COPY CIPAUDTY.                                                   01270000
                                                                        01280000
      *                                                                 01290000
      *----------------------------------------------------------------*01300000
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:150-158</code></span>
</div>
A seção de ligação que define as máscaras de PCB (Program Communication Blocks) necessárias para comunicação com o banco de dados IMS. Inclui as estruturas de controle para acesso às bases de dados de autorização (PAUTBPCB), saldo de conta (PASFLPCB) e limite de débito (PADFLPCB), permitindo que o programa interaja com múltiplas bases de dados do sistema de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       LINKAGE SECTION.                                                 01310000
      *----------------------------------------------------------------*01320000
      * PCB MASKS FOLLOW                                                01330000
        COPY PAUTBPCB.                                                  01340000
        COPY PASFLPCB.                                                  01341000
        COPY PADFLPCB.                                                  01342000
      *                                                                 01350000
      *----------------------------------------------------------------*01360000
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### PADFLPCB
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:162-164</code></span>
</div>
Parágrafo de procedimento que faz parte da divisão PROCEDURE do programa CardDemo. Serve como ponto de entrada ou seção de processamento dentro da lógica de gerenciamento do sistema de cartão de crédito, organizando o fluxo de controle e operações relacionadas ao domínio de negócio da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*01390000
      *                                                                 01400000
```

</details>
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:165-167</code></span>
</div>
Parágrafo de entrada do programa que define o ponto de acesso DLI (Data Language Interface) para integração com o banco de dados IMS. Estabelece os PCBs (Program Communication Blocks) necessários para comunicação com as áreas de autenticação e status do sistema, permitindo que o programa COBOL interaja com o ambiente de banco de dados mainframe através da interface DLI/IMS.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ENTRY 'DLITCBL'                 USING PAUTBPCB              01420000
                                                  PASFLPCB              01421000
```

</details>
 



 
 
### 1000-INITIALIZE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:183-212</code></span>
</div>
Parágrafo de inicialização que captura a data e hora do sistema, exibindo informações de início da execução do programa DBUNLDGS. O parágrafo obtém a data atual do sistema operacional e a apresenta em formato legível para fins de logging e auditoria. Inclui estrutura comentada para abertura de arquivos de saída com tratamento de erros, permitindo fácil ativação quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*01580000
      *                                                                 01590000
           ACCEPT CURRENT-DATE     FROM DATE                            01600000
           ACCEPT CURRENT-YYDDD    FROM DAY                             01610000
                                                                        01620000
      *    ACCEPT PRM-INFO FROM SYSIN                                   01630000
           DISPLAY 'STARTING PROGRAM DBUNLDGS::'                        01640000
           DISPLAY '*-------------------------------------*'            01650000
           DISPLAY 'TODAYS DATE            :' CURRENT-DATE              01660000
           DISPLAY ' '                                                  01670000
                                                                        01680000
           .                                                            01690000
      *    OPEN OUTPUT OPFILE1                                          01700000
      *    IF WS-OUTFL1-STATUS =  SPACES OR '00'                        01710000
      *       CONTINUE                                                  01720000
      *    ELSE                                                         01730000
      *       DISPLAY 'ERROR IN OPENING OPFILE1:' WS-OUTFL1-STATUS      01740000
      *       PERFORM 9999-ABEND                                        01750000
      *    END-IF                                                       01760000
      *                                                                 01770000
      *    OPEN OUTPUT OPFILE2                                          01780000
      *    IF WS-OUTFL2-STATUS =  SPACES OR '00'                        01790000
      *       CONTINUE                                                  01800000
      *    ELSE                                                         01810000
      *       DISPLAY 'ERROR IN OPENING OPFILE2:' WS-OUTFL2-STATUS      01820000
      *       PERFORM 9999-ABEND                                        01830000
      *    END-IF.                                                      01840000
      *                                                                 01850000
      *                                                                 01860000
```

</details>
 



 
 
### 1000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:213-216</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada da divisão PROCEDURE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       01880000
      *                                                                 01890000
      *----------------------------------------------------------------*01900000
```

</details>
 



 
 
### 2000-FIND-NEXT-AUTH-SUMMARY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:217-225</code></span>
</div>
Parágrafo responsável por recuperar o próximo registro de resumo de autorizações pendentes do banco de dados IMS. Inicializa o status do PCB (Program Communication Block) e executa uma chamada DLI (Data Language Interface) para obter o segmento raiz da estrutura de dados de autorizações pendentes, preparando as informações para processamento subsequente no fluxo de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*01920000
      *                                                                 01930000
      *     DISPLAY 'IN 2000 READ ROOT SEGMENT PARA'                    01940002
      *              PAUT-PCB-STATUS                                    01950000
            INITIALIZE PAUT-PCB-STATUS                                  01960000
            CALL 'CBLTDLI'            USING  FUNC-GN                    01970000
                                        PAUTBPCB                        01980000
                                        PENDING-AUTH-SUMMARY            01990000
```

</details>
 



 
 
### ROOT-UNQUAL-SSA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:226-258</code></span>
</div>
Parágrafo responsável pelo processamento do segmento raiz da hierarquia IMS após a chamada ao banco de dados de autorização. Valida o status da operação PCB e, em caso de sucesso, incrementa contadores de leitura, inicializa estruturas de dados e inicia o processamento dos segmentos filhos através de chamadas GSAM. Trata condições de erro específicas (status 'GB' indica fim de dados) e executa rotina de encerramento anormal em caso de falhas inesperadas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*     DISPLAY ' *******************************'                  02010002
      *     DISPLAY ' AFTER THE ROOT SEG IMS CALL    '                  02020002
      *     DISPLAY 'SEG LEVEL: ' PAUT-SEG-LEVEL                        02030002
      *     DISPLAY 'PCB STATU: ' PAUT-PCB-STATUS                       02040002
      *     DISPLAY 'SEG NAME   : ' PAUT-SEG-NAME                       02050002
      *     DISPLAY ' *******************************'                  02060000
               IF PAUT-PCB-STATUS = SPACES                              02070000
      *             SET NOT-END-OF-AUTHDB TO TRUE                       02080000
                    ADD 1                 TO WS-NO-SUMRY-READ           02090000
                    ADD 1                 TO WS-AUTH-SMRY-PROC-CNT      02100000
                    MOVE PENDING-AUTH-SUMMARY TO OPFIL1-REC             02110000
                    INITIALIZE ROOT-SEG-KEY                             02120000
                    INITIALIZE CHILD-SEG-REC                            02130000
                    MOVE PA-ACCT-ID           TO ROOT-SEG-KEY           02140000
      *             DISPLAY 'WRITING FIRST FILE'                        02150000
                    IF PA-ACCT-ID IS NUMERIC                            02160000
      *             WRITE OPFIL1-REC                                    02170000
                    PERFORM 3100-INSERT-PARENT-SEG-GSAM THRU 3100-EXIT  02171000
                    INITIALIZE WS-END-OF-CHILD-SEG                      02180000
                    PERFORM 3000-FIND-NEXT-AUTH-DTL THRU 3000-EXIT      02190000
                    UNTIL  WS-END-OF-CHILD-SEG='Y'                      02200000
                    END-IF                                              02210000
               END-IF                                                   02220000
               IF PAUT-PCB-STATUS = 'GB'                                02230000
                    SET END-OF-AUTHDB     TO TRUE                       02240000
                    MOVE 'Y' TO WS-END-OF-ROOT-SEG                      02250000
               END-IF                                                   02260000
               IF PAUT-PCB-STATUS NOT EQUAL TO  SPACES AND 'GB'         02270000
                  DISPLAY 'AUTH SUM  GN FAILED  :' PAUT-PCB-STATUS      02280000
                  DISPLAY 'KEY FEEDBACK AREA    :' PAUT-KEYFB           02290000
                    PERFORM 9999-ABEND                                  02300000
            .                                                           02310000
```

</details>
 



 
 
### 2000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:259-263</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada da divisão PROCEDURE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02330000
      *                                                                 02340000
      *                                                                 02350000
      *----------------------------------------------------------------*02360000
```

</details>
 



 
 
### 3000-FIND-NEXT-AUTH-DTL
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:264-270</code></span>
</div>
Recupera o próximo segmento filho de detalhes de autorização pendente do banco de dados hierárquico IMS através de uma chamada ao TDLi (Transaction Data Language Interface), utilizando a função GNP (Get Next within Parent) para navegar sequencialmente pelos registros de autorização associados ao segmento pai.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*02380000
      *                                                                 02390000
      *     DISPLAY 'IN 3000 READ CHILD SEGMENT PARA'                   02400002
            CALL 'CBLTDLI'            USING  FUNC-GNP                   02410000
                                        PAUTBPCB                        02420000
                                        PENDING-AUTH-DETAILS            02430000
```

</details>
 



 
 
### CHILD-UNQUAL-SSA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:271-296</code></span>
</div>
Processa o resultado da chamada IMS para recuperação de segmentos filhos de autorizações pendentes. Valida o status retornado pelo PCB (Program Communication Block): se bem-sucedido, incrementa contadores de processamento e insere o registro do segmento filho no GSAM; se retornar "GE" (fim de dados), marca o fim da leitura de segmentos filhos; caso contrário, registra erro e aborta o programa. Reinicializa o status do PCB ao final para a próxima operação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*        DISPLAY '***************************'                    02450002
      *        DISPLAY ' AFTER CHILD SEG IMS CALL  '                    02460002
      *        DISPLAY 'PCB STATU: ' PAUT-PCB-STATUS                    02470002
      *        DISPLAY 'SEG NAME   : ' PAUT-SEG-NAME                    02480002
      *        DISPLAY '***************************'                    02490002
               IF PAUT-PCB-STATUS = SPACES                              02500000
                    SET MORE-AUTHS       TO TRUE                        02510000
                    ADD 1                 TO WS-NO-SUMRY-READ           02520000
                    ADD 1                 TO WS-AUTH-SMRY-PROC-CNT      02530000
                    MOVE PENDING-AUTH-DETAILS TO CHILD-SEG-REC          02540000
      *             WRITE OPFIL2-REC                                    02550000
                    PERFORM 3200-INSERT-CHILD-SEG-GSAM THRU 3200-EXIT   02551000
               END-IF                                                   02560000
               IF PAUT-PCB-STATUS = 'GE'                                02570000
      *             SET NO-MORE-AUTHS    TO TRUE                        02580000
                    MOVE 'Y' TO WS-END-OF-CHILD-SEG                     02590000
                    DISPLAY 'CHILD SEG FLAG GE : '                      02600000
                             WS-END-OF-CHILD-SEG                        02610000
               END-IF                                                   02620000
               IF PAUT-PCB-STATUS NOT EQUAL TO  SPACES AND 'GE'         02630000
                  DISPLAY 'GNP CALL FAILED  :' PAUT-PCB-STATUS          02640000
                  DISPLAY 'KFB AREA IN CHILD:' PAUT-KEYFB               02650000
                    PERFORM 9999-ABEND                                  02660000
               END-IF.                                                  02670000
               INITIALIZE PAUT-PCB-STATUS.                              02680000
```

</details>
 



 
 
### 3000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:297-300</code></span>
</div>
Parágrafo de encerramento que finaliza a execução do programa, retornando o controle ao ambiente de chamada ou encerrando a aplicação de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02700000
      *                                                                 02710000
      *----------------------------------------------------------------*02710100
```

</details>
 



 
 
### 3100-INSERT-PARENT-SEG-GSAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:301-304</code></span>
</div>
Parágrafo responsável por inserir um segmento pai na base de dados através da interface GSAM (Generalized Sequential Access Method) utilizando a chamada CBLTDLI. Executa a operação de inserção (ISRT) no PCB (Program Communication Block) designado, integrando-se ao fluxo de persistência de dados hierárquicos do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*     DISPLAY 'IN 3100 INSERT-PARENT-SEG-GSAM'                    02710302
            CALL 'CBLTDLI'       USING  FUNC-ISRT                       02710400
                                        PASFLPCB                        02710500
```

</details>
 



 
 
### PENDING-AUTH-SUMMARY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:305-316</code></span>
</div>
Parágrafo responsável por validar o status da operação GSAM (Generalized Sequential Access Method) após a chamada IMS ao segmento pai. Verifica se o status retornado está vazio (sucesso) e, em caso de erro, exibe mensagens de diagnóstico contendo o código de status e a área de chave (KEYFB) antes de encerrar o programa com ABEND.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*        DISPLAY '***************************'                    02710802
      *        DISPLAY ' AFTER PARENT GSAM IMS CALL'                    02710902
      *        DISPLAY ' PASFL-DBDNAME : ' PASFL-DBDNAME                02711002
      *        DISPLAY ' PASFL-PCB-PROCOPT : ' PASFL-PCB-PROCOPT        02711102
      *        DISPLAY 'PCB STATUS: ' PASFL-PCB-STATUS                  02711202
      *        DISPLAY '***************************'                    02711302
               IF PASFL-PCB-STATUS NOT EQUAL TO SPACES                  02711401
                  DISPLAY 'GSAM PARENT FAIL :' PASFL-PCB-STATUS         02711501
                  DISPLAY 'KFB AREA IN GSAM:' PASFL-KEYFB               02711601
                  PERFORM 9999-ABEND                                    02711701
               END-IF.                                                  02711801
```

</details>
 



 
 
### 3100-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:317-319</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo que o controle retorne ao chamador ou finalize a aplicação de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02713000
      *----------------------------------------------------------------*02720000
```

</details>
 



 
 
### 3200-INSERT-CHILD-SEG-GSAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:320-323</code></span>
</div>
Parágrafo responsável por inserir um segmento filho na base de dados IMS através da chamada ao serviço CBLTDLI com a função ISRT (Insert). Utiliza o PCB (Program Communication Block) PADFLPCB para estabelecer a comunicação com o banco de dados, permitindo a persistência de novos registros de segmentos filhos na hierarquia de dados do sistema de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*     DISPLAY 'IN 3200 INSERT-CHILD-SEG-GSAM'                     02721102
            CALL 'CBLTDLI'       USING  FUNC-ISRT                       02721200
                                        PADFLPCB                        02721300
```

</details>
 



 
 
### PENDING-AUTH-DETAILS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:324-335</code></span>
</div>
Parágrafo responsável por validar o status da chamada GSAM (Generalized Sequential Access Method) ao IMS após a execução de operações com o banco de dados. Verifica se o status do PCB (Program Communication Block) retornou com sucesso; caso contrário, exibe mensagens de erro contendo o código de status e a área de chave do GSAM, e aciona o procedimento de encerramento anormal (ABEND) para interromper a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*        DISPLAY '***************************'                    02721502
      *        DISPLAY ' AFTER CHILD GSAM IMS CALL'                     02721602
      *        DISPLAY 'PADFL-DBDNAME : ' PADFL-DBDNAME                 02721702
      *        DISPLAY 'PCB STATUS: ' PADFL-PCB-STATUS                  02721802
      *        DISPLAY 'PADFL-PCB-PROCOPT : ' PADFL-PCB-PROCOPT         02721902
      *        DISPLAY '***************************'                    02722002
               IF PADFL-PCB-STATUS NOT EQUAL TO SPACES                  02722101
                  DISPLAY 'GSAM PARENT FAIL :' PADFL-PCB-STATUS         02722201
                  DISPLAY 'KFB AREA IN GSAM:' PADFL-KEYFB               02722301
                  PERFORM 9999-ABEND                                    02722401
               END-IF.                                                  02722501
```

</details>
 



 
 
### 3200-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:336-338</code></span>
</div>
Parágrafo de encerramento que marca o ponto final da execução do programa, permitindo que o controle retorne ao chamador ou ao sistema operacional de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02723000
      *----------------------------------------------------------------*02724000
```

</details>
 



 
 
### 4000-FILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:339-354</code></span>
</div>
Parágrafo responsável pelo encerramento de arquivos de saída. Exibe mensagem de status indicando o início do processo de fechamento e contém lógica comentada para validar o status de fechamento de dois arquivos de output (OPFILE1 e OPFILE2), exibindo mensagens de erro caso o fechamento não seja bem-sucedido.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY 'CLOSING THE FILE'.                                 02740000
      *     CLOSE OPFILE1.                                              02750000
      *                                                                 02760000
      *     IF WS-OUTFL1-STATUS =  SPACES OR '00'                       02770000
      *      CONTINUE                                                   02780000
      *     ELSE                                                        02790000
      *      DISPLAY 'ERROR IN CLOSING 1ST FILE:'WS-OUTFL1-STATUS       02800000
      *     END-IF.                                                     02810000
      *     CLOSE OPFILE2.                                              02820000
      *                                                                 02830000
      *     IF WS-OUTFL2-STATUS =  SPACES OR '00'                       02840000
      *      CONTINUE                                                   02850000
      *     ELSE                                                        02860000
      *      DISPLAY 'ERROR IN CLOSING 2ND FILE:'WS-OUTFL2-STATUS       02870000
      *     END-IF.                                                     02880000
```

</details>
 



 
 
### 4000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:355-357</code></span>
</div>
Parágrafo de encerramento que marca o ponto final da execução do programa, permitindo que o controle retorne ao chamador ou ao sistema operacional de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02900000
      *----------------------------------------------------------------*02910000
```

</details>
 



 
 
### 9999-ABEND
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:358-365</code></span>
</div>
Parágrafo responsável pelo encerramento anormal do programa DBUNLDGS. Define o código de retorno 16 para indicar uma condição de erro e retorna o controle ao programa chamador, exibindo uma mensagem de diagnóstico antes do término.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*02930000
      *                                                                 02940000
           DISPLAY 'DBUNLDGS ABENDING ...'                              02950000
                                                                        02960000
           MOVE 16 TO RETURN-CODE                                       02970000
           GOBACK.                                                      02980000
      *                                                                 02990000
```

</details>
 



 
 
### 9999-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>DBUNLDGS.CBL:366-367</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada e ordenada da lógica de processamento principal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       03010000
```

</details>
 
 
 
 
 
 

 