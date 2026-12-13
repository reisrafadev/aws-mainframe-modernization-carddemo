# TRNTYCAT.ddl
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>SQL</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>TRNTYCAT.ddl:1-7</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>SQL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Tabela que armazena a categorização de tipos de transações de cartão de crédito, estabelecendo a relação entre códigos de tipo de transação e suas categorias associadas. Cada registro vincula um tipo de transação a uma categoria específica com dados descritivos, mantendo integridade referencial com a tabela TRANSACTION_TYPE através de restrição de exclusão.


 



## Diagrama
```mermaid
sequenceDiagram
    participant Client as "Client"
    participant DB as "Database"
    
    Client->>DB: CREATE TABLE TRANSACTION_TYPE_CATEGORY
    DB->>DB: Define columns TRC_TYPE_CODE, TRC_TYPE_CATEGORY, TRC_CAT_DATA
    DB->>DB: Set PRIMARY KEY on TRC_TYPE_CODE, TRC_TYPE_CATEGORY
    DB->>DB: Set FOREIGN KEY TRC_TYPE_CODE references TRANSACTION_TYPE
    DB-->>Client: Table created successfully
```


 

 

 