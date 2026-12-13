# Migração Completa e Carregamento de Dados de Clientes do Mainframe

## História de Usuário
Como um administrador de dados de clientes, eu quero executar um processo automatizado de migração e carregamento de dados de clientes do arquivo VSAM para o banco de dados IMS, incluindo validação, replicação e sincronização de autenticação, para que eu possa garantir a integridade dos dados mestres de clientes e suas credenciais de autenticação no ambiente de produção do mainframe.


## Critérios de Aceitação

1. DADO que o arquivo VSAM de dados de clientes não existe QUANDO o job de inicialização é executado ENTÃO o arquivo VSAM 'AWS.CUSTDATA.CLUSTER' é criado com estrutura indexada (INDEXED), chave de 10 bytes na posição 0, tamanho de registro fixo de 500 bytes, alocação de 1 cilindro primário com 5 cilindros secundários, e opções de compartilhamento SHAREOPTIONS(1 4)

2. DADO que o arquivo VSAM anterior existe QUANDO o job de inicialização é executado ENTÃO o arquivo anterior é removido completamente usando IDCAMS sem gerar erro, garantindo um estado limpo antes da criação do novo cluster

3. DADO que o arquivo VSAM foi criado com sucesso QUANDO o job de replicação é executado ENTÃO os dados do arquivo de backup 'AWS.M2.CARDEMO.FTP.TEST.BKUP' são replicados para 'AWS.M2.CARDEMO.FTP.TEST.BKUP.INTRDR' usando IDCAMS REPRO, mantendo integridade estrutural dos dados VSAM

4. DADO que o arquivo VSAM de dados de clientes está disponível QUANDO o programa CBCUS01C é executado ENTÃO o arquivo VSAM KSDS 'AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS' é lido sequencialmente em modo compartilhado (DISP=SHR) e os registros mestres de clientes são processados com sucesso

5. DADO que os arquivos de entrada INFILE1 (segmentos raiz) e INFILE2 (segmentos filhos) estão disponíveis QUANDO o programa PAUDBLOD é inicializado ENTÃO ambos os arquivos são abertos em modo INPUT sequencial com validação de status '00' ou espaços, e a data/hora atual é capturada em formato YYMMDD e YYDDD

6. DADO que o arquivo INFILE1 contém registros de segmento raiz de autorização pendente (PAUTSUM0) de 100 bytes QUANDO o programa PAUDBLOD executa a leitura ENTÃO cada registro é lido sequencialmente até EOF (status '10'), movido para estrutura PENDING-AUTH-SUMMARY, e a contagem WS-NO-SUMRY-READ é incrementada para cada leitura bem-sucedida

7. DADO que um registro de segmento raiz foi lido com sucesso QUANDO a rotina 2100-INSERT-ROOT-SEG é executada ENTÃO o registro é inserido no banco de dados IMS usando CBLTDLI com função FUNC-ISRT, máscara PCB PAUTBPCB, e SSA não qualificado ROOT-UNQUAL-SSA

8. DADO que o status PCB retorna espaço após inserção de segmento raiz QUANDO a validação de sucesso é realizada ENTÃO a mensagem 'ROOT INSERT SUCCESS' é exibida e WS-TOT-REC-WRITTEN é incrementado

9. DADO que o status PCB retorna 'II' (Duplicate Segment Found) após inserção de segmento raiz QUANDO a validação de duplicata é realizada ENTÃO a mensagem 'ROOT SEGMENT ALREADY IN DB' é exibida mas o processamento continua sem abortar

10. DADO que o arquivo INFILE2 contém registros de segmento filho de detalhes de autorização pendente (PAUTDTL1) com ROOT-SEG-KEY (11 dígitos COMP-3) e CHILD-SEG-REC (200 bytes) QUANDO o programa PAUDBLOD executa a leitura ENTÃO cada registro é lido sequencialmente, a chave numérica é validada usando IS NUMERIC, e a contagem WS-NO-DTL-READ é incrementada

11. DADO que um registro de segmento filho foi lido com ROOT-SEG-KEY válida QUANDO a rotina 3100-INSERT-CHILD-SEG é executada ENTÃO a rotina primeiro executa GU (Get Unique) com SSA qualificado contendo ACCNTID igual a ROOT-SEG-KEY para localizar o segmento raiz pai

12. DADO que o segmento raiz pai foi encontrado com sucesso (status PCB = espaço) QUANDO a rotina 3200-INSERT-IMS-CALL é executada ENTÃO o segmento filho é inserido no banco de dados IMS usando CBLTDLI com função FUNC-ISRT, estabelecendo a relação hierárquica 1:N

13. DADO que o status PCB retorna espaço após inserção de segmento filho QUANDO a validação de sucesso é realizada ENTÃO a mensagem 'CHILD SEGMENT INSERTED SUCCESS' é exibida

14. DADO que o status PCB retorna 'II' após inserção de segmento filho QUANDO a validação de duplicata é realizada ENTÃO a mensagem 'CHILD SEGMENT ALREADY IN DB' é exibida mas o processamento continua

15. DADO que a chamada GU falha (status PCB diferente de espaço e 'II') QUANDO a busca do segmento raiz pai é realizada ENTÃO a mensagem 'ROOT GU CALL FAIL' é exibida com status e conteúdo de PAUT-KEYFB, seguida de abend com código 16

16. DADO que a chamada ISRT falha para segmento filho (status PCB diferente de espaço e 'II') QUANDO a inserção é realizada ENTÃO a mensagem 'INSERT CALL FAIL FOR CHILD' é exibida com status e PAUT-KEYFB, seguida de abend com código 16

17. DADO que o processamento de todos os registros foi concluído QUANDO a rotina 4000-FILE-CLOSE é executada ENTÃO ambos os arquivos INFILE1 e INFILE2 são fechados com verificação de status '00' ou espaços, e o programa retorna via GOBACK

18. DADO que ocorre erro crítico durante abertura de arquivo QUANDO a validação de status é realizada ENTÃO a mensagem de erro apropriada é exibida ('ERROR IN OPENING INFILE1' ou 'ERROR IN OPENING INFILE2'), a rotina 9999-ABEND é chamada, RETURN-CODE é definido para 16, e o programa encerra

