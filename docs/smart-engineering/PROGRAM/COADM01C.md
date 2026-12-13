# COADM01C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:1-288</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa CICS que apresenta o menu administrativo para usuários com privilégios de administrador no sistema CardDemo. Gerencia a navegação entre as opções administrativas disponíveis, validando a entrada do usuário e transferindo o controle para os programas correspondentes através de XCTL. Implementa tratamento de erros para opções inválidas e oferece a possibilidade de retorno à tela de login através da tecla PF3.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CSUSR01Y" class="badge">CSUSR01Y</a>

  <a href="/COPYBOOK/COADM01" class="badge">COADM01</a>

  <a href="/COPYBOOK/COADM02Y" class="badge">COADM02Y</a>

  <a href="/COPYBOOK/CSDAT01Y" class="badge">CSDAT01Y</a>

  <a href="/COPYBOOK/CSMSG01Y" class="badge">CSMSG01Y</a>

  <a href="/PROGRAM/COSGN00C" class="badge">COSGN00C</a>

  <a href="/COPYBOOK/COCOM01Y" class="badge">COCOM01Y</a>

  <a href="/COPYBOOK/COTTL01Y" class="badge">COTTL01Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### CONFIGURATION SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:26-26</code></span>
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
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:31-64</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis globais e estruturas de dados utilizadas pelo programa COADM01C, um módulo administrativo do sistema de gerenciamento de cartões de crédito. Contém variáveis de controle como identificadores de programa e transação, flags de erro, códigos de resposta CICS, e opções de processamento, além de incorporar múltiplas copybooks que definem estruturas de dados compartilhadas para comunicação com arquivos de segurança de usuários, mensagens do sistema e interfaces de tela (MAPs CICS).

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
        
       WORKING-STORAGE SECTION.                                                 
                                                                                
       01 WS-VARIABLES.                                                         
         05 WS-PGMNAME                 PIC X(08) VALUE 'COADM01C'.              
         05 WS-TRANID                  PIC X(04) VALUE 'CA00'.                  
         05 WS-MESSAGE                 PIC X(80) VALUE SPACES.                  
         05 WS-USRSEC-FILE             PIC X(08) VALUE 'USRSEC  '.              
         05 WS-ERR-FLG                 PIC X(01) VALUE 'N'.                     
           88 ERR-FLG-ON                         VALUE 'Y'.                     
           88 ERR-FLG-OFF                        VALUE 'N'.                     
         05 WS-RESP-CD                 PIC S9(09) COMP VALUE ZEROS.             
         05 WS-REAS-CD                 PIC S9(09) COMP VALUE ZEROS.             
         05 WS-OPTION-X                PIC X(02) JUST RIGHT.                    
         05 WS-OPTION                  PIC 9(02) VALUE 0.                       
         05 WS-IDX                     PIC S9(04) COMP VALUE ZEROS.             
         05 WS-ADMIN-OPT-TXT           PIC X(40) VALUE SPACES.                  
                                                                                
       COPY COCOM01Y.                                                           
       COPY COADM02Y.                                                           
                                                                                
       COPY COADM01.                                                            
                                                                                
       COPY COTTL01Y.                                                           
       COPY CSDAT01Y.                                                           
       COPY CSMSG01Y.                                                           
       COPY CSUSR01Y.                                                           
                                                                                
       COPY DFHAID.                                                             
       COPY DFHBMSCA.                                                           
                                                                                
      *----------------------------------------------------------------*        
      *                        LINKAGE SECTION                                  
      *----------------------------------------------------------------*
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:64-71</code></span>
</div>
A seção de ligação que define a área de comunicação (COMMAREA) utilizada para passar dados entre programas CICS. Implementa um buffer dinâmico de até 32.767 bytes que se adapta ao tamanho real dos dados transmitidos, permitindo a troca de informações entre transações e programas dentro do ambiente de gerenciamento de cartões de crédito.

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
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:75-118</code></span>
</div>
Parágrafo principal que controla o fluxo de interação do usuário com a tela de menu do sistema de cartão de crédito. Inicializa o tratamento de erros CICS, valida a presença de dados de comunicação entre programas e, em primeira execução, exibe a tela de menu; nas execuções subsequentes, processa as entradas do usuário (tecla Enter para processar ações, PF3 para retornar à tela de login) e retorna o controle ao CICS mantendo o estado da aplicação através da COMMAREA.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS
                HANDLE CONDITION PGMIDERR(PGMIDERR-ERR-PARA)
           END-EXEC

           SET ERR-FLG-OFF TO TRUE                                              
                                                                                
           MOVE SPACES TO WS-MESSAGE                                            
                          ERRMSGO OF COADM1AO                                   
                                                                                
           IF EIBCALEN = 0                                                      
               MOVE 'COSGN00C' TO CDEMO-FROM-PROGRAM                            
               PERFORM RETURN-TO-SIGNON-SCREEN                                  
           ELSE                                                                 
               MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA                
               IF NOT CDEMO-PGM-REENTER                                         
                   SET CDEMO-PGM-REENTER    TO TRUE                             
                   MOVE LOW-VALUES          TO COADM1AO                         
                   PERFORM SEND-MENU-SCREEN                                     
               ELSE                                                             
                   PERFORM RECEIVE-MENU-SCREEN                                  
                   EVALUATE EIBAID                                              
                       WHEN DFHENTER                                            
                           PERFORM PROCESS-ENTER-KEY                            
                       WHEN DFHPF3                                              
                           MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM                  
                           PERFORM RETURN-TO-SIGNON-SCREEN                      
                       WHEN OTHER                                               
                           MOVE 'Y'                       TO WS-ERR-FLG         
                           MOVE CCDA-MSG-INVALID-KEY      TO WS-MESSAGE         
                           PERFORM SEND-MENU-SCREEN                             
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
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:119-162</code></span>
</div>
Processa a entrada do usuário na tela de menu administrativo, validando a opção selecionada e realizando o desvio para o programa correspondente. O parágrafo remove espaços em branco da entrada, converte para numérico, valida se a opção está dentro do intervalo permitido e, caso válida, executa um XCTL para transferir o controle ao programa administrativo selecionado através da COMMAREA compartilhada. Se a opção for inválida ou o programa não estiver instalado, exibe mensagem de erro e retorna à tela de menu.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM VARYING WS-IDX                                               
                   FROM LENGTH OF OPTIONI OF COADM1AI BY -1 UNTIL               
                   OPTIONI OF COADM1AI(WS-IDX:1) NOT = SPACES OR                
                   WS-IDX = 1                                                   
           END-PERFORM                                                          
           MOVE OPTIONI OF COADM1AI(1:WS-IDX) TO WS-OPTION-X                    
           INSPECT WS-OPTION-X REPLACING ALL ' ' BY '0'                         
           MOVE WS-OPTION-X              TO WS-OPTION                           
           MOVE WS-OPTION                TO OPTIONO OF COADM1AO                 
                                                                                
           IF WS-OPTION IS NOT NUMERIC OR                                       
              WS-OPTION > CDEMO-ADMIN-OPT-COUNT OR                              
              WS-OPTION = ZEROS                                                 
               MOVE 'Y'     TO WS-ERR-FLG                                       
               MOVE 'Please enter a valid option number...' TO                  
                                       WS-MESSAGE                               
               PERFORM SEND-MENU-SCREEN                                         
           END-IF                                                               

           IF NOT ERR-FLG-ON                                                    
               IF CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION)(1:5) NOT = 'DUMMY'
                   MOVE WS-TRANID    TO CDEMO-FROM-TRANID                       
                   MOVE WS-PGMNAME   TO CDEMO-FROM-PROGRAM                      
                   MOVE ZEROS        TO CDEMO-PGM-CONTEXT                       
                   EXEC CICS                                                    
                       XCTL PROGRAM(CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION))         
                       COMMAREA(CARDDEMO-COMMAREA)                              
                   END-EXEC                                                     
               END-IF                                                           
               MOVE SPACES             TO WS-MESSAGE                            
               MOVE DFHGREEN           TO ERRMSGC  OF COADM1AO                  
               STRING 'This option '       DELIMITED BY SIZE                    
      *                CDEMO-ADMIN-OPT-NAME(WS-OPTION)                          
      *                                DELIMITED BY SIZE                        
                       'is not installed ...'   DELIMITED BY SIZE               
                  INTO WS-MESSAGE                                               
               PERFORM SEND-MENU-SCREEN                                         
           END-IF.                                                              
                                                                                
      *----------------------------------------------------------------*        
      *                      RETURN-TO-SIGNON-SCREEN                            
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RETURN-TO-SIGNON-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:163-174</code></span>
</div>
Realiza a transferência de controle para o programa de tela de autenticação (COSGN00C) ou para um programa alternativo especificado. Se nenhum programa de destino foi definido, estabelece o programa padrão de login antes de executar a transferência via XCTL do CICS, garantindo que o usuário retorne ao ponto de entrada do sistema.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF CDEMO-TO-PROGRAM = LOW-VALUES OR SPACES                           
               MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM                              
           END-IF                                                               
           EXEC CICS                                                            
               XCTL PROGRAM(CDEMO-TO-PROGRAM)                                   
           END-EXEC.                                                            
                                                                                
      *----------------------------------------------------------------*        
      *                      SEND-MENU-SCREEN                                   
      *----------------------------------------------------------------*
