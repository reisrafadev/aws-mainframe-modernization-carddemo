# COMEN02Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COMEN02Y.cpy:1-101</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook que define a estrutura de dados das opções do menu administrativo do CardDemo, contendo 11 opções de menu com seus respectivos números, descrições, nomes de programas COBOL associados e tipos de usuário permitidos. Cada entrada do menu mapeia uma funcionalidade do sistema (visualização e atualização de contas, cartões de crédito, transações, relatórios, pagamentos de faturas e autorizações pendentes) para seu programa correspondente, permitindo navegação centralizada pela interface administrativa.


 



## Diagrama
```mermaid
classDiagram
    class CARDDEMO_MAIN_MENU_OPTIONS {
        CDEMO_MENU_OPT_COUNT: PIC 9(02)
        CDEMO_MENU_OPTIONS_DATA: PIC X
        CDEMO_MENU_OPTIONS: CDEMO_MENU_OPT~12~
    }
    
    class CDEMO_MENU_OPT {
        CDEMO_MENU_OPT_NUM: PIC 9(02)
        CDEMO_MENU_OPT_NAME: PIC X(35)
        CDEMO_MENU_OPT_PGMNAME: PIC X(08)
        CDEMO_MENU_OPT_USRTYPE: PIC X(01)
    }
    
    CARDDEMO_MAIN_MENU_OPTIONS *-- CDEMO_MENU_OPT
```



## Referências
<div class="badges">

  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>

  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>

  <a href="/PROGRAM/COTRN02C" class="badge">COTRN02C</a>

  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>

  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>

  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>

  <a href="/PROGRAM/COCRDUPC" class="badge">COCRDUPC</a>

  <a href="/PROGRAM/COCRDLIC" class="badge">COCRDLIC</a>

  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>

  <a href="/PROGRAM/COCRDSLC" class="badge">COCRDSLC</a>

  <a href="/PROGRAM/COTRN01C" class="badge">COTRN01C</a>
 
</div>
 

 

 