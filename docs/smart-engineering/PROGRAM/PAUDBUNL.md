# PAUDBUNL
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:1-317</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
O programa PAUDBUNL realiza a extração e descarregamento de dados de autorização pendente de um banco de dados IMS, gravando os registros em dois arquivos de saída sequenciais. O programa processa segmentos raiz (PAUTSUM0) e seus segmentos filhos (PAUTDTL1) do banco de dados, aplicando lógica de filtro baseada em data de expiração e gerando relatórios de processamento. Utiliza chamadas DLI (Data Language Interface) para navegação hierárquica no banco de dados IMS e implementa checkpoints para recuperação em caso de falhas.


 



## Diagrama
```mermaid
sequenceDiagram
    participant Program as "PAUDBUNL"
    participant OPFILE1 as "OPFILE1"
    participant OPFILE2 as "OPFILE2"
    participant IMS as "IMS Database"

    Program->>Program: 1000-INITIALIZE
    Program->>Program: Accept CURRENT-DATE
    Program->>Program: Accept CURRENT-YYDDD
    Program->>Program: Display startup messages
    Program->>OPFILE1: OPEN OUTPUT
    Program->>OPFILE2: OPEN OUTPUT
    
    loop Until WS-END-OF-ROOT-SEG = Y
        Program->>Program: 2000-FIND-NEXT-AUTH-SUMMARY
        Program->>IMS: Query PAUTSUM0 segment
        IMS-->>Program: Return segment data
        Program->>OPFILE1: Write root segment
        Program->>OPFILE2: Write child segment
    end
    
    Program->>Program: 4000-FILE-CLOSE
    Program->>OPFILE1: CLOSE
    Program->>OPFILE2: CLOSE
    Program->>Program: GOBACK
```



## Referências
<div class="badges">

  <a href="/COPYBOOK/PAUTBPCB" class="badge">PAUTBPCB</a>

  <a href="/COPYBOOK/CIPAUSMY" class="badge">CIPAUSMY</a>

  <a href="/COPYBOOK/IMSFUNCS" class="badge">IMSFUNCS</a>

  <a href="/COPYBOOK/CIPAUDTY" class="badge">CIPAUDTY</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:21-23</code></span>
</div>
Seção de configuração do programa COBOL que define os parâmetros e características do ambiente de execução, permitindo a especificação de opções de compilação e comportamento do sistema para a aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       CONFIGURATION SECTION.                                           00060026
                                                                        00070026
```

</details>
 
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:23-38</code></span>
</div>
A seção de configuração de entrada/saída que define os arquivos sequenciais utilizados pelo programa. Declara dois arquivos de saída (OPFILE1 e OPFILE2) com organização sequencial, atribuindo-os aos dispositivos OUTFIL1 e OUTFIL2, e associa variáveis de status (WS-OUTFL1-STATUS e WS-OUTFL2-STATUS) para monitorar o resultado das operações de acesso aos arquivos.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       INPUT-OUTPUT SECTION.                                            00080026
       FILE-CONTROL.                                                    00090026
           SELECT OPFILE1 ASSIGN TO OUTFIL1                             00100035
           ORGANIZATION IS SEQUENTIAL                                   00110026
           ACCESS MODE  IS SEQUENTIAL                                   00120026
           FILE STATUS IS WS-OUTFL1-STATUS.                             00130026
                                                                        00140026
      *                                                                 00150026
           SELECT OPFILE2 ASSIGN TO OUTFIL2                             00151035
           ORGANIZATION IS SEQUENTIAL                                   00152026
           ACCESS MODE  IS SEQUENTIAL                                   00153026
           FILE STATUS IS WS-OUTFL2-STATUS.                             00154026
                                                                        00155026
      *                                                                 00156026
      *----------------------------------------------------------------*00160026
```

</details>
 
 
 
 





 

## DATA
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:146-152</code></span>
</div>
A seção que define a interface de comunicação entre programas COBOL e o sistema de gerenciamento de banco de dados IMS (Information Management System). Contém as máscaras PCB (Program Communication Block) copiadas do arquivo PAUTBPCB, que estabelecem a estrutura de dados necessária para que o programa acesse e manipule registros de banco de dados através do IMS, permitindo a integração com o sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       LINKAGE SECTION.                                                 01110026
      *----------------------------------------------------------------*01120026
      * PCB MASKS FOLLOW                                                01130026
       COPY PAUTBPCB.                                                   01140027
      *                                                                 01160026
      *----------------------------------------------------------------*01170026
