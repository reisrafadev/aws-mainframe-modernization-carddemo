# CBACT02C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBACT02C.cbl:1-178</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que realiza leitura sequencial de um arquivo VSAM indexado (KSDS) contendo dados de cartões de crédito e exibe cada registro processado. O programa abre o arquivo de cartões, itera através de todos os registros até o final do arquivo, exibindo os dados de cada cartão, e finaliza com o fechamento adequado do arquivo, tratando erros de I/O com abend controlado em caso de falhas durante as operações de acesso ao arquivo.


 





## Referências
<div class="badges">

  <a href="/BATCH/CARDFILE" class="badge">CARDFILE</a>

  <a href="/COPYBOOK/CVACT02Y" class="badge">CVACT02Y</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT02C.cbl:26-33</code></span>
</div>
Seção responsável pela definição e configuração do arquivo de dados CARDFILE, um arquivo indexado que armazena informações de cartões de crédito. Estabelece o acesso sequencial ao arquivo utilizando o número do cartão (FD-CARD-NUM) como chave de índice, com monitoramento de status de operações através da variável CARDFILE-STATUS para tratamento de erros e validações durante leitura e escrita de registros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.                                                    
       FILE-CONTROL.                                                            
           SELECT CARDFILE-FILE ASSIGN TO   CARDFILE                            
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS SEQUENTIAL                                    
                  RECORD KEY   IS FD-CARD-NUM                                   
                  FILE STATUS  IS CARDFILE-STATUS.                              
      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT02C.cbl:35-39</code></span>
</div>
Seção que define a estrutura do arquivo CARDFILE-FILE, utilizado para armazenar registros de cartões de crédito. Cada registro contém o número do cartão (16 caracteres) e dados associados do cartão (134 caracteres), fornecendo a base para operações de leitura e escrita de informações de cartões no sistema de gerenciamento de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.                                                            
       FD  CARDFILE-FILE.                                                       
       01  FD-CARDFILE-REC.                                                     
           05 FD-CARD-NUM                       PIC X(16).                      
           05 FD-CARD-DATA                      PIC X(134).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT02C.cbl:39-68</code></span>
</div>
A seção de armazenamento de trabalho que define as variáveis de controle e status necessárias para o processamento de operações com arquivos de cartão de crédito. Inclui estruturas para capturar códigos de status de I/O (CARDFILE-STATUS e IO-STATUS), variáveis de conversão binária para manipulação de dados, flags de controle de fluxo (END-OF-FILE) e variáveis de resultado da aplicação (APPL-RESULT) com condition names para tratamento de condições específicas como fim de arquivo (APPL-EOF). Também incorpora definições externas através do COPY CVACT02Y para estruturas de dados compartilhadas do sistema de cartões.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
                     
                                                                                
       WORKING-STORAGE SECTION.                                                 
                                                                                
      *****************************************************************         
       COPY CVACT02Y.                                                           
       01  CARDFILE-STATUS.                                                     
           05  CARDFILE-STAT1      PIC X.                                       
           05  CARDFILE-STAT2      PIC X.                                       
                                                                                
       01  IO-STATUS.                                                           
           05  IO-STAT1            PIC X.                                       
           05  IO-STAT2            PIC X.                                       
       01  TWO-BYTES-BINARY        PIC 9(4) BINARY.                             
       01  TWO-BYTES-ALPHA         REDEFINES TWO-BYTES-BINARY.                  
           05  TWO-BYTES-LEFT      PIC X.                                       
           05  TWO-BYTES-RIGHT     PIC X.                                       
       01  IO-STATUS-04.                                                        
           05  IO-STATUS-0401      PIC 9   VALUE 0.                             
           05  IO-STATUS-0403      PIC 999 VALUE 0.                             
                                                                                
       01  APPL-RESULT             PIC S9(9)   COMP.                            
           88  APPL-AOK            VALUE 0.                                     
           88  APPL-EOF            VALUE 16.                                    
                                                                                
       01  END-OF-FILE             PIC X(01)    VALUE 'N'.                      
       01  ABCODE                  PIC S9(9) BINARY.                            
       01  TIMING                  PIC S9(9) BINARY.                            
                                                                                
      *****************************************************************
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### 1000-CARDFILE-GET-NEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT02C.cbl:92-117</code></span>
</div>
Realiza a leitura sequencial do arquivo CARDFILE, recuperando o próximo registro de cartão de crédito. Valida o status da operação de leitura, definindo códigos de resultado apropriados (sucesso, fim de arquivo ou erro) e tratando condições de erro com exibição de mensagens e encerramento do programa quando necessário.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ CARDFILE-FILE INTO CARD-RECORD.                                 
           IF  CARDFILE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
      *        DISPLAY CARD-RECORD                                              
           ELSE                                                                 
               IF  CARDFILE-STATUS = '10'                                       
                   MOVE 16 TO APPL-RESULT                                       
               ELSE                                                             
                   MOVE 12 TO APPL-RESULT                                       
               END-IF                                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               IF  APPL-EOF                                                     
                   MOVE 'Y' TO END-OF-FILE                                      
               ELSE                                                             
                   DISPLAY 'ERROR READING CARDFILE'                             
                   MOVE CARDFILE-STATUS TO IO-STATUS                            
                   PERFORM 9910-DISPLAY-IO-STATUS                               
                   PERFORM 9999-ABEND-PROGRAM                                   
               END-IF                                                           
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0000-CARDFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT02C.cbl:118-135</code></span>
</div>
Realiza a abertura do arquivo CARDFILE em modo de leitura, validando o status da operação. Define o código de resultado da aplicação (APPL-RESULT) como 0 em caso de sucesso ou 12 em caso de falha. Se a abertura falhar, exibe mensagem de erro com o status I/O e encerra o programa de forma controlada.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT CARDFILE-FILE                                             
           IF  CARDFILE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING CARDFILE'                                 
               MOVE CARDFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9000-CARDFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT02C.cbl:136-153</code></span>
