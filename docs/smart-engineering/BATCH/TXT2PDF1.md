# TXT2PDF1
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>TXT2PDF1.JCL:1-41</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que converte arquivos de texto em formato PDF utilizando o utilitário TXT2PDF. O job processa o dataset de extratos de cartão de crédito (STATEMNT.PS) e gera um arquivo PDF correspondente, permitindo a visualização e distribuição de documentos em formato portável. Executa sob controle do IKJEFT1B com suporte a processamento dinâmico de datasets.



  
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
        <td>TXT2PDF</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IKJEFT1B</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IKJEFT1B</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "TXT2PDF Job"
    participant IKJEFT1B as "IKJEFT1B Program"
    participant TXT2PDF as "TXT2PDF Exec"
    participant INDD as "Input Dataset"
    participant OUTDD as "Output PDF"
    
    Job->>IKJEFT1B: Execute with PARM
    IKJEFT1B->>TXT2PDF: Load and execute
    TXT2PDF->>INDD: Read from AWS.M2.CARDDEMO.STATEMNT.PS
    INDD-->>TXT2PDF: Return text data
    TXT2PDF->>OUTDD: Write PDF to AWS.M2.CARDDEMO.STATEMNT.PS.PDF
    OUTDD-->>TXT2PDF: Confirm write
    TXT2PDF-->>IKJEFT1B: Return control
    IKJEFT1B-->>Job: Job complete
```


 

 

 