# CICCMP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CICCMP.jcl:1-50</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que compila um programa COBOL para CICS e executa o comando NEWCOPY para recarregar o programa compilado na região CICS. O job utiliza a procedure BUILDONL para compilar o código-fonte, seguido pela execução do SDSF para enviar um comando CEMT que atualiza a cópia do programa em memória no CICS, permitindo que as alterações sejam refletidas imediatamente sem reiniciar a região.



  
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
        <td>CICSCMP</td>
        <td><code>EXEC_PROC</code></td>
        <td>
          
          <code>BUILDONL</code>
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>NEWCOPY</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>SDSF</code>
          
          
        </td>
        <td><code>4,LT</code></td>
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
    participant JCL as "JCL Job"
    participant CICSCMP as "CICSCMP Exec"
    participant BUILDONL as "BUILDONL Proc"
    participant NEWCOPY as "NEWCOPY Exec"
    participant SDSF as "SDSF Program"
    participant CICS as "CICS System"
    
    JCL->>CICSCMP: Execute with MEM and HLQ parameters
    CICSCMP->>BUILDONL: Call BUILDONL procedure
    BUILDONL->>BUILDONL: Compile COBOL code
    BUILDONL-->>CICSCMP: Compilation complete
    CICSCMP-->>JCL: Compilation done
    
    JCL->>NEWCOPY: Execute SDSF program
    NEWCOPY->>SDSF: Run PGM=SDSF
    SDSF->>CICS: Send MODIFY command
    CICS->>CICS: Execute CEMT SET PROG NEWCOPY
    CICS-->>SDSF: Command executed
    SDSF-->>NEWCOPY: Output to CMDOUT
    NEWCOPY-->>JCL: SDSF execution complete
```


 

 

 