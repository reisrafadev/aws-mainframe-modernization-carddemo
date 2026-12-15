# CVCUS01Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVCUS01Y.cpy:1-26</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o layout do registro de cliente (RECLN 500) utilizado no sistema de gerenciamento de cartões de crédito. Contém informações pessoais, endereço, contatos, identificação governamental e dados de crédito do cliente, incluindo ID único, nome completo, endereço em múltiplas linhas, números de telefone, SSN, score de crédito FICO e indicador de titular principal do cartão.


 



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
        +CUST_DOB_YYYY_MM_DD: X(10)
        +CUST_EFT_ACCOUNT_ID: X(10)
        +CUST_PRI_CARD_HOLDER_IND: X(01)
        +CUST_FICO_CREDIT_SCORE: 9(03)
    }
```


 

 

 