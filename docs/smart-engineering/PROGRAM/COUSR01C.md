# COUSR01C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:1-299</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa CICS que gerencia a adição de novos usuários (Regular ou Admin) ao arquivo USRSEC. Implementa validação de campos obrigatórios (nome, sobrenome, ID de usuário, senha e tipo de usuário), tratamento de chaves duplicadas e persistência de dados através de operações WRITE no dataset USRSEC. Fornece interface de tela interativa com navegação entre programas via teclas de função (PF3 para retorno, PF4 para limpeza) e mensagens de feedback ao usuário sobre o resultado da operação.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CSUSR01Y" class="badge">CSUSR01Y</a>

  <a href="/COPYBOOK/COUSR01" class="badge">COUSR01</a>

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/PROGRAM/COSGN00C" class="badge">COSGN00C</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:26-26</code></span>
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
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:31-60</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis locais e estruturas de dados utilizadas pelo programa COUSR01C para gerenciamento de usuários e segurança. Contém variáveis de controle como identificadores de programa e transação, flags de erro, códigos de resposta CICS, além de incluir estruturas de dados compartilhadas através de COPY statements para mensagens, dados de usuário, atributos de tela e constantes do sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```

       WORKING-STORAGE SECTION.

       01 WS-VARIABLES.
         05 WS-PGMNAME                 PIC X(08) VALUE 'COUSR01C'.
         05 WS-TRANID                  PIC X(04) VALUE 'CU01'.
         05 WS-MESSAGE                 PIC X(80) VALUE SPACES.
         05 WS-USRSEC-FILE             PIC X(08) VALUE 'USRSEC  '.
         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.
           88 ERR-FLG-ON                         VALUE 'Y'.
           88 ERR-FLG-OFF                        VALUE 'N'.
         05 WS-RESP-CD                 PIC S9(09) COMP VALUE ZEROS.
         05 WS-REAS-CD                 PIC S9(09) COMP VALUE ZEROS.

       COPY COCOM01Y.

       COPY COUSR01.

       COPY COTTL01Y.
       COPY CSDAT01Y.
       COPY CSMSG01Y.
       COPY CSUSR01Y.

       COPY DFHAID.
       COPY DFHBMSCA.
      *COPY DFHATTR.

      *----------------------------------------------------------------*
      *                        LINKAGE SECTION
      *----------------------------------------------------------------*
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:60-67</code></span>
</div>
A seção de ligação que define a área de comunicação (COMMAREA) utilizada para passar dados entre programas CICS. Contém um buffer de tamanho variável (até 32.767 bytes) que recebe parâmetros do programa chamador, permitindo a integração entre diferentes módulos da aplicação de gerenciamento de cartões de crédito.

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
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:71-114</code></span>
</div>
Parágrafo principal que controla o fluxo de execução da tela de adição de usuários (COUSR1AO). Inicializa flags de erro e mensagens, valida a presença de dados na COMMAREA e, se for a primeira entrada, exibe a tela de cadastro. Nas entradas subsequentes, processa as teclas de função (ENTER para validar dados, PF3 para retornar à tela anterior, PF4 para limpar a tela) e retorna o controle ao CICS com a COMMAREA atualizada para manter o estado da transação.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
SET ERR-FLG-OFF TO TRUE

           MOVE SPACES TO WS-MESSAGE
                          ERRMSGO OF COUSR1AO

           IF EIBCALEN = 0
               MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM
               PERFORM RETURN-TO-PREV-SCREEN
           ELSE
               MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
               IF NOT CDEMO-PGM-REENTER
                   SET CDEMO-PGM-REENTER    TO TRUE
                   MOVE LOW-VALUES          TO COUSR1AO
                   MOVE -1       TO FNAMEL OF COUSR1AI
                   PERFORM SEND-USRADD-SCREEN
               ELSE
                   PERFORM RECEIVE-USRADD-SCREEN
                   EVALUATE EIBAID
                       WHEN DFHENTER
                           PERFORM PROCESS-ENTER-KEY
                       WHEN DFHPF3
                           MOVE 'COADM01C' TO CDEMO-TO-PROGRAM
                           PERFORM RETURN-TO-PREV-SCREEN
                       WHEN DFHPF4
                           PERFORM CLEAR-CURRENT-SCREEN
                       WHEN OTHER
                           MOVE 'Y'                       TO WS-ERR-FLG
                           MOVE -1       TO FNAMEL OF COUSR1AI
                           MOVE CCDA-MSG-INVALID-KEY      TO WS-MESSAGE
                           PERFORM SEND-USRADD-SCREEN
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
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:115-164</code></span>
</div>
Valida os campos obrigatórios do formulário de adição de usuário (nome, sobrenome, ID de usuário, senha e tipo de usuário), exibindo mensagens de erro específicas e destacando o campo inválido quando algum campo estiver vazio. Caso todos os campos sejam preenchidos corretamente, transfere os dados para as variáveis de trabalho e executa a gravação do novo usuário no arquivo de segurança.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EVALUATE TRUE
               WHEN FNAMEI OF COUSR1AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'First Name can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO FNAMEL OF COUSR1AI
                   PERFORM SEND-USRADD-SCREEN
               WHEN LNAMEI OF COUSR1AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Last Name can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO LNAMEL OF COUSR1AI
                   PERFORM SEND-USRADD-SCREEN
               WHEN USERIDI OF COUSR1AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'User ID can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO USERIDL OF COUSR1AI
                   PERFORM SEND-USRADD-SCREEN
               WHEN PASSWDI OF COUSR1AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Password can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO PASSWDL OF COUSR1AI
                   PERFORM SEND-USRADD-SCREEN
               WHEN USRTYPEI OF COUSR1AI = SPACES OR LOW-VALUES
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'User Type can NOT be empty...' TO
                                   WS-MESSAGE
                   MOVE -1       TO USRTYPEL OF COUSR1AI
                   PERFORM SEND-USRADD-SCREEN
               WHEN OTHER
                   MOVE -1       TO FNAMEL OF COUSR1AI
                   CONTINUE
           END-EVALUATE

           IF NOT ERR-FLG-ON
               MOVE USERIDI  OF COUSR1AI TO SEC-USR-ID
               MOVE FNAMEI   OF COUSR1AI TO SEC-USR-FNAME
               MOVE LNAMEI   OF COUSR1AI TO SEC-USR-LNAME
               MOVE PASSWDI  OF COUSR1AI TO SEC-USR-PWD
               MOVE USRTYPEI OF COUSR1AI TO SEC-USR-TYPE
               PERFORM WRITE-USER-SEC-FILE
           END-IF.

      *----------------------------------------------------------------*
      *                      RETURN-TO-PREV-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RETURN-TO-PREV-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:165-183</code></span>
</div>
Realiza a navegação de retorno para a tela anterior do sistema, preparando os dados de contexto necessários para manter a rastreabilidade da transação. Valida se o programa de destino foi definido, utilizando como padrão o programa de login (COSGN00C) caso não tenha sido especificado. Executa uma transferência de controle (XCTL) via CICS, passando a área de comunicação compartilhada (COMMAREA) que contém informações da transação atual, ID do usuário e contexto do programa para a próxima tela.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF CDEMO-TO-PROGRAM = LOW-VALUES OR SPACES
               MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM
           END-IF
           MOVE WS-TRANID    TO CDEMO-FROM-TRANID
           MOVE WS-PGMNAME   TO CDEMO-FROM-PROGRAM
      *    MOVE WS-USER-ID   TO CDEMO-USER-ID
      *    MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE
           MOVE ZEROS        TO CDEMO-PGM-CONTEXT
           EXEC CICS
               XCTL PROGRAM(CDEMO-TO-PROGRAM)
               COMMAREA(CARDDEMO-COMMAREA)
           END-EXEC.


      *----------------------------------------------------------------*
      *                      SEND-USRADD-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### SEND-USRADD-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:184-200</code></span>
</div>
Envia a tela de adição de usuário (COUSR1A) para o terminal, preenchendo o cabeçalho com informações padrão e exibindo mensagens de erro ou status armazenadas em WS-MESSAGE. A operação limpa a tela anterior e posiciona o cursor para entrada do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM POPULATE-HEADER-INFO

           MOVE WS-MESSAGE TO ERRMSGO OF COUSR1AO

           EXEC CICS SEND
                     MAP('COUSR1A')
                     MAPSET('COUSR01')
                     FROM(COUSR1AO)
                     ERASE
                     CURSOR
           END-EXEC.

      *----------------------------------------------------------------*
      *                      RECEIVE-USRADD-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RECEIVE-USRADD-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:201-213</code></span>
</div>
Recebe dados do mapa COUSR1A (tela de adição de usuário) através da interface CICS, armazenando as informações capturadas na estrutura COUSR1AI e registrando códigos de resposta e razão para tratamento de erros. Este parágrafo é responsável pela entrada de dados do usuário na operação de cadastro de novo cliente no sistema de gerenciamento de cartão de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE
                     MAP('COUSR1A')
                     MAPSET('COUSR01')
                     INTO(COUSR1AI)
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
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:214-237</code></span>
</div>
Popula os campos de cabeçalho da tela com informações do sistema, incluindo data e hora atuais, títulos da aplicação, identificador da transação e nome do programa. Extrai componentes de data e hora do valor retornado por CURRENT-DATE, formata-os no padrão MM-DD-YY e HH-MM-SS, e atribui todos os valores aos campos de saída (O) do mapa COUSR1AO para exibição na interface do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA

           MOVE CCDA-TITLE01           TO TITLE01O OF COUSR1AO
           MOVE CCDA-TITLE02           TO TITLE02O OF COUSR1AO
           MOVE WS-TRANID              TO TRNNAMEO OF COUSR1AO
           MOVE WS-PGMNAME             TO PGMNAMEO OF COUSR1AO

           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY

           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF COUSR1AO

           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS

           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF COUSR1AO.

      *----------------------------------------------------------------*
      *                      WRITE-USER-SEC-FILE
      *----------------------------------------------------------------*
```

