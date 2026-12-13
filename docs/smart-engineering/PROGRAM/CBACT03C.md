# CBACT03C
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBACT03C.cbl:1-178</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
  <span class="badge"><strong>Author</strong>: <code>AWS</code></span>
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que lê e exibe sequencialmente registros de um arquivo VSAM indexado (KSDS) contendo dados de referência cruzada de cartões de crédito. O programa abre o arquivo de cross-reference, processa cada registro até o final do arquivo, exibindo os dados de cada transação, e encerra com tratamento de erros de I/O que resulta em abend do programa em caso de falha na abertura, leitura ou fechamento do arquivo.


 





## Referências
<div class="badges">

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>
 
</div>
 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT03C.cbl:26-33</code></span>
</div>
Seção que define a configuração de entrada e saída do programa, especificando o arquivo indexado XREFFILE como recurso de dados. Estabelece o acesso sequencial ao arquivo de referência cruzada de cartões de crédito, utilizando o número do cartão como chave primária e capturando o status da operação para tratamento de erros.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.                                                    
       FILE-CONTROL.                                                            
           SELECT XREFFILE-FILE ASSIGN TO   XREFFILE                            
                  ORGANIZATION IS INDEXED                                       
                  ACCESS MODE  IS SEQUENTIAL                                    
                  RECORD KEY   IS FD-XREF-CARD-NUM                              
                  FILE STATUS  IS XREFFILE-STATUS.                              
      *
```

</details>
 
 
 
 





 

## DATA
 



 
### FILE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT03C.cbl:35-39</code></span>
</div>
Seção de definição de arquivo que declara a estrutura do arquivo XREFFILE-FILE, utilizado para armazenar dados de referência cruzada de cartões de crédito. O arquivo contém registros com o número do cartão (16 caracteres) e dados associados (34 caracteres), servindo como tabela de consulta para operações de validação e correspondência de cartões no sistema de gerenciamento de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
FILE SECTION.                                                            
       FD  XREFFILE-FILE.                                                       
       01  FD-XREFFILE-REC.                                                     
           05 FD-XREF-CARD-NUM                  PIC X(16).                      
           05 FD-XREF-DATA                      PIC X(34).
```

</details>
 
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT03C.cbl:39-68</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados utilizadas pelo programa para gerenciar operações de entrada/saída e controle de fluxo. Inclui variáveis para rastreamento de status de arquivo (XREFFILE-STATUS e IO-STATUS), manipulação de dados binários com redefinição de campos (TWO-BYTES-BINARY e seu equivalente alfanumérico), códigos de resultado de aplicação com condition names para tratamento de EOF e sucesso, além de variáveis de controle como flags de fim de arquivo, códigos de abortamento e medição de tempo. Incorpora também definições externas através do COPY CVACT03Y para reutilização de estruturas comuns.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
                      
                                                                                
       WORKING-STORAGE SECTION.                                                 
                                                                                
      *****************************************************************         
       COPY CVACT03Y.                                                           
       01  XREFFILE-STATUS.                                                     
           05  XREFFILE-STAT1      PIC X.                                       
           05  XREFFILE-STAT2      PIC X.                                       
                                                                                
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
 



 
 
### 1000-XREFFILE-GET-NEXT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT03C.cbl:92-117</code></span>
</div>
Realiza a leitura sequencial do arquivo XREFFILE, processando o registro de referência cruzada de cartões. Valida o status da operação de leitura, retornando código de sucesso (0) quando o registro é lido com êxito, código de fim de arquivo (16) quando não há mais registros, ou código de erro (12) para falhas de leitura. Em caso de erro, exibe a mensagem de status I/O e encerra o programa; ao atingir o fim do arquivo, define o indicador END-OF-FILE para sinalizar a conclusão do processamento.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
READ XREFFILE-FILE INTO CARD-XREF-RECORD.                            
           IF  XREFFILE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
               DISPLAY CARD-XREF-RECORD                                         
           ELSE                                                                 
               IF  XREFFILE-STATUS = '10'                                       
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
                   DISPLAY 'ERROR READING XREFFILE'                             
                   MOVE XREFFILE-STATUS TO IO-STATUS                            
                   PERFORM 9910-DISPLAY-IO-STATUS                               
                   PERFORM 9999-ABEND-PROGRAM                                   
               END-IF                                                           
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 0000-XREFFILE-OPEN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT03C.cbl:118-135</code></span>
</div>
Abre o arquivo XREFFILE em modo de leitura e valida o status da operação. Define o código de resultado da aplicação como 0 em caso de sucesso ou 12 em caso de falha, exibindo mensagens de erro e encerrando o programa se a abertura não for bem-sucedida.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE 8 TO APPL-RESULT.                                               
           OPEN INPUT XREFFILE-FILE                                             
           IF  XREFFILE-STATUS = '00'                                           
               MOVE 0 TO APPL-RESULT                                            
           ELSE                                                                 
               MOVE 12 TO APPL-RESULT                                           
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR OPENING XREFFILE'                                 
               MOVE XREFFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.                                                                
      *---------------------------------------------------------------*
```

</details>
 



 
 
### 9000-XREFFILE-CLOSE
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT03C.cbl:136-153</code></span>
</div>
Encerra o arquivo XREFFILE e valida o status de fechamento. Se o fechamento for bem-sucedido (status '00'), define o resultado da aplicação como sucesso; caso contrário, registra um erro e executa procedimentos de tratamento de exceção, incluindo exibição do status de I/O e encerramento do programa.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
ADD 8 TO ZERO GIVING APPL-RESULT.                                    
           CLOSE XREFFILE-FILE                                                  
           IF  XREFFILE-STATUS = '00'                                           
               SUBTRACT APPL-RESULT FROM APPL-RESULT                            
           ELSE                                                                 
               ADD 12 TO ZERO GIVING APPL-RESULT                                
           END-IF                                                               
           IF  APPL-AOK                                                         
               CONTINUE                                                         
           ELSE                                                                 
               DISPLAY 'ERROR CLOSING XREFFILE'                                 
               MOVE XREFFILE-STATUS TO IO-STATUS                                
               PERFORM 9910-DISPLAY-IO-STATUS                                   
               PERFORM 9999-ABEND-PROGRAM                                       
           END-IF                                                               
           EXIT.
```

</details>
 



 
 
### 9999-ABEND-PROGRAM
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CBACT03C.cbl:154-160</code></span>
</div>
Parágrafo responsável por encerrar o programa de forma controlada através de uma chamada ao runtime COBOL (CEE3ABD). Realiza o encerramento anormal (ABEND) do programa com código de erro 999, permitindo que o sistema de monitoramento e tratamento de erros capture e registre a falha de forma apropriada para fins de diagnóstico e auditoria.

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
  <span class="badge"><strong>Fonte</strong>: <code>CBACT03C.cbl:161-178</code></span>
</div>
Parágrafo responsável por diagnosticar e exibir o status de operações de I/O de arquivo. Valida se o status é numérico e trata erros críticos (código '9') convertendo o segundo byte do status em um valor binário de dois bytes para apresentação formatada. Exibe o status final em formato padronizado (NNNN) para fins de auditoria e depuração de operações de arquivo.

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
 
 
 
 
 
 

 