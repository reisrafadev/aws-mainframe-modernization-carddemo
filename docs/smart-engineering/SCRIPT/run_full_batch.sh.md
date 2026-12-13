# run_full_batch.sh
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>SCRIPT</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>run_full_batch.sh:1-70</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>Shell</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Script de automação que orquestra a execução sequencial de jobs batch para atualizar e processar dados do sistema de cartões de crédito. Realiza a inicialização dos dados através de múltiplos jobs JCL (fechamento de arquivos CICS, atualização de dados de contas, cartões, clientes e transações), seguido pelo processamento principal (postagem de transações, cálculo de juros, backup e consolidação de dados) e finaliza com a abertura dos arquivos em CICS. Utiliza FTP para submeter os jobs ao mainframe através de um túnel SSH, incluindo pausas estratégicas entre execuções para garantir a conclusão de cada etapa antes da próxima.


 





## Referências
<div class="badges">

  <a href="/BATCH/TRANIDX" class="badge">TRANIDX</a>

  <a href="/BATCH/INTCALC" class="badge">INTCALC</a>

  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>

  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>

  <a href="/BATCH/COMBTRAN" class="badge">COMBTRAN</a>

  <a href="/BATCH/POSTTRAN" class="badge">POSTTRAN</a>

  <a href="/BATCH/CUSTFILE" class="badge">CUSTFILE</a>

  <a href="/BATCH/CARDFILE" class="badge">CARDFILE</a>

  <a href="/BATCH/TRANBKP" class="badge">TRANBKP</a>

  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>

  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>

  <a href="/BATCH/DISCGRP" class="badge">DISCGRP</a>

  <a href="/BATCH/DUSRSECJ" class="badge">DUSRSECJ</a>

  <a href="/BATCH/CLOSEFIL" class="badge">CLOSEFIL</a>

  <a href="/BATCH/OPENFIL" class="badge">OPENFIL</a>
 
</div>
 

 

 