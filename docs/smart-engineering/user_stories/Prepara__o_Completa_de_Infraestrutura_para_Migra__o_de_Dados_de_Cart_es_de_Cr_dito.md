# Preparação Completa de Infraestrutura para Migração de Dados de Cartões de Crédito

## História de Usuário
Como um administrador de sistemas de migração de dados, eu quero preparar e orquestrar toda a infraestrutura necessária para importar dados de cartões de crédito do arquivo de exportação consolidado, para que os dados sejam validados, normalizados e armazenados de forma segura e estruturada no mainframe.


## Critérios de Aceitação

1. DADO que o job de importação é iniciado QUANDO o cluster VSAM não existe ENTÃO um novo cluster indexado (KSDS) deve ser criado com nome AWS.M2.CARDDEMO.EXPORT.DATA, estrutura de 500 bytes de registro fixo, chave primária de 28 bytes com offset de 4 bytes, alocação de 10 cilindros primários + 5 secundários, e espaço livre de 10% para dados e 10% para índice

2. DADO que um cluster VSAM já existe com o mesmo nome QUANDO o job de importação é iniciado ENTÃO o cluster existente deve ser deletado completamente com flag PURGE antes da criação do novo, garantindo limpeza total mesmo com locks pendentes

3. DADO que o arquivo de exportação consolidado (AWS.M2.CARDDEMO.EXPORT.DATA) está disponível QUANDO o programa CBIMPORT inicia a leitura ENTÃO o arquivo deve ser acessado com disposição DISP=SHR (compartilhado) e processado sequencialmente, identificando e interpretando cada registro independentemente de seu tipo

4. DADO que o arquivo de exportação não existe ou está corrompido QUANDO o programa CBIMPORT tenta acessá-lo ENTÃO uma mensagem de erro detalhada deve ser registrada no arquivo ERROUT (AWS.M2.CARDDEMO.IMPORT.ERRORS) com lrecl=132 e o job deve terminar com código de retorno não-zero

5. DADO que o programa CBIMPORT inicia QUANDO os arquivos de saída são alocados ENTÃO quatro arquivos de dados normalizados devem ser criados com DISP=(NEW,CATLG,DELETE): CUSTOUT (50+25 trilhas), ACCTOUT (50+25 trilhas), XREFOUT (25+10 trilhas), TRNXOUT (100+50 trilhas), todos em UNIT=SYSDA com SPACE=(TRK,(...),RLSE) para liberação automática de espaço não utilizado

6. DADO que espaço em disco SYSDA é insuficiente QUANDO o job tenta alocar espaço para os arquivos de saída ENTÃO o job deve falhar com mensagem de erro de alocação e código de retorno não-zero

7. DADO que o programa CBIMPORT é inicializado QUANDO a rotina de inicialização é executada ENTÃO a data e hora atuais devem ser capturadas no formato YYYY-MM-DD e HH:MM:SS utilizando CURRENT-DATE do COBOL, e sete arquivos devem ser abertos sequencialmente: EXPORT-INPUT (entrada indexada), CUSTOMER-OUTPUT, ACCOUNT-OUTPUT, XREF-OUTPUT, TRANSACTION-OUTPUT, CARD-OUTPUT, e ERROR-OUTPUT (saídas sequenciais)

8. DADO que qualquer arquivo falha na abertura QUANDO a rotina de inicialização verifica o status do arquivo (WS-*-STATUS) ENTÃO uma mensagem de erro deve ser exibida indicando qual arquivo e seu código de status, e o programa deve executar ABEND (encerramento anormal) chamando a rotina CEE3ABD, impedindo prosseguimento com dados incompletos

9. DADO que todos os arquivos são abertos com sucesso QUANDO o programa CBIMPORT inicia o processamento ENTÃO cada registro do arquivo de entrada deve ser lido, validado quanto à integridade estrutural, processado conforme seu tipo (cliente, conta, cartão ou transação), e escrito no arquivo de saída apropriado

10. DADO que o job é submetido QUANDO a orquestração é iniciada ENTÃO o job deve ser configurado com CLASS=A (alta prioridade), MSGCLASS=0 (mensagens de sistema), NOTIFY=&SYSUID (notificação ao usuário), STEPLIB apontando para AWS.M2.CARDDEMO.LOADLIB, e versão do componente CardDemo_v2.0-41-g02a5b3e-251 datada de 2025-10-02 13:43:17 CDT

11. DADO que o job é executado QUANDO qualquer etapa crítica falha (arquivo de entrada não encontrado, espaço insuficiente, erro de abertura de arquivo) ENTÃO o job deve terminar com código de retorno não-zero e mensagem de erro detalhada em SYSOUT

