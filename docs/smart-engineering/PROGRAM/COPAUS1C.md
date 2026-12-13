# COPAUS1C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:1-604</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa CICS COBOL que exibe a visualização detalhada de uma mensagem de autorização de cartão de crédito, permitindo consultar informações completas da transação, marcar fraudes e navegar entre registros. O programa integra-se com o banco de dados IMS para recuperar dados de autorização pendente, valida a entrada do usuário, processa comandos de função (PF3, PF5, PF8) para navegação e gerenciamento de fraude, e comunica-se com o módulo de fraude (COPAUS2C) para atualizar status de transações suspeitas.


 





## Referências
<div class="badges">

  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>

  <a href="/PROGRAM/COPAUS2C" class="badge">COPAUS2C</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/COPYBOOK/CSMSG02Y" class="badge">CSMSG02Y</a>

  <a href="/COPYBOOK/CIPAUSMY" class="badge">CIPAUSMY</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/COPYBOOK/COPAU01" class="badge">COPAU01</a>

  <a href="/COPYBOOK/CIPAUDTY" class="badge">CIPAUDTY</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:26-26</code></span>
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
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:29-148</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis e estruturas de dados utilizadas pelo programa de gerenciamento de autorizações de cartão de crédito. Inclui variáveis de controle para processamento de autorizações (flags de erro, fim de arquivo, códigos de resposta), dados de transação (ID da conta, valor, data/hora), tabelas de motivos de recusa, variáveis IMS para acesso ao banco de dados, e dados de fraude para detecção e relatório. Também incorpora estruturas de dados compartilhadas via COPY para informações de navegação de telas, títulos, datas e mensagens comuns do sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WORKING-STORAGE SECTION.                                                 
                                                                                
       01 WS-VARIABLES.                                                         
         05 WS-PGM-AUTH-DTL            PIC X(08) VALUE 'COPAUS1C'.              
         05 WS-PGM-AUTH-SMRY           PIC X(08) VALUE 'COPAUS0C'.              
         05 WS-PGM-AUTH-FRAUD          PIC X(08) VALUE 'COPAUS2C'.              
         05 WS-CICS-TRANID             PIC X(04) VALUE 'CPVD'.                  
         05 WS-MESSAGE                 PIC X(80) VALUE SPACES.                  
         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.                     
           88 ERR-FLG-ON                         VALUE 'Y'.                     
           88 ERR-FLG-OFF                        VALUE 'N'.                     
         05 WS-AUTHS-EOF               PIC X(01) VALUE 'N'.                     
           88 AUTHS-EOF                          VALUE 'Y'.                     
           88 AUTHS-NOT-EOF                      VALUE 'N'.                     
         05 WS-SEND-ERASE-FLG          PIC X(01) VALUE 'Y'.                     
           88 SEND-ERASE-YES                     VALUE 'Y'.                     
           88 SEND-ERASE-NO                      VALUE 'N'.                     
         05 WS-RESP-CD                 PIC S9(09) COMP VALUE ZEROS.             
         05 WS-REAS-CD                 PIC S9(09) COMP VALUE ZEROS.             
                                                                                
         05 WS-ACCT-ID                 PIC  9(11).                              
         05 WS-AUTH-KEY                PIC  X(08).                              
         05 WS-AUTH-AMT                PIC -zzzzzzz9.99.                        
         05 WS-AUTH-DATE               PIC X(08) VALUE '00/00/00'.              
         05 WS-AUTH-TIME               PIC X(08) VALUE '00:00:00'.              
                                                                                
       01 WS-TABLES.
          05 WS-DECLINE-REASON-TABLE.
             10   PIC X(20) VALUE '0000APPROVED'.
             10   PIC X(20) VALUE '3100INVALID CARD'.
             10   PIC X(20) VALUE '4100INSUFFICNT FUND'.
             10   PIC X(20) VALUE '4200CARD NOT ACTIVE'.
             10   PIC X(20) VALUE '4300ACCOUNT CLOSED'.
             10   PIC X(20) VALUE '4400EXCED DAILY LMT'.
             10   PIC X(20) VALUE '5100CARD FRAUD'.
             10   PIC X(20) VALUE '5200MERCHANT FRAUD'.
             10   PIC X(20) VALUE '5300LOST CARD'.
             10   PIC X(20) VALUE '9000UNKNOWN'.
          05 WS-DECLINE-REASON-TAB REDEFINES WS-DECLINE-REASON-TABLE
                                OCCURS 10 TIMES
                                ASCENDING KEY IS DECL-CODE
                                INDEXED BY WS-DECL-RSN-IDX.
             10 DECL-CODE                PIC X(4).
             10 DECL-DESC                PIC X(16).

       01 WS-IMS-VARIABLES.
          05 PSB-NAME                        PIC X(8) VALUE 'PSBPAUTB'.
          05 PCB-OFFSET.
             10 PAUT-PCB-NUM                 PIC S9(4) COMP VALUE +1.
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

       01 WS-FRAUD-DATA.
          02 WS-FRD-ACCT-ID                PIC 9(11).
          02 WS-FRD-CUST-ID                PIC 9(9).
          02 WS-FRAUD-AUTH-RECORD          PIC X(200).
          02 WS-FRAUD-STATUS-RECORD.
             05 WS-FRD-ACTION              PIC X(01).
                88 WS-REPORT-FRAUD         VALUE 'F'.
                88 WS-REMOVE-FRAUD         VALUE 'R'.
             05 WS-FRD-UPDATE-STATUS       PIC X(01).
                88 WS-FRD-UPDT-SUCCESS     VALUE 'S'.
                88 WS-FRD-UPDT-FAILED      VALUE 'F'.
             05 WS-FRD-ACT-MSG             PIC X(50).




       COPY COCOM01Y.
          05 CDEMO-CPVD-INFO.
             10 CDEMO-CPVD-PAU-SEL-FLG     PIC X(01).
             10 CDEMO-CPVD-PAU-SELECTED    PIC X(08).
             10 CDEMO-CPVD-PAUKEY-PREV-PG  PIC X(08) OCCURS 20 TIMES.
             10 CDEMO-CPVD-PAUKEY-LAST     PIC X(08).
             10 CDEMO-CPVD-PAGE-NUM        PIC S9(04) COMP.
             10 CDEMO-CPVD-NEXT-PAGE-FLG   PIC X(01) VALUE 'N'.
                88 NEXT-PAGE-YES                     VALUE 'Y'.
                88 NEXT-PAGE-NO                      VALUE 'N'.
             10 CDEMO-CPVD-AUTH-KEYS       PIC X(08) OCCURS 5 TIMES.
             10 CDEMO-CPVD-FRAUD-DATA      PIC X(100).

       COPY COPAU01.


      *Screen Titles
       COPY COTTL01Y.

      *Current Date
       COPY CSDAT01Y.

      *Common Messages
       COPY CSMSG01Y.

      *Abend Variables
       COPY CSMSG02Y.

      *----------------------------------------------------------------*
      *  IMS SEGMENT LAYOUT
      *----------------------------------------------------------------*
      *- PENDING AUTHORIZATION SUMMARY SEGMENT - ROOT
       01 PENDING-AUTH-SUMMARY.
       COPY CIPAUSMY.

      *- PENDING AUTHORIZATION DETAILS SEGMENT - CHILD
       01 PENDING-AUTH-DETAILS.
       COPY CIPAUDTY.

       COPY DFHAID.
       COPY DFHBMSCA.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:148-153</code></span>
