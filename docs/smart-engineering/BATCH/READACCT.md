# READACCT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>READACCT.jcl:1-50</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este job batch executa um programa que lê o arquivo VSAM master de contas (CBACT01C) e gera três arquivos de saída em formatos distintos para processamento subsequente. O fluxo inicia com uma etapa de pré-limpeza que deleta arquivos de saída anteriores, seguida pela execução do programa principal que extrai dados da base de contas e os escreve em três datasets: um arquivo sequencial compactado (PSCOMP), um arquivo com estrutura de array (ARRYPS) e um arquivo de comprimento variável (VBPS), cada um com suas especificações de registro e bloco apropriadas.



  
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
        <td>PREDEL</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEFBR14</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP05</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>CBACT01C</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IEFBR14</code></li>
      
    <li><code>CBACT01C</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JobScheduler as "Job Scheduler"
    participant PREDEL as "PREDEL Step"
    participant IEFBR14 as "IEFBR14 Program"
    participant STEP05 as "STEP05 Step"
    participant CBACT01C as "CBACT01C Program"
    participant ACCTFILE as "ACCTFILE VSAM"
    participant OUTFILE as "OUTFILE PS"
    participant ARRYFILE as "ARRYFILE PS"
    participant VBRCFILE as "VBRCFILE PS"
    
    JobScheduler->>PREDEL: Execute PREDEL step
    PREDEL->>IEFBR14: Run IEFBR14 program
    IEFBR14->>OUTFILE: Delete PSCOMP dataset
    IEFBR14->>ARRYFILE: Delete ARRYPS dataset
    IEFBR14->>VBRCFILE: Delete VBPS dataset
    IEFBR14-->>PREDEL: Deletion complete
    PREDEL-->>JobScheduler: PREDEL step complete
    
    JobScheduler->>STEP05: Execute STEP05 step
    STEP05->>CBACT01C: Run CBACT01C program
    CBACT01C->>ACCTFILE: Read account master VSAM
    ACCTFILE-->>CBACT01C: Account records
    CBACT01C->>OUTFILE: Write to PSCOMP
    CBACT01C->>ARRYFILE: Write to ARRYPS
    CBACT01C->>VBRCFILE: Write to VBPS
    CBACT01C-->>STEP05: Processing complete
    STEP05-->>JobScheduler: STEP05 step complete
```



## Referências
<div class="badges">

  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>
 
</div>
 

 

 