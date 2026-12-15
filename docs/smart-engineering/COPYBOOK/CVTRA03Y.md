# CVTRA03Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVTRA03Y.cpy:1-10</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o registro de tipo de transação utilizado no sistema de gerenciamento de cartão de crédito, contendo o código do tipo de transação (2 caracteres), sua descrição (50 caracteres) e preenchimento, totalizando 60 bytes de comprimento de registro.


 



## Diagrama
```mermaid
classDiagram
    class TRAN_TYPE_RECORD {
        TRAN_TYPE: X(02)
        TRAN_TYPE_DESC: X(50)
        FILLER: X(08)
    }
```


 

 

 