# POSTTRAN
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>POSTTRAN.jcl:1-45</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que processa o arquivo diário de transações de cartão de crédito, validando e carregando os dados no arquivo master VSAM de transações. O programa executa a reconciliação de transações com referência cruzada de cartões, atualiza os saldos por categoria de transação e gera um arquivo de rejeições para registros inválidos. Utiliza múltiplos arquivos VSAM (transações, referência cruzada de cartões, dados de conta e saldos por categoria) para manter a integridade dos dados do sistema de gerenciamento de cartões de crédito.



  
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
        <td>STEP15</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>CBTRN02C</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>CBTRN02C</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "POSTTRAN Job"
    participant CBTRN02C as "CBTRN02C Program"
    participant TRANFILE as "TRANFILE VSAM"
    participant DALYTRAN as "DALYTRAN PS"
    participant XREFFILE as "XREFFILE VSAM"
    participant ACCTFILE as "ACCTFILE VSAM"
    participant TCATBALF as "TCATBALF VSAM"
    participant DALYREJS as "DALYREJS Output"
    
    Job->>CBTRN02C: Execute STEP15
    CBTRN02C->>DALYTRAN: Read daily transaction file
    DALYTRAN-->>CBTRN02C: Transaction records
    CBTRN02C->>XREFFILE: Read card cross reference
    XREFFILE-->>CBTRN02C: Card reference data
    CBTRN02C->>ACCTFILE: Read account data
    ACCTFILE-->>CBTRN02C: Account information
    CBTRN02C->>TCATBALF: Read transaction category balance
    TCATBALF-->>CBTRN02C: Category balance data
    CBTRN02C->>TRANFILE: Update transaction master
    TRANFILE-->>CBTRN02C: Update confirmation
    CBTRN02C->>DALYREJS: Write rejected transactions
    DALYREJS-->>CBTRN02C: Write confirmation
    CBTRN02C-->>Job: Processing complete
```



## Referências
<div class="badges">

  <a href="/MARKUP/AWS.M2.CARDDEMO.DALYTRAN.PS" class="badge">AWS.M2.CARDDEMO.DALYTRAN.PS</a>

  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>

  <a href="/BATCH/DALYREJS" class="badge">DALYREJS</a>

  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
 
</div>
 

 

 