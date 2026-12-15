# INTRDRJ2
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>INTRDRJ2.JCL:1-14</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que reproduz dados de um arquivo de backup para criar um arquivo VSAM físico destinado ao banco de dados IMS DEMODB e seu índice DEMODX. Utiliza o utilitário IDCAMS para copiar registros do dataset de entrada (AWS.M2.CARDEMO.FTP.TEST.BKUP) para o dataset de saída (AWS.M2.CARDEMO.FTP.TEST.BKUP.INTRDR), preparando os dados para integração com o ambiente IMS.



  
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
        <td>IDCAMS</td>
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
      
    <li><code>IDCAMS</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "INTRDRJ2 Job"
    participant IDCAMS as "IDCAMS Program"
    participant InputFile as "Input File (IN)"
    participant OutputFile as "Output File (OUT)"
    
    Job->>IDCAMS: Execute PGM=IDCAMS
    IDCAMS->>InputFile: Read from AWS.M2.CARDEMO.FTP.TEST.BKUP
    InputFile-->>IDCAMS: Return data
    IDCAMS->>OutputFile: Write to AWS.M2.CARDEMO.FTP.TEST.BKUP.INTRDR
    OutputFile-->>IDCAMS: Confirm write
    IDCAMS-->>Job: Complete REPRO operation
```


 

 

 