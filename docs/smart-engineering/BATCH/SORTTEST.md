# SORTTEST
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>SORTTEST.jcl:1-38</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que executa uma operação de ordenação e filtro sobre dados de transações de cartão de crédito. O job lê registros de transações do dataset de backup, filtra apenas aqueles com data de processamento igual a 2022-06-02, ordena os resultados pelo número do cartão em ordem ascendente e grava o resultado em um novo dataset catalogado. Utiliza o utilitário SORT com definição de campos simbólicos (SYMNAMES) para facilitar a manipulação dos dados estruturados.



  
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
        <td>STEP05R</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>SORT</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>SORT</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "SORTTEST Job"
    participant SORT as "SORT Program"
    participant SORTIN as "SORTIN Dataset"
    participant SORTOUT as "SORTOUT Dataset"
    
    Job->>SORT: Execute PGM=SORT
    SORT->>SORTIN: Read from AWS.M2.CARDDEMO.TRANSACT.BKUP(0)
    SORTIN-->>SORT: Provide transaction records
    SORT->>SORT: Filter by TRAN-PROC-DT EQ 2022-06-02
    SORT->>SORT: Sort by TRAN-CARD-NUM ascending
    SORT->>SORTOUT: Write sorted filtered records
    SORTOUT-->>SORT: Confirm write to AWS.M2.CARDDEMO.TRANSACT.DALY(+1)
    SORT-->>Job: Return completion status
```


 

 

 