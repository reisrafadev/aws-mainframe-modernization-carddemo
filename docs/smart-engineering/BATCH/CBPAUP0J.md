# CBPAUP0J
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBPAUP0J.jcl:1-47</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que executa um programa IMS (Information Management System) para deletar autorizações de cartão de crédito expiradas. O job invoca o programa CBPAUP0C através do controlador IMS DFSRRC00 em modo BMP (Batch Message Processing), utilizando o PSB (Program Specification Block) PSBPAUTB para gerenciar o acesso aos dados de autorização. O processamento inclui alocação de bibliotecas de recursos IMS, bibliotecas de programas e geração de logs de execução e diagnóstico.



  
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

  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
 
</div>
 

 

 