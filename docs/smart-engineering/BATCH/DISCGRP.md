# DISCGRP
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>DISCGRP.jcl:1-65</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este job batch realiza a inicialização e população do arquivo VSAM de grupos de divulgação (disclosure groups) para o sistema de gerenciamento de cartões de crédito. O processo executa em três etapas: primeiro deleta qualquer arquivo VSAM existente, depois define um novo cluster VSAM com índice (KSDS) alocando espaço em cilindros, e finalmente carrega os dados a partir de um arquivo sequencial flat file para o arquivo VSAM recém-criado. O arquivo resultante armazena informações de grupos de divulgação com chaves de 16 bytes e registros de tamanho fixo de 50 bytes, configurado para acesso compartilhado entre múltiplos usuários.



  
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
        <td>STEP05</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP10</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>STEP15</td>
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
  
 





## Referências
<div class="badges">

  <a href="/MARKUP/AWS.M2.CARDDEMO.DISCGRP.PS" class="badge">AWS.M2.CARDDEMO.DISCGRP.PS</a>
 
</div>
 

 

 