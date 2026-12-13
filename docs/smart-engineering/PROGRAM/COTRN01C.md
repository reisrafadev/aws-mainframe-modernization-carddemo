# COTRN01C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:1-330</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa CICS que permite visualizar os detalhes de uma transação específica do arquivo TRANSACT. O programa recebe um ID de transação como entrada, realiza a leitura do registro correspondente no arquivo de transações e exibe as informações completas incluindo dados do cartão, tipo e categoria da transação, valores, timestamps e informações do comerciante. Oferece navegação através de teclas de função (PF3 para retornar, PF4 para limpar, PF5 para voltar à lista de transações) e valida a entrada do usuário antes de processar a consulta.


 



## Diagrama
```mermaid
sequenceDiagram
    participant User as "User"
    participant COTRN01C as "COTRN01C Program"
    participant CICS as "CICS"
    participant TRANSACT as "TRANSACT File"

    User->>COTRN01C: Initial Request
    COTRN01C->>CICS: RECEIVE MAP COTRN1A
    CICS-->>COTRN01C: Screen Input
    
    alt EIBAID = DFHENTER
        COTRN01C->>COTRN01C: Validate Transaction ID
        alt Transaction ID Empty
            COTRN01C->>CICS: SEND Error Message
        else Transaction ID Valid
            COTRN01C->>TRANSACT: READ DATASET TRANSACT
            TRANSACT-->>COTRN01C: Transaction Record
            alt Record Found
                COTRN01C->>COTRN01C: Populate Screen Fields
                COTRN01C->>CICS: SEND MAP COTRN1A
            else Record Not Found
                COTRN01C->>CICS: SEND Error Message
            end
        end
    else EIBAID = DFHPF3
        COTRN01C->>CICS: XCTL to Previous Program
    else EIBAID = DFHPF4
        COTRN01C->>COTRN01C: Clear Screen Fields
        COTRN01C->>CICS: SEND MAP COTRN1A
    else EIBAID = DFHPF5
        COTRN01C->>CICS: XCTL to COTRN00C
    else Other Key
        COTRN01C->>CICS: SEND Invalid Key Message
    end

    COTRN01C->>CICS: RETURN TRANSID CT01
```



