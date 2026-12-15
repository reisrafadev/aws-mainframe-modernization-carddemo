# COACTUP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COACTUP.CPY:1-668</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook que define a estrutura de dados da tela de atualização de conta (MAP) para a aplicação de gerenciamento de cartão de crédito. Contém campos de entrada e saída para captura e exibição de informações de conta, incluindo dados pessoais (nome, endereço, telefone), informações de cartão (limites, datas de validade), status da conta e mensagens de erro/informação. Utiliza a convenção CICS com campos de comprimento (L), atributo (F/A) e dados (I/O) para cada elemento da interface.


 



## Diagrama
```mermaid
classDiagram
class CACTUPAI {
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
    ACSTTUSL: S9(4)
    ACSTTUSF: X
    ACSTTUSA: X
    ACSTTUSI: X(1)
    ACURBALI: X(15)
    ACSFNAMI: X(25)
    ACSMNAMI: X(25)
    ACSLNAMI: X(25)
    ACSADL1I: X(50)
    ACSADL2I: X(50)
    ACSZIPCI: X(5)
    ACSCITYI: X(50)
    ACSCTRYI: X(3)
    ACSGOVTI: X(20)
    INFOMSGI: X(45)
    ERRMSGI: X(78)
    FKEYSI: X(21)
}

class CACTUPAO {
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
    ACSTTUSC: X
    ACSTTUSP: X
    ACSTTUSH: X
    ACSTTUSV: X
    ACSTTUSO: X(1)
    OPNYEARC: X
    OPNYEARP: X
    OPNYEARH: X
    OPNYEARV: X
    OPNYEARO: X(4)
}

CACTUPAO --|> CACTUPAI
```


 

 

 