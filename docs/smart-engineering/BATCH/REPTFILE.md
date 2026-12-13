# REPTFILE
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>REPTFILE.jcl:1-32</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Define um Generational Data Group (GDG) para armazenar arquivos de relatório de transações do sistema CardDemo, mantendo um histórico de até 10 gerações. Este job utiliza o IDCAMS para criar a estrutura de dados que será utilizada pelos processos batch de geração de relatórios, permitindo rastreabilidade e retenção de dados históricos de transações de cartão de crédito.



  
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
    participant Job as "REPTFILE Job"
    participant IDCAMS as "IDCAMS Program"
    participant GDG as "Generation Data Group"
    
    Job->>IDCAMS: Execute PGM=IDCAMS
    IDCAMS->>GDG: DEFINE GENERATIONDATAGROUP
    GDG->>GDG: NAME=AWS.M2.CARDDEMO.TRANREPT
    GDG->>GDG: LIMIT=10
    IDCAMS-->>Job: Execution Complete
```



## Referências
<div class="badges">

  <a href="/BATCH/TRANREPT" class="badge">TRANREPT</a>
 
</div>
 

 

 