# COTRN02C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:1-783</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa CICS que implementa a funcionalidade de adição de novas transações ao arquivo TRANSACT do sistema de gerenciamento de cartões de crédito. O programa valida os dados de entrada (ID da conta, número do cartão, tipo de transação, categoria, valor, datas e informações do comerciante), consulta arquivos de referência cruzada para obter dados relacionados e processa a confirmação do usuário para registrar a transação. Oferece funcionalidades adicionais como limpeza de tela, cópia de dados da última transação e navegação entre programas através de teclas de função.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/PROGRAM/COSGN00C" class="badge">COSGN00C</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/PROGRAM/CSUTLDTC" class="badge">CSUTLDTC</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>

  <a href="/COPYBOOK/COTRN02" class="badge">COTRN02</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:26-26</code></span>
</div>
Seção de configuração do programa COBOL que define os parâmetros e características do ambiente de execução, incluindo especificações de arquivos, dispositivos de entrada/saída e outras configurações necessárias para o funcionamento da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
CONFIGURATION SECTION.
```

</details>
 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:31-96</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis locais e estruturas de dados utilizadas pelo programa COTRN02C para gerenciar transações de cartão de crédito. Inclui variáveis de controle (flags de erro, códigos de resposta), dados de transação (valor, data, identificadores de conta e cartão), parâmetros para chamadas de utilitários de data, e estruturas copiadas que mapeiam telas, mensagens e dados de referência do sistema de cartão de crédito. Essas variáveis suportam a lógica de processamento de consultas e manipulação de transações dentro da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.

       01 WS-VARIABLES.
         05 WS-PGMNAME                 PIC X(08) VALUE 'COTRN02C'.
         05 WS-TRANID                  PIC X(04) VALUE 'CT02'.
         05 WS-MESSAGE                 PIC X(80) VALUE SPACES.
         05 WS-TRANSACT-FILE           PIC X(08) VALUE 'TRANSACT'.
         05 WS-ACCTDAT-FILE            PIC X(08) VALUE 'ACCTDAT '.
         05 WS-CCXREF-FILE             PIC X(08) VALUE 'CCXREF  '.
         05 WS-CXACAIX-FILE            PIC X(08) VALUE 'CXACAIX '.

         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.
           88 ERR-FLG-ON                         VALUE 'Y'.
           88 ERR-FLG-OFF                        VALUE 'N'.
         05 WS-RESP-CD                 PIC S9(09) COMP VALUE ZEROS.
         05 WS-REAS-CD                 PIC S9(09) COMP VALUE ZEROS.
         05 WS-USR-MODIFIED            PIC X(01) VALUE 'N'.
           88 USR-MODIFIED-YES                   VALUE 'Y'.
           88 USR-MODIFIED-NO                    VALUE 'N'.

         05 WS-TRAN-AMT                PIC +99999999.99.
         05 WS-TRAN-DATE               PIC X(08) VALUE '00/00/00'.
         05 WS-ACCT-ID-N               PIC 9(11) VALUE 0.
         05 WS-CARD-NUM-N              PIC 9(16) VALUE 0.
         05 WS-TRAN-ID-N               PIC 9(16) VALUE ZEROS.
         05 WS-TRAN-AMT-N              PIC S9(9)V99 VALUE ZERO.
         05 WS-TRAN-AMT-E              PIC +99999999.99 VALUE ZEROS.
         05 WS-DATE-FORMAT             PIC X(10) VALUE 'YYYY-MM-DD'.

       01 CSUTLDTC-PARM.
          05 CSUTLDTC-DATE                   PIC X(10).
          05 CSUTLDTC-DATE-FORMAT            PIC X(10).
          05 CSUTLDTC-RESULT.
             10 CSUTLDTC-RESULT-SEV-CD       PIC X(04).
             10 FILLER                       PIC X(11).
             10 CSUTLDTC-RESULT-MSG-NUM      PIC X(04).
             10 CSUTLDTC-RESULT-MSG          PIC X(61).

       COPY COCOM01Y.
          05 CDEMO-CT02-INFO.
             10 CDEMO-CT02-TRNID-FIRST     PIC X(16).
             10 CDEMO-CT02-TRNID-LAST      PIC X(16).
             10 CDEMO-CT02-PAGE-NUM        PIC 9(08).
             10 CDEMO-CT02-NEXT-PAGE-FLG   PIC X(01) VALUE 'N'.
                88 NEXT-PAGE-YES                     VALUE 'Y'.
                88 NEXT-PAGE-NO                      VALUE 'N'.
             10 CDEMO-CT02-TRN-SEL-FLG     PIC X(01).
             10 CDEMO-CT02-TRN-SELECTED    PIC X(16).

       COPY COTRN02.

       COPY COTTL01Y.
       COPY CSDAT01Y.
       COPY CSMSG01Y.

       COPY CVTRA05Y.
       COPY CVACT01Y.
       COPY CVACT03Y.

       COPY DFHAID.
       COPY DFHBMSCA.

      *----------------------------------------------------------------*
      *                        LINKAGE SECTION
      *----------------------------------------------------------------*
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:96-103</code></span>
</div>
A seção de ligação que define a área de comunicação (COMMAREA) utilizada para passar dados entre programas CICS. Contém um buffer de tamanho variável (até 32.767 bytes) que recebe informações do programa chamador, permitindo a integração entre diferentes módulos da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       LINKAGE SECTION.
       01  DFHCOMMAREA.
         05  LK-COMMAREA                           PIC X(01)
             OCCURS 1 TO 32767 TIMES DEPENDING ON EIBCALEN.

      *----------------------------------------------------------------*
      *
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:107-163</code></span>
</div>
Parágrafo principal que controla o fluxo de processamento da transação de adição de cartão. Inicializa flags de erro e mensagem, valida a entrada da COMMAREA e, se for a primeira execução, prepara a tela inicial com dados pré-selecionados. Para execuções subsequentes, recebe dados da tela e processa as teclas de função (ENTER para validação, PF3 para retorno, PF4 para limpeza, PF5 para cópia de dados anteriores), retornando à transação com a COMMAREA atualizada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET ERR-FLG-OFF     TO TRUE
           SET USR-MODIFIED-NO TO TRUE

           MOVE SPACES TO WS-MESSAGE
                          ERRMSGO OF COTRN2AO

           IF EIBCALEN = 0
               MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM
               PERFORM RETURN-TO-PREV-SCREEN
           ELSE
               MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
               IF NOT CDEMO-PGM-REENTER
                   SET CDEMO-PGM-REENTER    TO TRUE
                   MOVE LOW-VALUES          TO COTRN2AO
                   MOVE -1       TO ACTIDINL OF COTRN2AI
                   IF CDEMO-CT02-TRN-SELECTED NOT =
                                              SPACES AND LOW-VALUES
                       MOVE CDEMO-CT02-TRN-SELECTED TO
                            CARDNINI OF COTRN2AI
                       PERFORM PROCESS-ENTER-KEY
                   END-IF
                   PERFORM SEND-TRNADD-SCREEN
               ELSE
                   PERFORM RECEIVE-TRNADD-SCREEN
                   EVALUATE EIBAID
                       WHEN DFHENTER
                           PERFORM PROCESS-ENTER-KEY
                       WHEN DFHPF3
                           IF CDEMO-FROM-PROGRAM = SPACES OR LOW-VALUES
                               MOVE 'COMEN01C' TO CDEMO-TO-PROGRAM
                           ELSE
                               MOVE CDEMO-FROM-PROGRAM TO
                               CDEMO-TO-PROGRAM
                           END-IF
                           PERFORM RETURN-TO-PREV-SCREEN
                       WHEN DFHPF4
                           PERFORM CLEAR-CURRENT-SCREEN
                       WHEN DFHPF5
                           PERFORM COPY-LAST-TRAN-DATA
                       WHEN OTHER
                           MOVE 'Y'                       TO WS-ERR-FLG
                           MOVE CCDA-MSG-INVALID-KEY      TO WS-MESSAGE
                           PERFORM SEND-TRNADD-SCREEN
                   END-EVALUATE
               END-IF
           END-IF

           EXEC CICS RETURN
                     TRANSID (WS-TRANID)
                     COMMAREA (CARDDEMO-COMMAREA)
           END-EXEC.

      *----------------------------------------------------------------*
      *                      PROCESS-ENTER-KEY
      *----------------------------------------------------------------*
```

