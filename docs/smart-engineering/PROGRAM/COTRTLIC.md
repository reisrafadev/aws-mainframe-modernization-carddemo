# COTRTLIC
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1-2098</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
O programa COTRTLIC implementa a funcionalidade de listagem de tipos de transação com suporte a paginação através de cursores DB2, permitindo operações de atualização e exclusão de registros. Demonstra padrões de processamento em lote com filtros dinâmicos por código e descrição de tipo de transação, validação de entrada de usuário e gerenciamento de múltiplas seleções de ações (delete/update) em uma interface de tela com até 7 linhas de dados. O programa integra-se com a camada de apresentação CICS, fornecendo mensagens de feedback e tratamento de erros para operações de banco de dados.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CSUSR01Y" class="badge">CSUSR01Y</a>

  <a href="/COPYBOOK/COADM01" class="badge">COADM01</a>

  <a href="/COPYBOOK/CVCRD01Y" class="badge">CVCRD01Y</a>

  <a href="/COPYBOOK/CSDB2RPY" class="badge">CSDB2RPY</a>

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/COPYBOOK/COTRTUP" class="badge">COTRTUP</a>

  <a href="/COPYBOOK/CSDB2RWY" class="badge">CSDB2RWY</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/COPYBOOK/CSSTRPFY" class="badge">CSSTRPFY</a>

  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>

  <a href="/PROGRAM/COTRTUPC" class="badge">COTRTUPC</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/COPYBOOK/CVACT02Y" class="badge">CVACT02Y</a>

  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/COPYBOOK/COTRTLI" class="badge">COTRTLI</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:32-32</code></span>