19. DADO que um arquivo JCL é fornecido para submissão QUANDO a validação de extensão é realizada ENTÃO apenas arquivos com extensão exatamente '.jcl' (case-sensitive) são aceitos, caso contrário a mensagem 'Only files with jcl extension can be submitted on mainframe' é exibida e a execução é encerrada

20. DADO que a submissão de arquivo JCL é solicitada QUANDO a verificação de conectividade do túnel FTP é realizada ENTÃO o comando 'ps f' verifica se a porta 2121 está em execução, se a contagem for igual a 1 (apenas grep) a mensagem 'FTP Tunnel to Ensono not running.' é exibida e a execução é encerrada

21. DADO que o túnel FTP está ativo e o arquivo JCL foi validado QUANDO a submissão via FTP é executada ENTÃO o cliente tnftp conecta a localhost:2121, executa 'quote site filetype=JES' para configurar tipo JES, transfere o arquivo com 'put $file_name', e encerra com 'bye'

22. DADO que o arquivo JCL foi submetido com sucesso QUANDO o job INTRDRJ1 é executado ENTÃO o programa IEBGENER lê o dataset JCL armazenado 'AWS.M2.CARDDEMO.JCL(INTRDRJ2)' com DCB LRECL=80 e BLKSIZE=80, e direciona para SYSOUT=(A,INTRDR) para submissão automática do job encadeado INTRDRJ2

23. DADO que o arquivo sequencial de saldo de categorias de transação existe QUANDO a migração VSAM é executada ENTÃO o comando IDCAMS REPRO copia registros de 'AWS.M2.CARDDEMO.TCATBALF.PS' (DISP=SHR) para 'AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS' (DISP=OLD), preservando chave de 17 bytes e dados de 50 bytes

24. DADO que a operação REPRO é executada QUANDO a migração de dados é realizada ENTÃO a operação é atômica - todos os registros são copiados com sucesso ou nenhum é, e registros malformados resultam em erro e interrupção do processo

25. DADO que o job de carregamento IMS é executado QUANDO o programa DFSRRC00 é invocado ENTÃO o programa executa em modo BMP com PSB PSBPAUTB, processa INFILE1 (registros raiz) e INFILE2 (registros filhos), valida integridade referencial, e registra estatísticas de processamento em SYSPRINT

26. DADO que o job de carregamento IMS está configurado QUANDO a alocação de memória é definida ENTÃO REGION=0M permite uso dinâmico de memória, o tempo máximo de execução é limitado a 1440 minutos (24 horas), e a notificação é enviada a &SYSUID

27. DADO que ocorrem registros filhos órfãos (sem registro raiz correspondente) QUANDO o carregamento IMS é executado ENTÃO esses registros são rejeitados e registrados como erros, mas o processamento continua para registros válidos

28. DADO que o espaço em disco do banco de dados IMS está cheio QUANDO a inserção de registros é realizada ENTÃO o programa falha com erro de alocação de espaço e o banco de dados pode ficar em estado inconsistente, requerendo recuperação manual

29. DADO que qualquer status de arquivo diferente de '00', espaços ou '10' é detectado QUANDO a leitura de arquivo é realizada ENTÃO a mensagem de erro apropriada é exibida e a rotina 9999-ABEND é chamada com código de retorno 16

30. DADO que o arquivo INFILE1 está vazio QUANDO o carregamento IMS é executado ENTÃO o programa completa com sucesso sem inserir dados

31. DADO que o arquivo INFILE2 contém registros com ROOT-SEG-KEY não numérico QUANDO a validação é realizada ENTÃO a condição IS NUMERIC falha e o registro é rejeitado com mensagem de erro apropriada
 
 


## Cenários de Teste

1. Verificar que o arquivo VSAM 'AWS.CUSTDATA.CLUSTER' é criado com estrutura INDEXED quando o job de inicialização é executado pela primeira vez

2. Confirmar que o arquivo VSAM anterior é removido completamente sem gerar erro quando um novo arquivo precisa ser criado

3. Validar que a chave primária tem exatamente 10 bytes começando na posição 0 e que cada registro ocupa 500 bytes fixos

4. Verificar que o arquivo VSAM suporta até 4 usuários simultâneos em modo leitura com SHAREOPTIONS(1 4)

5. Confirmar que a opção ERASE sobrescreve dados ao deletar para garantir segurança de dados sensíveis de clientes

6. Validar que a replicação VSAM usando IDCAMS REPRO copia todos os registros mantendo integridade estrutural

7. Verificar que o programa CBCUS01C lê o arquivo VSAM KSDS em modo compartilhado (DISP=SHR) sem conflitos

8. Confirmar que o programa PAUDBLOD inicializa corretamente capturando data em formato YYMMDD e dia do ano em formato YYDDD

9. Validar que ambos os arquivos INFILE1 e INFILE2 são abertos com sucesso e o programa aborta se algum falhar

10. Verificar que cada registro de segmento raiz (PAUTSUM0) de 100 bytes é lido e movido para estrutura PENDING-AUTH-SUMMARY

11. Confirmar que a contagem WS-NO-SUMRY-READ é incrementada corretamente para cada registro raiz lido

12. Validar que a inserção de segmento raiz usando CBLTDLI com função FUNC-ISRT retorna status PCB espaço para sucesso

13. Verificar que registros raiz duplicados (status PCB 'II') são detectados e a mensagem 'ROOT SEGMENT ALREADY IN DB' é exibida

14. Confirmar que WS-TOT-REC-WRITTEN é incrementado apenas para inserções bem-sucedidas de segmento raiz

15. Validar que cada registro de segmento filho (PAUTDTL1) contém ROOT-SEG-KEY numérico de 11 dígitos COMP-3

16. Verificar que a validação IS NUMERIC rejeita ROOT-SEG-KEY não numérico com mensagem de erro apropriada

17. Confirmar que a contagem WS-NO-DTL-READ é incrementada corretamente para cada registro filho lido

18. Validar que a rotina 3100-INSERT-CHILD-SEG executa GU com SSA qualificado contendo ACCNTID igual a ROOT-SEG-KEY

