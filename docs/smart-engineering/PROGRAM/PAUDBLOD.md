# PAUDBLOD
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:1-369</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
O programa PAUDBLOD é um utilitário de descarregamento de dados IMS que processa registros de autorização pendente de cartão de crédito do banco de dados IMS. Ele lê dois arquivos sequenciais de entrada (segmentos raiz e filho) e processa registros de resumo de autorização pendente (PAUTSUM0) e seus detalhes associados (PAUTDTL1), aplicando lógica de expiração baseada em dias para determinar quais registros devem ser retidos ou descartados. O programa utiliza chamadas DLI (Data Language Interface) para interagir com o banco de dados IMS, mantendo contadores de processamento e status de erro durante a execução do descarregamento.


 



## Diagrama
```mermaid
sequenceDiagram
    participant Program as "PAUDBLOD Program"
    participant INFILE1 as "INFILE1"
    participant INFILE2 as "INFILE2"
    participant IMS as "IMS Database"
    
    Program->>Program: 1000-INITIALIZE
    Program->>INFILE1: OPEN INPUT
    Program->>INFILE1: READ ROOT-SEG-FILE
    loop Until END-ROOT-SEG-FILE = Y
        INFILE1-->>Program: INFIL1-REC
        Program->>Program: Process Root Segment
        Program->>INFILE1: READ ROOT-SEG-FILE
    end
    
    Program->>INFILE2: READ CHILD-SEG-FILE
    loop Until END-CHILD-SEG-FILE = Y
        INFILE2-->>Program: INFIL2-REC
        Program->>Program: Process Child Segment
        Program->>IMS: IMS Call
        IMS-->>Program: IMS-RETURN-CODE
        Program->>INFILE2: READ CHILD-SEG-FILE
    end
    
    Program->>Program: 4000-FILE-CLOSE
    Program->>INFILE1: CLOSE
    Program->>INFILE2: CLOSE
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
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:21-23</code></span>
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
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:23-38</code></span>
</div>
Seção de configuração de entrada e saída que define os arquivos sequenciais utilizados pelo programa. Declara dois arquivos de entrada (INFILE1 e INFILE2) com acesso sequencial, associando cada um a variáveis de status (WS-INFIL1-STATUS e WS-INFIL2-STATUS) para monitoramento de operações de leitura e tratamento de erros durante o processamento de dados de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       INPUT-OUTPUT SECTION.                                            00080026
       FILE-CONTROL.                                                    00090026
           SELECT INFILE1 ASSIGN TO INFILE1                             00100053
           ORGANIZATION IS SEQUENTIAL                                   00110026
           ACCESS MODE  IS SEQUENTIAL                                   00120026
           FILE STATUS IS WS-INFIL1-STATUS.                             00130053
                                                                        00140026
      *                                                                 00150026
           SELECT INFILE2 ASSIGN TO INFILE2                             00151053
           ORGANIZATION IS SEQUENTIAL                                   00152026
           ACCESS MODE  IS SEQUENTIAL                                   00153026
           FILE STATUS IS WS-INFIL2-STATUS.                             00154053
                                                                        00155026
      *                                                                 00156026
      *----------------------------------------------------------------*00160026
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:41-50</code></span>
</div>
A seção que define as estruturas de arquivo utilizadas pelo programa para leitura de dados. Declara dois arquivos de entrada (INFILE1 e INFILE2) com seus respectivos layouts de registro: INFILE1 contém registros genéricos de 100 bytes, enquanto INFILE2estrutura dados hierárquicos com uma chave de segmento raiz numérica (11 dígitos em formato compactado) e um campo de segmento filho de 200 bytes, permitindo o processamento de dados relacionais típicos de sistemas de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       FILE SECTION.                                                    00200026
       FD INFILE1.                                                      00210053
       01 INFIL1-REC                    PIC X(100).                     00220053
       FD INFILE2.                                                      00221053
       01 INFIL2-REC.                                                   00222053
          05 ROOT-SEG-KEY               PIC S9(11) COMP-3.              00223036
          05 CHILD-SEG-REC              PIC X(200).                     00224036
      *                                                                 00230026
      *----------------------------------------------------------------*00240026
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:50-156</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis de controle e estruturas de dados utilizadas pelo programa IMSUNLOD para processar autorizações pendentes de cartão de crédito. Contém contadores para rastreamento de registros processados, flags de controle de fluxo (fim de arquivo, erros), variáveis de data para cálculo de expiração, estruturas de qualificação SSA para consultas ao banco de dados IMS, e códigos de retorno para tratamento de condições de erro. Inclui também cópias de estruturas de segmentos IMS (PAUTSUM0 e PAUTDTL1) que representam os dados de resumo e detalhes de autorizações pendentes armazenados no banco de dados hierárquico.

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
         05 WS-END-OF-INFILE1          PIC X(01) VALUE SPACES.          00540053
         05 WS-END-OF-INFILE2          PIC X(01) VALUE SPACES.          00550053
         05 WS-INFILE-STATUS           PIC X(02) VALUE SPACES.          00570026
         05 WS-INFIL1-STATUS           PIC X(02) VALUE SPACES.          00571053
         05 WS-INFIL2-STATUS           PIC X(02) VALUE SPACES.          00572053
         05 END-ROOT-SEG-FILE          PIC X(01) VALUE SPACES.          00573053
         05 END-CHILD-SEG-FILE         PIC X(01) VALUE SPACES.          00574053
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
       01 ROOT-QUAL-SSA.                                                00831053
          05 QUAL-SSA-SEG-NAME      PIC X(08) VALUE 'PAUTSUM0'.         00831153
          05 FILLER                 PIC X(01) VALUE '('.                00831253
          05 QUAL-SSA-KEY-FIELD     PIC X(08) VALUE 'ACCNTID '.         00831354
          05 QUAL-SSA-REL-OPER      PIC X(02) VALUE 'EQ'.               00831454
          05 QUAL-SSA-KEY-VALUE     PIC S9(11) COMP-3.                  00831553
          05 FILLER                 PIC X(01) VALUE ')'.                00831653
      *                                                                 00831753
       01 ROOT-UNQUAL-SSA.                                              00831853
          05 FILLER                 PIC X(08) VALUE 'PAUTSUM0'.         00831953
          05 FILLER                 PIC X(01) VALUE ' '.                00832053
      *                                                                 00832153
       01 CHILD-UNQUAL-SSA.                                             00832253
          05 FILLER                 PIC X(08) VALUE 'PAUTDTL1'.         00832353
          05 FILLER                 PIC X(01) VALUE ' '.                00832453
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
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:156-163</code></span>
</div>
A seção de ligação que define as estruturas de dados compartilhadas entre programas COBOL e o ambiente IMS (Information Management System). Contém máscaras de PCB (Program Communication Block) utilizadas para comunicação com o banco de dados IMS, permitindo que o programa acesse e manipule dados de cartões de crédito através da interface padrão do mainframe.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       LINKAGE SECTION.                                                 01110026
      *----------------------------------------------------------------*01120026
      * PCB MASKS FOLLOW                                                01130026
       01 IO-PCB-MASK   PIC X(1).                                       01131057
       COPY PAUTBPCB.                                                   01140027
      *                                                                 01160026
      *----------------------------------------------------------------*01170026
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### PAUTBPCB
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:166-169</code></span>
</div>
Parágrafo de procedimento responsável pela definição e manipulação da máscara de PCB (Program Communication Block) utilizada na comunicação com o banco de dados IMS. Este parágrafo estabelece a estrutura de controle necessária para gerenciar as operações de acesso aos dados do sistema de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*                                          PGM-PCB-MASK.          01190028
      *----------------------------------------------------------------*01200026
      *                                                                 01210026
```