</details>
 



 
 
### PROCESS-ENTER-KEY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:164-192</code></span>
</div>
Processa a confirmação do usuário para adicionar uma transação de cartão de crédito. Valida os campos de entrada (chave e dados), avalia a resposta de confirmação (Y/N) e executa a adição da transação ou exibe mensagens de erro e reapresenta a tela de entrada conforme necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM VALIDATE-INPUT-KEY-FIELDS
           PERFORM VALIDATE-INPUT-DATA-FIELDS.

           EVALUATE CONFIRMI OF COTRN2AI
               WHEN 'Y'
               WHEN 'y'
                   PERFORM ADD-TRANSACTION
               WHEN 'N'
               WHEN 'n'
               WHEN SPACES
               WHEN LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Confirm to add this transaction...'
                                TO WS-MESSAGE
                   MOVE -1      TO CONFIRML OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Invalid value. Valid values are (Y/N)...'
                                TO WS-MESSAGE
                   MOVE -1      TO CONFIRML OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      VALIDATE-INPUT-KEY-FIELDS
      *----------------------------------------------------------------*
```

</details>
 



 
 
### VALIDATE-INPUT-KEY-FIELDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:193-234</code></span>
</div>
Valida os campos-chave de entrada (ID da Conta ou Número do Cartão) na tela de transação, garantindo que sejam numéricos e não vazios. Realiza a conversão dos valores inseridos para formato numérico e consulta os arquivos de referência cruzada (CXACAIX e CCXREF) para recuperar os dados relacionados (número do cartão ou ID da conta). Exibe mensagens de erro e destaca o campo inválido quando a validação falha ou quando nenhum dos campos obrigatórios é preenchido.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EVALUATE TRUE
               WHEN ACTIDINI OF COTRN2AI NOT = SPACES AND LOW-VALUES
                   IF ACTIDINI OF COTRN2AI IS NOT NUMERIC
                       MOVE 'Y'     TO WS-ERR-FLG
                       MOVE 'Account ID must be Numeric...' TO
                                       WS-MESSAGE
                       MOVE -1       TO ACTIDINL OF COTRN2AI
                       PERFORM SEND-TRNADD-SCREEN
                   END-IF
                   COMPUTE WS-ACCT-ID-N = FUNCTION NUMVAL(ACTIDINI OF
                   COTRN2AI)
                   MOVE WS-ACCT-ID-N            TO XREF-ACCT-ID
                                                ACTIDINI OF COTRN2AI
                   PERFORM READ-CXACAIX-FILE
                   MOVE XREF-CARD-NUM         TO CARDNINI OF COTRN2AI
               WHEN CARDNINI OF COTRN2AI NOT = SPACES AND LOW-VALUES
                   IF CARDNINI OF COTRN2AI IS NOT NUMERIC
                       MOVE 'Y'     TO WS-ERR-FLG
                       MOVE 'Card Number must be Numeric...' TO
                                       WS-MESSAGE
                       MOVE -1       TO CARDNINL OF COTRN2AI
                       PERFORM SEND-TRNADD-SCREEN
                   END-IF
                   COMPUTE WS-CARD-NUM-N = FUNCTION NUMVAL(CARDNINI OF
                   COTRN2AI)
                   MOVE WS-CARD-NUM-N        TO XREF-CARD-NUM
                                                CARDNINI OF COTRN2AI
                   PERFORM READ-CCXREF-FILE
                   MOVE XREF-ACCT-ID         TO ACTIDINI OF COTRN2AI
               WHEN OTHER
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Account or Card Number must be entered...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                 VALIDATE-INPUT-DATA-FIELDS
      *----------------------------------------------------------------*
```

