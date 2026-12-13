# CVTRA06Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVTRA06Y.cpy:1-21</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o layout do registro de transação diária (DALYTRAN) com comprimento fixo de 350 bytes. Contém informações completas sobre transações de cartão de crédito, incluindo identificação da transação, tipo e categoria, dados do comerciante (ID, nome, localização), valor da transação, número do cartão e timestamps de origem e processamento. Utilizada para armazenamento e processamento de registros de transações no sistema de gerenciamento de cartões de crédito.


 



## Diagrama
```mermaid
classDiagram
    class DALYTRAN_RECORD {
        +DALYTRAN_ID: X(16)
        +DALYTRAN_TYPE_CD: X(02)
        +DALYTRAN_CAT_CD: 9(04)
        +DALYTRAN_SOURCE: X(10)
        +DALYTRAN_DESC: X(100)
        +DALYTRAN_AMT: S9(09)V99
        +DALYTRAN_MERCHANT_ID: 9(09)
        +DALYTRAN_MERCHANT_NAME: X(50)
        +DALYTRAN_MERCHANT_CITY: X(50)
        +DALYTRAN_MERCHANT_ZIP: X(10)
        +DALYTRAN_CARD_NUM: X(16)
        +DALYTRAN_ORIG_TS: X(26)
        +DALYTRAN_PROC_TS: X(26)
    }
```


 

 

 