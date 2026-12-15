# TRANBKP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>TRANBKP.jcl:1-71</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que realiza backup e reinicialização do arquivo VSAM de transações do sistema de cartão de crédito. O job executa três etapas principais: reproduz (repro) o arquivo VSAM de transações processadas para um dataset de backup com versionamento, deleta o arquivo VSAM existente e seus índices alternativos utilizando IDCAMS, e finalmente redefine o cluster VSAM com as especificações originais de tamanho, chaves e opções de compartilhamento. Este processo garante a preservação dos dados históricos enquanto reinicializa a estrutura para novos ciclos de processamento.



  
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
        <td>STEP05</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>STEP10</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td><code>4,LT</code></td>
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
    participant Job as "TRANBKP Job"
    participant STEP05R as "STEP05R REPROC"
    participant STEP05 as "STEP05 IDCAMS"
    participant STEP10 as "STEP10 IDCAMS"
    
    Job->>STEP05R: Execute REPROC procedure
    STEP05R->>STEP05R: Read from TRANSACT.VSAM.KSDS
    STEP05R->>STEP05R: Write to TRANSACT.BKUP
    STEP05R-->>Job: Backup complete
    
    Job->>STEP05: Execute IDCAMS DELETE
    STEP05->>STEP05: Delete TRANSACT.VSAM.KSDS CLUSTER
    STEP05->>STEP05: Check MAXCC LE 08
    STEP05->>STEP05: Delete TRANSACT.VSAM.AIX
    STEP05->>STEP05: Check MAXCC LE 08
    STEP05-->>Job: Delete complete
    
    Job->>STEP10: Execute IDCAMS DEFINE
    STEP10->>STEP10: Define TRANSACT.VSAM.KSDS CLUSTER
    STEP10->>STEP10: Define DATA component
    STEP10->>STEP10: Define INDEX component
    STEP10-->>Job: Define complete
    
    Job-->>Job: Job finished
```


 

 

 