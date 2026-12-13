# UNLDPADB
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>UNLDPADB.JCL:1-69</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este job em lote executa a descarregação (unload) de dados de um banco de dados IMS (Information Management System) denominado PAUTDB, utilizando o programa DFSRRC00 do IMS. O processo extrai registros de dados estruturados em formato hierárquico (segmentos raiz e filhos) e os grava em arquivos sequenciais de saída com layouts específicos (100 bytes para registros raiz e 206 bytes para registros filhos). Antes da execução, o job remove qualquer arquivo de saída pré-existente e, após a conclusão bem-sucedida, cataloga os novos arquivos gerados para uso posterior em processos de migração ou backup de dados.



  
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
        <td>STEP0</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEFBR14</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP01</td>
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
    participant JOB as "UNLDPADB Job"
    participant STEP0 as "STEP0 IEFBR14"
    participant STEP01 as "STEP01 DFSRRC00"
    participant IMS as "IMS"
    participant OUTFIL as "Output Files"
    
    JOB->>STEP0: Execute IEFBR14
    STEP0->>OUTFIL: Delete existing datasets DD1 and DD2
    STEP0-->>JOB: Complete
    
    JOB->>STEP01: Execute DFSRRC00 with DLI parameters
    STEP01->>IMS: Access PAUDBUNL and PAUTBUNL
    STEP01->>OUTFIL: Write ROOT FILEO to OUTFIL1
    STEP01->>OUTFIL: Write CHILD FILEO to OUTFIL2
    STEP01-->>JOB: Complete
    
    JOB-->>JOB: Job finished
```



## Referências
<div class="badges">

  <a href="/PROGRAM/PAUDBUNL" class="badge">PAUDBUNL</a>
 
</div>
 

 

 