</details>
 



 
 
### VALIDATE-INPUT-DATA-FIELDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:235-441</code></span>
</div>
Valida os campos de entrada da tela de adição de transações, verificando se campos obrigatórios estão preenchidos, se possuem o tipo de dado correto (numérico, formato de data YYYY-MM-DD, formato de valor monetário) e se as datas são válidas através da chamada ao utilitário CSUTLDTC. Em caso de erro em qualquer validação, define a flag de erro, exibe mensagem de erro específica e reenvia a tela com o campo em foco destacado para correção.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF ERR-FLG-ON
               MOVE SPACES      TO TTYPCDI  OF COTRN2AI
                                   TCATCDI  OF COTRN2AI
                                   TRNSRCI  OF COTRN2AI
                                   TRNAMTI  OF COTRN2AI
                                   TDESCI   OF COTRN2AI
                                   TORIGDTI OF COTRN2AI
                                   TPROCDTI OF COTRN2AI
                                   MIDI     OF COTRN2AI
                                   MNAMEI   OF COTRN2AI
                                   MCITYI   OF COTRN2AI
                                   MZIPI    OF COTRN2AI
           END-IF.

           EVALUATE TRUE
               WHEN TTYPCDI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Type CD can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TTYPCDL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN TCATCDI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Category CD can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TCATCDL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN TRNSRCI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Source can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TRNSRCL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN TDESCI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Description can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TDESCL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN TRNAMTI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Amount can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TRNAMTL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN TORIGDTI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Orig Date can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TORIGDTL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN TPROCDTI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Proc Date can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TPROCDTL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN MIDI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Merchant ID can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO MIDL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN MNAMEI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Merchant Name can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO MNAMEL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN MCITYI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Merchant City can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO MCITYL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN MZIPI OF COTRN2AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Merchant Zip can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO MZIPL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   CONTINUE
           END-EVALUATE.

           EVALUATE TRUE
               WHEN TTYPCDI OF COTRN2AI NOT NUMERIC
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Type CD must be Numeric...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TTYPCDL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN TCATCDI OF COTRN2AI NOT NUMERIC
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Category CD must be Numeric...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TCATCDL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   CONTINUE
           END-EVALUATE

           EVALUATE TRUE
               WHEN TRNAMTI OF COTRN2AI(1:1) NOT EQUAL '-' AND '+'
               WHEN TRNAMTI OF COTRN2AI(2:8) NOT NUMERIC
               WHEN TRNAMTI OF COTRN2AI(10:1) NOT = '.'
               WHEN TRNAMTI OF COTRN2AI(11:2) IS NOT NUMERIC
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Amount should be in format -99999999.99' TO
                                   WS-MESSAGE
                   MOVE -1       TO TRNAMTL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   CONTINUE
           END-EVALUATE

           EVALUATE TRUE
               WHEN TORIGDTI OF COTRN2AI(1:4) IS NOT NUMERIC
               WHEN TORIGDTI OF COTRN2AI(5:1) NOT EQUAL '-'
               WHEN TORIGDTI OF COTRN2AI(6:2) NOT NUMERIC
               WHEN TORIGDTI OF COTRN2AI(8:1) NOT EQUAL '-'
               WHEN TORIGDTI OF COTRN2AI(9:2) NOT NUMERIC
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Orig Date should be in format YYYY-MM-DD' TO
                                   WS-MESSAGE
                   MOVE -1       TO TORIGDTL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   CONTINUE
           END-EVALUATE

           EVALUATE TRUE
               WHEN TPROCDTI OF COTRN2AI(1:4) IS NOT NUMERIC
               WHEN TPROCDTI OF COTRN2AI(5:1) NOT EQUAL '-'
               WHEN TPROCDTI OF COTRN2AI(6:2) NOT NUMERIC
               WHEN TPROCDTI OF COTRN2AI(8:1) NOT EQUAL '-'
               WHEN TPROCDTI OF COTRN2AI(9:2) NOT NUMERIC
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Proc Date should be in format YYYY-MM-DD' TO
                                   WS-MESSAGE
                   MOVE -1       TO TPROCDTL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   CONTINUE
           END-EVALUATE

           COMPUTE WS-TRAN-AMT-N = FUNCTION NUMVAL-C(TRNAMTI OF
           COTRN2AI)
           MOVE WS-TRAN-AMT-N TO WS-TRAN-AMT-E
           MOVE WS-TRAN-AMT-E TO TRNAMTI OF COTRN2AI


           MOVE TORIGDTI OF COTRN2AI TO CSUTLDTC-DATE
           MOVE WS-DATE-FORMAT       TO CSUTLDTC-DATE-FORMAT
           MOVE SPACES               TO CSUTLDTC-RESULT

           CALL 'CSUTLDTC' USING   CSUTLDTC-DATE
                                   CSUTLDTC-DATE-FORMAT
                                   CSUTLDTC-RESULT

           IF CSUTLDTC-RESULT-SEV-CD = '0000'
               CONTINUE
           ELSE
               IF CSUTLDTC-RESULT-MSG-NUM NOT = '2513'
                   MOVE 'Orig Date - Not a valid date...'
                     TO WS-MESSAGE
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE -1       TO TORIGDTL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               END-IF
           END-IF

           MOVE TPROCDTI OF COTRN2AI TO CSUTLDTC-DATE
           MOVE WS-DATE-FORMAT       TO CSUTLDTC-DATE-FORMAT
           MOVE SPACES               TO CSUTLDTC-RESULT

           CALL 'CSUTLDTC' USING   CSUTLDTC-DATE
                                   CSUTLDTC-DATE-FORMAT
                                   CSUTLDTC-RESULT

           IF CSUTLDTC-RESULT-SEV-CD = '0000'
               CONTINUE
           ELSE
               IF CSUTLDTC-RESULT-MSG-NUM NOT = '2513'
                   MOVE 'Proc Date - Not a valid date...'
                     TO WS-MESSAGE
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE -1       TO TPROCDTL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               END-IF
           END-IF


           IF MIDI OF COTRN2AI IS NOT NUMERIC
               MOVE 'Y'     TO WS-ERR-FLG
               MOVE 'Merchant ID must be Numeric...' TO
                               WS-MESSAGE
               MOVE -1       TO MIDL OF COTRN2AI
               PERFORM SEND-TRNADD-SCREEN
           END-IF
           .

      *----------------------------------------------------------------*
      *                        ADD-TRANSACTION
      *----------------------------------------------------------------*
