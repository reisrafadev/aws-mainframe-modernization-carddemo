# CSDAT01Y
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSDAT01Y.cpy:1-58</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de dados para armazenamento e formatação de informações de data e hora. Define campos para capturar a data e hora atual em múltiplos formatos (numérico, formatado com separadores e timestamp ISO 8601), permitindo que programas COBOL acessem e manipulem componentes individuais de data e hora (ano, mês, dia, horas, minutos, segundos e milissegundos) de forma padronizada.


 



## Diagrama
```mermaid
classDiagram
    class CSDAT01Y {
        +WS-DATE-TIME
        +WS-CURDATE-DATA
        +WS-CURDATE
        +WS-CURDATE-YEAR: PIC 9(04)
        +WS-CURDATE-MONTH: PIC 9(02)
        +WS-CURDATE-DAY: PIC 9(02)
        +WS-CURDATE-N: PIC 9(08)
        +WS-CURTIME
        +WS-CURTIME-HOURS: PIC 9(02)
        +WS-CURTIME-MINUTE: PIC 9(02)
        +WS-CURTIME-SECOND: PIC 9(02)
        +WS-CURTIME-MILSEC: PIC 9(02)
        +WS-CURTIME-N: PIC 9(08)
        +WS-CURDATE-MM-DD-YY
        +WS-CURDATE-MM: PIC 9(02)
        +WS-CURDATE-DD: PIC 9(02)
        +WS-CURDATE-YY: PIC 9(02)
        +WS-CURTIME-HH-MM-SS
        +WS-CURTIME-HH: PIC 9(02)
        +WS-CURTIME-MM: PIC 9(02)
        +WS-CURTIME-SS: PIC 9(02)
        +WS-TIMESTAMP
        +WS-TIMESTAMP-DT-YYYY: PIC 9(04)
        +WS-TIMESTAMP-DT-MM: PIC 9(02)
        +WS-TIMESTAMP-DT-DD: PIC 9(02)
        +WS-TIMESTAMP-TM-HH: PIC 9(02)
        +WS-TIMESTAMP-TM-MM: PIC 9(02)
        +WS-TIMESTAMP-TM-SS: PIC 9(02)
        +WS-TIMESTAMP-TM-MS6: PIC 9(06)
    }
```


 

 

 