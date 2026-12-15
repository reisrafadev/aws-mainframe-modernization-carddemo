# Gerenciamento Completo de Referência Cruzada de Cartões

## História de Usuário
Como um administrador de sistema de cartões de crédito, eu quero gerenciar e manter um arquivo de referência cruzada que mapeia cartões para contas e clientes, para que o sistema possa resolver rapidamente qual conta e cliente estão associados a um cartão específico durante operações de transação e autorização.


## Critérios de Aceitação

1. DADO que o sistema necessita processar referências cruzadas de cartões QUANDO o job JCL XREFFILE.jcl é executado ENTÃO o arquivo VSAM KSDS 'AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS' deve ser criado com espaço alocado de 1 cilindro primário e 5 cilindros secundários no volume 'AWSHJ1'

2. DADO que o cluster KSDS foi criado com sucesso QUANDO o Índice Alternativo (AIX) é definido ENTÃO o AIX 'AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX' deve ser criado com chave alternativa de 25 bytes começando na posição 11, permitindo múltiplos registros com o mesmo ID de Conta (NONUNIQUEKEY)

3. DADO que o AIX foi criado QUANDO o PATH de acesso é definido ENTÃO o PATH 'AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH' deve ser criado e mapear corretamente para o índice alternativo, permitindo acesso transparente aos dados

4. DADO que as estruturas VSAM estão definidas QUANDO o comando BLDINDEX é executado ENTÃO o índice alternativo deve ser populado com todas as chaves derivadas dos registros existentes no cluster base, extraindo o ID de Conta da posição 11 com comprimento de 25 bytes

5. DADO que uma busca de referência cruzada é solicitada por ID de Conta QUANDO o programa COBOL executa CICS READ no arquivo CXACAIX com acesso via índice alternativo ACCTID ENTÃO os dados XREF-CUST-ID e XREF-CARD-NUM devem ser extraídos e armazenados em CDEMO-CUST-ID e CDEMO-CARD-NUM respectivamente

6. DADO que a busca retorna DFHRESP(NORMAL) QUANDO os dados são processados ENTÃO a operação deve ser considerada bem-sucedida e os dados de referência cruzada devem estar disponíveis para uso

7. DADO que a busca retorna DFHRESP(NOTFND) QUANDO o tratamento de erro é executado ENTÃO INPUT-ERROR deve ser definido como verdadeiro, FLG-ACCTFILTER-NOT-OK deve ser ativado, e uma mensagem de erro deve ser construída no formato: 'Account:[ID_CONTA] not found in Cross ref file. Resp:[RESP_CODE] Reas:[REASON_CODE]'

8. DADO que um erro de I/O ou timeout ocorre QUANDO o tratamento de erro é executado ENTÃO uma mensagem de erro deve ser formatada como 'File Error: READ on CXACAIX returned RESP [RESP_CODE],RESP2 [REASON_CODE]'

9. DADO que o programa CBACT03C necessita ler o arquivo VSAM QUANDO a execução é iniciada ENTÃO o arquivo CARDXREF.VSAM.KSDS deve ser acessado do dataset AWS.M2.CARDDEMO com modo compartilhado (DISP=SHR), permitindo leitura simultânea por múltiplos processos

10. DADO que o programa CBACT03C está em execução QUANDO registros são processados ENTÃO todos os registros de referência cruzada devem ser processados sequencialmente e mensagens de diagnóstico devem ser direcionadas para SYSOUT

11. DADO que estruturas VSAM de referência cruzada podem existir previamente QUANDO o job é executado pela primeira vez ENTÃO o cluster KSDS 'AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS' e o índice alternativo 'AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX' devem ser deletados com segurança, e se o código de retorno máximo (MAXCC) for menor ou igual a 08, o status deve ser normalizado para 0 (sucesso)

12. DADO que o arquivo de referência cruzada foi atualizado QUANDO validações de integridade são executadas ENTÃO não devem existir cartões órfãos (sem conta associada) e não devem existir referências duplicadas

13. DADO que o arquivo de referência cruzada depende de dados de cartões e contas QUANDO o job XREFFILE.jcl é executado ENTÃO ele deve ser executado apenas após a conclusão bem-sucedida de CARDFILE.jcl e ACCTFILE.jcl para garantir que todos os cartões e contas referenciados existem

14. DADO que o cluster KSDS foi criado QUANDO operações de compartilhamento são consideradas ENTÃO as opções SHAREOPTIONS(2 3) devem permitir múltiplos leitores simultâneos e um escritor, com flag ERASE para limpeza segura de espaço liberado

