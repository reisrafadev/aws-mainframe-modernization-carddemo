# TRANFILE
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>TRANFILE.jcl:1-125</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que gerencia o ciclo de vida do arquivo VSAM mestre de transações do sistema CardDemo. Realiza a exclusão de estruturas VSAM existentes, cria um novo cluster KSDS (Keyed Sequential Data Set) com 16 bytes de chave, carrega dados iniciais a partir de um arquivo sequencial flat file, e estabelece um índice alternativo baseado em timestamp de processamento para otimizar consultas. Coordena o fechamento e reabertura dos arquivos na região CICS para garantir consistência durante as operações de definição e carregamento.



  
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
        <td>CLCIFIL</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>SDSF</code>
          
          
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
        <td>-</td>
      </tr>
    
      <tr>
        <td>4</td>
        <td>STEP15</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>5</td>
        <td>STEP20</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>6</td>
        <td>STEP25</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>7</td>
        <td>STEP30</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>8</td>
        <td>OPCIFIL</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>SDSF</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>SDSF</code></li>
      
    <li><code>IDCAMS</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "TRANFILE Job"
    participant SDSF as "SDSF"
    participant CICS as "CICS Region"
    participant IDCAMS as "IDCAMS"
    participant Files as "VSAM Files"
    
    Job->>SDSF: Close files command
    SDSF->>CICS: CEMT SET FIL TRANSACT CLO
    SDSF->>CICS: CEMT SET FIL CXACAIX CLO
    
    Job->>IDCAMS: Delete existing VSAM cluster
    IDCAMS->>Files: Delete AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS
    IDCAMS->>Files: Delete AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX
    
    Job->>IDCAMS: Define VSAM cluster
    IDCAMS->>Files: Create AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS
    
    Job->>IDCAMS: Copy data from flat file to VSAM
    IDCAMS->>Files: REPRO from TRANSACT to TRANVSAM
    
    Job->>IDCAMS: Define alternate index
    IDCAMS->>Files: Create AIX on processed timestamp
    
    Job->>IDCAMS: Define path
    IDCAMS->>Files: Create path for alternate index
    
    Job->>IDCAMS: Build alternate index
    IDCAMS->>Files: BLDINDEX on VSAM cluster
    
    Job->>SDSF: Open files command
    SDSF->>CICS: CEMT SET FIL TRANSACT OPE
    SDSF->>CICS: CEMT SET FIL CXACAIX OPE
```


 

 

 