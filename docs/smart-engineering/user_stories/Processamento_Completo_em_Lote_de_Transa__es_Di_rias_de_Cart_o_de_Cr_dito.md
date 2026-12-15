# Processamento Completo em Lote de Transações Diárias de Cartão de Crédito

## História de Usuário
Como um operador de sistemas de processamento em lote, eu quero executar um ciclo completo e automatizado de processamento de transações diárias de cartão de crédito, incluindo validação, armazenamento, sincronização e geração de relatórios, para que todas as transações do dia sejam processadas com integridade, consistência e rastreabilidade, garantindo que os dados estejam disponíveis para o sistema online (OLTP) e para auditoria.


## Critérios de Aceitação

1. DADO que o túnel FTP para o mainframe Ensono está ativo na porta 2121 QUANDO o script de orquestração é iniciado ENTÃO o sistema valida a conectividade e prossegue com o processamento ou encerra com mensagem de erro clara

2. DADO que o arquivo de transações diárias (DALYTRAN.PS) com 430 bytes por registro está disponível QUANDO o componente CBTRN02C executa a leitura sequencial ENTÃO cada registro é validado quanto a: formato fixo, existência de referência cruzada em CARDXREF.VSAM.KSDS, existência de conta em ACCTDATA.VSAM.KSDS, campos obrigatórios (número do cartão, valor, data), e registros inválidos são direcionados para DALYREJS com código de erro específico

3. DADO que transações foram validadas com sucesso QUANDO o arquivo mestre TRANFILE.VSAM.KSDS é atualizado ENTÃO cada transação recebe identificador único sequencial, status 'PROCESSADA', timestamp de processamento, e duplicatas dentro de janela de 5 minutos são detectadas e rejeitadas

4. DADO que múltiplos arquivos VSAM (TRANFILE, TCATBALF, ACCTFILE, CARDXREF) precisam ser atualizados QUANDO operações de atualização são executadas ENTÃO integridade referencial é validada, locks pessimistas evitam conflitos concorrentes, todas as operações são registradas em log com timestamp, checksums detectam corrupção, e transações são processadas atomicamente com rollback completo em caso de falha

5. DADO que deadlock é detectado entre atualizações de múltiplos arquivos VSAM QUANDO o sistema identifica a condição de deadlock ENTÃO retry automático é executado até 3 tentativas, falhas de I/O notificam o operador, e mecanismo de recuperação reprocessa transações não confirmadas

6. DADO que o GDG (Generation Data Group) AWS.M2.CARDDEMO.TRANREPT precisa ser criado QUANDO o job REPTFILE executa IDCAMS DEFINE GENERATIONDATAGROUP ENTÃO estrutura é criada com limite de 10 gerações, novas execuções criam automaticamente nova geração (+1), gerações antigas são mantidas até limite, e se GDG já existe o job falha com erro apropriado

7. DADO que backup de dados de transações é necessário QUANDO o job TRANBKP.jcl é executado ENTÃO arquivo de transações atual é copiado para arquivo de backup com timestamp, histórico é preservado, e validação confirma que todos os registros foram copiados com sucesso

8. DADO que o job CLOSEFIL.jcl é executado como primeiro na sequência QUANDO arquivos VSAM são fechados em CICS ENTÃO nenhum arquivo permanece em estado de acesso exclusivo, deadlocks são evitados, e sistema aguarda 5 segundos para processamento completo

9. DADO que arquivo mestre de contas (ACCTFILE.jcl) é atualizado QUANDO dados de contas são carregados ENTÃO informações críticas como saldo disponível, limite de crédito, status da conta estão sincronizadas e disponíveis para validações de transação

10. DADO que o job POSTTRAN.jcl é executado como job central de processamento QUANDO todas as transações pendentes são processadas ENTÃO validações incluem: saldo disponível suficiente, limite de crédito não excedido, status de cartão (ativo/bloqueado), status de conta (ativa/fechada), data/hora válida, saldo disponível é deduzido, saldo devedor é aumentado, juros são calculados conforme categoria, e registros de auditoria são criados

11. DADO que transações de clientes (POSTTRAN.jcl) e transações de sistema (INTCALC.jcl) precisam ser consolidadas QUANDO o job COMBTRAN.jcl é executado ENTÃO dois fluxos de transações são mesclados, ordem cronológica é mantida, duplicatas são eliminadas, validação confirma que saldo final consolidado = saldo inicial + todas as transações, e sistema aguarda 5 segundos para processamento

12. DADO que novos registros de transação foram adicionados ao arquivo VSAM QUANDO o job TRANIDX.jcl é executado ENTÃO índices alternativos são criados/atualizados, acesso rápido por diferentes chaves (cliente, data, tipo) é habilitado, e performance de consultas é otimizada

13. DADO que processamento em lote foi concluído com sucesso QUANDO o job OPENFIL.jcl é executado como último na sequência ENTÃO todos os arquivos VSAM são reabertos em CICS, dados atualizados ficam disponíveis para sistema OLTP, e usuários finais podem acessar transações processadas e saldos atualizados

14. DADO que transações precisam ser filtradas por data específica (2022-06-02) QUANDO o programa SORT é executado ENTÃO apenas transações com TRAN-PROC-DT = 2022-06-02 são incluídas, registros são ordenados ascendentemente por TRAN-CARD-NUM (16 bytes, posição 263), estrutura de dados é preservada, e dataset vazio é criado se nenhuma transação corresponder

15. DADO que transações precisam ser filtradas por intervalo de datas (2022-01-01 a 2022-07-06) QUANDO o programa SORT é executado com INCLUDE COND QUANDO (TRAN-PROC-DT >= 2022-01-01 AND TRAN-PROC-DT <= 2022-07-06) ENTÃO apenas transações dentro do intervalo são incluídas, ordenação por TRAN-CARD-NUM é aplicada, registros com datas fora do intervalo são excluídos, e duplicatas de cartão são mantidas em ordem sequencial

16. DADO que arquivo VSAM de transações precisa ser recriado QUANDO operações de inicialização são executadas ENTÃO: (1) arquivos VSAM são fechados em CICS, (2) arquivo existente é deletado com tolerância a falhas (MAXCC LE 08), (3) novo cluster KSDS é criado (1 cilindro primário + 5 secundários, 350 bytes fixo, chave 16 bytes posição 0), (4) dados são carregados de arquivo plano PS via REPRO, (5) índice alternativo é criado (26 bytes posição 304, NONUNIQUEKEY, UPGRADE ativo), (6) PATH é definido para acesso via índice, (7) BLDINDEX popula índice com todas as transações, (8) arquivos são reabertos em CICS

17. DADO que índice alternativo em timestamp de processamento precisa ser criado QUANDO IDCAMS DEFINE ALTERNATEINDEX é executado ENTÃO índice é criado com: chave começando posição 26 com 304 bytes, NONUNIQUEKEY permitindo múltiplas transações com mesmo timestamp, UPGRADE ativo para sincronização automática, alocação de 5 cilindros primários + 1 secundário, componentes DATA e INDEX são criados

18. DADO que PATH para índice alternativo precisa ser definido QUANDO IDCAMS DEFINE PATH é executado ENTÃO PATH nomeado AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.PATH é criado, relaciona índice alternativo ao cluster principal, permite acesso transparente a transações ordenadas por timestamp, e aplicações CICS podem navegar via índice como arquivo independente

19. DADO que índice alternativo precisa ser populado com dados existentes QUANDO IDCAMS BLDINDEX é executado ENTÃO: (1) cluster principal é lido sequencialmente, (2) campo de chave alternativa (26 bytes posição 304) é extraído de cada registro, (3) entradas de índice são criadas mapeando timestamp para registro, (4) entradas são ordenadas por timestamp, (5) múltiplas transações com mesmo timestamp são mantidas, (6) operação falha se cluster está vazio ou corrompido

20. DADO que arquivo de texto de extrato de conta precisa ser convertido para PDF QUANDO job de conversão TXT2PDF é executado ENTÃO: (1) dataset de entrada AWS.M2.CARDDEMO.STATEMNT.PS é lido com DISP=SHR, (2) modo BROWSE Y é ativado, (3) programa IKJEFT1B invoca script REXX %TXT2PDF, (4) arquivo PDF é gerado e armazenado em AWS.M2.CARDDEMO.STATEMNT.PS.PDF, (5) mensagens de diagnóstico são registradas em SYSPRINT

21. DADO que pausa temporária é necessária entre etapas de processamento QUANDO job WAITSTEP executa programa COBSWAIT ENTÃO: (1) tempo de espera é especificado em centissegundos via PARM, (2) conversão segue fórmula: Tempo em Segundos = Centissegundos ÷ 100, (3) exemplo: 00003600 centissegundos = 36 segundos, (4) job aguarda período especificado antes de completar, (5) notificação é enviada ao usuário após conclusão