</details>
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:170-190</code></span>
</div>
Parágrafo principal do programa PAUDBLOD que coordena o fluxo de processamento de dados de cartão de crédito. Realiza a inicialização do sistema, leitura sequencial de segmentos raiz e filho de um arquivo, e encerramento controlado dos recursos. Utiliza a interface DLI (Data Language Interface) para comunicação com o banco de dados hierárquico, processando registros até atingir o fim de cada arquivo de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*     DISPLAY 'CHECK PROG PCB:' PAUTBPCB.                         01222039
            ENTRY 'DLITCBL'                 USING PAUTBPCB.             01225033
                                                                        01226029
            DISPLAY 'STARTING PAUDBLOD'.                                01227053
      *                                                                 01230026
           PERFORM 1000-INITIALIZE                THRU 1000-EXIT        01240026
      *                                                                 01250026
           PERFORM 2000-READ-ROOT-SEG-FILE        THRU 2000-EXIT        01260053
           UNTIL   END-ROOT-SEG-FILE  = 'Y'                             01280053
                                                                        01281053
           PERFORM 3000-READ-CHILD-SEG-FILE       THRU 3000-EXIT        01290058
           UNTIL   END-CHILD-SEG-FILE = 'Y'                             01300053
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
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:191-218</code></span>
</div>
Parágrafo de inicialização que prepara o ambiente de execução do programa. Obtém a data e hora do sistema, exibe informações de inicialização, e abre os arquivos de entrada (INFILE1 e INFILE2) com validação de status. Caso ocorra erro na abertura de qualquer arquivo, o programa é encerrado através do parágrafo de ABEND.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*01700026
      *                                                                 01710026
           ACCEPT CURRENT-DATE     FROM DATE                            01720026
           ACCEPT CURRENT-YYDDD    FROM DAY                             01730026
                                                                        01740026
           DISPLAY '*-------------------------------------*'            01770026
           DISPLAY 'TODAYS DATE            :' CURRENT-DATE              01790043
           DISPLAY ' '                                                  01800026
                                                                        01810026
           .                                                            01960026
           OPEN INPUT  INFILE1                                          01961054
           IF WS-INFIL1-STATUS =  SPACES OR '00'                        01962053
              CONTINUE                                                  01963028
           ELSE                                                         01964028
              DISPLAY 'ERROR IN OPENING INFILE1:' WS-INFIL1-STATUS      01965053
              PERFORM 9999-ABEND                                        01966028
           END-IF                                                       01967028
      *                                                                 01968028
           OPEN INPUT INFILE2                                           01969054
           IF WS-INFIL2-STATUS =  SPACES OR '00'                        01969153
              CONTINUE                                                  01969228
           ELSE                                                         01969328
              DISPLAY 'ERROR IN OPENING INFILE2:' WS-INFIL2-STATUS      01969453
              PERFORM 9999-ABEND                                        01969528
           END-IF.                                                      01969634
      *                                                                 01969728
      *                                                                 01970026