```

</details>
 



 
 
### SEND-MENU-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:175-191</code></span>
</div>
Parágrafo responsável por exibir a tela de menu principal do sistema. Executa a população das informações de cabeçalho, constrói as opções de menu disponíveis e envia o mapa COADM1A via CICS, limpando a tela anterior e exibindo mensagens de status ao usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM POPULATE-HEADER-INFO                                         
           PERFORM BUILD-MENU-OPTIONS                                           
                                                                                
           MOVE WS-MESSAGE TO ERRMSGO OF COADM1AO                               
                                                                                
           EXEC CICS SEND                                                       
                     MAP('COADM1A')                                             
                     MAPSET('COADM01')                                          
                     FROM(COADM1AO)                                             
                     ERASE                                                      
           END-EXEC.                                                            
                                                                                
      *----------------------------------------------------------------*        
      *                      RECEIVE-MENU-SCREEN                                
      *----------------------------------------------------------------*
```

</details>
 



 
 
### RECEIVE-MENU-SCREEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:192-204</code></span>
</div>
Recebe dados da tela de menu do usuário através do mapa COADM1A do mapset COADM01, armazenando as informações capturadas na estrutura COADM1AI e registrando o status da operação nos campos de resposta para tratamento de erros subsequente.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXEC CICS RECEIVE                                                    
                     MAP('COADM1A')                                             
                     MAPSET('COADM01')                                          
                     INTO(COADM1AI)                                             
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
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:205-228</code></span>
</div>
Popula os campos de cabeçalho da tela de administração com informações do sistema. Obtém a data e hora atual do sistema, formata-as nos padrões MM-DD-YY e HH-MM-SS respectivamente, e as exibe junto com títulos, identificador da transação e nome do programa na MAP COADM1AO. Este parágrafo é responsável por manter o cabeçalho da interface atualizado com informações contextuais da sessão.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA                       
                                                                                
           MOVE CCDA-TITLE01           TO TITLE01O OF COADM1AO                  
           MOVE CCDA-TITLE02           TO TITLE02O OF COADM1AO                  
           MOVE WS-TRANID              TO TRNNAMEO OF COADM1AO                  
           MOVE WS-PGMNAME             TO PGMNAMEO OF COADM1AO                  
                                                                                
           MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM                         
           MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD                         
           MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY                         
                                                                                
           MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF COADM1AO                  
                                                                                
           MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH                         
           MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM                         
           MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS                         
                                                                                
           MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF COADM1AO.                 
                                                                                
      *----------------------------------------------------------------*        
      *                      BUILD-MENU-OPTIONS                                 
      *----------------------------------------------------------------*
