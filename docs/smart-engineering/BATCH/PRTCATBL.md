# PRTCATBL
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>PRTCATBL.jcl:1-66</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que processa e gera relatório do arquivo de saldo de categoria de transações. O job executa três etapas principais: deleta o arquivo de relatório anterior, descarrega o arquivo VSAM de saldo de categoria de transações para backup, e por fim ordena os registros por ID de conta, tipo de transação e código de categoria, formatando os saldos para exibição em relatório estruturado.



  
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
        <td>DELDEF</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEFBR14</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP05R</td>
        <td><code>EXEC_PROC</code></td>
        <td>
          
          <code>REPROC</code>
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>STEP10R</td>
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
      
    <li><code>IEFBR14</code></li>
      
    <li><code>SORT</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "PRTCATBL Job"
    participant DELDEF as "DELDEF Step"
    participant STEP05R as "STEP05R Proc"
    participant STEP10R as "STEP10R Sort"
    
    Job->>DELDEF: Execute IEFBR14
    DELDEF->>DELDEF: Delete TCATBALF.REPT file
    DELDEF-->>Job: Deletion complete
    
    Job->>STEP05R: Execute REPROC procedure
    STEP05R->>STEP05R: Read TCATBALF.VSAM.KSDS
    STEP05R->>STEP05R: Write to TCATBALF.BKUP backup
    STEP05R-->>Job: Backup complete
    
    Job->>STEP10R: Execute SORT program
    STEP10R->>STEP10R: Read TCATBALF.BKUP file
    STEP10R->>STEP10R: Sort by Account ID, Type Code, Category Code
    STEP10R->>STEP10R: Format output with OUTREC
    STEP10R->>STEP10R: Write to TCATBALF.REPT
    STEP10R-->>Job: Sort and report complete
```



## Referências
<div class="badges">

  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>
 
</div>
 

 

 