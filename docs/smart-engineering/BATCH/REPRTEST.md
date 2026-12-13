# REPRTEST
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>REPRTEST.jcl:1-36</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que executa um procedimento de reprodução (REPRO) para realizar backup de dados de transações. O job lê registros do dataset VSAM KSDS (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS) e escreve uma cópia em um novo dataset catalogado (AWS.M2.CARDDEMO.TRANSACT.BKUP), preservando a estrutura de registros com 350 bytes de comprimento. Utiliza a biblioteca de procedimentos AWS.M2.CARDDEMO.PROC para executar a operação de cópia de dados.



  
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
        <td><code>EXEC_PROC</code></td>
        <td>
          
          <code>REPROC</code>
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "REPRTEST Job"
    participant Proc as "REPROC Procedure"
    participant Input as "TRANSACT.VSAM.KSDS"
    participant Output as "TRANSACT.BKUP"
    
    Job->>Proc: Execute PROC=REPROC
    Proc->>Input: Read from FILEIN
    Input-->>Proc: Transaction data
    Proc->>Output: Write to FILEOUT
    Output-->>Proc: Backup created
    Proc-->>Job: Execution complete
```


 

 

 