```

</details>
 



 
 
### BUILD-MENU-OPTIONS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:229-269</code></span>
</div>
Constrói dinamicamente as opções de menu do painel administrativo iterando sobre o array de opções disponíveis e formatando cada uma com seu número e descrição. As opções formatadas são então mapeadas para os campos de saída correspondentes da tela (OPTN001O até OPTN010O) através de um EVALUATE, permitindo exibição flexível de até dez opções de menu na interface do usuário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
PERFORM VARYING WS-IDX FROM 1 BY 1 UNTIL                             
                           WS-IDX > CDEMO-ADMIN-OPT-COUNT                       
                                                                                
               MOVE SPACES             TO WS-ADMIN-OPT-TXT                      
                                                                                
               STRING CDEMO-ADMIN-OPT-NUM(WS-IDX)  DELIMITED BY SIZE            
                      '. '                         DELIMITED BY SIZE            
                      CDEMO-ADMIN-OPT-NAME(WS-IDX) DELIMITED BY SIZE            
                 INTO WS-ADMIN-OPT-TXT                                          
                                                                                
               EVALUATE WS-IDX                                                  
                   WHEN 1                                                       
                       MOVE WS-ADMIN-OPT-TXT TO OPTN001O                        
                   WHEN 2                                                       
                       MOVE WS-ADMIN-OPT-TXT TO OPTN002O                        
                   WHEN 3                                                       
                       MOVE WS-ADMIN-OPT-TXT TO OPTN003O                        
                   WHEN 4                                                       
                       MOVE WS-ADMIN-OPT-TXT TO OPTN004O                        
                   WHEN 5                                                       
                       MOVE WS-ADMIN-OPT-TXT TO OPTN005O                        
                   WHEN 6                                                       
                       MOVE WS-ADMIN-OPT-TXT TO OPTN006O                        
                   WHEN 7                                                       
                       MOVE WS-ADMIN-OPT-TXT TO OPTN007O                        
                   WHEN 8                                                       
                       MOVE WS-ADMIN-OPT-TXT TO OPTN008O                        
                   WHEN 9                                                       
                       MOVE WS-ADMIN-OPT-TXT TO OPTN009O                        
                   WHEN 10                                                      
                       MOVE WS-ADMIN-OPT-TXT TO OPTN010O                        
                   WHEN OTHER                                                   
                       CONTINUE                                                 
               END-EVALUATE                                                     
                                                                                
           END-PERFORM.                                                         
      *----------------------------------------------------------------*        
      *      PGMIDERROR     HANDLE-MISSING MENU OPTIONS                         
      *----------------------------------------------------------------*
```

