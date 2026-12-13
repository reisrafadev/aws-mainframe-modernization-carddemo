# LISTFILS
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>LISTCAT.jcl:1-39</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que gera um catálogo completo de todos os arquivos e datasets pertencentes à aplicação CARDDEMO. Utiliza o utilitário IDCAMS para listar recursivamente todos os recursos catalogados sob o prefixo AWS.M2.CARDDEMO, armazenando o resultado em um dataset de saída formatado. Executa em duas etapas: primeiro deleta qualquer catálogo anterior e depois gera um novo relatório com informações detalhadas de todos os datasets da aplicação.



  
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
        <td>STEP01</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEFBR14</code>
          
          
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
        <td><code>0,NE</code></td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IEFBR14</code></li>
      
    <li><code>IDCAMS</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JCL as "JCL Job"
    participant STEP01 as "STEP01 IEFBR14"
    participant STEP05 as "STEP05 IDCAMS"
    participant Dataset as "AWS.M2.CARDDEMO.LISTCAT"
    
    JCL->>STEP01: Execute PGM=IEFBR14
    STEP01->>Dataset: Delete existing dataset
    STEP01-->>JCL: Step complete
    
    JCL->>STEP05: Execute PGM=IDCAMS
    STEP05->>Dataset: LISTCAT LEVEL(AWS.M2.CARDDEMO) ALL
    STEP05->>Dataset: Write catalog listing
    STEP05-->>JCL: Step complete
```


 

 

 