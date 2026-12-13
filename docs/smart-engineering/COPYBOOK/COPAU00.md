# COPAU00
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COPAU00.cpy:1-764</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook que define a estrutura de dados da tela de consulta de conta de cartão de crédito (COPAU0AI) para aplicações CICS. Contém campos de entrada e saída para exibição de informações do cliente, limites de crédito, saldos, histórico de transações e dados de aprovação/recusa, cada um com seus respectivos atributos de comprimento, flag e área de entrada associados.


 



## Diagrama
```mermaid
classDiagram
class COPAU0AI {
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
    ACCTIDL: S9(4)
    ACCTIDF: X
    ACCTIDA: X
    ACCTIDI: X(11)
    CNAMEL: S9(4)
    CNAMEF: X
    CNAMEA: X
    CNAMEI: X(25)
    CUSTIDL: S9(4)
    CUSTIDF: X
    CUSTIDA: X
    CUSTIDI: X(9)
    ADDR001L: S9(4)
    ADDR001F: X
    ADDR001A: X
    ADDR001I: X(25)
    ACCSTATL: S9(4)
    ACCSTATF: X
    ACCSTATA: X
    ACCSTATI: X(1)
    ADDR002L: S9(4)
    ADDR002F: X
    ADDR002A: X
    ADDR002I: X(25)
    PHONE1L: S9(4)
    PHONE1F: X
    PHONE1A: X
    PHONE1I: X(13)
    APPRCNTL: S9(4)
    APPRCNTF: X
    APPRCNTA: X
    APPRCNTI: X(3)
    DECLCNTL: S9(4)
    DECLCNTF: X
    DECLCNTA: X
    DECLCNTI: X(3)
    CREDLIML: S9(4)
    CREDLIMF: X
    CREDLIMA: X
    CREDLIMI: X(12)
    CASHLIML: S9(4)
    CASHLIMF: X
    CASHLIMA: X
    CASHLIMI: X(9)
    APPRAMTL: S9(4)
    APPRAMTF: X
    APPRAMTA: X
    APPRAMTI: X(10)
    CREDBALL: S9(4)
    CREDBALF: X
    CREDBALA: X
    CREDBALI: X(12)
    CASHBALL: S9(4)
    CASHBALF: X
    CASHBALA: X
    CASHBALI: X(9)
    DECLAMTL: S9(4)
    DECLAMTF: X
    DECLAMTA: X
    DECLAMTI: X(10)
    SEL0001L: S9(4)
    SEL0001F: X
    SEL0001A: X
    SEL0001I: X(1)
    TRNID01L: S9(4)
    TRNID01F: X
    TRNID01A: X
    TRNID01I: X(16)
    PDATE01L: S9(4)
    PDATE01F: X
    PDATE01A: X
    PDATE01I: X(8)
    PTIME01L: S9(4)
    PTIME01F: X
    PTIME01A: X
    PTIME01I: X(8)
    PTYPE01L: S9(4)
    PTYPE01F: X
    PTYPE01A: X
    PTYPE01I: X(4)
    PAPRV01L: S9(4)
    PAPRV01F: X
    PAPRV01A: X
    PAPRV01I: X(1)
    PSTAT01L: S9(4)
    PSTAT01F: X
    PSTAT01A: X
    PSTAT01I: X(1)
    PAMT001L: S9(4)
    PAMT001F: X
    PAMT001A: X
    PAMT001I: X(12)
    SEL0002L: S9(4)
    SEL0002F: X
    SEL0002A: X
    SEL0002I: X(1)
    TRNID02L: S9(4)
    TRNID02F: X
    TRNID02A: X
    TRNID02I: X(16)
    PDATE02L: S9(4)
    PDATE02F: X
    PDATE02A: X
}
```


 

 

 