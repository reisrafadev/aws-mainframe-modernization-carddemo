# CSSETATY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSSETATY.cpy:1-30</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este copybook define a lógica de validação e formatação de campos de entrada em telas CICS, especificamente para destacar campos em erro ou em branco com a cor vermelha (DFHRED) e marcar campos em branco com um asterisco (*). É utilizado para padronizar o tratamento de erros de validação na interface do usuário do sistema de gerenciamento de cartões de crédito, garantindo feedback visual consistente ao usuário quando dados inválidos ou ausentes são detectados durante a reentrada de informações.


 



## Diagrama
```mermaid
classDiagram
    class CSSETATY {
        FLG-TESTVAR1-NOT-OK
        FLG-TESTVAR1-BLANK
        CDEMO-PGM-REENTER
        SCRNVAR2
        MAPNAME3
    }
```


 

 

 