</div>
A seção de ligação que define a área de comunicação (COMMAREA) utilizada para passar dados entre programas CICS. Contém um buffer de tamanho variável (até 32.767 bytes) que recebe parâmetros e informações de contexto do programa chamador, permitindo a integração entre diferentes componentes da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       LINKAGE SECTION.
       01  DFHCOMMAREA.
         05  LK-COMMAREA                           PIC X(01)
             OCCURS 1 TO 32767 TIMES DEPENDING ON EIBCALEN.
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### MAIN-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:157-207</code></span>
</div>
Parágrafo principal que controla o fluxo de execução do programa de visualização de autorização de cartão de crédito. Inicializa flags de erro e mensagens, gerenciando a primeira entrada do programa ou processando interações subsequentes do usuário através de teclas de função (ENTER, PF3, PF5, PF8). Para cada ação, executa a lógica de processamento correspondente, atualiza a tela de autorização e retorna o controle ao CICS com a área de comunicação atualizada, mantendo o estado da transação entre invocações.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET ERR-FLG-OFF     TO TRUE
           SET SEND-ERASE-YES  TO TRUE

           MOVE SPACES TO WS-MESSAGE
                          ERRMSGO OF COPAU1AO

           IF EIBCALEN = 0
               INITIALIZE CARDDEMO-COMMAREA

               MOVE WS-PGM-AUTH-SMRY        TO CDEMO-TO-PROGRAM
               PERFORM RETURN-TO-PREV-SCREEN
           ELSE
               MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
               MOVE SPACES                  TO CDEMO-CPVD-FRAUD-DATA
               IF NOT CDEMO-PGM-REENTER
                   SET CDEMO-PGM-REENTER    TO TRUE
                   PERFORM PROCESS-ENTER-KEY

                   PERFORM SEND-AUTHVIEW-SCREEN
               ELSE
                   PERFORM RECEIVE-AUTHVIEW-SCREEN
                   EVALUATE EIBAID
                       WHEN DFHENTER
                           PERFORM PROCESS-ENTER-KEY
                           PERFORM SEND-AUTHVIEW-SCREEN
                       WHEN DFHPF3
                           MOVE WS-PGM-AUTH-SMRY     TO CDEMO-TO-PROGRAM
                           PERFORM RETURN-TO-PREV-SCREEN
                       WHEN DFHPF5
                           PERFORM MARK-AUTH-FRAUD
                           PERFORM SEND-AUTHVIEW-SCREEN
                       WHEN DFHPF8
                           PERFORM PROCESS-PF8-KEY
                           PERFORM SEND-AUTHVIEW-SCREEN
                       WHEN OTHER
                           PERFORM PROCESS-ENTER-KEY

                           MOVE CCDA-MSG-INVALID-KEY TO WS-MESSAGE
                           PERFORM SEND-AUTHVIEW-SCREEN
                   END-EVALUATE
               END-IF
           END-IF

           EXEC CICS RETURN
                     TRANSID (WS-CICS-TRANID)
                     COMMAREA (CARDDEMO-COMMAREA)
           END-EXEC
           .
