# COSGN00
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COSGN00.CPY:1-152</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados BMS (Basic Mapping Support) que define o layout da tela de sign-on do sistema CardDemo. Contém campos de entrada para nome da transação, títulos, data, hora, programa, ID da aplicação, ID do sistema, ID do usuário, senha e mensagens de erro, com suporte tanto para processamento de entrada (COSGN0AI) quanto para formatação de saída (COSGN0AO) em terminais 3270.


 



## Diagrama
```mermaid
classDiagram
    class COSGN0AI {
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
        CURTIMEI: X(9)
        APPLIDL: S9(4)
        APPLIDF: X
        APPLIDA: X
        APPLIDI: X(8)
        SYSIDL: S9(4)
        SYSIDF: X
        SYSIDA: X
        SYSIDI: X(8)
        USERIDL: S9(4)
        USERIDF: X
        USERIDA: X
        USERIDI: X(8)
        PASSWDL: S9(4)
        PASSWDF: X
        PASSWDA: X
        PASSWDI: X(8)
        ERRMSGL: S9(4)
        ERRMSGF: X
        ERRMSGA: X
        ERRMSGI: X(78)
    }

    class COSGN0AO {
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
        CURTIMEO: X(9)
        APPLIDC: X
        APPLIDP: X
        APPLIDH: X
        APPLIDV: X
        APPLIDO: X(8)
        SYSIDC: X
        SYSIDP: X
        SYSIDH: X
        SYSIDV: X
        SYSIDO: X(8)
        USERIDC: X
        USERIDP: X
        USERIDH: X
        USERIDV: X
        USERIDO: X(8)
        PASSWDC: X
        PASSWDP: X
        PASSWDH: X
        PASSWDV: X
        PASSWDO: X(8)
        ERRMSGC: X
        ERRMSGP: X
        ERRMSGH: X
        ERRMSGV: X
        ERRMSGO: X(78)
    }
```


 

 

 