22. DADO que múltiplos jobs JCL precisam ser executados em sequência QUANDO script de orquestração via FTP envia jobs ENTÃO: (1) comando 'quote site filetype=JES' configura tipo de arquivo para JES, (2) cada job é enviado via tnftp na porta 2121, (3) delays entre jobs (5 ou 10 segundos) permitem processamento completo, (4) sequência é respeitada: CLOSEFIL → ACCTFILE → TCATBALF → TRANBKP → POSTTRAN → TRANIDX → OPENFIL, (5) sessão FTP é encerrada com comando 'bye'

23. DADO que transações com valores inválidos (negativos ou zero) são detectadas QUANDO validação de transação é executada ENTÃO transações são rejeitadas com código de erro específico e direcionadas para arquivo DALYREJS

24. DADO que cartão não é encontrado em CARDXREF.VSAM.KSDS QUANDO validação de referência cruzada é executada ENTÃO transação é rejeitada com código de erro específico

25. DADO que conta associada não existe em ACCTDATA.VSAM.KSDS QUANDO validação de existência de conta é executada ENTÃO transação é rejeitada com código de erro específico

26. DADO que conta está inativa QUANDO validação de status de conta é executada ENTÃO transação é rejeitada com código de erro específico

27. DADO que saldo disponível é insuficiente para a transação QUANDO validação de limite de crédito é executada ENTÃO transação é rejeitada e saldo disponível não é alterado

28. DADO que cartão está bloqueado QUANDO validação de status de cartão é executada ENTÃO transação é rejeitada com código de erro específico

29. DADO que falha de I/O ocorre durante atualização de arquivo VSAM QUANDO tratamento de erro é acionado ENTÃO operador é notificado, mecanismo de recuperação reprocessa transações não confirmadas, e sistema tenta recuperação pós-falha

30. DADO que espaço em disco é insuficiente QUANDO alocação de espaço é necessária ENTÃO job falha com mensagem de erro apropriada e notificação é enviada ao operador

31. DADO que arquivo de entrada não existe QUANDO job tenta ler arquivo ENTÃO job falha com código de erro apropriado e mensagem de diagnóstico é registrada em SYSPRINT
 
 


## Cenários de Teste

1. Verificar que validação de conectividade FTP falha quando túnel não está ativo na porta 2121 e script encerra com mensagem 'FTP Tunnel to Ensono not running.'

2. Confirmar que transação com número de cartão não encontrado em CARDXREF é rejeitada e direcionada para DALYREJS com código de erro específico

3. Validar que transação com valor negativo é rejeitada durante validação de formato de registro

4. Verificar que transação com valor zero é rejeitada durante validação de formato de registro

5. Confirmar que transação com conta inativa em ACCTDATA é rejeitada com código de erro apropriado

6. Validar que duplicata de transação dentro de janela de 5 minutos (mesmo cartão, valor e timestamp) é detectada e rejeitada

7. Verificar que cada transação válida recebe identificador único sequencial e status 'PROCESSADA'

8. Confirmar que timestamp de processamento é registrado para cada transação processada

9. Validar que integridade referencial entre TRANFILE, TCATBALF, ACCTFILE e CARDXREF é verificada antes de cada atualização

10. Verificar que lock pessimista evita atualizações concorrentes conflitantes em múltiplos arquivos VSAM

11. Confirmar que todas as operações de atualização são registradas em log com timestamp e identificação do job

12. Validar que checksum detecta corrupção de dados em arquivos VSAM

13. Verificar que transação é processada atomicamente - ou todas as atualizações são confirmadas ou nenhuma é

14. Confirmar que em caso de falha parcial, rollback completo é executado

15. Validar que deadlock entre atualizações é detectado e retry automático é executado até 3 tentativas

16. Verificar que GDG AWS.M2.CARDDEMO.TRANREPT é criado com limite de 10 gerações

17. Confirmar que nova execução de job cria automaticamente nova geração (+1) do GDG

18. Validar que quando limite de 10 gerações é atingido, geração mais antiga é automaticamente deletada

19. Verificar que se GDG já existe, job falha com erro apropriado prevenindo sobrescrita acidental

20. Confirmar que backup de transações é criado com timestamp e todos os registros são copiados

21. Validar que arquivo CLOSEFIL.jcl fecha todos os arquivos VSAM em CICS antes de processamento

22. Verificar que sistema aguarda 5 segundos após CLOSEFIL para permitir processamento completo

23. Confirmar que arquivo mestre de contas é atualizado com informações críticas (saldo, limite, status)

24. Validar que arquivo mestre de transações é sincronizado e pronto para processamento

25. Verificar que sistema aguarda 10 segundos após POSTTRAN para permitir processamento completo

26. Confirmar que validação de saldo disponível suficiente é executada antes de processar transação

27. Validar que validação de limite de crédito não excedido é executada

28. Verificar que validação de status de cartão (ativo/bloqueado) é executada

29. Confirmar que validação de status de conta (ativa/fechada) é executada

30. Validar que validação de data e hora da transação é executada

31. Verificar que saldo disponível é deduzido corretamente (exemplo: compra R$ 500 reduz saldo em R$ 500)

32. Confirmar que saldo devedor é aumentado corretamente (exemplo: compra R$ 500 aumenta devedor em R$ 500)

33. Validar que juros são calculados conforme categoria de transação e tipo de cliente

34. Verificar que registros de auditoria são criados para todas as transações

35. Confirmar que dois fluxos de transações (clientes e sistema) são mesclados corretamente

36. Validar que ordem cronológica é mantida após consolidação de transações

37. Verificar que duplicatas são eliminadas durante consolidação

38. Confirmar que saldo final consolidado = saldo inicial + todas as transações (exemplo: R$ 10.000 + R$ 2.000 compras - R$ 100 juros = R$ 8.100)

39. Validar que sistema aguarda 5 segundos após COMBTRAN para permitir processamento completo

40. Verificar que índices alternativos são criados/atualizados após POSTTRAN

41. Confirmar que acesso rápido por diferentes chaves (cliente, data, tipo) é habilitado

42. Validar que performance de consultas é otimizada após criação de índices

43. Verificar que sistema aguarda 5 segundos após TRANIDX para permitir criação de índice

44. Confirmar que OPENFIL.jcl reabre todos os arquivos VSAM em CICS

45. Validar que dados atualizados ficam disponíveis para sistema OLTP após reabertura

46. Verificar que usuários finais podem acessar transações processadas e saldos atualizados

47. Confirmar que transações com data 2022-06-02 são filtradas corretamente

48. Validar que transações são ordenadas ascendentemente por TRAN-CARD-NUM (16 bytes, posição 263)

49. Verificar que estrutura de dados é preservada após filtragem e ordenação

50. Confirmar que dataset vazio é criado se nenhuma transação corresponder à data especificada

51. Validar que transações dentro de intervalo 2022-01-01 a 2022-07-06 são incluídas

52. Verificar que transações fora do intervalo são excluídas

53. Confirmar que duplicatas de cartão são mantidas em ordem sequencial

54. Validar que arquivo VSAM é fechado em CICS antes de recriação

55. Verificar que arquivo VSAM existente é deletado com tolerância a falhas (MAXCC LE 08)

56. Confirmar que novo cluster KSDS é criado com especificações corretas (1 cilindro primário + 5 secundários, 350 bytes, chave 16 bytes posição 0)

57. Validar que dados são carregados de arquivo plano PS via REPRO

58. Verificar que índice alternativo é criado com especificações corretas (26 bytes posição 304, NONUNIQUEKEY, UPGRADE ativo)

59. Confirmar que PATH é definido para acesso via índice alternativo

60. Validar que BLDINDEX popula índice com todas as transações existentes

61. Verificar que arquivos são reabertos em CICS após recriação

62. Confirmar que índice alternativo em timestamp é criado com NONUNIQUEKEY permitindo múltiplas transações com mesmo timestamp

63. Validar que UPGRADE ativo sincroniza índice automaticamente com alterações no cluster principal

64. Verificar que alocação de 5 cilindros primários + 1 secundário é suficiente para índice

65. Confirmar que componentes DATA e INDEX são criados para índice alternativo

66. Validar que PATH permite acesso transparente a transações ordenadas por timestamp

67. Verificar que aplicações CICS podem navegar via índice como arquivo independente

68. Confirmar que cluster principal é lido sequencialmente durante BLDINDEX

69. Validar que campo de chave alternativa (26 bytes posição 304) é extraído corretamente

70. Verificar que entradas de índice são criadas mapeando timestamp para registro

71. Confirmar que entradas são ordenadas por timestamp após BLDINDEX

