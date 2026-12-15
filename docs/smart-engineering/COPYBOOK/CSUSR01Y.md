# CSUSR01Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSUSR01Y.cpy:1-26</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados que define os campos de informações de usuário para autenticação e gerenciamento de segurança no sistema de cartão de crédito. Contém identificação do usuário, dados pessoais (nome e sobrenome), credenciais de acesso (senha), tipo de usuário para controle de permissões e espaço reservado para futuras extensões.


 



## Diagrama
```mermaid
classDiagram
    class SECUSERDATA {
        +SECUSRID: X(08)
        +SECUSRFNAME: X(20)
        +SECUSRLNAME: X(20)
        +SECUSRPWD: X(08)
        +SECUSRTYPE: X(01)
        +SECUSRFILLER: X(23)
    }
```


 

 

 