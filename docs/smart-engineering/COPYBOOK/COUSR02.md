# COUSR02
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COUSR02.CPY:1-164</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define o mapa de tela (MAP) para a interface de usuário de gerenciamento de usuários do sistema CardDemo. Contém campos de entrada e saída para captura e exibição de informações de usuário, incluindo identificação, nome, senha, tipo de usuário e mensagens de erro, além de campos de controle como data, hora e nome do programa. A estrutura suporta atributos CICS padrão (comprimento, flag, atributo e valor) para cada campo de tela.


 



## Diagrama
```mermaid
classDiagram
class COUSR2AI {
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
    USRIDINL: S9(4)
    USRIDINF: X
    USRIDINA: X
    USRIDINI: X(8)
    FNAMEL: S9(4)
    FNAMEF: X
    FNAMEA: X
    FNAMEI: X(20)
    LNAMEL: S9(4)
    LNAMEF: X
    LNAMEA: X
    LNAMEI: X(20)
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

class COUSR2AO {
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
    USRIDINC: X
    USRIDINP: X
    USRIDINH: X
    USRIDINV: X
    USRIDINO: X(8)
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


 

 

 