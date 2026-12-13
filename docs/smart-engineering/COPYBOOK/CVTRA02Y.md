# CVTRA02Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVTRA02Y.cpy:1-13</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o registro de grupo de divulgação (disclosure group) com comprimento fixo de 50 bytes. Contém a chave composta por identificador de grupo de conta, código de tipo de transação e código de categoria de transação, além da taxa de juros associada ao grupo. Utilizada para armazenar e processar informações de divulgação de taxas e categorias de transações no sistema de gerenciamento de cartões de crédito.


 



## Diagrama
```mermaid
classDiagram
    class DIS_GROUP_RECORD {
        DIS_GROUP_KEY : DIS_GROUP_KEY
        DIS_INT_RATE : S9(04)V99
        FILLER : X(28)
    }
    
    class DIS_GROUP_KEY {
        DIS_ACCT_GROUP_ID : X(10)
        DIS_TRAN_TYPE_CD : X(02)
        DIS_TRAN_CAT_CD : 9(04)
    }
    
    DIS_GROUP_RECORD *-- DIS_GROUP_KEY
```


 

 

 