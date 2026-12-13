# CVACT03Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVACT03Y.cpy:1-11</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o registro de referência cruzada (xref) de cartões de crédito, com comprimento fixo de 50 bytes. Mapeia a relação entre o número do cartão, identificador do cliente e identificador da conta, permitindo consultas rápidas de associações entre essas entidades no sistema de gerenciamento de cartões.


 



## Diagrama
```mermaid
classDiagram
    class CARD_XREF_RECORD {
        +XREF_CARD_NUM: X(16)
        +XREF_CUST_ID: 9(09)
        +XREF_ACCT_ID: 9(11)
        +FILLER: X(14)
    }
```


 

 

 