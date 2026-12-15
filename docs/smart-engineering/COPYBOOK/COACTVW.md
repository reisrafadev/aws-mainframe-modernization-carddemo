# COACTVW
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COACTVW.CPY:1-464</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook que define a estrutura de dados da tela de visualização de atividades de conta (Account Activity View) para a aplicação CardDemo. Contém campos de entrada e saída para exibição de informações detalhadas da conta, incluindo dados pessoais do titular, limites de crédito, saldos, datas importantes e mensagens de informação/erro. A estrutura suporta atributos de apresentação em tela (cores, proteção, destaque) através de redefinições de campos para controle de interface com o usuário.


 



## Diagrama
```mermaid
classDiagram
class CACTVWAI {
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
    ACCTSIDI: 99999999999
    ACSTTUSL: S9(4)
    ACSTTUSF: X
    ACSTTUSA: X
    ACSTTUSI: X(1)
    ADTOPENL: S9(4)
    ADTOPENF: X
    ADTOPENA: X
    ADTOPENI: X(10)
    ACRDLIML: S9(4)
    ACRDLIMF: X
    ACRDLIMA: X
    ACRDLIMI: X(15)
    AEXPDTL: S9(4)
    AEXPDTF: X
    AEXPDTA: X
    AEXPDTI: X(10)
    ACSHLIML: S9(4)
    ACSHLIMF: X
    ACSHLIMA: X
    ACSHLIMI: X(15)
    AREISDTL: S9(4)
    AREISDTF: X
    AREISDTA: X
    AREISDTI: X(10)
    ACURBALL: S9(4)
    ACURBALF: X
    ACURBALA: X
    ACURBALI: X(15)
    ACRCYCRL: S9(4)
    ACRCYCRF: X
    ACRCYCRA: X
    ACRCYCRI: X(15)
    AADDGRPL: S9(4)
    AADDGRPF: X
    AADDGRPA: X
    AADDGRPI: X(10)
    ACRCYDBL: S9(4)
    ACRCYDBF: X
    ACRCYDBA: X
    ACRCYDBI: X(15)
    ACSTNUML: S9(4)
    ACSTNUMF: X
    ACSTNUMA: X
    ACSTNUMI: X(9)
    ACSTSSNL: S9(4)
    ACSTSSNF: X
    ACSTSSNA: X
    ACSTSSNI: X(12)
    ACSTDOBL: S9(4)
    ACSTDOBF: X
    ACSTDOBA: X
    ACSTDOBI: X(10)
    ACSTFCOL: S9(4)
    ACSTFCOF: X
    ACSTFCOA: X
    ACSTFCOI: X(3)
    ACSFNAML: S9(4)
    ACSFNAMF: X
    ACSFNAMA: X
    ACSFNAMI: X(25)
    ACSMNAML: S9(4)
    ACSMNAMF: X
    ACSMNAMA: X
    ACSMNAMI: X(25)
    ACSLNAML: S9(4)
    ACSLNAMF: X
    ACSLNAMA: X
    ACSLNAMI: X(25)
    ACSADL1L: S9(4)
    ACSADL1F: X
    ACSADL1A: X
    ACSADL1I: X(50)
    ACSSTTEL: S9(4)
    ACSSTTEF: X
    ACSSTTEA: X
    ACSSTTEI: X(2)
    ACSADL2L: S9(4)
    ACSADL2F: X
    ACSADL2A: X
    ACSADL2I: X(50)
    ACSZIPCL: S9(4)
    ACSZIPCF: X
    ACSZIPCA: X
    ACSZIPCI: X(5)
    ACSCITYL: S9(4)
    ACSCITYF: X
    ACSCITYA: X
    ACSCITYI: X(50)
    ACSCTRYL: S9(4)
    ACSCTRYF: X
    ACSCTRYA: X
    ACSCTRYI: X(3)
    ACSPHN1L: S9(4)
    ACSPHN1F: X
    ACSPHN1A: X
    ACSPHN1I: X(13)
    ACSGOVTL: S9(4)
    ACSGOVTF: X
    ACSGOVTA: X
    ACSGOVTI: X(20)
    ACSPHN2L: S9(4)
    ACSPHN2F: X
    ACSPHN2A: X
    ACSPHN2I: X(13)
    ACSEFTCL: S9(4)
    ACSEFTCF: X
    ACSEFTCA: X
    ACSEFTCI: X(10)
    ACSPFLGL: S9(4)
    ACSPFLGF: X
    ACSPFLGA: X
    ACSPFLGI: X(1)
    INFOMSGL: S9(4)
    INFOMSGF: X
    INFOMSGA: X
    INFOMSGI: X(45)
    ERRMSGL: S9(4)
    ERRMSGF: X
    ERRMSGA: X
    ERRMSGI: X(78)
}

class CACTVWAO {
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
    ADTOPENC: X
    ADTOPENP: X
    ADTOPENH: X
    ADTOPENV: X
    ADTOPENO: X(10)
    ACRDLIMC: X
    ACRDLIMP: X
    ACRDLIMH: X
    ACRDLIMV: X
    ACRDLIMO: +ZZZ,ZZZ,ZZZ.99
    AEXPDTC: X
    AEXPDTP: X
    AEXPDTH: X
    AEXPDTV: X
    AEXPDTO: X(10)
    ACSHLIMC: X
    ACSHLIMP: X
    ACSHLIMH: X
    ACSHLIMV: X
    ACSHLIMO: +ZZZ,ZZZ,ZZZ.99
    AREISDTC: X
    AREISDTP: X
    AREISDTH: X
    AREISDTV: X
    AREISDTO: X(10)
    ACURBALC: X
    ACURBALP: X
    ACURBALH: X
    ACURBALV: X
    ACURBALO: +ZZZ,ZZZ,ZZZ.99
    ACRCYCRC: X
    ACRCYCRP: X
    ACRCYCRH: X
    ACRCYCRV: X
    ACRCYCRO: +ZZZ,ZZZ,ZZZ.99
    AADDGRPC: X
    AADDGRPP: X
    AADDGRPH: X
    AADDGRPV: X
    AADDGRPO: X(10)
    ACRCYDBC: X
    ACRCYDBP: X
    ACRCYDBH: X
    ACRCYDBV: X
    ACRCYDBO: +ZZZ,ZZZ,ZZZ.99
    ACSTNUMC: X
    ACSTNUMP: X
    ACSTNUMH: X
    ACSTNUMV: X
    ACSTNUMO: X(9)
    ACSTSSNC: X
    ACSTSSNP: X
    ACSTSSNH: X
    ACSTSSNV: X
    ACSTSSNO: X(12)
    ACSTDOBC: X
    ACSTDOBP: X
    ACSTDOBH: X
    ACSTDOBV: X
    ACSTDOBO: X(10)
    ACSTFCOC: X
    ACSTFCOP: X
    ACSTFCOH: X
    ACSTFCOV: X
    ACSTFCOO: X(3)
    ACSFNAMC: X
    ACSFNAMP: X
    ACSFNAMH: X
    ACSFNAMV: X
    ACSFNAMO: X(25)
    ACSMNAMC: X
    ACSMNAMP: X
    ACSMNAMH: X
    ACSMNAMV: X
    ACSMNAMO: X(25)
    ACSLNAMC: X
    ACSLNAMP: X
    ACSLNAMH: X
    ACSLNAMV: X
    ACSLNAMO: X(25)
    ACSADL1C: X
    ACSADL1P: X
    ACSADL1H: X
    ACSADL1V: X
    ACSADL1O: X(50)
    ACSSTTEC: X
    ACSSTTEP: X
    ACSSTTEH: X
    ACSSTTEV: X
    ACSSTTEO: X(2)
    ACSADL2C: X
    ACSADL2P: X
    ACSADL2H: X
    ACSADL2V: X
    ACSADL2O: X(50)
    ACSZIPCC: X
    ACSZIPCP: X
    ACSZIPCH: X
    ACSZIPCV: X
    ACSZIPCO: X(5)
}

CACTVWAO --|> CACTVWAI
```


 

 

 