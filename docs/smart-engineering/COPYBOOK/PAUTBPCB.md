# PAUTBPCB
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>PAUTBPCB.CPY:1-26</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de controle PCB (Program Communication Block) para a base de dados IMS PAUT, utilizada na comunicação entre programas COBOL e o gerenciador de banco de dados IMS. Define os campos necessários para rastreamento de status, opções de processamento e informações de segmentos da hierarquia de dados de autenticação de usuários. Inclui campos para nome do banco de dados, nível de segmento, status da operação, opções de processamento e buffer de chaves para acesso aos registros.


 



## Diagrama
```mermaid
classDiagram
    class PAUTBPCB {
        +PAUT-DBDNAME: X(08)
        +PAUT-SEG-LEVEL: X(02)
        +PAUT-PCB-STATUS: X(02)
        +PAUT-PCB-PROCOPT: X(04)
        +PAUT-SEG-NAME: X(08)
        +PAUT-KEYFB-NAME: S9(05)COMP
        +PAUT-NUM-SENSEGS: S9(05)COMP
        +PAUT-KEYFB: X(255)
    }
```


 

 

 