</div>
Parágrafo responsável por encerrar o arquivo CARDFILE de forma segura. Realiza o fechamento do arquivo e valida o status da operação através do código de retorno CARDFILE-STATUS. Caso o fechamento seja bem-sucedido (status '00'), define APPL-RESULT como zero; caso contrário, atribui o valor 12 indicando erro. Se a operação falhar, exibe mensagem de erro, registra o status de I/O e ativa o procedimento de encerramento anormal do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.                                    
           CLOSE CARDFILE-FILE                                                  
           IF  CARDFILE-STATUS = '00'                                           
               SUBTRACT APPL-RESULT FROM APPL-RESULT                            
           ELSE                                                                 
               ADD 12 TO ZERO GIVING APPL-RESULT                                
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING CARDFILE'                                 
               MOVE CARDFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.
```

</details>
 



 
 
### 9999-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT02C.cbl:154-160</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma controlada através de um abend (abnormal end). Exibe uma mensagem de notificação, configura o código de abend como 999 e invoca a rotina de sistema CEE3ABD para finalizar a execução do programa com tratamento de erro apropriado.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
DISPLAY 'ABENDING PROGRAM'                                           
           MOVE 0 TO TIMING                                                     
           MOVE 999 TO ABCODE                                                   
           CALL 'CEE3ABD' USING ABCODE, TIMING.                                 
                                                                                
      *****************************************************************
```

</details>
 



 
 
### 9910-DISPLAY-IO-STATUS
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT02C.cbl:161-178</code></span>
</div>
Parágrafo responsável por diagnosticar e exibir o status de operações de I/O de arquivo. Valida se o status é numérico e trata erros críticos (código '9') convertendo o segundo byte do status em formato binário de dois bytes para melhor legibilidade. Exibe o status formatado em padrão NNNN para facilitar a identificação de problemas em operações de leitura/escrita de arquivos.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
IF  IO-STATUS NOT NUMERIC                                            
           OR  IO-STAT1 = '9'                                                   
               MOVE IO-STAT1 TO IO-STATUS-04(1:1)                               
               MOVE 0        TO TWO-BYTES-BINARY                                
               MOVE IO-STAT2 TO TWO-BYTES-RIGHT                                 
               MOVE TWO-BYTES-BINARY TO IO-STATUS-0403                          
               DISPLAY 'FILE STATUS IS: NNNN' IO-STATUS-04                      
           ELSE                                                                 
               MOVE '0000' TO IO-STATUS-04                                      
               MOVE IO-STATUS TO IO-STATUS-04(3:2)                              
               DISPLAY 'FILE STATUS IS: NNNN' IO-STATUS-04                      
           END-IF                                                               
           EXIT.                                                                
                                                                                
      *
      * Ver: CardDemo_v2.0-25-gdb72e6b-235 Date: 2025-04-29 11:01:27 CDT
      *
```

</details>
 
 
 
 
 
 

 