# CSDB2RPY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSDB2RPY.cpy:1-89</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este copybook contém procedimentos comuns para interação com Db2, incluindo rotinas de validação de conectividade e tratamento de erros. A rotina **9998-PRIMING-QUERY** executa uma consulta de teste ao Db2 para verificar a disponibilidade da conexão, capturando o SQLCODE e acionando o tratamento de erros quando necessário. A rotina **9999-FORMAT-DB2-MESSAGE** formata mensagens de erro detalhadas utilizando a utility DSNTIAC, combinando informações de ação, código SQL e texto de erro formatado em uma mensagem consolidada para logging ou exibição ao usuário.


 



## Diagrama
```mermaid
classDiagram
    class CSDB2RPY {
        +WS-DUMMY-DB2-INT: INT
        +WS-DISP-SQLCODE: INT
        +WS-DB2-ERROR: BOOLEAN
        +WS-DB2-CURRENT-ACTION: STRING
        +WS-DSNTIAC-LRECL: INT
        +WS-DSNTIAC-FORMATTED: STRING
        +WS-DSNTIAC-ERR-CD: INT
        +WS-DSNTIAC-ERR-MSG: STRING
        +WS-DSNTIAC-FMTD-TEXT: STRING
        +WS-LONG-MSG: STRING
        +WS-RETURN-MSG: STRING
        +9998-PRIMING-QUERY()
        +9999-FORMAT-DB2-MESSAGE()
    }
```


 

 

 