```

</details>
 



 
 
### ADD-TRANSACTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:442-470</code></span>
</div>
Parágrafo responsável por adicionar uma nova transação ao arquivo de transações. Recupera o último ID de transação existente, incrementa-o para gerar um novo identificador único, e popula o registro de transação com dados capturados da tela de entrada (COTRN2AI), incluindo tipo, categoria, valor, informações do cartão e dados do comerciante. Ao final, persiste o novo registro no arquivo de transações através de uma operação de escrita.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE HIGH-VALUES TO TRAN-ID
           PERFORM STARTBR-TRANSACT-FILE
           PERFORM READPREV-TRANSACT-FILE
           PERFORM ENDBR-TRANSACT-FILE
           MOVE TRAN-ID     TO WS-TRAN-ID-N
           ADD 1 TO WS-TRAN-ID-N
           INITIALIZE TRAN-RECORD
           MOVE WS-TRAN-ID-N         TO TRAN-ID
           MOVE TTYPCDI  OF COTRN2AI TO TRAN-TYPE-CD
           MOVE TCATCDI  OF COTRN2AI TO TRAN-CAT-CD
           MOVE TRNSRCI  OF COTRN2AI TO TRAN-SOURCE
           MOVE TDESCI   OF COTRN2AI TO TRAN-DESC
           COMPUTE WS-TRAN-AMT-N = FUNCTION NUMVAL-C(TRNAMTI OF
           COTRN2AI)
           MOVE WS-TRAN-AMT-N TO TRAN-AMT
           MOVE CARDNINI OF COTRN2AI TO TRAN-CARD-NUM
           MOVE MIDI     OF COTRN2AI TO TRAN-MERCHANT-ID
           MOVE MNAMEI   OF COTRN2AI TO TRAN-MERCHANT-NAME
           MOVE MCITYI   OF COTRN2AI TO TRAN-MERCHANT-CITY
           MOVE MZIPI    OF COTRN2AI TO TRAN-MERCHANT-ZIP
           MOVE TORIGDTI OF COTRN2AI TO TRAN-ORIG-TS
           MOVE TPROCDTI OF COTRN2AI TO TRAN-PROC-TS
           PERFORM WRITE-TRANSACT-FILE.

      *----------------------------------------------------------------*
      *                      COPY-LAST-TRAN-DATA
      *----------------------------------------------------------------*
```

