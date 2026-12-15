# COMBTRAN
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>COMBTRAN.jcl:1-52</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que consolida transações de crédito combinando o arquivo de backup de transações atuais com transações geradas pelo sistema. O processo executa em duas etapas: primeiro, ordena ambos os arquivos de origem pelo identificador de transação (TRAN-ID) em ordem ascendente, gerando um arquivo consolidado; em seguida, carrega o arquivo combinado para o arquivo VSAM KSDS de transações mestras utilizando o utilitário IDCAMS REPRO, garantindo a sincronização dos dados de transações no sistema de cartão de crédito.



  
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
    
      <tr>
        <td>2</td>
        <td>STEP10</td>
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
      
    <li><code>SORT</code></li>
      
    <li><code>IDCAMS</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "COMBTRAN Job"
    participant SORT as "SORT Program"
    participant TRANSACT_BKUP as "TRANSACT.BKUP File"
    participant SYSTRAN as "SYSTRAN File"
    participant COMBINED as "TRANSACT.COMBINED File"
    participant IDCAMS as "IDCAMS Program"
    participant TRANVSAM as "TRANSACT.VSAM.KSDS"
    
    Job->>SORT: Execute STEP05R
    SORT->>TRANSACT_BKUP: Read transactions
    SORT->>SYSTRAN: Read system transactions
    SORT->>COMBINED: Write sorted output by TRAN-ID
    COMBINED-->>SORT: File created
    
    Job->>IDCAMS: Execute STEP10
    IDCAMS->>COMBINED: Read combined file
    IDCAMS->>TRANVSAM: REPRO load data
    TRANVSAM-->>IDCAMS: Load complete
    IDCAMS-->>Job: Job complete
```


 

 

 