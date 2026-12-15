# CNJBATMP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>BATCMP.jcl:1-42</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job de compilação JCL para programas COBOL batch do sistema CardDemo. Executa a compilação de programas batch através do procedimento BUILDBAT, utilizando bibliotecas de procedimentos centralizadas e configurações de ambiente padronizadas. O job é parametrizável, permitindo a substituição do nome do programa através da variável MEMNAME para facilitar a reutilização em diferentes compilações.



  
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
        <td>BATCMP</td>
        <td><code>EXEC_PROC</code></td>
        <td>
          
          <code>BUILDBAT</code>
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JCL as "JCL Job"
    participant CCLIBS as "CCLIBS Proclib"
    participant BATCMP as "BUILDBAT Procedure"
    participant COBOL as "COBOL Compiler"
    
    JCL->>CCLIBS: Reference CARDDEMO.PRC.UTIL
    JCL->>BATCMP: Execute BUILDBAT with MEM=BATCHPGM
    BATCMP->>COBOL: Compile BATCHPGM
    COBOL-->>BATCMP: Compilation complete
    BATCMP-->>JCL: Job complete
```


 

 

 