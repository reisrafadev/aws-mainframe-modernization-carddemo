# Configuração e Administração Completa do Sistema de Cartão de Crédito CardDemo

## História de Usuário
Como administrador do sistema de cartão de crédito, eu quero configurar e inicializar completamente o ambiente CardDemo no mainframe, incluindo criação de banco de dados, estruturas de dados geracionais, arquivos VSAM, índices e abertura de recursos CICS, para que o sistema esteja pronto para processar transações de cartão de crédito com integridade de dados e conformidade regulatória.


## Critérios de Aceitação

1. DADO que o subsistema DB2 DAZ1 está disponível E o STOGROUP AWST1STG existe QUANDO o job de criação do banco de dados CARDDEMO é executado ENTÃO o banco de dados é criado com sucesso no DB2 e está pronto para receber dados

2. DADO que o programa IDCAMS está disponível QUANDO as 6 bases GDG são definidas (TRANSACT.BKUP, TRANSACT.DALY, TRANREPT, TCATBALF.BKUP, SYSTRAN, TRANSACT.COMBINED) ENTÃO cada GDG é criada com LIMIT(5) e SCRATCH ativado, mantendo apenas 5 gerações com limpeza automática de versões antigas

3. DADO que o arquivo sequencial AWS.M2.CARDDEMO.DISCGRP.PS contém dados de grupos de divulgação QUANDO o job de backup de grupos de divulgação é executado ENTÃO um GDG DISCGRP.BKUP é criado e os dados são copiados para a primeira geração com LRECL=50 e BLKSIZE=500

4. DADO que o volume AWSHJ1 possui espaço disponível QUANDO o arquivo VSAM KSDS para grupos de divulgação é inicializado ENTÃO o arquivo anterior é deletado, um novo cluster VSAM é criado com chave de 16 bytes e tamanho de registro de 50 bytes, e dados são carregados via REPRO

5. DADO que o arquivo de catálogo anterior AWS.M2.CARDDEMO.LISTCAT existe QUANDO a limpeza de catálogo é executada ENTÃO o arquivo é deletado com disposição (MOD,DELETE,DELETE) e espaço é liberado

6. DADO que o catálogo do mainframe contém datasets com prefixo AWS.M2.CARDDEMO QUANDO o relatório de catálogo é gerado ENTÃO um relatório completo com todos os datasets é criado em FBA com LRECL=133 e catalogado com sucesso

7. DADO que a região CICS CICSAWSA está ativa E os arquivos TRANSACT, CCXREF, ACCTDAT, CXACAIX, USRSEC estão disponíveis QUANDO o job OPENFIL é executado ENTÃO todos os cinco arquivos são abertos no estado OPE e estão disponíveis para transações

8. DADO que o programa PAUDBUNL está sendo inicializado QUANDO o procedimento 1000-INITIALIZE é executado ENTÃO a data atual (YYMMDD) e dia do ano (YYDDD) são obtidos do sistema, variáveis de controle são inicializadas com valores zero, flags de erro são setadas como 'N', e os arquivos de saída OPFILE1 e OPFILE2 são abertos com sucesso

9. DADO que ocorre um erro durante a execução do programa PAUDBUNL QUANDO o procedimento 9999-ABEND é acionado ENTÃO mensagem de erro é exibida, RETURN-CODE é setado para 16, e o programa retorna ao chamador com status de abend

10. DADO que o programa PAUDBUNL conclui sua execução QUANDO o procedimento 4000-FILE-CLOSE é executado ENTÃO OPFILE1 e OPFILE2 são fechados com verificação de status, mensagens de sucesso ou erro são exibidas, e o programa encerra normalmente

11. DADO que o túnel FTP para o servidor Ensono está configurado QUANDO a validação de conectividade é executada ENTÃO o comando 'ps f | grep -c "2121:"' retorna valor maior que 1, confirmando que o túnel está ativo

12. DADO que o túnel FTP não está em execução QUANDO a validação de conectividade é executada ENTÃO o script encerra com mensagem de erro 'FTP tunnel not active' e nenhuma operação de upload é iniciada

13. DADO que todos os arquivos CICS estão abertos QUANDO o job CLOSEFIL.jcl é executado ENTÃO todos os arquivos são fechados com sucesso, locks são liberados, e o sistema aguarda 5 segundos antes de prosseguir

14. DADO que os arquivos CICS estão fechados QUANDO o job DISCGRP.jcl é executado ENTÃO os grupos de divulgação são atualizados com conformidade regulatória validada

15. DADO que o arquivo de transações está consolidado QUANDO o job TRANIDX.jcl é executado ENTÃO índices alternativos são criados para acesso por número de cartão, data, tipo e valor, com validação de integridade referencial

16. DADO que todo o processamento em lote foi concluído QUANDO o job OPENFIL.jcl é executado ENTÃO todos os arquivos são reabertos no estado OPE, o sistema retorna ao estado operacional, e aplicações CICS podem acessar dados atualizados

17. DADO que um módulo precisa ser enviado para o mainframe QUANDO os parâmetros module_path e module_type são validados ENTÃO ambos os parâmetros devem estar preenchidos, caso contrário o script encerra com mensagem de erro específica

18. DADO que module_path está vazio QUANDO a validação de parâmetros é executada ENTÃO mensagem 'Missing module_path parameter' é exibida e o script encerra

19. DADO que module_type está vazio QUANDO a validação de parâmetros é executada ENTÃO mensagem 'Missing module_type parameter' é exibida e o script encerra

20. DADO que ambos os parâmetros estão preenchidos QUANDO a validação de parâmetros é executada ENTÃO o caminho do PDS é construído no formato 'AWS.M2.CARDDEMO.$module_type($module_name)' e o processamento continua

21. DADO que o arquivo de origem não existe QUANDO o job de cópia de dados é executado ENTÃO o job falha com mensagem de erro apropriada e o processamento é interrompido

22. DADO que ocorre erro de sintaxe SQL QUANDO o job de criação do banco de dados é executado ENTÃO o erro é capturado em SYSPRINT, SYSTSPRT e SYSUDUMP para diagnóstico

