# CVACT01Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVACT01Y.cpy:1-20</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o layout do registro de conta de crédito com comprimento fixo de 300 bytes. Contém informações essenciais da conta, incluindo identificação, status ativo, saldos (atual e limites de crédito), datas importantes (abertura, expiração e reemissão), movimentações do ciclo atual (créditos e débitos), dados de endereço e grupo de conta. Utilizada para leitura e escrita de registros de conta nos arquivos de dados do sistema de gerenciamento de cartão de crédito.


 



## Diagrama
```mermaid
classDiagram
    class ACCOUNT_RECORD {
        +ACCT_ID: PIC 9(11)
        +ACCT_ACTIVE_STATUS: PIC X(01)
        +ACCT_CURR_BAL: PIC S9(10)V99
        +ACCT_CREDIT_LIMIT: PIC S9(10)V99
        +ACCT_CASH_CREDIT_LIMIT: PIC S9(10)V99
        +ACCT_OPEN_DATE: PIC X(10)
        +ACCT_EXPIRAION_DATE: PIC X(10)
        +ACCT_REISSUE_DATE: PIC X(10)
        +ACCT_CURR_CYC_CREDIT: PIC S9(10)V99
        +ACCT_CURR_CYC_DEBIT: PIC S9(10)V99
        +ACCT_ADDR_ZIP: PIC X(10)
        +ACCT_GROUP_ID: PIC X(10)
    }
```


 

 

 