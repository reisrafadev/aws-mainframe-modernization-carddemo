# IMSMQCMP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>IMSMQCMP.jcl:1-114</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job de compilação que processa um programa COBOL integrado com CICS, IMS e MQ para o sistema de gerenciamento de cartões de crédito. O fluxo executa pré-processamento CICS/DLI através do DFHECP1$, compilação COBOL com IGYCRCTL gerando código objeto, e linkagem final com IEWL incorporando stubs do MQ e bibliotecas CICS/IMS. O programa compilado (IMSMQPGM) é armazenado na biblioteca de load para execução em ambiente CICS com suporte a mensageria MQ e acesso a dados IMS.



  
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
        <td>TRN</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>DFHECP1</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>COBOL</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IGYCRCTL</code>
          
          
        </td>
        <td><code>4,LT</code></td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>COPYIMS</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEBGENER</code>
          
          
        </td>
        <td><code>4,LT</code></td>
      </tr>
    
      <tr>
        <td>4</td>
        <td>COPYLINK</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEBGENER</code>
          
          
        </td>
        <td><code>4,LT</code></td>
      </tr>
    
      <tr>
        <td>5</td>
        <td>COPYMQ</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEBGENER</code>
          
          
        </td>
        <td><code>4,LT</code></td>
      </tr>
    
      <tr>
        <td>6</td>
        <td>LKED</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEWL</code>
          
          
        </td>
        <td><code>4,LT</code></td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>DFHECP1</code></li>
      
    <li><code>IGYCRCTL</code></li>
      
    <li><code>IEBGENER</code></li>
      
    <li><code>IEWL</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JCL as "JCL Job"
    participant TRN as "DFHECP1 Translator"
    participant COBOL as "IGYCRCTL Compiler"
    participant LKED as "IEWL Linker"
    participant Output as "Load Module"
    
    JCL->>TRN: Execute with CICS,DLI,COBOL3
    TRN->>TRN: Translate IMSMQPGM source
    TRN-->>JCL: Generate SYSCIN output
    
    JCL->>COBOL: Execute compilation
    COBOL->>COBOL: Compile translated code
    COBOL-->>JCL: Generate LOADSET object
    
    JCL->>LKED: Execute link edit
    LKED->>LKED: Link COPYLINK, COPYMQ, LOADSET, COPYIMS
    LKED->>Output: Create IMSMQPGM module
    LKED-->>JCL: Link complete
```


 

 

 