```

</details>
 
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:41-50</code></span>
</div>
A seção de definição de arquivos que declara dois arquivos de entrada/saída utilizados pelo programa: OPFILE1, um arquivo sequencial com registros de 100 bytes, e OPFILE2, um arquivo hierárquico contendo registros com chave de segmento raiz (11 dígitos numéricos compactados) e dados de segmento filho (200 bytes). Essas estruturas suportam o processamento de dados de cartões de crédito e transações associadas no sistema de gerenciamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       FILE SECTION.                                                    00200026
       FD OPFILE1.                                                      00210026
       01 OPFIL1-REC                    PIC X(100).                     00220026
       FD OPFILE2.                                                      00221026
       01 OPFIL2-REC.                                                   00222036
          05 ROOT-SEG-KEY               PIC S9(11) COMP-3.              00223036
          05 CHILD-SEG-REC              PIC X(200).                     00224036
      *                                                                 00230026
      *----------------------------------------------------------------*00240026
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:50-146</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis e estruturas de dados utilizadas pelo programa IMSUNLOD para processar autorizações pendentes de cartão de crédito. Contém contadores para rastreamento de registros processados, flags de controle de fluxo (fim de arquivo, erros), variáveis de data para cálculo de expiração, estruturas IMS para comunicação com o banco de dados (códigos de retorno, SSAs para navegação hierárquica), e parâmetros de configuração como frequência de checkpoint e modo debug. Também inclui definições de segmentos IMS (PENDING-AUTH-SUMMARY como raiz e PENDING-AUTH-DETAILS como filho) que mapeiam a estrutura hierárquica dos dados de autorização no banco de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.                                         00250026
      *----------------------------------------------------------------*00260026
       01 WS-VARIABLES.                                                 00270026
         05 WS-PGMNAME                 PIC X(08) VALUE 'IMSUNLOD'.      00280026
         05 CURRENT-DATE               PIC 9(06).                       00290026
         05 CURRENT-YYDDD              PIC 9(05).                       00300026
         05 WS-AUTH-DATE               PIC 9(05).                       00310026
         05 WS-EXPIRY-DAYS             PIC S9(4) COMP.                  00320026
         05 WS-DAY-DIFF                PIC S9(4) COMP.                  00330026
         05 IDX                        PIC S9(4) COMP.                  00340026
         05 WS-CURR-APP-ID             PIC 9(11).                       00350026
      *                                                                 00360026
         05 WS-NO-CHKP                 PIC  9(8) VALUE 0.               00370026
         05 WS-AUTH-SMRY-PROC-CNT      PIC  9(8) VALUE 0.               00380026
         05 WS-TOT-REC-WRITTEN         PIC S9(8) COMP VALUE 0.          00390026
         05 WS-NO-SUMRY-READ           PIC S9(8) COMP VALUE 0.          00400026
         05 WS-NO-SUMRY-DELETED        PIC S9(8) COMP VALUE 0.          00410026
         05 WS-NO-DTL-READ             PIC S9(8) COMP VALUE 0.          00420026
         05 WS-NO-DTL-DELETED          PIC S9(8) COMP VALUE 0.          00430026
      *                                                                 00440026
         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.             00450026
           88 ERR-FLG-ON                         VALUE 'Y'.             00460026
           88 ERR-FLG-OFF                        VALUE 'N'.             00470026
         05 WS-END-OF-AUTHDB-FLAG      PIC X(01) VALUE 'N'.             00480026
           88 END-OF-AUTHDB                      VALUE 'Y'.             00490026
           88 NOT-END-OF-AUTHDB                  VALUE 'N'.             00500026
         05 WS-MORE-AUTHS-FLAG         PIC X(01) VALUE 'N'.             00510026
           88 MORE-AUTHS                         VALUE 'Y'.             00520026
           88 NO-MORE-AUTHS                      VALUE 'N'.             00530026
         05 WS-END-OF-ROOT-SEG         PIC X(01) VALUE SPACES.          00540050
         05 WS-END-OF-CHILD-SEG        PIC X(01) VALUE SPACES.          00550050
         05 WS-INFILE-STATUS           PIC X(02) VALUE SPACES.          00570026
         05 WS-OUTFL1-STATUS           PIC X(02) VALUE SPACES.          00571026
         05 WS-OUTFL2-STATUS           PIC X(02) VALUE SPACES.          00572026
         05 WS-CUSTID-STATUS           PIC X(02) VALUE SPACES.          00580026
            88 END-OF-FILE                       VALUE '10'.            00590026
      *                                                                 00600026
         05 WK-CHKPT-ID.                                                00610026
            10  FILLER              PIC  X(04) VALUE 'RMAD'.            00620026
            10  WK-CHKPT-ID-CTR     PIC  9(04) VALUE ZEROES.            00630026
      *                                                                 00640026
       01 WS-IMS-VARIABLES.                                             00650026
      *   05 PSB-NAME                        PIC X(8) VALUE 'IMSUNLOD'. 00660042
      *   05 PCB-OFFSET.                                                00670042
      *      10 PAUT-PCB-NUM                 PIC S9(4) COMP VALUE +2.   00680042
          05 IMS-RETURN-CODE                 PIC X(02).                 00690026
             88 STATUS-OK                    VALUE '  ', 'FW'.          00700026
             88 SEGMENT-NOT-FOUND            VALUE 'GE'.                00710026
             88 DUPLICATE-SEGMENT-FOUND      VALUE 'II'.                00720026
             88 WRONG-PARENTAGE              VALUE 'GP'.                00730026
             88 END-OF-DB                    VALUE 'GB'.                00740026
             88 DATABASE-UNAVAILABLE         VALUE 'BA'.                00750026
             88 PSB-SCHEDULED-MORE-THAN-ONCE VALUE 'TC'.                00760026
             88 COULD-NOT-SCHEDULE-PSB       VALUE 'TE'.                00770026
             88 RETRY-CONDITION              VALUE 'BA', 'FH', 'TE'.    00780026
          05 WS-IMS-PSB-SCHD-FLG             PIC X(1).                  00790026
             88  IMS-PSB-SCHD                VALUE 'Y'.                 00800026
             88  IMS-PSB-NOT-SCHD            VALUE 'N'.                 00810026
                                                                        00820026
      *                                                                 00830026
       01 ROOT-UNQUAL-SSA.                                              00831029
          05 FILLER                 PIC X(08) VALUE 'PAUTSUM0'.         00831129
          05 FILLER                 PIC X(01) VALUE ' '.                00831229
      *                                                                 00831329
       01 CHILD-UNQUAL-SSA.                                             00831429
          05 FILLER                 PIC X(08) VALUE 'PAUTDTL1'.         00831529
          05 FILLER                 PIC X(01) VALUE ' '.                00831629
      *                                                                 00833029
       01 PRM-INFO.                                                     00840026
          05 P-EXPIRY-DAYS          PIC 9(02).                          00850026
          05 FILLER                 PIC X(01).                          00860026
          05 P-CHKP-FREQ            PIC X(05).                          00870026
          05 FILLER                 PIC X(01).                          00880026
          05 P-CHKP-DIS-FREQ        PIC X(05).                          00890026
          05 FILLER                 PIC X(01).                          00900026
          05 P-DEBUG-FLAG           PIC X(01).                          00910026
             88 DEBUG-ON            VALUE 'Y'.                          00920026
             88 DEBUG-OFF           VALUE 'N'.                          00930026
          05 FILLER                 PIC X(01).                          00940026
      *                                                                 00950026
      *                                                                 00960026
       COPY IMSFUNCS.                                                   00961032
      *----------------------------------------------------------------*00970026
      *  IMS SEGMENT LAYOUT                                             00980026
      *----------------------------------------------------------------*00990026
                                                                        01000026
      *- PENDING AUTHORIZATION SUMMARY SEGMENT - ROOT                   01010026
       01 PENDING-AUTH-SUMMARY.                                         01020026
       COPY CIPAUSMY.                                                   01030026
                                                                        01040026
      *- PENDING AUTHORIZATION DETAILS SEGMENT - CHILD                  01050026
       01 PENDING-AUTH-DETAILS.                                         01060026
       COPY CIPAUDTY.                                                   01070026
                                                                        01080026
      *                                                                 01090026
      *----------------------------------------------------------------*01100026
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:158-173</code></span>
</div>
Parágrafo principal de controle de fluxo que orquestra a execução do programa DLI (Data Language Interface) para processamento de resumos de autorização de cartão de crédito. Inicializa as variáveis de trabalho, executa um loop iterativo para localizar e processar cada segmento raiz de autorização até o final dos dados, e finaliza o arquivo antes de retornar ao programa chamador. Implementa o padrão típico de processamento em lote de aplicações mainframe que interagem com bancos de dados hierárquicos IMS.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ENTRY 'DLITCBL'                 USING PAUTBPCB.             01225033
                                                                        01226029
      *                                                                 01230026
           PERFORM 1000-INITIALIZE                THRU 1000-EXIT        01240026
      *                                                                 01250026
           PERFORM 2000-FIND-NEXT-AUTH-SUMMARY    THRU 2000-EXIT        01260026
           UNTIL   WS-END-OF-ROOT-SEG = 'Y'                             01280050
                                                                        01531150
           PERFORM 4000-FILE-CLOSE THRU 4000-EXIT                       01532030
      *                                                                 01540026
      *                                                                 01560026
      *                                                                 01650026
           GOBACK.                                                      01660026
      *                                                                 01670026
      *----------------------------------------------------------------*01680026
```