```

</details>
 



 
 
### 1000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:219-222</code></span>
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
 



 
 
### 2000-READ-ROOT-SEG-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:223-239</code></span>
</div>
Lê registros do arquivo de entrada (INFILE1) contendo segmentos raiz de autorizações pendentes. Ao ler com sucesso, move o registro para a estrutura de dados PENDING-AUTH-SUMMARY e executa o procedimento de inserção; caso contrário, trata condições de fim de arquivo ou erros de leitura.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*02030026
      *                                                                 02040026
      *     DISPLAY 'IN 2000 READ ROOT SEG FILE PARA'                   02041061
            READ INFILE1                                                02042053
                                                                        02042153
            IF WS-INFIL1-STATUS =  SPACES OR '00'                       02042253
               MOVE INFIL1-REC TO PENDING-AUTH-SUMMARY                  02042353
               PERFORM 2100-INSERT-ROOT-SEG THRU 2100-EXIT              02042454
            ELSE                                                        02042553
               IF WS-INFIL1-STATUS = '10'                               02042653
                  MOVE 'Y' TO END-ROOT-SEG-FILE                         02042753
               ELSE                                                     02042853
                  DISPLAY 'ERROR READING ROOT SEG INFILE'               02042953
               END-IF                                                   02043053
            END-IF.                                                     02043153
                                                                        02043253
```

</details>
 



 
 
