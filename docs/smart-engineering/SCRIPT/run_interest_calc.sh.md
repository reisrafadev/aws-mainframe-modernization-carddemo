# run_interest_calc.sh
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>SCRIPT</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>run_interest_calc.sh:1-37</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>Shell</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Script bash que orquestra um ciclo completo de cálculo de juros no sistema de cartão de crédito, executando uma sequência de jobs JCL através de um túnel FTP para o mainframe. O script valida a disponibilidade do túnel FTP, envia seis jobs em ordem específica (fechamento de arquivos CICS, cálculo de juros, backup de transações, combinação de dados, criação de índices alternativos e reabertura de arquivos) com intervalos de espera entre as execuções para garantir o processamento sequencial correto.


 





## Referências
<div class="badges">

  <a href="/BATCH/TRANIDX" class="badge">TRANIDX</a>

  <a href="/BATCH/INTCALC" class="badge">INTCALC</a>

  <a href="/BATCH/TRANBKP" class="badge">TRANBKP</a>

  <a href="/BATCH/COMBTRAN" class="badge">COMBTRAN</a>

  <a href="/BATCH/CLOSEFIL" class="badge">CLOSEFIL</a>

  <a href="/BATCH/OPENFIL" class="badge">OPENFIL</a>
 
</div>
 

 

 