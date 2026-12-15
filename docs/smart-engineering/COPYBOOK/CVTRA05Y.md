# CVTRA05Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVTRA05Y.cpy:1-21</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o layout de um registro de transação de cartão de crédito com 350 bytes. Contém informações essenciais da transação incluindo identificador único, tipo e categoria, detalhes do comerciante (ID, nome, localização), dados do cartão, valor da transação com precisão de centavos, e timestamps de origem e processamento para auditoria e rastreamento de operações no sistema de gerenciamento de cartões.


 



## Diagrama
```mermaid
classDiagram
    class TRAN_RECORD {
        TRAN_ID: X(16)
        TRAN_TYPE_CD: X(02)
        TRAN_CAT_CD: 9(04)
        TRAN_SOURCE: X(10)
        TRAN_DESC: X(100)
        TRAN_AMT: S9(09)V99
        TRAN_MERCHANT_ID: 9(09)
        TRAN_MERCHANT_NAME: X(50)
        TRAN_MERCHANT_CITY: X(50)
        TRAN_MERCHANT_ZIP: X(10)
        TRAN_CARD_NUM: X(16)
        TRAN_ORIG_TS: X(26)
        TRAN_PROC_TS: X(26)
    }
```


 

 

 