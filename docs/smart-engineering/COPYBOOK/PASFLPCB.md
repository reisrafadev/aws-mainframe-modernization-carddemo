# PASFLPCB
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>COPYBOOK</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>PASFLPCB.CPY:1-26</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Estrutura de controle PCB (Program Communication Block) para acesso ao banco de dados IMS PASFL, contendo informações de configuração e status da conexão com o segmento de dados. Define os campos necessários para gerenciar operações de leitura/escrita no banco de dados hierárquico, incluindo nome do DBD, nível de segmento, opções de processamento e buffer de chaves para navegação na estrutura de dados.


 



## Diagrama
```mermaid
classDiagram
class PASFLPCB {
    PASFL-DBDNAME: X(08)
    PASFL-SEG-LEVEL: X(02)
    PASFL-PCB-STATUS: X(02)
    PASFL-PCB-PROCOPT: X(04)
    PASFL-SEG-NAME: X(08)
    PASFL-KEYFB-NAME: S9(05) COMP
    PASFL-NUM-SENSEGS: S9(05) COMP
    PASFL-KEYFB: X(100)
}
```


 

 

 