# INTCALC
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>INTCALC.jcl:1-44</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que processa o arquivo de saldo de transações de cartões de crédito, calculando juros e taxas aplicáveis. Executa o programa CBACT04C que lê dados de múltiplas fontes VSAM (saldo de transações, referência cruzada de cartões, dados de contas e grupos de desconto) e gera um arquivo de transações consolidado com os cálculos de interesse e encargos aplicados ao período especificado.



  
## Ordem de Execução
<div class="execution-order">
  <table>
    <thead>
      <tr>
        <th>#</th>
        <th>Passo</th>
        <th>Tipo</th>
        <th>Programa/Procedimentos</th>
        <th>Condição</th>
      </tr>
    </thead>
    <tbody>
    
      <tr>
        <td>1</td>
        <td>STEP15</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>CBACT04C</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>CBACT04C</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "INTCALC Job"
    participant Program as "CBACT04C Program"
    participant TCATBALF as "TCATBALF Dataset"
    participant XREFFILE as "XREFFILE Dataset"
    participant ACCTFILE as "ACCTFILE Dataset"
    participant DISCGRP as "DISCGRP Dataset"
    participant TRANSACT as "TRANSACT Dataset"
    
    Job->>Program: Execute with parameter 2022071800
    Program->>TCATBALF: Read transaction balance file
    TCATBALF-->>Program: Return balance data
    Program->>XREFFILE: Read card cross reference
    XREFFILE-->>Program: Return cross reference data
    Program->>ACCTFILE: Read account data
    ACCTFILE-->>Program: Return account data
    Program->>DISCGRP: Read discount group data
    DISCGRP-->>Program: Return discount group data
    Program->>Program: Compute interest and fees
    Program->>TRANSACT: Write processed transactions
    TRANSACT-->>Program: Confirm write
    Program-->>Job: Complete execution
```



## Referências
<div class="badges">

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>

  <a href="/BATCH/DISCGRP" class="badge">DISCGRP</a>

  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
 
</div>
 

 

 