# READCUST
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>READCUST.jcl:1-30</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que executa a leitura do arquivo VSAM de dados mestres de clientes (CUSTDATA.VSAM.KSDS) através do programa COBOL CBCUS01C. O job processa e exibe informações dos registros de clientes armazenados no sistema de gerenciamento de cartões de crédito, gerando relatórios de saída para análise e auditoria dos dados cadastrais.



  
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
          <code>CBCUS01C</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>CBCUS01C</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JobScheduler as "Job Scheduler"
    participant STEP05 as "STEP05 Execution"
    participant CBCUS01C as "CBCUS01C Program"
    participant CUSTFILE as "CUSTFILE VSAM"
    participant SYSOUT as "SYSOUT"
    
    JobScheduler->>STEP05: Execute PGM=CBCUS01C
    STEP05->>CBCUS01C: Load from STEPLIB
    CBCUS01C->>CUSTFILE: Read Customer Data
    CUSTFILE-->>CBCUS01C: Return Records
    CBCUS01C->>SYSOUT: Write Output
    SYSOUT-->>STEP05: Output Complete
    STEP05-->>JobScheduler: Job Complete
```



## Referências
<div class="badges">

  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>

  <a href="/PROGRAM/CBCUS01C" class="badge">CBCUS01C</a>
 
</div>
 

 

 