### 2000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:240-242</code></span>
</div>
Parágrafo de encerramento que marca o ponto de saída do programa, permitindo o retorno controlado do fluxo de execução para o chamador ou finalizando a execução do programa de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02043453
                                                                        02043553
```

</details>
 



 
 
### 2100-INSERT-ROOT-SEG
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:243-247</code></span>
</div>
Insere um segmento raiz de autorização pendente no banco de dados IMS através de uma chamada ao serviço CBLTDLI, utilizando a função ISRT (Insert) para registrar um novo resumo de autorizações pendentes na estrutura hierárquica do banco de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
02043753
            CALL 'CBLTDLI'       USING  FUNC-ISRT                       02070053
                                        PAUTBPCB                        02080029
                                        PENDING-AUTH-SUMMARY            02090029
```

</details>
 



 
 
### ROOT-UNQUAL-SSA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:248-264</code></span>
</div>
Parágrafo responsável por validar e exibir o status da operação de inserção do segmento raiz no banco de dados IMS. Verifica o código de status retornado pela chamada anterior, exibindo mensagens de sucesso, aviso de duplicação ou erro, e acionando rotina de encerramento anormal caso a operação falhe.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY ' *******************************'                  02130040
      *     DISPLAY ' AFTER THE ROOT SEG INSERT CALL '                  02130167
      *     DISPLAY 'PCB STATU: ' PAUT-PCB-STATUS                       02133067
      *     DISPLAY 'SEG NAME : ' PAUT-SEG-NAME                         02135067
            DISPLAY ' *******************************'                  02138053
            IF PAUT-PCB-STATUS = SPACES                                 02140053
               DISPLAY 'ROOT INSERT SUCCESS    '                        02160053
            END-IF                                                      02191053
            IF PAUT-PCB-STATUS = 'II'                                   02192053
               DISPLAY 'ROOT SEGMENT ALREADY IN DB'                     02194153
            END-IF                                                      02197053
            IF PAUT-PCB-STATUS NOT EQUAL TO  SPACES AND 'II'            02200053
                  DISPLAY 'ROOT INSERT FAILED  :' PAUT-PCB-STATUS       02230053
                  PERFORM 9999-ABEND                                    02260053
            END-IF                                                      02270053
            .                                                           02271053
```

</details>
 



 
 
### 2100-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:265-269</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo que o controle retorne ao chamador ou finalize a aplicação de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02290053
      *                                                                 02310026
      *                                                                 02320026
      *----------------------------------------------------------------*02330026
```

</details>
 



 
 
### 3000-READ-CHILD-SEG-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:270-290</code></span>
</div>
Parágrafo responsável pela leitura sequencial de registros do arquivo de segmentos filhos (INFILE2) e processamento de dados de autorização pendente. Valida o status de leitura do arquivo e, quando bem-sucedida, move a chave do segmento raiz para a estrutura de qualificação SSA, transfere o registro lido para a estrutura de detalhes de autorização pendente e executa a inserção do segmento filho no banco de dados IMS. Trata condições de fim de arquivo (status '10') e erros de leitura, sinalizando o encerramento do processamento quando apropriado.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*02350026
      *     DISPLAY 'IN 3000 READ CHILD SEG FILE PARA'                  02351067
            READ INFILE2                                                02352053
                                                                        02353053
            IF WS-INFIL2-STATUS =  SPACES OR '00'                       02354053
               IF ROOT-SEG-KEY IS NUMERIC                               02354162
      *        DISPLAY 'GNGTO ROOT SEG KEY'                             02355067
               MOVE ROOT-SEG-KEY  TO QUAL-SSA-KEY-VALUE                 02355260
      *        DISPLAY 'ROOT-SEG-KEY : '    QUAL-SSA-KEY-VALUE          02355367
      *        DISPLAY 'MOVED ROOT SEG KEY'                             02355467
               MOVE CHILD-SEG-REC TO PENDING-AUTH-DETAILS               02355562
               PERFORM 3100-INSERT-CHILD-SEG THRU 3100-EXIT             02356054
               END-IF                                                   02356162
            ELSE                                                        02357053
               IF WS-INFIL2-STATUS = '10'                               02358053
                  MOVE 'Y' TO END-CHILD-SEG-FILE                        02359053
               ELSE                                                     02359153
                  DISPLAY 'ERROR READING CHILD SEG INFILE'              02359253
               END-IF                                                   02359353
            END-IF.                                                     02359453
