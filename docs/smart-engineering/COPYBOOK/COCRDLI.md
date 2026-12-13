# COCRDLI
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COCRDLI.CPY:1-560</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados MAP (tela) para a interface de listagem de cartões de crédito do sistema CardDemo. Define os campos de entrada e saída para exibição de informações de cartões, incluindo cabeçalhos (nome da transação, data, hora, programa), dados de até sete cartões com número da conta, número do cartão e status, além de campos para mensagens informativas e de erro. A estrutura utiliza convenções CICS com sufixos para comprimento (L), atributo (F/A), e dados (I/O), permitindo manipulação de campos individuais na tela.


 



## Diagrama
```mermaid
classDiagram
class CCRDLIAI {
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
    PAGENOL: S9(4)
    PAGENOF: X
    PAGENOA: X
    PAGENOI: X(3)
    ACCTSIDL: S9(4)
    ACCTSIDF: X
    ACCTSIDA: X
    ACCTSIDI: X(11)
    CARDSIDL: S9(4)
    CARDSIDF: X
    CARDSIDA: X
    CARDSIDI: X(16)
    CRDSEL1L: S9(4)
    CRDSEL1F: X
    CRDSEL1A: X
    CRDSEL1I: X(1)
    ACCTNO1L: S9(4)
    ACCTNO1F: X
    ACCTNO1A: X
    ACCTNO1I: X(11)
    CRDNUM1L: S9(4)
    CRDNUM1F: X
    CRDNUM1A: X
    CRDNUM1I: X(16)
    CRDSTS1L: S9(4)
    CRDSTS1F: X
    CRDSTS1A: X
    CRDSTS1I: X(1)
    INFOMSGL: S9(4)
    INFOMSGF: X
    INFOMSGA: X
    INFOMSGI: X(45)
    ERRMSGL: S9(4)
    ERRMSGF: X
    ERRMSGA: X
    ERRMSGI: X(78)
}

class CCRDLIAO {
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
    TITLE02O: X(40)
    CURTIMEC: X
    CURTIMEP: X
    CURTIMEH: X
    CURTIMEV: X
    CURTIMEO: X(8)
    PAGENOC: X
    PAGENOP: X
    PAGENOH: X
    PAGENOV: X
    PAGENOO: X(3)
    ACCTSIDC: X
    ACCTSIDP: X
    ACCTSIDH: X
    ACCTSIDV: X
    ACCTSIDO: X(11)
    CARDSIDC: X
    CARDSIDP: X
    CARDSIDH: X
    CARDSIDV: X
    CARDSIDO: X(16)
    CRDSEL1C: X
    CRDSEL1P: X
    CRDSEL1H: X
    CRDSEL1V: X
    CRDSEL1O: X(1)
    ACCTNO1C: X
    ACCTNO1P: X
    ACCTNO1H: X
    ACCTNO1V: X
    ACCTNO1O: X(11)
    CRDNUM1C: X
    CRDNUM1P: X
    CRDNUM1H: X
    CRDNUM1V: X
    CRDNUM1O: X(16)
    CRDSTS1C: X
    CRDSTS1P: X
    CRDSTS1H: X
    CRDSTS1V: X
    CRDSTS1O: X(1)
}

CCRDLIAO --|> CCRDLIAI
```


 

 

 