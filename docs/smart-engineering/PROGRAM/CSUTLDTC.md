# CSUTLDTC
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSUTLDTC.cbl:1-157</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa utilitário que valida e converte datas para o formato Lillian através da API CEEDAYS do COBOL. Recebe uma data em formato string e sua máscara de formatação como parâmetros, invocando a rotina CEEDAYS para processar a conversão e retornando um código de feedback que indica o resultado da operação (data válida, erro de formatação, dados insuficientes, etc.). O resultado da validação é formatado em uma mensagem estruturada contendo o código de severidade, número da mensagem e descrição do status da data processada.


 



## Diagrama
```mermaid
sequenceDiagram
    participant Caller as "Caller Program"
    participant CSUTLDTC as "CSUTLDTC"
    participant CEEDAYS as "CEEDAYS API"
    
    Caller->>CSUTLDTC: Call with LS-DATE, LS-DATE-FORMAT, LS-RESULT
    activate CSUTLDTC
    
    CSUTLDTC->>CSUTLDTC: Initialize WS-MESSAGE
    CSUTLDTC->>CSUTLDTC: Move LS-DATE to WS-DATE-TO-TEST
    CSUTLDTC->>CSUTLDTC: Move LS-DATE-FORMAT to WS-DATE-FORMAT
    CSUTLDTC->>CSUTLDTC: Initialize OUTPUT-LILLIAN to 0
    
    CSUTLDTC->>CEEDAYS: Call CEEDAYS with date, format, output, feedback
    activate CEEDAYS
    CEEDAYS-->>CSUTLDTC: Return with FEEDBACK-CODE
    deactivate CEEDAYS
    
    CSUTLDTC->>CSUTLDTC: Extract SEVERITY and MSG-NO from FEEDBACK-CODE
    CSUTLDTC->>CSUTLDTC: Evaluate FEEDBACK-CODE and set WS-RESULT
    CSUTLDTC->>CSUTLDTC: Move WS-MESSAGE to LS-RESULT
    CSUTLDTC->>CSUTLDTC: Set RETURN-CODE from WS-SEVERITY-N
    
    CSUTLDTC-->>Caller: Return with LS-RESULT and RETURN-CODE
    deactivate CSUTLDTC
```


 



## Divisão





 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CSUTLDTC.cbl:21-79</code></span>
</div>
A seção de armazenamento de trabalho que define as estruturas de dados utilizadas para interagir com a API CEEDAYS de processamento de datas. Contém variáveis para armazenar a data a ser testada, o formato de máscara de data, e o resultado em formato Lillian (data interna do sistema). Inclui também estruturas de feedback e tratamento de erros da API, permitindo capturar e processar diversos códigos de condição como datas inválidas, meses fora do intervalo e dados não numéricos, além de uma estrutura de mensagem formatada para exibição de resultados de teste.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
WORKING-STORAGE SECTION.                                                 
                                                                                
      ****  Date passed to CEEDAYS API                                          
         01 WS-DATE-TO-TEST.                                                    
              02  Vstring-length      PIC S9(4) BINARY.                         
              02  Vstring-text.                                                 
                  03  Vstring-char    PIC X                                     
                              OCCURS 0 TO 256 TIMES                             
                              DEPENDING ON Vstring-length                       
                                 of WS-DATE-TO-TEST.                            
      ****  DATE FORMAT PASSED TO CEEDAYS API                                   
         01 WS-DATE-FORMAT.                                                     
              02  Vstring-length      PIC S9(4) BINARY.                         
              02  Vstring-text.                                                 
                  03  Vstring-char    PIC X                                     
                              OCCURS 0 TO 256 TIMES                             
                              DEPENDING ON Vstring-length                       
                                 of WS-DATE-FORMAT.                             
      ****  OUTPUT from CEEDAYS - LILLIAN DATE FORMAT                           
         01 OUTPUT-LILLIAN    PIC S9(9) USAGE IS BINARY.                        
         01 WS-MESSAGE.                                                         
              02 WS-SEVERITY  PIC X(04).                                        
              02 WS-SEVERITY-N REDEFINES WS-SEVERITY PIC 9(4).                  
              02 FILLER       PIC X(11) VALUE 'Mesg Code:'.                     
              02 WS-MSG-NO    PIC X(04).                                        
              02 WS-MSG-NO-N  REDEFINES WS-MSG-NO PIC 9(4).                     
              02 FILLER       PIC X(01) VALUE SPACE.                            
              02 WS-RESULT    PIC X(15).                                        
              02 FILLER       PIC X(01) VALUE SPACE.                            
              02 FILLER       PIC X(09) VALUE 'TstDate:'.                       
              02 WS-DATE      PIC X(10) VALUE SPACES.                           
              02 FILLER       PIC X(01) VALUE SPACE.                            
              02 FILLER       PIC X(10) VALUE 'Mask used:'.                     
              02 WS-DATE-FMT  PIC X(10).                                        
              02 FILLER       PIC X(01) VALUE SPACE.                            
              02 FILLER       PIC X(03) VALUE SPACES.                           
                                                                                
      * CEEDAYS API FEEDBACK CODE                                               
          01 FEEDBACK-CODE.                                                     
           02  FEEDBACK-TOKEN-VALUE. 
             88  FC-INVALID-DATE       VALUE X'0000000000000000'.
             88  FC-INSUFFICIENT-DATA  VALUE X'000309CB59C3C5C5'.
             88  FC-BAD-DATE-VALUE     VALUE X'000309CC59C3C5C5'.
             88  FC-INVALID-ERA        VALUE X'000309CD59C3C5C5'.
             88  FC-UNSUPP-RANGE       VALUE X'000309D159C3C5C5'.
             88  FC-INVALID-MONTH      VALUE X'000309D559C3C5C5'.
             88  FC-BAD-PIC-STRING     VALUE X'000309D659C3C5C5'.
             88  FC-NON-NUMERIC-DATA   VALUE X'000309D859C3C5C5'.
             88  FC-YEAR-IN-ERA-ZERO   VALUE X'000309D959C3C5C5'.
               03  CASE-1-CONDITION-ID.                                         
                   04  SEVERITY        PIC S9(4) BINARY.                        
                   04  MSG-NO          PIC S9(4) BINARY.                        
               03  CASE-2-CONDITION-ID                                          
                         REDEFINES CASE-1-CONDITION-ID.                         
                   04  CLASS-CODE      PIC S9(4) BINARY.                        
                   04  CAUSE-CODE      PIC S9(4) BINARY.                        
               03  CASE-SEV-CTL    PIC X.                                       
               03  FACILITY-ID     PIC XXX.                                     
           02  I-S-INFO        PIC S9(9) BINARY.