```

</details>
 



 
 
### 3000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:291-292</code></span>
</div>
Parágrafo de encerramento que marca o ponto de saída do programa, permitindo o retorno controlado do fluxo de execução para o sistema operacional ou para o programa chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02359653
```

</details>
 



 
 
### 3100-INSERT-CHILD-SEG
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:293-299</code></span>
</div>
Parágrafo responsável por inserir um segmento filho na estrutura hierárquica do banco de dados IMS. Inicializa o status do PCB (Program Communication Block) de autenticação pendente e executa uma chamada DLI (Data Language Interface) para recuperar registros de autorização pendente, preparando os dados para operações subsequentes de inserção na hierarquia de segmentos.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*                                                                 02360026
      *     DISPLAY 'IN 3100 INSERT CHILD SEG PARA'                     02361061
            INITIALIZE PAUT-PCB-STATUS                                  02362058
            CALL 'CBLTDLI'       USING  FUNC-GU                         02370053
                                        PAUTBPCB                        02380030
                                        PENDING-AUTH-SUMMARY            02390053
```

</details>
 



 
 
### ROOT-QUAL-SSA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:300-315</code></span>
</div>
Parágrafo responsável por validar o resultado da operação Get Unique (GU) na raiz da hierarquia IMS, verificando o status do PCB (Program Communication Block) para determinar o sucesso ou falha da chamada. Em caso de sucesso, executa o procedimento de inserção de chamadas IMS; em caso de falha, exibe mensagens de diagnóstico e encerra o programa com ABEND.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY '***************************'                    02401043
      *        DISPLAY ' AFTER ROOT SEG GU CALL    '                    02402067
      *        DISPLAY 'PCB STATU: ' PAUT-PCB-STATUS                    02410067
      *        DISPLAY 'SEG NAME : ' PAUT-SEG-NAME                      02411067
               DISPLAY '***************************'                    02412043
               IF PAUT-PCB-STATUS = SPACES                              02420030
                  DISPLAY 'GU CALL TO ROOT SEG SUCCESS'                 02430053
      *           ADD 2 TO PA-AUTH-DATE-9C                              02430167
      *           ADD 2 TO PA-AUTH-TIME-9C                              02430267
                  PERFORM 3200-INSERT-IMS-CALL  THRU 3200-EXIT          02430353
               IF PAUT-PCB-STATUS NOT EQUAL TO  SPACES AND 'II'         02520059
                  DISPLAY 'ROOT GU CALL FAIL:' PAUT-PCB-STATUS          02530053
                  DISPLAY 'KFB AREA IN CHILD:' PAUT-KEYFB               02531048
                    PERFORM 9999-ABEND                                  02540049
               END-IF.                                                  02550051
```

</details>
 



 
 
### 3100-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:316-318</code></span>
</div>
Parágrafo de encerramento que marca o ponto de saída do programa, permitindo o retorno controlado do fluxo de execução para o chamador ou finalizando a execução do programa de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02600026
      *                                                                 02610026
```

</details>
 



 
 
### 3200-INSERT-IMS-CALL
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:319-324</code></span>
</div>
Realiza uma chamada ao IMS (Information Management System) para inserir um novo registro de detalhes de autorização pendente no banco de dados. Utiliza a função CBLTDLI com o comando ISRT (Insert) para persistir os dados da estrutura PENDING-AUTH-DETAILS através do PCB (Program Communication Block) PAUTBPCB, integrando-se ao sistema de gerenciamento de transações de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*                                                                 02611153
      *     DISPLAY 'IN 3200 INSERT CALL'                               02611261
                  CALL 'CBLTDLI' USING  FUNC-ISRT                       02611353
                                        PAUTBPCB                        02611453
                                        PENDING-AUTH-DETAILS            02611553
```

