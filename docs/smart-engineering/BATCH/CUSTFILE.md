# CUSTFILE
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CUSTFILE.jcl:1-84</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que gerencia o ciclo de vida do arquivo VSAM de clientes no sistema CardDemo. Executa a sequência de operações: fechamento do arquivo VSAM na região CICS, exclusão do arquivo existente (se houver), criação de um novo cluster VSAM com índice (KSDS) alocando espaço em disco, cópia dos dados do arquivo sequencial flat file para o arquivo VSAM recém-criado e, por fim, reabertura do arquivo na região CICS para disponibilizá-lo às aplicações.



  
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
        <td>CLCIFIL</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>SDSF</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP05</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>STEP10</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>4</td>
        <td>STEP15</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>5</td>
        <td>OPCIFIL</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>SDSF</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>SDSF</code></li>
      
    <li><code>IDCAMS</code></li>
      
  </ul>
  
</div>
  
 





## Referências
<div class="badges">

  <a href="/MARKUP/AWS.M2.CARDDEMO.CUSTDATA.PS" class="badge">AWS.M2.CARDDEMO.CUSTDATA.PS</a>
 
</div>
 

 

 