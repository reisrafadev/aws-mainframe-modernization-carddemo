# git-addSrcVersionInfo.sh
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>SCRIPT</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>git-addSrcVersionInfo.sh:1-103</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>Shell</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Este script automatiza a inserção ou atualização de informações de versão da aplicação CardDemo nos arquivos de código-fonte armazenados no repositório Git. O script extrai metadados do Git (tags, histórico de commits e timestamp) para gerar uma string de versão padronizada e a insere como comentário no arquivo de origem, detectando automaticamente o tipo de arquivo (COBOL, JCL, BMS, Python, etc.) para aplicar a sintaxe de comentário apropriada. Caso a informação de versão já exista no arquivo, o script a atualiza; caso contrário, adiciona um novo bloco de comentário com os dados de versão, tratando também conversões entre formatos de arquivo DOS e Unix.


 




 

 

 