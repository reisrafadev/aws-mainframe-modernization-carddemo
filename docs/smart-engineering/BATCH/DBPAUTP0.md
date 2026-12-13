# DBPAUTP0
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>DBPAUTP0.jcl:1-47</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que realiza o unload (extração) de dados da base de dados IMS DBPAUTP0 para um dataset de saída. O job executa em duas etapas: primeiro deleta o dataset de saída existente utilizando IEFBR14, e em seguida invoca o utilitário DFSRRC00 do IMS para extrair os dados da base de dados DBPAUTP0, gerando um arquivo de saída com formato de registro variável (VB) que pode ser utilizado para fins de backup, migração ou análise de dados do sistema de gerenciamento de cartões de crédito.



  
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
        <td>STEPDEL</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEFBR14</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>UNLOAD</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>DFSRRC00</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IEFBR14</code></li>
      
    <li><code>DFSRRC00</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "DBPAUTP0 Job"
    participant STEPDEL as "STEPDEL Step"
    participant IEFBR14 as "IEFBR14 Program"
    participant UNLOAD as "UNLOAD Step"
    participant DFSRRC00 as "DFSRRC00 Program"
    participant IMS as "IMS System"
    participant Output as "Output Dataset"

    Job->>STEPDEL: Execute step
    STEPDEL->>IEFBR14: Execute PGM=IEFBR14
    IEFBR14->>Output: Delete AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0
    IEFBR14-->>STEPDEL: Complete
    STEPDEL-->>Job: Step complete

    Job->>UNLOAD: Execute step
    UNLOAD->>DFSRRC00: Execute PGM=DFSRRC00 with PARM=(ULU,DFSURGU0,DBPAUTP0)
    DFSRRC00->>IMS: Access DBD DBPAUTP0
    DFSRRC00->>IMS: Read PAUTHDB and PAUTHDBX
    DFSRRC00->>Output: Write unloaded data to DFSURGU1
    DFSRRC00-->>UNLOAD: Complete
    UNLOAD-->>Job: Step complete

    Job-->>Job: Job complete
```


 

 

 