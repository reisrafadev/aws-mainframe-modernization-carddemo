# READXREF
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>READXREF.jcl:1-31</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que executa o processamento de leitura do arquivo VSAM cross-reference (XREF) do sistema de gerenciamento de cartões de crédito. O programa CBACT03C acessa o arquivo master CARDXREF.VSAM.KSDS para recuperar e processar dados de referência cruzada, direcionando os resultados para saída padrão (SYSOUT) para auditoria e validação dos registros de cross-reference.



  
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
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>CBACT03C</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>CBACT03C</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "READXREF Job"
    participant Step as "STEP05"
    participant Program as "CBACT03C Program"
    participant XrefFile as "XREFFILE Dataset"
    participant Output as "SYSOUT Output"
    
    Job->>Step: Execute STEP05
    Step->>Program: Execute PGM=CBACT03C
    Program->>XrefFile: Read XREF Master VSAM File
    XrefFile-->>Program: Return data
    Program->>Output: Write results
    Output-->>Step: Output complete
    Step-->>Job: STEP05 complete
```



## Referências
<div class="badges">

  <a href="/PROGRAM/CBACT03C" class="badge">CBACT03C</a>

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>
 
</div>
 

 

 