</details>
 



 
 
### 1000-INITIALIZE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:174-203</code></span>
</div>
Inicializa o programa PAUDBUNL capturando a data e hora do sistema, exibindo informações de início na console e abrindo dois arquivos de saída (OPFILE1 e OPFILE2) com tratamento de erros. Caso ocorra falha na abertura de qualquer arquivo, o programa é encerrado através da rotina de ABEND.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*01700026
      *                                                                 01710026
           ACCEPT CURRENT-DATE     FROM DATE                            01720026
           ACCEPT CURRENT-YYDDD    FROM DAY                             01730026
                                                                        01740026
      *    ACCEPT PRM-INFO FROM SYSIN                                   01750038
           DISPLAY 'STARTING PROGRAM PAUDBUNL::'                        01760054
           DISPLAY '*-------------------------------------*'            01770026
           DISPLAY 'TODAYS DATE            :' CURRENT-DATE              01790043
           DISPLAY ' '                                                  01800026
                                                                        01810026
           .                                                            01960026
           OPEN OUTPUT OPFILE1                                          01961028
           IF WS-OUTFL1-STATUS =  SPACES OR '00'                        01962028
              CONTINUE                                                  01963028
           ELSE                                                         01964028
              DISPLAY 'ERROR IN OPENING OPFILE1:' WS-OUTFL1-STATUS      01965028
              PERFORM 9999-ABEND                                        01966028
           END-IF                                                       01967028
      *                                                                 01968028
           OPEN OUTPUT OPFILE2                                          01969028
           IF WS-OUTFL2-STATUS =  SPACES OR '00'                        01969128
              CONTINUE                                                  01969228
           ELSE                                                         01969328
              DISPLAY 'ERROR IN OPENING OPFILE2:' WS-OUTFL2-STATUS      01969428
              PERFORM 9999-ABEND                                        01969528
           END-IF.                                                      01969634
      *                                                                 01969728
      *                                                                 01970026
