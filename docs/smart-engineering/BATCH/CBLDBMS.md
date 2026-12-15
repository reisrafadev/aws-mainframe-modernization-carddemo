# CBLDBMS
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>BMSCMP.jcl:1-47</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que compila um mapa BMS (Basic Mapping Support) do CICS e gera o copybook correspondente. O job executa a compilação do arquivo de mapa através do procedimento BUILDBMS, parametrizando o nome do mapa e o qualificador de alto nível (HLQ), e em seguida emite um comando CEMT para recarregar o programa compilado no ambiente CICS, garantindo que as alterações do mapa sejam refletidas imediatamente no sistema.



  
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
        <td><code>EXEC_PROC</code></td>
        <td>
          
          <code>BUILDBMS</code>
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>SDSF1</td>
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
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "CBLDBMS Job"
    participant Step1 as "STEP1 BUILDBMS"
    participant SDSF as "SDSF1"
    participant CICS as "CICS Region"
    
    Job->>Step1: Execute BUILDBMS with MAPNAME=CICSMAP
    Step1->>Step1: Compile BMS Map
    Step1-->>Job: Compilation Complete
    
    Job->>SDSF: Execute PGM=SDSF
    SDSF->>CICS: Send CEMT SET PROG command
    CICS->>CICS: Execute NEWCOPY for CICSMAP
    CICS-->>SDSF: Command Complete
    SDSF-->>Job: SDSF Complete
```


 

 

 