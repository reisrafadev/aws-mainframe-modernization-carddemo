# CSSTRPFY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSSTRPFY.cpy:1-85</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook que mapeia as teclas de função (PFKeys) e comandos de controle do terminal CICS para indicadores booleanos em uma área comum. Utiliza a estrutura EIBAID (Execute Interface Block Attention Identifier) para identificar qual tecla foi pressionada pelo usuário e ativa o flag correspondente (ENTER, CLEAR, PA1, PA2, PFK01-PFK12), permitindo que programas CICS determinem qual ação o usuário solicitou através da interface de tela.


 



## Diagrama
```mermaid
classDiagram
    class CSSTRPFY {
        CCARD-AID-ENTER: boolean
        CCARD-AID-CLEAR: boolean
        CCARD-AID-PA1: boolean
        CCARD-AID-PA2: boolean
        CCARD-AID-PFK01: boolean
        CCARD-AID-PFK02: boolean
        CCARD-AID-PFK03: boolean
        CCARD-AID-PFK04: boolean
        CCARD-AID-PFK05: boolean
        CCARD-AID-PFK06: boolean
        CCARD-AID-PFK07: boolean
        CCARD-AID-PFK08: boolean
        CCARD-AID-PFK09: boolean
        CCARD-AID-PFK10: boolean
        CCARD-AID-PFK11: boolean
        CCARD-AID-PFK12: boolean
    }
```


 

 

 