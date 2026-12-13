# CREADB2
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CREADB21.jcl:1-84</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que cria e inicializa o banco de dados DB2 para a aplicação CardDemo no subsistema DAZ1. O job executa uma sequência de etapas que incluem: liberação de planos e pacotes DB2 existentes, criação da estrutura do banco de dados utilizando o utilitário DSNTIAD, e carregamento das tabelas de referência (tipos de transação e categorias) através do utilitário DSNTEP4. O job utiliza scripts SQL armazenados em datasets de controle e depende de um STOGROUP pré-existente (AWST1STG) para alocação de espaço.



  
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
        <td>FREEPLN</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IKJEFT01</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>CRCRDDB</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IKJEFT01</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>LDTTYPE</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEFBR14</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
      <tr>
        <td>4</td>
        <td>RUNTEP2</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IKJEFT01</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>5</td>
        <td>LDTCCAT</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IKJEFT01</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IEFBR14</code></li>
      
  </ul>
  
</div>
  
 




 

 

 