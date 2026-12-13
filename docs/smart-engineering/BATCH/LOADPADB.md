# LOADPADB
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>LOADPADB.JCL:1-51</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que carrega dados de autorização de cartão de crédito no banco de dados IMS (PAUTDB) do sistema CardDemo. Executa o utilitário DFSRRC00 do IMS para processar dois arquivos de entrada (raiz e filho) contendo informações de autorização, integrando-os à estrutura hierárquica do banco de dados de autenticação. Utiliza bibliotecas IMS padrão e bibliotecas customizadas do projeto para garantir compatibilidade com o ambiente de migração mainframe.



  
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
          <code>DFSRRC00</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>DFSRRC00</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JCL as "JCL Job"
    participant DFSRRC00 as "DFSRRC00 Program"
    participant IMS as "IMS System"
    participant INFILE1 as "Root Input File"
    participant INFILE2 as "Child Input File"
    participant SYSPRINT as "Output"

    JCL->>DFSRRC00: Execute with PARM BMP,PAUDBLOD,PSBPAUTB
    DFSRRC00->>IMS: Load PSB and DBD
    DFSRRC00->>INFILE1: Read root records
    INFILE1-->>DFSRRC00: Return root data
    DFSRRC00->>INFILE2: Read child records
    INFILE2-->>DFSRRC00: Return child data
    DFSRRC00->>IMS: Process database load
    DFSRRC00->>SYSPRINT: Write output
    DFSRRC00-->>JCL: Complete execution
```



## Referências
<div class="badges">

  <a href="/PROGRAM/PAUDBLOD" class="badge">PAUDBLOD</a>
 
</div>
 

 

 