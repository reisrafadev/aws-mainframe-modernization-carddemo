# COBSWAIT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>PROGRAM</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COBSWAIT.cbl:1-41</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>COBOL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa utilitário que implementa uma pausa na execução do sistema, aceitando um parâmetro de tempo em centissegundos via SYSIN e invocando a rotina MVSWAIT para efetuar o delay solicitado. Utilizado em fluxos de processamento batch para sincronização temporal entre operações.


 



## Diagrama
```mermaid
sequenceDiagram
    participant COBSWAIT as "COBSWAIT Program"
    participant SYSIN as "SYSIN"
    participant MVSWAIT as "MVSWAIT"
    
    COBSWAIT->>SYSIN: ACCEPT PARM-VALUE
    SYSIN-->>COBSWAIT: Return PARM-VALUE
    COBSWAIT->>COBSWAIT: MOVE PARM-VALUE to MVSWAIT-TIME
    COBSWAIT->>MVSWAIT: CALL MVSWAIT with MVSWAIT-TIME
    MVSWAIT-->>COBSWAIT: Return from CALL
    COBSWAIT->>COBSWAIT: STOP RUN
```


 



## Divisão





 
 
 
 





 

## ENVIRONMENT
 



 
### INPUT-OUTPUT SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBSWAIT.cbl:24-24</code></span>
</div>
Seção de configuração de entrada e saída que define os arquivos e dispositivos utilizados pelo programa, estabelecendo a conexão entre os recursos lógicos do COBOL e os arquivos físicos do sistema operacional mainframe.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```
INPUT-OUTPUT SECTION.                                            00030000
```

</details>
 
 
 
 





 

## DATA
 



 
### WORKING-STORAGE SECTION
<div class="badges">
  <span class="badge"><strong>Fonte</strong>: <code>COBSWAIT.cbl:26-31</code></span>
</div>
Seção de armazenamento de dados de trabalho que define variáveis utilizadas durante a execução do programa. Contém o tempo de espera para operações de sincronização (MVSWAIT-TIME) e um parâmetro de entrada genérico (PARM-VALUE) usado para controlar o comportamento da aplicação de gerenciamento de cartões de crédito.

<details>
<summary><i data-lucide="code-2"></i> Ver Código Fonte</summary>

```


       WORKING-STORAGE SECTION.
      *-----------------------------------------------------------------
       01 MVSWAIT-TIME                    PIC 9(8) COMP.
       01 PARM-VALUE                      PIC X(8).
```

</details>
 
 
 
 





 
 
 
 
 
 
 

 