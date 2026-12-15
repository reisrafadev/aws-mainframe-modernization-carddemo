# DEFGDGD
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>DEFGDGD.jcl:1-94</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job de inicialização que define e popula Grupos de Dados Geracionais (GDGs) para dados de referência de transações do sistema CardDemo. Executa três ciclos de criação de GDGs (Tipo de Transação, Categoria de Transação e Grupo de Divulgação), cada um com limite de 5 gerações e scratch automático, copiando dados iniciais de datasets de origem para as primeiras gerações dos GDGs usando IEBGENER. Essencial para preparar a infraestrutura de armazenamento de dados de backup necessária para operações do sistema de gerenciamento de cartão de crédito.



  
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
        <td>STEP10</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>2</td>
        <td>STEP20</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEBGENER</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
      <tr>
        <td>3</td>
        <td>STEP30</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
      <tr>
        <td>4</td>
        <td>STEP40</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEBGENER</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
      <tr>
        <td>5</td>
        <td>STEP50</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IDCAMS</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
      <tr>
        <td>6</td>
        <td>STEP60</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IEBGENER</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IDCAMS</code></li>
      
    <li><code>IEBGENER</code></li>
      
  </ul>
  
</div>
  
 





## Referências
<div class="badges">

  <a href="/MARKUP/AWS.M2.CARDDEMO.TRANCATG.PS" class="badge">AWS.M2.CARDDEMO.TRANCATG.PS</a>

  <a href="/BATCH/TRANCATG" class="badge">TRANCATG</a>

  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>

  <a href="/MARKUP/AWS.M2.CARDDEMO.DISCGRP.PS" class="badge">AWS.M2.CARDDEMO.DISCGRP.PS</a>

  <a href="/BATCH/DISCGRP" class="badge">DISCGRP</a>

  <a href="/MARKUP/AWS.M2.CARDDEMO.TRANTYPE.PS" class="badge">AWS.M2.CARDDEMO.TRANTYPE.PS</a>
 
</div>
 

 

 