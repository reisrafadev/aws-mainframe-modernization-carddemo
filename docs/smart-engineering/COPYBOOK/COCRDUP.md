# COCRDUP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COCRDUP.CPY:1-224</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Define a estrutura de dados para a tela de duplicação de cartão de crédito (CCRDUPAI/CCRDUPAO), utilizada em programas CICS para gerenciar a interface de usuário. A estrutura contém campos de entrada para dados do cartão (número, nome, status, data de expiração) e campos de saída para mensagens de informação e erro, além de atributos de controle de campo (comprimento, flag, atributos) e definições de teclas de função para navegação da tela.


 



## Diagrama
```mermaid
classDiagram
class CCRDUPAI {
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
    EXPDAYL: S9(4)
    EXPDAYF: X
    EXPDAYA: X
    EXPDAYI: X(2)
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
    FKEYSI: X(21)
    FKEYSCL: S9(4)
    FKEYSCF: X
    FKEYSCA: X
    FKEYSCI: X(18)
}

class CCRDUPAO {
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
    EXPDAYC: X
    EXPDAYP: X
    EXPDAYH: X
    EXPDAYV: X
    EXPDAYO: X(2)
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
    FKEYSO: X(21)
    FKEYSCC: X
    FKEYSCP: X
    FKEYSCH: X
    FKEYSCV: X
    FKEYSCO: X(18)
}
```


 

 

 