```

</details>
 



 
 
### PROCESS-ENTER-KEY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:208-229</code></span>
</div>
Processa a entrada do usuário quando a tecla Enter é pressionada, validando se o ID da conta é numérico e se uma opção de PAU foi selecionada. Caso validado, extrai o ID da conta e a chave de autenticação, executa a leitura do registro de autenticação e sincroniza a transação com o IMS se necessário. Se a validação falhar, ativa a flag de erro e, em seguida, popula os detalhes de autenticação na tela.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LOW-VALUES          TO COPAU1AO
           IF CDEMO-ACCT-ID IS NUMERIC AND
              CDEMO-CPVD-PAU-SELECTED NOT = SPACES AND LOW-VALUES
              MOVE CDEMO-ACCT-ID            TO WS-ACCT-ID
              MOVE CDEMO-CPVD-PAU-SELECTED
                                            TO WS-AUTH-KEY
              PERFORM READ-AUTH-RECORD

              IF IMS-PSB-SCHD
                 SET IMS-PSB-NOT-SCHD      TO TRUE
                 PERFORM TAKE-SYNCPOINT
              END-IF

           ELSE
              SET ERR-FLG-ON                TO TRUE
           END-IF

           PERFORM POPULATE-AUTH-DETAILS
           .
```

</details>
 



 
 