15. DADO que o índice alternativo foi criado QUANDO futuras inserções são necessárias ENTÃO o espaço livre (FREESPACE) de 10% primário e 20% secundário deve acomodar futuras inserções sem reorganização frequente

16. DADO que o índice alternativo está configurado QUANDO registros são inseridos ou atualizados no cluster base ENTÃO o flag UPGRADE deve garantir que o índice alternativo seja automaticamente atualizado
 
 


## Cenários de Teste

1. Verificar que o cluster KSDS é criado com chave de 16 bytes começando na posição 0 e tamanho de registro fixo de 50 bytes quando o job JCL é executado

2. Confirmar que o AIX permite múltiplos cartões associados à mesma conta quando registros com IDs de Conta duplicados são inseridos

3. Validar que o PATH de acesso funciona corretamente permitindo que programas COBOL abram o PATH em vez do AIX diretamente

4. Verificar que o BLDINDEX popula corretamente o índice alternativo com todas as chaves derivadas dos registros existentes

5. Confirmar que uma busca por ID de Conta retorna todos os cartões associados àquela conta quando múltiplos cartões estão vinculados

6. Validar que a mensagem de erro 'Account not found' é gerada corretamente quando DFHRESP(NOTFND) é retornado

7. Verificar que a mensagem de erro 'File Error' é gerada corretamente quando erros de I/O ou timeout ocorrem

8. Confirmar que o programa CBACT03C processa todos os registros sequencialmente quando o arquivo VSAM é lido

9. Validar que o acesso compartilhado (DISP=SHR) permite múltiplos processos lerem simultaneamente sem bloqueios exclusivos

10. Verificar que estruturas VSAM existentes são deletadas com segurança e o status é normalizado para 0 mesmo quando os arquivos não existem

11. Confirmar que não existem cartões órfãos após a atualização do arquivo de referência cruzada

12. Validar que não existem referências duplicadas após a atualização do arquivo de referência cruzada

13. Verificar que o job XREFFILE.jcl falha ou aguarda se CARDFILE.jcl ou ACCTFILE.jcl não foram concluídos com sucesso

14. Confirmar que o SHAREOPTIONS(2 3) permite múltiplos leitores simultâneos quando várias aplicações acessam o arquivo

15. Validar que o FREESPACE de 10% primário e 20% secundário acomoda futuras inserções sem reorganização frequente

16. Verificar que o flag UPGRADE mantém o índice alternativo sincronizado quando registros são inseridos no cluster base

17. Confirmar que dados XREF-CUST-ID e XREF-CARD-NUM são extraídos corretamente quando DFHRESP(NORMAL) é retornado

18. Validar que INPUT-ERROR e FLG-ACCTFILTER-NOT-OK são ativados corretamente quando a conta não é encontrada

19. Verificar que o arquivo CARDXREF.VSAM.KSDS está acessível no dataset AWS.M2.CARDDEMO quando o programa CBACT03C é executado

20. Confirmar que mensagens de diagnóstico são direcionadas para SYSOUT durante a execução do programa CBACT03C

21. Validar que a chave alternativa de 25 bytes é extraída corretamente da posição 11 durante o BLDINDEX

22. Verificar que o cluster KSDS rejeita registros com chaves duplicadas mantendo a integridade referencial

23. Confirmar que o PATH mapeia corretamente para o AIX e permite navegação transparente através do índice alternativo

24. Validar que o job é idempotente e pode ser executado múltiplas vezes sem efeitos colaterais