</div>
Seção que define a configuração de entrada e saída do programa, especificando como os arquivos e dispositivos de I/O serão utilizados no ambiente de execução da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.
```

</details>
 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:35-488</code></span>
</div>
A seção de armazenamento de trabalho que define todas as variáveis, constantes e estruturas de dados necessárias para o programa COTRTLIC gerenciar tipos de transações de cartão de crédito. Contém definições de literais do sistema (programas, transaction IDs, mapsets), flags de validação de entrada para filtros de tipo e descrição, estruturas de dados para manipulação de linhas de tela (até 7 registros), variáveis de controle de ações (delete/update), cursores SQL para consultas forward e backward na tabela TRANSACTION_TYPE, e áreas de comunicação para troca de dados com outros programas CICS. Também inclui variáveis para construção de mensagens, edição de dados de entrada e manipulação de arrays para processamento de múltiplos registros simultaneamente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WORKING-STORAGE SECTION.

******************************************************************
* Literals and Constants
******************************************************************
 01 WS-CONSTANTS.
   05  LIT-THISPGM             PIC X(8)        VALUE 'COTRTLIC'.
   05  LIT-THISTRANID          PIC X(4)        VALUE 'CTLI'.
   05  LIT-THISMAPSET          PIC X(7)        VALUE 'COTRTLI'.
   05  LIT-THISMAP             PIC X(7)        VALUE 'CTRTLIA'.
   05  LIT-ADMINPGM             PIC X(8)       VALUE 'COADM01C'.
   05  LIT-ADMINTRANID          PIC X(4)       VALUE 'CA00'.
   05  LIT-ADMINMAPSET          PIC X(7)       VALUE 'COADM01'.
   05  LIT-ADDTPGM             PIC X(8)        VALUE 'COTRTUPC'.
   05  LIT-ADDTTRANID          PIC X(4)        VALUE 'CTTU'.
   05  LIT-ADDTMAPSET          PIC X(7)        VALUE 'COTRTUP'.
   05  LIT-ADDTMAP             PIC X(7)        VALUE 'CTRTUPA'.
   05  LIT-DSNTIAC             PIC X(7)        VALUE 'DSNTIAC'.
   05  LIT-ASTERISK            PIC X(7)        VALUE '*'.
   05  LIT-TRANTYPE-TABLE      PIC X(30)
                                             'TRANSACTION_TYPE '.
   05  LIT-DELETE-FLAG         PIC X(1)        VALUE 'D'.
   05  LIT-UPDATE-FLAG         PIC X(1)        VALUE 'U'.
   05  WS-MAX-SCREEN-LINES     PIC S9(4)      COMP VALUE 7.

******************************************************************
* Literals for use in INSPECT statements
******************************************************************
    05 LIT-ALL-ALPHANUM-FROM-X.
       10 LIT-ALL-ALPHA-FROM-X.
          15 LIT-UPPER                       PIC X(26)
                           VALUE 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.
          15 LIT-LOWER                       PIC X(26)
                           VALUE 'abcdefghijklmnopqrstuvwxyz'.
       10 LIT-NUMBERS                        PIC X(10)
                           VALUE '0123456789'.

******************************************************************
* Variables for use in INSPECT statements
******************************************************************
 01  LIT-ALL-ALPHA-FROM     PIC X(52) VALUE SPACES.
 01  LIT-ALL-ALPHANUM-FROM  PIC X(62) VALUE SPACES.
 01  LIT-ALL-NUM-FROM       PIC X(10) VALUE SPACES.
 77  LIT-ALPHA-SPACES-TO    PIC X(52) VALUE SPACES.
 77  LIT-ALPHANUM-SPACES-TO PIC X(62) VALUE SPACES.
 77  LIT-NUM-SPACES-TO      PIC X(10) VALUE SPACES.

 01  WS-MISC-STORAGE.
******************************************************************
* General CICS related
******************************************************************

   05 WS-CICS-PROCESSNG-VARS.
      07 WS-RESP-CD            PIC S9(9) COMP VALUE ZEROS.
      07 WS-REAS-CD            PIC S9(9) COMP VALUE ZEROS.
      07 WS-TRANID             PIC X(4)       VALUE SPACES.


******************************************************************
* Input edits
******************************************************************
   05 WS-INPUT-FLAG                          PIC X(1).
     88  INPUT-OK                            VALUES '0'
                                                    ' '
                                             LOW-VALUES.
     88  INPUT-ERROR                         VALUE '1'.
   05  WS-EDIT-TYPE-FLAG                     PIC X(1).
     88  FLG-TYPEFILTER-NOT-OK               VALUE '0'.
     88  FLG-TYPEFILTER-ISVALID              VALUE '1'.
     88  FLG-TYPEFILTER-BLANK                VALUE ' '.
   05  WS-EDIT-DESC-FLAG                     PIC X(1).
     88  FLG-DESCFILTER-NOT-OK               VALUE '0'.
     88  FLG-DESCFILTER-ISVALID              VALUE '1'.
     88  FLG-DESCFILTER-BLANK                VALUE ' '.
   05 WS-TYPEFILTER-CHANGED                  PIC X(1).
     88  FLG-TYPEFILTER-CHANGED-NO           VALUE LOW-VALUES.
     88  FLG-TYPEFILTER-CHANGED-YES          VALUE 'Y'.
   05 WS-DESCFILTER-CHANGED                  PIC X(1).
     88  FLG-DESCFILTER-CHANGED-NO           VALUE LOW-VALUES.
     88  FLG-DESCFILTER-CHANGED-YES          VALUE 'Y'.
   05 WS-ROW-RECORDS-CHANGED                 PIC X(01)
                                             OCCURS 7 TIMES.
     88  FLG-ROW-DESCR-CHANGED-NO            VALUE LOW-VALUES.
     88  FLG-ROW-DESCR-CHANGED-YES           VALUE 'Y'.
   05 WS-DELETE-STATUS                       PIC X(1).
     88  FLG-DELETED-NO                      VALUE LOW-VALUES.
     88  FLG-DELETED-YES                     VALUE 'Y'.
   05 WS-UPDATE-STATUS                       PIC X(1).
     88  FLG-UPDATED-NO                      VALUE LOW-VALUES.
     88  FLG-UPDATE-COMPLETED                     VALUE 'Y'.
   05 WS-ROW-SELECTION-CHANGED               PIC X(1).
     88  FLG-ROW-SELECTION-CHANGED-NO        VALUE LOW-VALUES.
     88  FLG-ROW-SELECTION-CHANGED-YES       VALUE 'Y'.
   05 WS-BAD-SELECTION-ACTION                PIC X(1).
     88  FLG-BAD-ACTIONS-SELECTED-NO         VALUE LOW-VALUES.
     88  FLG-BAD-ACTIONS-SELECTED-YES        VALUE 'Y'.
   05 WS-ARRAY-DESCRIPTION-FLGS              PIC X(1).
     88  FLG-ROW-DESCRIPTION-ISVALID         VALUE LOW-VALUES
                                                   SPACES.
     88  FLG-ROW-DESCRIPTION-NOT-OK          VALUE '0'.
     88  FLG-ROW-DESCRIPTION-BLANK           VALUE 'B'.
   05  WS-DATACHANGED-FLAG                   PIC X(1).
     88  NO-CHANGES-FOUND                    VALUE '0'.
     88  CHANGES-HAVE-OCCURRED               VALUE '1'.

*  Generic Input Edits
   05  WS-GENERIC-EDITS.
     10 WS-EDIT-VARIABLE-NAME                PIC X(25).

     10 WS-EDIT-ALPHANUM-ONLY                PIC X(256).
     10 WS-EDIT-ALPHANUM-LENGTH              PIC S9(4) COMP-3.

     10 WS-EDIT-ALPHANUM-ONLY-FLAGS          PIC X(1).
        88  FLG-ALPHNANUM-ISVALID            VALUE LOW-VALUES.
        88  FLG-ALPHNANUM-NOT-OK             VALUE '0'.
        88  FLG-ALPHNANUM-BLANK              VALUE 'B'.

   05  WS-OTHER-EDIT-VARS.
     10 WS-RECORDS-COUNT                     PIC S9(4) COMP-3
                                             VALUE 0.

******************************************************************
*  Input edits array variables
******************************************************************
******************************************************************
*  Screen Data Array         52 CHARS X 7 ROWS = 364
******************************************************************

   05 WS-SCREEN-DATA-IN.
      10 WS-ALL-ROWS-IN                      PIC X(364).
      10 FILLER REDEFINES WS-ALL-ROWS-IN.
         15 WS-SCREEN-ROWS-IN OCCURS  7 TIMES.
            20 WS-EACH-ROW-IN.
               25 WS-EACH-TTYP-IN.
                  30 WS-ROW-TR-CODE-IN       PIC X(02).
                  30 WS-ROW-TR-DESC-IN       PIC X(50).


   05 WS-EDIT-SELECT-COUNTER                 PIC S9(04)
                                             USAGE COMP-3
                                             VALUE 0.
   05 WS-EDIT-SELECT-FLAGS                   PIC X(7)
                                             VALUE LOW-VALUES.
   05 FILLER  REDEFINES  WS-EDIT-SELECT-FLAGS.
      10 WS-EDIT-SELECT                      PIC X(1)
                                             OCCURS 7 TIMES.
         88 SELECT-OK                        VALUES 'D', 'U'.
         88 DELETE-REQUESTED-ON              VALUE 'D'.
         88 UPDATE-REQUESTED-ON              VALUE 'U'.
         88 SELECT-BLANK
                                             ' ',
                                             LOW-VALUES.

   05 WS-EDIT-SELECT-ERROR-FLAGS             PIC X(7)
                                             VALUE LOW-VALUES.
   05 FILLER  REDEFINES WS-EDIT-SELECT-ERROR-FLAGS.
      10 WS-EDIT-SELECT-ERRORS               OCCURS 7 TIMES.
         20 WS-ROW-TRTSELECT-ERROR           PIC X(1).
            88 WS-ROW-SELECT-ERROR           VALUE '1'.

   05 WS-SUBSCRIPT-VARS.
      10 I                                  PIC S9(4)
                                            VALUE 0.
      10 I-SELECTED                         PIC S9(4)
                                            VALUE 0.
   05 WS-ACTIONS-SELECTED.
      07 WS-ACTIONS-REQUESTED               PIC S9(04)
                                            USAGE COMP-3
                                            VALUE 0.
         88 WS-ONLY-1-ACTION                VALUE 1.
         88 WS-MORETHAN1ACTION              VALUES 2 THRU 7.
      07 WS-DELETES-REQUESTED               PIC S9(04)
                                            USAGE COMP-3
                                            VALUE 0.
      07 WS-UPDATES-REQUESTED               PIC S9(04)
                                            USAGE COMP-3
                                            VALUE 0.
      07 WS-NO-ACTIONS-SELECTED             PIC S9(04)
                                            COMP-3
                                            VALUE 0.
   05 WS-VALID-ACTIONS-SELECTED             PIC S9(04)
                                            USAGE COMP-3
                                            VALUE 0.
      88 WS-ONLY-1-VALID-ACTION             VALUE 1.

******************************************************************
* Output edits
******************************************************************
   05 CICS-OUTPUT-EDIT-VARS.
     10  TRAN-TYPE-CD-X                      PIC X(02).
     10  TRAN-TYPE-CD-N REDEFINES TRAN-TYPE-CD-X
                                             PIC 9(02).
     10  FLG-PROTECT-SELECT-ROWS             PIC X(1).
     88  FLG-PROTECT-SELECT-ROWS-NO          VALUE '0'.
     88  FLG-PROTECT-SELECT-ROWS-YES         VALUE '1'.
******************************************************************
* Output Message Construction
******************************************************************
   05  WS-LONG-MSG                           PIC X(800).
   05  WS-INFO-MSG                           PIC X(45).
     88  WS-NO-INFO-MESSAGE
                                             SPACES LOW-VALUES.
     88  WS-INFORM-REC-ACTIONS
         'Type U to update, D to delete any record'.
     88  WS-INFORM-DELETE
         'Delete HIGHLIGHTED row ? Press F10 to confirm'.
     88  WS-INFORM-UPDATE
         'Update HIGHLIGHTED row. Press F10 to save'.
     88  WS-INFORM-DELETE-SUCCESS
         'HIGHLIGHTED row deleted.Hit Enter to continue'.
     88  WS-INFORM-UPDATE-SUCCESS
         'HIGHLIGHTED row was updated'.
   05  WS-RETURN-MSG                         PIC X(75).
     88  WS-RETURN-MSG-OFF                   VALUE SPACES.
     88  WS-EXIT-MESSAGE
         'PF03 pressed. Exiting'.
     88  WS-MESG-NO-RECORDS-FOUND
         'No records found for this search condition.'.
     88  WS-MESG-NO-MORE-RECORDS
         'No more pages for these search conditions'.
     88  WS-MESG-MORE-THAN-1-ACTION
         'Please select only 1 action'.
     88  WS-MESG-INVALID-ACTION-CODE
         'Action code selected is invalid'.
     88  WS-MESG-NO-CHANGES-DETECTED
         'No change detected with respect to database values.'.
   05  WS-PFK-FLAG                           PIC X(1).
     88  PFK-VALID                           VALUE '0'.
     88  PFK-INVALID                         VALUE '1'.
   05 WS-STRING-FORMAT-VARS.
      10 WS-STRING-MID                      PIC 9(3) VALUE 0.
      10 WS-STRING-LEN                      PIC 9(3) VALUE 0.
      10 WS-STRING-OUT                      PIC X(45).

******************************************************************
* Data Handling
******************************************************************
   05 WS-DATA-FILTERS.
      10  WS-START-KEY                      PIC X(02).
      10  WS-TYPE-CD-FILTER                 PIC X(02)
                                            VALUE SPACES.
      10  WS-TYPE-DESC-FILTER               PIC X(52).
      10  WS-TYPE-CD-DELETE-FILTER.
          15 FILLER                         PIC X(01)
                                            VALUE '('.
          15 WS-TYPE-CD-DELETE-FILTER-X.
             20 WS-TYPE-CD-DELETE-KEYS      OCCURS 7 TIMES.
                25 FILLER                   PIC X(01)
                                            VALUE QUOTE.
                25 WS-TYPE-CD-DELETE-KEY    PIC X(02)
                                            VALUE SPACES.
                25 FILLER                   PIC X(01)
                                            VALUE QUOTE.
                25 FILLER                   PIC X(01)
                                            VALUE ','.
             20 WS-DUMMY.
                25 FILLER                   PIC X(01)
                                            VALUE QUOTE.
                25 FILLER                   PIC X(01)
                                            VALUE SPACE.
                25 FILLER                   PIC X(01)
                                            VALUE QUOTE.

          15 FILLER                         PIC X(1)
                                            VALUE ')'.


     EXEC SQL INCLUDE CSDB2RWY END-EXEC

******************************************************************
* Screen Edit Vars
******************************************************************
   05 WS-SCREEN-EDIT-VARS.
      10 WS-IN-TYPE-CD                      PIC X(02)
                                            VALUE SPACES.
      10 WS-IN-TYPE-CD-N    REDEFINES WS-IN-TYPE-CD PIC 9(02).
      10 WS-IN-TYPE-DESC                    PIC X(50).

******************************************************************
* Screen Array Vars
******************************************************************
   05  WS-ROW-NUMBER               PIC S9(4) COMP VALUE 0.

   05  WS-RECORDS-TO-PROCESS-FLAG            PIC X(1).
     88  READ-LOOP-EXIT                      VALUE '0'.
     88  MORE-RECORDS-TO-READ                VALUE '1'.

******************************************************************
*Other common working storage Variables
******************************************************************
 COPY CVCRD01Y.
******************************************************************
* Relational Database stuff
******************************************************************
      EXEC SQL INCLUDE SQLCA    END-EXEC

      EXEC SQL INCLUDE DCLTRTYP END-EXEC

******************************************************************
*Cursor Declarations
******************************************************************
      EXEC SQL
           DECLARE C-TR-TYPE-FORWARD CURSOR FOR
               SELECT TR_TYPE
                     ,TR_DESCRIPTION
             FROM  CARDDEMO.TRANSACTION_TYPE
                WHERE TR_TYPE >= :WS-START-KEY
                AND  ((:WS-EDIT-TYPE-FLAG = '1'
                AND   TR_TYPE = :WS-TYPE-CD-FILTER)
                OR   (:WS-EDIT-TYPE-FLAG <> '1'))
                AND  ((:WS-EDIT-DESC-FLAG = '1'
                AND   TR_DESCRIPTION
                           TRIM(:WS-TYPE-DESC-FILTER))
                OR   (:WS-EDIT-DESC-FLAG <> '1'))
             ORDER BY TR_TYPE
      END-EXEC

      EXEC SQL
           DECLARE C-TR-TYPE-BACKWARD CURSOR FOR
               SELECT TR_TYPE
                     ,TR_DESCRIPTION
             FROM  CARDDEMO.TRANSACTION_TYPE
                WHERE TR_TYPE < :WS-START-KEY
                and  ((:WS-EDIT-TYPE-FLAG = '1'
                and   TR_TYPE = :WS-TYPE-CD-FILTER)
                OR   (:WS-EDIT-TYPE-FLAG <> '1'))
                AND  ((:WS-EDIT-DESC-FLAG = '1'
                AND   TR_DESCRIPTION
                           TRIM(:WS-TYPE-DESC-FILTER))
                OR   (:WS-EDIT-DESC-FLAG <> '1'))
               ORDER BY TR_TYPE
      END-EXEC


******************************************************************
*  Commarea manipulations
******************************************************************
*Application Commmarea Copybook
 COPY COCOM01Y.

 01 WS-THIS-PROGCOMMAREA.
      10 WS-CA-TYPE-CD                          PIC X(02)
                                                VALUE SPACES.
      10 WS-CA-TYPE-CD-N REDEFINES WS-CA-TYPE-CD PIC 9(02).
      10 WS-CA-TYPE-DESC                        PIC X(50).

******************************************************************
*  Screen Data Array         52 CHARS X 7 ROWS = 364
******************************************************************
       10 FILLER.
          15 WS-CA-ALL-ROWS-OUT                 PIC X(364).
          15 FILLER REDEFINES WS-CA-ALL-ROWS-OUT.
             20 WS-CA-SCREEN-ROWS-OUT   OCCURS  7 TIMES.
                30 WS-CA-EACH-ROW-OUT.
                   35 WS-CA-ROW-TR-CODE-OUT     PIC X(02).
                   35 WS-CA-ROW-TR-DESC-OUT     PIC X(50).


      10 WS-CA-ROW-SELECTED                     PIC S9(4)
                                                VALUE 0.
      10 WS-CA-PAGING-VARIABLES.
         15 WS-CA-LAST-TTYPEKEY.
            20  WS-CA-LAST-TR-CODE              PIC X(02).
         15 WS-CA-FIRST-TTYPEKEY.
            20  WS-CA-FIRST-TR-CODE             PIC X(02).

         15 WS-CA-SCREEN-NUM                    PIC 9(1).
            88 CA-FIRST-PAGE                    VALUE 1.
         15 WS-CA-LAST-PAGE-DISPLAYED           PIC 9(1).
            88 CA-LAST-PAGE-SHOWN               VALUE 0.
            88 CA-LAST-PAGE-NOT-SHOWN           VALUE 9.
         15 WS-CA-NEXT-PAGE-IND                 PIC X(1).
            88 CA-NEXT-PAGE-NOT-EXISTS          VALUE LOW-VALUES.
            88 CA-NEXT-PAGE-EXISTS              VALUE 'Y'.
       10 WS-CA-DELETE-FLAG                     PIC X.
            88 CA-DELETE-NOT-REQUESTED          VALUE LOW-VALUES.
            88 CA-DELETE-REQUESTED              VALUE 'Y'.
            88 CA-DELETE-SUCCEEDED              VALUE LOW-VALUES.
       10 WS-CA-UPDATE-FLAG                     PIC X.
            88 CA-UPDATE-NOT-REQUESTED          VALUE LOW-VALUES.
            88 CA-UPDATE-REQUESTED              VALUE 'Y'.
            88 CA-UPDATE-SUCCEEDED              VALUE LOW-VALUES.

 01  WS-COMMAREA                                PIC X(2000).



*IBM SUPPLIED COPYBOOKS
 COPY DFHBMSCA.
 COPY DFHAID.

*COMMON COPYBOOKS
*Screen Titles
 COPY COTTL01Y.

*Credit Card List Screen Layout
 COPY COTRTLI.
   01 FILLER REDEFINES CTRTLIAI.
    05 FILLER                           PIC X(238).
    05 WS-ROW-DATAI.
         06 EACH-ROWI OCCURS 7 TIMES.
            07 TRTSELL                  PIC S9(4) COMP.
            07 TRTSELF                  PIC X.
            07 FILLER REDEFINES TRTSELF.
               10 TRTSELA               PIC X.
            07 FILLER                   PIC X(4).
            07 TRTSELI                  PIC X(1).
            07 TRTTYPL                  PIC S9(4) COMP.
            07 TRTTYPF                  PIC X.
            07 FILLER REDEFINES TRTTYPF.
               10 TRTTYPA               PIC X.
            07 FILLER                   PIC X(4).
            07 TRTTYPI                  PIC X(2).
            07 TRTYPDL                  PIC S9(4) COMP.
            07 TRTYPDF                 PIC X.
            07 FILLER REDEFINES TRTYPDF.
               10 TRTYPDA               PIC X.
            07 FILLER                   PIC X(4).
            07 TRTYPDI                  PIC X(50).
    05 FILLER                           PIC X(137).
   01 FILLER REDEFINES CTRTLIAO.
    05 FILLER                           PIC X(238).
    05 EACH-ROWO OCCURS 7 TIMES.
            07 FILLER                   PIC X(3).
            07 TRTSELC                  PIC X.
            07 TRTSELP                  PIC X.
            07 TRTSELH                  PIC X.
            07 TRTSELV                  PIC X.
            07 TRTSELO                  PIC X(1).
            07 FILLER                   PIC X(3).
            07 TRTTYPC                  PIC X.
            07 TRTTYPP                  PIC X.
            07 TRTTYPH                  PIC X.
            07 TRTTYPV                  PIC X.
            07 TRTTYPO                  PIC X(2).
            07 FILLER                   PIC X(3).
            07 TRTYPDC                  PIC X.
            07 TRTYPDP                  PIC X.
            07 TRTYPDH                  PIC X.
            07 TRTYPDV                  PIC X.
            07 TRTYPDO                  PIC X(50).
    05 FILLER                           PIC X(137).
*Current Date
 COPY CSDAT01Y.
*Common Messages
 COPY CSMSG01Y.

*Signed on user data
 COPY CSUSR01Y.

*Dataset layouts

*CARD RECORD
 COPY CVACT02Y.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:488-493</code></span>
</div>
A seção de ligação que define a área de comunicação (DFHCOMMAREA) utilizada para passar dados entre programas CICS. Funciona como interface de entrada/saída para receber e enviar informações de programas chamadores, com tamanho variável controlado pelo comprimento efetivo da área de comunicação (EIBCALEN).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


 LINKAGE SECTION.
 01  DFHCOMMAREA.
   05  FILLER                                PIC X(1)
       OCCURS 1 TO 32767 TIMES DEPENDING ON EIBCALEN.
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 0000-MAIN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:498-898</code></span>
</div>
Parágrafo principal que orquestra o fluxo de controle da aplicação de listagem de cartões de crédito. Inicializa as áreas de trabalho e a área de comunicação (COMMAREA), processa as teclas de função (PF) pressionadas pelo usuário para navegação (PF7/PF8 para paginação, PF3 para retorno, PF2 para adição), valida a entrada do usuário e executa operações de leitura, atualização ou exclusão de registros conforme solicitado. Gerencia o estado da aplicação através de flags de controle, verifica a conectividade com DB2 e coordena a exibição de mapas (telas) apropriados com mensagens de erro quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INITIALIZE CC-WORK-AREA
                WS-MISC-STORAGE
                WS-COMMAREA

*****************************************************************
* Store our context
*****************************************************************
     MOVE LIT-THISTRANID       TO WS-TRANID
*****************************************************************
* Ensure error message is cleared                               *
*****************************************************************
     SET WS-RETURN-MSG-OFF  TO
*****************************************************************
* Retrieve passed data if  any. Initialize them if first run.
*****************************************************************
     IF EIBCALEN = 0
        INITIALIZE CARDDEMO-COMMAREA
                   WS-THIS-PROGCOMMAREA
        MOVE LIT-THISTRANID        TO CDEMO-FROM-TRANID
        MOVE LIT-THISPGM           TO CDEMO-FROM-PROGRAM
        SET CDEMO-USRTYP-ADMIN     TO
        SET CDEMO-PGM-ENTER        TO
        MOVE LIT-THISMAP           TO CDEMO-LAST-MAP
        MOVE LIT-THISMAPSET        TO CDEMO-LAST-MAPSET
        SET CA-FIRST-PAGE          TO
        SET CA-LAST-PAGE-NOT-SHOWN TO

        MOVE DFHCOMMAREA (1:LENGTH OF CARDDEMO-COMMAREA) TO
                          CARDDEMO-COMMAREA
        MOVE DFHCOMMAREA(LENGTH OF CARDDEMO-COMMAREA + 1:
                         LENGTH OF WS-THIS-PROGCOMMAREA )TO
                          WS-THIS-PROGCOMMAREA
     END-IF

******************************************************************
* Remap PFkeys as needed.
* Store the Mapped PF Key
*****************************************************************
     PERFORM YYYY-STORE-PFKEY
        THRU YYYY-STORE-PFKEY-EXIT

*****************************************************************
* If coming in from menu. Lets forget the past and start afresh *
*****************************************************************
     IF (CDEMO-PGM-ENTER
     AND CDEMO-FROM-PROGRAM NOT EQUAL LIT-THISPGM)
     OR ( CCARD-AID-PFK03
     AND CDEMO-FROM-TRANID  EQUAL LIT-ADDTTRANID)
         INITIALIZE WS-THIS-PROGCOMMAREA
         SET CDEMO-PGM-ENTER      TO
         SET CCARD-AID-ENTER      TO
         MOVE LIT-THISMAP         TO CDEMO-LAST-MAP
         SET CA-FIRST-PAGE        TO
         SET CA-LAST-PAGE-NOT-SHOWN TO
     END-IF

******************************************************************
* If something is present in commarea
* and the from program is this program itself,
* read and edit the inputs given
*****************************************************************
     IF  EIBCALEN > 0
     AND CDEMO-FROM-PROGRAM  EQUAL LIT-THISPGM
         PERFORM 1000-RECEIVE-MAP
         THRU    1000-RECEIVE-MAP-EXIT

     END-IF
*****************************************************************
* Check the mapped key  to see if its valid at this point       *
* F3    - Exit
* Enter - List of cards for current start key
* F8    - Page down
* F7    - Page up
*****************************************************************
     SET PFK-INVALID TO
     IF CCARD-AID-ENTER OR
        CCARD-AID-PFK02 OR
        CCARD-AID-PFK03 OR
        CCARD-AID-PFK07 OR
        CCARD-AID-PFK08 OR
       (CCARD-AID-PFK10 AND CA-DELETE-REQUESTED) OR
       (CCARD-AID-PFK10 AND CA-UPDATE-REQUESTED)
        SET PFK-VALID TO
     END-IF

     IF PFK-INVALID
        SET CCARD-AID-ENTER TO
     END-IF
*****************************************************************
* If the user pressed PF3 go back to main menu
*****************************************************************
     IF CCARD-AID-PFK03
        IF CDEMO-FROM-TRANID     EQUAL LOW-VALUES
        OR CDEMO-FROM-TRANID     EQUAL
        OR CDEMO-FROM-TRANID     EQUAL LIT-THISTRANID
           MOVE LIT-ADMINTRANID   TO CDEMO-TO-TRANID

           MOVE CDEMO-FROM-TRANID TO CDEMO-TO-TRANID
        END-IF

        IF CDEMO-FROM-PROGRAM   EQUAL LOW-VALUES
        OR CDEMO-FROM-PROGRAM   EQUAL
        OR CDEMO-FROM-PROGRAM   EQUAL LIT-THISPGM
           MOVE LIT-ADMINPGM       TO CDEMO-TO-PROGRAM

           MOVE CDEMO-FROM-PROGRAM TO CDEMO-TO-PROGRAM
        END-IF

        MOVE LIT-THISTRANID     TO CDEMO-FROM-TRANID
        MOVE LIT-THISPGM        TO CDEMO-FROM-PROGRAM

        SET  CDEMO-USRTYP-ADMIN TO
        SET  CDEMO-PGM-ENTER    TO
        MOVE LIT-THISMAPSET     TO CDEMO-LAST-MAPSET
        MOVE LIT-THISMAP        TO CDEMO-LAST-MAP

        EXEC
             SYNCPOINT
        END-EXEC
*
        EXEC CICS
             PROGRAM (CDEMO-TO-PROGRAM)
             COMMAREA(CARDDEMO-COMMAREA)
        END-EXEC

     END-IF

*****************************************************************
* If the user pressed PF2 transfer to add screen
*****************************************************************
     IF  (CCARD-AID-PFK02
     AND CDEMO-FROM-PROGRAM  EQUAL LIT-THISPGM)
        MOVE LIT-THISTRANID   TO CDEMO-FROM-TRANID
        MOVE LIT-THISPGM      TO CDEMO-FROM-PROGRAM
        SET  CDEMO-USRTYP-USER TO
        SET  CDEMO-PGM-ENTER  TO
        MOVE LIT-THISMAPSET   TO CDEMO-LAST-MAPSET
        MOVE LIT-THISMAP      TO CDEMO-LAST-MAP
        MOVE LIT-ADDTPGM      TO CDEMO-TO-PROGRAM

        MOVE LIT-ADDTMAPSET   TO CCARD-NEXT-MAPSET
        MOVE LIT-ADDTMAP      TO CCARD-NEXT-MAP
        SET WS-EXIT-MESSAGE            TO

*       CALL MENU
*
        SET CDEMO-PGM-ENTER   TO
*
        EXEC CICS
                  PROGRAM (LIT-ADDTPGM)
                  COMMAREA(CARDDEMO-COMMAREA)
        END-EXEC
     END-IF

*****************************************************************
* If the user did not press PF8, lets reset the last page flag
*****************************************************************
     IF CCARD-AID-PFK08


        SET CA-LAST-PAGE-NOT-SHOWN   TO
     END-IF
*****************************************************************
*    If the user pressed F10 to confirm delete
*    But changed some criteria on screen. Treat it as
*****************************************************************
     IF  CCARD-AID-PFK10
         IF  (CA-DELETE-REQUESTED
         OR   CA-UPDATE-REQUESTED)
         AND FLG-TYPEFILTER-CHANGED-NO
         AND FLG-DESCFILTER-CHANGED-NO
         AND FLG-ROW-SELECTION-CHANGED-NO


             SET CCARD-AID-ENTER TO
         END-IF


     END-IF


*****************************************************************
*  Check Db2 connectivity. Quit if no Access.
*****************************************************************
     PERFORM 9998-PRIMING-QUERY
        THRU 9998-PRIMING-QUERY-EXIT

     IF WS-DB2-ERROR
        PERFORM SEND-LONG-TEXT
           THRU SEND-LONG-TEXT-EXIT
        GO TO COMMON-RETURN
     END-IF



*****************************************************************
* Now we decide what to do
*****************************************************************
     EVALUATE
         WHEN INPUT-ERROR
*****************************************************************
*        ASK FOR CORRECTIONS TO
*****************************************************************
              MOVE WS-RETURN-MSG   TO CCARD-ERROR-MSG
              MOVE LIT-THISPGM     TO CDEMO-FROM-PROGRAM
              MOVE LIT-THISMAPSET  TO CDEMO-LAST-MAPSET
              MOVE LIT-THISMAP     TO CDEMO-LAST-MAP

              MOVE LIT-THISPGM     TO CCARD-NEXT-PROG
              MOVE LIT-THISMAPSET  TO CCARD-NEXT-MAPSET
              MOVE LIT-THISMAP     TO CCARD-NEXT-MAP
              MOVE WS-CA-FIRST-TR-CODE
                                   TO WS-START-KEY
              IF  NOT FLG-TYPEFILTER-NOT-OK
              AND NOT FLG-DESCFILTER-NOT-OK
                 PERFORM 8000-READ-FORWARD
                    THRU 8000-READ-FORWARD-EXIT
              END-IF
              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT
              GO TO COMMON-RETURN
         WHEN CCARD-AID-PFK07
              AND CA-FIRST-PAGE
*****************************************************************
*        PAGE UP - PF7 - BUT ALREADY ON FIRST
*****************************************************************
         WHEN CCARD-AID-PFK07
              AND CA-FIRST-PAGE
              MOVE WS-CA-FIRST-TR-CODE
                            TO WS-START-KEY
              PERFORM 8000-READ-FORWARD
                 THRU 8000-READ-FORWARD-EXIT
              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT
              GO TO COMMON-RETURN
*****************************************************************
*        BACK - PF3 IF WE CAME FROM SOME OTHER
*****************************************************************
         WHEN CCARD-AID-PFK03
         WHEN CDEMO-PGM-REENTER AND
              CDEMO-FROM-PROGRAM NOT EQUAL LIT-THISPGM

              INITIALIZE CARDDEMO-COMMAREA
                         WS-THIS-PROGCOMMAREA
                         WS-MISC-STORAGE

              MOVE LIT-THISTRANID      TO CDEMO-FROM-TRANID
              MOVE LIT-THISPGM         TO CDEMO-FROM-PROGRAM
              MOVE LIT-THISMAP         TO CDEMO-LAST-MAP
              MOVE LIT-THISMAPSET      TO CDEMO-LAST-MAPSET

              SET CDEMO-USRTYP-ADMIN   TO
              SET CDEMO-PGM-ENTER      TO
              SET CA-FIRST-PAGE        TO
              SET CA-LAST-PAGE-NOT-SHOWN TO

              MOVE WS-CA-FIRST-TR-CODE TO WS-START-KEY

              PERFORM 8000-READ-FORWARD
                 THRU 8000-READ-FORWARD-EXIT
              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT
              GO TO COMMON-RETURN
*****************************************************************
*        PAGE
*****************************************************************
         WHEN CCARD-AID-PFK08
              AND CA-NEXT-PAGE-EXISTS
              MOVE WS-CA-LAST-TR-CODE
                            TO WS-START-KEY
              ADD   +1      TO WS-CA-SCREEN-NUM
              PERFORM 8000-READ-FORWARD
                 THRU 8000-READ-FORWARD-EXIT
              INITIALIZE WS-EDIT-SELECT-FLAGS
              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT
              GO TO COMMON-RETURN
*****************************************************************
*        PAGE UP
*****************************************************************
         WHEN CCARD-AID-PFK07
              AND NOT CA-FIRST-PAGE
              MOVE WS-CA-FIRST-TR-CODE
                            TO WS-START-KEY
              SUBTRACT 1    FROM WS-CA-SCREEN-NUM
              PERFORM 8100-READ-BACKWARDS
                 THRU 8100-READ-BACKWARDS-EXIT
              INITIALIZE WS-EDIT-SELECT-FLAGS
              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT
              GO TO COMMON-RETURN
*****************************************************************
*        ENTER AND DELETE REQUESTED
*****************************************************************
         WHEN CCARD-AID-ENTER
          AND WS-DELETES-REQUESTED > 0
          AND CDEMO-FROM-PROGRAM  EQUAL LIT-THISPGM
              MOVE WS-CA-FIRST-TR-CODE
                                   TO WS-START-KEY
              IF  NOT FLG-TYPEFILTER-NOT-OK
              AND NOT FLG-DESCFILTER-NOT-OK
                 PERFORM 8000-READ-FORWARD
                    THRU 8000-READ-FORWARD-EXIT
              END-IF
              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT
              GO TO COMMON-RETURN
*****************************************************************
*        F10  AFTER DELETE CONFIRM REQUESTED
*****************************************************************
         WHEN CCARD-AID-PFK10
          AND WS-DELETES-REQUESTED > 0
          AND CDEMO-FROM-PROGRAM  EQUAL LIT-THISPGM

              PERFORM 9300-DELETE-RECORD
                 THRU 9300-DELETE-RECORD-EXIT

              IF CA-DELETE-SUCCEEDED
                 SET FLG-DELETED-YES   TO

                 SET FLG-DELETED-NO    TO
              END-IF

              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT

              IF FLG-DELETED-YES
                 INITIALIZE CARDDEMO-COMMAREA
                         WS-THIS-PROGCOMMAREA
                         WS-MISC-STORAGE
                 SET CDEMO-PGM-ENTER      TO
                 SET CA-FIRST-PAGE        TO
                 SET CA-LAST-PAGE-NOT-SHOWN TO
              END-IF
             GO TO COMMON-RETURN
*****************************************************************
*        ENTER AND UPDATE REQUESTED
*****************************************************************
         WHEN CCARD-AID-ENTER
          AND WS-UPDATES-REQUESTED > 0
          AND CDEMO-FROM-PROGRAM  EQUAL LIT-THISPGM
              MOVE WS-CA-FIRST-TR-CODE
                                   TO WS-START-KEY
              IF  NOT FLG-TYPEFILTER-NOT-OK
              AND NOT FLG-DESCFILTER-NOT-OK
                 PERFORM 8000-READ-FORWARD
                    THRU 8000-READ-FORWARD-EXIT
              END-IF
              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT
              GO TO COMMON-RETURN
*****************************************************************
*        F10  AFTER UPDATE CONFIRM REQUESTED
*****************************************************************
         WHEN CCARD-AID-PFK10
          AND WS-UPDATES-REQUESTED > 0
          AND CDEMO-FROM-PROGRAM  EQUAL LIT-THISPGM

              PERFORM 9200-UPDATE-RECORD
                 THRU 9200-UPDATE-RECORD-EXIT
              IF CA-UPDATE-SUCCEEDED
                 SET FLG-UPDATE-COMPLETED TO
              END-IF
                MOVE WS-CA-FIRST-TR-CODE
                            TO WS-START-KEY
              PERFORM 8000-READ-FORWARD
                 THRU 8000-READ-FORWARD-EXIT
              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT
*****************************************************************
         WHEN
*****************************************************************
              MOVE WS-CA-FIRST-TR-CODE
                            TO WS-START-KEY
              PERFORM 8000-READ-FORWARD
                 THRU 8000-READ-FORWARD-EXIT
              PERFORM 2000-SEND-MAP
                 THRU 2000-SEND-MAP-EXIT
              GO TO COMMON-RETURN
     END-EVALUATE

* If we had an error setup error message to display and return
     IF INPUT-ERROR
        MOVE WS-RETURN-MSG   TO CCARD-ERROR-MSG
        MOVE LIT-THISPGM     TO CDEMO-FROM-PROGRAM
        MOVE LIT-THISMAPSET  TO CDEMO-LAST-MAPSET
        MOVE LIT-THISMAP     TO CDEMO-LAST-MAP

        MOVE LIT-THISPGM     TO CCARD-NEXT-PROG
        MOVE LIT-THISMAPSET  TO CCARD-NEXT-MAPSET
        MOVE LIT-THISMAP     TO CCARD-NEXT-MAP

        GO TO COMMON-RETURN
     END-IF

     MOVE LIT-THISPGM        TO CCARD-NEXT-PROG
     GO TO COMMON-RETURN
     .
```