19. Verificar que a SSA qualificada é construída dinamicamente com segmento 'PAUTSUM0', operador 'EQ', e valor de chave

20. Confirmar que a rotina 3200-INSERT-IMS-CALL é executada apenas se o segmento raiz pai for encontrado (status PCB espaço)

21. Validar que a inserção de segmento filho estabelece corretamente a relação hierárquica 1:N com o segmento raiz

22. Verificar que registros filhos duplicados (status PCB 'II') são detectados e a mensagem 'CHILD SEGMENT ALREADY IN DB' é exibida

23. Confirmar que falha na busca GU (status PCB diferente de espaço e 'II') exibe 'ROOT GU CALL FAIL' e aciona abend com código 16

24. Validar que falha na inserção ISRT (status PCB diferente de espaço e 'II') exibe 'INSERT CALL FAIL FOR CHILD' e aciona abend com código 16

25. Verificar que ambos os arquivos INFILE1 e INFILE2 são fechados com sucesso ao final do processamento

26. Confirmar que erros de fechamento não causam abend, permitindo finalização normal do programa

27. Validar que a mensagem 'CLOSING THE FILE' é exibida antes do fechamento dos arquivos

28. Verificar que arquivo JCL com extensão '.jcl' (case-sensitive) é aceito para submissão

29. Confirmar que arquivo com extensão diferente de '.jcl' (ex: '.txt', '.JCL') é rejeitado com mensagem de erro

30. Validar que a verificação de túnel FTP detecta corretamente se a porta 2121 está em execução

31. Verificar que a mensagem 'FTP Tunnel to Ensono not running.' é exibida quando o túnel não está ativo

32. Confirmar que o cliente tnftp conecta a localhost:2121 e executa 'quote site filetype=JES' para configurar tipo JES

33. Validar que o arquivo JCL é transferido com sucesso usando 'put $file_name' e a conexão é encerrada com 'bye'

34. Verificar que o programa IEBGENER lê o dataset JCL com DCB LRECL=80 e BLKSIZE=80

35. Confirmar que o job encadeado INTRDRJ2 é submetido automaticamente via SYSOUT=(A,INTRDR)

36. Validar que a migração VSAM copia registros com chave de 17 bytes e dados de 50 bytes corretamente

37. Verificar que a operação REPRO é atômica - todos os registros são copiados ou nenhum é

38. Confirmar que registros malformados no arquivo sequencial resultam em erro e interrupção do REPRO

39. Validar que o programa DFSRRC00 executa em modo BMP com PSB PSBPAUTB

40. Verificar que a integridade referencial entre registros raiz e filhos é validada durante carregamento IMS

41. Confirmar que registros filhos órfãos são rejeitados e registrados como erros

42. Validar que REGION=0M permite uso dinâmico de memória conforme necessário

43. Verificar que o tempo máximo de execução é limitado a 1440 minutos (24 horas)

44. Confirmar que a notificação de conclusão é enviada a &SYSUID

45. Validar que erro de alocação de espaço em disco IMS é detectado e reportado

46. Verificar que qualquer status de arquivo diferente de '00', espaços ou '10' resulta em abend com código 16

47. Confirmar que arquivo INFILE1 vazio resulta em conclusão bem-sucedida sem inserir dados

48. Validar que a data/hora atual é capturada corretamente em formato YYMMDD e YYDDD

49. Verificar que a mensagem 'IMS LOAD ABENDING ...' é exibida quando abend é acionado

50. Confirmar que RETURN-CODE é definido para 16 quando abend é acionado

51. Validar que o programa retorna via GOBACK após abend com código de erro apropriado

52. Verificar que o arquivo VSAM anterior é removido usando IDCAMS sem gerar erro se não existir

53. Confirmar que a alocação de espaço é 1 cilindro primário com 5 cilindros secundários (CYLINDERS(1 5))

54. Validar que o tamanho de registro é fixo em 500 bytes tanto para mínimo quanto máximo (RECORDSIZE(500 500))

55. Verificar que os componentes DATA e INDEX do cluster VSAM são criados corretamente

56. Confirmar que a segurança ERASE é aplicada para sobrescrever dados ao deletar

57. Validar que o arquivo VSAM é criado antes de qualquer operação de leitura ou escrita de dados de clientes

58. Verificar que mensagens detalhadas de erro são enviadas para SYSOUT=* para diagnóstico

59. Confirmar que o programa IDCAMS está disponível no sistema mainframe

60. Validar que permissões de administrador são suficientes para criar estruturas VSAM

61. Verificar que a integração com sistema de gerenciamento de dados de clientes funciona corretamente

62. Confirmar que o arquivo VSAM é compartilhado (DISP=SHR) permitindo acesso simultâneo

63. Validar que a estrutura KSDS garante registros organizados por chave primária

64. Verificar que o job é configurado com classe A e mensagens de classe 0

65. Confirmar que a biblioteca de carregamento contém o programa CBCUS01C

66. Validar que a infraestrutura mainframe z/OS executa jobs JCL corretamente

67. Verificar que registros duplicados por chave no arquivo VSAM são tratados conforme lógica implementada

68. Confirmar que o volume de dados não excede limites de tempo de execução configurados

69. Validar que o arquivo sequencial de origem está acessível para migração VSAM

70. Verificar que o arquivo VSAM de destino foi criado na etapa anterior antes da migração

71. Confirmar que ambos os arquivos estão no mesmo sistema z/OS para migração
 
 

 


## Subtarefas

### Inicialização de Arquivo VSAM de Dados de Clientes

Esta subtarefa é responsável pela criação e configuração inicial do arquivo VSAM (Virtual Storage Access Method) que armazena os dados dos clientes no sistema CardDemo. O processo executa em duas etapas principais:

**Etapa 1 - Exclusão de Arquivo Existente:**
Antes de criar um novo arquivo, o job verifica e remove qualquer arquivo VSAM anterior denominado 'AWS.CCDA.CUSTDATA.CLUSTER'. Isso garante um estado limpo e evita conflitos de dados duplicados ou corrompidos. O programa IDCAMS (IBM Data Class Access Method Services) é utilizado para executar esta operação de limpeza.