25. Verificar que o programa CBACT03C está presente e compilado na LOADLIB AWS.M2.CARDDEMO.LOADLIB antes da execução
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Sistema"]
    
    Admin -->|Executa Job| JCL["Job JCL XREFFILE.jcl"]
    
    JCL -->|Valida Dependências| DepCheck["Verificação de Dependências<br/>CARDFILE.jcl + ACCTFILE.jcl"]
    DepCheck -->|Sucesso| CreateVSAM["Criação de Estruturas VSAM"]
    
    CreateVSAM -->|Aloca Espaço| KSDS["Cluster KSDS<br/>AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS<br/>Chave: 16 bytes pos 0<br/>Registro: 50 bytes"]
    
    CreateVSAM -->|Define Índice| AIX["Índice Alternativo AIX<br/>AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX<br/>Chave: 25 bytes pos 11<br/>NONUNIQUEKEY"]
    
    CreateVSAM -->|Mapeia Acesso| PATH["PATH de Acesso<br/>AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH"]
    
    KSDS -->|Popula Índice| BLDINDEX["Comando BLDINDEX<br/>Extrai chaves alternativas"]
    AIX -->|Referencia| BLDINDEX
    BLDINDEX -->|Atualiza| AIX
    
    PATH -->|Permite Acesso| CobolProgram["Programa COBOL CBACT03C"]
    
    CobolProgram -->|READ via AIX| QueryAcct["Busca por ID de Conta<br/>CICS READ CXACAIX"]
    
    QueryAcct -->|DFHRESP NORMAL| SuccessPath["Sucesso<br/>Extrai XREF-CUST-ID<br/>Extrai XREF-CARD-NUM"]
    QueryAcct -->|DFHRESP NOTFND| ErrorNotFound["Erro: Conta Não Encontrada<br/>INPUT-ERROR = TRUE<br/>FLG-ACCTFILTER-NOT-OK = TRUE"]
    QueryAcct -->|Erro I/O ou Timeout| ErrorIO["Erro: Falha de I/O<br/>Timeout ou Erro de Arquivo"]
    
    SuccessPath -->|Retorna Dados| ResultData["Dados de Referência Cruzada<br/>CDEMO-CUST-ID<br/>CDEMO-CARD-NUM"]
    
    ErrorNotFound -->|Formata Mensagem| MsgNotFound["Mensagem: Account:[ID] not found<br/>Resp:[CODE] Reas:[REASON]"]
    ErrorIO -->|Formata Mensagem| MsgError["Mensagem: File Error<br/>READ RESP [CODE],RESP2 [REASON]"]
    
    MsgNotFound -->|Saída| SYSOUT1["SYSOUT<br/>Diagnóstico"]
    MsgError -->|Saída| SYSOUT2["SYSOUT<br/>Diagnóstico"]
    ResultData -->|Saída| SYSOUT3["SYSOUT<br/>Diagnóstico"]
    
    KSDS -->|Acesso Compartilhado| SharedAccess["SHAREOPTIONS 2 3<br/>Múltiplos Leitores<br/>Um Escritor"]
    SharedAccess -->|Permite| MultiProcess["Múltiplos Processos<br/>Leitura Simultânea"]
    
    KSDS -->|Espaço Livre| FreeSpace["FREESPACE<br/>10% Primário<br/>20% Secundário"]
    AIX -->|Espaço Livre| FreeSpace
    
    KSDS -->|Flag UPGRADE| AutoUpdate["Atualização Automática<br/>AIX sincronizado com<br/>inserções/atualizações"]
    
    KSDS -->|Validação| Integrity["Validação de Integridade<br/>Sem cartões órfãos<br/>Sem referências duplicadas"]
    
    Integrity -->|Resultado| FinalStatus["Status Final<br/>Sucesso ou Falha"]
    
    style Admin fill:#e1f5ff
    style JCL fill:#fff3e0
    style KSDS fill:#f3e5f5
    style AIX fill:#f3e5f5
    style PATH fill:#f3e5f5
    style CobolProgram fill:#e8f5e9
    style ResultData fill:#c8e6c9
    style MsgNotFound fill:#ffcdd2
    style MsgError fill:#ffcdd2
    style FinalStatus fill:#b2dfdb