</details>
 



 
 
### COMMON-RETURN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:899-915</code></span>
</div>
Parágrafo responsável por preparar e retornar o controle para a transação atual, preservando o estado da aplicação através da área de comunicação (COMMAREA). Popula os campos de rastreamento com informações da transação, mapa e programa atual, consolida os dados de contexto em uma estrutura unificada e executa um RETURN CICS que mantém a continuidade da sessão com todos os dados de estado necessários para a próxima iteração de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE  LIT-THISTRANID  TO CDEMO-FROM-TRANID
     MOVE  LIT-THISPGM     TO CDEMO-FROM-PROGRAM
     MOVE  LIT-THISMAPSET  TO CDEMO-LAST-MAPSET
     MOVE  LIT-THISMAP     TO CDEMO-LAST-MAP
     MOVE  CARDDEMO-COMMAREA    TO WS-COMMAREA
     MOVE  WS-THIS-PROGCOMMAREA TO
            WS-COMMAREA(LENGTH OF CARDDEMO-COMMAREA + 1:
                         LENGTH OF WS-THIS-PROGCOMMAREA )


     EXEC CICS
          TRANSID (LIT-THISTRANID)
          COMMAREA (WS-COMMAREA)
          LENGTH(LENGTH OF WS-COMMAREA)
     END-EXEC
     .
