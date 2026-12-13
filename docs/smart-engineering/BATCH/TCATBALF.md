# TCATBALF
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>TCATBALF.jcl:1-65</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este job batch realiza a inicialização e população do arquivo VSAM de saldos por categoria de transação (TCATBALF) do sistema CardDemo. O processo executa em três etapas: primeiro deleta qualquer arquivo VSAM existente, depois define um novo cluster VSAM com chave de 17 bytes e tamanho de registro fixo de 50 bytes, e finalmente carrega os dados a partir de um arquivo sequencial flat file para o arquivo VSAM indexado, garantindo a disponibilidade de dados de saldos categorizados para operações do sistema de cartão de crédito.



  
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

  <a href="/MARKUP/AWS.M2.CARDDEMO.TCATBALF.PS" class="badge">AWS.M2.CARDDEMO.TCATBALF.PS</a>
 
</div>
 

 

 