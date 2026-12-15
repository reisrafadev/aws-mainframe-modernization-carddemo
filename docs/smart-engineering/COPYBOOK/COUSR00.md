# COUSR00
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COUSR00.CPY:1-728</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados MAP (mapa de tela) para a interface de usuário de listagem de usuários do sistema CardDemo. Define os campos de entrada e saída para uma tela que exibe até 10 registros de usuários com informações como ID, nome e tipo de usuário, além de campos de cabeçalho como data, hora, número de página e mensagens de erro. Utiliza a convenção CICS com sufixos de comprimento (L), atributo (F/A), e dados (I/O) para cada campo, permitindo comunicação entre o programa COBOL e o terminal.


 



## Diagrama
```mermaid
classDiagram
class COUSR0AI {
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
    PAGENUML: S9(4)
    PAGENUMF: X
    PAGENUMA: X
    PAGENUMI: X(8)
    USRIDINL: S9(4)
    USRIDINF: X
    USRIDINA: X
    USRIDINI: X(8)
    SEL0001L: S9(4)
    SEL0001F: X
    SEL0001A: X
    SEL0001I: X(1)
    USRID01L: S9(4)
    USRID01F: X
    USRID01A: X
    USRID01I: X(8)
    FNAME01L: S9(4)
    FNAME01F: X
    FNAME01A: X
    FNAME01I: X(20)
    LNAME01L: S9(4)
    LNAME01F: X
    LNAME01A: X
    LNAME01I: X(20)
    UTYPE01L: S9(4)
    UTYPE01F: X
    UTYPE01A: X
    UTYPE01I: X(1)
    SEL0002L: S9(4)
    SEL0002F: X
    SEL0002A: X
    SEL0002I: X(1)
    USRID02L: S9(4)
    USRID02F: X
    USRID02A: X
    USRID02I: X(8)
    FNAME02L: S9(4)
    FNAME02F: X
    FNAME02A: X
    FNAME02I: X(20)
    LNAME02L: S9(4)
    LNAME02F: X
    LNAME02A: X
    LNAME02I: X(20)
    UTYPE02L: S9(4)
    UTYPE02F: X
    UTYPE02A: X
    UTYPE02I: X(1)
    SEL0003L: S9(4)
    SEL0003F: X
    SEL0003A: X
    SEL0003I: X(1)
    USRID03L: S9(4)
    USRID03F: X
    USRID03A: X
    USRID03I: X(8)
    FNAME03L: S9(4)
    FNAME03F: X
    FNAME03A: X
    FNAME03I: X(20)
    LNAME03L: S9(4)
    LNAME03F: X
    LNAME03A: X
    LNAME03I: X(20)
    UTYPE03L: S9(4)
    UTYPE03F: X
    UTYPE03A: X
    UTYPE03I: X(1)
    SEL0004L: S9(4)
    SEL0004F: X
    SEL0004A: X
    SEL0004I: X(1)
    USRID04L: S9(4)
    USRID04F: X
    USRID04A: X
    USRID04I: X(8)
    FNAME04L: S9(4)
    FNAME04F: X
    FNAME04A: X
    FNAME04I: X(20)
    LNAME04L: S9(4)
    LNAME04F: X
    LNAME04A: X
    LNAME04I: X(20)
    UTYPE04L: S9(4)
    UTYPE04F: X
    UTYPE04A: X
    UTYPE04I: X(1)
    SEL0005L: S9(4)
    SEL0005F: X
    SEL0005A: X
    SEL0005I: X(1)
    USRID05L: S9(4)
    USRID05F: X
    USRID05A: X
    USRID05I: X(8)
    FNAME05L: S9(4)
    FNAME05F: X
    FNAME05A: X
    FNAME05I: X(20)
    LNAME05L: S9(4)
    LNAME05F: X
    LNAME05A: X
    LNAME05I: X(20)
    UTYPE05L: S9(4)
    UTYPE05F: X
    UTYPE05A: X
    UTYPE05I: X(1)
    SEL0006L: S9(4)
    SEL0006F: X
    SEL0006A: X
    SEL0006I: X(1)
    USRID06L: S9(4)
    USRID06F: X
    USRID06A: X
    USRID06I: X(8)
    FNAME06L: S9(4)
    FNAME06F: X
    FNAME06A: X
    FNAME06I: X(20)
    LNAME06L: S9(4)
    LNAME06F: X
    LNAME06A: X
    LNAME06I: X(20)
    UTYPE06L: S9(4)
    UTYPE06F: X
    UTYPE06A: X
    UTYPE06I: X(1)
    SEL0007L: S9(4)
    SEL0007F: X
    SEL0007A: X
    SEL0007I: X(1)
    USRID07L: S9(4)
    USRID07F: X
    USRID07A: X
    USRID07I: X(8)
    FNAME07L: S9(4)
    FNAME07F: X
    FNAME07A: X
    FNAME07I: X(20)
    LNAME07L: S9(4)
    LNAME07F: X
    LNAME07A: X
    LNAME07I: X(20)
    UTYPE07L: S9(4)
    UTYPE07F: X
    UTYPE07A: X
    UTYPE07I: X(1)
    SEL0008L: S9(4)
    SEL0008F: X
    SEL0008A: X
    SEL0008I: X(1)
    USRID08L: S9(4)
    USRID08F: X
    USRID08A: X
    USRID08I: X(8)
    FNAME08L: S9(4)
    FNAME08F: X
    FNAME08A: X
    FNAME08I: X(20)
    LNAME08L: S9(4)
    LNAME08F: X
    LNAME08A: X
    LNAME08I: X(20)
    UTYPE08L: S9(4)
    UTYPE08F: X
    UTYPE08A: X
    UTYPE08I: X(1)
    SEL0009L: S9(4)
    SEL0009F: X
    SEL0009A: X
    SEL0009I: X(1)
    USRID09L: S9(4)
    USRID09F: X
    USRID09A: X
    USRID09I: X(8)
    FNAME09L: S9(4)
    FNAME09F: X
    FNAME09A: X
    FNAME09I: X(20)
    LNAME09L: S9(4)
    LNAME09F: X
    LNAME09A: X
    LNAME09I: X(20)
    UTYPE09L: S9(4)
    UTYPE09F: X
    UTYPE09A: X
    UTYPE09I: X(1)
    SEL0010L: S9(4)
    SEL0010F: X
    SEL0010A: X
    SEL0010I: X(1)
    USRID10L: S9(4)
    USRID10F: X
    USRID10A: X
    USRID10I: X(8)
    FNAME10L: S9(4)
    FNAME10F: X
    FNAME10A: X
    FNAME10I: X(20)
    LNAME10L: S9(4)
    LNAME10F: X
    LNAME10A: X
    LNAME10I: X(20)
    UTYPE10L: S9(4)
    UTYPE10F: X
    UTYPE10A: X
    UTYPE10I: X(1)
    ERRMSGL: S9(4)
    ERRMSGF: X
    ERRMSGA: X
    ERRMSGI: X(78)
}

class COUSR0AO {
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
}

COUSR0AO --|> COUSR0AI
```


 

 

 