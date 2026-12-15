# COPAU01
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COPAU01.cpy:1-344</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados CICS MAP para a tela de autorização de transações de cartão de crédito (AU01). Define campos de entrada e saída para captura e exibição de informações de autorização, incluindo dados da transação (número do cartão, data, hora), detalhes da autorização (código, valor, resposta), informações do comerciante (nome, ID, localização) e mensagens de erro. Utiliza convenção CICS com campos de comprimento (L), atributo (F/A), e dados (I/O) para cada elemento da interface.


 



## Diagrama
```mermaid
classDiagram
    class COPAU1AI {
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
        CARDNUML: S9(4)
        CARDNUMF: X
        CARDNUMA: X
        CARDNUMI: X(16)
        AUTHDTL: S9(4)
        AUTHDTF: X
        AUTHDTA: X
        AUTHDTI: X(10)
        AUTHTML: S9(4)
        AUTHTMF: X
        AUTHTMA: X
        AUTHTMI: X(10)
        AUTHRSPL: S9(4)
        AUTHRSPF: X
        AUTHRSPA: X
        AUTHRSPI: X(1)
        AUTHRSNL: S9(4)
        AUTHRSNF: X
        AUTHRSNA: X
        AUTHRSNI: X(20)
        AUTHCDL: S9(4)
        AUTHCDF: X
        AUTHCDA: X
        AUTHCDI: X(6)
        AUTHAMTL: S9(4)
        AUTHAMTF: X
        AUTHAMTA: X
        AUTHAMTI: X(12)
        POSEMDL: S9(4)
        POSEMDF: X
        POSEMDA: X
        POSEMDI: X(4)
        AUTHSRCL: S9(4)
        AUTHSRCF: X
        AUTHSRCA: X
        AUTHSRCI: X(10)
        MCCCDL: S9(4)
        MCCCDF: X
        MCCCDA: X
        MCCCDI: X(4)
        CRDEXPL: S9(4)
        CRDEXPF: X
        CRDEXPA: X
        CRDEXPI: X(5)
        AUTHTYPL: S9(4)
        AUTHTYPF: X
        AUTHTYPA: X
        AUTHTYPI: X(14)
        TRNIDL: S9(4)
        TRNIDF: X
        TRNIDA: X
        TRNIDI: X(15)
        AUTHMTCL: S9(4)
        AUTHMTCF: X
        AUTHMTCA: X
        AUTHMTCI: X(1)
        AUTHFRDL: S9(4)
        AUTHFRDF: X
        AUTHFRDA: X
        AUTHFRDI: X(10)
        MERNAMEL: S9(4)
        MERNAMEF: X
        MERNAMEA: X
        MERNAMEI: X(25)
        MERIDL: S9(4)
        MERIDF: X
        MERIDA: X
        MERIDI: X(15)
        MERCITYL: S9(4)
        MERCITYF: X
        MERCITYA: X
        MERCITYI: X(25)
        MERSTL: S9(4)
        MERSTF: X
        MERSTA: X
        MERSTI: X(2)
        MERZIPL: S9(4)
        MERZIPF: X
        MERZIPA: X
        MERZIPI: X(10)
        ERRMSGL: S9(4)
        ERRMSGF: X
        ERRMSGA: X
        ERRMSGI: X(78)
    }

    class COPAU1AO {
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
    }

    COPAU1AO --|> COPAU1AI
```


 

 

 