</details>
 



 
 
### COPY-LAST-TRAN-DATA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:471-499</code></span>
</div>
Recupera os dados da última transação do arquivo de transações e popula os campos da tela de detalhes de transação (COTRN2AI). O parágrafo valida as chaves de entrada, posiciona o cursor no arquivo de transações usando operações de browse (STARTBR, READPREV, ENDBR), e transfere os dados da transação (tipo, categoria, origem, valor, descrição, timestamps, e informações do comerciante) para os campos de entrada da interface, permitindo que o usuário visualize e processe a transação anterior.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM VALIDATE-INPUT-KEY-FIELDS

           MOVE HIGH-VALUES TO TRAN-ID
           PERFORM STARTBR-TRANSACT-FILE
           PERFORM READPREV-TRANSACT-FILE
           PERFORM ENDBR-TRANSACT-FILE

           IF NOT ERR-FLG-ON
               MOVE TRAN-AMT TO WS-TRAN-AMT-E
               MOVE TRAN-TYPE-CD        TO TTYPCDI  OF COTRN2AI
               MOVE TRAN-CAT-CD         TO TCATCDI  OF COTRN2AI
               MOVE TRAN-SOURCE         TO TRNSRCI  OF COTRN2AI
               MOVE WS-TRAN-AMT-E       TO TRNAMTI  OF COTRN2AI
               MOVE TRAN-DESC           TO TDESCI   OF COTRN2AI
               MOVE TRAN-ORIG-TS        TO TORIGDTI OF COTRN2AI
               MOVE TRAN-PROC-TS        TO TPROCDTI OF COTRN2AI
               MOVE TRAN-MERCHANT-ID    TO MIDI     OF COTRN2AI
               MOVE TRAN-MERCHANT-NAME  TO MNAMEI   OF COTRN2AI
               MOVE TRAN-MERCHANT-CITY  TO MCITYI   OF COTRN2AI
               MOVE TRAN-MERCHANT-ZIP   TO MZIPI    OF COTRN2AI
           END-IF

           PERFORM PROCESS-ENTER-KEY.

      *----------------------------------------------------------------*
      *                      RETURN-TO-PREV-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RETURN-TO-PREV-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:500-515</code></span>