72. Validar que múltiplas transações com mesmo timestamp são mantidas no índice

73. Verificar que BLDINDEX falha se cluster está vazio ou corrompido

74. Confirmar que dataset de entrada AWS.M2.CARDDEMO.STATEMNT.PS é lido com DISP=SHR

75. Validar que modo BROWSE Y é ativado para visualização antes de conversão

76. Verificar que programa IKJEFT1B invoca script REXX %TXT2PDF corretamente

77. Confirmar que arquivo PDF é gerado e armazenado em AWS.M2.CARDDEMO.STATEMNT.PS.PDF

78. Validar que mensagens de diagnóstico são registradas em SYSPRINT

79. Verificar que tempo de espera é especificado em centissegundos via PARM

80. Confirmar que conversão de centissegundos para segundos segue fórmula correta (Tempo = Centissegundos ÷ 100)

81. Validar que exemplo 00003600 centissegundos resulta em 36 segundos de espera

82. Verificar que job aguarda período especificado antes de completar

83. Confirmar que notificação é enviada ao usuário após conclusão de WAITSTEP

84. Validar que comando 'quote site filetype=JES' configura tipo de arquivo para JES

85. Verificar que cada job é enviado via tnftp na porta 2121

86. Confirmar que delays entre jobs (5 ou 10 segundos) permitem processamento completo

87. Validar que sequência de jobs é respeitada: CLOSEFIL → ACCTFILE → TCATBALF → TRANBKP → POSTTRAN → TRANIDX → OPENFIL

88. Verificar que sessão FTP é encerrada com comando 'bye' após todos os jobs

89. Confirmar que script de orquestração valida conectividade FTP antes de enviar jobs

90. Validar que se túnel FTP não está ativo, script encerra com mensagem de erro clara

91. Verificar que se arquivo JCL não existe, job falha com código de erro apropriado

92. Confirmar que se mainframe não processa job dentro do prazo, sistema trata timeout apropriadamente

93. Validar que se espaço em disco é insuficiente, job falha com mensagem de erro apropriada

94. Verificar que se arquivo de entrada está corrompido, validação detecta e rejeita

95. Confirmar que se múltiplos jobs falham, operador é notificado com detalhes de cada falha

96. Validar que se transação é rejeitada, código de erro específico é registrado em DALYREJS

97. Verificar que se backup falha, sistema notifica operador e não prossegue com processamento

98. Confirmar que se índice alternativo não pode ser criado, sistema falha com mensagem apropriada

99. Validar que se PATH não pode ser definido, sistema falha com mensagem apropriada

100. Verificar que se BLDINDEX não pode ser executado, sistema falha com mensagem apropriada

101. Confirmar que se OPENFIL falha, arquivos permanecem fechados e sistema não está disponível para OLTP

102. Validar que se conversão PDF falha, mensagem de erro é registrada em SYSPRINT

103. Verificar que se WAITSTEP falha, sistema notifica operador e não prossegue com próxima etapa

104. Confirmar que se orquestração de jobs falha, sistema registra ponto de falha e permite retry manual

105. Validar que processamento completo de transações diárias é executado sem intervenção manual

106. Verificar que todos os dados de transações são consistentes entre arquivos VSAM após processamento

107. Confirmar que auditoria completa de todas as operações é mantida para conformidade regulatória

108. Validar que sistema está pronto para aceitar novas transações online após conclusão de processamento em lote
 
 


## Diagrama
```mermaid
flowchart TD
    A["Operador de Sistemas"] -->|Inicia Orquestração| B["Script de Orquestração"]
    
    B -->|Valida Conectividade| C["Túnel FTP Ensono<br/>Porta 2121"]
    C -->|Conexão OK| D["Sequência de Jobs JCL"]
    C -->|Falha| Z["Encerra com Erro"]
    
    D -->|1. CLOSEFIL| E["Fecha Arquivos VSAM<br/>em CICS"]
    E -->|2. ACCTFILE| F["Carrega Dados de Contas<br/>Saldo, Limite, Status"]
    F -->|3. TCATBALF| G["Carrega Dados de Categorias<br/>e Taxas"]
    G -->|4. TRANBKP| H["Backup de Transações<br/>com Timestamp"]
    
    H -->|5. POSTTRAN| I["Processamento Central<br/>de Transações"]
    I -->|Lê DALYTRAN.PS| J["Validação de Transações"]
    
    J -->|Valida Formato| K["Verifica Referência Cruzada<br/>CARDXREF.VSAM.KSDS"]
    K -->|Valida Existência| L["Verifica Conta<br/>ACCTDATA.VSAM.KSDS"]
    L -->|Valida Campos| M["Verifica Campos Obrigatórios<br/>Cartão, Valor, Data"]
    
    M -->|Válido| N["Validações de Negócio"]
    M -->|Inválido| O["Rejeita para DALYREJS<br/>com Código de Erro"]
    
    N -->|Saldo Suficiente?| P["Verifica Limite de Crédito"]
    N -->|Cartão Ativo?| Q["Verifica Status do Cartão"]
    N -->|Conta Ativa?| R["Verifica Status da Conta"]
    
    P -->|OK| S["Atualiza Arquivos VSAM"]
    Q -->|OK| S
    R -->|OK| S
    P -->|Falha| O
    Q -->|Falha| O
    R -->|Falha| O
    
    S -->|Deduz Saldo| T["TRANFILE.VSAM.KSDS"]
    S -->|Aumenta Devedor| T
    S -->|Calcula Juros| T
    S -->|Gera ID Único| T
    S -->|Status PROCESSADA| T
    S -->|Timestamp| T
    
    T -->|Detecta Duplicatas| U["Janela de 5 Minutos"]
    U -->|Rejeita Duplicata| O
    U -->|Válido| V["Integridade Referencial"]
    
    V -->|Locks Pessimistas| W["Evita Conflitos Concorrentes"]
    W -->|Log com Timestamp| X["Registro de Auditoria"]
    X -->|Checksum| Y["Detecta Corrupção"]
    Y -->|Transação Atômica| AA["Confirma ou Rollback"]
    
    AA -->|Sucesso| AB["Registra em TCATBALF<br/>ACCTFILE"]
    AA -->|Falha| AC["Retry até 3 Tentativas"]
    AC -->|Sucesso| AB
    AC -->|Falha| AD["Notifica Operador"]
    
    AB -->|6. TRANIDX| AE["Cria/Atualiza Índices<br/>Alternativos"]
    AE -->|Índice por Cliente| AF["Acesso Rápido"]
    AE -->|Índice por Data| AF
    AE -->|Índice por Tipo| AF
    AE -->|Índice por Timestamp| AF
    
    AF -->|7. COMBTRAN| AG["Consolida Transações<br/>Cliente + Sistema"]
    AG -->|Mantém Ordem Cronológica| AH["Elimina Duplicatas"]
    AH -->|Valida Saldo Final| AI["Saldo Inicial + Transações"]
    
    AI -->|8. OPENFIL| AJ["Reabre Arquivos VSAM<br/>em CICS"]
    AJ -->|Disponibiliza Dados| AK["Sistema OLTP Online"]
    AK -->|Acesso Usuários| AL["Transações Processadas<br/>Saldos Atualizados"]
    
    AE -->|Gera Relatórios| AM["GDG TRANREPT<br/>10 Gerações"]
    AM -->|Conversão TXT2PDF| AN["Extratos de Conta"]
    
    O -->|Arquivo de Rejeições| AO["DALYREJS<br/>com Códigos de Erro"]
    
    AJ -->|Sucesso| AP["Ciclo Completo<br/>Finalizado"]
    AD -->|Falha| AQ["Ciclo Interrompido<br/>Aguardando Ação"]
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style C fill:#fff3e0
    style I fill:#f3e5f5
    style T fill:#e8f5e9
    style AK fill:#c8e6c9
    style AP fill:#a5d6a7
    style AQ fill:#ffcdd2
    style O fill:#ffcdd2
    style Z fill:#ffcdd2
```
 


## Subtarefas

### Carregamento e Validação de Arquivo de Transações Diárias

Este subtask é responsável por ler o arquivo de transações diárias (DALYTRAN.PS) e validar cada registro de transação antes do processamento. O componente CBTRN02C executa a leitura sequencial do arquivo de transações, validando a integridade dos dados e o formato de cada registro. As regras de negócio incluem: (1) Validação de formato de registro com tamanho fixo de 430 bytes; (2) Verificação de existência de referência cruzada de cartão no arquivo CARDXREF.VSAM.KSDS para cada transação; (3) Validação de existência da conta associada no arquivo ACCTDATA.VSAM.KSDS; (4) Verificação de campos obrigatórios como número do cartão, valor da transação e data. Registros que falham na validação são direcionados para o arquivo de rejeições (DALYREJS) com código de erro específico. O tratamento de erros inclui: rejeição de transações com cartão não encontrado, rejeição de transações com conta inativa, e rejeição de transações com valores inválidos (negativos ou zero). Dependências incluem acesso aos arquivos VSAM CARDXREF e ACCTDATA para validação cruzada.
 