```

</details>
 



 
 
### 0000-MAIN-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:916-918</code></span>
</div>
Parágrafo de encerramento do programa que marca o ponto final da execução da lógica principal, permitindo a finalização controlada do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1000-RECEIVE-MAP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:919-925</code></span>
</div>
Parágrafo responsável por orquestrar o recebimento e validação de dados da tela. Executa a rotina de recepção da MAP (tela de entrada) e, em seguida, realiza a edição e validação dos dados inseridos pelo usuário, garantindo a integridade das informações antes do processamento subsequente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM 1100-RECEIVE-SCREEN
        THRU 1100-RECEIVE-SCREEN-EXIT

     PERFORM 1200-EDIT-INPUTS
      THRU   1200-EDIT-INPUTS-EXIT
     .
```

</details>
 



 
 
### 1000-RECEIVE-MAP-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:926-929</code></span>
</div>
Parágrafo de saída que encerra o processamento do mapa de recebimento, liberando recursos e retornando o controle ao fluxo principal do programa após a interação com o usuário na tela de entrada de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1100-RECEIVE-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:930-955</code></span>
</div>
Recebe dados da tela de entrada através do mapa CICS, extraindo o tipo de transação e sua descrição, além de processar múltiplas linhas de seleção contendo códigos e descrições de transações. Os dados recebidos são validados e armazenados em variáveis de trabalho para processamento subsequente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE MAP(LIT-THISMAP)
                    MAPSET(LIT-THISMAPSET)
                    INTO(CTRTLIAI)
                    RESP(WS-RESP-CD)
     END-EXEC

     MOVE TRTYPEI  OF CTRTLIAI  TO WS-IN-TYPE-CD
     MOVE TRDESCI  OF CTRTLIAI  TO WS-IN-TYPE-DESC

     PERFORM VARYING I FROM 1 BY 1 UNTIL I > WS-MAX-SCREEN-LINES
         MOVE TRTSELI(I)           TO WS-EDIT-SELECT(I)
         MOVE TRTTYPI(I)           TO WS-ROW-TR-CODE-IN(I)

         MOVE LOW-VALUES           TO WS-ROW-TR-DESC-IN(I)
         IF   TRTYPDI(I) = LIT-ASTERISK
         OR   TRTYPDI(I) =


             MOVE FUNCTION TRIM(TRTYPDI(I))
                                   TO WS-ROW-TR-DESC-IN(I)
         END-IF

     END-PERFORM
     .
```

</details>
 



 
 
### 1100-RECEIVE-SCREEN-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:956-959</code></span>
</div>
Parágrafo de encerramento que finaliza o processamento da tela de recebimento, liberando recursos e retornando o controle ao fluxo principal da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1200-EDIT-INPUTS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:960-977</code></span>
</div>
Parágrafo responsável pela validação completa dos dados de entrada do sistema. Executa uma sequência de validações específicas: verifica a integridade do array de dados, valida o campo de descrição, valida o código de tipo e realiza validações cruzadas entre campos para garantir a consistência dos dados antes do processamento. Inicializa flags de controle para indicar o status de validação e proteção de linhas selecionadas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET INPUT-OK                   TO
     SET FLG-PROTECT-SELECT-ROWS-NO TO

     PERFORM 1210-EDIT-ARRAY
        THRU 1210-EDIT-ARRAY-EXIT

     PERFORM 1230-EDIT-DESC
        THRU 1230-EDIT-DESC-EXIT

     PERFORM 1220-EDIT-TYPECD
        THRU 1220-EDIT-TYPECD-EXIT

     PERFORM 1290-CROSS-EDITS
        THRU 1290-CROSS-EDITS-EXIT
     .
```

</details>
 



 
 
### 1200-EDIT-INPUTS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:978-981</code></span>
</div>
Parágrafo de saída utilizado para finalizar o processamento de validação de entradas, marcando o ponto de retorno após a conclusão das verificações de dados de entrada no fluxo de edição.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1210-EDIT-ARRAY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:982-1054</code></span>
</div>
Parágrafo responsável por validar e processar as ações de seleção do usuário em um array de linhas de tela. Realiza a contagem de ações solicitadas (exclusões e atualizações), identifica erros como múltiplas seleções simultâneas ou códigos de ação inválidos, e rastreia mudanças na seleção de linhas. Quando uma atualização é solicitada, invoca o parágrafo de edição de descrição para validação adicional do campo.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE ZERO                     TO WS-ACTIONS-REQUESTED
                                      WS-NO-ACTIONS-SELECTED
                                      WS-DELETES-REQUESTED
                                      WS-UPDATES-REQUESTED
                                      WS-VALID-ACTIONS-SELECTED


     IF  FLG-TYPEFILTER-CHANGED-YES
     OR  FLG-DESCFILTER-CHANGED-YES
         INITIALIZE                 WS-EDIT-SELECT-FLAGS
         GO TO 1210-EDIT-ARRAY-EXIT


     INSPECT  WS-EDIT-SELECT-FLAGS
     TALLYING WS-NO-ACTIONS-SELECTED FOR ALL
                                         LOW-VALUES
              WS-DELETES-REQUESTED   FOR ALL LIT-DELETE-FLAG
              WS-UPDATES-REQUESTED   FOR ALL LIT-UPDATE-FLAG

     COMPUTE  WS-ACTIONS-REQUESTED
           =  WS-MAX-SCREEN-LINES
           -  WS-NO-ACTIONS-SELECTED
     END-COMPUTE


     COMPUTE WS-VALID-ACTIONS-SELECTED =
             WS-DELETES-REQUESTED
           + WS-UPDATES-REQUESTED
     END-COMPUTE

     MOVE ZERO TO I-SELECTED
     SET FLG-BAD-ACTIONS-SELECTED-NO    TO

     PERFORM VARYING I
                FROM WS-MAX-SCREEN-LINES
                  BY -1
               UNTIL I = 0
         EVALUATE
           WHEN SELECT-OK(I)
             MOVE I TO I-SELECTED
             IF WS-MORETHAN1ACTION
                MOVE '1' TO WS-ROW-TRTSELECT-ERROR(I)
                SET FLG-BAD-ACTIONS-SELECTED-YES   TO
             END-IF
             IF UPDATE-REQUESTED-ON(I)
                PERFORM 1211-EDIT-ARRAY-DESC
                   THRU 1211-EDIT-ARRAY-DESC-EXIT
             END-IF
           WHEN SELECT-BLANK(I)

           WHEN
             SET INPUT-ERROR TO
             MOVE '1' TO WS-ROW-TRTSELECT-ERROR(I)
             SET FLG-BAD-ACTIONS-SELECTED-YES     TO
             SET WS-MESG-INVALID-ACTION-CODE      TO
        END-EVALUATE
     END-PERFORM

     IF I-SELECTED EQUAL  WS-CA-ROW-SELECTED
        SET FLG-ROW-SELECTION-CHANGED-NO          TO

        SET FLG-ROW-SELECTION-CHANGED-YES         TO
        MOVE I-SELECTED TO   WS-CA-ROW-SELECTED
     END-IF

     IF WS-MORETHAN1ACTION
         SET INPUT-ERROR                          TO
         SET WS-MESG-MORE-THAN-1-ACTION           TO
     END-IF
     .