</details>
 



 
 
### PGMIDERR-ERR-PARA
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COADM01C.cbl:270-288</code></span>
</div>
Parágrafo responsável por tratar erros de opções não instaladas no sistema de administração. Constrói uma mensagem de erro indicando que a opção selecionada não está disponível, exibe a tela de menu com a mensagem formatada em verde e retorna o controle ao CICS mantendo o contexto da transação através da COMMAREA.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE SPACES             TO WS-MESSAGE                                
           MOVE DFHGREEN           TO ERRMSGC  OF COADM1AO                      
           STRING 'This option '       DELIMITED BY SIZE                        
      *                CDEMO-ADMIN-OPT-NAME(WS-OPTION)                          
      *                                DELIMITED BY SIZE                        
                       'is not installed ...'   DELIMITED BY SIZE               
           INTO WS-MESSAGE
                                                                                
           PERFORM SEND-MENU-SCREEN
           EXEC CICS RETURN                                                     
                     TRANSID (WS-TRANID)                                        
                     COMMAREA (CARDDEMO-COMMAREA)                               
           END-EXEC.
           .
                                                                                
      *                                                                         
      * Ver: CardDemo_v1.0-15-g27d6c6f-68 Date: 2022-07-19 23:12:32 CDT         
      *
```

</details>
 
 
 
 
 
 

 