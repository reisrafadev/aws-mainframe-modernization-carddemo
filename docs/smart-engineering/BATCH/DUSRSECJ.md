# DUSRSECJ
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>DUSRSECJ.jcl:1-92</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que realiza a inicialização do arquivo de segurança de usuários para o sistema CardDemo. O processo executa três etapas sequenciais: primeiro deleta qualquer arquivo existente, em seguida cria um arquivo sequencial (PS) contendo dados de usuários (administradores e usuários padrão) a partir de dados inline, e finalmente define uma estrutura VSAM KSDS (Keyed Sequential Data Set) e popula-a com os dados do arquivo sequencial através de operação REPRO. Este job estabelece a base de dados de autenticação e autorização necessária para o funcionamento do sistema de gerenciamento de cartões de crédito.



  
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
        <td>PREDEL</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEFBR14</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP01</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEBGENER</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>STEP02</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>4</td>
        <td>STEP03</td>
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
      
    <li><code>IEFBR14</code></li>
      
    <li><code>IEBGENER</code></li>
      
    <li><code>IDCAMS</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "DUSRSECJ Job"
    participant IEFBR14 as "IEFBR14 (PREDEL)"
    participant IEBGENER as "IEBGENER (STEP01)"
    participant IDCAMS1 as "IDCAMS (STEP02)"
    participant IDCAMS2 as "IDCAMS (STEP03)"
    participant USRSEC_PS as "USRSEC.PS File"
    participant USRSEC_VSAM as "USRSEC.VSAM.KSDS File"

    Job->>IEFBR14: Execute PREDEL step
    IEFBR14->>USRSEC_PS: Delete existing file
    IEFBR14-->>Job: Complete

    Job->>IEBGENER: Execute STEP01
    IEBGENER->>USRSEC_PS: Create new PS file from in-stream data
    IEBGENER-->>Job: Complete

    Job->>IDCAMS1: Execute STEP02
    IDCAMS1->>USRSEC_VSAM: Delete existing VSAM cluster
    IDCAMS1->>USRSEC_VSAM: Define new VSAM KSDS cluster
    IDCAMS1-->>Job: Complete

    Job->>IDCAMS2: Execute STEP03
    IDCAMS2->>USRSEC_PS: Read data from PS file
    USRSEC_PS-->>IDCAMS2: Return records
    IDCAMS2->>USRSEC_VSAM: Write records to VSAM file
    IDCAMS2-->>Job: Complete
```



## Referências
<div class="badges">

  <a href="/MARKUP/AWS.M2.CARDDEMO.USRSEC.PS" class="badge">AWS.M2.CARDDEMO.USRSEC.PS</a>
 
</div>
 

 

 