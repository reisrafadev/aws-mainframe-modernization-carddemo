# CSUTLDWY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSUTLDWY.cpy:1-89</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook de Working Storage para manipulação e validação de datas em formato CCYYMMDD. Define estruturas de dados para armazenar datas editadas com componentes individuais (século, ano, mês, dia) em formatos alfanuméricos e numéricos, além de campos para data atual e flags de validação. Inclui level-88 conditions para validar intervalos de meses, dias específicos e fevereiro, bem como estrutura para armazenar resultados de validação com código de mensagem e formato utilizado.


 



## Diagrama
```mermaid
classDiagram
    class CSUTLDWY {
        WS-EDIT-DATE-CCYYMMDD: String
        WS-EDIT-DATE-CCYY: String
        WS-EDIT-DATE-CC: String
        WS-EDIT-DATE-CC-N: Numeric
        WS-EDIT-DATE-YY: String
        WS-EDIT-DATE-YY-N: Numeric
        WS-EDIT-DATE-CCYY-N: Numeric
        WS-EDIT-DATE-MM: String
        WS-EDIT-DATE-MM-N: Numeric
        WS-EDIT-DATE-DD: String
        WS-EDIT-DATE-DD-N: Numeric
        WS-EDIT-DATE-CCYYMMDD-N: Numeric
        WS-EDIT-DATE-BINARY: SignedNumeric
        WS-CURRENT-DATE: String
        WS-CURRENT-DATE-YYYYMMDD: String
        WS-CURRENT-DATE-YYYYMMDD-N: Numeric
        WS-CURRENT-DATE-BINARY: SignedNumeric
        WS-EDIT-DATE-FLGS: String
        WS-EDIT-YEAR-FLG: String
        WS-EDIT-MONTH: String
        WS-EDIT-DAY: String
        WS-DATE-FORMAT: String
        WS-DATE-VALIDATION-RESULT: String
        WS-SEVERITY: String
        WS-SEVERITY-N: Numeric
        WS-MSG-NO: String
        WS-MSG-NO-N: Numeric
        WS-RESULT: String
        WS-DATE: String
        WS-DATE-FMT: String
    }
```


 

 

 