```
 


## Subtarefas

### Busca de Referência Cruzada de Cartão por ID de Conta

Esta subtarefa recupera informações de referência cruzada entre conta e cartão do arquivo CXACAIX (Card Cross Reference com índice alternativo por ID de conta). O processo utiliza CICS READ com acesso via índice alternativo ACCTID, usando WS-CARD-RID-ACCT-ID-X (11 dígitos) como chave de busca. Se DFHRESP(NORMAL) é retornado, os dados XREF-CUST-ID e XREF-CARD-NUM são extraídos e armazenados em CDEMO-CUST-ID e CDEMO-CARD-NUM respectivamente. Se DFHRESP(NOTFND) é retornado, indica que a conta não existe no arquivo de referência cruzada - neste caso, INPUT-ERROR é definido como verdadeiro, FLG-ACCTFILTER-NOT-OK é ativado, e uma mensagem de erro é construída: 'Account:[ID_CONTA] not found in Cross ref file. Resp:[RESP_CODE] Reas:[REASON_CODE]'. Para qualquer outro código de resposta CICS (erro de I/O, timeout, etc.), a mensagem de erro é formatada como 'File Error: READ on CXACAIX returned RESP [RESP_CODE],RESP2 [REASON_CODE]'. Esta subtarefa é crítica pois estabelece o vínculo entre a conta solicitada e o cliente associado.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Leitura e Processamento do Arquivo VSAM de Referência Cruzada

Este subtask é responsável pela execução do programa COBOL CBACT03C que realiza a leitura do arquivo VSAM KSDS (Keyed Sequential Data Set) contendo dados de referência cruzada de cartões de crédito. O componente JCL (Job Control Language) READXREF orquestra a execução deste programa em ambiente mainframe.

Funcionalidades principais:
- Acessa o arquivo VSAM CARDXREF.VSAM.KSDS localizado no dataset AWS.M2.CARDDEMO através de acesso compartilhado (DISP=SHR)
- Executa o programa CBACT03C a partir da biblioteca de carga (LOADLIB) AWS.M2.CARDDEMO.LOADLIB
- Processa registros de referência cruzada que mapeiam relacionamentos entre cartões de crédito e outras entidades do sistema

Regras de negócio implementadas:
- O arquivo VSAM utiliza estrutura KSDS (Keyed Sequential Data Set), garantindo acesso sequencial e por chave aos registros de referência cruzada
- Os dados são acessados em modo compartilhado (SHR), permitindo leitura simultânea por múltiplos processos sem bloqueios exclusivos
- O programa processa todos os registros disponíveis no arquivo de referência cruzada de forma sequencial

Validação de entrada:
- O arquivo XREFFILE deve estar disponível e acessível no dataset especificado
- O programa CBACT03C deve estar presente e compilado na LOADLIB
- O arquivo VSAM deve estar em estado consistente e não corrompido

Tratamento de erros:
- Saída de diagnóstico direcionada para SYSOUT para monitoramento de execução
- Saída de impressão (SYSPRINT) captura mensagens de processamento e erros do programa
- Falhas na localização do arquivo ou programa resultam em abortamento do job com código de retorno apropriado
- Erros de I/O no arquivo VSAM são reportados através dos datasets de saída

Dependências:
- Depende da disponibilidade do programa compilado CBACT03C na LOADLIB
- Depende da integridade e disponibilidade do arquivo VSAM CARDXREF.VSAM.KSDS
- Integra-se com o sistema de processamento em lote mainframe (JES - Job Entry Subsystem)
- Faz parte do fluxo de processamento CardDemo versão 1.0-15-g27d6c6f-68

Características técnicas:
- Classe de job: A (prioridade padrão)
- Classe de mensagem: 0 (sem mensagens de alocação)
- Notificação ao usuário submissor ao término da execução
- Compatível com ambiente AWS para modernização de mainframe
 

#### Referências
<div class="badges">
  <a href="/BATCH/READXREF" class="badge">READXREF</a>
</div>
 

### Atualização do Arquivo de Referência Cruzada de Cartões

Subtarefa que executa o job JCL 'XREFFILE.jcl' para atualizar o arquivo de referência cruzada que mapeia cartões para contas e clientes no mainframe. Este arquivo mantém os relacionamentos entre números de cartão, números de conta e identificadores de cliente, permitindo que o sistema resolva rapidamente qual conta e cliente estão associados a um cartão específico durante operações de transação. O job é processado como um trabalho JES. A referência cruzada é crítica para operações de autorização onde o sistema recebe um número de cartão e precisa identificar a conta e cliente associados. A subtarefa depende da atualização prévia do arquivo mestre de cartões e do arquivo mestre de contas para garantir que os relacionamentos sejam válidos. Qualquer inconsistência neste arquivo pode resultar em transações roteadas para contas incorretas ou falhas de autorização.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Atualização de Referência Cruzada de Cartões

Executa o job JCL 'XREFFILE.jcl' para atualizar o arquivo de referência cruzada que mapeia cartões para contas e clientes. Este arquivo é crítico para operações de lookup rápido durante o processamento de transações. O job reconstrói os índices de referência cruzada garantindo que cada cartão pode ser rapidamente associado à sua conta e cliente correspondente. Valida que não existem cartões órfãos (sem conta associada) e que não existem referências duplicadas. Dependências: Depende da conclusão de CARDFILE.jcl e ACCTFILE.jcl para garantir que todos os cartões e contas referenciados existem.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Limpeza de Arquivo VSAM de Referência Cruzada Existente

Esta subtarefa é responsável pela exclusão segura de estruturas VSAM (Virtual Storage Access Method) de referência cruzada de cartões que possam existir previamente no sistema. O processo executa em duas etapas: primeiro deleta o cluster KSDS (Keyed Sequential Data Set) principal denominado 'AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS', e em seguida deleta o índice alternativo (AIX - Alternate Index) denominado 'AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX'. A lógica de tratamento de erros implementa a regra de negócio: se o código de retorno máximo (MAXCC) for menor ou igual a 08, o status é normalizado para 0, indicando sucesso mesmo se o arquivo não existir (cenário esperado na primeira execução). Esta abordagem evita falhas de execução quando os arquivos não existem previamente, permitindo que o job seja idempotente. A subtarefa garante um estado limpo antes da criação de novas estruturas de dados.
 

#### Referências
<div class="badges">
  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>
</div>
 

### Criação de Cluster VSAM KSDS para Referência Cruzada

Esta subtarefa define e cria um novo cluster VSAM KSDS (Keyed Sequential Data Set) para armazenar dados de referência cruzada de cartões. As especificações técnicas incluem: alocação de espaço de 1 cilindro primário e 5 cilindros secundários no volume 'AWSHJ1'; chave de 16 bytes começando na posição 0; tamanho de registro fixo de 50 bytes (mínimo e máximo); opções de compartilhamento SHAREOPTIONS(2 3) permitindo múltiplos leitores simultâneos e um escritor; flag ERASE para limpeza segura de espaço liberado; estrutura INDEXED para acesso por chave. O cluster é organizado em dois componentes: DATA (dados propriamente ditos) e INDEX (índice para busca rápida). A chave de 16 bytes é o identificador único para cada registro de referência cruzada, permitindo acesso direto e sequencial aos dados. A validação implícita garante que registros com chaves duplicadas não podem ser inseridos, mantendo a integridade referencial.
 

#### Referências
<div class="badges">
  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>
</div>
 

### Criação de Índice Alternativo por ID de Conta

Esta subtarefa define um Índice Alternativo (AIX - Alternate Index) sobre o cluster KSDS principal, indexando registros pelo ID de Conta. As especificações incluem: chave alternativa de 25 bytes começando na posição 11 do registro (KEYS(11,25)); tipo NONUNIQUEKEY permitindo múltiplos registros com o mesmo ID de conta (um cartão pode estar associado a múltiplas contas ou vice-versa); flag UPGRADE garantindo que o índice alternativo seja automaticamente atualizado quando o cluster base é modificado; tamanho de registro de 50 bytes; espaço livre (FREESPACE) de 10% primário e 20% secundário para acomodar futuras inserções sem reorganização frequente; alocação de 5 cilindros primários e 1 cilindro secundário no volume 'AWSHJ1'. A relação RELATE vincula este índice ao cluster base 'AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS'. O índice alternativo permite buscas eficientes por ID de Conta sem necessidade de varredura sequencial completa, suportando consultas como 'encontrar todos os cartões para uma conta específica'. A regra NONUNIQUEKEY é essencial para o modelo de negócio onde múltiplos cartões podem estar associados a uma única conta.
 

#### Referências
<div class="badges">
  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>
</div>
 

### Definição de Caminho de Acesso para Índice Alternativo

Esta subtarefa cria um PATH (caminho de acesso) que relaciona o Índice Alternativo (AIX) ao cluster base KSDS, permitindo que aplicações acessem dados através do índice alternativo como se fosse um arquivo independente. O PATH denominado 'AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH' mapeia para o índice alternativo 'AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX'. Esta abstração é fundamental na arquitetura VSAM, pois permite que programas COBOL e outras linguagens abram o PATH em vez do AIX diretamente, simplificando a lógica de acesso aos dados. Quando um programa abre o PATH e executa uma leitura sequencial ou busca por chave, o VSAM automaticamente navega através do índice alternativo e retorna registros do cluster base. A validação implícita garante que o PATHENTRY referencia um AIX válido e relacionado ao cluster correto. Esta subtarefa é essencial para suportar múltiplos padrões de acesso aos dados de referência cruzada sem duplicação de dados.
 

#### Referências
<div class="badges">
  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>
</div>
 

### Construção de Índice Alternativo com Dados Existentes

Esta subtarefa executa o comando BLDINDEX (Build Index) para popular o Índice Alternativo com chaves derivadas de todos os registros existentes no cluster base KSDS. O processo lê sequencialmente cada registro do cluster 'AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS', extrai a chave alternativa (ID de Conta) da posição 11 com comprimento de 25 bytes, e constrói as estruturas de índice no arquivo 'AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX'. A operação BLDINDEX é otimizada para processamento em lote e é significativamente mais rápida do que inserir registros individuais. Validações incluem: verificação de que o cluster base contém dados válidos, que a chave alternativa está bem definida, e que não há conflitos de integridade referencial. Se o cluster base estiver vazio, o índice alternativo é criado vazio, pronto para receber dados futuros. Se houver registros com chaves alternativas inválidas ou malformadas, a operação falha e reporta o número de registro problemático. Esta subtarefa é executada uma única vez após a migração de dados e estabelece o índice alternativo em estado operacional.
 

#### Referências
<div class="badges">
  <a href="/BATCH/XREFFILE" class="badge">XREFFILE</a>
</div>
 
 
 