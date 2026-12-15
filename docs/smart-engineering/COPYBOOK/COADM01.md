# COADM01
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COADM01.CPY:1-260</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados MAP para a tela de administração do sistema CardDemo (COADM01), utilizada em programas CICS para gerenciar a interface de usuário. Define campos de entrada e saída para exibição de informações do sistema (nome da transação, data, hora, programa), títulos, até 12 opções de menu numeradas e mensagens de erro. Cada campo possui atributos de comprimento (L), formato (F), atributo (A) e dados (I/O), além de redefinições para controle de atributos de apresentação (cor, proteção, brilho, visibilidade) na estrutura de saída (COADM1AO).


 



## Diagrama
```mermaid
classDiagram
class COADM1AI {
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
    OPTN001L: S9(4)
    OPTN001F: X
    OPTN001A: X
    OPTN001I: X(40)
    OPTN002L: S9(4)
    OPTN002F: X
    OPTN002A: X
    OPTN002I: X(40)
    OPTN003L: S9(4)
    OPTN003F: X
    OPTN003A: X
    OPTN003I: X(40)
    OPTN004L: S9(4)
    OPTN004F: X
    OPTN004A: X
    OPTN004I: X(40)
    OPTN005L: S9(4)
    OPTN005F: X
    OPTN005A: X
    OPTN005I: X(40)
    OPTN006L: S9(4)
    OPTN006F: X
    OPTN006A: X
    OPTN006I: X(40)
    OPTN007L: S9(4)
    OPTN007F: X
    OPTN007A: X
    OPTN007I: X(40)
    OPTN008L: S9(4)
    OPTN008F: X
    OPTN008A: X
    OPTN008I: X(40)
    OPTN009L: S9(4)
    OPTN009F: X
    OPTN009A: X
    OPTN009I: X(40)
    OPTN010L: S9(4)
    OPTN010F: X
    OPTN010A: X
    OPTN010I: X(40)
    OPTN011L: S9(4)
    OPTN011F: X
    OPTN011A: X
    OPTN011I: X(40)
    OPTN012L: S9(4)
    OPTN012F: X
    OPTN012A: X
    OPTN012I: X(40)
    OPTIONL: S9(4)
    OPTIONF: X
    OPTIONA: X
    OPTIONI: X(2)
    ERRMSGL: S9(4)
    ERRMSGF: X
    ERRMSGA: X
    ERRMSGI: X(78)
}

class COADM1AO {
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
    OPTN001C: X
    OPTN001P: X
    OPTN001H: X
    OPTN001V: X
    OPTN001O: X(40)
    OPTN002C: X
    OPTN002P: X
    OPTN002H: X
    OPTN002V: X
    OPTN002O: X(40)
    OPTN003C: X
    OPTN003P: X
    OPTN003H: X
    OPTN003V: X
    OPTN003O: X(40)
    OPTN004C: X
    OPTN004P: X
    OPTN004H: X
    OPTN004V: X
    OPTN004O: X(40)
    OPTN005C: X
    OPTN005P: X
    OPTN005H: X
    OPTN005V: X
    OPTN005O: X(40)
    OPTN006C: X
    OPTN006P: X
    OPTN006H: X
    OPTN006V: X
    OPTN006O: X(40)
    OPTN007C: X
    OPTN007P: X
    OPTN007H: X
    OPTN007V: X
    OPTN007O: X(40)
    OPTN008C: X
    OPTN008P: X
    OPTN008H: X
    OPTN008V: X
    OPTN008O: X(40)
    OPTN009C: X
    OPTN009P: X
    OPTN009H: X
    OPTN009V: X
    OPTN009O: X(40)
    OPTN010C: X
    OPTN010P: X
    OPTN010H: X
    OPTN010V: X
    OPTN010O: X(40)
    OPTN011C: X
    OPTN011P: X
    OPTN011H: X
    OPTN011V: X
    OPTN011O: X(40)
    OPTN012C: X
    OPTN012P: X
    OPTN012H: X
    OPTN012V: X
    OPTN012O: X(40)
    OPTIONC: X
    OPTIONP: X
    OPTIONH: X
    OPTIONV: X
    OPTIONO: X(2)
    ERRMSGC: X
    ERRMSGP: X
    ERRMSGH: X
    ERRMSGV: X
    ERRMSGO: X(78)
}
```


 

 

 