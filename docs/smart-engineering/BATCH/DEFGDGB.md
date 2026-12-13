# DEFGDGB
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>DEFGDGB.jcl:1-63</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que define as bases de Geração de Dados (GDG) necessárias para o projeto CardDemo, utilizando o utilitário IDCAMS. Cria seis GDG bases com limite de 5 gerações cada, configuradas para descarte automático (SCRATCH), incluindo bases para backup de transações, dados diários, relatórios de transações, backup de tabelas de saldo, transações do sistema e dados combinados de transações. O job trata erros de definição duplicada (LASTCC=12) permitindo execuções repetidas sem falhas.



  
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
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IDCAMS</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "DEFGDGB Job"
    participant IDCAMS as "IDCAMS Program"
    participant SYSIN as "SYSIN Input"
    
    Job->>IDCAMS: Execute PGM=IDCAMS
    IDCAMS->>SYSIN: Read commands
    SYSIN->>IDCAMS: DEFINE AWS.M2.CARDDEMO.TRANSACT.BKUP
    IDCAMS->>IDCAMS: Check LASTCC
    IDCAMS->>IDCAMS: SET MAXCC=0 if LASTCC=12
    SYSIN->>IDCAMS: DEFINE AWS.M2.CARDDEMO.TRANSACT.DALY
    IDCAMS->>IDCAMS: Check LASTCC
    IDCAMS->>IDCAMS: SET MAXCC=0 if LASTCC=12
    SYSIN->>IDCAMS: DEFINE AWS.M2.CARDDEMO.TRANREPT
    IDCAMS->>IDCAMS: Check LASTCC
    IDCAMS->>IDCAMS: SET MAXCC=0 if LASTCC=12
    SYSIN->>IDCAMS: DEFINE AWS.M2.CARDDEMO.TCATBALF.BKUP
    IDCAMS->>IDCAMS: Check LASTCC
    IDCAMS->>IDCAMS: SET MAXCC=0 if LASTCC=12
    SYSIN->>IDCAMS: DEFINE AWS.M2.CARDDEMO.SYSTRAN
    IDCAMS->>IDCAMS: Check LASTCC
    IDCAMS->>IDCAMS: SET MAXCC=0 if LASTCC=12
    SYSIN->>IDCAMS: DEFINE AWS.M2.CARDDEMO.TRANSACT.COMBINED
    IDCAMS->>IDCAMS: Check LASTCC
    IDCAMS->>IDCAMS: SET MAXCC=0 if LASTCC=12
    IDCAMS-->>Job: Complete
```



## Referências
<div class="badges">

  <a href="/BATCH/TRANREPT" class="badge">TRANREPT</a>

  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>
 
</div>
 

 

 