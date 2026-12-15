# CORPT00
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CORPT00.CPY:1-224</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Define a estrutura de dados para a tela de gerenciamento de períodos de faturamento de cartão de crédito, utilizada em programas CICS para comunicação com a interface de usuário. Contém campos de entrada para datas de início e término, opções de faturamento (mensal, anual ou customizado), além de campos de controle CICS (comprimento, atributo, flag) e áreas de saída para mensagens de erro e confirmação. A estrutura suporta tanto a entrada de dados quanto a formatação de atributos de apresentação na tela.


 



## Diagrama
```mermaid
classDiagram
class CORPT0AI {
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
    MONTHLYL: S9(4)
    MONTHLYF: X
    MONTHLYA: X
    MONTHLYI: X(1)
    YEARLYL: S9(4)
    YEARLYF: X
    YEARLYA: X
    YEARLYI: X(1)
    CUSTOML: S9(4)
    CUSTOMF: X
    CUSTOMA: X
    CUSTOMI: X(1)
    SDTMML: S9(4)
    SDTMMF: X
    SDTMMA: X
    SDTMMI: X(2)
    SDTDDL: S9(4)
    SDTDDF: X
    SDTDDA: X
    SDTDDI: X(2)
    SDTYYYYL: S9(4)
    SDTYYYYF: X
    SDTYYYYA: X
    SDTYYYYI: X(4)
    EDTMML: S9(4)
    EDTMMF: X
    EDTMMA: X
    EDTMMI: X(2)
    EDTDDL: S9(4)
    EDTDDF: X
    EDTDDA: X
    EDTDDI: X(2)
    EDTYYYYL: S9(4)
    EDTYYYYF: X
    EDTYYYYA: X
    EDTYYYYI: X(4)
    CONFIRML: S9(4)
    CONFIRMF: X
    CONFIRMA: X
    CONFIRMI: X(1)
    ERRMSGL: S9(4)
    ERRMSGF: X
    ERRMSGA: X
    ERRMSGI: X(78)
}

class CORPT0AO {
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
    MONTHLYC: X
    MONTHLYP: X
    MONTHLYH: X
    MONTHLYV: X
    MONTHLYO: X(1)
    YEARLYC: X
    YEARLYP: X
    YEARLYH: X
    YEARLYV: X
    YEARLYO: X(1)
    CUSTOMC: X
    CUSTOMP: X
    CUSTOMH: X
    CUSTOMV: X
    CUSTOMO: X(1)
    SDTMMC: X
    SDTMMP: X
    SDTMMH: X
    SDTMMV: X
    SDTMMO: X(2)
    SDTDDC: X
    SDTDDP: X
    SDTDDH: X
    SDTDDV: X
    SDTDDO: X(2)
    SDTYYYYC: X
    SDTYYYYP: X
    SDTYYYYH: X
    SDTYYYYV: X
    SDTYYYYO: X(4)
    EDTMMC: X
    EDTMMP: X
    EDTMMH: X
    EDTMMV: X
    EDTMMO: X(2)
    EDTDDC: X
    EDTDDP: X
    EDTDDH: X
    EDTDDV: X
    EDTDDO: X(2)
    EDTYYYYC: X
    EDTYYYYP: X
    EDTYYYYH: X
    EDTYYYYV: X
    EDTYYYYO: X(4)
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

CORPT0AO --|> CORPT0AI
```


 

 

 