# upld_module.sh
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>SCRIPT</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>upld_module.sh:1-39</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>Shell</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Script de upload de módulos para o sistema mainframe CardDemo que automatiza o envio de arquivos de código-fonte para a biblioteca PDS (Partitioned Data Set) na plataforma mainframe via FTP. O script valida a disponibilidade do túnel FTP para Ensono, extrai o nome do módulo do caminho fornecido, formata o arquivo com preenchimento de espaços para conformidade com o padrão mainframe (reclen = 80) e executa a transferência do arquivo para o dataset apropriado baseado no tipo de módulo especificado.


 





## Referências
<div class="badges">

  <a href="/CODE/pad.awk" class="badge">pad.awk</a>
 
</div>
 

 

 