# CVEXPORT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVEXPORT.cpy:1-103</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Define a estrutura de layout para registros de exportação multi-tipo em arquivo sequencial, utilizado na migração de dados de filiais do sistema de gerenciamento de cartões de crédito. O copybook implementa uma estratégia de otimização de armazenamento com campos numéricos em COMP/COMP-3, utilizando REDEFINES para acomodar cinco tipos de registros distintos (cliente, conta, transação, referência cruzada de cartão e cartão) dentro de um espaço fixo de 500 bytes. Cada tipo de registro é identificado por um código no campo EXPORT-REC-TYPE e contém informações específicas do domínio, como dados demográficos de clientes, saldos de contas, detalhes de transações e informações de cartões, facilitando a exportação consolidada de dados para plataformas modernizadas.


 



## Diagrama
```mermaid
classDiagram
    class EXPORT_RECORD {
        +EXPORT_REC_TYPE: X(1)
        +EXPORT_TIMESTAMP: X(26)
        +EXPORT_SEQUENCE_NUM: 9(9) COMP
        +EXPORT_BRANCH_ID: X(4)
        +EXPORT_REGION_CODE: X(5)
        +EXPORT_RECORD_DATA: X(460)
    }

    class EXPORT_TIMESTAMP_R {
        +EXPORT_DATE: X(10)
        +EXPORT_DATE_TIME_SEP: X(1)
        +EXPORT_TIME: X(15)
    }

    class EXPORT_CUSTOMER_DATA {
        +EXP_CUST_ID: 9(09) COMP
        +EXP_CUST_FIRST_NAME: X(25)
        +EXP_CUST_MIDDLE_NAME: X(25)
        +EXP_CUST_LAST_NAME: X(25)
        +EXP_CUST_ADDR_STATE_CD: X(02)
        +EXP_CUST_ADDR_COUNTRY_CD: X(03)
        +EXP_CUST_ADDR_ZIP: X(10)
        +EXP_CUST_SSN: 9(09)
        +EXP_CUST_GOVT_ISSUED_ID: X(20)
        +EXP_CUST_DOB_YYYY_MM_DD: X(10)
        +EXP_CUST_EFT_ACCOUNT_ID: X(10)
        +EXP_CUST_PRI_CARD_HOLDER_IND: X(01)
        +EXP_CUST_FICO_CREDIT_SCORE: 9(03) COMP-3
    }

    class EXPORT_ACCOUNT_DATA {
        +EXP_ACCT_ID: 9(11)
        +EXP_ACCT_ACTIVE_STATUS: X(01)
        +EXP_ACCT_CURR_BAL: S9(10)V99 COMP-3
        +EXP_ACCT_CREDIT_LIMIT: S9(10)V99
        +EXP_ACCT_CASH_CREDIT_LIMIT: S9(10)V99 COMP-3
        +EXP_ACCT_OPEN_DATE: X(10)
        +EXP_ACCT_EXPIRAION_DATE: X(10)
        +EXP_ACCT_REISSUE_DATE: X(10)
        +EXP_ACCT_CURR_CYC_CREDIT: S9(10)V99
        +EXP_ACCT_CURR_CYC_DEBIT: S9(10)V99 COMP
        +EXP_ACCT_ADDR_ZIP: X(10)
        +EXP_ACCT_GROUP_ID: X(10)
    }

    class EXPORT_TRANSACTION_DATA {
        +EXP_TRAN_ID: X(16)
        +EXP_TRAN_TYPE_CD: X(02)
        +EXP_TRAN_CAT_CD: 9(04)
        +EXP_TRAN_SOURCE: X(10)
        +EXP_TRAN_DESC: X(100)
        +EXP_TRAN_AMT: S9(09)V99 COMP-3
        +EXP_TRAN_MERCHANT_ID: 9(09) COMP
        +EXP_TRAN_MERCHANT_NAME: X(50)
        +EXP_TRAN_MERCHANT_CITY: X(50)
        +EXP_TRAN_MERCHANT_ZIP: X(10)
        +EXP_TRAN_CARD_NUM: X(16)
        +EXP_TRAN_ORIG_TS: X(26)
        +EXP_TRAN_PROC_TS: X(26)
    }

    class EXPORT_CARD_XREF_DATA {
        +EXP_XREF_CARD_NUM: X(16)
        +EXP_XREF_CUST_ID: 9(09)
        +EXP_XREF_ACCT_ID: 9(11) COMP
    }

    class EXPORT_CARD_DATA {
        +EXP_CARD_NUM: X(16)
        +EXP_CARD_ACCT_ID: 9(11) COMP
        +EXP_CARD_CVV_CD: 9(03) COMP
        +EXP_CARD_EMBOSSED_NAME: X(50)
        +EXP_CARD_EXPIRAION_DATE: X(10)
        +EXP_CARD_ACTIVE_STATUS: X(01)
    }

    EXPORT_RECORD *-- EXPORT_TIMESTAMP_R
    EXPORT_RECORD *-- EXPORT_CUSTOMER_DATA
    EXPORT_RECORD *-- EXPORT_ACCOUNT_DATA
    EXPORT_RECORD *-- EXPORT_TRANSACTION_DATA
    EXPORT_RECORD *-- EXPORT_CARD_XREF_DATA
    EXPORT_RECORD *-- EXPORT_CARD_DATA
```



## Referências
<div class="badges">

  <a href="/COPYBOOK/CVACT03Y" class="badge">CVACT03Y</a>

  <a href="/COPYBOOK/CVACT02Y" class="badge">CVACT02Y</a>

  <a href="/COPYBOOK/CVCUS01Y" class="badge">CVCUS01Y</a>

  <a href="/COPYBOOK/CVTRA05Y" class="badge">CVTRA05Y</a>

  <a href="/COPYBOOK/CVACT01Y" class="badge">CVACT01Y</a>
 
</div>
 

 

 