**Etapa 2 - Criação de Novo Cluster VSAM:**
Após a exclusão, um novo cluster VSAM é definido com as seguintes especificações:

- **Nome do Cluster:** AWS.CUSTDATA.CLUSTER
- **Alocação de Espaço:** 1 cilindro primário com 5 cilindros secundários (CYLINDERS(1 5))
- **Tamanho de Chave:** 10 bytes de comprimento, começando na posição 0 (KEYS(10 0))
- **Tamanho de Registro:** 500 bytes fixos tanto para registro mínimo quanto máximo (RECORDSIZE(500 500))
- **Opções de Compartilhamento:** SHAREOPTIONS(1 4) - permite leitura compartilhada mas escrita exclusiva, com 4 usuários simultâneos
- **Tipo de Organização:** INDEXED (organização indexada para acesso rápido por chave)
- **Segurança:** ERASE - sobrescreve dados ao deletar para garantir segurança

**Estrutura de Componentes:**
O cluster é composto por dois componentes:
- **DATA (AWS.CUSTDATA.CLUSTER.DATA):** Armazena os registros de dados dos clientes
- **INDEX (AWS.CUSTDATA.CLUSTER.INDEX):** Mantém o índice para acesso rápido aos registros

**Regras de Negócio:**
- O arquivo deve ser criado com estrutura indexada para permitir busca eficiente de clientes por chave primária
- A chave primária tem 10 bytes, tipicamente contendo o número de identificação do cliente
- Cada registro de cliente ocupa exatamente 500 bytes, permitindo armazenamento de informações completas como nome, endereço, telefone, email e dados de contato
- O arquivo suporta até 4 usuários simultâneos em modo leitura, garantindo concorrência controlada

**Tratamento de Casos Extremos:**
- Se o arquivo anterior não existir, a exclusão é ignorada sem gerar erro
- Se houver falta de espaço em disco, o job falha com mensagem de erro apropriada
- A opção ERASE garante que dados sensíveis de clientes não possam ser recuperados após exclusão

**Validação e Restrições:**
- O tamanho do registro (500 bytes) é fixo e não pode variar
- A chave deve ter exatamente 10 bytes para manter consistência com o sistema
- O arquivo deve ser criado antes de qualquer operação de leitura ou escrita de dados de clientes

**Mecanismo de Tratamento de Erros:**
O job utiliza SYSPRINT para registrar todas as operações e mensagens de erro. Se a criação falhar, mensagens detalhadas são enviadas para a fila de saída (SYSOUT=*), permitindo diagnóstico do problema.

**Dependências:**
- Depende do programa IDCAMS estar disponível no sistema mainframe
- Requer permissões de administrador para criar estruturas VSAM
- Deve ser executado antes de qualquer job que acesse dados de clientes
- Integra-se com o sistema de gerenciamento de dados de clientes para fornecer armazenamento persistente
 

#### Referências
<div class="badges">
  <a href="/BATCH/DEFCUST" class="badge">DEFCUST</a>
</div>
 

### Submissão Dinâmica de Job JCL Encadeado

Este subtask implementa um mecanismo de submissão dinâmica de jobs JCL encadeados através do INTRDR (Internal Reader). O componente utiliza o programa IEBGENER para ler o dataset JCL armazenado (AWS.M2.CARDDEMO.JCL(INTRDRJ2)) e direcioná-lo para a fila de submissão de jobs do sistema operacional (SYSOUT=(A,INTRDR)). O DCB (Data Control Block) é configurado com LRECL=80 e BLKSIZE=80, padrão para registros JCL em mainframe. Este mecanismo permite que um job (INTRDRJ1) dispare automaticamente a execução de outro job (INTRDRJ2) sem intervenção manual, criando uma cadeia de processamento automatizada. A funcionalidade é crítica para orquestração de processos de migração em múltiplas etapas. O IEBGENER copia o conteúdo do dataset JCL linha por linha, preservando a formatação necessária para interpretação pelo subsistema JES (Job Entry Subsystem). Não há validação de sintaxe JCL realizada neste ponto; a validação ocorre quando o job é processado pelo JES. Em caso de indisponibilidade do dataset INTRDRJ2, o job falhará com erro de alocação de dataset. O job depende da existência do dataset JCL catalogado e da configuração adequada do INTRDR no sistema.
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTRDRJ1" class="badge">INTRDRJ1</a>
</div>
 

### Replicação de Arquivo VSAM para Banco de Dados IMS

Esta subtarefa implementa a replicação de dados de um arquivo VSAM de origem para um arquivo VSAM de destino, especificamente preparando dados para integração com o banco de dados IMS (Information Management System) do mainframe. O componente utiliza o utilitário IDCAMS (Integrated Data Cluster Access Method Services) para executar a operação REPRO (Reproduce), que copia registros de um arquivo de entrada (IN) para um arquivo de saída (OUT).

Regras de Negócio Implementadas:
- O arquivo de origem (AWS.M2.CARDEMO.FTP.TEST.BKUP) contém dados de backup que precisam ser replicados para o ambiente de teste IMS
- O arquivo de destino (AWS.M2.CARDEMO.FTP.TEST.BKUP.INTRDR) é preparado como índice DEMODX para o banco de dados DEMODB do IMS
- A operação mantém a integridade estrutural dos dados VSAM durante a transferência
- O processamento ocorre em modo compartilhado (DISP=SHR), permitindo acesso simultâneo sem bloqueios exclusivos

Configurações de Execução:
- Classe de Job: A (prioridade alta)
- Classe de Mensagem: H (saída para impressora)
- Nível de Mensagem: (1,1) - apenas mensagens de início e fim de job
- Região de Memória: 5M (5 megabytes alocados para execução)
- Número Dinâmico de Alocações: 200 (permite até 200 alocações dinâmicas de datasets)
- Notificação: Enviada ao usuário que submeteu o job (&SYSUID)

Validação e Tratamento de Erros:
- O utilitário IDCAMS valida automaticamente a estrutura do arquivo VSAM de origem antes de iniciar a replicação
- Se o arquivo de origem não existir ou estiver corrompido, o job falha com código de retorno não-zero
- Se o arquivo de destino não tiver espaço suficiente, a operação REPRO é interrompida
- A saída de diagnóstico é direcionada para SYSPRINT (impressora do sistema) para auditoria

