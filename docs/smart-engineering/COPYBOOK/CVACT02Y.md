# CVACT02Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVACT02Y.cpy:1-14</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o layout do registro de cartão de crédito com comprimento fixo de 150 bytes. Contém os campos essenciais para identificação e gerenciamento do cartão, incluindo número do cartão, identificador da conta, código CVV, nome em relevo, data de expiração e status de ativação, com espaço reservado para futuras extensões.


 



## Diagrama
```mermaid
classDiagram
    class CARD_RECORD {
        +CARD_NUM: X(16)
        +CARD_ACCT_ID: 9(11)
        +CARD_CVV_CD: 9(03)
        +CARD_EMBOSSED_NAME: X(50)
        +CARD_EXPIRAION_DATE: X(10)
        +CARD_ACTIVE_STATUS: X(01)
        +FILLER: X(59)
    }
```


 

 

 