```

</details>
 



 
 
### 1000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:204-207</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada da divisão PROCEDURE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       01990026
      *                                                                 02000026
      *----------------------------------------------------------------*02010026
```

</details>
 



 
 
### 2000-FIND-NEXT-AUTH-SUMMARY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:208-216</code></span>
</div>
Parágrafo responsável por recuperar o próximo registro de resumo de autorizações pendentes do banco de dados IMS. Inicializa o status do PCB (Program Communication Block) e executa uma chamada DLI (Data Language Interface) utilizando a função GN (Get Next) para navegar sequencialmente através dos segmentos de autorização armazenados, populando a estrutura PENDING-AUTH-SUMMARY com os dados recuperados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*02030026
      *                                                                 02040026
      *     DISPLAY 'IN 2000 READ ROOT SEGMENT PARA'                    02041057
      *              PAUT-PCB-STATUS                                    02065050
            INITIALIZE PAUT-PCB-STATUS                                  02066047
            CALL 'CBLTDLI'            USING  FUNC-GN                    02070034
                                        PAUTBPCB                        02080029
                                        PENDING-AUTH-SUMMARY            02090029
```

</details>
 



 
 
### ROOT-UNQUAL-SSA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:217-248</code></span>
</div>
Parágrafo responsável pelo processamento da resposta do IMS após a leitura do segmento raiz (ROOT) do banco de dados de autorizações. Valida o status da operação e, quando bem-sucedida, incrementa contadores de processamento, escreve o registro de resumo de autorização pendente no arquivo de saída e inicia a busca pelos segmentos filhos associados. Em caso de erro ou fim de dados, define flags de controle apropriadas ou dispara rotina de encerramento anormal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*     DISPLAY ' *******************************'                  02130057
      *     DISPLAY ' AFTER THE ROOT SEG IMS CALL    '                  02130157
      *     DISPLAY 'SEG LEVEL: ' PAUT-SEG-LEVEL                        02132057
      *     DISPLAY 'PCB STATU: ' PAUT-PCB-STATUS                       02133057
      *     DISPLAY 'SEG NAME   : ' PAUT-SEG-NAME                       02135057
      *     DISPLAY ' *******************************'                  02138043
               IF PAUT-PCB-STATUS = SPACES                              02140029
      *             SET NOT-END-OF-AUTHDB TO TRUE                       02160050
                    ADD 1                 TO WS-NO-SUMRY-READ           02170026
                    ADD 1                 TO WS-AUTH-SMRY-PROC-CNT      02180026
                    MOVE PENDING-AUTH-SUMMARY TO OPFIL1-REC             02190030
                    INITIALIZE ROOT-SEG-KEY                             02190156
                    INITIALIZE CHILD-SEG-REC                            02190256
                    MOVE PA-ACCT-ID           TO ROOT-SEG-KEY           02190356
      *             DISPLAY 'WRITING FIRST FILE'                        02190456
                    IF PA-ACCT-ID IS NUMERIC                            02190556
                    WRITE OPFIL1-REC                                    02190656
                    INITIALIZE WS-END-OF-CHILD-SEG                      02190756
                    PERFORM 3000-FIND-NEXT-AUTH-DTL THRU 3000-EXIT      02190856
                    UNTIL  WS-END-OF-CHILD-SEG='Y'                      02190956
                    END-IF                                              02191056
               END-IF                                                   02191156
               IF PAUT-PCB-STATUS = 'GB'                                02192029
                    SET END-OF-AUTHDB     TO TRUE                       02194029
                    MOVE 'Y' TO WS-END-OF-ROOT-SEG                      02195050
               END-IF                                                   02197029
               IF PAUT-PCB-STATUS NOT EQUAL TO  SPACES AND 'GB'         02200029
                  DISPLAY 'AUTH SUM  GN FAILED  :' PAUT-PCB-STATUS      02230029
                  DISPLAY 'KEY FEEDBACK AREA    :' PAUT-KEYFB           02240048
                    PERFORM 9999-ABEND                                  02260026
            .                                                           02280026
```

