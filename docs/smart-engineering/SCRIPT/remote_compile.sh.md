# remote_compile.sh
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>SCRIPT</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>remote_compile.sh:1-43</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>Shell</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Script de automação que facilita a compilação remota de programas COBOL no mainframe através de um túnel FTP. Valida a disponibilidade da conexão com o servidor Ensono, substitui parâmetros dinâmicos em um template JCL (Job Control Language) e envia o job de compilação via FTP. Suporta apenas arquivos com extensão `.cbl` e realiza tratamento de erros para falhas na substituição de templates e na transmissão.


 




 

 

 