```

</details>
 



 
 
### 1210-EDIT-ARRAY-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1055-1059</code></span>
</div>
Parágrafo de saída utilizado para encerrar o processamento da rotina de validação e edição de arrays, retornando o controle ao fluxo principal do programa após a conclusão das operações de verificação de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1211-EDIT-ARRAY-DESC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1060-1091</code></span>
</div>
Parágrafo responsável por validar e processar alterações na descrição de transações de um array. Compara a descrição de entrada com a saída para detectar mudanças, e quando há diferenças, executa validação de campo alfanumérico obrigatório com limite de 50 caracteres, armazenando os flags de validação para posterior processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET NO-CHANGES-FOUND           TO

     IF  FUNCTION UPPER-CASE (
         FUNCTION TRIM (WS-ROW-TR-DESC-IN(I)))=
         FUNCTION UPPER-CASE (
         FUNCTION TRIM (WS-CA-ROW-TR-DESC-OUT(I)))
     AND FUNCTION LENGTH (
         FUNCTION TRIM (WS-ROW-TR-DESC-IN(I)))=
         FUNCTION LENGTH (
         FUNCTION TRIM (WS-CA-ROW-TR-DESC-OUT(I)))
         SET WS-MESG-NO-CHANGES-DETECTED   TO
         GO TO 1211-EDIT-ARRAY-DESC-EXIT

         SET CHANGES-HAVE-OCCURRED    TO
     END-IF

     SET FLG-ROW-DESCRIPTION-NOT-OK  TO

******************************************************************
*    Edit Description
******************************************************************
     MOVE 'Transaction Desc'       TO WS-EDIT-VARIABLE-NAME
     MOVE WS-ROW-TR-DESC-IN(I)     TO WS-EDIT-ALPHANUM-ONLY
     MOVE 50                       TO WS-EDIT-ALPHANUM-LENGTH
     PERFORM 1240-EDIT-ALPHANUM-REQD
        THRU 1240-EDIT-ALPHANUM-REQD-EXIT
     MOVE WS-EDIT-ALPHANUM-ONLY-FLAGS
                                   TO WS-ARRAY-DESCRIPTION-FLGS
     .
```

</details>
 



 
 
### 1211-EDIT-ARRAY-DESC-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1092-1095</code></span>
</div>
Parágrafo de saída utilizado para finalizar o processamento de edição e validação do array de descrições, retornando o controle ao fluxo principal da aplicação após a conclusão das operações de tratamento de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1220-EDIT-TYPECD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1096-1124</code></span>
</div>
Parágrafo responsável pela validação do código de tipo (type code) fornecido como filtro. Verifica se o valor está em branco (aceitável), se é numérico e possui exatamente 2 dígitos, definindo flags de erro e mensagens de retorno conforme necessário. Caso válido, armazena o valor filtrado em WS-TYPE-CD-FILTER para uso posterior no processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET FLG-TYPEFILTER-BLANK TO

*    Not supplied
     IF WS-IN-TYPE-CD   EQUAL LOW-VALUES
     OR WS-IN-TYPE-CD   EQUAL
     OR WS-IN-TYPE-CD   EQUAL
        SET FLG-TYPEFILTER-BLANK  TO
        MOVE ZEROES       TO WS-TYPE-CD-FILTER
        GO TO  1220-EDIT-TYPECD-EXIT
     END-IF
*
*    Not numeric
*    Not 2 characters
     IF WS-IN-TYPE-CD  IS NOT
        SET INPUT-ERROR TO
        SET FLG-TYPEFILTER-NOT-OK TO
        SET FLG-PROTECT-SELECT-ROWS-YES TO

        'TYPE CODE FILTER,IF SUPPLIED MUST BE A 2 DIGIT NUMBER'
                        TO WS-RETURN-MSG
        GO TO 1220-EDIT-TYPECD-EXIT

        MOVE WS-IN-TYPE-CD TO WS-TYPE-CD-FILTER
        SET FLG-TYPEFILTER-ISVALID TO
     END-IF
     .
```

</details>
 



 
 
### 1220-EDIT-TYPECD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1125-1141</code></span>
</div>
Valida e processa alterações no código de tipo de cartão (type code) durante a navegação de filtros. Compara o código de tipo de entrada com o valor armazenado em cache, e quando há mudança ou o filtro está em branco, reinicializa as variáveis de paginação e atualiza o código de tipo em cache, sinalizando que o filtro foi modificado para disparar uma nova consulta de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF WS-IN-TYPE-CD EQUAL WS-CA-TYPE-CD
     OR FLG-TYPEFILTER-BLANK
                      AND  (WS-CA-TYPE-CD EQUAL
                       OR   WS-CA-TYPE-CD EQUAL LOW-VALUES
                       OR   WS-CA-TYPE-CD EQUAL SPACES)
        SET FLG-TYPEFILTER-CHANGED-NO  TO

        INITIALIZE WS-CA-PAGING-VARIABLES
        MOVE WS-IN-TYPE-CD             TO WS-CA-TYPE-CD
        SET FLG-TYPEFILTER-CHANGED-YES TO
     END-IF


     .
```

</details>
 



 
 
### 1230-EDIT-DESC
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1142-1164</code></span>
</div>
Valida e formata o filtro de descrição de tipo de cartão para consultas. Se o campo de entrada estiver vazio, marca a flag correspondente e encerra o parágrafo. Caso contrário, constrói uma string de filtro com wildcards (%) nas extremidades para permitir buscas parciais na descrição do tipo de cartão.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET FLG-DESCFILTER-BLANK TO

*    Not supplied
     IF WS-IN-TYPE-DESC   EQUAL LOW-VALUES
     OR WS-IN-TYPE-DESC   EQUAL
        SET FLG-DESCFILTER-BLANK  TO
        GO TO 1230-EDIT-DESC-EXIT

        SET FLG-DESCFILTER-ISVALID TO
     END-IF

     IF FLG-DESCFILTER-ISVALID
        STRING '%'
               FUNCTION TRIM(WS-IN-TYPE-DESC)
               '%'
         DELIMITED BY

         WS-TYPE-DESC-FILTER
        END-STRING
     END-IF
     .
```

</details>
 



 
 
### 1230-EDIT-DESC-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1165-1180</code></span>
</div>
Valida e atualiza o filtro de descrição de tipo de cartão, comparando o valor de entrada com o valor armazenado em cache. Se houver mudança no filtro ou se o filtro anterior estava em branco, reinicializa as variáveis de paginação e marca a alteração como detectada para reprocessamento dos dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF WS-IN-TYPE-DESC EQUAL WS-CA-TYPE-DESC
     OR FLG-DESCFILTER-BLANK
                      AND  (WS-CA-TYPE-DESC EQUAL LOW-VALUES
                       OR   WS-CA-TYPE-DESC EQUAL SPACES)
        SET FLG-DESCFILTER-CHANGED-NO   TO

        INITIALIZE WS-CA-PAGING-VARIABLES
        MOVE WS-IN-TYPE-DESC            TO WS-CA-TYPE-DESC
        SET FLG-DESCFILTER-CHANGED-YES  TO
     END-IF


     .
```

</details>
 



 
 
### 1240-EDIT-ALPHANUM-REQD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1181-1234</code></span>
</div>
Parágrafo de validação que verifica se um campo alfanumérico contém dados obrigatórios e válidos. O procedimento inicialmente testa se o campo está vazio ou contém apenas espaços em branco, retornando erro se a entrada for omitida. Em seguida, utiliza a instrução INSPECT para remover caracteres alfanuméricos e espaços válidos, validando se o campo contém apenas letras, números e espaços. Caso a validação falhe em qualquer etapa, define flags de erro e popula mensagem de retorno descritiva para o usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    Initialize
     SET FLG-ALPHNANUM-NOT-OK          TO

*    Not supplied
     IF WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)
                                       EQUAL LOW-VALUES
     OR WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)
         EQUAL
     OR FUNCTION LENGTH(FUNCTION TRIM(
        WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH))) = 0

        SET INPUT-ERROR                TO
        SET FLG-ALPHNANUM-BLANK        TO
        IF WS-RETURN-MSG-OFF

             FUNCTION TRIM(WS-EDIT-VARIABLE-NAME)
             ' must be supplied.'
             DELIMITED BY
             INTO WS-RETURN-MSG
           END-STRING
        END-IF

        GO TO  1240-EDIT-ALPHANUM-REQD-EXIT
     END-IF

*    Only Alphabets,numbers and space allowed
     MOVE LIT-ALL-ALPHANUM-FROM-X TO LIT-ALL-ALPHANUM-FROM

     INSPECT WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)
       CONVERTING LIT-ALL-ALPHANUM-FROM
               TO LIT-ALPHANUM-SPACES-TO

     IF FUNCTION LENGTH(
             FUNCTION TRIM(
             WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)
                            )) = 0


        SET INPUT-ERROR           TO
        SET FLG-ALPHNANUM-NOT-OK  TO
        IF WS-RETURN-MSG-OFF

             FUNCTION TRIM(WS-EDIT-VARIABLE-NAME)
             ' can have numbers or alphabets only.'
             DELIMITED BY
             INTO WS-RETURN-MSG
           END-STRING
        END-IF
        GO TO  1240-EDIT-ALPHANUM-REQD-EXIT
     END-IF

     SET FLG-ALPHNANUM-ISVALID    TO
     .
```

</details>
 



 
 
### 1240-EDIT-ALPHANUM-REQD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1235-1238</code></span>
</div>
Parágrafo de saída que valida e processa campos alfanuméricos obrigatórios, garantindo que os dados inseridos atendam aos critérios de validação antes de prosseguir com o processamento da transação de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 1290-CROSS-EDITS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1239-1268</code></span>
</div>
Realiza validação cruzada dos filtros de tipo e descrição aplicados à consulta de registros. Executa verificação de filtros através da rotina 9100-CHECK-FILTERS e, caso nenhum registro seja encontrado, marca os flags de erro correspondentes, protege as linhas de seleção e retorna mensagem de erro ao usuário indicando a ausência de resultados para as condições de filtro especificadas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF FLG-TYPEFILTER-ISVALID
     OR FLG-DESCFILTER-ISVALID


         GO TO 1290-CROSS-EDITS-EXIT
     END-IF

     PERFORM 9100-CHECK-FILTERS
        THRU 9100-CHECK-FILTERS-EXIT

     IF WS-RECORDS-COUNT = 0
        SET INPUT-ERROR TO
        IF FLG-TYPEFILTER-ISVALID
           SET FLG-TYPEFILTER-NOT-OK TO
        END-IF

        IF FLG-DESCFILTER-ISVALID
           SET FLG-DESCFILTER-NOT-OK TO
        END-IF


        SET FLG-PROTECT-SELECT-ROWS-YES TO

        'No Records found for these filter conditions'
                        TO WS-RETURN-MSG
        GO TO 1290-CROSS-EDITS-EXIT
     END-IF
     .
```

</details>
 



 
 
### 1290-CROSS-EDITS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1269-1289</code></span>
</div>
Parágrafo de saída que marca o término da seção de validações cruzadas (CROSS-EDITS) na divisão PROCEDURE. Este parágrafo funciona como ponto de retorno após a execução de rotinas de validação de dados interdependentes, permitindo o fluxo de controle retornar ao código chamador.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.


 2000-SEND-MAP
      .
     PERFORM 2100-SCREEN-INIT
        THRU 2100-SCREEN-INIT-EXIT
     PERFORM 2200-SETUP-ARRAY-ATTRIBS
        THRU 2200-SETUP-ARRAY-ATTRIBS-EXIT
     PERFORM 2300-SCREEN-ARRAY-INIT
        THRU 2300-SCREEN-ARRAY-INIT-EXIT
     PERFORM 2400-SETUP-SCREEN-ATTRS
        THRU 2400-SETUP-SCREEN-ATTRS-EXIT
     PERFORM 2500-SETUP-MESSAGE
        THRU 2500-SETUP-MESSAGE-EXIT
     PERFORM 2600-SEND-SCREEN
        THRU 2600-SEND-SCREEN-EXIT
     .