### MARK-AUTH-FRAUD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:230-267</code></span>
</div>
Processa a marcação de transações como fraude ou remove a marcação anterior, alternando o status de fraude de uma autorização pendente. O parágrafo recupera os detalhes da autorização, invoca um programa CICS externo para atualizar o registro de fraude no sistema, e atualiza a tela com as informações de autorização atualizadas ou executa rollback em caso de falha na operação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE CDEMO-ACCT-ID            TO WS-ACCT-ID
           MOVE CDEMO-CPVD-PAU-SELECTED  TO WS-AUTH-KEY

           PERFORM READ-AUTH-RECORD

           IF PA-FRAUD-CONFIRMED
              SET PA-FRAUD-REMOVED          TO TRUE
              SET WS-REMOVE-FRAUD           TO TRUE
           ELSE
              SET PA-FRAUD-CONFIRMED        TO TRUE
              SET WS-REPORT-FRAUD           TO TRUE
           END-IF

           MOVE PENDING-AUTH-DETAILS        TO WS-FRAUD-AUTH-RECORD
           MOVE CDEMO-ACCT-ID               TO WS-FRD-ACCT-ID
           MOVE CDEMO-CUST-ID               TO WS-FRD-CUST-ID

           EXEC CICS LINK
                PROGRAM(WS-PGM-AUTH-FRAUD)
                COMMAREA(WS-FRAUD-DATA)
                NOHANDLE
           END-EXEC
           IF EIBRESP = DFHRESP(NORMAL)
              IF WS-FRD-UPDT-SUCCESS
                 PERFORM UPDATE-AUTH-DETAILS
              ELSE
                 MOVE WS-FRD-ACT-MSG     TO WS-MESSAGE
                 PERFORM ROLL-BACK
              END-IF
           ELSE
              PERFORM ROLL-BACK
           END-IF

           MOVE PA-AUTHORIZATION-KEY     TO CDEMO-CPVD-PAU-SELECTED
           PERFORM POPULATE-AUTH-DETAILS
           .
```

</details>
 



 
 
### PROCESS-PF8-KEY
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:268-290</code></span>
</div>
Processa a navegação para o próximo registro de autorização quando a tecla PF8 é pressionada. O parágrafo recupera o ID da conta e a chave de autorização selecionada, lê o registro atual e o próximo registro de autorização do banco de dados. Se houver um próximo registro disponível, atualiza a tela com os detalhes da autorização; caso contrário, exibe uma mensagem informando que já se encontra no último registro. Gerencia também o ponto de sincronização IMS quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE CDEMO-ACCT-ID            TO WS-ACCT-ID
           MOVE CDEMO-CPVD-PAU-SELECTED  TO WS-AUTH-KEY

           PERFORM READ-AUTH-RECORD
           PERFORM READ-NEXT-AUTH-RECORD

           IF IMS-PSB-SCHD
              SET IMS-PSB-NOT-SCHD      TO TRUE
              PERFORM TAKE-SYNCPOINT
           END-IF

           IF AUTHS-EOF
              SET SEND-ERASE-NO          TO TRUE
              MOVE 'Already at the last Authorization...'
                                         TO WS-MESSAGE
           ELSE
              MOVE PA-AUTHORIZATION-KEY  TO CDEMO-CPVD-PAU-SELECTED
              PERFORM POPULATE-AUTH-DETAILS
           END-IF
           .
```

</details>
 



 
 
