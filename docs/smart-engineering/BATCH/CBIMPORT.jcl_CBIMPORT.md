# CBIMPORT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBIMPORT.jcl:1-68</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que importa dados de clientes de um arquivo de exportação consolidado e os normaliza em arquivos separados por entidade (clientes, contas, referências de cartões e transações). O programa processa o arquivo de entrada, valida os registros e distribui os dados para quatro datasets de saída estruturados, gerando um arquivo de erros para registros que não passam na validação.



  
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
          <code>CBIMPORT</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>CBIMPORT</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "CBIMPORT Job"
    participant Program as "CBIMPORT Program"
    participant ExpFile as "EXPFILE Input"
    participant CustOut as "CUSTOUT Output"
    participant AcctOut as "ACCTOUT Output"
    participant XrefOut as "XREFOUT Output"
    participant TrnxOut as "TRNXOUT Output"
    participant ErrOut as "ERROUT Output"

    Job->>Program: Execute PGM=CBIMPORT
    Program->>ExpFile: Read export data
    ExpFile-->>Program: Return records
    Program->>CustOut: Write customer data
    Program->>AcctOut: Write account data
    Program->>XrefOut: Write card cross-reference
    Program->>TrnxOut: Write transaction data
    Program->>ErrOut: Write error records
    Program-->>Job: Processing complete
```


 

 

 