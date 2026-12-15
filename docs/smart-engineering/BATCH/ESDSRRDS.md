# ESDSRRDS
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>ESDSRRDS.jcl:1-124</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que realiza a inicialização de arquivos VSAM para armazenamento de dados de segurança de usuários no sistema CardDemo. O processo executa cinco etapas: exclusão de arquivos anteriores, criação de um arquivo sequencial (PS) com dados de usuários administrativos e comuns, definição de um cluster VSAM do tipo ESDS (Entry Sequenced Data Set) e outro do tipo RRDS (Relative Record Data Set), e finalmente cópia dos dados do arquivo sequencial para ambos os clusters VSAM, permitindo testes de diferentes organizações de dados VSAM para fins de modernização.



  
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
        <td>PREDEL</td>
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
          <code>IEBGENER</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>STEP02</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>4</td>
        <td>STEP03</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>5</td>
        <td>STEP04</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>6</td>
        <td>STEP05</td>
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
      
    <li><code>IEFBR14</code></li>
      
    <li><code>IEBGENER</code></li>
      
    <li><code>IDCAMS</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "ESDSRRDS Job"
    participant IEFBR14 as "IEFBR14"
    participant IEBGENER as "IEBGENER"
    participant IDCAMS as "IDCAMS"
    participant PS as "PS File"
    participant ESDS as "ESDS File"
    participant RRDS as "RRDS File"

    Job->>IEFBR14: Execute PREDEL step
    IEFBR14->>PS: Delete existing PS file
    
    Job->>IEBGENER: Execute STEP01
    IEBGENER->>PS: Create PS file from in-stream data
    
    Job->>IDCAMS: Execute STEP02
    IDCAMS->>ESDS: Define VSAM ESDS cluster
    
    Job->>IDCAMS: Execute STEP03
    IDCAMS->>PS: Read from PS file
    IDCAMS->>ESDS: Copy data to ESDS file
    
    Job->>IDCAMS: Execute STEP04
    IDCAMS->>RRDS: Define VSAM RRDS cluster
    
    Job->>IDCAMS: Execute STEP05
    IDCAMS->>PS: Read from PS file
    IDCAMS->>RRDS: Copy data to RRDS file
```


 

 

 