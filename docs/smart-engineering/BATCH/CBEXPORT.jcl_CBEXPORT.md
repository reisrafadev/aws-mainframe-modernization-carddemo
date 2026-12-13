# CBEXPORT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBEXPORT.jcl:1-72</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que exporta dados de clientes e contas do sistema CardDemo a partir de múltiplos arquivos VSAM (CUSTDATA, ACCTDATA, CARDXREF, TRANSACT e CARDDATA) para um arquivo VSAM de exportação consolidado. O job executa em duas etapas: primeiro cria um cluster VSAM indexado para armazenar os dados exportados com capacidade de 500 bytes por registro, e em seguida executa o programa CBEXPORT que lê os dados das cinco fontes VSAM e os consolida no arquivo de exportação, permitindo transferência de dados para fins de migração ou replicação entre branches.



  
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
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP02</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>CBEXPORT</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IDCAMS</code></li>
      
    <li><code>CBEXPORT</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "CBEXPORT Job"
    participant IDCAMS as "IDCAMS"
    participant ExportPgm as "CBEXPORT Program"
    participant CustFile as "CUSTDATA VSAM"
    participant AcctFile as "ACCTDATA VSAM"
    participant XrefFile as "CARDXREF VSAM"
    participant TransFile as "TRANSACT VSAM"
    participant CardFile as "CARDDATA VSAM"
    participant ExpFile as "EXPORT DATA VSAM"
    
    Job->>IDCAMS: Execute STEP01
    IDCAMS->>IDCAMS: Delete existing cluster
    IDCAMS->>IDCAMS: Define new VSAM cluster
    IDCAMS-->>Job: STEP01 Complete
    
    Job->>ExportPgm: Execute STEP02
    ExportPgm->>CustFile: Read customer data
    CustFile-->>ExportPgm: Return records
    ExportPgm->>AcctFile: Read account data
    AcctFile-->>ExportPgm: Return records
    ExportPgm->>XrefFile: Read card xref data
    XrefFile-->>ExportPgm: Return records
    ExportPgm->>TransFile: Read transaction data
    TransFile-->>ExportPgm: Return records
    ExportPgm->>CardFile: Read card data
    CardFile-->>ExportPgm: Return records
    ExportPgm->>ExpFile: Write export records
    ExpFile-->>ExportPgm: Write complete
    ExportPgm-->>Job: STEP02 Complete
```



## Referências
<div class="badges">

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>

  <a href="/BATCH/CARDFILE" class="badge">CARDFILE</a>
 
</div>
 

 

 