### POPULATE-AUTH-DETAILS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:291-359</code></span>
</div>
Popula os campos de saída da tela de detalhes de autorização com informações da transação de cartão de crédito recuperadas do banco de dados. O parágrafo formata e transforma dados como número do cartão, datas e horários de autorização, valor aprovado, código de resposta e motivo da recusa (consultando uma tabela de razões de declínio), além de dados do comerciante. Aplica formatação específica para exibição (como separador "/" na data de validade) e define cores de indicador baseadas no status de aprovação/recusa da transação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF ERR-FLG-OFF
               MOVE PA-CARD-NUM               TO CARDNUMO

               MOVE PA-AUTH-ORIG-DATE(1:2)    TO WS-CURDATE-YY
               MOVE PA-AUTH-ORIG-DATE(3:2)    TO WS-CURDATE-MM
               MOVE PA-AUTH-ORIG-DATE(5:2)    TO WS-CURDATE-DD
               MOVE WS-CURDATE-MM-DD-YY       TO WS-AUTH-DATE
               MOVE WS-AUTH-DATE              TO AUTHDTO

               MOVE PA-AUTH-ORIG-TIME(1:2)    TO WS-AUTH-TIME(1:2)
               MOVE PA-AUTH-ORIG-TIME(3:2)    TO WS-AUTH-TIME(4:2)
               MOVE PA-AUTH-ORIG-TIME(5:2)    TO WS-AUTH-TIME(7:2)
               MOVE WS-AUTH-TIME              TO AUTHTMO

               MOVE PA-APPROVED-AMT           TO WS-AUTH-AMT
               MOVE WS-AUTH-AMT               TO AUTHAMTO

               IF PA-AUTH-RESP-CODE = '00'
                  MOVE 'A'                    TO AUTHRSPO
                  MOVE DFHGREEN               TO AUTHRSPC
               ELSE
                  MOVE 'D'                    TO AUTHRSPO
                  MOVE DFHRED                 TO AUTHRSPC
               END-IF

               SEARCH ALL WS-DECLINE-REASON-TAB
                   AT END
                        MOVE '9999'                     TO AUTHRSNO
                        MOVE '-'                        TO AUTHRSNO(5:1)
                        MOVE 'ERROR'                    TO AUTHRSNO(6:)
                   WHEN DECL-CODE(WS-DECL-RSN-IDX) = PA-AUTH-RESP-REASON
                        MOVE PA-AUTH-RESP-REASON        TO AUTHRSNO
                        MOVE '-'                        TO AUTHRSNO(5:1)
                        MOVE DECL-DESC(WS-DECL-RSN-IDX) TO AUTHRSNO(6:)
               END-SEARCH


               MOVE PA-PROCESSING-CODE        TO AUTHCDO
               MOVE PA-POS-ENTRY-MODE         TO POSEMDO
               MOVE PA-MESSAGE-SOURCE         TO AUTHSRCO
               MOVE PA-MERCHANT-CATAGORY-CODE TO MCCCDO

               MOVE PA-CARD-EXPIRY-DATE(1:2)  TO CRDEXPO(1:2)
               MOVE '/'                       TO CRDEXPO(3:1)
               MOVE PA-CARD-EXPIRY-DATE(3:2)  TO CRDEXPO(4:2)

               MOVE PA-AUTH-TYPE              TO AUTHTYPO
               MOVE PA-TRANSACTION-ID         TO TRNIDO
               MOVE PA-MATCH-STATUS           TO AUTHMTCO

               IF PA-FRAUD-CONFIRMED OR PA-FRAUD-REMOVED
                  MOVE PA-AUTH-FRAUD          TO AUTHFRDO(1:1)
                  MOVE '-'                    TO AUTHFRDO(2:1)
                  MOVE PA-FRAUD-RPT-DATE      TO AUTHFRDO(3:)
               ELSE
                  MOVE '-'                    TO AUTHFRDO
               END-IF

               MOVE PA-MERCHANT-NAME          TO MERNAMEO
               MOVE PA-MERCHANT-ID            TO MERIDO
               MOVE PA-MERCHANT-CITY          TO MERCITYO
               MOVE PA-MERCHANT-STATE         TO MERSTO
               MOVE PA-MERCHANT-ZIP           TO MERZIPO
           END-IF
           .