</details>
 



 
 
### WRITE-USER-SEC-FILE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:238-278</code></span>
</div>
Realiza a escrita de um novo registro de usuário no arquivo de segurança CICS, validando a operação e retornando mensagens de feedback ao usuário. O parágrafo trata três cenários: sucesso na adição do usuário (limpando campos e exibindo mensagem de confirmação em verde), tentativa de duplicação de ID de usuário (sinalizando erro e posicionando o cursor no campo de ID), e falhas genéricas de escrita (exibindo mensagem de erro e posicionando o cursor no campo de nome).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS WRITE
                DATASET   (WS-USRSEC-FILE)
                FROM      (SEC-USER-DATA)
                LENGTH    (LENGTH OF SEC-USER-DATA)
                RIDFLD    (SEC-USR-ID)
                KEYLENGTH (LENGTH OF SEC-USR-ID)
                RESP      (WS-RESP-CD)
                RESP2     (WS-REAS-CD)
           END-EXEC.

           EVALUATE WS-RESP-CD
               WHEN DFHRESP(NORMAL)
                   PERFORM INITIALIZE-ALL-FIELDS
                   MOVE SPACES             TO WS-MESSAGE
                   MOVE DFHGREEN           TO ERRMSGC  OF COUSR1AO
                   STRING 'User '     DELIMITED BY SIZE
                          SEC-USR-ID  DELIMITED BY SPACE
                          ' has been added ...' DELIMITED BY SIZE
                     INTO WS-MESSAGE
                   PERFORM SEND-USRADD-SCREEN
               WHEN DFHRESP(DUPKEY)
               WHEN DFHRESP(DUPREC)
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'User ID already exist...' TO
                                   WS-MESSAGE
                   MOVE -1       TO USERIDL OF COUSR1AI
                   PERFORM SEND-USRADD-SCREEN
               WHEN OTHER
      *            DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD
                   MOVE 'Y'     TO WS-ERR-FLG
                   MOVE 'Unable to Add User...' TO
                                   WS-MESSAGE
                   MOVE -1       TO FNAMEL OF COUSR1AI
                   PERFORM SEND-USRADD-SCREEN
           END-EVALUATE.

      *----------------------------------------------------------------*
      *                      CLEAR-CURRENT-SCREEN
      *----------------------------------------------------------------*
