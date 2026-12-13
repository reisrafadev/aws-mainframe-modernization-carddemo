# CBADMCDJ
<div class="badges">
  <span class="badge"><strong>Tipo</strong>: <code>BATCH</code></span>
  <span class="badge"><strong>Fonte</strong>: <code>CBADMCDJ.jcl:1-167</code></span>
  
    
    <span class="badge"><strong>Language</strong>: <code>JCL</code></span>
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
  
</div>

 


  
  
  
  

  

  

  


## Descrição
Job de criação e configuração de recursos CICS para a aplicação CardDemo. Executa o utilitário DFHCSDUP para definir bibliotecas, mapsets, programas e transações necessários no CSD (CICS System Definition), estabelecendo a estrutura de telas (login, contas, cartões, transações, pagamento de contas e administração) e seus respectivos programas COBOL associados. Inclui definições de transações com IDs específicos (CC00, CCAD, CCT1-CCT4) para roteamento de requisições dentro do ambiente CICS.



  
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
        <td>STEP1</td>
        <td><code>EXEC_PGM</code></td>
        <td>
          <code>DFHCSDUP</code>
          
          
        </td>
        <td>-</td>
      </tr>
    
    </tbody>
  </table>
  
  <p><strong>Dependências:</strong></p>
  <ul>
      
    <li><code>DFHCSDUP</code></li>
      
  </ul>
  
</div>
  
 



## Diagrama
```mermaid
sequenceDiagram
    participant Job as "CBADMCDJ Job"
    participant DFHCSDUP as "DFHCSDUP Program"
    participant CSD as "CICS CSD"
    participant CARDDEMO as "CARDDEMO Group"
    
    Job->>DFHCSDUP: Execute with READWRITE mode
    DFHCSDUP->>CSD: Open DFHCSD dataset
    DFHCSDUP->>CARDDEMO: Define Library COM2DOLL
    DFHCSDUP->>CARDDEMO: Define Mapsets (COSGN00M, COACT00S, COACTVWS, COACTUPS, COACTDES, COTRN00S, COTRNVWS, COTRNVDS, COTRNATS, COBIL00S, COADM00S, COTSTP1S, COTSTP2S, COTSTP3S, COTSTP4S)
    DFHCSDUP->>CARDDEMO: Define Programs (COSGN00C, COACT00C, COACTVWC, COACTUPC, COACTDEC, COTRN00C, COTRNVWC, COTRNVDC, COTRNATC, COBIL00C, COADM00C, COTSTP1C, COTSTP2C, COTSTP3C, COTSTP4C)
    DFHCSDUP->>CARDDEMO: Define Transactions (CCDM, CCT1, CCT2, CCT3, CCT4)
    DFHCSDUP->>CARDDEMO: List Group CARDDEMO
    DFHCSDUP->>CSD: Close DFHCSD dataset
    DFHCSDUP-->>Job: Return completion status
```



## Referências
<div class="badges">

  <a href="/PROGRAM/COACTUPC" class="badge">COACTUPC</a>

  <a href="/PROGRAM/COSGN00C" class="badge">COSGN00C</a>

  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>

  <a href="/PROGRAM/COBIL00C" class="badge">COBIL00C</a>

  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
 
</div>
 

 

 