```

</details>
 



 
 
### RETURN-TO-PREV-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:360-372</code></span>
</div>
Realiza a transferência de controle para a tela anterior no fluxo de navegação da aplicação, preservando o contexto de transação e programa atual. Prepara a área de comunicação (COMMAREA) com informações da transação de origem e do programa autenticado, e executa uma transferência de controle CICS (XCTL) para o programa de destino armazenado, mantendo o estado da sessão do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE WS-CICS-TRANID TO CDEMO-FROM-TRANID
           MOVE WS-PGM-AUTH-DTL TO CDEMO-FROM-PROGRAM
           MOVE ZEROS          TO CDEMO-PGM-CONTEXT
           SET CDEMO-PGM-ENTER TO TRUE

           EXEC CICS
               XCTL PROGRAM(CDEMO-TO-PROGRAM)
               COMMAREA(CARDDEMO-COMMAREA)
           END-EXEC.
```

</details>
 



 
 
### SEND-AUTHVIEW-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:373-397</code></span>
</div>
Envia a tela de autorização de transações de cartão de crédito para o terminal do usuário, populando informações de cabeçalho e mensagens de erro. O parágrafo condiciona o envio com ou sem limpeza de tela (ERASE) baseado na flag SEND-ERASE-YES, posicionando o cursor no campo de número do cartão para entrada do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM POPULATE-HEADER-INFO

           MOVE WS-MESSAGE TO ERRMSGO OF COPAU1AO
           MOVE -1       TO CARDNUML

           IF SEND-ERASE-YES
              EXEC CICS SEND
                     MAP('COPAU1A')
                     MAPSET('COPAU01')
                     FROM(COPAU1AO)
                     ERASE
                     CURSOR
              END-EXEC
           ELSE
              EXEC CICS SEND
                     MAP('COPAU1A')
                     MAPSET('COPAU01')
                     FROM(COPAU1AO)
                     CURSOR
              END-EXEC
           END-IF
           .
```

</details>
 



 
 
### RECEIVE-AUTHVIEW-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:398-408</code></span>
</div>
Recebe os dados de entrada da tela de autorização de cartão de crédito (COPAU1A) do usuário, armazenando as informações no buffer de entrada COPAU1AI para processamento subsequente pela aplicação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE
                     MAP('COPAU1A')
                     MAPSET('COPAU01')
                     INTO(COPAU1AI)
                     NOHANDLE
           END-EXEC
           .
```

</details>
 



 
 
### POPULATE-HEADER-INFO
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:409-430</code></span>
</div>
Popula os campos de cabeçalho da tela com informações do sistema, incluindo data e hora atuais, títulos da aplicação, identificador da transação CICS e nome do programa. Formata a data no padrão MM-DD-YY e a hora no padrão HH-MM-SS antes de atribuir aos campos de saída da MAP COPAU1AO.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA

           MOVE CCDA-TITLE01           TO TITLE01O OF COPAU1AO
           MOVE CCDA-TITLE02           TO TITLE02O OF COPAU1AO
           MOVE WS-CICS-TRANID         TO TRNNAMEO OF COPAU1AO
           MOVE WS-PGM-AUTH-DTL        TO PGMNAMEO OF COPAU1AO

           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY

           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF COPAU1AO

           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS

           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF COPAU1AO
           .
