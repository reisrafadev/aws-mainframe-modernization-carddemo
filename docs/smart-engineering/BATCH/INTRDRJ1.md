# INTRDRJ1
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>INTRDRJ1.JCL:1-19</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job de inicialização que realiza duas operações principais: primeiro, cria um backup do dataset de teste FTP usando IDCAMS (REPRO), copiando dados de AWS.M2.CARDEMO.FTP.TEST para AWS.M2.CARDEMO.FTP.TEST.BKUP; em seguida, utiliza IEBGENER para ler o JCL armazenado em AWS.M2.CARDDEMO.JCL(INTRDRJ2) e o submete à fila INTRDR para execução subsequente. Este job funciona como um disparador de workflow, garantindo que backups sejam mantidos antes de processar a próxima etapa do fluxo de processamento em lote.



  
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
        <td>IDCAMS</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP01</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEBGENER</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IDCAMS</code></li>
      
    <li><code>IEBGENER</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "INTRDRJ1 Job"
    participant IDCAMS as "IDCAMS Step"
    participant IEBGENER as "IEBGENER Step"
    participant InputDS as "AWS.M2.CARDEMO.FTP.TEST"
    participant BackupDS as "AWS.M2.CARDEMO.FTP.TEST.BKUP"
    participant JCLLib as "AWS.M2.CARDDEMO.JCL"
    participant INTRDR as "INTRDR Queue"
    
    Job->>IDCAMS: Execute IDCAMS program
    IDCAMS->>InputDS: Read from input dataset
    InputDS-->>IDCAMS: Dataset records
    IDCAMS->>BackupDS: Write REPRO output
    BackupDS-->>IDCAMS: Backup complete
    IDCAMS-->>Job: IDCAMS step complete
    
    Job->>IEBGENER: Execute IEBGENER program
    IEBGENER->>JCLLib: Read INTRDRJ2 from library
    JCLLib-->>IEBGENER: JCL content
    IEBGENER->>INTRDR: Submit JCL to INTRDR
    INTRDR-->>IEBGENER: JCL queued
    IEBGENER-->>Job: IEBGENER step complete
    
    Job-->>Job: Job execution complete
```



## Referências
<div class="badges">

  <a href="/BATCH/INTRDRJ2" class="badge">INTRDRJ2</a>
 
</div>
 

 

 