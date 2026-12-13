# CSLKPCDY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSLKPCDY.cpy:1-1318</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Repositório de códigos de validação para dados geográficos e de telecomunicações da América do Norte. Define estruturas de dados para validação de códigos de área telefônica (NPA - Numbering Plan Administrator), códigos de estado dos EUA e combinações de estado com primeiros dois dígitos de CEP. Utiliza condition names (88-level) para facilitar validações semânticas de códigos de área telefônica contra a lista oficial mantida pela NANPA (North America Numbering Plan Administrator).


 



## Diagrama
```mermaid
classDiagram
class CSLKPCDY {
    WS-US-PHONE-AREA-CODE-TO-EDIT: PIC XXX
    VALID-PHONE-AREA-CODE: condition name
}
```


 

 

 