23. DADO que uma GDG já existe QUANDO o comando de definição de GDG é executado ENTÃO LASTCC=12 é retornado, SET MAXCC=0 converte em aviso não-crítico, e o job continua executando (idempotência)

24. DADO que o espaço em disco está insuficiente QUANDO a alocação de espaço é solicitada ENTÃO o job falha com mensagem de erro de espaço insuficiente

25. DADO que múltiplos leitores acessam o arquivo VSAM simultaneamente QUANDO SHAREOPTIONS(2 3) está configurado ENTÃO múltiplos leitores são permitidos com um escritor, com controle de integridade pelo sistema operacional

26. DADO que o arquivo VSAM é marcado para ERASE QUANDO espaço é liberado ENTÃO a limpeza segura é executada e dados antigos não podem ser recuperados

27. DADO que o relatório de catálogo não encontra datasets com o prefixo especificado QUANDO LISTCAT é executado ENTÃO um relatório vazio é gerado sem erros

28. DADO que o acesso ao catálogo é negado QUANDO LISTCAT é executado ENTÃO mensagens de erro de permissão são exibidas em SYSPRINT

29. DADO que o arquivo de saída não pode ser catalogado QUANDO a disposição (NEW,CATLG,DELETE) é aplicada ENTÃO o arquivo é deletado automaticamente

30. DADO que a região CICS CICSAWSA não está disponível QUANDO o job OPENFIL é executado ENTÃO o job falha com mensagem de erro de região indisponível

31. DADO que um arquivo crítico não está fisicamente disponível QUANDO o job OPENFIL tenta abrir ENTÃO o job retorna código de erro específico e o arquivo permanece fechado

32. DADO que a sequência de abertura de arquivos é crítica QUANDO múltiplos arquivos são abertos ENTÃO a ordem de execução é mantida para evitar dependências circulares

33. DADO que o programa PAUDBUNL recebe parâmetros de entrada (PRM-INFO) QUANDO a inicialização é executada ENTÃO valores como P-EXPIRY-DAYS, P-CHKP-FREQ e P-DEBUG-FLAG são processados corretamente

34. DADO que o contador WS-NO-CHKP é inicializado QUANDO checkpoints são processados ENTÃO o contador é incrementado a cada checkpoint e registrado para auditoria

35. DADO que o arquivo OPFILE1 falha ao abrir QUANDO 4000-FILE-CLOSE é executado ENTÃO mensagem de erro específica é exibida e o programa tenta fechar OPFILE2

36. DADO que o status de arquivo é diferente de espaços ou '00' QUANDO a verificação de status é realizada ENTÃO mensagem de erro é exibida e o programa aborta com RETURN-CODE=16

37. DADO que o status IMS retorna 'GB' durante leitura de raiz QUANDO o processamento de segmentos é executado ENTÃO a raiz é processada corretamente

38. DADO que o status IMS retorna 'GE' durante leitura de filho QUANDO o processamento de segmentos é executado ENTÃO o filho é processado corretamente

39. DADO que o status IMS retorna valor inesperado QUANDO a leitura de segmentos é executada ENTÃO 9999-ABEND é acionado com mensagem de erro e PAUT-KEYFB é exibido para diagnóstico

40. DADO que o delay de 5 segundos é configurado QUANDO o job CLOSEFIL é enviado ENTÃO o sistema aguarda 5 segundos antes de prosseguir para garantir processamento completo

41. DADO que o delay de 5 segundos é configurado QUANDO o job OPENFIL é enviado ENTÃO o sistema aguarda 5 segundos antes de prosseguir para garantir que todas as operações anteriores foram completadas

42. DADO que o arquivo é enviado via FTP com tipo 'JES' QUANDO o job é processado ENTÃO o mainframe processa o job como trabalho em lote e retorna código de conclusão

43. DADO que a conformidade regulatória é validada QUANDO DISCGRP.jcl é executado ENTÃO as configurações de divulgação estão em conformidade com LGPD e regulamentações de proteção de dados

44. DADO que a integridade referencial é validada QUANDO TRANIDX.jcl é executado ENTÃO não existem entradas órfãs nos índices e todas as transações têm índices correspondentes

45. DADO que o sistema está em estado operacional QUANDO o ciclo de atualização é iniciado ENTÃO a sequência completa é: CLOSEFIL → DISCGRP → TRANIDX → OPENFIL

46. DADO que o ciclo de atualização falha em qualquer ponto QUANDO o administrador verifica logs ENTÃO mensagens de erro específicas indicam o ponto de falha e permitem correção
 
 


## Cenários de Teste

1. Verificar que o banco de dados CARDDEMO é criado com sucesso quando o STOGROUP AWST1STG existe e o subsistema DB2 DAZ1 está disponível

2. Confirmar que o job falha com mensagem apropriada quando o STOGROUP AWST1STG não existe

3. Validar que as 6 bases GDG são criadas com LIMIT(5) e SCRATCH ativado, mantendo apenas 5 gerações

4. Verificar que a idempotência funciona quando o job de criação de GDG é executado duas vezes consecutivas

5. Confirmar que o GDG DISCGRP.BKUP é criado e dados são copiados com LRECL=50 e BLKSIZE=500

6. Validar que o arquivo VSAM KSDS é criado com chave de 16 bytes e tamanho de registro de 50 bytes

7. Verificar que o arquivo VSAM anterior é deletado antes da criação do novo

8. Confirmar que dados são carregados corretamente via REPRO do arquivo sequencial para VSAM

9. Validar que o arquivo de catálogo anterior é deletado com disposição (MOD,DELETE,DELETE)

10. Verificar que o relatório de catálogo é gerado com todos os datasets que começam com AWS.M2.CARDDEMO

11. Confirmar que o relatório é formatado em FBA com LRECL=133 e catalogado com sucesso

12. Validar que o relatório está vazio quando nenhum dataset é encontrado com o prefixo especificado

