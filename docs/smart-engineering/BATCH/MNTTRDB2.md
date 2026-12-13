# MNTTRDB2
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>MNTTRDB2.jcl:1-30</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que realiza manutenção da tabela de transações DB2, permitindo inserção, atualização ou remoção de registros em lote. Processa um arquivo de entrada (INPFILE) contendo comandos de operação (A - adicionar, D - deletar, U - atualizar) seguidos do tipo de transação (numérico) e descrição, executando o programa COBOL COBTUPDT contra o plano CARDDEMO do DB2 para aplicar as mudanças no banco de dados.



  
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
        <td>STEP1</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IKJEFT01</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "MNTTRDB2 Job"
    participant IKJEFT01 as "IKJEFT01 Executor"
    participant COBTUPDT as "COBTUPDT Program"
    participant DB2 as "DB2 System DAZ1"
    participant INPFILE as "Input File"
    
    Job->>IKJEFT01: Execute with REGION=0M
    IKJEFT01->>COBTUPDT: Run COBTUPDT program
    COBTUPDT->>INPFILE: Read transaction records
    INPFILE-->>COBTUPDT: Return record data
    
    alt Record Action
        COBTUPDT->>DB2: ADD transaction (Column 1 = A)
        COBTUPDT->>DB2: UPDATE transaction (Column 1 = U)
        COBTUPDT->>DB2: DELETE transaction (Column 1 = D)
    end
    
    DB2-->>COBTUPDT: Confirm operation
    COBTUPDT-->>IKJEFT01: Program complete
    IKJEFT01-->>Job: Job finished
```



## Referências
<div class="badges">

  <a href="/PROGRAM/COBTUPDT" class="badge">COBTUPDT</a>
 
</div>
 

 

 