```

</details>
 



 
 
### 2000-SEND-MAP-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1290-1292</code></span>
</div>
Parágrafo de encerramento que finaliza o processamento de envio de mapas (telas) para o usuário, marcando o ponto de saída da rotina de exibição de interfaces gráficas na aplicação de gerenciamento de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 2100-SCREEN-INIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1293-1324</code></span>
</div>
Inicializa a tela de apresentação do sistema, populando os campos de cabeçalho com informações estáticas (títulos e identificadores de transação/programa) e dados dinâmicos como data e hora atual. Formata a data no padrão MM-DD-YY e a hora em HH-MM-SS, limpa mensagens informativas anteriores e define os atributos visuais dos campos de saída para exibição na interface do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LOW-VALUES             TO

     MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA

     MOVE CCDA-TITLE01           TO TITLE01O OF
     MOVE CCDA-TITLE02           TO TITLE02O OF
     MOVE LIT-THISTRANID         TO TRNNAMEO OF
     MOVE LIT-THISPGM            TO PGMNAMEO OF

     MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA

     MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM
     MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD
     MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY

     MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF

     MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH
     MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM
     MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS

     MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF
*    PAGE
*
     MOVE WS-CA-SCREEN-NUM       TO PAGENOO  OF

     SET WS-NO-INFO-MESSAGE      TO
     MOVE WS-INFO-MSG            TO INFOMSGO OF
     MOVE DFHBMDAR               TO INFOMSGC OF
     .
```

</details>
 



 
 
### 2100-SCREEN-INIT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1325-1328</code></span>
</div>
Parágrafo de finalização que encerra o processamento da inicialização de tela, liberando recursos e retornando o controle ao fluxo principal do programa de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 2200-SETUP-ARRAY-ATTRIBS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1329-1376</code></span>
</div>
Parágrafo responsável por configurar os atributos visuais e de proteção dos campos de uma tela de transações BMS. Itera sobre cada linha da tela, aplicando formatação de cores (vermelho para erros, neutro para ações processadas) e proteção de campos conforme o estado da transação (exclusão solicitada, atualização concluída ou linhas inválidas). Utiliza flags de controle para determinar quais campos devem ser protegidos, destacados ou desabilitados, garantindo uma apresentação consistente da interface com o usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    REPLACE BMS GENERATED MAP WITH PROVIDED
*    AND CLEAN UP REPETITIVE CODE !!

     PERFORM VARYING I
                FROM WS-MAX-SCREEN-LINES
                  BY -1
               UNTIL I = 0
        MOVE DFHBMPRF                 TO TRTYPDA(I)

        IF   WS-CA-EACH-ROW-OUT(I)    EQUAL LOW-VALUES
        OR   FLG-PROTECT-SELECT-ROWS-YES
           MOVE DFHBMPRO              TO TRTSELA (I)

           IF WS-ROW-TRTSELECT-ERROR(I) = '1'
              MOVE DFHRED             TO TRTSELC(I)
              MOVE -1                 TO TRTSELL(I)
           END-IF

           IF DELETE-REQUESTED-ON(I)
           AND WS-ONLY-1-VALID-ACTION
           AND FLG-BAD-ACTIONS-SELECTED-NO
              MOVE DFHNEUTR           TO TRTTYPC(I)
                                         TRTYPDC(I)
              MOVE -1                 TO TRTSELL(I)
           END-IF

           IF UPDATE-REQUESTED-ON(I)
           AND WS-ONLY-1-VALID-ACTION
           AND FLG-BAD-ACTIONS-SELECTED-NO
              MOVE DFHNEUTR           TO TRTTYPC(I)
              IF  FLG-UPDATE-COMPLETED
                  MOVE -1             TO TRTSELL(I)
                  MOVE DFHNEUTR       TO TRTYPDC(I)

                  MOVE -1             TO TRTYPDL(I)
                  MOVE DFHBMFSE       TO TRTYPDA(I)
                  IF NOT FLG-ROW-DESCRIPTION-ISVALID
                     MOVE DFHRED      TO TRTYPDC(I)
                  END-IF
              END-IF
           END-IF
           MOVE DFHBMFSE              TO TRTSELA(I)
        END-IF
     END-PERFORM
     .
```

</details>
 



 
 
### 2200-SETUP-ARRAY-ATTRIBS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1377-1382</code></span>
</div>
Parágrafo de saída utilizado para finalizar o processamento de configuração dos atributos de array, permitindo o retorno controlado do fluxo de execução após a conclusão das operações de inicialização de atributos.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 2300-SCREEN-ARRAY-INIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1383-1432</code></span>
</div>
Inicializa um array de linhas de tela iterando sobre cada linha até o limite máximo, processando requisições de exclusão e atualização de registros. Para cada linha, valida as ações solicitadas, atualiza flags de seleção e sincroniza os dados de código de transação, descrição e status de seleção com os campos de saída da tela (TRTTYPO, TRTYPDO, TRTSELO), garantindo que apenas uma ação válida seja processada por linha e que as mudanças sejam refletidas corretamente na interface.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    USING REDEFINES TO AVOID UP REPETITIVE CODE !!
*
     PERFORM VARYING I FROM 1 BY 1 UNTIL I > WS-MAX-SCREEN-LINES

        IF   WS-CA-EACH-ROW-OUT(I)         EQUAL LOW-VALUES


           IF  DELETE-REQUESTED-ON(I)
           AND WS-ONLY-1-VALID-ACTION
           AND FLG-BAD-ACTIONS-SELECTED-NO
               IF  FLG-DELETED-YES
                   SET SELECT-BLANK(I)          TO

                   SET CA-DELETE-REQUESTED      TO
               END-IF
           END-IF

*          Type code
           MOVE WS-CA-ROW-TR-CODE-OUT(I)        TO TRTTYPO(I)
*          Type Description
           IF UPDATE-REQUESTED-ON(I)
           AND WS-ONLY-1-VALID-ACTION
           AND FLG-BAD-ACTIONS-SELECTED-NO
               IF  FLG-UPDATE-COMPLETED
                   SET SELECT-BLANK(I)          TO

                   SET CA-UPDATE-REQUESTED      TO
               END-IF
               IF CHANGES-HAVE-OCCURRED
                  EVALUATE
                      WHEN FLG-ROW-DESCRIPTION-BLANK
                           MOVE LIT-ASTERISK    TO TRTYPDO(I)
                      WHEN
                           MOVE WS-ROW-TR-DESC-IN(I)
                                                TO TRTYPDO(I)
                  END-EVALUATE

                  MOVE WS-CA-ROW-TR-DESC-OUT(I) TO TRTYPDO(I)
               END-IF

               MOVE WS-CA-ROW-TR-DESC-OUT(I)    TO TRTYPDO(I)
           END-IF

*          Select flag because we may update it above
           MOVE WS-EDIT-SELECT(I)               TO TRTSELO(I)
        END-IF
     END-PERFORM
     .
```

</details>
 



 
 
### 2300-SCREEN-ARRAY-INIT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1433-1437</code></span>
</div>
Parágrafo de saída utilizado para finalizar o processamento de inicialização do array de tela, retornando o controle ao fluxo principal do programa após a configuração dos elementos de interface.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 2400-SETUP-SCREEN-ATTRS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1438-1498</code></span>
</div>
Parágrafo responsável por configurar os atributos visuais dos campos de filtro de tipo de transação e descrição na tela de pesquisa. Realiza a inicialização dos campos de entrada, aplicando cores (azul para campos válidos, vermelho para erros) e atributos de proteção (DFHBMASF para campos protegidos, DFHBMFSE para campos em erro) conforme o estado de validação dos filtros. Posiciona o cursor no campo de tipo de transação quando há ações solicitadas e nenhum erro de validação foi detectado.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    INITIALIZE SEARCH
     IF EIBCALEN = 0
     OR (CDEMO-PGM-ENTER
     AND CDEMO-FROM-PROGRAM = LIT-ADMINPGM)


        EVALUATE
            WHEN  WS-ACTIONS-REQUESTED > 0
               MOVE WS-IN-TYPE-CD    TO TRTYPEO OF
               MOVE DFHBMASF         TO TRTYPEA OF
               MOVE DFHBLUE          TO TRTYPEC OF
            WHEN FLG-TYPEFILTER-ISVALID
            WHEN FLG-TYPEFILTER-NOT-OK
               MOVE WS-IN-TYPE-CD    TO TRTYPEO OF
               MOVE DFHBMFSE         TO TRTYPEA OF
            WHEN WS-IN-TYPE-CD = 0
               MOVE LOW-VALUES       TO TRTYPEO OF
            WHEN
              MOVE LOW-VALUES        TO TRTYPEO OF
              MOVE DFHBMFSE          TO TRTYPEA OF
        END-EVALUATE

        EVALUATE
            WHEN WS-ACTIONS-REQUESTED > 0
               MOVE WS-IN-TYPE-DESC  TO TRDESCO OF
               MOVE DFHBMASF         TO TRDESCA OF
               MOVE DFHBLUE          TO TRDESCC OF
            WHEN FLG-DESCFILTER-ISVALID
            WHEN FLG-DESCFILTER-NOT-OK
               MOVE WS-IN-TYPE-DESC  TO TRDESCO OF
               MOVE DFHBMFSE         TO TRDESCA OF
            WHEN
              MOVE DFHBMFSE          TO TRDESCA OF
        END-EVALUATE
     END-IF

*    POSITION

     IF FLG-TYPEFILTER-NOT-OK
        MOVE  DFHRED                 TO TRTYPEC OF
        MOVE  -1                     TO TRTYPEL OF
     END-IF

     IF FLG-DESCFILTER-NOT-OK
        MOVE  DFHRED                 TO TRDESCC OF
        MOVE  -1                     TO TRDESCL OF
     END-IF


*    IF NO ERRORS POSITION
     IF INPUT-OK
        IF WS-ACTIONS-REQUESTED > 0
        AND NOT CCARD-AID-PFK07
        AND NOT CCARD-AID-PFK08


            MOVE   -1                 TO TRTYPEL OF
        END-IF
     END-IF
     .
```

</details>
 



 
 
### 2400-SETUP-SCREEN-ATTRS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1499-1503</code></span>
</div>
Parágrafo de encerramento da seção de configuração de atributos de tela, responsável pela finalização e limpeza dos recursos utilizados durante o processamento de atributos visuais da interface de usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 2500-SETUP-MESSAGE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1504-1581</code></span>
</div>
Parágrafo responsável pela configuração e exibição de mensagens informativas na tela, avaliando diferentes condições de operação (exclusão, atualização, navegação de páginas) e definindo as mensagens apropriadas. Realiza o alinhamento centralizado do texto da mensagem informativa e a move para o campo de saída da MAP, garantindo que apenas mensagens válidas sejam exibidas ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*    SETUP
     EVALUATE
          WHEN FLG-DELETED-YES
               SET WS-INFORM-DELETE-SUCCESS TO
          WHEN FLG-UPDATE-COMPLETED
               SET WS-INFORM-UPDATE-SUCCESS TO
          WHEN FLG-TYPEFILTER-NOT-OK
          WHEN FLG-DESCFILTER-NOT-OK

          WHEN CCARD-AID-ENTER
          AND WS-DELETES-REQUESTED > 0
          AND WS-ONLY-1-ACTION
          AND WS-ONLY-1-VALID-ACTION
             IF  WS-NO-INFO-MESSAGE
             AND FLG-TYPEFILTER-CHANGED-NO
             AND FLG-DESCFILTER-CHANGED-NO
                SET WS-INFORM-DELETE        TO
             END-IF
          WHEN CCARD-AID-ENTER
          AND WS-UPDATES-REQUESTED > 0
          AND WS-ONLY-1-ACTION
          AND WS-ONLY-1-VALID-ACTION
             IF  WS-NO-INFO-MESSAGE
             AND FLG-TYPEFILTER-CHANGED-NO
             AND FLG-DESCFILTER-CHANGED-NO
                SET WS-INFORM-UPDATE        TO
             END-IF
          WHEN CCARD-AID-PFK07
              AND CA-FIRST-PAGE
            MOVE 'No previous pages to display'
            TO WS-RETURN-MSG
          WHEN CCARD-AID-PFK08
           AND CA-NEXT-PAGE-NOT-EXISTS
           AND CA-LAST-PAGE-SHOWN
            MOVE 'No more pages to display'
            TO WS-RETURN-MSG
          WHEN CCARD-AID-PFK08
           AND CA-NEXT-PAGE-NOT-EXISTS
            IF WS-NO-INFO-MESSAGE
               SET WS-INFORM-REC-ACTIONS    TO
            END-IF
            IF  CA-LAST-PAGE-NOT-SHOWN
            AND CA-NEXT-PAGE-NOT-EXISTS
                SET CA-LAST-PAGE-SHOWN      TO
            END-IF
          WHEN WS-NO-INFO-MESSAGE
          WHEN CA-NEXT-PAGE-EXISTS
            SET WS-INFORM-REC-ACTIONS       TO
          WHEN
             SET WS-NO-INFO-MESSAGE         TO
     END-EVALUATE

     MOVE WS-RETURN-MSG          TO ERRMSGO OF


* Center justify the text
*
     COMPUTE WS-STRING-LEN =
             FUNCTION LENGTH(
                      FUNCTION TRIM(WS-INFO-MSG)
                            )
     COMPUTE WS-STRING-MID =
            (FUNCTION LENGTH(WS-INFO-MSG)
                          - WS-STRING-LEN) / 2 + 1
     MOVE WS-INFO-MSG(1:WS-STRING-LEN)
       TO WS-STRING-OUT(WS-STRING-MID:
                        WS-STRING-LEN)



     IF  NOT WS-NO-INFO-MESSAGE
     AND NOT WS-MESG-NO-RECORDS-FOUND
        MOVE WS-STRING-OUT      TO INFOMSGO OF
        MOVE DFHNEUTR           TO INFOMSGC OF
     END-IF

     .
```

