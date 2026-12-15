# COBIL00C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:1-572</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa CICS COBOL que processa pagamentos de faturas de cartão de crédito, permitindo que o usuário confirme e execute o pagamento do saldo total da conta. O programa valida o ID da conta, verifica se há saldo a pagar, gera um registro de transação com timestamp atual e atualiza o saldo da conta após o pagamento confirmado. Utiliza arquivos VSAM (ACCTDAT, TRANSACT e CXACAIX) para persistência de dados e comunica-se com a tela de interface através de mapas BMS (COBIL0A).


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/PROGRAM/COSGN00C" class="badge">COSGN00C</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/COPYBOOK/COBIL00" class="badge">COBIL00</a>

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:27-27</code></span>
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
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:32-88</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis locais e estruturas de dados utilizadas pelo programa COBIL00C para gerenciar transações de cartão de crédito. Contém flags de controle (erro, modificação de usuário, confirmação de pagamento), variáveis de identificação (ID de programa, ID de transação, nomes de arquivos), dados monetários (valor da transação, saldo atual) e informações temporais. Integra múltiplas copybooks que definem estruturas de dados compartilhadas para informações de transação, conta, mensagens e controles de interface CICS/BMS, fornecendo o contexto necessário para processar operações de cartão de crédito e gerenciar a navegação entre páginas de resultados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.

       01 WS-VARIABLES.
         05 WS-PGMNAME                 PIC X(08) VALUE 'COBIL00C'.
         05 WS-TRANID                  PIC X(04) VALUE 'CB00'.
         05 WS-MESSAGE                 PIC X(80) VALUE SPACES.
         05 WS-TRANSACT-FILE           PIC X(08) VALUE 'TRANSACT'.
         05 WS-ACCTDAT-FILE            PIC X(08) VALUE 'ACCTDAT '.
         05 WS-CXACAIX-FILE            PIC X(08) VALUE 'CXACAIX '.
         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.
           88 ERR-FLG-ON                         VALUE 'Y'.
           88 ERR-FLG-OFF                        VALUE 'N'.
         05 WS-RESP-CD                 PIC S9(09) COMP VALUE ZEROS.
         05 WS-REAS-CD                 PIC S9(09) COMP VALUE ZEROS.
         05 WS-USR-MODIFIED            PIC X(01) VALUE 'N'.
           88 USR-MODIFIED-YES                   VALUE 'Y'.
           88 USR-MODIFIED-NO                    VALUE 'N'.
         05 WS-CONF-PAY-FLG            PIC X(01) VALUE 'N'.
           88 CONF-PAY-YES                       VALUE 'Y'.
           88 CONF-PAY-NO                        VALUE 'N'.

         05 WS-TRAN-AMT                PIC +99999999.99.
         05 WS-CURR-BAL                PIC +9999999999.99.
         05 WS-TRAN-ID-NUM             PIC 9(16) VALUE ZEROS.
         05 WS-TRAN-DATE               PIC X(08) VALUE '00/00/00'.
         05 WS-ABS-TIME                PIC S9(15) COMP-3 VALUE 0.
         05 WS-CUR-DATE-X10            PIC X(10) VALUE SPACES.
         05 WS-CUR-TIME-X08            PIC X(08) VALUE SPACES.

       COPY COCOM01Y.
          05 CDEMO-CB00-INFO.
             10 CDEMO-CB00-TRNID-FIRST     PIC X(16).
             10 CDEMO-CB00-TRNID-LAST      PIC X(16).
             10 CDEMO-CB00-PAGE-NUM        PIC 9(08).
             10 CDEMO-CB00-NEXT-PAGE-FLG   PIC X(01) VALUE 'N'.
                88 NEXT-PAGE-YES                     VALUE 'Y'.
                88 NEXT-PAGE-NO                      VALUE 'N'.
             10 CDEMO-CB00-TRN-SEL-FLG     PIC X(01).
             10 CDEMO-CB00-TRN-SELECTED    PIC X(16).

       COPY COBIL00.

       COPY COTTL01Y.
       COPY CSDAT01Y.
       COPY CSMSG01Y.

       COPY CVACT01Y.
       COPY CVACT03Y.
       COPY CVTRA05Y.

       COPY DFHAID.
       COPY DFHBMSCA.

      *----------------------------------------------------------------*
      *                        LINKAGE SECTION
      *----------------------------------------------------------------*
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:88-95</code></span>
</div>
A seção de ligação que define a área de comunicação (COMMAREA) utilizada para passar dados entre programas CICS. Contém um buffer de tamanho variável (até 32.767 bytes) que recebe informações do programa chamador através da variável de sistema EIBCALEN, permitindo a troca de dados entre transações e programas na aplicação de gerenciamento de cartão de crédito.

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
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:99-153</code></span>
</div>
Parágrafo principal que controla o fluxo de execução da tela de pagamento de contas (BILLPAY). Inicializa flags de erro e mensagens, valida a entrada do usuário através da COMMAREA, e processa as ações do teclado (ENTER, PF3, PF4) para navegar entre telas, processar transações selecionadas ou limpar a tela. Retorna o controle ao CICS mantendo o contexto da transação na COMMAREA para comunicação entre programas.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET ERR-FLG-OFF     TO TRUE
           SET USR-MODIFIED-NO TO TRUE

           MOVE SPACES TO WS-MESSAGE
                          ERRMSGO OF COBIL0AO

           IF EIBCALEN = 0
               MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM
               PERFORM RETURN-TO-PREV-SCREEN
           ELSE
               MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
               IF NOT CDEMO-PGM-REENTER
                   SET CDEMO-PGM-REENTER    TO TRUE
                   MOVE LOW-VALUES          TO COBIL0AO
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   IF CDEMO-CB00-TRN-SELECTED NOT =
                                              SPACES AND LOW-VALUES
                       MOVE CDEMO-CB00-TRN-SELECTED TO
                            ACTIDINI OF COBIL0AI
                       PERFORM PROCESS-ENTER-KEY
                   END-IF
                   PERFORM SEND-BILLPAY-SCREEN
               ELSE
                   PERFORM RECEIVE-BILLPAY-SCREEN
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
                       WHEN OTHER
                           MOVE 'Y'                       TO WS-ERR-FLG
                           MOVE CCDA-MSG-INVALID-KEY      TO WS-MESSAGE
                           PERFORM SEND-BILLPAY-SCREEN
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
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:154-248</code></span>
</div>
Processa a entrada do usuário na tela de pagamento de contas, validando o ID da conta e o campo de confirmação. Quando confirmado, recupera o saldo atual da conta, gera um novo registro de transação com tipo "02" (pagamento de conta), atualiza o saldo da conta subtraindo o valor pago e persiste as alterações no arquivo de contas. Exibe mensagens de erro apropriadas para entradas inválidas, contas vazias ou saldos zerados.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET CONF-PAY-NO TO TRUE

           EVALUATE TRUE
               WHEN ACTIDINI OF COBIL0AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Acct ID can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
               WHEN OTHER
                   CONTINUE
           END-EVALUATE

           IF NOT ERR-FLG-ON
               MOVE ACTIDINI  OF COBIL0AI TO ACCT-ID
                                             XREF-ACCT-ID

               EVALUATE CONFIRMI OF COBIL0AI
                   WHEN 'Y'
                   WHEN 'y'
                       SET CONF-PAY-YES TO TRUE
                       PERFORM READ-ACCTDAT-FILE
                   WHEN 'N'
                   WHEN 'n'
                       PERFORM CLEAR-CURRENT-SCREEN
                       MOVE 'Y'     TO WS-ERR-FLG
                   WHEN SPACES
                   WHEN LOW-VALUES
                       PERFORM READ-ACCTDAT-FILE
                   WHEN OTHER
                       MOVE 'Y'     TO WS-ERR-FLG
                       MOVE 'Invalid value. Valid values are (Y/N)...'
                                    TO WS-MESSAGE
                       MOVE -1      TO CONFIRML OF COBIL0AI
                       PERFORM SEND-BILLPAY-SCREEN
               END-EVALUATE

               MOVE ACCT-CURR-BAL TO WS-CURR-BAL
               MOVE WS-CURR-BAL   TO CURBALI    OF COBIL0AI
           END-IF

           IF NOT ERR-FLG-ON
               IF ACCT-CURR-BAL <= ZEROS AND
                  ACTIDINI OF COBIL0AI NOT = SPACES AND LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'You have nothing to pay...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
               END-IF
           END-IF

           IF NOT ERR-FLG-ON

               IF CONF-PAY-YES
                   PERFORM READ-CXACAIX-FILE
                   MOVE HIGH-VALUES TO TRAN-ID
                   PERFORM STARTBR-TRANSACT-FILE
                   PERFORM READPREV-TRANSACT-FILE
                   PERFORM ENDBR-TRANSACT-FILE
                   MOVE TRAN-ID     TO WS-TRAN-ID-NUM
                   ADD 1 TO WS-TRAN-ID-NUM
                   INITIALIZE TRAN-RECORD
                   MOVE WS-TRAN-ID-NUM       TO TRAN-ID
                   MOVE '02'                 TO TRAN-TYPE-CD
                   MOVE 2                    TO TRAN-CAT-CD
                   MOVE 'POS TERM'           TO TRAN-SOURCE
                   MOVE 'BILL PAYMENT - ONLINE' TO TRAN-DESC
                   MOVE ACCT-CURR-BAL        TO TRAN-AMT
                   MOVE XREF-CARD-NUM        TO TRAN-CARD-NUM
                   MOVE 999999999            TO TRAN-MERCHANT-ID
                   MOVE 'BILL PAYMENT'       TO TRAN-MERCHANT-NAME
                   MOVE 'N/A'                TO TRAN-MERCHANT-CITY
                   MOVE 'N/A'                TO TRAN-MERCHANT-ZIP
                   PERFORM GET-CURRENT-TIMESTAMP
                   MOVE WS-TIMESTAMP         TO TRAN-ORIG-TS
                                                TRAN-PROC-TS
                   PERFORM WRITE-TRANSACT-FILE
                   COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT
                   PERFORM UPDATE-ACCTDAT-FILE
               ELSE
                   MOVE 'Confirm to make a bill payment...' TO
                                   WS-MESSAGE
                   MOVE -1       TO CONFIRML OF COBIL0AI
               END-IF

               PERFORM SEND-BILLPAY-SCREEN

           END-IF.

      *----------------------------------------------------------------*
      *                      GET-CURRENT-TIMESTAMP
      *----------------------------------------------------------------*
