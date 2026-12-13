# CSMSG02Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSMSG02Y.cpy:1-35</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados para armazenamento de informações de abend (encerramento anormal) em rotinas de tratamento de erros. Define campos para código de abend, identificação do módulo culpado, descrição da razão do erro e mensagem formatada de até 72 caracteres para logging e diagnóstico de falhas na aplicação.


 



## Diagrama
```mermaid
classDiagram
    class ABEND_DATA {
        ABEND_CODE: PIC X(4)
        ABEND_CULPRIT: PIC X(8)
        ABEND_REASON: PIC X(50)
        ABEND_MSG: PIC X(72)
    }
```


 

 

 