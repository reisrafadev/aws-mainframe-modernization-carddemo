# CODATECN
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CODATECN.cpy:1-52</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados para conversão e formatação de datas em diferentes formatos. Define campos de entrada para aceitar datas nos formatos YYYYMMDD ou YYYY-MM-DD, com campos de saída correspondentes para converter entre esses formatos. Inclui um campo de mensagem de erro para reportar problemas durante o processamento da conversão.


 



## Diagrama
```mermaid
classDiagram
    class CODATECN_REC {
        CODATECN_IN_REC
        CODATECN_OUT_REC
        CODATECN_ERROR_MSG: X(38)
    }
    
    class CODATECN_IN_REC {
        CODATECN_TYPE: X
        CODATECN_INP_DATE: X(20)
        CODATECN_1INP
        CODATECN_2INP
    }
    
    class CODATECN_1INP {
        CODATECN_1YYYY: XXXX
        CODATECN_1MM: XX
        CODATECN_1DD: XX
        CODATECN_1FIL: X(12)
    }
    
    class CODATECN_2INP {
        CODATECN_1O_YYYY: XXXX
        CODATECN_1I_S1: X
        CODATECN_1MM: XX
        CODATECN_1I_S2: X
        CODATECN_2YY: XX
        CODATECN_2FIL: X(10)
    }
    
    class CODATECN_OUT_REC {
        CODATECN_OUTTYPE: X
        CODATECN_0UT_DATE: X(20)
        CODATECN_1OUT
        CODATECN_2OUT
    }
    
    class CODATECN_1OUT {
        CODATECN_1O_YYYY: XXXX
        CODATECN_1O_S1: X
        CODATECN_1O_MM: XX
        CODATECN_1O_S2: X
        CODATECN_1O_DD: XX
        CODATECN_1OFIl: X(10)
    }
    
    class CODATECN_2OUT {
        CODATECN_2O_YYYY: XXXX
        CODATECN_2O_MM: XX
        CODATECN_2O_DD: XX
        CODATECN_2OFIl: X(12)
    }
    
    CODATECN_REC *-- CODATECN_IN_REC
    CODATECN_REC *-- CODATECN_OUT_REC
    CODATECN_IN_REC *-- CODATECN_1INP
    CODATECN_IN_REC *-- CODATECN_2INP
    CODATECN_OUT_REC *-- CODATECN_1OUT
    CODATECN_OUT_REC *-- CODATECN_2OUT
```


 

 

 