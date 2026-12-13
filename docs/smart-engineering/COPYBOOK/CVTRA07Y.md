# CVTRA07Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CVTRA07Y.cpy:1-73</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados para formatação de relatório de transações diárias, contendo definições de cabeçalhos, linhas de detalhe de transações e totalizações (por página, por conta e geral). Inclui campos para identificação de transação, conta, tipo e categoria de transação, fonte e valor, com formatação específica para apresentação em relatório.


 



## Diagrama
```mermaid
classDiagram
    class REPORT_NAME_HEADER {
        REPT_SHORT_NAME: X(38)
        REPT_LONG_NAME: X(41)
        REPT_DATE_HEADER: X(12)
        REPT_START_DATE: X(10)
        REPT_END_DATE: X(10)
    }

    class TRANSACTION_DETAIL_REPORT {
        TRAN_REPORT_TRANS_ID: X(16)
        TRAN_REPORT_ACCOUNT_ID: X(11)
        TRAN_REPORT_TYPE_CD: X(02)
        TRAN_REPORT_TYPE_DESC: X(15)
        TRAN_REPORT_CAT_CD: 9(04)
        TRAN_REPORT_CAT_DESC: X(29)
        TRAN_REPORT_SOURCE: X(10)
        TRAN_REPORT_AMT: -ZZZ,ZZZ,ZZZ.ZZ
    }

    class TRANSACTION_HEADER_1 {
    }

    class TRANSACTION_HEADER_2 {
    }

    class REPORT_PAGE_TOTALS {
        REPT_PAGE_TOTAL: +ZZZ,ZZZ,ZZZ.ZZ
    }

    class REPORT_ACCOUNT_TOTALS {
        REPT_ACCOUNT_TOTAL: +ZZZ,ZZZ,ZZZ.ZZ
    }

    class REPORT_GRAND_TOTALS {
        REPT_GRAND_TOTAL: +ZZZ,ZZZ,ZZZ.ZZ
    }
```


 

 

 