12. DADO que o arquivo anterior com mesmo nome existe QUANDO DISP=(NEW,CATLG,DELETE) é aplicado ENTÃO o arquivo anterior deve ser deletado automaticamente, ou o job deve falhar com erro de disposição se a deleção não for possível

13. DADO que o programa CBIMPORT processa registros QUANDO um erro é encontrado durante o processamento ENTÃO o erro deve ser capturado e registrado no arquivo ERROUT com contexto completo, permitindo rastreamento e análise posterior

14. DADO que o STEPLIB aponta para AWS.M2.CARDDEMO.LOADLIB QUANDO o programa CBIMPORT é invocado ENTÃO o executável CBIMPORT deve estar disponível na biblioteca especificada, caso contrário o job deve falhar com erro de programa não encontrado
 
 


## Cenários de Teste

1. Verificar que o cluster VSAM é criado com sucesso quando não existe, validando estrutura INDEXED (KSDS), tamanho de registro de 500 bytes, chave primária de 28 bytes com offset de 4 bytes, alocação de 10+5 cilindros, e espaço livre de 10%

2. Confirmar que um cluster VSAM existente é deletado completamente com flag PURGE antes da recriação, mesmo quando há locks pendentes, e que SET MAXCC=0 permite continuação do job

3. Validar que o arquivo de exportação consolidado é lido sequencialmente com disposição DISP=SHR, e que cada registro é identificado e interpretado independentemente de seu tipo

4. Confirmar que quando o arquivo de exportação não existe, uma mensagem de erro é registrada em ERROUT com lrecl=132 e o job termina com código de retorno não-zero

5. Verificar que os quatro arquivos de saída (CUSTOUT, ACCTOUT, XREFOUT, TRNXOUT) são alocados com espaço correto em trilhas, DISP=(NEW,CATLG,DELETE), UNIT=SYSDA, e SPACE=(TRK,(...),RLSE)

6. Validar que CUSTOUT recebe 50+25 trilhas, ACCTOUT recebe 50+25 trilhas, XREFOUT recebe 25+10 trilhas, e TRNXOUT recebe 100+50 trilhas

7. Confirmar que cada arquivo de saída possui DCB com RECFM=FB (fixed block), LRECL apropriado, e BLKSIZE=0 para otimização automática

8. Verificar que quando espaço em disco SYSDA é insuficiente, o job falha com mensagem de erro de alocação e código de retorno não-zero

9. Validar que a data e hora atuais são capturadas no formato YYYY-MM-DD e HH:MM:SS utilizando CURRENT-DATE do COBOL durante inicialização

10. Confirmar que sete arquivos são abertos sequencialmente: EXPORT-INPUT (entrada indexada de 500 caracteres), CUSTOMER-OUTPUT, ACCOUNT-OUTPUT, XREF-OUTPUT, TRANSACTION-OUTPUT, CARD-OUTPUT, e ERROR-OUTPUT (saídas sequenciais)

11. Verificar que o status de cada arquivo é verificado (WS-*-STATUS comparado com '00'), e que condition names (WS-EXPORT-OK, WS-CUSTOMER-OK, etc.) facilitam legibilidade do código

12. Validar que quando qualquer arquivo falha na abertura, uma mensagem de erro é exibida indicando qual arquivo e seu código de status, e o programa executa ABEND chamando CEE3ABD

13. Confirmar que o programa não prossegue com dados incompletos ou corrompidos quando há falha na abertura de arquivo

14. Verificar que o job é configurado com CLASS=A (alta prioridade), MSGCLASS=0, NOTIFY=&SYSUID, e STEPLIB apontando para AWS.M2.CARDDEMO.LOADLIB

15. Validar que a versão do componente CardDemo_v2.0-41-g02a5b3e-251 é registrada com data 2025-10-02 13:43:17 CDT

16. Confirmar que quando qualquer etapa crítica falha, o job termina com código de retorno não-zero e mensagem de erro em SYSOUT

17. Verificar que quando arquivo anterior com mesmo nome existe, DISP=(NEW,CATLG,DELETE) deleta automaticamente, ou o job falha com erro de disposição

18. Validar que erros durante processamento de registros são capturados e registrados em ERROUT com contexto completo

19. Confirmar que o executável CBIMPORT está disponível em AWS.M2.CARDDEMO.LOADLIB, caso contrário o job falha com erro de programa não encontrado

20. Verificar que SHAREOPTIONS 2 3 permite leitura concorrente e escrita exclusiva no cluster VSAM

21. Validar que o tratamento de casos extremos (clusters existentes, locks pendentes, espaço insuficiente) é robusto e não causa corrupção de dados