13. Verificar que todos os cinco arquivos CICS (TRANSACT, CCXREF, ACCTDAT, CXACAIX, USRSEC) são abertos no estado OPE

14. Confirmar que o job OPENFIL falha quando a região CICS CICSAWSA não está disponível

15. Validar que o programa PAUDBUNL obtém data atual e dia do ano do sistema corretamente

16. Verificar que variáveis de controle são inicializadas com valores zero

17. Confirmar que flags de erro são setadas como 'N' durante inicialização

18. Validar que arquivos OPFILE1 e OPFILE2 são abertos com sucesso durante inicialização

19. Verificar que mensagem de erro é exibida quando arquivo falha ao abrir

20. Confirmar que RETURN-CODE é setado para 16 quando 9999-ABEND é acionado

21. Validar que PAUT-KEYFB é exibido para diagnóstico quando erro IMS ocorre

22. Verificar que OPFILE1 e OPFILE2 são fechados com verificação de status

23. Confirmar que mensagens de sucesso ou erro são exibidas durante fechamento de arquivos

24. Validar que o programa encerra normalmente após 4000-FILE-CLOSE

25. Verificar que o túnel FTP está ativo quando 'ps f | grep -c "2121:"' retorna valor maior que 1

26. Confirmar que o script encerra com erro quando o túnel FTP não está em execução

27. Validar que o job CLOSEFIL fecha todos os arquivos CICS com sucesso

28. Verificar que o sistema aguarda 5 segundos após CLOSEFIL antes de prosseguir

29. Confirmar que o job DISCGRP atualiza grupos de divulgação com conformidade regulatória

30. Validar que o job TRANIDX cria índices alternativos para acesso por múltiplos critérios

31. Verificar que integridade referencial é validada durante criação de índices

32. Confirmar que o job OPENFIL reabre todos os arquivos após processamento em lote

33. Validar que o sistema retorna ao estado operacional após OPENFIL

34. Verificar que parâmetro module_path vazio causa encerramento com mensagem apropriada

35. Confirmar que parâmetro module_type vazio causa encerramento com mensagem apropriada

36. Validar que ambos os parâmetros preenchidos permitem construção correta do caminho PDS

37. Verificar que o caminho PDS é construído no formato 'AWS.M2.CARDDEMO.$module_type($module_name)'

38. Confirmar que o job falha quando arquivo de origem não existe

39. Validar que erros SQL são capturados em SYSPRINT, SYSTSPRT e SYSUDUMP

40. Verificar que LASTCC=12 é convertido em aviso não-crítico com SET MAXCC=0

41. Confirmar que o job falha quando espaço em disco está insuficiente

42. Validar que SHAREOPTIONS(2 3) permite múltiplos leitores com um escritor

43. Verificar que ERASE ativa limpeza segura de espaço liberado

44. Confirmar que relatório vazio é gerado quando nenhum dataset é encontrado

45. Validar que mensagens de erro de permissão são exibidas quando acesso ao catálogo é negado

46. Verificar que arquivo é deletado automaticamente quando não pode ser catalogado

47. Confirmar que job falha quando região CICS não está disponível

48. Validar que job retorna código de erro quando arquivo crítico não está disponível

49. Verificar que ordem de execução é mantida para evitar dependências circulares

50. Confirmar que parâmetros de entrada (PRM-INFO) são processados corretamente

51. Validar que contador WS-NO-CHKP é incrementado a cada checkpoint

52. Verificar que mensagem de erro é exibida quando OPFILE1 falha ao abrir

53. Confirmar que programa tenta fechar OPFILE2 mesmo se OPFILE1 falhar

54. Validar que programa aborta com RETURN-CODE=16 quando status é diferente de espaços ou '00'

55. Verificar que raiz é processada corretamente quando status IMS retorna 'GB'

56. Confirmar que filho é processado corretamente quando status IMS retorna 'GE'

57. Validar que 9999-ABEND é acionado quando status IMS retorna valor inesperado

58. Verificar que PAUT-KEYFB é exibido para diagnóstico quando erro IMS ocorre

59. Confirmar que sistema aguarda 5 segundos após CLOSEFIL para garantir processamento completo

60. Validar que sistema aguarda 5 segundos após OPENFIL para garantir que operações anteriores foram completadas

61. Verificar que job é processado como trabalho JES quando enviado via FTP

62. Confirmar que conformidade regulatória é validada durante execução de DISCGRP.jcl

63. Validar que não existem entradas órfãs nos índices após execução de TRANIDX.jcl

64. Verificar que sequência completa é: CLOSEFIL → DISCGRP → TRANIDX → OPENFIL

65. Confirmar que mensagens de erro específicas indicam ponto de falha quando ciclo de atualização falha

