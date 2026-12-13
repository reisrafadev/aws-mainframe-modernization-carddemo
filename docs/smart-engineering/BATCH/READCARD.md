# READCARD
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>READCARD.jcl:1-31</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que executa o programa CBACT02C para ler e processar o arquivo VSAM KSDS (Keyed Sequential Data Set) contendo os dados mestres de cartões de crédito. O job aloca os datasets necessários, incluindo a biblioteca de load do programa e o arquivo de dados de cartões, direcionando a saída para o spool do sistema para relatório e auditoria.



  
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
        <td>STEP05</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>CBACT02C</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>CBACT02C</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JobScheduler as "Job Scheduler"
    participant STEP05 as "STEP05 EXEC PGM=CBACT02C"
    participant STEPLIB as "STEPLIB"
    participant CARDFILE as "CARDFILE VSAM"
    participant SYSOUT as "SYSOUT"
    
    JobScheduler->>STEP05: Execute READCARD job
    STEP05->>STEPLIB: Load program from AWS.M2.CARDDEMO.LOADLIB
    STEPLIB-->>STEP05: Program loaded
    STEP05->>CARDFILE: Read from AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS
    CARDFILE-->>STEP05: Card data returned
    STEP05->>SYSOUT: Write output
    SYSOUT-->>STEP05: Output written
    STEP05-->>JobScheduler: Job complete
```



## Referências
<div class="badges">

  <a href="/PROGRAM/CBACT02C" class="badge">CBACT02C</a>

  <a href="/BATCH/CARDFILE" class="badge">CARDFILE</a>
 
</div>
 

 

 