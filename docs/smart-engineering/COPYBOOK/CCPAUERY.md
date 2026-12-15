# CCPAUERY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CCPAUERY.cpy:1-40</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o formato de registros de log de erros para autorizações pendentes no sistema de gerenciamento de cartões de crédito. Contém campos para capturar informações detalhadas sobre eventos de erro, incluindo timestamp, identificação da aplicação e programa, nível de severidade (Log, Info, Warning, Critical), subsistema afetado (CICS, IMS, DB2, MQ, File), códigos de erro e mensagem descritiva. Utilizada para rastreamento e auditoria de falhas durante o processamento de transações de autorização.


 



## Diagrama
```mermaid
classDiagram
    class ERROR_LOG_RECORD {
        +ERR_DATE: X(06)
        +ERR_TIME: X(06)
        +ERR_APPLICATION: X(08)
        +ERR_PROGRAM: X(08)
        +ERR_LOCATION: X(04)
        +ERR_LEVEL: X(01)
        +ERR_SUBSYSTEM: X(01)
        +ERR_CODE_1: X(09)
        +ERR_CODE_2: X(09)
        +ERR_MESSAGE: X(50)
        +ERR_EVENT_KEY: X(20)
    }
```


 

 

 