#### Referências
<div class="badges">
  <a href="/BATCH/POSTTRAN" class="badge">POSTTRAN</a>
</div>
 

### Atualização do Arquivo Mestre de Transações VSAM

Este subtask atualiza o arquivo mestre de transações (TRANFILE.VSAM.KSDS) com os registros de transações validadas do arquivo diário. Para cada transação válida, o sistema executa: (1) Inserção de novo registro de transação com chave composta por número do cartão e timestamp da transação; (2) Atualização do status da transação para 'PROCESSADA'; (3) Registro do timestamp de processamento. As regras de negócio incluem: (1) Cada transação recebe um identificador único sequencial; (2) Transações são armazenadas em ordem cronológica; (3) Duplicatas são detectadas comparando número do cartão, valor e timestamp dentro de uma janela de 5 minutos e rejeitadas com código de erro específico. O tratamento de erros inclui: captura de exceções de I/O do VSAM, tratamento de espaço em disco insuficiente, e rollback de transações em caso de falha. Dependências incluem acesso exclusivo ao arquivo TRANFILE.VSAM.KSDS e sincronização com o subtask de atualização de saldos de categoria.
 

#### Referências
<div class="badges">
  <a href="/BATCH/POSTTRAN" class="badge">POSTTRAN</a>
</div>
 

### Sincronização e Consistência de Dados Entre Arquivos VSAM

Este subtask garante a consistência e sincronização de dados entre os múltiplos arquivos VSAM utilizados no processamento (TRANFILE, TCATBALF, ACCTFILE, CARDXREF). O sistema implementa: (1) Validação de integridade referencial entre arquivos antes de cada atualização; (2) Mecanismo de lock pessimista para evitar atualizações concorrentes conflitantes; (3) Logging de todas as operações de atualização para auditoria e recuperação; (4) Verificação de checksum para detectar corrupção de dados. As regras de negócio incluem: (1) Transações devem ser processadas atomicamente - ou todas as atualizações são confirmadas ou nenhuma é; (2) Em caso de falha parcial, o sistema executa rollback completo; (3) Cada atualização é registrada em log com timestamp e identificação do job. O tratamento de erros inclui: detecção de deadlock entre atualizações de múltiplos arquivos com retry automático até 3 tentativas, tratamento de falha de I/O com notificação ao operador, e mecanismo de recuperação pós-falha que reprocessa transações não confirmadas. Dependências incluem acesso coordenado aos arquivos TRANFILE.VSAM.KSDS, TCATBALF.VSAM.KSDS, ACCTFILE.VSAM.KSDS e CARDXREF.VSAM.KSDS.
 

#### Referências
<div class="badges">
  <a href="/BATCH/POSTTRAN" class="badge">POSTTRAN</a>
</div>
 

### Definição e Inicialização de Arquivo GDG para Relatórios de Transações

Esta subtarefa é responsável pela criação e configuração de um Generation Data Group (GDG) no mainframe para armazenar relatórios de transações de cartão de crédito. O componente REPTFILE executa um job JCL (Job Control Language) que utiliza o utilitário IDCAMS (IBM Data Class Management Services) para definir uma estrutura de dados generacional.

Regras de Negócio Implementadas:
- Nome do GDG: AWS.M2.CARDDEMO.TRANREPT - identifica o dataset como pertencente ao projeto de migração AWS (M2) do sistema CardDemo, especificamente para relatórios de transações (TRANREPT)
- Limite de Gerações: 10 - o sistema mantém um histórico de até 10 gerações anteriores de relatórios, permitindo rastreabilidade e auditoria de processamentos históricos
- Cada nova execução do job cria automaticamente uma nova geração (+1) do dataset, enquanto gerações antigas são mantidas até atingir o limite de 10

Funcionalidade Detalhada:
- O job utiliza a classe A (prioridade alta) para garantir execução prioritária
- MSGCLASS=0 configura a saída de mensagens para o spool do sistema
- NOTIFY=&SYSUID envia notificação ao usuário que submeteu o job após sua conclusão
- O comando DEFINE GENERATIONDATAGROUP cria a estrutura GDG com limite de 10 gerações

Tratamento de Casos Extremos:
- Se um GDG com o mesmo nome já existe, o job falha com erro apropriado, prevenindo sobrescrita acidental
- Quando o limite de 10 gerações é atingido, a geração mais antiga é automaticamente deletada pelo sistema operacional
- O sistema mantém rastreabilidade completa através do versionamento de gerações (G0001V00, G0002V00, etc.)

Validação e Restrições:
- O nome do dataset deve seguir convenções de nomenclatura do mainframe (máximo 44 caracteres)
- O limite de 10 gerações é configurável e representa um balanço entre retenção histórica e uso de espaço em disco
- Apenas usuários com permissões adequadas podem executar este job

Mecanismos de Tratamento de Erros:
- SYSPRINT DD SYSOUT=* direciona toda saída de diagnóstico e mensagens de erro para impressão/spool
- Se o GDG já existe, IDCAMS retorna código de erro que pode ser capturado por scripts de automação
- Falhas na criação do GDG impedem a execução de jobs subsequentes que dependem deste dataset

Dependências:
- Depende do utilitário IDCAMS estar disponível no ambiente mainframe
- Requer espaço em disco suficiente no catálogo de datasets
- Integra-se com o sistema de processamento em lote para armazenar relatórios de transações gerados diariamente
- Suporta o processamento de relatórios de transações que alimentam análises de negócio e auditoria
 

#### Referências
<div class="badges">
  <a href="/BATCH/REPTFILE" class="badge">REPTFILE</a>
</div>
 

### Backup de Dados de Transações

Executa o job JCL 'TRANBKP.jcl' para criar um backup dos dados de transações antes do processamento. Este job copia o arquivo de transações atual para um arquivo de backup com timestamp, preservando o histórico de transações. O backup é crítico para recuperação de desastres e auditoria. O job valida que o backup foi criado com sucesso e que todos os registros foram copiados. Este job é executado duas vezes no ciclo: uma vez após a atualização de dados de referência (Job 6) e novamente após o processamento de transações (Job 14).
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Processamento de Transações Diárias

Executa o job JCL 'POSTTRAN.jcl' para processar todas as transações pendentes do dia. Este é o job central do ciclo de processamento em lote. O job lê todas as transações que foram capturadas durante o dia, valida cada uma contra as regras de negócio, atualiza os saldos de contas e cartões, e registra as transações no arquivo de histórico. Validações incluem: verificação de limite de crédito disponível, verificação de status de cartão (ativo/bloqueado), verificação de status de conta (ativa/fechada), validação de data e hora da transação. O job calcula o impacto de cada transação no saldo disponível. Exemplo: Uma compra de R$ 500,00 reduz o saldo disponível em R$ 500,00 e aumenta o saldo devedor em R$ 500,00. O script aguarda 10 segundos após o envio do job para permitir que o processamento seja concluído. Dependências: Depende de todas as atualizações de dados de referência (contas, cartões, clientes, tipos de transação) para garantir que todas as validações possam ser executadas.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Combinação de Transações do Sistema com Transações Diárias

Executa o job JCL 'COMBTRAN.jcl' para consolidar transações do sistema (como juros, taxas, ajustes) com as transações diárias capturadas. Este job mescla dois fluxos de transações: (1) transações de clientes capturadas durante o dia através de POSTTRAN.jcl, e (2) transações geradas pelo sistema como resultado de INTCALC.jcl (juros e taxas). O job garante que todas as transações estão em ordem cronológica e que não existem duplicatas. O job valida que o saldo final consolidado corresponde à soma de todas as transações. Exemplo: Se o saldo inicial era R$ 10.000,00, foram processadas compras de R$ 2.000,00 e juros de R$ 100,00, o saldo final deve ser R$ 8.100,00. O script aguarda 5 segundos após o envio do job. Dependências: Depende de INTCALC.jcl para garantir que todas as transações de sistema estão disponíveis.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 

### Validação de Conectividade do Túnel FTP