```

</details>
 



 
 
### CLEAR-CURRENT-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:279-286</code></span>
</div>
Parágrafo responsável por limpar a tela atual e preparar a interface para uma nova operação. Executa a inicialização de todos os campos de dados e envia a tela de adição de usuário (USRADD) para o terminal, garantindo um estado limpo e consistente da aplicação antes de novas interações do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM INITIALIZE-ALL-FIELDS.
           PERFORM SEND-USRADD-SCREEN.

      *----------------------------------------------------------------*
      *                      INITIALIZE-ALL-FIELDS
      *----------------------------------------------------------------*
```

</details>
 



 
 
### INITIALIZE-ALL-FIELDS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:287-294</code></span>
</div>
Inicializa todos os campos de entrada da tela de usuário, limpando os dados anteriores e preparando a interface para uma nova operação. Define o comprimento do nome como -1 (indicando campo vazio) e limpa os campos de ID do usuário, nome, sobrenome, senha e tipo de usuário, garantindo um estado consistente da aplicação antes de processar novas requisições.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE -1              TO FNAMEL OF COUSR1AI
           MOVE SPACES          TO USERIDI  OF COUSR1AI
                                   FNAMEI   OF COUSR1AI
                                   LNAMEI   OF COUSR1AI
                                   PASSWDI  OF COUSR1AI
                                   USRTYPEI OF COUSR1AI
```

</details>
 



 
 
### WS-MESSAGE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01C.cbl:295-299</code></span>
</div>
Parágrafo de trabalho que armazena informações de versão e data de compilação do programa CardDemo, utilizado para rastreamento e identificação da versão específica da aplicação em execução.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
*
      * Ver: CardDemo_v1.0-15-g27d6c6f-68 Date: 2022-07-19 23:12:34 CDT
      *
```

</details>
 
 
 
 
 
 

 