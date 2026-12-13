# UNUSED1Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>UNUSED1Y.cpy:1-10</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados legada utilizada para armazenar informações de usuário (ID, nome completo e senha), mantida no projeto para compatibilidade com versões anteriores do CardDemo. Esta copybook não é mais utilizada no fluxo principal de processamento, sendo preservada apenas para referência histórica e possíveis necessidades de manutenção de dados legados.


 



## Diagrama
```mermaid
classDiagram
    class UNUSED_DATA {
        UNUSED_ID: PIC X(08)
        UNUSED_FNAME: PIC X(20)
        UNUSED_LNAME: PIC X(20)
        UNUSED_PWD: PIC X(08)
        UNUSED_TYPE: PIC X(01)
        UNUSED_FILLER: PIC X(23)
    }
```


 

 

 