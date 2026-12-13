# COCOM01Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COCOM01Y.cpy:1-47</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Área de comunicação compartilhada entre os programas da aplicação CardDemo, utilizada para transferência de contexto e dados entre transações. Contém informações gerais de controle (ID de transação, programa, usuário e tipo de contexto), dados do cliente (identificação e nome completo), informações da conta e cartão, além de referências ao último MAP processado para manutenção do estado da navegação na aplicação.


 



## Diagrama
```mermaid
classDiagram
    class CARDDEMO_COMMAREA {
        +CDEMO_FROM_TRANID: X(04)
        +CDEMO_FROM_PROGRAM: X(08)
        +CDEMO_TO_TRANID: X(04)
        +CDEMO_TO_PROGRAM: X(08)
        +CDEMO_USER_ID: X(08)
        +CDEMO_USER_TYPE: X(01)
        +CDEMO_PGM_CONTEXT: 9(01)
        +CDEMO_CUST_ID: 9(09)
        +CDEMO_CUST_FNAME: X(25)
        +CDEMO_CUST_MNAME: X(25)
        +CDEMO_CUST_LNAME: X(25)
        +CDEMO_ACCT_ID: 9(11)
        +CDEMO_ACCT_STATUS: X(01)
        +CDEMO_CARD_NUM: 9(16)
        +CDEMO_LAST_MAP: X(7)
        +CDEMO_LAST_MAPSET: X(7)
    }
```


 

 

 