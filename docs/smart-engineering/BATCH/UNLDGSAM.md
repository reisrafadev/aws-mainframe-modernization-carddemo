# UNLDGSAM
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>UNLDGSAM.JCL:1-53</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que executa um unload de dados de uma base de dados IMS GSAM (Generalized Sequential Access Method) utilizando o programa DFSRRC00. O job processa a estrutura hierárquica da base de dados de autenticação (PAUTHDB), extraindo dados dos segmentos raiz e filhos para datasets GSAM de destino. Utiliza bibliotecas IMS padrão e bibliotecas customizadas do CardDemo para realizar a operação de exportação de dados, com saída de diagnósticos e erros direcionada para relatórios do sistema.



  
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
  
 





## Referências
<div class="badges">

  <a href="/PROGRAM/DBUNLDGS" class="badge">DBUNLDGS</a>
 
</div>
 

 

 