```

</details>
 



 
 
### READ-AUTH-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:431-492</code></span>
</div>
Realiza a leitura de registros de autorização pendentes do banco de dados IMS, utilizando chamadas DLI (Data Language Interface) para recuperar o resumo de autorizações e seus detalhes associados. O parágrafo valida cada operação de leitura, tratando condições de sucesso, fim de dados e erros do sistema, exibindo mensagens de erro na tela quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM SCHEDULE-PSB


           MOVE WS-ACCT-ID                TO PA-ACCT-ID
           MOVE WS-AUTH-KEY               TO PA-AUTHORIZATION-KEY

           EXEC DLI GU USING PCB(PAUT-PCB-NUM)
               SEGMENT (PAUTSUM0)
               INTO (PENDING-AUTH-SUMMARY)
               WHERE (ACCNTID = PA-ACCT-ID)
           END-EXEC

           MOVE DIBSTAT                          TO IMS-RETURN-CODE
           EVALUATE TRUE
               WHEN STATUS-OK
                  SET AUTHS-NOT-EOF              TO TRUE
               WHEN SEGMENT-NOT-FOUND
               WHEN END-OF-DB
                  SET AUTHS-EOF                  TO TRUE
               WHEN OTHER
                  MOVE 'Y'     TO WS-ERR-FLG

                  STRING
                  ' System error while reading Auth Summary: Code:'
                  IMS-RETURN-CODE
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  PERFORM SEND-AUTHVIEW-SCREEN
           END-EVALUATE

           IF AUTHS-NOT-EOF
              EXEC DLI GNP USING PCB(PAUT-PCB-NUM)
                  SEGMENT (PAUTDTL1)
                  INTO (PENDING-AUTH-DETAILS)
                  WHERE (PAUT9CTS = PA-AUTHORIZATION-KEY)
              END-EXEC

              MOVE DIBSTAT                          TO IMS-RETURN-CODE
              EVALUATE TRUE
                  WHEN STATUS-OK
                     SET AUTHS-NOT-EOF              TO TRUE
                  WHEN SEGMENT-NOT-FOUND
                  WHEN END-OF-DB
                     SET AUTHS-EOF                  TO TRUE
                  WHEN OTHER
                     MOVE 'Y'     TO WS-ERR-FLG

                     STRING
                     ' System error while reading Auth Details: Code:'
                     IMS-RETURN-CODE
                     DELIMITED BY SIZE
                     INTO WS-MESSAGE
                     END-STRING
                     PERFORM SEND-AUTHVIEW-SCREEN
              END-EVALUATE
           END-IF

           .
```

</details>
 



 
 
### READ-NEXT-AUTH-RECORD
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:493-519</code></span>
</div>
Lê o próximo registro de autorização pendente do banco de dados IMS utilizando DLI (Data Language Interface) através do segmento PAUTDTL1. O parágrafo avalia o status da operação, definindo flags de controle para indicar se há mais registros disponíveis ou se o final do banco de dados foi atingido, além de capturar e reportar erros de sistema que possam ocorrer durante a leitura.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC DLI GNP USING PCB(PAUT-PCB-NUM)
               SEGMENT (PAUTDTL1)
               INTO (PENDING-AUTH-DETAILS)
           END-EXEC

           MOVE DIBSTAT                          TO IMS-RETURN-CODE
           EVALUATE TRUE
               WHEN STATUS-OK
                  SET AUTHS-NOT-EOF              TO TRUE
               WHEN SEGMENT-NOT-FOUND
               WHEN END-OF-DB
                  SET AUTHS-EOF                  TO TRUE
               WHEN OTHER
                  MOVE 'Y'     TO WS-ERR-FLG

                  STRING
                  ' System error while reading next Auth: Code:'
                  IMS-RETURN-CODE
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  PERFORM SEND-AUTHVIEW-SCREEN
           END-EVALUATE
           .
