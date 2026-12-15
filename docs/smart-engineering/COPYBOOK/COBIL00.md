# COBIL00
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COBIL00.CPY:1-140</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados BMS (Basic Mapping Support) que define a interface de tela para a transação de consulta de saldo de cartão de crédito. Contém campos de entrada e saída para exibição de informações como nome da transação, data, hora, programa, saldo atual, ID da atividade e mensagens de erro, com suporte a atributos de controle de campo (comprimento, flag, atributo) necessários para comunicação entre programas COBOL e o subsistema CICS.


 



## Diagrama
```mermaid
classDiagram
    class COBIL0AI {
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
        ACTIDINL: S9(4)
        ACTIDINF: X
        ACTIDINA: X
        ACTIDINI: X(11)
        CURBALL: S9(4)
        CURBALF: X
        CURBALA: X
        CURBALI: X(14)
        CONFIRML: S9(4)
        CONFIRMF: X
        CONFIRMA: X
        CONFIRMI: X(1)
        ERRMSGL: S9(4)
        ERRMSGF: X
        ERRMSGA: X
        ERRMSGI: X(78)
    }

    class COBIL0AO {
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
        ACTIDINC: X
        ACTIDINP: X
        ACTIDINH: X
        ACTIDINV: X
        ACTIDINO: X(11)
        CURBALC: X
        CURBALP: X
        CURBALH: X
        CURBALV: X
        CURBALO: X(14)
        CONFIRMC: X
        CONFIRMP: X
        CONFIRMH: X
        CONFIRMV: X
        CONFIRMO: X(1)
        ERRMSGC: X
        ERRMSGP: X
        ERRMSGH: X
        ERRMSGV: X
        ERRMSGO: X(78)
    }
```


 

 

 