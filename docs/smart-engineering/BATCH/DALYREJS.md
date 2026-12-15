# DALYREJS
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>DALYREJS.jcl:1-32</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Batch job que define um Generation Data Group (GDG) para armazenar arquivos de rejeições diárias do sistema de cartão de crédito. Utiliza o utilitário IDCAMS para criar a estrutura de dados com limite de 5 gerações, permitindo o controle automático de versões históricas de rejeições de transações com limpeza automática de gerações antigas.



  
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
    participant Job as "DALYREJS Job"
    participant IDCAMS as "IDCAMS"
    participant GDG as "Generation Data Group"
    
    Job->>IDCAMS: Execute PGM=IDCAMS
    IDCAMS->>GDG: DEFINE GENERATIONDATAGROUP
    GDG->>GDG: Set NAME AWS.M2.CARDDEMO.DALYREJS
    GDG->>GDG: Set LIMIT 5
    GDG->>GDG: Set SCRATCH
    IDCAMS-->>Job: Execution Complete
```


 

 

 