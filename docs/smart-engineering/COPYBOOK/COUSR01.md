# COUSR01
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COUSR01.CPY:1-164</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook que define a estrutura de dados da tela de usuário (COUSR1) para a aplicação CardDemo, utilizada em programas CICS com BMS (Basic Mapping Support). Contém campos de entrada e saída para captura de informações de autenticação e perfil do usuário, incluindo nome, ID, senha, tipo de usuário, além de campos informativos como data, hora, nome do programa e mensagens de erro. A estrutura segue o padrão BMS com redefinições para separar atributos de entrada (sufixo I), saída (sufixo O) e metadados de campo (comprimento L, flag F, atributo A).


 



## Diagrama
```mermaid
classDiagram
class COUSR1AI {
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
    FNAMEL: S9(4)
    FNAMEF: X
    FNAMEA: X
    FNAMEI: X(20)
    LNAMEL: S9(4)
    LNAMEF: X
    LNAMEA: X
    LNAMEI: X(20)
    USERIDL: S9(4)
    USERIDF: X
    USERIDA: X
    USERIDI: X(8)
    PASSWDL: S9(4)
    PASSWDF: X
    PASSWDA: X
    PASSWDI: X(8)
    USRTYPEL: S9(4)
    USRTYPEF: X
    USRTYPEA: X
    USRTYPEI: X(1)
    ERRMSGL: S9(4)
    ERRMSGF: X
    ERRMSGA: X
    ERRMSGI: X(78)
}

class COUSR1AO {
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
    FNAMEC: X
    FNAMEP: X
    FNAMEH: X
    FNAMEV: X
    FNAMEO: X(20)
    LNAMEC: X
    LNAMEP: X
    LNAMEH: X
    LNAMEV: X
    LNAMEO: X(20)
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
    USRTYPEC: X
    USRTYPEP: X
    USRTYPEH: X
    USRTYPEV: X
    USRTYPEO: X(1)
    ERRMSGC: X
    ERRMSGP: X
    ERRMSGH: X
    ERRMSGV: X
    ERRMSGO: X(78)
}
```


 

 

 