</div>
Realiza a transferência de controle para a tela anterior no fluxo de navegação da aplicação. Se nenhum programa de destino foi especificado, retorna para a tela de login (COSGN00C). Preserva o contexto da transação atual (ID da transação e nome do programa) na área de comunicação compartilhada antes de executar a transferência via XCTL, permitindo rastreamento do histórico de navegação entre telas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF CDEMO-TO-PROGRAM = LOW-VALUES OR SPACES
               MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM
           END-IF
           MOVE WS-TRANID    TO CDEMO-FROM-TRANID
           MOVE WS-PGMNAME   TO CDEMO-FROM-PROGRAM
           MOVE ZEROS        TO CDEMO-PGM-CONTEXT
           EXEC CICS
               XCTL PROGRAM(CDEMO-TO-PROGRAM)
               COMMAREA(CARDDEMO-COMMAREA)
           END-EXEC.

      *----------------------------------------------------------------*
      *                      SEND-TRNADD-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### SEND-TRNADD-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:516-538</code></span>
</div>
Envia a tela de adição de transação (COTRN2A) para o usuário, populando as informações de cabeçalho e exibindo mensagens de erro quando aplicável. Após enviar o mapa, retorna o controle ao CICS mantendo o contexto da transação através da COMMAREA para processamento subsequente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM POPULATE-HEADER-INFO

           MOVE WS-MESSAGE TO ERRMSGO OF COTRN2AO

           EXEC CICS SEND
                     MAP('COTRN2A')
                     MAPSET('COTRN02')
                     FROM(COTRN2AO)
                     ERASE
                     CURSOR
           END-EXEC.

           EXEC CICS RETURN
                     TRANSID (WS-TRANID)
                     COMMAREA (CARDDEMO-COMMAREA)
      *              LENGTH(LENGTH OF CARDDEMO-COMMAREA)
           END-EXEC.

      *----------------------------------------------------------------*
      *                      RECEIVE-TRNADD-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RECEIVE-TRNADD-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:539-551</code></span>
</div>
Recebe dados da tela de adição de transações (MAP COTRN2A) através do CICS, armazenando as informações inseridas pelo usuário na estrutura COTRN2AI e capturando códigos de resposta para tratamento de erros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE
                     MAP('COTRN2A')
                     MAPSET('COTRN02')
                     INTO(COTRN2AI)
                     RESP(WS-RESP-CD)
                     RESP2(WS-REAS-CD)
           END-EXEC.

      *----------------------------------------------------------------*
      *                      POPULATE-HEADER-INFO
      *----------------------------------------------------------------*
