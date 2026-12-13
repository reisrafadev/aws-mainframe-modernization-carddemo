# CCPAURQY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CCPAURQY.cpy:1-36</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o layout de uma solicitação de autorização pendente no sistema de gerenciamento de cartões de crédito. Contém informações essenciais da transação, incluindo data e hora da autorização, dados do cartão (número e data de validade), tipo e fonte da mensagem, detalhes da transação (valor, código de processamento, tipo de autorização) e informações do estabelecimento comercial (ID, nome, localização). Utilizada para armazenar e processar requisições de autorização que aguardam confirmação no fluxo de processamento de transações.


 



## Diagrama
```mermaid
classDiagram
    class CCPAURQY {
        PA-RQ-AUTH-DATE: X(06)
        PA-RQ-AUTH-TIME: X(06)
        PA-RQ-CARD-NUM: X(16)
        PA-RQ-AUTH-TYPE: X(04)
        PA-RQ-CARD-EXPIRY-DATE: X(04)
        PA-RQ-MESSAGE-TYPE: X(06)
        PA-RQ-MESSAGE-SOURCE: X(06)
        PA-RQ-PROCESSING-CODE: 9(06)
        PA-RQ-TRANSACTION-AMT: +9(10).99
        PA-RQ-MERCHANT-CATAGORY-CODE: X(04)
        PA-RQ-ACQR-COUNTRY-CODE: X(03)
        PA-RQ-POS-ENTRY-MODE: 9(02)
        PA-RQ-MERCHANT-ID: X(15)
        PA-RQ-MERCHANT-NAME: X(22)
        PA-RQ-MERCHANT-CITY: X(13)
        PA-RQ-MERCHANT-STATE: X(02)
        PA-RQ-MERCHANT-ZIP: X(09)
        PA-RQ-TRANSACTION-ID: X(15)
    }
```


 

 

 