Verifica se o túnel FTP para o sistema mainframe Ensono está ativo e em execução na porta 2121 antes de iniciar o processamento em lote. O script utiliza o comando 'ps f | grep' para contar processos que contêm '2121:' na saída. Se o resultado da contagem for igual a 1 (apenas o próprio comando grep), significa que o túnel não está ativo e o script encerra com mensagem de erro 'FTP Tunnel to Ensono not running.' Esta validação é crítica pois garante que a comunicação com o mainframe está estabelecida antes de enviar qualquer job JCL. Sem esta validação, os jobs seriam enviados para um destino indisponível, causando falhas silenciosas no processamento. O script não tenta reconectar automaticamente, delegando essa responsabilidade ao operador do sistema.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_posting.sh" class="badge">run_posting.sh</a>
</div>
 

### Fechamento de Arquivos em CICS

Executa o job JCL 'CLOSEFIL.jcl' para fechar todos os arquivos abertos no sistema CICS (Customer Information Control System) antes de iniciar o processamento de transações. Este é o primeiro job na sequência de processamento e garante que nenhum arquivo está em estado de acesso exclusivo que pudesse bloquear as operações subsequentes. O fechamento de arquivos em CICS é essencial para evitar deadlocks e garantir consistência de dados durante o processamento em lote. Após o envio deste job, o script aguarda 5 segundos para permitir que o job seja processado pelo mainframe antes de prosseguir com o próximo job.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_posting.sh" class="badge">run_posting.sh</a>
</div>
 

### Atualização do Arquivo Mestre de Contas

Executa o job JCL 'ACCTFILE.jcl' para atualizar e sincronizar o arquivo mestre de contas de cartão de crédito. Este job é responsável por carregar dados atualizados de contas no sistema, incluindo informações como saldo disponível, limite de crédito, status da conta e outras informações críticas de conta. O arquivo mestre de contas é a fonte de verdade para todas as operações de transação e deve estar atualizado antes do processamento de transações. Este job é executado como o segundo na sequência, após o fechamento de arquivos, garantindo que não há conflitos de acesso.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_posting.sh" class="badge">run_posting.sh</a>
</div>
 

### Atualização do Arquivo Mestre de Transações

Executa o job JCL 'TRANBKP.jcl' para atualizar e sincronizar o arquivo mestre de transações (Transaction Master Backup). Este job realiza backup e atualização do arquivo que contém o histórico completo de todas as transações processadas. O arquivo mestre de transações é crítico para auditoria, reconciliação e investigação de fraudes. Este job garante que o arquivo de transações está sincronizado e pronto para o processamento de novas transações. Após o envio deste job, o script aguarda 10 segundos (intervalo maior que os anteriores) para permitir que o job seja completamente processado, pois este job tipicamente envolve operações de I/O intensivas.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_posting.sh" class="badge">run_posting.sh</a>
</div>
 

### Processamento Principal de Transações

Executa o job JCL 'POSTTRAN.jcl', que é o job central de processamento de transações. Este job é responsável por processar todas as transações pendentes, incluindo: validação de autorização, atualização de saldos de conta, cálculo de juros e taxas, atualização de limites de crédito, e geração de registros de auditoria. O job POSTTRAN implementa as seguintes regras de negócio: (1) Validação de saldo disponível - verifica se o saldo disponível da conta é suficiente para a transação; (2) Validação de limite de crédito - garante que a transação não excede o limite de crédito estabelecido; (3) Atualização de saldo - deduz o valor da transação do saldo disponível; (4) Cálculo de juros - aplica taxa de juros conforme a categoria de transação e tipo de cliente; (5) Registro de auditoria - cria registro de todas as transações para fins de conformidade. Este é o job mais crítico da sequência e requer que todos os arquivos anteriores estejam atualizados e consistentes. Após o envio deste job, o script aguarda 10 segundos para permitir seu processamento completo.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_posting.sh" class="badge">run_posting.sh</a>
</div>
 

### Criação de Índice Alternativo no Arquivo de Transações

Executa o job JCL 'TRANIDX.jcl' para criar ou atualizar índices alternativos no arquivo de transações. Os índices alternativos permitem acesso rápido aos registros de transação por diferentes chaves (por exemplo, por número de cliente, por data de transação, por tipo de transação). Este job utiliza o VSAM (Virtual Storage Access Method) para criar índices que melhoram a performance de consultas e relatórios. A criação de índices é essencial para manter a performance do sistema conforme o volume de transações cresce. Este job é executado após o processamento principal de transações para garantir que todos os novos registros de transação estejam indexados. Após o envio deste job, o script aguarda 5 segundos para permitir que o índice seja criado.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_posting.sh" class="badge">run_posting.sh</a>
</div>
 

### Abertura de Arquivos em CICS

Executa o job JCL 'OPENFIL.jcl' para reabrir todos os arquivos no sistema CICS após a conclusão do processamento em lote. Este é o último job na sequência e marca o fim do ciclo de processamento em lote. A reabertura de arquivos em CICS torna os dados atualizados disponíveis para o sistema de processamento online (OLTP), permitindo que os usuários finais acessem as transações processadas e os saldos atualizados. Este job garante que o sistema está pronto para aceitar novas transações online após o processamento em lote. A sequência de fechamento e reabertura de arquivos é uma prática padrão em sistemas mainframe para garantir consistência de dados entre processamento em lote e online.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_posting.sh" class="badge">run_posting.sh</a>
</div>
 

### Orquestração Sequencial de Jobs JCL

Coordena a execução sequencial de sete jobs JCL através do protocolo FTP, garantindo que cada job é completado antes do próximo ser iniciado. O script utiliza o comando 'tnftp' (Trivial Network File Transfer Protocol) para conectar ao servidor FTP na porta 2121 e enviar comandos de upload de arquivos JCL. A sequência é crítica pois cada job depende do estado deixado pelo job anterior: (1) CLOSEFIL deve ser executado primeiro para evitar conflitos de acesso; (2) ACCTFILE, TCATBALF e TRANBKP devem ser executados antes de POSTTRAN para garantir dados consistentes; (3) TRANIDX deve ser executado após POSTTRAN para indexar novos registros; (4) OPENFIL deve ser executado por último para reabrir os arquivos. O script implementa delays entre jobs (5 ou 10 segundos) para permitir que o mainframe processe cada job completamente antes de enviar o próximo. O comando 'quote site filetype=JES' configura o tipo de arquivo para JES (Job Entry Subsystem), indicando que os arquivos sendo enviados são jobs a serem executados, não dados simples. O script encerra a sessão FTP com o comando 'bye' após todos os jobs serem enviados. Dependências: O script depende da disponibilidade do túnel FTP, da existência dos arquivos JCL no diretório 'jcl/', e da capacidade do mainframe processar os jobs dentro dos prazos especificados.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_posting.sh" class="badge">run_posting.sh</a>
</div>
 

### Ordenação e Filtragem de Transações por Data

Este subtask implementa a ordenação e filtragem de registros de transações de cartão de crédito armazenados em dataset de backup, selecionando apenas as transações processadas em uma data específica e organizando-as por número de cartão em ordem crescente.

Regras de Negócio Implementadas:
- Filtragem por data de processamento: apenas transações com data de processamento igual a '2022-06-02' são incluídas no resultado
- Ordenação ascendente por número de cartão: os registros são classificados em ordem crescente pelo campo TRAN-CARD-NUM
- Preservação da estrutura de dados: o dataset de saída mantém a mesma estrutura (DCB) do dataset de entrada

Estrutura de Dados e Campos:
- TRAN-CARD-NUM: campo localizado na posição 263 com comprimento de 16 bytes, formato ZD (zoned decimal), contém o número do cartão de crédito
- TRAN-PROC-DT: campo localizado na posição 305 com comprimento de 10 bytes, formato CH (character), contém a data de processamento da transação
- PARM-DATE: parâmetro de filtro definido como '2022-06-02' (formato YYYY-MM-DD)

Exemplo de Processamento:
Se o dataset de entrada contiver:
  Registro 1: TRAN-CARD-NUM=5432109876543210, TRAN-PROC-DT=2022-06-02
  Registro 2: TRAN-CARD-NUM=1234567890123456, TRAN-PROC-DT=2022-06-01
  Registro 3: TRAN-CARD-NUM=9876543210987654, TRAN-PROC-DT=2022-06-02

Após filtragem (TRAN-PROC-DT = 2022-06-02) e ordenação (TRAN-CARD-NUM, A):
  Registro 1: TRAN-CARD-NUM=1234567890123456, TRAN-PROC-DT=2022-06-02 (não incluído - data diferente)
  Registro 2: TRAN-CARD-NUM=5432109876543210, TRAN-PROC-DT=2022-06-02
  Registro 3: TRAN-CARD-NUM=9876543210987654, TRAN-PROC-DT=2022-06-02

Resultado Final (ordenado):
  Registro 1: TRAN-CARD-NUM=5432109876543210, TRAN-PROC-DT=2022-06-02
  Registro 2: TRAN-CARD-NUM=9876543210987654, TRAN-PROC-DT=2022-06-02

