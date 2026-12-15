# COSTM01
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COSTM01.CPY:1-38</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o layout de registros de transações alteradas para fins de relatório no sistema de gerenciamento de cartão de crédito. Contém informações essenciais da transação, incluindo identificação do cartão e transação, tipo e categoria da operação, dados do comerciante, valor da transação e timestamps de origem e processamento, permitindo análise e auditoria de movimentações financeiras.


 



## Diagrama
```mermaid
classDiagram
    class TRNX_RECORD {
        +TRNX_CARD_NUM: X(16)
        +TRNX_ID: X(16)
        +TRNX_TYPE_CD: X(02)
        +TRNX_CAT_CD: 9(04)
        +TRNX_SOURCE: X(10)
        +TRNX_DESC: X(100)
        +TRNX_AMT: S9(09)V99
        +TRNX_MERCHANT_ID: 9(09)
        +TRNX_MERCHANT_NAME: X(50)
        +TRNX_MERCHANT_CITY: X(50)
        +TRNX_MERCHANT_ZIP: X(10)
        +TRNX_ORIG_TS: X(26)
        +TRNX_PROC_TS: X(26)
    }
    
    class TRNX_KEY {
        +TRNX_CARD_NUM: X(16)
        +TRNX_ID: X(16)
    }
    
    class TRNX_REST {
        +TRNX_TYPE_CD: X(02)
        +TRNX_CAT_CD: 9(04)
        +TRNX_SOURCE: X(10)
        +TRNX_DESC: X(100)
        +TRNX_AMT: S9(09)V99
        +TRNX_MERCHANT_ID: 9(09)
        +TRNX_MERCHANT_NAME: X(50)
        +TRNX_MERCHANT_CITY: X(50)
        +TRNX_MERCHANT_ZIP: X(10)
        +TRNX_ORIG_TS: X(26)
        +TRNX_PROC_TS: X(26)
    }
    
    TRNX_RECORD *-- TRNX_KEY
    TRNX_RECORD *-- TRNX_REST
```


 

 

 