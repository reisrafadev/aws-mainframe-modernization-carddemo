# COTRN00
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COTRN00.CPY:1-728</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados BMS (Basic Mapping Support) que define a interface de tela para exibição de transações de cartão de crédito. Contém campos de entrada e saída para apresentar informações de cabeçalho (nome da transação, data, hora, programa), até 10 linhas de detalhes de transações (ID, data, descrição e valor) com campos de seleção, além de área para mensagens de erro. Utiliza convenção padrão de CICS com sufixos L (comprimento), F (flag), A (atributo) e I/O (entrada/saída) para cada campo mapeado.


 



## Diagrama
```mermaid
classDiagram
class COTRN0AI {
    TRNNAMEL: S9(4)
    TRNNAMEF: X
    TRNNAMEA: X
    TRNNAMEI: X(4)
    TITLE01L: S9(4)
    TITLE01F: X
    TITLE01A: X
    TITLE01I: X(40)
    CURDATEL: S9(4)
    CURDATEF: X
    CURDATEA: X
    CURDATEI: X(8)
    PGMNAMEL: S9(4)
    PGMNAMEF: X
    PGMNAMEA: X
    PGMNAMEI: X(8)
    TITLE02L: S9(4)
    TITLE02F: X
    TITLE02A: X
    TITLE02I: X(40)
    CURTIMEL: S9(4)
    CURTIMEF: X
    CURTIMEA: X
    CURTIMEI: X(8)
    PAGENUML: S9(4)
    PAGENUMF: X
    PAGENUMA: X
    PAGENUMI: X(8)
    TRNIDINL: S9(4)
    TRNIDINF: X
    TRNIDINA: X
    TRNIDINI: X(16)
    SEL0001L: S9(4)
    SEL0001F: X
    SEL0001A: X
    SEL0001I: X(1)
    TRNID01L: S9(4)
    TRNID01F: X
    TRNID01A: X
    TRNID01I: X(16)
    TDATE01L: S9(4)
    TDATE01F: X
    TDATE01A: X
    TDATE01I: X(8)
    TDESC01L: S9(4)
    TDESC01F: X
    TDESC01A: X
    TDESC01I: X(26)
    TAMT001L: S9(4)
    TAMT001F: X
    TAMT001A: X
    TAMT001I: X(12)
    ERRMSGL: S9(4)
    ERRMSGF: X
    ERRMSGA: X
    ERRMSGI: X(78)
}

class COTRN0AO {
    TRNNAMEC: X
    TRNNAMEP: X
    TRNNAMEH: X
    TRNNAMEV: X
    TRNNAMEO: X(4)
    TITLE01C: X
    TITLE01P: X
    TITLE01H: X
    TITLE01V: X
    TITLE01O: X(40)
    CURDATEC: X
    CURDATEP: X
    CURDATEH: X
    CURDATEV: X
    CURDATEO: X(8)
    PGMNAMEC: X
    PGMNAMEP: X
    PGMNAMEH: X
    PGMNAMEV: X
    PGMNAMEO: X(8)
    TITLE02C: X
    TITLE02P: X
    TITLE02H: X
    TITLE02V: X
}

COTRN0AO --|> COTRN0AI
```


 

 

 