Dependências:
- Utilitário IDCAMS disponível no ambiente mainframe
- Arquivo de origem (AWS.M2.CARDEMO.FTP.TEST.BKUP) deve existir e estar acessível
- Arquivo de destino (AWS.M2.CARDEMO.FTP.TEST.BKUP.INTRDR) deve estar pré-alocado ou ser criado automaticamente
- Banco de dados IMS (DEMODB) deve estar configurado para aceitar o índice DEMODX
- Permissões de acesso adequadas para leitura do arquivo de origem e escrita no arquivo de destino

Casos Extremos:
- Se o arquivo de origem estiver vazio, a operação REPRO cria um arquivo de destino vazio
- Se houver registros duplicados no arquivo de origem, todos são copiados para o destino (sem deduplicação)
- Se a operação for interrompida durante a execução, o arquivo de destino pode ficar em estado inconsistente e requer limpeza manual antes de uma nova tentativa
 

#### Referências
<div class="badges">
  <a href="/BATCH/INTRDRJ2" class="badge">INTRDRJ2</a>
</div>
 

### Carregamento de Banco de Dados IMS com Dados de Autenticação de Cliente

Este subtask é responsável por executar o programa DFSRRC00 do IMS (Information Management System) para carregar dados de autenticação de cliente (PAUTDB - Pauthentication Database) em um banco de dados hierárquico do IMS. O processo utiliza o programa BMP (Batch Message Processing) com o PSB (Program Specification Block) PSBPAUTB para processar dois arquivos de entrada estruturados em relação pai-filho.

Regras de Negócio Implementadas:
- O carregamento segue a estrutura hierárquica do IMS com registros raiz (INFILE1) e registros filhos (INFILE2)
- O programa executa em modo batch, permitindo processamento em lote de grandes volumes de dados de autenticação
- A alocação de memória é configurada como REGION=0M, permitindo uso dinâmico de memória conforme necessário
- O tempo máximo de execução é limitado a 1440 minutos (24 horas) para evitar travamentos indefinidos

Estrutura de Dados:
- INFILE1 (AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO): Contém registros raiz de autenticação de cliente com informações principais
- INFILE2 (AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO): Contém registros filhos associados aos registros raiz, representando dados relacionados de autenticação
- A relação é 1:N (um registro raiz pode ter múltiplos registros filhos)

Validação e Restrições:
- O programa valida a integridade referencial entre registros raiz e filhos durante o carregamento
- Verifica se todos os registros filhos possuem referência válida a um registro raiz existente
- Valida o formato e tamanho dos registros de acordo com a definição do DBD (Database Description) do IMS
- Rejeita registros com campos obrigatórios ausentes ou com valores inválidos

Tratamento de Erros:
- Erros de processamento são registrados em IMSERR (saída de erro do IMS)
- Dumps de sistema são capturados em SYSUDUMP para diagnóstico de falhas
- Mensagens de status são enviadas para SYSPRINT com nível de detalhe (1,1) para rastreamento completo
- Se ocorrer falha crítica, o job é notificado ao usuário especificado em NOTIFY=&SYSUID
- O programa retorna código de retorno que indica sucesso ou tipo de falha

Dependências:
- Depende da biblioteca STEPLIB que contém o programa DFSRRC00 e componentes IMS (SDFSRESL)
- Requer acesso às bibliotecas PSB (Program Specification Block) e DBD (Database Description) do IMS
- Depende da disponibilidade do banco de dados IMS e seus recursos de lock/latch
- Requer permissões de acesso aos datasets de entrada (INFILE1, INFILE2) e ao banco de dados de destino
- Integra-se com o sistema de logging do IMS (IMSLOGR) para auditoria de operações

Fluxo de Processamento:
1. O programa DFSRRC00 é invocado com parâmetros: BMP (modo batch), PAUDBLOD (programa de carregamento), PSBPAUTB (bloco de especificação do programa)
2. Lê registros raiz do INFILE1 sequencialmente
3. Para cada registro raiz, lê os registros filhos associados do INFILE2
4. Valida a integridade dos dados e relacionamentos
5. Insere os registros no banco de dados IMS PAUTDB
6. Registra estatísticas de processamento (quantidade de registros processados, erros encontrados)
7. Gera relatório de execução em SYSPRINT

Casos Extremos:
- Se INFILE1 estiver vazio, o programa completa com sucesso sem inserir dados
- Se INFILE2 contiver registros filhos órfãos (sem registro raiz correspondente), esses registros são rejeitados e registrados como erros
- Se ocorrer falha durante o processamento, o programa pode deixar o banco de dados em estado inconsistente; neste caso, é necessário executar recuperação ou rollback
- Se o espaço em disco do banco de dados IMS estiver cheio, o programa falha com erro de alocação de espaço
 

#### Referências
<div class="badges">
  <a href="/BATCH/LOADPADB" class="badge">LOADPADB</a>
</div>
 

### Leitura e Validação de Arquivo de Segmento Raiz de Autorização Pendente

Esta subtarefa é responsável pela leitura sequencial do arquivo de entrada INFILE1, que contém registros de segmento raiz de autorização pendente (PAUTSUM0). O componente abre o arquivo em modo de acesso sequencial e lê registros de 100 bytes cada. Para cada registro lido com sucesso (status de arquivo '00' ou espaços), o conteúdo é movido para a estrutura de dados PENDING-AUTH-SUMMARY. A leitura continua até que o status de arquivo seja '10', indicando fim de arquivo (EOF). Regras de negócio implementadas: (1) Validação de abertura de arquivo - se o status não for '00' ou espaços, o programa exibe mensagem de erro e aborta; (2) Tratamento de fim de arquivo - quando status '10' é detectado, a flag END-ROOT-SEG-FILE é definida como 'Y' para encerrar o loop de leitura; (3) Rastreamento de registros - a variável WS-NO-SUMRY-READ conta o número de registros de resumo lidos. Tratamento de erros: qualquer status de arquivo diferente de '00', espaços ou '10' resulta em mensagem de erro e chamada à rotina de abend (9999-ABEND) com código de retorno 16. Dependências: arquivo INFILE1 deve estar disponível no ambiente de execução; estrutura CIPAUSMY define o layout do segmento raiz.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBLOD" class="badge">PAUDBLOD</a>
</div>
 