</details>
 



 
 
### 2500-SETUP-MESSAGE-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1582-1586</code></span>
</div>
Parágrafo de encerramento que marca o final da seção de configuração de mensagens no programa. Utilizado como ponto de saída para retornar o controle após o processamento das mensagens de setup, permitindo a continuidade da execução do programa principal.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 2600-SEND-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1587-1596</code></span>
</div>
Parágrafo responsável por enviar a tela atual para o terminal do usuário através de uma chamada CICS. Utiliza o mapa e mapset definidos nas variáveis literais para formatar a apresentação dos dados armazenados na área de controle CTRTLIAO, retornando o código de resposta da operação para tratamento de erros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS SEND MAP(LIT-THISMAP)
                    MAPSET(LIT-THISMAPSET)
                    FROM(CTRTLIAO)


                    RESP(WS-RESP-CD)

     END-EXEC
     .
```

</details>
 



 
 
### 2600-SEND-SCREEN-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1597-1602</code></span>
</div>
Parágrafo de encerramento que finaliza a exibição de telas e prepara o programa para saída. Responsável por liberar recursos associados à interface do usuário e retornar o controle ao fluxo de encerramento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 8000-READ-FORWARD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1603-1723</code></span>
</div>
Parágrafo responsável por ler registros de tipos de transação do banco de dados DB2 em ordem crescente, preenchendo um buffer de saída com até o número máximo de linhas para exibição em tela. O processo abre um cursor forward, itera através dos registros recuperados via FETCH, armazena o código e descrição de cada transação, e controla a paginação detectando se existem mais registros disponíveis. Trata erros de DB2 e encerra o cursor ao final da leitura, gerando mensagens apropriadas quando nenhum registro é encontrado ou quando a leitura é concluída.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LOW-VALUES           TO WS-CA-ALL-ROWS-OUT

*****************************************************************
*    Start Reading
*****************************************************************
     PERFORM 9400-OPEN-FORWARD-CURSOR
        THRU 9400-OPEN-FORWARD-CURSOR-EXIT

     IF WS-DB2-ERROR
        GO TO 8000-READ-FORWARD-EXIT
     END-IF
*****************************************************************
*    Loop through records and fetch max screen records
*****************************************************************
     MOVE ZEROES TO WS-ROW-NUMBER
     SET CA-NEXT-PAGE-EXISTS    TO
     SET MORE-RECORDS-TO-READ   TO

     PERFORM UNTIL READ-LOOP-EXIT

     INITIALIZE DCLTRANSACTION-TYPE

     EXEC SQL
          FETCH C-TR-TYPE-FORWARD
          INTO :DCL-TR-TYPE
              ,:DCL-TR-DESCRIPTION
     END-EXEC

     MOVE SQLCODE               TO WS-DISP-SQLCODE

     EVALUATE
         WHEN SQLCODE =
             ADD 1              TO WS-ROW-NUMBER

             MOVE DCL-TR-TYPE   TO WS-CA-ROW-TR-CODE-OUT(
             WS-ROW-NUMBER)

             MOVE DCL-TR-DESCRIPTION-TEXT
                                TO WS-CA-ROW-TR-DESC-OUT(
                                WS-ROW-NUMBER)
             IF WS-ROW-NUMBER = 1
                MOVE DCL-TR-TYPE  TO WS-CA-FIRST-TR-CODE
                IF   WS-CA-SCREEN-NUM = 0
                     ADD   +1     TO WS-CA-SCREEN-NUM


                END-IF


             END-IF
******************************************************************
*            Max Screen size
******************************************************************
             IF WS-ROW-NUMBER = WS-MAX-SCREEN-LINES
                SET READ-LOOP-EXIT  TO
                MOVE DCL-TR-TYPE    TO WS-CA-LAST-TR-CODE

                EXEC SQL
                         FETCH C-TR-TYPE-FORWARD
                         INTO :DCL-TR-TYPE
                             ,:DCL-TR-DESCRIPTION
                END-EXEC

                MOVE SQLCODE        TO WS-DISP-SQLCODE

                EVALUATE
                   WHEN SQLCODE =
                        SET CA-NEXT-PAGE-EXISTS
                                          TO
                        MOVE DCL-TR-TYPE  TO WS-CA-LAST-TR-CODE
                   WHEN SQLCODE = +100
                      SET CA-NEXT-PAGE-NOT-EXISTS     TO

                      IF WS-RETURN-MSG-OFF
                      AND CCARD-AID-PFK08
                          SET WS-MESG-NO-MORE-RECORDS TO
                      END-IF
                   WHEN
*                     This is some kind of error. Close Cursor
*                     And exit
                      SET READ-LOOP-EXIT      TO
                      IF WS-RETURN-MSG-OFF
                         MOVE 'C-TR-TYPE-FORWARD fetch'
                                              TO
                                            WS-DB2-CURRENT-ACTION
                         PERFORM 9999-FORMAT-DB2-MESSAGE
                            THRU 9999-FORMAT-DB2-MESSAGE-EXIT
                      END-IF
                END-EVALUATE
            END-IF
        WHEN SQLCODE = +100
            SET READ-LOOP-EXIT              TO
            SET CA-NEXT-PAGE-NOT-EXISTS     TO
            MOVE DCL-TR-TYPE                TO WS-CA-LAST-TR-CODE
            IF WS-RETURN-MSG-OFF
            AND CCARD-AID-PFK08
               SET  WS-MESG-NO-MORE-RECORDS     TO
            END-IF
            IF WS-CA-SCREEN-NUM = 1
            AND WS-ROW-NUMBER = 0
                SET WS-MESG-NO-RECORDS-FOUND    TO
            END-IF
         WHEN
*           This is some kind of error. Change to END BR
*           And exit
            SET READ-LOOP-EXIT             TO
            SET WS-DB2-ERROR               TO
            IF WS-RETURN-MSG-OFF
              MOVE 'C-TR-TYPE-FORWARD close'
                              TO WS-DB2-CURRENT-ACTION

              PERFORM 9999-FORMAT-DB2-MESSAGE
                 THRU 9999-FORMAT-DB2-MESSAGE-EXIT
             END-IF
     END-EVALUATE
     END-PERFORM

     PERFORM 9450-CLOSE-FORWARD-CURSOR
        THRU 9450-CLOSE-FORWARD-CURSOR-EXIT
     .
```

</details>
 



 
 
### 8000-READ-FORWARD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1724-1726</code></span>
</div>
Parágrafo de saída que marca o término da operação de leitura sequencial de registros, permitindo o retorno controlado do fluxo de processamento após a conclusão da varredura de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 8100-READ-BACKWARDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1727-1793</code></span>
</div>
Parágrafo responsável por recuperar e exibir registros de tipos de transação em ordem reversa, navegando para a página anterior de um conjunto de dados. Implementa um cursor SQL retrógrado (C-TR-TYPE-BACKWARD) para buscar registros do banco de dados DB2, preenchendo um array de saída com até o número máximo de linhas de tela. O processamento continua até preencher todas as linhas disponíveis ou encontrar o final do conjunto de dados, com tratamento de erros para falhas na execução do fetch.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LOW-VALUES           TO WS-CA-ALL-ROWS-OUT

     MOVE WS-CA-FIRST-TTYPEKEY TO WS-CA-LAST-TTYPEKEY
*****************************************************************
*    Loop through records and fetch max screen records
*****************************************************************
     COMPUTE WS-ROW-NUMBER =
                             WS-MAX-SCREEN-LINES
     END-COMPUTE
     SET CA-NEXT-PAGE-EXISTS    TO
     SET MORE-RECORDS-TO-READ   TO

*****************************************************************
*    Now we show the records from previous set.
*****************************************************************
*    Start Reading Backwards
*****************************************************************
     PERFORM 9500-OPEN-BACKWARD-CURSOR
        THRU 9500-OPEN-BACKWARD-CURSOR-EXIT

     PERFORM UNTIL READ-LOOP-EXIT

     INITIALIZE DCLTRANSACTION-TYPE

     EXEC SQL
          FETCH C-TR-TYPE-BACKWARD
          INTO :DCL-TR-TYPE
              ,:DCL-TR-DESCRIPTION
     END-EXEC

     MOVE SQLCODE               TO WS-DISP-SQLCODE

     EVALUATE
         WHEN SQLCODE =
              MOVE DCL-TR-TYPE
                          TO WS-CA-ROW-TR-CODE-OUT(WS-ROW-NUMBER)
              MOVE DCL-TR-DESCRIPTION-TEXT
                          TO
                          WS-CA-ROW-TR-DESC-OUT(WS-ROW-NUMBER)

              SUBTRACT 1  FROM WS-ROW-NUMBER
              IF WS-ROW-NUMBER = 0
                 SET READ-LOOP-EXIT  TO
                 MOVE DCL-TR-TYPE
                          TO WS-CA-FIRST-TR-CODE


              END-IF
         WHEN
*           This is some kind of error. Change to END BR
*           And exit
            SET READ-LOOP-EXIT             TO
            SET WS-DB2-ERROR               TO

            IF WS-RETURN-MSG-OFF
               MOVE 'Error on fetch Cursor C-TR-TYPE-BACKWARD'
                                        TO WS-DB2-CURRENT-ACTION
               PERFORM 9999-FORMAT-DB2-MESSAGE
                  THRU 9999-FORMAT-DB2-MESSAGE-EXIT

             END-IF
     END-EVALUATE
     END-PERFORM
     .
```

</details>
 



 
 
### 8100-READ-BACKWARDS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1794-1800</code></span>
</div>
Parágrafo responsável por encerrar o processamento de leitura regressiva de registros, executando o fechamento do cursor de navegação para trás através da chamada ao parágrafo de encerramento correspondente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM 9550-CLOSE-BACK-CURSOR
        THRU 9550-CLOSE-BACK-CURSOR-EXIT


     .
```

</details>
 



 
 
### 9100-CHECK-FILTERS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1801-1833</code></span>
</div>
Valida os filtros de pesquisa aplicados à tabela TRANSACTION_TYPE do banco de dados, contando registros que correspondem aos critérios de tipo de transação e descrição quando os respectivos flags de edição estão ativados. Em caso de erro na execução da query SQL, registra a mensagem de erro e interrompe o processamento, permitindo que o programa trate adequadamente falhas de acesso ao banco de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC SQL
          SELECT COUNT(1)
            INTO :WS-RECORDS-COUNT
            FROM CARDDEMO.TRANSACTION_TYPE
           WHERE ((:WS-EDIT-TYPE-FLAG = '1'
                 AND  TR_TYPE = :WS-TYPE-CD-FILTER)
                 OR  :WS-EDIT-TYPE-FLAG <> '1')
             AND
           	 ((:WS-EDIT-DESC-FLAG = '1'
                  AND TR_DESCRIPTION
                        TRIM(:WS-TYPE-DESC-FILTER))
                  OR :WS-EDIT-DESC-FLAG <> '1')
     END-EXEC

     MOVE SQLCODE                             TO WS-DISP-SQLCODE

     EVALUATE
         WHEN SQLCODE =

         WHEN
            SET INPUT-ERROR                   TO

            IF WS-RETURN-MSG-OFF
                MOVE 'Error reading TRANSACTION_TYPE table '
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
            END-IF
            GO TO 9100-CHECK-FILTERS-EXIT
     END-EVALUATE
     .
