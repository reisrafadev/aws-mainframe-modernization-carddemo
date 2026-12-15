# TRANEXTR
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>TRANEXTR.jcl:1-122</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este job em lote executa a extração diária de dados de referência de tipos de transação do banco de dados DB2, necessários para a geração de relatórios transacionais. O processo realiza backup das versões anteriores dos arquivos de referência em Generational Data Groups (GDG), deleta os arquivos da execução anterior e extrai dados atualizados das tabelas TRANSACTION_TYPE e TRANSACTION_TYPE_CATEGORY, formatando-os em arquivos sequenciais para consumo pelos programas de relatório. As mudanças nos dados de referência refletem nos relatórios apenas após a execução deste batch diário.



  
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
          <code>IEBGENER</code>
          
          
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
          <code>IEFBR14</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
      <tr>
        <td>4</td>
        <td>STEP40</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IKJEFT01</code>
          
          
        </td>
        <td><code>0,NE</code></td>
      </tr>
    
      <tr>
        <td>5</td>
        <td>STEP50</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IKJEFT01</code>
          
          
        </td>
        <td><code>4,LT</code></td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>IEBGENER</code></li>
      
    <li><code>IEFBR14</code></li>
      
  </ul>
  
</div>
  
 





## Referências
<div class="badges">

  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>

  <a href="/BATCH/TRANCATG" class="badge">TRANCATG</a>
 
</div>
 

 

 