# CVCRD01Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVCRD01Y.cpy:1-46</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados de trabalho para gerenciamento de interações com telas CICS no sistema de cartão de crédito. Define campos para capturar teclas de função (PFK01-PFK12, ENTER, CLEAR, PA1-PA2) pressionadas pelo usuário, além de armazenar informações de navegação entre programas e mapsets, mensagens de erro e retorno, e dados de identificação de conta, cartão e cliente. Utiliza condition names (88-level) para facilitar a validação de comandos de entrada e simplificar a lógica de controle de fluxo nas aplicações CICS.


 



## Diagrama
```mermaid
classDiagram
    class CCWorkAreas {
        +CCARD-AID: X(5)
        +CCARD-NEXT-PROG: X(8)
        +CCARD-NEXT-MAPSET: X(7)
        +CCARD-NEXT-MAP: X(7)
        +CCARD-ERROR-MSG: X(75)
        +CCARD-RETURN-MSG: X(75)
        +CC-ACCT-ID: X(11)
        +CC-ACCT-ID-N: 9(11)
        +CC-CARD-NUM: X(16)
        +CC-CARD-NUM-N: 9(16)
        +CC-CUST-ID: X(9)
        +CC-CUST-ID-N: 9(9)
    }

    class CCWorkArea {
    }

    CCWorkAreas *-- CCWorkArea
```


 

 

 