Tratamento de Casos Extremos:
- Nenhuma transação encontrada para a data especificada: o dataset de saída será criado vazio, sem gerar erro
- Múltiplas transações com o mesmo número de cartão: todas são mantidas e ordenadas pela sequência de processamento
- Data inválida ou formato incorreto: a condição de igualdade não encontrará correspondências, resultando em dataset vazio

Regras de Validação de Entrada:
- O dataset de entrada (AWS.M2.CARDDEMO.TRANSACT.BKUP(0)) deve existir e estar acessível com permissão de compartilhamento (DISP=SHR)
- O número de cartão deve estar em formato zoned decimal (ZD) com exatamente 16 bytes
- A data de processamento deve estar em formato character (CH) com exatamente 10 bytes
- A data de filtro (PARM-DATE) deve estar no formato YYYY-MM-DD para correspondência correta

Mecanismos de Tratamento de Erros:
- Se o dataset de entrada não existir, o job falhará com código de erro apropriado
- Se não houver espaço em disco suficiente para o dataset de saída, o job será interrompido
- Erros de I/O são registrados em SYSOUT para diagnóstico
- O parâmetro REGION=0M aloca memória dinamicamente para acomodar datasets de diferentes tamanhos

Dependências e Integrações:
- Depende do dataset de backup de transações: AWS.M2.CARDDEMO.TRANSACT.BKUP(0)
- Gera dataset de saída catalogado: AWS.M2.CARDDEMO.TRANSACT.DALY(+1) com versão incremental
- Utiliza o utilitário SORT do mainframe para operações de ordenação e filtragem
- Integra-se ao sistema de processamento em lote para execução agendada de relatórios diários
- O dataset de saída pode ser utilizado por outros jobs para processamento subsequente de transações do dia
 

#### Referências
<div class="badges">
  <a href="/BATCH/SORTTEST" class="badge">SORTTEST</a>
</div>
 

### Fechamento de Arquivos VSAM em Região CICS

Subtarefa responsável por fechar os arquivos VSAM (Virtual Storage Access Method) na região CICS antes do processamento de inicialização. Executa comandos CEMT (CICS Execution Management Tool) para encerrar o acesso aos arquivos de transações. Especificamente, fecha dois arquivos: AWS.M2.CARDDEMO.TRANSACT (arquivo mestre de transações) e AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX (índice alternativo baseado em timestamp de processamento). Esta operação garante que nenhum processo ativo esteja acessando os arquivos durante a recriação e recarregamento de dados. Regra de negócio: todos os arquivos devem estar fechados antes de qualquer operação de exclusão ou redefinição. Tratamento de erros: utiliza SDSF (System Display and Search Facility) para executar comandos remotos na região CICS, com notificação ao usuário do sistema. Dependências: requer acesso à região CICS ativa (CICSAWSA) e permissões de administração de recursos CICS.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
</div>
 

### Exclusão de Arquivo Mestre de Transações VSAM Existente

Subtarefa que remove o arquivo VSAM KSDS (Keyed Sequential Data Set) existente e seu índice alternativo antes de criar uma nova versão. Utiliza o programa IDCAMS (VSAM Utility) para executar operações de exclusão. Remove dois componentes: (1) AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS - cluster KSDS principal contendo registros de transações com chave primária de 16 bytes na posição 0; (2) AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX - índice alternativo não-único baseado em timestamp de processamento (26 bytes de comprimento, começando na posição 304). Regra de negócio: a exclusão é tolerante a falhas - se o arquivo não existir (MAXCC > 8), o código de retorno é resetado para 0 para permitir continuação do processamento. Validação: verifica se os arquivos existem antes de tentar exclusão. Tratamento de erros: ignora erros de não-existência de arquivo (MAXCC LE 08 THEN SET MAXCC = 0), permitindo execução idempotente. Dependências: requer acesso ao catálogo VSAM e permissões de exclusão de dataset.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
</div>
 

### Criação de Arquivo Mestre de Transações VSAM

Subtarefa que define e cria um novo arquivo VSAM KSDS para armazenar registros de transações. Utiliza IDCAMS para criar a estrutura de dados com as seguintes especificações: Nome: AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS; Alocação: 1 cilindro primário + 5 cilindros secundários no volume AWSHJ1; Estrutura de chave: 16 bytes começando na posição 0 (chave primária); Tamanho de registro: 350 bytes fixo (tanto mínimo quanto máximo); Opções de compartilhamento: SHAREOPTIONS(2 3) permitindo múltiplos leitores simultâneos e um escritor; Tipo: INDEXED (índice B-tree automático); Segurança: ERASE ativa para sobrescrever dados ao deletar. Componentes criados: (1) AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS.DATA - área de dados; (2) AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS.INDEX - área de índice. Regra de negócio: cada registro de transação ocupa exatamente 350 bytes, permitindo armazenamento de informações completas de transação incluindo identificador, valores monetários, timestamps e status. Validação: verifica disponibilidade de espaço em disco (1 cilindro = aproximadamente 15 MB em mainframe). Tratamento de erros: falha se volume AWSHJ1 não estiver disponível ou se não houver espaço suficiente. Dependências: requer acesso ao gerenciador de volumes DASD e permissões de criação de dataset.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
</div>
 

### Carregamento de Dados de Transações de Arquivo Plano para VSAM

Subtarefa que copia registros de transações de um arquivo sequencial plano (PS - Physical Sequential) para o arquivo VSAM KSDS recém-criado. Utiliza IDCAMS REPRO (Reproduce) para transferência de dados. Arquivo de origem: AWS.M2.CARDDEMO.DALYTRAN.PS.INIT (arquivo sequencial contendo transações diárias iniciais); Arquivo de destino: AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS (arquivo VSAM indexado). Regra de negócio: todos os registros do arquivo plano devem ser copiados mantendo a ordem e integridade dos dados. O REPRO automaticamente extrai a chave primária (16 bytes na posição 0) de cada registro para construir o índice VSAM. Validação: verifica se arquivo de origem existe e contém dados válidos; verifica se arquivo VSAM de destino foi criado com sucesso. Tratamento de erros: falha se arquivo de origem não existir, se registros tiverem tamanho diferente de 350 bytes, ou se houver duplicação de chaves primárias. Processamento: copia todos os registros em uma única operação em lote, otimizando performance. Dependências: requer arquivo de inicialização AWS.M2.CARDDEMO.DALYTRAN.PS.INIT pré-existente com dados de transações válidos.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
</div>
 

### Criação de Índice Alternativo em Timestamp de Processamento

Subtarefa que define um índice alternativo (AIX - Alternate Index) não-único sobre o arquivo VSAM principal para permitir acesso rápido às transações por timestamp de processamento. Especificações: Nome: AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX; Relacionado ao cluster: AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS; Chave alternativa: 26 bytes começando na posição 304 (campo de timestamp de processamento); Tipo de chave: NONUNIQUEKEY (múltiplas transações podem ter o mesmo timestamp); Atualização automática: UPGRADE ativa para manter índice sincronizado com alterações no cluster principal; Tamanho de registro: 350 bytes (mesmo do cluster principal); Alocação: 5 cilindros primários + 1 cilindro secundário no volume AWSHJ1; Componentes: (1) AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.DATA - dados do índice; (2) AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.INDEX - índice do índice. Regra de negócio: permite consultas eficientes de transações processadas em período específico sem varredura sequencial completa. Validação: verifica se posição 304 contém dados de timestamp válido (formato esperado: YYYYMMDDHHMMSS ou similar). Tratamento de erros: falha se campo de timestamp estiver corrompido ou ausente em registros. Dependências: requer cluster principal já criado e populado; requer espaço em disco adicional para estrutura de índice.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
</div>
 

### Definição de Caminho para Acesso via Índice Alternativo

Subtarefa que cria um PATH (caminho de acesso) VSAM que relaciona o índice alternativo ao cluster principal, permitindo que aplicações acessem dados de transações através do índice alternativo como se fosse um arquivo independente. Nome do PATH: AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.PATH; Entrada do PATH: AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX (índice alternativo). Regra de negócio: o PATH atua como um alias ou view que mapeia o índice alternativo, permitindo que programas CICS e batch acessem transações ordenadas por timestamp de processamento. Quando um programa abre o PATH, o VSAM automaticamente navega através do índice alternativo e retorna registros do cluster principal. Validação: verifica se índice alternativo foi criado com sucesso antes de criar o PATH. Tratamento de erros: falha se índice alternativo não existir ou estiver corrompido. Dependências: requer índice alternativo (AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX) já definido; requer cluster principal (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS) existente.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
</div>
 

### Construção de Índice Alternativo a partir de Dados Existentes

