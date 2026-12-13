# WAITSTEP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>WAITSTEP.jcl:1-27</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este job batch executa um programa de espera (COBSWAIT) que pausa a execução por um período de tempo especificado em centissegundos, permitindo sincronização e controle de fluxo entre etapas de processamento em jobs sequenciais. O tempo de espera é configurável através do SYSIN, neste caso definido para 36 segundos, sendo útil em cenários de orquestração de processos e testes de modernização de aplicações mainframe.



  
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
        <td>WAIT</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>COBSWAIT</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>COBSWAIT</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JobScheduler as "Job Scheduler"
    participant WaitStep as "WAITSTEP Job"
    participant COBSWAIT as "COBSWAIT Program"
    participant STEPLIB as "STEPLIB Library"
    
    JobScheduler->>WaitStep: Execute WAITSTEP Job
    WaitStep->>STEPLIB: Load COBSWAIT from AWS.M2.CARDDEMO.LOADLIB
    STEPLIB-->>WaitStep: Return COBSWAIT Program
    WaitStep->>COBSWAIT: Execute with PARM 00003600
    COBSWAIT->>COBSWAIT: Wait 36 seconds in centiseconds
    COBSWAIT-->>WaitStep: Wait complete
    WaitStep-->>JobScheduler: Job completed
```



## Referências
<div class="badges">

  <a href="/PROGRAM/COBSWAIT" class="badge">COBSWAIT</a>
 
</div>
 

 

 