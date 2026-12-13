# README.md
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>DOCUMENT</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>README.md:1-149</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>Markdown</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
# Documentação do Módulo de Gerenciamento de Tipos de Transação com DB2

Este documento descreve a extensão Transaction Type Management do CardDemo, um módulo opcional que demonstra padrões de integração com DB2 usando SQL estático embarcado em COBOL. O módulo permite que administradores mantenham dados de referência de tipos de transação em tabelas DB2, proporcionando uma abordagem relacional mais robusta para gerenciar metadados de transações enquanto se integra com o sistema de processamento de transações baseado em VSAM existente.

A extensão oferece capacidades de gerenciamento online através de transações CICS (CTTU para adicionar/editar e CTLI para listar/atualizar/deletar tipos de transação) e processamento em batch através de jobs JCL. Demonstra padrões avançados de DB2 incluindo SQL embarcado estático com variáveis host, processamento de cursores bidirecional, operações CRUD completas, integração com o pré-compilador DB2 em ambiente CICS e tratamento adequado de erros via SQLCA. A integração com a aplicação base ocorre através da sincronização de dados (job TRANEXTR extrai dados DB2 para arquivos compatíveis com VSAM), integração com o menu administrativo (opções 5 e 6 no CA00) e manutenção de tipos de transação em ambos os sistemas para otimizar performance operacional.


 





## Referências
<div class="badges">

  <a href="/BATCH/TRANEXTR" class="badge">TRANEXTR</a>

  <a href="/BATCH/MNTTRDB2" class="badge">MNTTRDB2</a>

  <a href="/PROGRAM/COTRTUPC" class="badge">COTRTUPC</a>

  <a href="/PROGRAM/COTRTLIC" class="badge">COTRTLIC</a>

  <a href="/PROGRAM/COBTUPDT" class="badge">COBTUPDT</a>

  <a href="/COPYBOOK/COTRTUP" class="badge">COTRTUP</a>

  <a href="/COPYBOOK/COTRTLI" class="badge">COTRTLI</a>
 
</div>
 

 

 