Subtarefa que popula o índice alternativo com entradas baseadas em todos os registros existentes no cluster principal. Utiliza IDCAMS BLDINDEX para varrer o cluster principal e construir o índice alternativo. Arquivo de entrada: AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS (cluster principal com todos os registros de transações); Arquivo de saída: AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX (índice alternativo a ser populado). Processo: (1) BLDINDEX lê sequencialmente todos os registros do cluster principal; (2) extrai o campo de chave alternativa (26 bytes na posição 304) de cada registro; (3) cria entradas de índice mapeando cada valor de timestamp para o registro correspondente no cluster principal; (4) ordena as entradas por timestamp para otimizar acesso sequencial. Regra de negócio: o índice alternativo deve conter uma entrada para cada registro no cluster principal, mesmo que múltiplos registros compartilhem o mesmo timestamp. Validação: verifica se cluster principal contém dados válidos; verifica se campo de timestamp (posição 304, 26 bytes) está presente em todos os registros. Tratamento de erros: falha se cluster principal estiver vazio ou corrompido; falha se campo de timestamp tiver formato inválido. Performance: operação em lote otimizada que processa todos os registros em uma única passagem. Dependências: requer cluster principal (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS) populado com dados; requer índice alternativo (AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX) já definido.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
</div>
 

### Reabertura de Arquivos VSAM em Região CICS

Subtarefa que reabre os arquivos VSAM na região CICS após conclusão bem-sucedida de todas as operações de inicialização. Executa comandos CEMT para abrir acesso aos arquivos de transações. Arquivos reabertos: (1) AWS.M2.CARDDEMO.TRANSACT - arquivo mestre de transações; (2) AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX - índice alternativo de timestamp. Regra de negócio: os arquivos devem ser reabertos para que aplicações CICS possam acessar dados de transações. A reabertura só ocorre após todas as operações anteriores completarem com sucesso. Validação: verifica se região CICS (CICSAWSA) está ativa e responsiva. Tratamento de erros: utiliza SDSF para executar comandos remotos com tratamento de falhas de comunicação; notifica usuário do sistema se reabertura falhar. Sequência: esta é a última operação do job, garantindo que dados estejam completamente preparados antes de disponibilizar para aplicações. Dependências: requer região CICS ativa (CICSAWSA); requer conclusão bem-sucedida de todas as etapas anteriores; requer permissões de administração CICS.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANFILE" class="badge">TRANFILE</a>
</div>
 

### Criação de Índice Alternativo em Timestamp de Processamento

Esta subtarefa implementa a criação de um Índice Alternativo (AIX - Alternate Index) no arquivo VSAM de Transações Mestras, utilizando o timestamp de processamento como chave de indexação. O índice é definido com as seguintes características:

**Regras de Negócio Implementadas:**
- O índice alternativo é criado sobre o cluster KSDS (Keyed Sequential Data Set) base denominado 'AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS'
- A chave de indexação começa na posição 26 do registro e tem comprimento de 304 bytes, representando o timestamp de processamento da transação
- O índice utiliza NONUNIQUEKEY, permitindo múltiplas transações com o mesmo timestamp de processamento
- A flag UPGRADE está ativada, garantindo que o índice alternativo seja automaticamente atualizado quando o cluster base é modificado

**Especificações Técnicas:**
- Tamanho de registro: 350 bytes (fixo)
- Alocação de espaço: 5 cilindros primários com 1 cilindro secundário
- Volume de armazenamento: AWSHJ1
- Componentes criados: Dados (AIX.DATA) e Índice (AIX.INDEX)

**Tratamento de Casos Extremos:**
- O sistema suporta múltiplas transações processadas no mesmo timestamp, pois a chave não é única
- A alocação secundária de 1 cilindro permite crescimento dinâmico do índice conforme novas transações são adicionadas
- O tamanho fixo de 350 bytes garante consistência no acesso aos registros

**Validação e Restrições:**
- O índice alternativo deve estar relacionado ao cluster base através de um PATH (caminho)
- A posição 26 e comprimento 304 bytes devem corresponder exatamente ao campo de timestamp no registro de transação
- O volume AWSHJ1 deve estar disponível e com espaço suficiente

**Mecanismos de Tratamento de Erros:**
- O IDCAMS (Integrated Data Cluster Access Method Services) valida a estrutura do índice durante a criação
- Se a definição do índice falhar, a saída de diagnóstico é direcionada para SYSPRINT
- A construção do índice (BLDINDEX) verifica a integridade dos dados do cluster base antes de indexar

**Dependências:**
- Depende da existência prévia do cluster KSDS base 'AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS'
- Requer a definição do PATH para relacionar o índice alternativo ao cluster base
- Integra-se com o sistema de armazenamento VSAM do mainframe
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANIDX" class="badge">TRANIDX</a>
</div>
 

### Definição de Caminho (PATH) para Índice Alternativo

Esta subtarefa estabelece um caminho (PATH) que relaciona o Índice Alternativo ao cluster base de Transações, permitindo que aplicações acessem os dados através do índice alternativo de forma transparente.

**Regras de Negócio Implementadas:**
- O PATH é nomeado 'AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.PATH' e funciona como um alias lógico
- O PATH aponta para o índice alternativo 'AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX'
- Uma vez definido, o PATH permite que programas COBOL e outras aplicações acessem registros de transações ordenados por timestamp de processamento

**Funcionalidade:**
- Fornece uma interface de acesso alternativa ao cluster base sem duplicar dados
- Permite que relatórios e consultas recuperem transações em ordem cronológica de processamento
- Facilita operações de busca e varredura sequencial por período de processamento

**Validação e Restrições:**
- O PATH deve ser definido após a criação do índice alternativo
- O nome do PATHENTRY deve corresponder exatamente ao nome do índice alternativo criado
- Apenas um PATH pode apontar para um índice alternativo específico

**Mecanismos de Tratamento de Erros:**
- O IDCAMS valida que o índice alternativo existe antes de criar o PATH
- Se o índice não existir, a definição do PATH falha com mensagem de erro
- A saída de diagnóstico é registrada em SYSPRINT

**Dependências:**
- Depende da conclusão bem-sucedida da criação do Índice Alternativo (STEP20)
- Requer que o cluster base KSDS esteja disponível e acessível
- Deve ser executado antes da construção do índice (BLDINDEX)
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANIDX" class="badge">TRANIDX</a>
</div>
 

### Construção e População do Índice Alternativo

Esta subtarefa executa a construção (BLDINDEX) do Índice Alternativo, lendo todos os registros do cluster base de Transações e populando o índice com as chaves de timestamp de processamento.

**Regras de Negócio Implementadas:**
- O BLDINDEX lê sequencialmente todos os registros do dataset de entrada 'AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS'
- Para cada registro, extrai o campo de timestamp de processamento (posição 26, comprimento 304 bytes)
- Insere uma entrada no índice alternativo 'AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX' com a chave extraída
- Permite múltiplas transações com o mesmo timestamp (NONUNIQUEKEY)

**Processo de Construção:**
- Leitura sequencial do cluster base: O BLDINDEX percorre todos os registros existentes
- Extração de chave: Para cada registro, a chave de timestamp é extraída da posição especificada
- Inserção no índice: A chave e referência ao registro são adicionadas ao índice alternativo
- Validação de integridade: O sistema verifica se os dados do cluster base estão íntegros

**Exemplo de Operação:**
- Se o cluster base contém 10.000 registros de transações com timestamps variados
- O BLDINDEX cria 10.000 entradas no índice alternativo
- Transações processadas em 2022-07-19 10:30:00 podem ter múltiplas entradas no índice
- O índice permite recuperar todas as transações de um período específico em ordem

**Tratamento de Casos Extremos:**
- Se o cluster base está vazio, o BLDINDEX cria um índice vazio mas válido
- Se há registros com timestamps duplicados, todos são indexados (NONUNIQUEKEY)
- Se o espaço alocado (5 cilindros) é insuficiente, a alocação secundária (1 cilindro) é utilizada
- Se a construção é interrompida, o índice fica em estado inconsistente e deve ser reconstruído

**Validação e Restrições:**
- O dataset de entrada deve ser um cluster KSDS válido
- O dataset de saída deve ter sido previamente definido com DEFINE ALTERNATEINDEX
- O PATH deve estar definido antes da construção
- O tamanho de registro (350 bytes) deve ser consistente

**Mecanismos de Tratamento de Erros:**
- O IDCAMS valida a estrutura do cluster base antes de iniciar
- Se há corrupção de dados, o BLDINDEX falha e relata o erro
- Se o espaço em disco é insuficiente, a operação falha com mensagem de espaço
- Todos os erros são registrados em SYSPRINT com código de retorno
- Se BLDINDEX falha, o índice alternativo permanece em estado anterior (vazio ou parcialmente construído)