66. Validar que administrador pode corrigir problemas baseado em mensagens de erro específicas
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador do Sistema"]
    
    Admin -->|Inicia Configuração| InitProcess["Processo de Inicialização CardDemo"]
    
    InitProcess --> DBSetup["Configuração DB2"]
    InitProcess --> GDGSetup["Configuração GDG"]
    InitProcess --> VSAMSetup["Configuração VSAM"]
    InitProcess --> CatalogSetup["Configuração Catálogo"]
    InitProcess --> CICSSetup["Configuração CICS"]
    
    DBSetup -->|Valida STOGROUP| DB2["Banco de Dados DB2<br/>DAZ1 CARDDEMO"]
    DBSetup -->|Cria Estruturas| DB2
    
    GDGSetup -->|Define 6 Bases| GDGBases["Bases GDG<br/>LIMIT5 SCRATCH"]
    GDGBases -->|Backup Grupos| GDGBackup["GDG DISCGRP.BKUP"]
    
    VSAMSetup -->|Cria Cluster| VSAMCluster["Arquivo VSAM KSDS<br/>Chave 16 bytes"]
    VSAMSetup -->|Carrega Dados| VSAMCluster
    VSAMSetup -->|Configura Acesso| VSAMCluster
    
    CatalogSetup -->|Limpa Anterior| CatalogClean["Limpeza Catálogo"]
    CatalogSetup -->|Gera Relatório| CatalogReport["Relatório Catálogo<br/>FBA LRECL=133"]
    
    CICSSetup -->|Abre Recursos| CICSRegion["Região CICS CICSAWSA"]
    CICSSetup -->|Inicializa Programa| PAUDBProgram["Programa PAUDBUNL"]
    
    DB2 --> DataIntegrity["Validação de Integridade"]
    GDGBackup --> DataIntegrity
    VSAMCluster --> DataIntegrity
    CatalogReport --> DataIntegrity
    
    CICSRegion -->|Abre 5 Arquivos| CICSFiles["Arquivos CICS<br/>TRANSACT CCXREF ACCTDAT<br/>CXACAIX USRSEC"]
    PAUDBProgram -->|Inicializa| ProgramInit["Inicialização PAUDBUNL<br/>Data Sistema Flags"]
    
    CICSFiles --> SystemReady["Sistema Pronto"]
    ProgramInit --> SystemReady
    
    SystemReady --> FTPValidation["Validação Túnel FTP"]
    FTPValidation -->|Conectividade OK| FTPActive["Túnel FTP Ativo<br/>Porta 2121"]
    
    FTPActive --> BatchCycle["Ciclo de Atualização em Lote"]
    
    BatchCycle -->|Etapa 1| CloseFil["Job CLOSEFIL<br/>Fecha Arquivos CICS"]
    CloseFil -->|Aguarda 5s| DiscGrp["Job DISCGRP<br/>Atualiza Grupos Divulgação"]
    DiscGrp -->|Valida LGPD| Compliance["Conformidade Regulatória"]
    
    Compliance -->|Etapa 2| TranIdx["Job TRANIDX<br/>Cria Índices Alternativos"]
    TranIdx -->|Valida Integridade| ReferentialIntegrity["Integridade Referencial"]
    
    ReferentialIntegrity -->|Etapa 3| OpenFil["Job OPENFIL<br/>Reabre Arquivos CICS"]
    OpenFil -->|Aguarda 5s| OperationalState["Sistema Operacional<br/>Pronto para Transações"]
    
    OperationalState --> TransactionProcessing["Processamento de Transações<br/>Cartão de Crédito"]
    
    ErrorHandler["Tratamento de Erros"]
    DBSetup -.->|Erro| ErrorHandler
    GDGSetup -.->|Erro| ErrorHandler
    VSAMSetup -.->|Erro| ErrorHandler
    CICSSetup -.->|Erro| ErrorHandler
    FTPValidation -.->|Erro| ErrorHandler
    BatchCycle -.->|Erro| ErrorHandler
    
    ErrorHandler -->|Log Diagnóstico| DiagnosticLogs["Logs SYSPRINT<br/>SYSTSPRT SYSUDUMP"]
    DiagnosticLogs -->|Notifica Admin| Admin
    
    TransactionProcessing -->|Auditoria| AuditLog["Registro de Auditoria<br/>Checkpoints Transações"]
    
    style Admin fill:#e1f5ff
    style SystemReady fill:#c8e6c9
    style OperationalState fill:#c8e6c9
    style TransactionProcessing fill:#a5d6a7
    style ErrorHandler fill:#ffcdd2
    style Compliance fill:#fff9c4
    style ReferentialIntegrity fill:#fff9c4
    style DataIntegrity fill:#fff9c4