</details>
 



 
 
### 2000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:249-253</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada da divisão PROCEDURE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02300026
      *                                                                 02310026
      *                                                                 02320026
      *----------------------------------------------------------------*02330026
```

</details>
 



 
 
### 3000-FIND-NEXT-AUTH-DTL
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:254-260</code></span>
</div>
Parágrafo responsável por recuperar o próximo registro de detalhes de autorização pendente do banco de dados hierárquico IMS. Utiliza a chamada CBLTDLI com a função GNP (Get Next within Parent) para navegar sequencialmente através dos segmentos filhos de autorização associados ao registro de autorização principal, armazenando os dados recuperados na estrutura PENDING-AUTH-DETAILS.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*02350026
      *                                                                 02360026
      *     DISPLAY 'IN 3000 READ CHILD SEGMENT PARA'                   02361057
            CALL 'CBLTDLI'            USING  FUNC-GNP                   02370034
                                        PAUTBPCB                        02380030
                                        PENDING-AUTH-DETAILS            02390030
```

</details>
 



 
 
### CHILD-UNQUAL-SSA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:261-285</code></span>
</div>
Processa o resultado da chamada IMS para recuperar segmentos filhos de autorização pendente. Valida o status retornado pelo PCB (Program Communication Block): se bem-sucedido (SPACES), incrementa contadores de leitura e processamento, e escreve o registro do segmento filho no arquivo de saída; se status 'GE' (fim de dados), marca o fim do segmento filho; caso contrário, exibe mensagem de erro e executa rotina de encerramento anormal (ABEND). Reinicializa o status do PCB ao final do processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*        DISPLAY '***************************'                    02401057
      *        DISPLAY ' AFTER CHILD SEG IMS CALL  '                    02402057
      *        DISPLAY 'PCB STATU: ' PAUT-PCB-STATUS                    02410057
      *        DISPLAY 'SEG NAME   : ' PAUT-SEG-NAME                    02411057
      *        DISPLAY '***************************'                    02412057
               IF PAUT-PCB-STATUS = SPACES                              02420030
                    SET MORE-AUTHS       TO TRUE                        02430030
                    ADD 1                 TO WS-NO-SUMRY-READ           02440030
                    ADD 1                 TO WS-AUTH-SMRY-PROC-CNT      02450030
                    MOVE PENDING-AUTH-DETAILS TO CHILD-SEG-REC          02460036
                    WRITE OPFIL2-REC                                    02470030
               END-IF                                                   02480030
               IF PAUT-PCB-STATUS = 'GE'                                02490030
      *             SET NO-MORE-AUTHS    TO TRUE                        02500050
                    MOVE 'Y' TO WS-END-OF-CHILD-SEG                     02500150
                    DISPLAY 'CHILD SEG FLAG GE : '                      02501044
                             WS-END-OF-CHILD-SEG                        02502050
               END-IF                                                   02510030
               IF PAUT-PCB-STATUS NOT EQUAL TO  SPACES AND 'GE'         02520030
                  DISPLAY 'GNP CALL FAILED  :' PAUT-PCB-STATUS          02530030
                  DISPLAY 'KFB AREA IN CHILD:' PAUT-KEYFB               02531048
                    PERFORM 9999-ABEND                                  02540049
               END-IF.                                                  02550051
               INITIALIZE PAUT-PCB-STATUS.                              02580052