**Dependências:**
- Depende da conclusão bem-sucedida do STEP20 (criação do índice alternativo)
- Depende da conclusão bem-sucedida do STEP25 (definição do PATH)
- Requer que o cluster base 'AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS' contenha dados válidos
- Integra-se com o sistema de armazenamento VSAM para acesso aos dados
- Após conclusão, o índice fica disponível para consultas e relatórios de transações
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANIDX" class="badge">TRANIDX</a>
</div>
 

### Filtragem e Ordenação de Transações por Período e Número de Cartão

Este subtask utiliza o programa SORT para filtrar e ordenar transações dentro de um período específico. As regras de negócio implementadas incluem: (1) Filtragem por intervalo de datas - apenas transações com data de processamento (TRAN-PROC-DT) maior ou igual a 2022-01-01 E menor ou igual a 2022-07-06 são incluídas; (2) Ordenação ascendente pelo número do cartão (TRAN-CARD-NUM), que é um campo numérico zoneado (ZD) com 16 dígitos localizado na posição 263 do registro; (3) A data de processamento é um campo de caracteres (CH) com 10 caracteres na posição 305. O arquivo de entrada é AWS.M2.CARDDEMO.TRANSACT.BKUP(+1) e a saída é armazenada em AWS.M2.CARDDEMO.TRANSACT.DALY(+1) com as mesmas especificações de formato do arquivo de entrada. A condição INCLUDE implementa lógica AND, garantindo que ambas as condições de data sejam satisfeitas simultaneamente. Tratamento de edge cases: registros com datas fora do intervalo são automaticamente excluídos; registros com números de cartão duplicados são mantidos e ordenados sequencialmente. Dependências incluem o programa SORT do mainframe e acesso ao arquivo de backup de transações.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANREPT" class="badge">TRANREPT</a>
</div>
 

### Conversão de Arquivo de Texto para Formato PDF

Este subtask implementa a conversão de arquivos de texto em formato PDF, especificamente para transformar extratos de conta de cartão de crédito em documentos PDF distribuíveis. O componente utiliza o programa IKJEFT1B (TSO/E REXX Interpreter) para executar um script de conversão que processa o arquivo de entrada armazenado no dataset AWS.M2.CARDDEMO.STATEMNT.PS e gera um arquivo PDF de saída nomeado AWS.M2.CARDDEMO.STATEMNT.PS.PDF.

Regras de Negócio Implementadas:
- O arquivo de entrada deve estar disponível no dataset especificado (AWS.M2.CARDDEMO.STATEMNT.PS) com status DISP=SHR (compartilhado)
- O modo BROWSE é ativado (BROWSE Y) para permitir visualização do conteúdo antes da conversão
- A saída PDF é armazenada em um dataset nomeado com sufixo .PDF para fácil identificação
- O job é configurado com classe A e prioridade de processamento apropriada para relatórios em lote

Validação de Entrada:
- O dataset de entrada (INDD) deve existir e estar acessível com permissões de leitura compartilhada
- O arquivo de entrada deve conter dados de texto válidos (extratos de transações)
- O programa IKJEFT1B e os módulos de execução (AWS.M2.LBD.TXT2PDF.LOAD e AWS.M2.LBD.TXT2PDF.EXEC) devem estar disponíveis no STEPLIB

Tratamento de Erros:
- A condição COND=(0,NE) garante que o job continue mesmo se houver retorno de código diferente de zero em etapas anteriores
- Os datasets SYSPRINT e SYSTSPRT capturam mensagens de diagnóstico e erros durante a execução
- Se o dataset de entrada não existir, o job falhará com mensagem de erro apropriada
- Se os módulos de conversão não estiverem disponíveis, o job será abortado com erro de STEPLIB

Dependências:
- Depende da disponibilidade do programa IKJEFT1B (componente padrão do z/OS)
- Depende dos módulos de conversão TXT2PDF armazenados em AWS.M2.LBD.TXT2PDF.LOAD
- Depende dos scripts REXX de execução em AWS.M2.LBD.TXT2PDF.EXEC
- Depende da existência prévia do dataset de entrada com dados de extrato de conta
- Integra-se com o sistema de processamento em lote do mainframe para agendamento e execução

Fluxo de Processamento:
1. O job é submetido com parâmetros de classe A e notificação ao usuário
2. O programa IKJEFT1B é invocado com até 50 datasets dinâmicos disponíveis
3. O script REXX %TXT2PDF é executado com os parâmetros: BROWSE Y (modo visualização), IN DD:INDD (dataset de entrada), OUT (caminho do arquivo PDF de saída)
4. O arquivo de texto é processado e convertido para formato PDF
5. O arquivo PDF resultante é armazenado no dataset de saída especificado
6. Mensagens de execução são registradas em SYSPRINT e SYSTSPRT para auditoria
 

#### Referências
<div class="badges">
  <a href="/BATCH/TXT2PDF1" class="badge">TXT2PDF1</a>
</div>
 

### Execução de Pausa Temporária em Processamento em Lote

Este subtask implementa um mecanismo de espera/pausa controlada em jobs de processamento em lote do mainframe, permitindo que o sistema aguarde um período específico antes de prosseguir com a próxima etapa de processamento. O componente WAITSTEP é um job JCL (Job Control Language) que executa o programa COBOL COBSWAIT para introduzir um atraso determinístico no fluxo de execução.

**Funcionalidade de Negócio:**
O job aguarda por um período especificado em centissegundos (1/100 de segundo) antes de completar sua execução. Isso é essencial para sincronização entre etapas de processamento em lote, permitindo que sistemas externos completem operações ou que recursos sejam liberados antes da próxima etapa iniciar.

**Regras de Negócio Implementadas:**
- O tempo de espera é especificado em centissegundos através do parâmetro PARM
- Exemplo: valor 00003600 = 36 segundos de espera (3600 centissegundos ÷ 100 = 36 segundos)
- A conversão segue a fórmula: Tempo em Segundos = Valor em Centissegundos ÷ 100
- O job é configurado com CLASS=A (classe de prioridade alta) e MSGCLASS=0 (sem mensagens de saída)
- Notificação é enviada ao usuário que submeteu o job (NOTIFY=&SYSUID)

**Cálculos e Exemplos:**
- Entrada: 00000100 centissegundos → Resultado: 1 segundo de espera
- Entrada: 00003600 centissegundos → Resultado: 36 segundos de espera
- Entrada: 00036000 centissegundos → Resultado: 360 segundos (6 minutos) de espera
- Entrada: 00360000 centissegundos → Resultado: 3600 segundos (1 hora) de espera

**Validação de Entrada:**
- O parâmetro deve ser um valor numérico de 8 dígitos em formato centissegundos
- Valores válidos: 00000001 até 99999999 (representando de 0,01 segundos até aproximadamente 277 horas)
- O valor é passado através do SYSIN (entrada padrão do job)

**Tratamento de Casos Extremos:**
- Valores muito pequenos (< 1 centissegundo): podem não ser precisos devido às limitações do sistema operacional
- Valores muito grandes (> 360000 centissegundos): podem causar timeouts em ambientes com limites de tempo de job
- Valor zero: resultaria em nenhuma espera, permitindo passagem imediata

**Mecanismo de Tratamento de Erros:**
- O job utiliza SYSOUT=* para capturar qualquer mensagem de erro ou saída do programa COBSWAIT
- Se o programa COBSWAIT não conseguir executar a pausa (por exemplo, devido a indisponibilidade de recursos), o job falhará e a notificação será enviada ao usuário
- O STEPLIB especifica a biblioteca de carregamento (AWS.M2.CARDDEMO.LOADLIB) onde o programa compilado reside

**Dependências:**
- Depende do programa COBOL compilado COBSWAIT disponível na biblioteca AWS.M2.CARDDEMO.LOADLIB
- Integra-se com o sistema de processamento em lote do mainframe (JCL)
- Utiliza o sistema de notificação do mainframe para informar o usuário sobre a conclusão
- Pode ser invocado como etapa intermediária em jobs de processamento de transações diárias, relatórios ou migração de dados

**Contexto de Uso:**
Este componente é tipicamente utilizado em cenários onde múltiplas etapas de processamento precisam ser sincronizadas, como:
- Aguardar a conclusão de exportação de dados antes de iniciar importação
- Permitir que sistemas externos processem dados antes da próxima etapa
- Implementar retry logic com delays entre tentativas
- Sincronizar processamento em lote com operações de banco de dados
 

#### Referências
<div class="badges">
  <a href="/BATCH/WAITSTEP" class="badge">WAITSTEP</a>
</div>
 
 
 