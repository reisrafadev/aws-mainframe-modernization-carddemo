# CIDBCMP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CICDBCMP.jcl:1-56</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este job JCL realiza a compilação de um programa COBOL para CICS com integração DB2, preparando o código-fonte para execução no ambiente de gerenciamento de cartões de crédito. O processo executa a compilação através do procedimento BLDCIDB2, que processa o programa COBOL, gera o DBRM (Database Request Module) necessário para o plano DB2 e produz o módulo carregável no LOADLIB. O job utiliza bibliotecas compartilhadas de cópia (COPYLIB) e declarações (DCLLIB) para garantir consistência com outras aplicações CICS do projeto CardDemo.



  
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
          
          <code>BLDCIDB2</code>
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JCL as "JCL Job CIDBCMP"
    participant PROC as "PROC BLDCIDB2"
    participant COBOL as "COBOL Compiler"
    participant DBRM as "DBRM Library"
    participant LOADLIB as "Load Library"

    JCL->>JCL: Set HLQ=AWS.M2.CARDDEMO
    JCL->>JCL: Set SSID=DAZ1
    JCL->>JCL: Set MEMNAME=CICSDB2P
    JCL->>JCL: Set PLAN=CARDDEMO
    JCL->>PROC: Execute BLDCIDB2 with parameters
    PROC->>COBOL: Compile CICS COBOL program
    COBOL->>DBRM: Generate DBRM
    COBOL->>LOADLIB: Generate load module
    LOADLIB-->>PROC: Compilation complete
    PROC-->>JCL: Job execution complete
```


 

 

 