```

</details>
 



 
 
### 9100-CHECK-FILTERS-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1834-1836</code></span>
</div>
Parágrafo de saída utilizado para encerrar o processamento de validação de filtros na rotina de verificação de transações de cartão de crédito. Serve como ponto de retorno após a execução das regras de filtro, permitindo o controle de fluxo adequado entre os módulos de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9200-UPDATE-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1837-1891</code></span>
</div>
Parágrafo responsável por atualizar um registro de tipo de transação no banco de dados DB2. Executa um comando SQL UPDATE na tabela TRANSACTION_TYPE com a descrição e tipo de transação selecionados, tratando diversos cenários de retorno (sucesso, registro não encontrado, deadlock e erros gerais) através de avaliação do SQLCODE e definição de flags de status apropriadas para comunicação com a aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE WS-ROW-TR-CODE-IN (I-SELECTED)
                             TO DCL-TR-TYPE
     MOVE FUNCTION TRIM(WS-ROW-TR-DESC-IN (I-SELECTED))
                             TO DCL-TR-DESCRIPTION-TEXT
     COMPUTE DCL-TR-DESCRIPTION-LEN
      = FUNCTION LENGTH(WS-ROW-TR-DESC-IN (I-SELECTED))

     EXEC SQL
          UPDATE CARDDEMO.TRANSACTION_TYPE
             SET TR_DESCRIPTION = :DCL-TR-DESCRIPTION
           WHERE TR_TYPE = :DCL-TR-TYPE
     END-EXEC

     MOVE SQLCODE                             TO WS-DISP-SQLCODE

     EVALUATE
         WHEN SQLCODE =
            EXEC CICS SYNCPOINT END-EXEC
            SET CA-UPDATE-SUCCEEDED           TO
            IF WS-NO-INFO-MESSAGE
               SET WS-INFORM-UPDATE-SUCCESS   TO
            END-IF
         WHEN SQLCODE = +100
            SET CA-UPDATE-REQUESTED           TO
            IF WS-RETURN-MSG-OFF
                MOVE 'Record not found. Deleted by others ? '
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
            END-IF
            GO TO 9200-UPDATE-RECORD-EXIT
         WHEN SQLCODE = -911
            SET CA-UPDATE-REQUESTED           TO
            SET INPUT-ERROR                   TO
            IF WS-RETURN-MSG-OFF
                MOVE 'Deadlock. Someone else updating ?'
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
            END-IF
            GO TO 9200-UPDATE-RECORD-EXIT
         WHEN SQLCODE < 0
            SET CA-UPDATE-REQUESTED           TO
            IF WS-RETURN-MSG-OFF
                MOVE 'Update failed with'
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
            END-IF
            GO TO 9200-UPDATE-RECORD-EXIT
     END-EVALUATE
     .
```

</details>
 



 
 
### 9200-UPDATE-RECORD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1892-1895</code></span>
</div>
Parágrafo de saída utilizado para finalizar o processamento de atualização de registros, retornando o controle ao programa chamador após a conclusão das operações de modificação de dados de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9300-DELETE-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1896-1937</code></span>
</div>
Realiza a exclusão de um registro de tipo de transação do banco de dados DB2, validando a operação e tratando erros específicos. O parágrafo executa um comando DELETE SQL contra a tabela TRANSACTION_TYPE, verifica o SQLCODE retornado e define flags de status apropriadas. Em caso de erro de integridade referencial (SQLCODE -532), exibe mensagem informando sobre registros filhos associados; para outros erros, formata e exibe a mensagem de falha correspondente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE WS-ROW-TR-CODE-IN (I-SELECTED)      TO  DCL-TR-TYPE

     EXEC SQL
          DELETE FROM CARDDEMO.TRANSACTION_TYPE
           WHERE TR_TYPE = :DCL-TR-TYPE
     END-EXEC

     MOVE SQLCODE                             TO WS-DISP-SQLCODE

     EVALUATE
         WHEN SQLCODE =
            EXEC CICS SYNCPOINT END-EXEC
            SET CA-DELETE-SUCCEEDED           TO
            IF WS-NO-INFO-MESSAGE
               SET WS-INFORM-DELETE-SUCCESS   TO
            END-IF
         WHEN SQLCODE = -532
            SET CA-DELETE-REQUESTED           TO

            IF WS-RETURN-MSG-OFF

                'Please delete associated child records first:'
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
            END-IF

            GO TO 9300-DELETE-RECORD-EXIT
         WHEN
            IF WS-RETURN-MSG-OFF

                'Delete failed with message:'
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
            END-IF
            GO TO 9300-DELETE-RECORD-EXIT
     END-EVALUATE
     .
```

</details>
 



 
 
### 9300-DELETE-RECORD-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1938-1941</code></span>
</div>
Parágrafo de saída utilizado para encerrar o processo de exclusão de registros, permitindo o retorno controlado do fluxo de execução após a conclusão das operações de remoção de dados do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9400-OPEN-FORWARD-CURSOR
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1942-1964</code></span>
</div>
Abre o cursor forward C-TR-TYPE-FORWARD para recuperação de registros de tipos de transação do banco de dados DB2. Valida o resultado da operação através do SQLCODE, tratando erros potenciais e formatando mensagens de diagnóstico quando necessário para facilitar a depuração de problemas de acesso aos dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC SQL
          OPEN C-TR-TYPE-FORWARD
     END-EXEC

     MOVE SQLCODE        TO WS-DISP-SQLCODE

     EVALUATE
        WHEN SQLCODE =

        WHEN
*          This is some kind of error. Close Cursor
*          And exit
           SET WS-DB2-ERROR        TO
           IF WS-RETURN-MSG-OFF

                'C-TR-TYPE-FORWARD Open'
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
           END-IF
      END-EVALUATE
      .
```

</details>
 



 
 
### 9400-OPEN-FORWARD-CURSOR-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1965-1969</code></span>
</div>
Parágrafo de saída que finaliza o processamento do cursor forward, liberando recursos e retornando o controle ao ponto de chamada após a conclusão das operações de navegação de registros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9450-CLOSE-FORWARD-CURSOR
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1970-1992</code></span>
</div>
Encerra o cursor forward `C-TR-TYPE-FORWARD` utilizado para navegação em resultados de consultas de tipos de transação no banco de dados DB2. Após o fechamento, valida o SQLCODE e, em caso de erro, registra a ação atual e formata a mensagem de erro para tratamento apropriado no fluxo de processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC SQL
          CLOSE C-TR-TYPE-FORWARD
     END-EXEC

     MOVE SQLCODE        TO WS-DISP-SQLCODE

     EVALUATE
        WHEN SQLCODE =

        WHEN
*          This is some kind of error. Close Cursor
*          And exit
           SET WS-DB2-ERROR        TO
           IF WS-RETURN-MSG-OFF

                'C-TR-TYPE-FORWARD close'
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
           END-IF
      END-EVALUATE
      .
```

</details>
 



 
 
### 9450-CLOSE-FORWARD-CURSOR-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1993-1996</code></span>
</div>
Parágrafo de encerramento que finaliza o processamento do cursor forward, liberando recursos associados e retornando o controle ao fluxo principal do programa após a conclusão das operações de navegação de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9500-OPEN-BACKWARD-CURSOR
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:1997-2020</code></span>
</div>
Abre o cursor DB2 `C-TR-TYPE-BACKWARD` para recuperação de dados de tipos de transação em ordem reversa. Valida o resultado da operação através do SQLCODE, tratando erros potenciais e registrando mensagens de diagnóstico quando necessário para facilitar a depuração de problemas de acesso ao banco de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC SQL
          OPEN C-TR-TYPE-BACKWARD
     END-EXEC

     MOVE SQLCODE        TO WS-DISP-SQLCODE

     EVALUATE
        WHEN SQLCODE =

        WHEN
*          This is some kind of error. Close Cursor
*          And exit
           SET WS-DB2-ERROR        TO
           IF WS-RETURN-MSG-OFF

                'C-TR-TYPE-BACKWARD Open'
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
           END-IF
*
      END-EVALUATE
      .
```

</details>
 



 
 
### 9500-OPEN-BACKWARD-CURSOR-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:2021-2025</code></span>
</div>
Parágrafo de saída que finaliza o processamento do cursor backward, liberando recursos e retornando o controle ao programa chamador após a conclusão das operações de navegação reversa nos dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 



 
 
### 9550-CLOSE-BACK-CURSOR
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:2026-2048</code></span>
</div>
Encerra o cursor DB2 `C-TR-TYPE-BACKWARD` utilizado para navegação reversa em consultas de tipos de transação. Realiza tratamento de erros SQL, capturando o código de retorno e registrando mensagens de erro quando aplicável, garantindo a liberação adequada de recursos do banco de dados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC SQL
          CLOSE C-TR-TYPE-BACKWARD
     END-EXEC

     MOVE SQLCODE        TO WS-DISP-SQLCODE

     EVALUATE
        WHEN SQLCODE =

        WHEN
*          This is some kind of error. Close Cursor
*          And exit
           SET WS-DB2-ERROR        TO
           IF WS-RETURN-MSG-OFF

                'C-TR-TYPE-BACKWARD close'
                                         TO WS-DB2-CURRENT-ACTION
                PERFORM 9999-FORMAT-DB2-MESSAGE
                   THRU 9999-FORMAT-DB2-MESSAGE-EXIT
           END-IF
      END-EVALUATE
      .
```

</details>
 



 
 
### 9550-CLOSE-BACK-CURSOR-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:2049-2065</code></span>
</div>
Parágrafo responsável pelo encerramento e limpeza de recursos ao sair da aplicação, incluindo o fechamento de cursores do banco de dados DB2 e a liberação de estruturas de dados associadas. Incorpora rotinas comuns de tratamento de DB2 e processamento de teclas de função (PFKey), preparando o ambiente para a finalização segura do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
*****************************************************************
*Common Db2 routines
*****************************************************************
     EXEC SQL INCLUDE CSDB2RPY END-EXEC

*****************************************************************
*Common code to store PFKey
*****************************************************************
 COPY 'CSSTRPFY'
     .

*****************************************************************
* Plain text exit - Dont use in production                      *
*****************************************************************
```

</details>
 



 
 
### SEND-PLAIN-TEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:2066-2076</code></span>
</div>
Envia uma mensagem de texto simples ao cliente CICS contendo a resposta armazenada em WS-RETURN-MSG. Este parágrafo é responsável pela transmissão da comunicação de retorno ao terminal ou aplicação cliente, finalizando a interação CICS com o envio dos dados de resposta.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS SEND
               FROM(WS-RETURN-MSG)
               LENGTH(LENGTH OF WS-RETURN-MSG)


     END-EXEC

     EXEC CICS
     END-EXEC
     .
```

</details>
 



 
 
### SEND-PLAIN-TEXT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:2077-2084</code></span>
</div>
Parágrafo utilitário para exibição de texto longo e encerramento do programa, destinado principalmente a fins de depuração e diagnóstico durante o desenvolvimento. Não deve ser utilizado em operações regulares de produção do sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
*****************************************************************
* Display Long text and exit                                    *
* This is primarily for debugging and should not be used in     *
* regular course                                                *
*****************************************************************
```

</details>
 



 
 
### SEND-LONG-TEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:2085-2095</code></span>
</div>
Parágrafo responsável por enviar uma mensagem de texto longo ao terminal do usuário através da interface CICS. Utiliza o comando SEND para transmitir o conteúdo armazenado em WS-LONG-MSG com seu comprimento total, permitindo a comunicação de informações extensas ao operador da aplicação de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS SEND
               FROM(WS-LONG-MSG)
               LENGTH(LENGTH OF WS-LONG-MSG)


     END-EXEC

     EXEC CICS
     END-EXEC
     .
```

</details>
 



 
 
### SEND-LONG-TEXT-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRTLIC.cbl:2096-2098</code></span>
</div>
Parágrafo de saída que encerra o processamento de envio de texto longo, retornando o controle ao programa chamador após a conclusão das operações de transmissão de dados estendidos.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
.
```

</details>
 
 
 
 
 
 

 