```
 


## Subtarefas

### Criação de Banco de Dados CARDDEMO

Esta subtarefa executa a criação do banco de dados CARDDEMO no subsistema DB2 (SSID=DAZ1) utilizando o utilitário DSNTIAD. O processo é controlado pelo programa IKJEFT01 com configuração DYNAMNBR=20. As regras de negócio implementadas incluem: (1) Utilização de um STOGROUP existente chamado AWST1STG para alocação de espaço de armazenamento; (2) Referência a dois arquivos de controle: DB2TIAD1 (configuração do utilitário DSNTIAD) e DB2CREAT (definições SQL de criação do banco de dados); (3) Carregamento de bibliotecas DB2 específicas do subsistema DAZ1 através de STEPLIB; (4) Suporte a ambiente de versão específica (OEMA.DB2.VERSIONA.SDSNLOAD). A validação de entrada verifica a existência do STOGROUP AWST1STG; se não existir, a tarefa falhará e o usuário deve criar manualmente o STOGROUP antes de executar este job. O tratamento de erros captura saída através de SYSPRINT, SYSTSPRT e SYSUDUMP. A subtarefa depende da existência do subsistema DB2 DAZ1, da disponibilidade do STOGROUP AWST1STG, e da integridade dos arquivos de controle SQL armazenados em AWS.M2.CARDDEMO.CNTL.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CREADB2" class="badge">CREADB2</a>
</div>
 

### Definição de Bases de Dados de Geração (GDG)

Esta subtarefa é responsável pela criação e configuração de estruturas de Bases de Dados de Geração (GDG - Generational Data Group) no mainframe, que são essenciais para o gerenciamento de versões de arquivos históricos e de processamento em lote do sistema CardDemo.

**Regras de Negócio Implementadas:**
- Criação de 6 bases GDG distintas para diferentes tipos de dados do sistema:
  1. AWS.M2.CARDDEMO.TRANSACT.BKUP - Backup de transações
  2. AWS.M2.CARDDEMO.TRANSACT.DALY - Transações diárias
  3. AWS.M2.CARDDEMO.TRANREPT - Relatórios de transações
  4. AWS.M2.CARDDEMO.TCATBALF.BKUP - Backup de categorias de transações
  5. AWS.M2.CARDDEMO.SYSTRAN - Transações do sistema
  6. AWS.M2.CARDDEMO.TRANSACT.COMBINED - Transações combinadas

**Configuração de Limite de Gerações:**
- Cada base GDG é configurada com LIMIT(5), significando que o sistema mantém um máximo de 5 gerações (versões) de cada arquivo
- Exemplo: Se o arquivo TRANSACT.BKUP.G0001V00 existe, após a criação de 5 gerações (G0001V00 até G0005V00), a geração mais antiga (G0001V00) será automaticamente removida quando uma nova geração for criada
- Isso garante controle de espaço em disco e facilita a recuperação de dados históricos recentes

**Configuração de Scratch (Limpeza Automática):**
- Todas as bases GDG são configuradas com a opção SCRATCH ativada
- Quando uma geração é removida da sequência de retenção, ela é automaticamente marcada para exclusão física do sistema de armazenamento
- Isso previne acúmulo de dados obsoletos e otimiza o uso de recursos de armazenamento

**Tratamento de Erros e Validação:**
- Cada definição de GDG é seguida por uma verificação condicional: "IF LASTCC=12 THEN SET MAXCC=0"
- LASTCC=12 indica que a GDG já existe (erro de definição duplicada)
- O comando SET MAXCC=0 converte este erro em um aviso não-crítico, permitindo que o job continue executando mesmo se uma GDG já estiver definida
- Isso torna o script idempotente, permitindo execuções repetidas sem falhas
- Se ocorrer um erro diferente de 12 (por exemplo, erro de sintaxe ou permissão insuficiente), o job falhará apropriadamente

**Dependências e Contexto:**
- Este job utiliza o programa IDCAMS (IBM Data Class Access Method Services), que é a ferramenta padrão do mainframe para gerenciamento de catálogos e estruturas de dados
- As GDGs criadas são dependências para:
  * Processamento em Lote de Transações Diárias
  * Relatório de Transações Detalhadas
  * Processamento em Lote de Limpeza de Autorizações Expiradas
  * Migração de Dados de Histórico de Transações
- O job é executado como parte da inicialização/configuração do sistema CardDemo, antes de qualquer processamento de transações

**Validação de Entrada:**
- Não há entrada de usuário; a configuração é fixa e pré-definida
- Os nomes das GDGs seguem uma convenção de nomenclatura padrão: AWS.M2.CARDDEMO.[TIPO_DADO].[SUBTIPO]
- A nomenclatura garante organização lógica e facilita identificação do propósito de cada base

**Saída e Monitoramento:**
- O job produz relatório de saída em SYSOUT, permitindo auditoria das operações realizadas
- Cada definição de GDG bem-sucedida gera mensagem de confirmação no relatório
- Mensagens de aviso (LASTCC=12) também são registradas, indicando que a GDG já existia
 

#### Referências
<div class="badges">
  <a href="/BATCH/DEFGDGB" class="badge">DEFGDGB</a>
</div>
 

### Criação de Grupos de Dados Geracionais (GDG) para Grupos de Divulgação

Este subtask é responsável pela criação e configuração de um Grupo de Dados Geracional para armazenar backups de dados de grupos de divulgação (disclosure groups). Utiliza o programa IDCAMS para definir a estrutura GDG com o nome 'AWS.M2.CARDDEMO.DISCGRP.BKUP'. A configuração estabelece um limite de 5 gerações (LIMIT(5)), mantendo apenas as 5 versões mais recentes com descarte automático de versões antigas (SCRATCH). O sistema copia dados do dataset de origem 'AWS.M2.CARDDEMO.DISCGRP.PS' para a primeira geração do backup usando o programa IEBGENER. O dataset de destino é configurado com características específicas: comprimento de registro (LRECL) de 50 bytes (menor que os anteriores, indicando estrutura de dados mais compacta), formato de registro fixo bloqueado (RECFM=FB), tamanho de bloco (BLKSIZE) de 500 bytes, e alocação de espaço de 1 trilha com 1 trilha adicional (SPACE=(TRK,(1,1),RLSE)). A condição (COND=(0,NE)) no STEP60 garante execução condicional baseada no resultado do STEP50. O sistema implementa tratamento de erro através de mecanismos de condição e validação implícita de disponibilidade de recursos. Dependências incluem a existência do dataset de origem e espaço de armazenamento disponível no mainframe.
 

#### Referências
<div class="badges">
  <a href="/BATCH/DEFGDGD" class="badge">DEFGDGD</a>
</div>
 

### Inicialização do Arquivo VSAM de Grupos de Divulgação

Esta subtarefa é responsável pela criação e inicialização de um arquivo VSAM (Virtual Storage Access Method) do tipo KSDS (Keyed Sequential Data Set) para armazenar informações de grupos de divulgação (disclosure groups). O processo executa em três etapas sequenciais:

**Etapa 1 - Limpeza de Arquivo Existente (STEP05):**
- Utiliza o programa IDCAMS para deletar qualquer arquivo VSAM anterior denominado 'AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS'
- Define MAXCC = 0 para garantir que a execução continue mesmo se o arquivo não existir (tratamento de erro para primeira execução)
- Evita conflitos de duplicação de dados e garante um estado limpo para a nova inicialização

**Etapa 2 - Definição da Estrutura VSAM (STEP10):**
- Cria um novo cluster VSAM com as seguintes características:
  * Nome: AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS
  * Alocação: 1 cilindro primário + 5 cilindros secundários (expansão automática se necessário)
  * Volume: AWSHJ1
  * Chave: 16 bytes de comprimento, iniciando na posição 0 do registro
  * Tamanho de registro: fixo de 50 bytes (tanto mínimo quanto máximo)
  * Opções de compartilhamento: SHAREOPTIONS(2 3) permite múltiplos leitores simultâneos e um escritor, com controle de integridade pelo sistema operacional
  * Erase: ativa a limpeza segura de espaço liberado
  * Tipo: INDEXED (estrutura de índice para acesso rápido por chave)
  * Componentes: DATA (dados) e INDEX (índice) separados para otimização de performance

**Etapa 3 - Carregamento de Dados (STEP15):**
- Utiliza REPRO (Reproduce) do IDCAMS para copiar dados de um arquivo sequencial plano (PS - Physical Sequential) para o arquivo VSAM recém-criado
- Arquivo de origem: AWS.M2.CARDDEMO.DISCGRP.PS (arquivo de entrada com dados pré-formatados)
- Arquivo de destino: AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS (arquivo VSAM inicializado)
- O REPRO processa cada registro do arquivo sequencial e o insere no VSAM, respeitando a estrutura de chave definida

**Regras de Negócio:**
- Grupos de divulgação são entidades de referência que definem políticas de comunicação e conformidade regulatória para clientes de cartão de crédito
- Cada grupo de divulgação é identificado por uma chave única de 16 bytes
- Os dados de divulgação são imutáveis após carregamento inicial, refletindo políticas regulatórias fixas

**Validação e Tratamento de Erros:**
- SET MAXCC = 0 na etapa de deleção garante que falhas em deletar arquivo inexistente não interrompem o job
- DISP=SHR no arquivo de origem permite leitura compartilhada durante o carregamento
- DISP=OLD no arquivo VSAM garante acesso exclusivo durante a carga de dados
- Mensagens de diagnóstico são direcionadas para SYSOUT para auditoria e troubleshooting

**Dependências:**
- Depende da existência prévia do arquivo sequencial AWS.M2.CARDDEMO.DISCGRP.PS com dados formatados corretamente
- Requer volume AWSHJ1 disponível com espaço suficiente (mínimo 6 cilindros)
- Requer permissões de acesso ao catálogo VSAM e ao volume de armazenamento
- Integra-se com o sistema de gerenciamento de dados de referência do CardDemo para suportar operações de conformidade regulatória
 

#### Referências
<div class="badges">
  <a href="/BATCH/DISCGRP" class="badge">DISCGRP</a>
</div>
 

### Limpeza de Arquivo de Catálogo Anterior

Subtarefa responsável pela exclusão segura do arquivo de catálogo anterior antes de gerar um novo relatório. Utiliza o programa IEFBR14 (utilidade de controle de espaço em disco do mainframe) para executar operações de disposição de dados.

Regras de Negócio Implementadas:
- Disposição (DISP) configurada como (MOD,DELETE,DELETE), significando: modificar o arquivo existente, deletar após conclusão normal, e deletar em caso de erro
- Alocação de espaço mínima de 1 trilha (TRK) com 1 trilha primária e 1 trilha secundária
- Formato de registro FBA (Fixed Block ASCII) com comprimento de registro lógico (LRECL) de 133 caracteres
- Tamanho de bloco (BLKSIZE) configurado como 0 para permitir que o sistema calcule automaticamente o tamanho ótimo

Validação e Restrições:
- O dataset deve estar no catálogo do mainframe com nome qualificado: AWS.M2.CARDDEMO.LISTCAT
- Unidade de armazenamento (UNIT) deve ser SYSDA (disco direto de acesso)
- A operação é executada incondicionalmente como primeiro passo (STEP01)

Tratamento de Erros:
- Se o arquivo não existir, a operação MOD cria um novo arquivo
- Se o arquivo existir, é deletado conforme especificado
- Qualquer erro na exclusão não impede a execução do próximo passo (STEP05) devido à condição COND=(0,NE)

Dependências:
- Depende da disponibilidade de espaço em disco SYSDA
- Requer permissões de acesso ao catálogo do mainframe
 

#### Referências
<div class="badges">
  <a href="/BATCH/LISTFILS" class="badge">LISTFILS</a>
</div>
 

### Geração de Relatório de Catálogo de Arquivos

Subtarefa responsável pela listagem completa de todos os arquivos (datasets) pertencentes à aplicação CARDDEMO no catálogo do mainframe. Utiliza o programa IDCAMS (Integrated Data Cluster Access Method Services) para consultar e documentar a estrutura de dados.

Regras de Negócio Implementadas:
- Comando LISTCAT com parâmetro LEVEL(AWS.M2.CARDDEMO) lista todos os datasets que começam com o prefixo AWS.M2.CARDDEMO
- Parâmetro ALL inclui informações detalhadas sobre cada dataset, incluindo: nome, tipo, espaço alocado, formato de registro, tamanho de bloco, data de criação, e status de catalogação
- Saída formatada em FBA com LRECL de 133 caracteres para garantir legibilidade em relatórios impressos
- Alocação de espaço de 1 trilha primária e 1 trilha secundária para acomodar o relatório

Validação e Restrições:
- O prefixo de nível (LEVEL) deve corresponder exatamente ao padrão de nomenclatura da aplicação: AWS.M2.CARDDEMO
- Apenas datasets catalogados no catálogo principal do mainframe são incluídos
- A saída é direcionada para SYSPRINT (dispositivo de impressão lógico)
- Disposição (DISP) configurada como (NEW,CATLG,DELETE): criar novo arquivo, catalogar se bem-sucedido, deletar se houver erro

Tratamento de Erros:
- Condição COND=(0,NE) garante que este passo execute apenas se o passo anterior (STEP01) retornar código de retorno diferente de 0
- Se nenhum dataset for encontrado com o prefixo especificado, o relatório será gerado vazio
- Erros de acesso ao catálogo resultam em mensagens de erro no SYSPRINT
- Se o arquivo de saída não puder ser catalogado, será deletado automaticamente

Dependências:
- Depende da integridade do catálogo do mainframe
- Requer que datasets CARDDEMO estejam previamente catalogados
- Depende da disponibilidade de espaço em disco SYSDA
- Requer permissões de leitura no catálogo do mainframe
- Integra-se com o sistema de catalogação do mainframe para recuperar metadados de todos os datasets da aplicação
 

#### Referências
<div class="badges">
  <a href="/BATCH/LISTFILS" class="badge">LISTFILS</a>
</div>
 

### Inicialização de Arquivos CICS

Esta subtarefa é responsável por abrir e disponibilizar os arquivos de dados críticos no ambiente CICS (Customer Information Control System) durante a inicialização do sistema. O componente OPENFIL executa comandos CEMT (CICS Execution Management Tool) para ativar cinco arquivos essenciais:

1. **TRANSACT** - Arquivo de transações de cartão de crédito contendo histórico de operações
2. **CCXREF** - Arquivo de referência cruzada de cartões para mapeamento de relacionamentos
3. **ACCTDAT** - Arquivo de dados de contas de clientes
4. **CXACAIX** - Arquivo de índice de referência cruzada de contas
5. **USRSEC** - Arquivo de segurança e autenticação de usuários

**Regras de Negócio Implementadas:**
- Todos os cinco arquivos devem ser abertos no estado OPE (Open) para que o sistema funcione corretamente
- A operação é executada no contexto da região CICS denominada CICSAWSA
- O job é executado com classe A e prioridade de processamento padrão

**Validação e Restrições:**
- O job requer permissões de administrador do CICS para executar comandos CEMT
- Cada arquivo deve estar fisicamente disponível no sistema de arquivos antes da execução
- A sequência de abertura é crítica para evitar dependências circulares entre arquivos

**Tratamento de Erros:**
- Se algum arquivo falhar ao abrir, o comando CEMT retornará um código de erro específico
- Os erros são capturados na saída SYSOUT (*) para análise de logs
- A falha de abertura de qualquer arquivo impedirá operações dependentes no sistema

**Dependências:**
- Depende da disponibilidade da região CICS CICSAWSA
- Depende da ferramenta SDSF (System Display and Search Facility) para execução de comandos
- Depende da existência prévia dos arquivos VSAM ou equivalentes no sistema de armazenamento
- Integra-se com o subsistema de gerenciamento de recursos CICS para controle de acesso aos arquivos
 

#### Referências
<div class="badges">
  <a href="/BATCH/OPENFIL" class="badge">OPENFIL</a>
</div>
 

### Inicialização e Configuração do Ambiente de Processamento

Esta subtarefa inicializa o ambiente de execução do programa PAUDBUNL no procedimento 1000-INITIALIZE. O programa aceita a data atual do sistema (CURRENT-DATE em formato YYMMDD com 6 dígitos) e o dia do ano (CURRENT-YYDDD em formato YYDDD com 5 dígitos) através de comandos ACCEPT FROM DATE e ACCEPT FROM DAY. Estes valores são utilizados para cálculos de expiração de autorizações. O programa exibe mensagens de inicialização incluindo a data atual para fins de auditoria e rastreamento. Inicializa variáveis de controle de processamento: WS-NO-CHKP (contador de checkpoints), WS-AUTH-SMRY-PROC-CNT (contador de resumos de autorização processados), WS-TOT-REC-WRITTEN (total de registros escritos), WS-NO-SUMRY-READ (número de resumos lidos), WS-NO-SUMRY-DELETED (número de resumos deletados), WS-NO-DTL-READ (número de detalhes lidos), WS-NO-DTL-DELETED (número de detalhes deletados). Define flags de controle: WS-ERR-FLG (flag de erro, inicializado como 'N'), WS-END-OF-AUTHDB-FLAG (flag de fim do banco de dados), WS-MORE-AUTHS-FLAG (flag de mais autorizações), WS-END-OF-ROOT-SEG e WS-END-OF-CHILD-SEG (flags de fim de segmentos). Abre os dois arquivos de saída (OPFILE1 e OPFILE2) com verificação de status. Se a abertura falhar, exibe mensagem de erro específica do arquivo e aborta o programa. Dependências incluem: relógio do sistema para obtenção de data/hora, sistema de arquivos para abertura de arquivos sequenciais, variáveis de ambiente ou parâmetros de entrada (PRM-INFO) que podem conter configurações como dias de expiração (P-EXPIRY-DAYS), frequência de checkpoint (P-CHKP-FREQ), e flag de debug (P-DEBUG-FLAG).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBUNL" class="badge">PAUDBUNL</a>
</div>
 

### Tratamento de Erros e Encerramento do Programa

Esta subtarefa implementa o tratamento de erros e encerramento controlado do programa através dos procedimentos 4000-FILE-CLOSE e 9999-ABEND. O procedimento 4000-FILE-CLOSE executa o encerramento normal do programa: exibe mensagem 'CLOSING THE FILE', fecha OPFILE1 verificando se o status (WS-OUTFL1-STATUS) é espaços ou '00' (sucesso), exibe mensagem de erro se o fechamento falhar, fecha OPFILE2 com verificação similar de status. O procedimento 9999-ABEND é chamado quando ocorrem erros críticos durante a execução: exibe mensagem 'IMSUNLOD ABENDING ...', seta RETURN-CODE para 16 (código de abend), e executa GOBACK para retornar ao programa chamador com status de erro. Erros que acionam abend incluem: falha na abertura de arquivos (status diferente de espaços ou '00'), status IMS inesperado durante leitura de segmentos (diferente de espaços, 'GB' para raiz, ou 'GE' para filho), e qualquer condição de erro não tratada. O programa exibe informações de diagnóstico antes de abortar, incluindo o status de erro específico e a área de feedback de chave do PCB (PAUT-KEYFB) para auxiliar na investigação de problemas. Dependências incluem: sistema operacional do mainframe para interpretação de códigos de retorno, programa chamador que verifica RETURN-CODE para determinar sucesso ou falha da execução.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBUNL" class="badge">PAUDBUNL</a>
</div>
 

### Fechamento de Arquivos CICS

Subtarefa que executa o job JCL 'CLOSEFIL.jcl' para fechar todos os arquivos abertos no sistema CICS (Customer Information Control System) antes de iniciar o processo de atualização de dados. Esta é uma operação crítica de preparação que garante que nenhum arquivo esteja em uso durante a atualização, prevenindo conflitos de acesso e corrupção de dados. O job é enviado via FTP para o mainframe com o tipo de arquivo configurado como 'JES' (Job Entry Subsystem), permitindo que o mainframe processe o job como um trabalho em lote. A subtarefa inclui um delay de 5 segundos após o envio para permitir que o job seja processado e os arquivos sejam efetivamente fechados antes que as operações subsequentes de atualização de dados sejam iniciadas. Esta é uma dependência crítica para todas as operações de atualização de arquivo que seguem. O tratamento de erro é implícito: se o job falhar, as operações subsequentes podem falhar, mas o script continua a execução permitindo que o administrador identifique o ponto de falha.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Atualização do Arquivo de Grupos de Divulgação

Subtarefa que executa o job JCL 'DISCGRP.jcl' para atualizar o arquivo de grupos de divulgação no mainframe. Este arquivo mantém configurações de grupos de divulgação que definem quais informações devem ser divulgadas para diferentes categorias de clientes ou parceiros, em conformidade com regulamentações de privacidade e políticas de negócio. O job é processado como um trabalho JES. Os grupos de divulgação controlam a visibilidade de dados sensíveis e são críticos para conformidade com regulamentações como LGPD (Lei Geral de Proteção de Dados). A subtarefa depende do fechamento prévio de arquivos CICS e é uma dependência para operações de relatório e exportação de dados que devem respeitar as regras de divulgação.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Abertura de Arquivos CICS

Subtarefa que executa o job JCL 'OPENFIL.jcl' para reabrir todos os arquivos no sistema CICS após a conclusão de todas as operações de atualização de dados. Esta é a operação final de limpeza que restaura o sistema ao estado operacional normal, permitindo que aplicações CICS acessem os arquivos atualizados. O job é enviado via FTP para o mainframe com o tipo de arquivo configurado como 'JES'. Esta subtarefa é crítica para restaurar a disponibilidade do sistema após o ciclo de atualização. A subtarefa depende da conclusão bem-sucedida de todas as operações de atualização de arquivo anteriores. Se esta operação falhar, o sistema permanecerá indisponível até que os arquivos sejam abertos manualmente. O script inclui um delay de 5 segundos antes desta operação para permitir que todas as operações de atualização anteriores sejam completamente processadas.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Validação de Conectividade do Túnel FTP

Verifica se o túnel FTP para o servidor Ensono está ativo e em execução antes de iniciar o processamento em lote. O script utiliza o comando 'ps f | grep -c "2121:"' para contar processos que contêm a string "2121:" (porta do túnel FTP). Se o resultado for igual a 1 (apenas o próprio comando grep), significa que o túnel não está em execução e o script encerra com mensagem de erro. Esta validação é crítica pois garante que todas as operações subsequentes de transferência de arquivos JCL possam ser executadas com sucesso. Sem o túnel ativo, nenhum arquivo pode ser enviado para o mainframe, impedindo todo o ciclo de processamento em lote.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Fechamento de Arquivos em CICS

Executa o job JCL 'CLOSEFIL.jcl' para fechar todos os arquivos abertos no ambiente CICS (Customer Information Control System) antes de iniciar o processamento em lote. Este é o primeiro job executado na sequência e é essencial para garantir consistência de dados. O fechamento de arquivos em CICS libera locks e garante que nenhuma transação ativa esteja acessando os dados que serão atualizados. Sem este passo, operações subsequentes de atualização de dados poderiam resultar em conflitos de acesso ou corrupção de dados. O script aguarda 5 segundos após o envio do job para permitir que o CICS processe o comando de fechamento.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Atualização de Grupos de Divulgação

Executa o job JCL 'DISCGRP.jcl' para atualizar os grupos de divulgação que definem quais informações podem ser compartilhadas com terceiros. Este job sincroniza as configurações de privacidade e conformidade regulatória para cada cliente. O job valida que as configurações de divulgação estão em conformidade com regulamentações de proteção de dados. Dependências: Depende de CUSTFILE.jcl para garantir que todos os clientes têm configurações de divulgação válidas.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Criação de Índice Alternativo no Arquivo de Transações

Executa o job JCL 'TRANIDX.jcl' para criar ou atualizar índices alternativos no arquivo de transações. Este job constrói índices que permitem acesso rápido às transações por diferentes critérios: por número de cartão, por data de transação, por tipo de transação, por valor. Os índices são críticos para performance de consultas e relatórios. O job valida que todos os índices foram criados com sucesso e que não existem entradas órfãs nos índices. O job também valida a integridade referencial entre o arquivo de transações e os índices. O script aguarda 5 segundos após o envio do job. Dependências: Depende de COMBTRAN.jcl para garantir que o arquivo de transações está completo e consolidado antes da criação de índices.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Abertura de Arquivos em CICS

Executa o job JCL 'OPENFIL.jcl' para abrir todos os arquivos no ambiente CICS após a conclusão do processamento em lote. Este é o último job executado na sequência e é essencial para restaurar o sistema ao estado operacional. O job abre todos os arquivos que foram fechados no início do ciclo (CLOSEFIL.jcl), permitindo que as aplicações CICS online possam acessar os dados atualizados. O job valida que todos os arquivos foram abertos com sucesso e que o CICS está pronto para aceitar transações. Sem este passo, o sistema permaneceria indisponível para usuários finais. Dependências: Depende de TRANIDX.jcl para garantir que todo o processamento em lote foi concluído antes de reabrir os arquivos.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Validação de Parâmetros de Entrada

Esta subtarefa valida os dois parâmetros obrigatórios necessários para o upload do módulo: module_path (caminho do arquivo do módulo) e module_type (tipo de módulo). O script implementa validações sequenciais: primeiro verifica se module_path está vazio usando a condição [[ $module_path == "" ]]; se vazio, exibe 'Missing module_path parameter' e encerra. Em seguida, verifica se module_type está vazio com a mesma condição; se vazio, exibe 'Missing module_type parameter' e encerra. Estas validações garantem que ambos os parâmetros necessários sejam fornecidos antes de prosseguir com o processamento. Regra de negócio: o script não pode continuar sem estes dois parâmetros, pois eles são essenciais para construir o caminho correto no PDS (Partitioned Data Set) mainframe no formato 'AWS.M2.CARDDEMO.$module_type($module_name)'.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/upld_module.sh" class="badge">upld_module.sh</a>
</div>
 
 
 