## Referências
<div class="badges">

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/PROGRAM/COSGN00C" class="badge">COSGN00C</a>

  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/COPYBOOK/COTRN01" class="badge">COTRN01</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/PROGRAM/COMEN01C" class="badge">COMEN01C</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:26-26</code></span>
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
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:31-75</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis locais utilizadas pelo programa COTRN01C para gerenciar transações de cartão de crédito. Contém flags de controle (erro, modificação de usuário, próxima página), dados de transação (valor, data), identificadores de transação para paginação, e incorpora múltiplas estruturas de dados compartilhadas via COPY statements para informações de transação, título, data, mensagens e mapa de tela CICS. As variáveis são inicializadas com valores padrão e utilizam condition names para facilitar a lógica de negócio relacionada ao processamento e navegação de transações.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.

       01 WS-VARIABLES.
         05 WS-PGMNAME                 PIC X(08) VALUE 'COTRN01C'.
         05 WS-TRANID                  PIC X(04) VALUE 'CT01'.
         05 WS-MESSAGE                 PIC X(80) VALUE SPACES.
         05 WS-TRANSACT-FILE             PIC X(08) VALUE 'TRANSACT'.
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

       COPY COCOM01Y.
          05 CDEMO-CT01-INFO.
             10 CDEMO-CT01-TRNID-FIRST     PIC X(16).
             10 CDEMO-CT01-TRNID-LAST      PIC X(16).
             10 CDEMO-CT01-PAGE-NUM        PIC 9(08).
             10 CDEMO-CT01-NEXT-PAGE-FLG   PIC X(01) VALUE 'N'.
                88 NEXT-PAGE-YES                     VALUE 'Y'.
                88 NEXT-PAGE-NO                      VALUE 'N'.
             10 CDEMO-CT01-TRN-SEL-FLG     PIC X(01).
             10 CDEMO-CT01-TRN-SELECTED    PIC X(16).

       COPY COTRN01.

       COPY COTTL01Y.
       COPY CSDAT01Y.
       COPY CSMSG01Y.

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
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:75-82</code></span>
</div>
A seção de ligação que define a área de comunicação (COMMAREA) utilizada para passar dados entre programas CICS. Contém um buffer de tamanho variável (até 32.767 bytes) que armazena informações compartilhadas entre transações, permitindo a comunicação entre programas chamadores e chamados no ambiente de processamento de transações do mainframe.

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
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:86-143</code></span>
</div>
Parágrafo principal que controla o fluxo de execução da transação de visualização de transações. Inicializa flags de erro e mensagens, valida a entrada de dados através da COMMAREA, e gerencia a navegação entre telas baseada na primeira entrada ou em ações subsequentes do usuário (ENTER, PF3, PF4, PF5). Processa requisições de entrada, retorna à tela anterior, limpa a tela atual ou navega para outras transações conforme a tecla de função pressionada, finalizando com retorno CICS mantendo o contexto da aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET ERR-FLG-OFF     TO TRUE
           SET USR-MODIFIED-NO TO TRUE

           MOVE SPACES TO WS-MESSAGE
                          ERRMSGO OF COTRN1AO

           IF EIBCALEN = 0
               MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM
               PERFORM RETURN-TO-PREV-SCREEN
           ELSE
               MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
               IF NOT CDEMO-PGM-REENTER
                   SET CDEMO-PGM-REENTER    TO TRUE
                   MOVE LOW-VALUES          TO COTRN1AO
                   MOVE -1       TO TRNIDINL OF COTRN1AI
                   IF CDEMO-CT01-TRN-SELECTED NOT =
                                              SPACES AND LOW-VALUES
                       MOVE CDEMO-CT01-TRN-SELECTED TO
                            TRNIDINI OF COTRN1AI
                       PERFORM PROCESS-ENTER-KEY
                   END-IF
                   PERFORM SEND-TRNVIEW-SCREEN
               ELSE
                   PERFORM RECEIVE-TRNVIEW-SCREEN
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
                           MOVE 'COTRN00C' TO CDEMO-TO-PROGRAM
                           PERFORM RETURN-TO-PREV-SCREEN
                       WHEN OTHER
                           MOVE 'Y'                       TO WS-ERR-FLG
                           MOVE CCDA-MSG-INVALID-KEY      TO WS-MESSAGE
                           PERFORM SEND-TRNVIEW-SCREEN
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
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:144-196</code></span>
</div>
Processa a entrada do usuário na tela de visualização de transações, validando se o ID da transação foi informado e recuperando os dados da transação do arquivo. Caso o ID esteja vazio, exibe mensagem de erro e posiciona o cursor no campo de entrada. Se válido, lê o registro da transação e popula todos os campos da tela (ID, número do cartão, tipo, categoria, origem, valor, descrição, timestamps, e dados do comerciante) antes de exibir a tela atualizada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EVALUATE TRUE
               WHEN TRNIDINI OF COTRN1AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Tran ID can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TRNIDINL OF COTRN1AI
                   PERFORM SEND-TRNVIEW-SCREEN
               WHEN OTHER
                   MOVE -1       TO TRNIDINL OF COTRN1AI
                   CONTINUE
           END-EVALUATE

           IF NOT ERR-FLG-ON
               MOVE SPACES      TO TRNIDI   OF COTRN1AI
                                   CARDNUMI OF COTRN1AI
                                   TTYPCDI  OF COTRN1AI
                                   TCATCDI  OF COTRN1AI
                                   TRNSRCI  OF COTRN1AI
                                   TRNAMTI  OF COTRN1AI
                                   TDESCI   OF COTRN1AI
                                   TORIGDTI OF COTRN1AI
                                   TPROCDTI OF COTRN1AI
                                   MIDI     OF COTRN1AI
                                   MNAMEI   OF COTRN1AI
                                   MCITYI   OF COTRN1AI
                                   MZIPI    OF COTRN1AI
               MOVE TRNIDINI  OF COTRN1AI TO TRAN-ID
               PERFORM READ-TRANSACT-FILE
           END-IF.

           IF NOT ERR-FLG-ON
               MOVE TRAN-AMT TO WS-TRAN-AMT
               MOVE TRAN-ID      TO TRNIDI    OF COTRN1AI
               MOVE TRAN-CARD-NUM      TO CARDNUMI    OF COTRN1AI
               MOVE TRAN-TYPE-CD        TO TTYPCDI   OF COTRN1AI
               MOVE TRAN-CAT-CD        TO TCATCDI   OF COTRN1AI
               MOVE TRAN-SOURCE       TO TRNSRCI  OF COTRN1AI
               MOVE WS-TRAN-AMT      TO TRNAMTI    OF COTRN1AI
               MOVE TRAN-DESC      TO TDESCI    OF COTRN1AI
               MOVE TRAN-ORIG-TS        TO TORIGDTI   OF COTRN1AI
               MOVE TRAN-PROC-TS       TO TPROCDTI  OF COTRN1AI
               MOVE TRAN-MERCHANT-ID       TO MIDI  OF COTRN1AI
               MOVE TRAN-MERCHANT-NAME       TO MNAMEI  OF COTRN1AI
               MOVE TRAN-MERCHANT-CITY       TO MCITYI  OF COTRN1AI
               MOVE TRAN-MERCHANT-ZIP       TO MZIPI  OF COTRN1AI
               PERFORM SEND-TRNVIEW-SCREEN
           END-IF.

      *----------------------------------------------------------------*
      *                      RETURN-TO-PREV-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RETURN-TO-PREV-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:197-212</code></span>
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
      *                      SEND-TRNVIEW-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### SEND-TRNVIEW-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:213-229</code></span>
</div>
Envia a tela de visualização de transações para o terminal do usuário, populando as informações do cabeçalho e exibindo mensagens de status. Utiliza o mapa COTRN1A do mapset COTRN01 para formatar a apresentação dos dados, limpando a tela anterior e posicionando o cursor para interação do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM POPULATE-HEADER-INFO

           MOVE WS-MESSAGE TO ERRMSGO OF COTRN1AO

           EXEC CICS SEND
                     MAP('COTRN1A')
                     MAPSET('COTRN01')
                     FROM(COTRN1AO)
                     ERASE
                     CURSOR
           END-EXEC.

      *----------------------------------------------------------------*
      *                      RECEIVE-TRNVIEW-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RECEIVE-TRNVIEW-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:230-242</code></span>
