# CUSTREC
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CUSTREC.cpy:1-26</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o registro de cliente (RECLN 500) utilizado no sistema de gerenciamento de cartões de crédito. Contém informações pessoais completas do cliente, incluindo identificação, dados de endereço, contatos telefônicos, documentos de identificação governamental, dados financeiros (SSN, score de crédito FICO) e referência de conta EFT para transferências eletrônicas. A estrutura suporta até dois números de telefone e um indicador de titular principal do cartão, totalizando 500 bytes de comprimento fixo.


 



## Diagrama
```mermaid
classDiagram
    class CUSTOMER_RECORD {
        +CUST_ID: 9(09)
        +CUST_FIRST_NAME: X(25)
        +CUST_MIDDLE_NAME: X(25)
        +CUST_LAST_NAME: X(25)
        +CUST_ADDR_LINE_1: X(50)
        +CUST_ADDR_LINE_2: X(50)
        +CUST_ADDR_LINE_3: X(50)
        +CUST_ADDR_STATE_CD: X(02)
        +CUST_ADDR_COUNTRY_CD: X(03)
        +CUST_ADDR_ZIP: X(10)
        +CUST_PHONE_NUM_1: X(15)
        +CUST_PHONE_NUM_2: X(15)
        +CUST_SSN: 9(09)
        +CUST_GOVT_ISSUED_ID: X(20)
        +CUST_DOB_YYYYMMDD: X(10)
        +CUST_EFT_ACCOUNT_ID: X(10)
        +CUST_PRI_CARD_HOLDER_IND: X(01)
        +CUST_FICO_CREDIT_SCORE: 9(03)
    }
```


 

 

 