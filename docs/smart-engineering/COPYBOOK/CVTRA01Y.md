# CVTRA01Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVTRA01Y.cpy:1-13</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o registro de saldo por categoria de transação, contendo a chave composta por identificador de conta, código de tipo e código de categoria, além do saldo em formato numérico com duas casas decimais. Utilizada para armazenar e processar informações de saldos categorizados em operações de cartão de crédito.


 



## Diagrama
```mermaid
classDiagram
    class TRAN_CAT_BAL_RECORD {
        TRANCAT_ACCT_ID: PIC 9(11)
        TRANCAT_TYPE_CD: PIC X(02)
        TRANCAT_CD: PIC 9(04)
        TRAN_CAT_BAL: PIC S9(09)V99
    }
```


 

 

 