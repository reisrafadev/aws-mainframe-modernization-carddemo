# COTRTUP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COTRTUP.cpy:1-200</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados CICS BMS (Basic Mapping Support) que define o layout da tela de transação de cartão de crédito. Contém campos de entrada e saída para exibição de informações como nome da transação, data, hora, tipo de transação, descrições, mensagens de informação e erro, além de mapeamento de teclas de função (F4, F5, F6, F12). A estrutura inclui atributos de controle BMS (comprimento, flag e atributo) para cada campo, permitindo manipulação dinâmica de características visuais e comportamentais da interface.


 



## Diagrama
```mermaid
classDiagram
class CTRTUPAI {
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
  TRTYPCDL: S9(4)
  TRTYPCDF: X
  TRTYPCDA: X
  TRTYPCDI: X(2)
  TRTYDSCL: S9(4)
  TRTYDSCF: X
  TRTYDSCA: X
  TRTYDSCI: X(50)
  INFOMSGL: S9(4)
  INFOMSGF: X
  INFOMSGA: X
  INFOMSGI: X(45)
  ERRMSGL: S9(4)
  ERRMSGF: X
  ERRMSGA: X
  ERRMSGI: X(78)
  FKEYSL: S9(4)
  FKEYSF: X
  FKEYSA: X
  FKEYSI: X(21)
  FKEY04L: S9(4)
  FKEY04F: X
  FKEY04A: X
  FKEY04I: X(9)
  FKEY05L: S9(4)
  FKEY05F: X
  FKEY05A: X
  FKEY05I: X(8)
  FKEY06L: S9(4)
  FKEY06F: X
  FKEY06A: X
  FKEY06I: X(6)
  FKEY12L: S9(4)
  FKEY12F: X
  FKEY12A: X
  FKEY12I: X(10)
}

class CTRTUPAO {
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
  TRTYPCDC: X
  TRTYPCDP: X
  TRTYPCDH: X
  TRTYPCDV: X
  TRTYPCDO: X(2)
  TRTYDSCC: X
  TRTYDSCP: X
  TRTYDSCH: X
  TRTYDSCV: X
  TRTYDSCO: X(50)
  INFOMSGC: X
  INFOMSGP: X
  INFOMSGH: X
  INFOMSGV: X
  INFOMSGO: X(45)
  ERRMSGC: X
  ERRMSGP: X
  ERRMSGH: X
  ERRMSGV: X
  ERRMSGO: X(78)
  FKEYSC: X
  FKEYSP: X
  FKEYSH: X
  FKEYSV: X
  FKEYSO: X(21)
  FKEY04C: X
  FKEY04P: X
  FKEY04H: X
  FKEY04V: X
  FKEY04O: X(9)
  FKEY05C: X
  FKEY05P: X
  FKEY05H: X
  FKEY05V: X
  FKEY05O: X(8)
  FKEY06C: X
  FKEY06P: X
  FKEY06H: X
  FKEY06V: X
  FKEY06O: X(6)
  FKEY12C: X
  FKEY12P: X
  FKEY12H: X
  FKEY12V: X
  FKEY12O: X(10)
}

CTRTUPAO --|> CTRTUPAI
```


 

 

 