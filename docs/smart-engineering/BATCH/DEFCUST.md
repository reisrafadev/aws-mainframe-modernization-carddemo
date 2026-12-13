# DEFCUST
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>DEFCUST.jcl:1-47</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
O programa DEFCUST é um job batch que inicializa a estrutura de dados de clientes do sistema CardDemo, preparando o ambiente para operações de gerenciamento de cartões de crédito. Utiliza o IDCAMS para deletar qualquer arquivo VSAM de clientes existente e, em seguida, cria um novo cluster VSAM indexado com capacidade de armazenamento de 500 bytes por registro, configurado com chaves de 10 bytes para acesso otimizado aos dados de clientes. O job estabelece as configurações de compartilhamento e segurança necessárias para suportar múltiplos acessos simultâneos ao arquivo de dados de clientes.



  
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
        <td>STEP05</td>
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
  
 




 

 

 