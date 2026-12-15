# RACFCMDS
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>RACFCMDS.jcl:1-34</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Programa batch que executa comandos RACF (Resource Access Control Facility) para configurar permissões e controle de acesso no ambiente mainframe do CardDemo. Realiza operações de gerenciamento de segurança, incluindo adição de transações a perfis de controle e associação de usuários a grupos de desenvolvimento, essenciais para estabelecer as credenciais e permissões necessárias para o funcionamento da aplicação de cartão de crédito.



  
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
        <td>TSOBAT</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>IKJEFT01</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
</div>
  
 




 

 

 