### Inserção de Segmento Raiz de Autorização Pendente no Banco de Dados IMS

Esta subtarefa executa a inserção de registros de segmento raiz (PAUTSUM0) no banco de dados IMS utilizando a chamada CBLTDLI com função FUNC-ISRT (Insert). Para cada registro lido do arquivo INFILE1, o programa chama a rotina 2100-INSERT-ROOT-SEG que invoca a API IMS com os parâmetros: função de inserção, máscara PCB (PAUTBPCB), estrutura de dados PENDING-AUTH-SUMMARY e SSA não qualificado (ROOT-UNQUAL-SSA). Regras de negócio implementadas: (1) Inserção de segmento raiz - cada registro de autorização pendente é inserido como segmento raiz na hierarquia IMS; (2) Tratamento de duplicatas - se o status PCB retornar 'II' (Duplicate Segment Found), o programa exibe mensagem 'ROOT SEGMENT ALREADY IN DB' mas continua o processamento sem abortar; (3) Validação de sucesso - status PCB espaço indica sucesso e exibe 'ROOT INSERT SUCCESS'; (4) Rastreamento de inserções - variável WS-TOT-REC-WRITTEN incrementa para cada inserção bem-sucedida. Tratamento de erros: qualquer status PCB diferente de espaço ou 'II' resulta em mensagem de erro 'ROOT INSERT FAILED' seguida de abend. Dependências: PSB (Program Specification Block) PAUTBPCB deve estar agendado no IMS; banco de dados IMS deve estar disponível e acessível; estrutura PENDING-AUTH-SUMMARY deve estar corretamente preenchida com dados do arquivo de entrada.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBLOD" class="badge">PAUDBLOD</a>
</div>
 

### Leitura e Validação de Arquivo de Segmento Filho de Detalhes de Autorização Pendente

Esta subtarefa é responsável pela leitura sequencial do arquivo de entrada INFILE2, que contém registros de segmento filho de detalhes de autorização pendente (PAUTDTL1). O arquivo é aberto em modo de acesso sequencial. Cada registro lido possui 200 bytes de dados, estruturado em dois campos: ROOT-SEG-KEY (chave numérica de 11 dígitos em formato COMP-3) e CHILD-SEG-REC (dados do segmento filho com 200 bytes). A leitura continua até que o status de arquivo seja '10' (EOF). Regras de negócio implementadas: (1) Validação de abertura de arquivo - se o status não for '00' ou espaços, o programa exibe mensagem de erro e aborta; (2) Validação de chave numérica - antes de processar cada registro, o programa verifica se ROOT-SEG-KEY é numérico usando a condição IS NUMERIC; (3) Tratamento de fim de arquivo - quando status '10' é detectado, a flag END-CHILD-SEG-FILE é definida como 'Y'; (4) Rastreamento de registros - a variável WS-NO-DTL-READ conta o número de registros de detalhe lidos. Tratamento de erros: qualquer status de arquivo diferente de '00', espaços ou '10' resulta em mensagem de erro e abend. Dependências: arquivo INFILE2 deve estar disponível; estrutura CIPAUDTY define o layout do segmento filho; ROOT-SEG-KEY deve conter referência válida para segmento raiz existente no banco de dados.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBLOD" class="badge">PAUDBLOD</a>
</div>
 

### Inserção de Segmento Filho de Detalhes de Autorização Pendente no Banco de Dados IMS

Esta subtarefa executa a inserção de registros de segmento filho (PAUTDTL1) no banco de dados IMS, estabelecendo a relação hierárquica com o segmento raiz correspondente. O processo ocorre em duas etapas: (1) Busca do segmento raiz pai (GU - Get Unique) e (2) Inserção do segmento filho (ISRT). Na primeira etapa, a rotina 3100-INSERT-CHILD-SEG chama CBLTDLI com função FUNC-GU, utilizando SSA qualificado (ROOT-QUAL-SSA) que contém a chave ACCNTID com valor igual a ROOT-SEG-KEY extraído do arquivo INFILE2. A SSA qualificada é construída dinamicamente: segmento 'PAUTSUM0', operador 'EQ', e valor de chave QUAL-SSA-KEY-VALUE. Se o segmento raiz for encontrado com sucesso (status PCB = espaço), a rotina 3200-INSERT-IMS-CALL é executada para inserir o segmento filho. Regras de negócio implementadas: (1) Validação de parentesco - o segmento filho só pode ser inserido se o segmento raiz pai existir no banco de dados; (2) Construção dinâmica de SSA - a chave de qualificação é movida de ROOT-SEG-KEY para QUAL-SSA-KEY-VALUE antes da chamada GU; (3) Tratamento de duplicatas - se status PCB retornar 'II', o programa exibe 'CHILD SEGMENT ALREADY IN DB' mas continua; (4) Validação de sucesso - status PCB espaço indica sucesso e exibe 'CHILD SEGMENT INSERTED SUCCESS'. Tratamento de erros: (1) Se GU falhar (status PCB diferente de espaço e 'II'), o programa exibe 'ROOT GU CALL FAIL' com status e conteúdo de PAUT-KEYFB, seguido de abend; (2) Se ISRT falhar (status PCB diferente de espaço e 'II'), o programa exibe 'INSERT CALL FAIL FOR CHILD' com status e PAUT-KEYFB, seguido de abend. Dependências: segmento raiz PAUTSUM0 com ACCNTID correspondente deve existir no banco de dados IMS; PSB PAUTBPCB deve estar agendado; estrutura PENDING-AUTH-DETAILS deve estar corretamente preenchida; banco de dados IMS deve estar disponível.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBLOD" class="badge">PAUDBLOD</a>
</div>
 

### Inicialização do Programa e Abertura de Arquivos de Entrada

