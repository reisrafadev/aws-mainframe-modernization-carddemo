# CIPAUDTY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CIPAUDTY.cpy:1-54</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados IMS que define os detalhes de autorizações de cartão de crédito pendentes, incluindo informações de chave de autorização (data e hora), dados da transação (número do cartão, valor, tipo de autorização), informações do comerciante (ID, nome, localização) e status de correspondência com transações. Contém campos de controle para rastreamento de fraude, códigos de resposta de autorização e identificadores de processamento necessários para gerenciar o ciclo de vida das autorizações pendentes no sistema de cartão de crédito.


 



## Diagrama
```mermaid
classDiagram
    class CIPAUDTY {
        PA-AUTHORIZATION-KEY
        PA-AUTH-DATE-9C: S9(05) COMP-3
        PA-AUTH-TIME-9C: S9(09) COMP-3
        PA-AUTH-ORIG-DATE: X(06)
        PA-AUTH-ORIG-TIME: X(06)
        PA-CARD-NUM: X(16)
        PA-AUTH-TYPE: X(04)
        PA-CARD-EXPIRY-DATE: X(04)
        PA-MESSAGE-TYPE: X(06)
        PA-MESSAGE-SOURCE: X(06)
        PA-AUTH-ID-CODE: X(06)
        PA-AUTH-RESP-CODE: X(02)
        PA-AUTH-RESP-REASON: X(04)
        PA-PROCESSING-CODE: 9(06)
        PA-TRANSACTION-AMT: S9(10)V99 COMP-3
        PA-APPROVED-AMT: S9(10)V99 COMP-3
        PA-MERCHANT-CATAGORY-CODE: X(04)
        PA-ACQR-COUNTRY-CODE: X(03)
        PA-POS-ENTRY-MODE: 9(02)
        PA-MERCHANT-ID: X(15)
        PA-MERCHANT-NAME: X(22)
        PA-MERCHANT-CITY: X(13)
        PA-MERCHANT-STATE: X(02)
        PA-MERCHANT-ZIP: X(09)
        PA-TRANSACTION-ID: X(15)
        PA-MATCH-STATUS: X(01)
        PA-AUTH-FRAUD: X(01)
        PA-FRAUD-RPT-DATE: X(08)
    }
```


 

 

 