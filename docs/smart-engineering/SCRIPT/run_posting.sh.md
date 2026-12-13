# run_posting.sh
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>SCRIPT</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>run_posting.sh:1-37</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>Shell</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Script de automação que orquestra a execução de uma sequência de jobs JCL para o processamento de transações de cartão de crédito no mainframe. Valida a disponibilidade do túnel FTP para Ensono, então submete sete jobs em ordem específica através de FTP, incluindo fechamento/abertura de arquivos CICS, atualização de arquivos mestres (contas e transações), processamento de saldos de categorias e execução do job principal de posting de transações (POSTTRAN). Implementa pausas estratégicas entre jobs para garantir sincronização adequada e conclusão de processamentos dependentes.


 





## Referências
<div class="badges">

  <a href="/BATCH/TRANIDX" class="badge">TRANIDX</a>

  <a href="/BATCH/TRANBKP" class="badge">TRANBKP</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>

  <a href="/BATCH/POSTTRAN" class="badge">POSTTRAN</a>

  <a href="/BATCH/CLOSEFIL" class="badge">CLOSEFIL</a>

  <a href="/BATCH/OPENFIL" class="badge">OPENFIL</a>
 
</div>
 

 

 