Esta subtarefa realiza a inicialização do programa PAUDBLOD e a abertura dos arquivos de entrada necessários para o processo de migração de dados. Na rotina 1000-INITIALIZE, o programa: (1) Aceita a data atual do sistema usando ACCEPT CURRENT-DATE FROM DATE, armazenando em formato YYMMDD (6 dígitos); (2) Aceita o dia do ano usando ACCEPT CURRENT-YYDDD FROM DAY, armazenando em formato YYDDD (5 dígitos); (3) Exibe mensagens de inicialização incluindo data atual; (4) Abre INFILE1 em modo INPUT sequencial com verificação de status WS-INFIL1-STATUS; (5) Abre INFILE2 em modo INPUT sequencial com verificação de status WS-INFIL2-STATUS. Regras de negócio implementadas: (1) Captura de data/hora - as variáveis CURRENT-DATE e CURRENT-YYDDD são utilizadas para rastreamento de quando o processo foi executado; (2) Validação de abertura - ambos os arquivos devem ser abertos com sucesso antes de prosseguir; (3) Inicialização de flags - todas as flags de controle (END-ROOT-SEG-FILE, END-CHILD-SEG-FILE, WS-ERR-FLG) são inicializadas com valores padrão. Tratamento de erros: (1) Se INFILE1 não abrir com status '00' ou espaços, o programa exibe 'ERROR IN OPENING INFILE1' com o status e executa abend; (2) Se INFILE2 não abrir com status '00' ou espaços, o programa exibe 'ERROR IN OPENING INFILE2' com o status e executa abend. Dependências: arquivos INFILE1 e INFILE2 devem estar disponíveis no ambiente de execução; sistema operacional deve fornecer data e dia do ano; PSB PAUTBPCB deve estar disponível para uso posterior.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBLOD" class="badge">PAUDBLOD</a>
</div>
 

### Fechamento de Arquivos de Entrada e Finalização do Programa

Esta subtarefa realiza o fechamento dos arquivos de entrada e a finalização controlada do programa PAUDBLOD. Na rotina 4000-FILE-CLOSE, o programa: (1) Exibe mensagem 'CLOSING THE FILE'; (2) Fecha INFILE1 com verificação de status WS-INFIL1-STATUS; (3) Fecha INFILE2 com verificação de status WS-INFIL2-STATUS; (4) Retorna ao programa chamador via GOBACK. Regras de negócio implementadas: (1) Fechamento ordenado - os arquivos são fechados sequencialmente após o processamento completo; (2) Validação de fechamento - cada arquivo deve ser fechado com sucesso (status '00' ou espaços); (3) Limpeza de recursos - o fechamento garante que os recursos de arquivo sejam liberados adequadamente. Tratamento de erros: (1) Se INFILE1 não fechar com status '00' ou espaços, o programa exibe 'ERROR IN CLOSING 1ST FILE' com o status, mas continua o processamento; (2) Se INFILE2 não fechar com status '00' ou espaços, o programa exibe 'ERROR IN CLOSING 2ND FILE' com o status, mas continua o processamento; (3) Diferentemente dos erros de abertura, erros de fechamento não causam abend, permitindo que o programa finalize normalmente. Dependências: INFILE1 e INFILE2 devem estar abertos antes desta rotina ser executada; todas as leituras e inserções devem estar completas antes do fechamento.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBLOD" class="badge">PAUDBLOD</a>
</div>
 

### Tratamento de Erros e Abend do Programa

Esta subtarefa implementa o mecanismo de tratamento de erros e abend (abnormal end) do programa PAUDBLOD. A rotina 9999-ABEND é chamada quando ocorrem erros críticos que impedem a continuação do processamento. Quando acionada, a rotina: (1) Exibe mensagem 'IMS LOAD ABENDING ...'; (2) Define RETURN-CODE para 16, indicando término anormal; (3) Executa GOBACK para retornar ao programa chamador com código de erro. Regras de negócio implementadas: (1) Código de retorno padronizado - o valor 16 é utilizado consistentemente para indicar falha crítica; (2) Notificação de erro - mensagem de abend é exibida antes do término; (3) Encerramento imediato - quando abend é acionado, o programa não tenta recuperação. Cenários que acionam abend: (1) Falha na abertura de INFILE1 ou INFILE2; (2) Falha na inserção de segmento raiz (status PCB diferente de espaço e 'II'); (3) Falha na busca de segmento raiz pai (GU call fail); (4) Falha na inserção de segmento filho (status PCB diferente de espaço e 'II'). Tratamento de erros: o programa não implementa recuperação automática; todos os erros críticos resultam em abend com código 16. Dependências: rotina é chamada por outras rotinas quando condições de erro são detectadas; código de retorno é interpretado pelo programa chamador ou sistema operacional para determinar ações subsequentes.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBLOD" class="badge">PAUDBLOD</a>
</div>
 

### Leitura de Arquivo VSAM de Dados de Clientes

Esta subtarefa é responsável pela execução do programa COBOL CBCUS01C que realiza a leitura do arquivo VSAM (Virtual Storage Access Method) KSDS (Key-Sequenced Data Set) contendo os dados mestres de clientes. O componente READCUST é um job JCL (Job Control Language) que orquestra o processamento em lote dessa operação crítica.

Funcionalidades principais:
- Acessa o arquivo VSAM KSDS localizado em 'AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS' que armazena os registros mestres de clientes de forma sequenciada por chave
- Carrega o programa executável CBCUS01C a partir da biblioteca de carregamento 'AWS.M2.CARDDEMO.LOADLIB'
- Executa o processamento em modo batch, permitindo o processamento em lote de grandes volumes de dados de clientes
- Redireciona a saída padrão (SYSOUT) e relatórios de impressão (SYSPRINT) para o dispositivo de saída padrão do sistema

Regras de negócio implementadas:
- O arquivo de dados de clientes é compartilhado (DISP=SHR), permitindo acesso simultâneo por múltiplos processos
- A estrutura KSDS garante que os registros de clientes sejam organizados por chave primária, facilitando buscas e atualizações eficientes
- O job é configurado com classe A e mensagens de classe 0, indicando prioridade de processamento e nível de detalhe de mensagens
- A notificação de conclusão é enviada ao usuário que submeteu o job (&SYUID)