</details>
 



 
 
### CHILD-UNQUAL-SSA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:325-338</code></span>
</div>
Valida o status da operação de inserção de um segmento filho na base de dados IMS, verificando se a inserção foi bem-sucedida, se o registro já existe ou se ocorreu uma falha. Em caso de erro, exibe mensagens de diagnóstico com o código de status e a área de feedback da chave, acionando o procedimento de encerramento anormal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
02611753
            IF PAUT-PCB-STATUS = SPACES                                 02611866
               DISPLAY 'CHILD SEGMENT INSERTED SUCCESS'                 02611966
            END-IF                                                      02612055
            IF PAUT-PCB-STATUS = 'II'                                   02612166
               DISPLAY 'CHILD SEGMENT ALREADY IN DB'                    02612266
            END-IF                                                      02612366
            IF PAUT-PCB-STATUS NOT EQUAL TO  SPACES AND 'II'            02612466
                  DISPLAY 'INSERT CALL FAIL FOR CHILD:' PAUT-PCB-STATUS 02612566
                  DISPLAY 'KFB AREA IN CHILD:' PAUT-KEYFB               02612666
                    PERFORM 9999-ABEND                                  02612766
            END-IF.                                                     02612866
                                                                        02612966
```

</details>
 



 
 
### 3200-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:339-341</code></span>
</div>
Parágrafo de encerramento que marca o ponto final da execução do programa, permitindo uma saída controlada da divisão PROCEDURE.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02614066
      *----------------------------------------------------------------*02620026
```

</details>
 



 
 
### 4000-FILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:342-357</code></span>
</div>
Parágrafo responsável pelo encerramento controlado dos arquivos de entrada utilizados no programa. Realiza o fechamento sequencial de dois arquivos (INFILE1 e INFILE2) e valida o status de cada operação, exibindo mensagens de erro caso o fechamento não seja bem-sucedido (status diferente de espaços ou '00'). Este procedimento garante a liberação adequada dos recursos de arquivo antes da finalização do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY 'CLOSING THE FILE'                                  02631043
            CLOSE INFILE1.                                              02640053
                                                                        02650030
            IF WS-INFIL1-STATUS =  SPACES OR '00'                       02660053
             CONTINUE                                                   02670030
            ELSE                                                        02680034
             DISPLAY 'ERROR IN CLOSING 1ST FILE:'WS-INFIL1-STATUS       02690053
            END-IF.                                                     02700034
            CLOSE INFILE2.                                              02710053
                                                                        02720030
            IF WS-INFIL2-STATUS =  SPACES OR '00'                       02730053
             CONTINUE                                                   02740030
            ELSE                                                        02750034
             DISPLAY 'ERROR IN CLOSING 2ND FILE:'WS-INFIL2-STATUS       02760053
            END-IF.                                                     02770034
```

</details>
 



 
 
### 4000-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:358-360</code></span>
</div>
Parágrafo de encerramento que marca o ponto final da execução do programa, permitindo que o controle retorne ao chamador ou ao sistema operacional de forma ordenada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       02790030
      *----------------------------------------------------------------*03620026
```

</details>
 



 
 
### 9999-ABEND
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:361-368</code></span>
</div>
Parágrafo de tratamento de erro que encerra a execução do programa com código de retorno 16, exibindo uma mensagem de abend para indicar falha no carregamento do IMS. Utilizado como ponto de saída de emergência quando condições críticas impedem a continuação normal do processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*----------------------------------------------------------------*03640026
      *                                                                 03650026
           DISPLAY 'IMS LOAD ABENDING ...'                              03660054
                                                                        03670026
           MOVE 16 TO RETURN-CODE                                       03680026
           GOBACK.                                                      03690026
      *                                                                 03700026
```

</details>
 



 
 
### 9999-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>PAUDBLOD.CBL:369-370</code></span>
</div>
Parágrafo de encerramento que marca o ponto final de execução do programa, permitindo uma saída controlada e ordenada da lógica de processamento principal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT.                                                       03720026
```

</details>
 
 
 
 
 
 

 