```

</details>
 



 
 
### POPULATE-HEADER-INFO
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:552-575</code></span>
</div>
Popula os campos de cabeçalho da tela com informações do sistema e da transação. Extrai a data e hora atual do sistema, formata-as nos padrões MM-DD-YY e HH-MM-SS respectivamente, e move os títulos, identificadores de transação e programa para os campos de saída da MAP COTRN2AO, preparando a interface para exibição ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA

           MOVE CCDA-TITLE01           TO TITLE01O OF COTRN2AO
           MOVE CCDA-TITLE02           TO TITLE02O OF COTRN2AO
           MOVE WS-TRANID              TO TRNNAMEO OF COTRN2AO
           MOVE WS-PGMNAME             TO PGMNAMEO OF COTRN2AO

           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY

           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF COTRN2AO

           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS

           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF COTRN2AO.

      *----------------------------------------------------------------*
      *                      READ-CXACAIX-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### READ-CXACAIX-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:576-608</code></span>
</div>
Realiza a leitura de um registro no arquivo XREF indexado (AIX) do CICS utilizando o ID da conta como chave de busca. Avalia o código de resposta da operação, tratando três cenários: sucesso na leitura, registro não encontrado (exibindo mensagem de erro e reenviando a tela de transação) e outros erros de acesso ao arquivo (registrando os códigos de resposta e motivo, além de exibir mensagem de erro genérica).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS READ
                DATASET   (WS-CXACAIX-FILE)
                INTO      (CARD-XREF-RECORD)
                LENGTH    (LENGTH OF CARD-XREF-RECORD)
                RIDFLD    (XREF-ACCT-ID)
                KEYLENGTH (LENGTH OF XREF-ACCT-ID)
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                   CONTINUE
               WHEN DFHRESP(NOTFND)
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Account ID NOT found...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to lookup Acct in XREF AIX file...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      READ-CCXREF-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### READ-CCXREF-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:609-641</code></span>
</div>
Realiza a leitura de um registro no arquivo de referência cruzada de cartões (CCXREF) usando CICS, buscando pelo número do cartão. Valida o resultado da operação e, em caso de sucesso, continua o processamento; se o cartão não for encontrado ou ocorrer erro, define um sinalizador de erro, armazena uma mensagem descritiva e exibe a tela de transação para o usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS READ
                DATASET   (WS-CCXREF-FILE)
                INTO      (CARD-XREF-RECORD)
                LENGTH    (LENGTH OF CARD-XREF-RECORD)
                RIDFLD    (XREF-CARD-NUM)
                KEYLENGTH (LENGTH OF XREF-CARD-NUM)
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                   CONTINUE
               WHEN DFHRESP(NOTFND)
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Card Number NOT found...' TO
                                   WS-MESSAGE
                   MOVE -1       TO CARDNINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to lookup Card # in XREF file...' TO
                                   WS-MESSAGE
                   MOVE -1       TO CARDNINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                    STARTBR-TRANSACT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### STARTBR-TRANSACT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:642-672</code></span>
</div>
Inicia uma busca sequencial (browse) no arquivo de transações CICS usando o ID da transação como chave de posicionamento. O parágrafo trata os diferentes códigos de resposta da operação: se bem-sucedido, continua o processamento; se a transação não for encontrada ou ocorrer erro, define um flag de erro, armazena uma mensagem descritiva e retorna à tela de adição de transações para que o usuário corrija a entrada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS STARTBR
                DATASET   (WS-TRANSACT-FILE)
                RIDFLD    (TRAN-ID)
                KEYLENGTH (LENGTH OF TRAN-ID)
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                   CONTINUE
               WHEN DFHRESP(NOTFND)
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Transaction ID NOT found...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to lookup Transaction...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                    READPREV-TRANSACT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### READPREV-TRANSACT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:673-701</code></span>
</div>
Lê o registro anterior do arquivo de transações usando CICS READPREV, navegando para trás na sequência de chaves de transação. Trata três cenários: sucesso na leitura, fim do arquivo (zerando o ID da transação) e erros, exibindo mensagens de diagnóstico e retornando à tela de adição de transações quando falhas ocorrem.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS READPREV
                DATASET   (WS-TRANSACT-FILE)
                INTO      (TRAN-RECORD)
                LENGTH    (LENGTH OF TRAN-RECORD)
                RIDFLD    (TRAN-ID)
                KEYLENGTH (LENGTH OF TRAN-ID)
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                   CONTINUE
               WHEN DFHRESP(ENDFILE)
                   MOVE ZEROS TO TRAN-ID
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to lookup Transaction...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                    ENDBR-TRANSACT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### ENDBR-TRANSACT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:702-710</code></span>
</div>
Encerra o browse (navegação) do arquivo de transações CICS, liberando os recursos associados à leitura sequencial do dataset de transações do sistema de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS ENDBR
                DATASET   (WS-TRANSACT-FILE)
           END-EXEC.

      *----------------------------------------------------------------*
      *                    WRITE-TRANSACT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### WRITE-TRANSACT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:711-753</code></span>
</div>
Escreve um registro de transação no arquivo VSAM de transações usando CICS, tratando os diferentes códigos de resposta da operação. Em caso de sucesso, inicializa os campos, constrói uma mensagem de confirmação com o ID da transação gerado e envia a tela de adição de transação. Para erros de chave duplicada, exibe mensagem de erro indicando que o ID da transação já existe. Para outros erros, registra os códigos de resposta e apresenta mensagem genérica de falha, posicionando o cursor no campo de entrada do ID da transação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS WRITE
                DATASET   (WS-TRANSACT-FILE)
                FROM      (TRAN-RECORD)
                LENGTH    (LENGTH OF TRAN-RECORD)
                RIDFLD    (TRAN-ID)
                KEYLENGTH (LENGTH OF TRAN-ID)
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                   PERFORM INITIALIZE-ALL-FIELDS
                   MOVE SPACES             TO WS-MESSAGE
                   MOVE DFHGREEN           TO ERRMSGC  OF COTRN2AO
                   STRING 'Transaction added successfully. '
                                               DELIMITED BY SIZE
                     ' Your Tran ID is ' DELIMITED BY SIZE
                          TRAN-ID  DELIMITED BY SPACE
                          '.' DELIMITED BY SIZE
                     INTO WS-MESSAGE
                   PERFORM SEND-TRNADD-SCREEN
               WHEN DFHRESP(DUPKEY)
               WHEN DFHRESP(DUPREC)
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Tran ID already exist...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to Add Transaction...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COTRN2AI
                   PERFORM SEND-TRNADD-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                    CLEAR-CURRENT-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### CLEAR-CURRENT-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:754-761</code></span>
</div>
Parágrafo responsável por limpar a tela atual e preparar a interface para uma nova operação. Executa a inicialização de todos os campos de dados e envia a tela de adição de transação (TRNADD) para o usuário, garantindo um estado limpo e consistente da aplicação antes de processar novas entradas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM INITIALIZE-ALL-FIELDS.
           PERFORM SEND-TRNADD-SCREEN.

      *----------------------------------------------------------------*
      *                    INITIALIZE-ALL-FIELDS
      *----------------------------------------------------------------*
```