22. Confirmar que a sequência de orquestração é respeitada: validação de entrada → alocação de espaço → leitura sequencial → processamento por tipo → escrita em saída apropriada → captura de erros → finalização com status

23. Verificar que registros de 500 bytes são processados corretamente e que a chave de 28 bytes garante unicidade de identificadores

24. Validar que o arquivo ERROUT com lrecl=132 fornece espaço suficiente para documentação detalhada de erros

25. Confirmar que PURGE garante limpeza completa mesmo com locks pendentes, e que SET MAXCC=0 permite continuação quando deleção falha
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Sistemas"]
    
    Admin -->|Submete Job| JobOrch["Orquestrador de Job<br/>CLASS=A, MSGCLASS=0<br/>CardDemo_v2.0-41-g02a5b3e-251"]
    
    JobOrch -->|Inicia| VSAMPrep["Preparação de Cluster VSAM<br/>AWS.M2.CARDDEMO.EXPORT.DATA"]
    
    VSAMPrep -->|Verifica Existência| VSAMCheck{Cluster VSAM<br/>Existe?}
    
    VSAMCheck -->|Sim| VSAMDelete["Deletar Cluster com PURGE<br/>Limpeza Total com Locks"]
    VSAMCheck -->|Não| VSAMCreate["Criar Novo Cluster KSDS<br/>500 bytes, Chave 28 bytes<br/>10+5 cilindros, 10% livre"]
    
    VSAMDelete --> VSAMCreate
    VSAMCreate -->|Sucesso| FileAlloc["Alocação de Arquivos de Saída"]
    
    FileAlloc -->|Aloca| CustOut["CUSTOUT<br/>50+25 trilhas"]
    FileAlloc -->|Aloca| AcctOut["ACCTOUT<br/>50+25 trilhas"]
    FileAlloc -->|Aloca| XrefOut["XREFOUT<br/>25+10 trilhas"]
    FileAlloc -->|Aloca| TrnxOut["TRNXOUT<br/>100+50 trilhas"]
    
    CustOut --> SpaceCheck{Espaço SYSDA<br/>Suficiente?}
    AcctOut --> SpaceCheck
    XrefOut --> SpaceCheck
    TrnxOut --> SpaceCheck
    
    SpaceCheck -->|Não| ErrorAlloc["Erro de Alocação<br/>Retorno Não-Zero"]
    SpaceCheck -->|Sim| CBImport["Inicialização CBIMPORT<br/>STEPLIB: AWS.M2.CARDDEMO.LOADLIB"]
    
    CBImport -->|Captura| DateTime["Data/Hora Atual<br/>YYYY-MM-DD HH:MM:SS"]
    DateTime -->|Abre| FileOpen["Abertura de 7 Arquivos"]
    
    FileOpen -->|Abre| ExportIn["EXPORT-INPUT<br/>Indexado DISP=SHR"]
    FileOpen -->|Abre| CustOutF["CUSTOMER-OUTPUT"]
    FileOpen -->|Abre| AcctOutF["ACCOUNT-OUTPUT"]
    FileOpen -->|Abre| XrefOutF["XREF-OUTPUT"]
    FileOpen -->|Abre| TrnxOutF["TRANSACTION-OUTPUT"]
    FileOpen -->|Abre| CardOutF["CARD-OUTPUT"]
    FileOpen -->|Abre| ErrorOutF["ERROR-OUTPUT<br/>LRECL=132"]
    
    ExportIn --> StatusCheck{Todos os Arquivos<br/>Abertos com Sucesso?}
    CustOutF --> StatusCheck
    AcctOutF --> StatusCheck
    XrefOutF --> StatusCheck
    TrnxOutF --> StatusCheck
    CardOutF --> StatusCheck
    ErrorOutF --> StatusCheck
    
    StatusCheck -->|Não| ErrorOpen["Erro de Abertura<br/>Registra Status<br/>ABEND CEE3ABD"]
    StatusCheck -->|Sim| Processing["Processamento de Registros"]
    
    Processing -->|Lê Sequencialmente| ReadRec["Leitura de Registro<br/>500 bytes"]
    ReadRec -->|Valida| Validate["Validação de Integridade<br/>Estrutural"]
    Validate -->|Identifica Tipo| TypeCheck{Tipo de Registro?}
    
    TypeCheck -->|Cliente| ProcCust["Processa Cliente<br/>Normaliza Dados"]
    TypeCheck -->|Conta| ProcAcct["Processa Conta<br/>Normaliza Dados"]
    TypeCheck -->|Cartão| ProcCard["Processa Cartão<br/>Normaliza Dados"]
    TypeCheck -->|Transação| ProcTrnx["Processa Transação<br/>Normaliza Dados"]
    
    ProcCust -->|Escreve| CustOutF
    ProcAcct -->|Escreve| AcctOutF
    ProcCard -->|Escreve| CardOutF
    ProcTrnx -->|Escreve| TrnxOutF
    
    CustOutF --> ErrorCapture{Erro no<br/>Processamento?}
    AcctOutF --> ErrorCapture
    CardOutF --> ErrorCapture
    TrnxOutF --> ErrorCapture
    
    ErrorCapture -->|Sim| LogError["Registra Erro em ERROUT<br/>Contexto Completo"]
    ErrorCapture -->|Não| NextRec{Mais Registros?}
    LogError --> NextRec
    
    NextRec -->|Sim| ReadRec
    NextRec -->|Não| Finalize["Finalização<br/>Fecha Todos os Arquivos"]
    
    Finalize -->|Sucesso| ReturnZero["Retorno: 0<br/>Sucesso"]
    ErrorOpen --> ReturnNonZero["Retorno: Não-Zero<br/>Erro"]
    ErrorAlloc --> ReturnNonZero
    LogError --> ReturnNonZero
    
    ReturnZero -->|Notifica| Admin
    ReturnNonZero -->|Notifica| Admin
    
    style Admin fill:#e1f5ff
    style JobOrch fill:#fff3e0
    style VSAMPrep fill:#f3e5f5
    style CBImport fill:#e8f5e9
    style Processing fill:#fce4ec
    style ReturnZero fill:#c8e6c9
    style ReturnNonZero fill:#ffcdd2
    style ErrorOpen fill:#ffcdd2
    style ErrorAlloc fill:#ffcdd2