```

</details>
 



 
 
### GET-CURRENT-TIMESTAMP
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:249-272</code></span>
</div>
Obtém o timestamp atual do sistema CICS e formata a data e hora em um campo de trabalho padronizado. O parágrafo utiliza ASKTIME para capturar o tempo absoluto do sistema, FORMATTIME para converter em formato legível (YYYYMMDD e HH:MM:SS com separadores), e monta uma string de timestamp completa com data, hora e milissegundos zerados para uso em operações de auditoria e logging da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS ASKTIME
             ABSTIME(WS-ABS-TIME)
           END-EXEC

           EXEC CICS FORMATTIME
             ABSTIME(WS-ABS-TIME)
             YYYYMMDD(WS-CUR-DATE-X10)
             DATESEP('-')
             TIME(WS-CUR-TIME-X08)
             TIMESEP(':')
           END-EXEC

           INITIALIZE WS-TIMESTAMP
           MOVE WS-CUR-DATE-X10 TO WS-TIMESTAMP(01:10)
           MOVE WS-CUR-TIME-X08 TO WS-TIMESTAMP(12:08)
           MOVE ZEROS           TO WS-TIMESTAMP-TM-MS6
           .


      *----------------------------------------------------------------*
      *                      RETURN-TO-PREV-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RETURN-TO-PREV-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:273-288</code></span>
</div>
Realiza a transferência de controle para a tela anterior no fluxo de navegação da aplicação. Se nenhum programa de destino foi especificado, retorna para a tela de login (COSGN00C). Antes da transferência, registra o ID da transação e nome do programa atual na área de comunicação compartilhada (COMMAREA), permitindo que a tela anterior tenha contexto sobre a origem da navegação. Utiliza XCTL do CICS para transferir o controle de forma eficiente, sem manter a pilha de chamadas.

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
      *                      SEND-BILLPAY-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### SEND-BILLPAY-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:289-305</code></span>
</div>
Envia a tela de pagamento de contas (bill pay) para o terminal do usuário, populando informações de cabeçalho e exibindo mensagens de status. Utiliza CICS SEND para transmitir o mapa COBIL0A com limpeza de tela e posicionamento automático do cursor.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM POPULATE-HEADER-INFO

           MOVE WS-MESSAGE TO ERRMSGO OF COBIL0AO

           EXEC CICS SEND
                     MAP('COBIL0A')
                     MAPSET('COBIL00')
                     FROM(COBIL0AO)
                     ERASE
                     CURSOR
           END-EXEC.

      *----------------------------------------------------------------*
      *                      RECEIVE-BILLPAY-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RECEIVE-BILLPAY-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:306-318</code></span>
</div>
Recebe os dados de entrada da tela de pagamento de contas (MAP COBIL0A) do usuário através da interface CICS, armazenando as informações no buffer COBIL0AI e capturando códigos de resposta para tratamento de erros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE
                     MAP('COBIL0A')
                     MAPSET('COBIL00')
                     INTO(COBIL0AI)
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
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:319-342</code></span>
</div>
Popula os campos de cabeçalho da tela com informações do sistema e da transação. Obtém a data e hora atual do sistema, formata-as nos padrões MM/DD/YY e HH:MM:SS, e transfere os títulos, identificadores de transação e programa para os campos de saída da MAP COBIL0AO, preparando a interface para exibição ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA

           MOVE CCDA-TITLE01           TO TITLE01O OF COBIL0AO
           MOVE CCDA-TITLE02           TO TITLE02O OF COBIL0AO
           MOVE WS-TRANID              TO TRNNAMEO OF COBIL0AO
           MOVE WS-PGMNAME             TO PGMNAMEO OF COBIL0AO

           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY

           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF COBIL0AO

           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS

           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF COBIL0AO.

      *----------------------------------------------------------------*
      *                      READ-ACCTDAT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### READ-ACCTDAT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:343-376</code></span>
</div>
Realiza a leitura de um registro de conta no arquivo ACCTDAT usando CICS, recuperando os dados da conta baseado no ID fornecido. O parágrafo trata três cenários de resposta: sucesso na leitura, conta não encontrada e erros gerais, exibindo mensagens apropriadas na tela de pagamento de contas quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS READ
                DATASET   (WS-ACCTDAT-FILE)
                INTO      (ACCOUNT-RECORD)
                LENGTH    (LENGTH OF ACCOUNT-RECORD)
                RIDFLD    (ACCT-ID)
                KEYLENGTH (LENGTH OF ACCT-ID)
                UPDATE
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
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to lookup Account...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      UPDATE-ACCTDAT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### UPDATE-ACCTDAT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:377-407</code></span>
</div>
Atualiza o registro de conta no arquivo ACCTDAT através de uma operação CICS REWRITE, persistindo as alterações realizadas no objeto ACCOUNT-RECORD. Implementa tratamento de erros abrangente que valida o sucesso da operação, capturando cenários como conta não encontrada ou falhas gerais de atualização, e comunica o status ao usuário através da tela de pagamento de contas (BILLPAY).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS REWRITE
                DATASET   (WS-ACCTDAT-FILE)
                FROM      (ACCOUNT-RECORD)
                LENGTH    (LENGTH OF ACCOUNT-RECORD)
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
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to Update Account...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      READ-CXACAIX-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### READ-CXACAIX-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:408-440</code></span>
</div>
Realiza a leitura de um registro no arquivo XREF (cross-reference) de contas através de uma operação CICS READ, utilizando o ID da conta como chave de busca. Avalia o código de resposta da operação e, em caso de sucesso, continua o processamento; caso o registro não seja encontrado ou ocorra um erro, define um flag de erro, armazena uma mensagem descritiva e exibe a tela de pagamento de contas com indicação de erro.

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
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to lookup XREF AIX file...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      STARTBR-TRANSACT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### STARTBR-TRANSACT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:441-471</code></span>
</div>
Inicia uma busca sequencial no arquivo de transações CICS usando a chave de identificação da transação. O parágrafo trata os possíveis códigos de resposta: se bem-sucedido, continua o processamento; se a transação não for encontrada ou ocorrer erro, define um sinalizador de erro, armazena uma mensagem descritiva e exibe a tela de pagamento de contas para o usuário.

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
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to lookup Transaction...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      READPREV-TRANSACT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### READPREV-TRANSACT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:472-500</code></span>
</div>
Realiza a leitura do registro anterior no arquivo de transações (TRANSACT-FILE) usando CICS READPREV, posicionando-se pela chave de transação (TRAN-ID). Trata os possíveis códigos de resposta: continua normalmente em caso de sucesso, zera o identificador ao atingir o final do arquivo, e exibe mensagem de erro ao usuário caso ocorra falha na operação, ativando a flag de erro e redirecionando para a tela de pagamentos.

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
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      ENDBR-TRANSACT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### ENDBR-TRANSACT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:501-509</code></span>
</div>
Encerra a navegação do arquivo de transações (WS-TRANSACT-FILE) no CICS, liberando os recursos associados ao browse que estava em andamento. Esta operação é essencial para finalizar o acesso sequencial ao arquivo antes de iniciar novas operações de leitura ou escrita.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS ENDBR
                DATASET   (WS-TRANSACT-FILE)
           END-EXEC.

      *----------------------------------------------------------------*
      *                      WRITE-TRANSACT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### WRITE-TRANSACT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:510-551</code></span>
</div>
Realiza a escrita de um registro de transação no arquivo VSAM de transações utilizando CICS. O parágrafo trata a resposta da operação, exibindo mensagens de sucesso quando a transação é gravada com sucesso, ou mensagens de erro quando ocorrem situações como chave duplicada ou falhas na operação. Em caso de sucesso, reinicializa os campos e exibe a tela de pagamento de contas com a confirmação e ID da transação.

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
                   MOVE DFHGREEN           TO ERRMSGC  OF COBIL0AO
                   STRING 'Payment successful. '     DELIMITED BY SIZE
                     ' Your Transaction ID is ' DELIMITED BY SIZE
                          TRAN-ID  DELIMITED BY SPACE
                          '.' DELIMITED BY SIZE
                     INTO WS-MESSAGE
                   PERFORM SEND-BILLPAY-SCREEN
               WHEN DFHRESP(DUPKEY)
               WHEN DFHRESP(DUPREC)
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Tran ID already exist...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to Add Bill pay Transaction...' TO
                                   WS-MESSAGE
                   MOVE -1       TO ACTIDINL OF COBIL0AI
                   PERFORM SEND-BILLPAY-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      CLEAR-CURRENT-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### CLEAR-CURRENT-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:552-559</code></span>
</div>
Parágrafo responsável por limpar e reinicializar a tela atual do aplicativo. Executa a inicialização de todos os campos de dados e envia a tela de pagamento de contas (BILLPAY) para exibição, preparando a interface para uma nova operação ou transação do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM INITIALIZE-ALL-FIELDS
           PERFORM SEND-BILLPAY-SCREEN.

      *----------------------------------------------------------------*
      *                      INITIALIZE-ALL-FIELDS
      *----------------------------------------------------------------*
```

</details>
 



 
 
### INITIALIZE-ALL-FIELDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:560-565</code></span>
</div>
Inicializa os campos de entrada da tela de gerenciamento de cartões de crédito, resetando o indicador de comprimento do campo de ID da atividade para -1 (não modificado) e limpando os campos de ID da atividade, saldo atual e confirmação com espaços em branco, preparando a interface para uma nova interação do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE -1              TO ACTIDINL OF COBIL0AI
           MOVE SPACES          TO ACTIDINI OF COBIL0AI
                                   CURBALI  OF COBIL0AI
                                   CONFIRMI OF COBIL0AI
```

</details>
 



 
 
### WS-MESSAGE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00C.cbl:566-572</code></span>
</div>
Parágrafo de trabalho utilizado para armazenar mensagens de processamento e informações de versão do sistema CardDemo, facilitando a comunicação de status e rastreamento de versão durante a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*
      * Ver: CardDemo_v1.0-15-g27d6c6f-68 Date: 2022-07-19 23:12:32 CDT
      *
```

</details>
 
 
 
 
 
 

 