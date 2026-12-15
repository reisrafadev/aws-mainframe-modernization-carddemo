# COTRN01
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COTRN01.CPY:1-272</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados de mapa CICS que define a interface de entrada e saída para a tela de transações de cartão de crédito (COTRN01). Contém campos para captura de informações de transação (ID, número do cartão, tipo, categoria, descrição, valor e datas), dados do comerciante (ID, nome, cidade, CEP) e mensagens de erro. A estrutura suporta atributos de campo CICS como comprimento, flag, atributo e dados de entrada/saída, permitindo comunicação bidirecional entre o programa COBOL e a interface do usuário.


 



## Diagrama
```mermaid
classDiagram
    class COTRN1AI {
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
        TRNIDINL: S9(4)
        TRNIDINF: X
        TRNIDINA: X
        TRNIDINI: X(16)
        TRNIDL: S9(4)
        TRNIDF: X
        TRNIDA: X
        TRNIDI: X(16)
        CARDNUML: S9(4)
        CARDNUMF: X
        CARDNUMA: X
        CARDNUMI: X(16)
        TTYPCDL: S9(4)
        TTYPCDF: X
        TTYPCDA: X
        TTYPCDI: X(2)
        TCATCDL: S9(4)
        TCATCDF: X
        TCATCDA: X
        TCATCDI: X(4)
        TRNSRCL: S9(4)
        TRNSRCF: X
        TRNSRCA: X
        TRNSRCI: X(10)
        TDESCL: S9(4)
        TDESCF: X
        TDESCA: X
        TDESCI: X(60)
        TRNAMTL: S9(4)
        TRNAMTF: X
        TRNAMTA: X
        TRNAMTI: X(12)
        TORIGDTL: S9(4)
        TORIGDTF: X
        TORIGDTA: X
        TORIGDTI: X(10)
        TPROCDTL: S9(4)
        TPROCDTF: X
        TPROCDTA: X
        TPROCDTI: X(10)
        MIDL: S9(4)
        MIDF: X
        MIDA: X
        MIDI: X(9)
        MNAMEL: S9(4)
        MNAMEF: X
        MNAMEA: X
        MNAMEI: X(30)
        MCITYL: S9(4)
        MCITYF: X
        MCITYA: X
        MCITYI: X(25)
        MZIPL: S9(4)
        MZIPF: X
        MZIPA: X
        MZIPI: X(10)
        ERRMSGL: S9(4)
        ERRMSGF: X
        ERRMSGA: X
        ERRMSGI: X(78)
    }

    class COTRN1AO {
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
        TRNIDINC: X
        TRNIDINP: X
        TRNIDINH: X
        TRNIDINV: X
        TRNIDINO: X(16)
        TRNIDC: X
        TRNIDP: X
        TRNIDH: X
        TRNIDV: X
        TRNIDO: X(16)
        CARDNUMC: X
        CARDNUMP: X
        CARDNUMH: X
        CARDNUMV: X
        CARDNUMO: X(16)
        TTYPCDC: X
        TTYPCDP: X
        TTYPCDH: X
        TTYPCDV: X
        TTYPCDO: X(2)
        TCATCDC: X
        TCATCDP: X
        TCATCDH: X
        TCATCDV: X
        TCATCDO: X(4)
        TRNSRCC: X
        TRNSRCP: X
        TRNSRCH: X
        TRNSRCV: X
        TRNSRCO: X(10)
        TDESCC: X
        TDESCP: X
        TDESCH: X
        TDESCV: X
        TDESCO: X(60)
        TRNAMTC: X
        TRNAMTP: X
        TRNAMTH: X
        TRNAMTV: X
        TRNAMTO: X(12)
        TORIGDTC: X
        TORIGDTP: X
        TORIGDTH: X
        TORIGDTV: X
        TORIGDTO: X(10)
        TPROCDTC: X
        TPROCDTP: X
        TPROCDTH: X
        TPROCDTV: X
        TPROCDTO: X(10)
        MIDC: X
        MIDP: X
        MIDH: X
        MIDV: X
        MIDO: X(9)
        MNAMEC: X
        MNAMEP: X
        MNAMEH: X
        MNAMEV: X
        MNAMEO: X(30)
        MCITYC: X
        MCITYP: X
        MCITYH: X
        MCITYV: X
        MCITYO: X(25)
        MZIPC: X
        MZIPP: X
        MZIPH: X
        MZIPV: X
        MZIPO: X(10)
        ERRMSGC: X
        ERRMSGP: X
        ERRMSGH: X
        ERRMSGV: X
        ERRMSGO: X(78)
    }

    COTRN1AI <|-- COTRN1AO
```


 

 

 