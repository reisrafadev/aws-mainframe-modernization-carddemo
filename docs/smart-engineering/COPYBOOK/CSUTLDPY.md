# CSUTLDPY
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CSUTLDPY.cpy:1-375</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Copybook de procedimentos para validação de datas em formato CCYYMMDD. Fornece parágrafos reutilizáveis que executam validações progressivas: verificação de ano (incluindo século válido entre 19 e 20), mês (1-12), dia (1-31 com consideração de meses com diferentes quantidades de dias e anos bissextos), e validações de combinações data-mês-ano. Inclui verificação de data de nascimento para garantir que não seja futura e utiliza serviços LE (Language Environment) através da chamada CSUTLDTC para validação final da data. Retorna mensagens de erro descritivas quando validações falham, permitindo reutilização consistente da lógica de edição de datas em múltiplos programas.


 



## Diagrama
```mermaid
classDiagram
    class CSUTLDPY {
        +EDIT-DATE-CCYYMMDD()
        +EDIT-YEAR-CCYY()
        +EDIT-MONTH()
        +EDIT-DAY()
        +EDIT-DAY-MONTH-YEAR()
        +EDIT-DATE-LE()
        +EDIT-DATE-OF-BIRTH()
    }
```



## Referências
<div class="badges">

  <a href="/PROGRAM/CSUTLDTC" class="badge">CSUTLDTC</a>
 
</div>
 

 

 