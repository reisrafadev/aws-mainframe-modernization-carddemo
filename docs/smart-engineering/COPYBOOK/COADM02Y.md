# COADM02Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COADM02Y.cpy:1-62</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Define as opções de menu disponíveis no módulo administrativo do CardDemo, incluindo operações de gerenciamento de usuários (listagem, adição, atualização e exclusão) e manutenção de tipos de transação no Db2. A estrutura organiza cada opção com um número identificador, descrição e nome do programa COBOL correspondente para navegação e execução das funcionalidades administrativas.


 



## Diagrama
```mermaid
classDiagram
    class CARDDEMO_ADMIN_MENU_OPTIONS {
        +CDEMO_ADMIN_OPT_COUNT: PIC 9(02)
        +CDEMO_ADMIN_OPTIONS_DATA
        +CDEMO_ADMIN_OPTIONS
        +CDEMO_ADMIN_OPT: OCCURS 9 TIMES
    }
    
    class CDEMO_ADMIN_OPT {
        +CDEMO_ADMIN_OPT_NUM: PIC 9(02)
        +CDEMO_ADMIN_OPT_NAME: PIC X(35)
        +CDEMO_ADMIN_OPT_PGMNAME: PIC X(08)
    }
    
    CARDDEMO_ADMIN_MENU_OPTIONS *-- CDEMO_ADMIN_OPT
```



## Referências
<div class="badges">

  <a href="/PROGRAM/COUSR01C" class="badge">COUSR01C</a>

  <a href="/PROGRAM/COTRTUPC" class="badge">COTRTUPC</a>

  <a href="/PROGRAM/COTRTLIC" class="badge">COTRTLIC</a>

  <a href="/PROGRAM/COUSR02C" class="badge">COUSR02C</a>

  <a href="/PROGRAM/COUSR03C" class="badge">COUSR03C</a>

  <a href="/PROGRAM/COUSR00C" class="badge">COUSR00C</a>
 
</div>
 

 

 