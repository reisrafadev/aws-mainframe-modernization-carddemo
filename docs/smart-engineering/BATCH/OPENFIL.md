# OPENFIL
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>OPENFIL.jcl:1-34</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job batch que executa comandos CEMT (CICS Execution Management Tool) para abrir arquivos específicos na região CICS CICSAWSA. Utiliza o SDSF (System Display and Search Facility) para enviar comandos de abertura dos arquivos TRANSACT, CCXREF, ACCTDAT, CXACAIX e USRSEC, garantindo que todos os recursos de dados necessários estejam disponíveis para operações da aplicação de gerenciamento de cartão de crédito.



  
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
      
  </ul>
  
</div>
  
 




 

 

 