```

</details>
 



 
 
### 3000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:286-289</code></span>
</div>
Parágrafo de encerramento que finaliza a execução do programa, retornando o controle ao ambiente de execução ou ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02600026
      *                                                                 02610026
      *----------------------------------------------------------------*02620026
```

</details>
 



 
 
### 4000-FILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:290-305</code></span>
</div>
Parágrafo responsável pelo encerramento controlado dos arquivos de saída utilizados no programa. Realiza o fechamento sequencial de dois arquivos (OPFILE1 e OPFILE2), verificando o status de cada operação e exibindo mensagens de erro caso o fechamento não seja bem-sucedido (status diferente de espaços ou '00'). Garante que os recursos de arquivo sejam liberados adequadamente ao final do processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY 'CLOSING THE FILE'                                  02631043
            CLOSE OPFILE1.                                              02640034
                                                                        02650030
            IF WS-OUTFL1-STATUS =  SPACES OR '00'                       02660034
             CONTINUE                                                   02670030
            ELSE                                                        02680034
             DISPLAY 'ERROR IN CLOSING 1ST FILE:'WS-OUTFL1-STATUS       02690030
            END-IF.                                                     02700034
            CLOSE OPFILE2.                                              02710034
                                                                        02720030
            IF WS-OUTFL2-STATUS =  SPACES OR '00'                       02730034
             CONTINUE                                                   02740030
            ELSE                                                        02750034
             DISPLAY 'ERROR IN CLOSING 2ND FILE:'WS-OUTFL2-STATUS       02760030
            END-IF.                                                     02770034
```

</details>
 



 
 
### 4000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:306-308</code></span>
</div>
Parágrafo de encerramento que finaliza a execução do programa, retornando o controle ao ambiente de execução ou ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02790030
      *----------------------------------------------------------------*03620026
```

</details>
 



 
 
### 9999-ABEND
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:309-316</code></span>
</div>
Parágrafo de tratamento de erro que encerra a execução do programa com código de retorno 16, exibindo uma mensagem de finalização anormal (ABEND) antes de retornar o controle ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*03640026
      *                                                                 03650026
           DISPLAY 'IMSUNLOD ABENDING ...'                              03660030
                                                                        03670026
           MOVE 16 TO RETURN-CODE                                       03680026
           GOBACK.                                                      03690026
      *                                                                 03700026
```

</details>
 



 
 
### 9999-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBUNL.CBL:317-318</code></span>
</div>
Parágrafo de encerramento do programa que finaliza a execução da divisão PROCEDURE, retornando o controle ao sistema operacional ou ao programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       03720026
```

</details>
 
 
 
 
 
 

 