```
 


## Subtarefas

### Criação de Cluster VSAM para Arquivo de Exportação

Esta subtarefa é responsável pela criação de um cluster VSAM (Virtual Storage Access Method) indexado que servirá como repositório para os dados exportados durante o processo de migração. O componente executa as seguintes operações:

**Regras de Negócio Implementadas:**
- Exclusão segura de clusters existentes antes da criação de novos (com flag PURGE para limpeza completa)
- Definição de estrutura INDEXED (KSDS - Keyed Sequential Data Set) para acesso rápido aos dados
- Configuração de chave primária com 4 bytes de offset e 28 bytes de comprimento, permitindo identificação única de registros
- Alocação de espaço em cilindros (10 cilindros primários + 5 cilindros secundários) para suportar grandes volumes de dados
- Configuração de espaço livre (10% para dados, 10% para índice) para otimizar performance de inserção
- Definição de opções de compartilhamento (SHAREOPTIONS 2 3) permitindo leitura concorrente e escrita exclusiva

**Especificações Técnicas:**
- Tamanho de registro fixo: 500 bytes (tanto para registro mínimo quanto máximo)
- Estrutura: Cluster com componentes DATA e INDEX separados
- Nome do cluster: AWS.M2.CARDDEMO.EXPORT.DATA

**Tratamento de Casos Extremos:**
- Se o cluster já existe, é deletado completamente antes da recriação, evitando conflitos de dados
- SET MAXCC = 0 garante que erros de deleção de clusters inexistentes não interrompam o job

**Validação e Restrições:**
- Tamanho máximo de registro: 500 bytes (limite para dados estruturados de cartão de crédito)
- Chave deve ter exatamente 28 bytes para garantir unicidade de identificadores de clientes/contas

**Mecanismo de Tratamento de Erros:**
- Uso de PURGE para garantir limpeza completa mesmo com locks pendentes
- SET MAXCC = 0 permite continuação do job mesmo se deleção falhar

**Dependências:**
- Programa IDCAMS (IBM Data Management Utility)
- Acesso ao catálogo de datasets do mainframe
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 

### Leitura e Análise de Arquivo de Exportação Multi-Registro

Esta subtarefa é responsável pela leitura do arquivo de exportação consolidado (EXPFILE - AWS.M2.CARDDEMO.EXPORT.DATA) que contém múltiplos registros de dados de clientes, contas, cartões e transações em um único arquivo. O componente CBIMPORT processa este arquivo de entrada sequencialmente, identificando e interpretando cada registro independentemente de seu tipo. A validação inclui verificação de integridade estrutural dos registros, confirmação de que o arquivo está acessível e disponível para leitura com disposição DISP=SHR (compartilhado). O tratamento de erros captura situações onde o arquivo não existe, está corrompido ou inacessível, redirecionando mensagens de erro para o arquivo ERROUT (AWS.M2.CARDDEMO.IMPORT.ERRORS) com registro de lrecl=132 para documentação detalhada. A dependência principal é a disponibilidade do arquivo de exportação e da biblioteca de programa (STEPLIB - AWS.M2.CARDDEMO.LOADLIB) que contém o executável CBIMPORT.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Gerenciamento de Alocação de Espaço em Disco e Disposição de Arquivos

Esta subtarefa gerencia a alocação de espaço em disco e a disposição de arquivos de saída para todos os arquivos de dados normalizados. Para cada arquivo de saída (CUSTOUT, ACCTOUT, XREFOUT, TRNXOUT), o componente define: DISP=(NEW,CATLG,DELETE) - cria novo arquivo, cataloga-o no sistema de arquivos mainframe, e deleta qualquer arquivo anterior com mesmo nome; UNIT=SYSDA - aloca espaço em dispositivo DASD (Direct Access Storage Device) padrão; SPACE=(TRK,(...),RLSE) - aloca espaço em trilhas com liberação automática de espaço não utilizado. Alocações específicas: CUSTOUT recebe 50 trilhas iniciais + 25 trilhas adicionais (total potencial ~75 trilhas), ACCTOUT recebe 50+25 trilhas, XREFOUT recebe 25+10 trilhas (menor volume), TRNXOUT recebe 100+50 trilhas (maior volume esperado). Cada arquivo possui DCB (Data Control Block) específico com RECFM=FB (fixed block), LRECL apropriado, e BLKSIZE=0 (otimização automática). Tratamento de erros: se espaço em disco for insuficiente, o job falha com mensagem de erro de alocação; se arquivo anterior não puder ser deletado, o job falha com erro de disposição. Dependência: disponibilidade de espaço em disco SYSDA e permissões de catálogo do sistema.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Coordenação e Orquestração do Job de Importação

Esta subtarefa coordena a execução geral do job CBIMPORT, orquestrando a sequência de processamento e gerenciando recursos do sistema. O job é definido com parâmetros: CLASS=A (classe de job alta prioridade), MSGCLASS=0 (mensagens de sistema), NOTIFY=&SYSUID (notificação ao usuário que submete o job). O STEPLIB aponta para AWS.M2.CARDDEMO.LOADLIB, garantindo que o programa executável CBIMPORT esteja disponível. A orquestração segue sequência: (1) validação de disponibilidade de arquivo de entrada EXPFILE, (2) alocação de espaço para todos os arquivos de saída, (3) leitura sequencial do arquivo de entrada, (4) processamento de cada registro conforme seu tipo, (5) escrita em arquivo de saída apropriado, (6) captura de erros em ERROUT, (7) finalização com status de conclusão. Tratamento de falhas: se qualquer etapa crítica falhar (ex: arquivo de entrada não encontrado), o job termina com código de retorno não-zero e mensagem de erro em SYSOUT. Dependência: disponibilidade de recursos de sistema (CPU, memória, I/O), permissões de acesso aos datasets, espaço em disco suficiente. Versão do componente: CardDemo_v2.0-41-g02a5b3e-251, data: 2025-10-02 13:43:17 CDT.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Inicialização e Abertura de Arquivos de Importação

Responsável pela inicialização do programa de importação e abertura de todos os arquivos necessários para o processo. O subtask captura a data e hora atuais no formato YYYY-MM-DD e HH:MM:SS, respectivamente, utilizando a função CURRENT-DATE do COBOL. Abre sequencialmente sete arquivos: um arquivo de entrada indexado (EXPORT-INPUT) contendo registros de exportação de 500 caracteres, e seis arquivos de saída sequenciais para dados normalizados (CUSTOMER-OUTPUT, ACCOUNT-OUTPUT, XREF-OUTPUT, TRANSACTION-OUTPUT, CARD-OUTPUT) e um arquivo de erros (ERROR-OUTPUT). Cada operação de abertura verifica o status do arquivo (WS-*-STATUS) comparando com o valor esperado '00' (sucesso). Se qualquer arquivo falhar na abertura, o programa exibe uma mensagem de erro indicando qual arquivo e seu código de status, e então executa um ABEND (encerramento anormal) chamando a rotina CEE3ABD. Este tratamento rigoroso garante que o programa não prossiga com dados incompletos ou corrompidos. As variáveis de status são definidas como condition names (88-level) para facilitar a legibilidade do código (WS-EXPORT-OK, WS-CUSTOMER-OK, etc.). Dependências: acesso ao sistema de arquivos do mainframe, função CURRENT-DATE do COBOL, e rotina de ABEND do sistema.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 
 
 