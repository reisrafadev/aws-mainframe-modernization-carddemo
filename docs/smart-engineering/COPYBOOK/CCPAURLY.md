# CCPAURLY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CCPAURLY.cpy:1-24</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o formato da resposta de autorização pendente para transações de cartão de crédito. Contém os campos essenciais para comunicação entre sistemas de processamento de autorização, incluindo identificação do cartão, ID da transação, código de autorização, código e motivo da resposta, além do valor aprovado. Utilizada para padronizar a troca de informações sobre o status de autorizações pendentes no fluxo de processamento de cartões.


 



## Diagrama
```mermaid
classDiagram
    class CCPAURLY {
        +PA-RL-CARD-NUM: X(16)
        +PA-RL-TRANSACTION-ID: X(15)
        +PA-RL-AUTH-ID-CODE: X(06)
        +PA-RL-AUTH-RESP-CODE: X(02)
        +PA-RL-AUTH-RESP-REASON: X(04)
        +PA-RL-APPROVED-AMT: +9(10).99
    }
```


 

 

 