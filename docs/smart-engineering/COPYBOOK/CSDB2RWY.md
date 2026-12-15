# CSDB2RWY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSDB2RWY.cpy:1-46</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook que define as estruturas de dados compartilhadas para operações com Db2 no sistema CardDemo. Contém variáveis de controle para tratamento de códigos SQL, flags de processamento e construção de mensagens de erro formatadas através do utilitário DSNTIAC, facilitando o diagnóstico e logging de falhas em transações de banco de dados.


 



## Diagrama
```mermaid
classDiagram
    class CSDB2RWY {
        WS-DB2-COMMON-VARS
        WS-DISP-SQLCODE: PIC ----9
        WS-DUMMY-DB2-INT: PIC S9(4) COMP-3
        WS-DB2-PROCESSING-FLAG: PIC X(1)
        WS-DB2-OK: VALUE '0'
        WS-DB2-ERROR: VALUE '1'
        WS-DB2-CURRENT-ACTION: PIC X(72)
        WS-DSNTIAC-FORMATTED
        WS-DSNTIAC-MESG-LEN: PIC S9(4) COMP
        WS-DSNTIAC-FMTD-TEXT
        WS-DSNTIAC-FMTD-TEXT-LINE: PIC X(72) OCCURS 10
        WS-DSNTIAC-LRECL: PIC S9(4) COMP
        WS-DSNTIAC-ERROR
        WS-DSNTIAC-ERR-MSG: PIC X(10)
        WS-DSNTIAC-ERR-CD-X: PIC X(02)
        WS-DSNTIAC-ERR-CD: PIC 9(02)
    }
```


 

 

 