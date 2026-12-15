# FTPJCLS
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>FTPJCL.JCL:1-42</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job JCL que executa transferência de arquivos via FTP entre o mainframe e um servidor remoto. O job estabelece conexão com o servidor FTP utilizando credenciais específicas, navega até o diretório designado e realiza operações de envio (PUT) ou recebimento (GET) de arquivos em formato ASCII. Pode ser facilmente adaptado para diferentes servidores, usuários e operações de transferência conforme necessário para cenários de migração e modernização.



  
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
        <td>STEP1</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>FTP</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>FTP</code></li>
      
  </ul>
  
</div>
  
 




 

 

 