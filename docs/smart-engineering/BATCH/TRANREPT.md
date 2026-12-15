# TRANREPT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>TRANREPT.jcl:1-84</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que processa e gera relatório de transações de cartão de crédito. O job executa três etapas principais: primeiro, descarrega o arquivo VSAM de transações processadas; em seguida, filtra as transações por intervalo de datas (01/01/2022 a 06/07/2022) e as ordena por número de cartão; por fim, executa o programa CBTRN03C que produz um relatório formatado consolidando dados de transações com informações de referência cruzada de cartões, tipos de transação e categorias, gerando um arquivo de saída com 133 caracteres de largura.



  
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
        <td><code>EXEC_PROC</code></td>
        <td>
          
          <code>REPROC</code>
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP05R</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>SORT</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>STEP10R</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>CBTRN03C</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>SORT</code></li>
      
    <li><code>CBTRN03C</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JobScheduler as "Job Scheduler"
    participant STEP05R_Unload as "STEP05R Unload"
    participant VSAM_Input as "VSAM Input File"
    participant Backup as "Backup Dataset"
    participant SORT as "SORT Program"
    participant Sorted as "Sorted Dataset"
    participant CBTRN03C as "CBTRN03C Program"
    participant CardXref as "Card Xref File"
    participant TranType as "Tran Type File"
    participant TranCatg as "Tran Category File"
    participant DateParm as "Date Parm File"
    participant Report as "Report Output"

    JobScheduler->>STEP05R_Unload: Execute unload step
    STEP05R_Unload->>VSAM_Input: Read transactions
    VSAM_Input-->>STEP05R_Unload: Transaction data
    STEP05R_Unload->>Backup: Write backup dataset

    JobScheduler->>SORT: Execute sort step
    SORT->>Backup: Read backup data
    Backup-->>SORT: Transaction records
    SORT->>SORT: Filter by date range 2022-01-01 to 2022-07-06
    SORT->>SORT: Sort by card number
    SORT->>Sorted: Write sorted output

    JobScheduler->>CBTRN03C: Execute report program
    CBTRN03C->>Sorted: Read sorted transactions
    Sorted-->>CBTRN03C: Transaction data
    CBTRN03C->>CardXref: Read card cross reference
    CardXref-->>CBTRN03C: Card data
    CBTRN03C->>TranType: Read transaction types
    TranType-->>CBTRN03C: Type data
    CBTRN03C->>TranCatg: Read transaction categories
    TranCatg-->>CBTRN03C: Category data
    CBTRN03C->>DateParm: Read date parameters
    DateParm-->>CBTRN03C: Date data
    CBTRN03C->>CBTRN03C: Format report
    CBTRN03C->>Report: Write formatted report
```



## Referências
<div class="badges">

  <a href="/BATCH/TRANCATG" class="badge">TRANCATG</a>

  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>

  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>

  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
 
</div>
 

 

 