```

</details>
 



 
 
### UPDATE-AUTH-DETAILS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:520-556</code></span>
</div>
Atualiza os detalhes de autenticação de fraude no banco de dados IMS através de uma operação DLI REPL, marcando ou removendo transações fraudulentas conforme indicado. Executa um sincronismo (SYNCPOINT) em caso de sucesso ou realiza rollback em caso de erro, retornando mensagens apropriadas ao usuário sobre o status da operação de marcação de fraude.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE WS-FRAUD-AUTH-RECORD           TO PENDING-AUTH-DETAILS
           DISPLAY 'RPT DT: ' PA-FRAUD-RPT-DATE

           EXEC DLI REPL USING PCB(PAUT-PCB-NUM)
                SEGMENT (PAUTDTL1)
                FROM (PENDING-AUTH-DETAILS)
           END-EXEC

           MOVE DIBSTAT                        TO IMS-RETURN-CODE
           EVALUATE TRUE
               WHEN STATUS-OK
                  PERFORM TAKE-SYNCPOINT
                  IF PA-FRAUD-REMOVED
                     MOVE 'AUTH FRAUD REMOVED...'   TO WS-MESSAGE
                  ELSE
                     MOVE 'AUTH MARKED FRAUD...'    TO WS-MESSAGE
                  END-IF
               WHEN OTHER
                  PERFORM ROLL-BACK

                  MOVE 'Y'     TO WS-ERR-FLG

                  STRING
                  ' System error while FRAUD Tagging, ROLLBACK||'
                  IMS-RETURN-CODE
                  DELIMITED BY SIZE
                  INTO WS-MESSAGE
                  END-STRING
                  PERFORM SEND-AUTHVIEW-SCREEN
           END-EVALUATE
           .

      *****************************************************************
      * TAKE SYNCPOINT                                                *
      *****************************************************************
```

</details>
 



 
 
### TAKE-SYNCPOINT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:557-564</code></span>
</div>
Executa um ponto de sincronização (syncpoint) no CICS para confirmar todas as alterações de banco de dados realizadas na transação atual. Este mecanismo garante a integridade transacional ao finalizar operações de modificação de dados, permitindo que as mudanças sejam persistidas ou revertidas como uma unidade atômica.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS SYNCPOINT
           END-EXEC
           .

      *****************************************************************
      * ROLLBACK THE DB CHANGES                                       *
      *****************************************************************
```

</details>
 



 
 
### ROLL-BACK
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:565-573</code></span>
</div>
Executa um rollback de transação CICS, desfazendo todas as alterações realizadas desde o último ponto de sincronização. Este parágrafo é utilizado para reverter operações em caso de erro ou falha durante o processamento de transações, garantindo a integridade dos dados ao restaurar o estado anterior da transação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS
              SYNCPOINT ROLLBACK
           END-EXEC
           .

      *****************************************************************
      * SCHEDULE PSB                                                  *
      *****************************************************************
```

</details>
 



 
 
### SCHEDULE-PSB
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COPAUS1C.cbl:574-603</code></span>
</div>
Realiza o agendamento (scheduling) de um PSB (Program Specification Block) no IMS, com tratamento de re-agendamento quando necessário. O parágrafo executa o comando DLI SCHD para ativar o PSB, verifica o status da operação e, em caso de falha, registra uma mensagem de erro e envia uma tela de notificação ao usuário. Se o PSB já foi agendado anteriormente, primeiro encerra a sessão anterior (TERM) antes de realizar um novo agendamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC DLI SCHD
                PSB((PSB-NAME))
                NODHABEND
           END-EXEC
           MOVE DIBSTAT        TO IMS-RETURN-CODE
           IF PSB-SCHEDULED-MORE-THAN-ONCE
              EXEC DLI TERM
              END-EXEC

              EXEC DLI SCHD
                   PSB((PSB-NAME))
                   NODHABEND
              END-EXEC
              MOVE DIBSTAT     TO IMS-RETURN-CODE
           END-IF
           IF STATUS-OK
              SET IMS-PSB-SCHD           TO TRUE
           ELSE
              MOVE 'Y'     TO WS-ERR-FLG

              STRING
                  ' System error while scheduling PSB: Code:'
              IMS-RETURN-CODE
              DELIMITED BY SIZE
              INTO WS-MESSAGE
              END-STRING
              PERFORM SEND-AUTHVIEW-SCREEN
           END-IF
           .
```

</details>
 
 
 
 
 
 

 