</details>
 



 
 
### INITIALIZE-ALL-FIELDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:762-778</code></span>
</div>
Inicializa todos os campos da tela de transação (COTRN2AI) com valores padrão, definindo o comprimento do campo de ID de atividade como -1 (indicando campo vazio) e limpando todos os demais campos de entrada com espaços em branco. Este procedimento prepara a interface para receber novos dados de transação de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE -1              TO ACTIDINL OF COTRN2AI
           MOVE SPACES          TO ACTIDINI OF COTRN2AI
                                   CARDNINI OF COTRN2AI
                                   TTYPCDI  OF COTRN2AI
                                   TCATCDI  OF COTRN2AI
                                   TRNSRCI  OF COTRN2AI
                                   TRNAMTI  OF COTRN2AI
                                   TDESCI   OF COTRN2AI
                                   TORIGDTI OF COTRN2AI
                                   TPROCDTI OF COTRN2AI
                                   MIDI     OF COTRN2AI
                                   MNAMEI   OF COTRN2AI
                                   MCITYI   OF COTRN2AI
                                   MZIPI    OF COTRN2AI
                                   CONFIRMI OF COTRN2AI
```

</details>
 



 
 
### WS-MESSAGE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN02C.cbl:779-783</code></span>
</div>
Parágrafo de trabalho utilizado para armazenar mensagens de controle e informações de versão do sistema CardDemo, facilitando o rastreamento de versões e a comunicação de status durante a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*
      * Ver: CardDemo_v1.0-15-g27d6c6f-68 Date: 2022-07-19 23:12:34 CDT
      *
```

</details>
 
 
 
 
 
 

 