</div>
Recebe os dados da tela de visualização de transações (COTRN1A) do usuário através do CICS, armazenando as informações capturadas na estrutura COTRN1AI e registrando o status da operação nos campos de resposta para tratamento de erros subsequente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE
                     MAP('COTRN1A')
                     MAPSET('COTRN01')
                     INTO(COTRN1AI)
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
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:243-266</code></span>
</div>
Popula os campos de cabeçalho da tela com informações do sistema, incluindo data e hora atuais, títulos da transação, identificador da transação (TRANID) e nome do programa. Extrai componentes de data e hora do sistema operacional e formata-os para exibição na MAP COTRN1AO, garantindo que o usuário visualize informações contextuais consistentes sobre a transação em processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA

           MOVE CCDA-TITLE01           TO TITLE01O OF COTRN1AO
           MOVE CCDA-TITLE02           TO TITLE02O OF COTRN1AO
           MOVE WS-TRANID              TO TRNNAMEO OF COTRN1AO
           MOVE WS-PGMNAME             TO PGMNAMEO OF COTRN1AO

           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY

           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF COTRN1AO

           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS

           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF COTRN1AO.

      *----------------------------------------------------------------*
      *                      READ-TRANSACT-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### READ-TRANSACT-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:267-300</code></span>
</div>
Realiza a leitura de um registro de transação do arquivo CICS usando a chave de identificação da transação (TRAN-ID). O parágrafo trata três cenários de resposta: sucesso na leitura, transação não encontrada e erros gerais, exibindo mensagens de erro apropriadas e redirecionando para a tela de visualização de transações quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS READ
                DATASET   (WS-TRANSACT-FILE)
                INTO      (TRAN-RECORD)
                LENGTH    (LENGTH OF TRAN-RECORD)
                RIDFLD    (TRAN-ID)
                KEYLENGTH (LENGTH OF TRAN-ID)
                UPDATE
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC.

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                   CONTINUE
               WHEN DFHRESP(NOTFND)
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Transaction ID NOT found...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TRNIDINL OF COTRN1AI
                   PERFORM SEND-TRNVIEW-SCREEN
               WHEN OTHER
                   DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to lookup Transaction...' TO
                                   WS-MESSAGE
                   MOVE -1       TO TRNIDINL OF COTRN1AI
                   PERFORM SEND-TRNVIEW-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      CLEAR-CURRENT-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### CLEAR-CURRENT-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:301-308</code></span>
</div>
Parágrafo responsável por limpar a tela atual do aplicativo, reinicializando todos os campos de dados e reenviando a tela de visualização de transações (TRNVIEW) para o usuário. Este parágrafo é utilizado para resetar o estado da interface gráfica quando o usuário deseja começar uma nova operação ou limpar dados anteriores da sessão.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM INITIALIZE-ALL-FIELDS.
           PERFORM SEND-TRNVIEW-SCREEN.

      *----------------------------------------------------------------*
      *                      INITIALIZE-ALL-FIELDS
      *----------------------------------------------------------------*
```

</details>
 



 
 
### INITIALIZE-ALL-FIELDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:309-325</code></span>
</div>
Inicializa todos os campos da estrutura de dados COTRN1AI, limpando os valores de entrada relacionados a transações de cartão de crédito. Define o comprimento do ID da transação como -1 (indicando campo vazio) e limpa campos como ID da transação, número do cartão, tipo de transação, categoria, fonte, valor, descrição, datas de origem e processamento, além de dados do comerciante (nome, cidade e CEP).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE -1              TO TRNIDINL OF COTRN1AI
           MOVE SPACES          TO TRNIDINI OF COTRN1AI
                                   TRNIDI   OF COTRN1AI
                                   CARDNUMI OF COTRN1AI
                                   TTYPCDI  OF COTRN1AI
                                   TCATCDI  OF COTRN1AI
                                   TRNSRCI  OF COTRN1AI
                                   TRNAMTI  OF COTRN1AI
                                   TDESCI   OF COTRN1AI
                                   TORIGDTI OF COTRN1AI
                                   TPROCDTI OF COTRN1AI
                                   MIDI     OF COTRN1AI
                                   MNAMEI   OF COTRN1AI
                                   MCITYI   OF COTRN1AI
                                   MZIPI    OF COTRN1AI
```

</details>
 



 
 
### WS-MESSAGE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01C.cbl:326-330</code></span>
</div>
Parágrafo de trabalho utilizado para armazenar mensagens de informação do sistema, incluindo dados de versionamento e timestamp da aplicação CardDemo. Serve como área de dados para comunicação de status e informações de controle durante a execução do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*
      * Ver: CardDemo_v1.0-15-g27d6c6f-68 Date: 2022-07-19 23:12:34 CDT
      *
```

</details>
 
 
 
 
 
 

 