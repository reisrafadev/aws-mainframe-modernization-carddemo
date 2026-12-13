# remote_submit.sh
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>SCRIPT</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>remote_submit.sh:1-25</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>Shell</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Script bash que valida e submete arquivos JCL para execução no mainframe através de um túnel FTP. Verifica se o túnel de conexão com o servidor Ensono está ativo, valida a extensão do arquivo (apenas .jcl são aceitos) e realiza o upload do arquivo JCL para a fila de processamento do mainframe utilizando o protocolo FTP na porta local 2121.


 




 

 

 