Validação e tratamento de erros:
- O job utiliza DISP=SHR para garantir que o arquivo esteja disponível e acessível
- Se o arquivo CUSTDATA.VSAM.KSDS não existir ou estiver indisponível, o job falhará com um erro de alocação de dataset
- Se a biblioteca de carregamento não contiver o programa CBCUS01C, o job falhará com um erro de programa não encontrado
- Os relatórios de saída (SYSOUT e SYSPRINT) capturam qualquer mensagem de erro ou aviso gerado durante a execução

Dependências:
- Depende da existência e disponibilidade do arquivo VSAM KSDS 'AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS'
- Depende da compilação e disponibilidade do programa COBOL CBCUS01C na biblioteca 'AWS.M2.CARDDEMO.LOADLIB'
- Depende da infraestrutura mainframe z/OS para execução de jobs JCL
- Integra-se com o sistema de gerenciamento de dados de clientes para importação e sincronização de informações mestres

Casos extremos:
- Se o arquivo VSAM estiver corrompido, o programa CBCUS01C pode falhar durante a leitura de registros específicos
- Se houver registros duplicados por chave no arquivo VSAM, o comportamento dependerá da lógica implementada em CBCUS01C
- Se o volume de dados for muito grande, o job pode exceder limites de tempo de execução configurados no sistema
 

#### Referências
<div class="badges">
  <a href="/BATCH/READCUST" class="badge">READCUST</a>
</div>
 

### Validação de Extensão de Arquivo JCL

Este subtask implementa a validação de tipo de arquivo para garantir que apenas arquivos JCL (Job Control Language) sejam submetidos ao mainframe. A validação verifica se a extensão do arquivo fornecido é exatamente '.jcl'. Se a extensão não corresponder a '.jcl', o script exibe uma mensagem de erro 'Only files with jcl extension can be submitted on mainframe' e encerra a execução com código de saída. Esta validação é crítica para evitar a submissão de arquivos incompatíveis ou malformados ao sistema mainframe, prevenindo erros de processamento e possíveis corrupções de dados. A regra de negócio implementada é: extensão_arquivo == '.jcl' (comparação exata, case-sensitive). Exemplo: um arquivo nomeado 'dados_clientes.jcl' seria aceito, enquanto 'dados_clientes.txt' ou 'dados_clientes.JCL' seriam rejeitados. O tratamento de erro é imediato e impede qualquer ação subsequente.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_submit.sh" class="badge">remote_submit.sh</a>
</div>
 

### Verificação de Conectividade do Túnel FTP

Este subtask verifica se o túnel FTP para a Ensono está ativo e operacional antes de tentar submeter qualquer arquivo. O script utiliza o comando 'ps f' para listar processos em execução e conta quantas vezes a string '2121:' aparece nos resultados (porta 2121 é a porta do túnel FTP). A lógica de validação é: se a contagem de processos for igual a 1, significa que o túnel não está em execução (apenas o próprio comando grep aparece nos resultados). Neste caso, o script exibe a mensagem 'FTP Tunnel to Ensono not running.' e encerra a execução. Esta verificação é essencial para garantir que a infraestrutura de comunicação com o mainframe está disponível antes de tentar transferir dados. A dependência crítica é a disponibilidade do túnel SSH/FTP na porta 2121 para localhost. Exemplo: se o processo 'ssh -L 2121:mainframe.ensono.com:21' não estiver em execução, a validação falhará e impedirá a submissão.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_submit.sh" class="badge">remote_submit.sh</a>
</div>
 

### Submissão de Arquivo JCL via FTP

Este subtask realiza a transferência efetiva do arquivo JCL para o mainframe através de FTP. O script utiliza o cliente 'tnftp' (FTP de Trusted X11) para conectar ao localhost na porta 2121 (túnel FTP local) e submeter o arquivo. O processo segue os seguintes passos: (1) conecta ao servidor FTP em localhost:2121; (2) executa 'pwd' para verificar o diretório atual; (3) envia o comando 'quote site filetype=JES' para configurar o tipo de arquivo como JES (Job Entry Subsystem), que é o formato esperado pelo mainframe para processamento de jobs; (4) executa 'put $file_name' para transferir o arquivo especificado; (5) encerra a conexão com 'bye'. A variável $file_name contém o nome do arquivo a ser transferido (primeiro argumento do script). O comando 'quote site filetype=JES' é crítico pois instrui o mainframe a tratar o arquivo como um job JCL a ser processado, não como um arquivo de dados comum. A dependência é a disponibilidade do cliente tnftp no sistema e a conectividade do túnel FTP. Exemplo: submeter 'importar_clientes.jcl' resultaria na execução do job JCL no mainframe para importar dados de clientes.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_submit.sh" class="badge">remote_submit.sh</a>
</div>
 

### Migração de Dados de Saldo de Categoria de Transação de Arquivo Sequencial para VSAM

Esta subtarefa executa a transferência de dados de saldo de categorias de transações de um arquivo sequencial (PS - Physical Sequential) para o arquivo VSAM recém-criado. O processo utiliza o comando REPRO (Reproduce) do IDCAMS para copiar registros do arquivo de entrada 'AWS.M2.CARDDEMO.TCATBALF.PS' (arquivo sequencial com disposição SHR - shared) para o arquivo de saída 'AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS' (arquivo VSAM com disposição OLD - exclusive). O REPRO preserva a integridade dos dados durante a migração, mantendo a estrutura e conteúdo de cada registro. Cada registro contém informações de saldo de categoria com chave de 17 bytes e dados de 50 bytes. A operação é atômica - ou todos os registros são copiados com sucesso, ou nenhum é. Validações implícitas incluem: verificação de formato de registro, validação de tamanho de chave (17 bytes), validação de tamanho de registro (50 bytes). Tratamento de erros: se houver registros malformados no arquivo de origem, o REPRO reporta erro e interrompe o processo. Dependências: arquivo sequencial de origem deve existir e estar acessível; arquivo VSAM de destino deve ter sido criado na etapa anterior; ambos os arquivos devem estar no mesmo sistema z/OS.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TCATBALF" class="badge">TCATBALF</a>
</div>
 
 
 