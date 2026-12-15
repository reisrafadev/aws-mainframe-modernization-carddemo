# IMSFUNCS
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>IMSFUNCS.cpy:1-27</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook que define os códigos de função IMS (Information Management System) utilizados para operações de banco de dados, incluindo recuperação de registros (GU, GHU, GN, GHN, GNP, GHNP), inserção (ISRT), exclusão (DLET) e substituição (REPL) de dados. Fornece constantes padronizadas para comunicação com o sistema IMS em programas COBOL da aplicação de gerenciamento de cartão de crédito.


 



## Diagrama
```mermaid
classDiagram
    class IMSFUNCS {
        +FUNC_GU: String
        +FUNC_GHU: String
        +FUNC_GN: String
        +FUNC_GHN: String
        +FUNC_GNP: String
        +FUNC_GHNP: String
        +FUNC_REPL: String
        +FUNC_ISRT: String
        +FUNC_DLET: String
        +PARMCOUNT: Integer
    }
```


 

 

 