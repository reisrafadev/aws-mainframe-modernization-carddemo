# CREASTMT
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CREASTMT.JCL:1-97</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este job em lote processa e gera extratos de cartão de crédito para todos os cartões presentes no arquivo de referência cruzada (XREF). O fluxo de trabalho inclui: (1) recriação do arquivo VSAM KSDS de transações com chave composta de número de cartão e ID de transação; (2) limpeza de relatórios anteriores; e (3) execução do programa CBSTM03A que lê os dados de transações, contas, clientes e cartões para gerar extratos em formato texto e HTML. O job demonstra técnicas de processamento em lote, manipulação de arquivos VSAM e geração de relatórios em múltiplos formatos.



  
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
        <td>DELDEF01</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP010</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>SORT</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>STEP020</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
      <tr>
        <td>4</td>
        <td>STEP030</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEFBR14</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
      <tr>
        <td>5</td>
        <td>STEP040</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>CBSTM03A</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IDCAMS</code></li>
      
    <li><code>SORT</code></li>
      
    <li><code>IEFBR14</code></li>
      
    <li><code>CBSTM03A</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant JCL as "JCL Job"
    participant IDCAMS1 as "IDCAMS DELDEF01"
    participant SORT as "SORT STEP010"
    participant IDCAMS2 as "IDCAMS STEP020"
    participant IEFBR14 as "IEFBR14 STEP030"
    participant CBSTM03A as "CBSTM03A STEP040"
    participant TRNXFILE as "TRXFL VSAM KSDS"
    participant XREFFILE as "CARDXREF VSAM KSDS"
    participant ACCTFILE as "ACCTDATA VSAM KSDS"
    participant CUSTFILE as "CUSTDATA VSAM KSDS"
    participant STMTFILE as "STATEMNT PS"
    participant HTMLFILE as "STATEMNT HTML"

    JCL->>IDCAMS1: Execute DELDEF01
    IDCAMS1->>TRNXFILE: Delete TRXFL files
    IDCAMS1->>TRNXFILE: Define TRXFL VSAM KSDS cluster

    JCL->>SORT: Execute STEP010
    SORT->>TRNXFILE: Read TRANSACT VSAM KSDS
    SORT->>SORT: Sort by card number and transaction ID
    SORT->>TRNXFILE: Output sorted records to TRXFL SEQ

    JCL->>IDCAMS2: Execute STEP020
    IDCAMS2->>TRNXFILE: Read TRXFL SEQ file
    IDCAMS2->>TRNXFILE: REPRO to TRXFL VSAM KSDS

    JCL->>IEFBR14: Execute STEP030
    IEFBR14->>STMTFILE: Delete previous STATEMNT PS
    IEFBR14->>HTMLFILE: Delete previous STATEMNT HTML

    JCL->>CBSTM03A: Execute STEP040
    CBSTM03A->>TRNXFILE: Read transaction records
    CBSTM03A->>XREFFILE: Read card cross reference
    CBSTM03A->>ACCTFILE: Read account data
    CBSTM03A->>CUSTFILE: Read customer data
    CBSTM03A->>STMTFILE: Write statement text report
    CBSTM03A->>HTMLFILE: Write statement HTML report
```



## Referências
<div class="badges">

  <a href="/PROGRAM/CBSTM03A" class="badge">CBSTM03A</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>
 
</div>
 

 

 