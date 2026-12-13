# COCRDSL
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COCRDSL.CPY:1-200</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados MAP (mapa de tela) para a tela de detalhes de cartão de crédito (CCRDSL) utilizada em programas CICS. Define campos de entrada e saída para exibição de informações de cartão, incluindo nome da transação, data/hora atual, identificadores de conta e cartão, nome do cartão, status, data de expiração, mensagens informativas e de erro, além de instruções de teclas de função. Cada campo possui atributos de comprimento (L), flag (F), atributo (A) e dados (I/O), com uma seção de redefinição para controle de características de exibição (cor, proteção, destaque, visibilidade).


 



## Diagrama
```mermaid
classDiagram
class CCRDSLAI {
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
    ACCTSIDL: S9(4)
    ACCTSIDF: X
    ACCTSIDA: X
    ACCTSIDI: X(11)
    CARDSIDL: S9(4)
    CARDSIDF: X
    CARDSIDA: X
    CARDSIDI: X(16)
    CRDNAMEL: S9(4)
    CRDNAMEF: X
    CRDNAMEA: X
    CRDNAMEI: X(50)
    CRDSTCDL: S9(4)
    CRDSTCDF: X
    CRDSTCDA: X
    CRDSTCDI: X(1)
    EXPMONL: S9(4)
    EXPMONF: X
    EXPMONA: X
    EXPMONI: X(2)
    EXPYEARL: S9(4)
    EXPYEARF: X
    EXPYEARA: X
    EXPYEARI: X(4)
    INFOMSGL: S9(4)
    INFOMSGF: X
    INFOMSGA: X
    INFOMSGI: X(40)
    ERRMSGL: S9(4)
    ERRMSGF: X
    ERRMSGA: X
    ERRMSGI: X(80)
    FKEYSL: S9(4)
    FKEYSF: X
    FKEYSA: X
    FKEYSI: X(75)
}

class CCRDSLAO {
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
    CRDNAMEC: X
    CRDNAMEP: X
    CRDNAMEH: X
    CRDNAMEV: X
    CRDNAMEO: X(50)
    CRDSTCDC: X
    CRDSTCDP: X
    CRDSTCDH: X
    CRDSTCDV: X
    CRDSTCDO: X(1)
    EXPMONC: X
    EXPMONP: X
    EXPMONH: X
    EXPMONV: X
    EXPMONO: X(2)
    EXPYEARC: X
    EXPYEARP: X
    EXPYEARH: X
    EXPYEARV: X
    EXPYEARO: X(4)
    INFOMSGC: X
    INFOMSGP: X
    INFOMSGH: X
    INFOMSGV: X
    INFOMSGO: X(40)
    ERRMSGC: X
    ERRMSGP: X
    ERRMSGH: X
    ERRMSGV: X
    ERRMSGO: X(80)
    FKEYSC: X
    FKEYSP: X
    FKEYSH: X
    FKEYSV: X
    FKEYSO: X(75)
}

CCRDSLAO --|> CCRDSLAI
```


 

 

 