```

</details>
 
 



 
### LINKAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CSUTLDTC.cbl:79-85</code></span>
</div>
A seção de ligação que define as estruturas de dados compartilhadas entre programas COBOL. Contém variáveis para manipulação de datas (LS-DATE e LS-DATE-FORMAT) e um campo de resultado (LS-RESULT) utilizado para retornar informações formatadas entre chamadas de programas no sistema de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
                                
                                                                                
                                                                                
       LINKAGE SECTION.                                                         
          01 LS-DATE         PIC X(10).                                         
          01 LS-DATE-FORMAT  PIC X(10).                                         
          01 LS-RESULT       PIC X(80).
```

</details>
 
 
 
 





 

## PROCEDURE
 



 
 
### A000-MAIN
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CSUTLDTC.cbl:104-152</code></span>
</div>
Parágrafo responsável pela validação de datas utilizando a rotina CEEDAYS da biblioteca de runtime do COBOL. O código prepara a data e seu formato para processamento, realiza a chamada à função de conversão de data para o formato Lillian (dias desde 01/01/0001), e avalia o código de feedback retornado para determinar o status da validação, mapeando possíveis erros como data inválida, mês inválido, dados não numéricos e outros cenários de falha na conversão.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
MOVE LENGTH OF LS-DATE                                               
                        TO VSTRING-LENGTH  OF WS-DATE-TO-TEST                   
           MOVE LS-DATE TO VSTRING-TEXT    OF WS-DATE-TO-TEST
                           WS-DATE                  
           MOVE LENGTH OF LS-DATE-FORMAT                                        
                         TO VSTRING-LENGTH OF WS-DATE-FORMAT                    
           MOVE LS-DATE-FORMAT                                                  
                         TO VSTRING-TEXT   OF WS-DATE-FORMAT   
                            WS-DATE-FMT  
           MOVE 0        TO OUTPUT-LILLIAN                              
                                                                        
           CALL "CEEDAYS" USING                                                 
                  WS-DATE-TO-TEST,                                              
                  WS-DATE-FORMAT,                                               
                  OUTPUT-LILLIAN,                                               
                  FEEDBACK-CODE                                                 
                                                                                
           MOVE WS-DATE-TO-TEST            TO WS-DATE                           
           MOVE SEVERITY OF FEEDBACK-CODE  TO WS-SEVERITY-N                     
           MOVE MSG-NO OF FEEDBACK-CODE    TO WS-MSG-NO-N                       
                                                                 
      *    WS-RESULT IS 15 CHARACTERS                                           
      *                123456789012345'                                         
           EVALUATE TRUE                                                        
              WHEN FC-INVALID-DATE                                   
                 MOVE 'Date is valid'      TO WS-RESULT              
              WHEN FC-INSUFFICIENT-DATA                              
                 MOVE 'Insufficient'       TO WS-RESULT              
              WHEN FC-BAD-DATE-VALUE                                 
                 MOVE 'Datevalue error'    TO WS-RESULT              
              WHEN FC-INVALID-ERA                                    
                 MOVE 'Invalid Era    '    TO WS-RESULT              
              WHEN FC-UNSUPP-RANGE                                   
                 MOVE 'Unsupp. Range  '    TO WS-RESULT              
              WHEN FC-INVALID-MONTH                                  
                 MOVE 'Invalid month  '    TO WS-RESULT              
              WHEN FC-BAD-PIC-STRING                                 
                 MOVE 'Bad Pic String '    TO WS-RESULT              
              WHEN FC-NON-NUMERIC-DATA                               
                 MOVE 'Nonnumeric data'    TO WS-RESULT              
              WHEN FC-YEAR-IN-ERA-ZERO                               
                 MOVE 'YearInEra is 0 '    TO WS-RESULT              
              WHEN OTHER                                             
                 MOVE 'Date is invalid'    TO WS-RESULT 
           END-EVALUATE                                                         
                                                                                
           .
```

</details>
 



 
 
### A000-MAIN-EXIT
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>CSUTLDTC.cbl:153-158</code></span>
</div>
Parágrafo de encerramento do programa que finaliza a execução da divisão PROCEDURE, marcando o ponto de saída principal da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
EXIT                                                                 
           .                                                                    
      *
      * Ver: CardDemo_v1.0-15-g27d6c6f-68 Date: 2022-07-19 23:12:35 CDT
      *
```

</details>
 
 
 
 
 
 

 