# CIPAUSMY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CIPAUSMY.cpy:1-31</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados IMS que representa um segmento de resumo de autorizações pendentes para cartões de crédito. Contém informações consolidadas sobre a conta do cliente, incluindo identificadores, limites de crédito e saque, saldos disponíveis e estatísticas de transações autorizadas e recusadas. Utilizada para armazenar e processar dados de autorização em tempo real no sistema de gerenciamento de cartões de crédito.


 



## Diagrama
```mermaid
classDiagram
    class CIPAUSMY {
        PA-ACCT-ID: S9(11) COMP-3
        PA-CUST-ID: 9(09)
        PA-AUTH-STATUS: X(01)
        PA-ACCOUNT-STATUS: X(02) OCCURS 5
        PA-CREDIT-LIMIT: S9(09)V99 COMP-3
        PA-CASH-LIMIT: S9(09)V99 COMP-3
        PA-CREDIT-BALANCE: S9(09)V99 COMP-3
        PA-CASH-BALANCE: S9(09)V99 COMP-3
        PA-APPROVED-AUTH-CNT: S9(04) COMP
        PA-DECLINED-AUTH-CNT: S9(04) COMP
        PA-APPROVED-AUTH-AMT: S9(09)V99 COMP-3
        PA-DECLINED-AUTH-AMT: S9(09)V99 COMP-3
    }
```


 

 

 