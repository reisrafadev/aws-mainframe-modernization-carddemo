# CVTRA04Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVTRA04Y.cpy:1-12</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o registro de categoria de transação com tamanho fixo de 60 bytes. Contém a chave composta por tipo de transação (2 caracteres) e código de categoria (4 dígitos numéricos), além da descrição da categoria de transação (50 caracteres) e preenchimento para alinhamento de memória. Utilizado para mapear e processar informações de categorização de transações no sistema de gerenciamento de cartão de crédito.


 



## Diagrama
```mermaid
classDiagram
    class TRAN_CAT_RECORD {
        TRAN_TYPE_CD: X(02)
        TRAN_CAT_CD: 9(04)
        TRAN_CAT_TYPE_DESC: X(50)
        FILLER: X(04)
    }
    
    class TRAN_CAT_KEY {
        TRAN_TYPE_CD: X(02)
        TRAN_CAT_CD: 9(04)
    }
    
    TRAN_CAT_RECORD *-- TRAN_CAT_KEY
```


 

 

 