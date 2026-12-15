# Adição de Transação de Cartão de Crédito com Validação Completa

## História de Usuário
Como um operador de processamento de transações, eu quero adicionar uma nova transação de cartão de crédito ao sistema com validação completa de dados e confirmação do usuário, para que as transações sejam registradas com precisão e integridade no arquivo de transações.


## Critérios de Aceitação

1. DADO que o operador acessa a tela de adição de transação QUANDO nenhuma COMMAREA é fornecida ENTÃO o sistema retorna para o programa de login (COSGN00C)

2. DADO que o operador fornece um ID de Conta válido QUANDO o sistema valida a entrada ENTÃO o sistema busca o Número do Cartão correspondente no arquivo CXACAIX e continua o processamento

3. DADO que o operador fornece um Número de Cartão válido QUANDO o sistema valida a entrada ENTÃO o sistema busca o ID da Conta correspondente no arquivo CCXREF e continua o processamento

4. DADO que o operador deixa em branco tanto ID da Conta quanto Número do Cartão QUANDO o sistema valida a entrada ENTÃO o sistema exibe mensagem 'Account or Card Number must be entered...' e posiciona o cursor no campo ACTIDINL

5. DADO que o operador fornece um ID da Conta com caracteres não-numéricos QUANDO o sistema valida o formato ENTÃO o sistema exibe mensagem 'Account ID must be Numeric...' e posiciona o cursor no campo ACTIDINL

6. DADO que o operador fornece um Número de Cartão com caracteres não-numéricos QUANDO o sistema valida o formato ENTÃO o sistema exibe mensagem 'Card Number must be Numeric...' e posiciona o cursor no campo CARDNINL

7. DADO que o operador fornece um ID da Conta válido QUANDO o sistema busca no arquivo CXACAIX ENTÃO se o registro não for encontrado, exibe mensagem 'Account ID NOT found...'

8. DADO que o operador fornece um Número de Cartão válido QUANDO o sistema busca no arquivo CCXREF ENTÃO se o registro não for encontrado, exibe mensagem 'Card Number NOT found...'

9. DADO que ocorre um erro ao acessar os arquivos de referência cruzada QUANDO o sistema tenta recuperar dados ENTÃO exibe mensagem 'Unable to lookup Acct in XREF AIX file...' ou 'Unable to lookup Card # in XREF file...' conforme aplicável

10. DADO que o operador deixa em branco o campo Código de Tipo de Transação QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Type CD can NOT be empty...' e posiciona cursor em TTYPCDL

11. DADO que o operador deixa em branco o campo Código de Categoria QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Category CD can NOT be empty...' e posiciona cursor em TCATCDL

12. DADO que o operador deixa em branco o campo Fonte da Transação QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Source can NOT be empty...' e posiciona cursor em TRNSRCL

13. DADO que o operador deixa em branco o campo Descrição QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Description can NOT be empty...' e posiciona cursor em TDESCL

14. DADO que o operador deixa em branco o campo Valor da Transação QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Amount can NOT be empty...' e posiciona cursor em TRNAMTL

15. DADO que o operador deixa em branco o campo Data Original QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Orig Date can NOT be empty...' e posiciona cursor em TORIGDTL

16. DADO que o operador deixa em branco o campo Data de Processamento QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Proc Date can NOT be empty...' e posiciona cursor em TPROCDTL

17. DADO que o operador deixa em branco o campo ID do Comerciante QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Merchant ID can NOT be empty...' e posiciona cursor em MIDL

18. DADO que o operador deixa em branco o campo Nome do Comerciante QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Merchant Name can NOT be empty...' e posiciona cursor em MNAMEL

19. DADO que o operador deixa em branco o campo Cidade do Comerciante QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Merchant City can NOT be empty...' e posiciona cursor em MCITYL

20. DADO que o operador deixa em branco o campo CEP do Comerciante QUANDO o sistema valida dados obrigatórios ENTÃO exibe mensagem 'Merchant Zip can NOT be empty...' e posiciona cursor em MZIPL

21. DADO que ocorreu um erro em validação anterior (ERR-FLG-ON está ativo) QUANDO o sistema processa validação de dados ENTÃO todos os campos de dados são limpos (preenchidos com SPACES) para evitar propagação de dados inválidos

22. DADO que o operador fornece um Código de Tipo de Transação não-numérico QUANDO o sistema valida o formato ENTÃO exibe mensagem 'Type CD must be Numeric...' e posiciona cursor em TTYPCDL

23. DADO que o operador fornece um Código de Categoria não-numérico QUANDO o sistema valida o formato ENTÃO exibe mensagem 'Category CD must be Numeric...' e posiciona cursor em TCATCDL

24. DADO que o operador fornece um valor monetário no formato inválido QUANDO o sistema valida o formato ENTÃO exibe mensagem 'Amount should be in format -99999999.99'

25. DADO que o operador fornece um valor monetário válido no formato ±99999999.99 QUANDO o sistema valida e converte ENTÃO o valor é convertido para formato numérico interno (WS-TRAN-AMT-N PIC S9(9)V99) e reformatado para exibição

26. DADO que o operador fornece uma data original em formato inválido QUANDO o sistema valida o formato ENTÃO exibe mensagem 'Orig Date should be in format YYYY-MM-DD'

27. DADO que o operador fornece uma data original em formato válido QUANDO o sistema valida a data através do programa CSUTLDTC ENTÃO se a data for inválida, exibe mensagem 'Orig Date - Not a valid date...'

28. DADO que o operador fornece uma data de processamento em formato inválido QUANDO o sistema valida o formato ENTÃO exibe mensagem 'Proc Date should be in format YYYY-MM-DD'

29. DADO que o operador fornece uma data de processamento em formato válido QUANDO o sistema valida a data através do programa CSUTLDTC ENTÃO se a data for inválida, exibe mensagem 'Proc Date - Not a valid date...'

30. DADO que o operador fornece um ID de Comerciante não-numérico QUANDO o sistema valida o formato ENTÃO exibe mensagem 'Merchant ID must be Numeric...' e posiciona cursor em MIDL

31. DADO que todas as validações de entrada e dados foram bem-sucedidas QUANDO o operador pressiona Enter ENTÃO o sistema exibe campo de confirmação solicitando confirmação (Y/N)

32. DADO que o campo de confirmação está vazio ou contém espaços QUANDO o sistema valida a confirmação ENTÃO exibe mensagem 'Confirm to add this transaction...' e posiciona cursor em CONFIRML

33. DADO que o operador fornece 'N' ou 'n' no campo de confirmação QUANDO o sistema valida a confirmação ENTÃO exibe mensagem 'Confirm to add this transaction...' e posiciona cursor em CONFIRML

34. DADO que o operador fornece um valor inválido no campo de confirmação QUANDO o sistema valida a confirmação ENTÃO exibe mensagem 'Invalid value. Valid values are (Y/N)...' e posiciona cursor em CONFIRML

35. DADO que o operador fornece 'Y' ou 'y' no campo de confirmação QUANDO o sistema processa a adição ENTÃO o sistema gera um novo ID de transação único incrementando o último ID existente

36. DADO que o arquivo TRANSACT está vazio QUANDO o sistema gera novo ID de transação ENTÃO o novo ID é definido como 1

37. DADO que o arquivo TRANSACT contém registros QUANDO o sistema gera novo ID de transação ENTÃO o novo ID é calculado como (último ID + 1) com formato PIC 9(16)

38. DADO que um novo ID de transação foi gerado com sucesso QUANDO o sistema prepara o registro ENTÃO todos os campos do registro são inicializados e preenchidos com dados validados do formulário

39. DADO que o registro de transação foi completamente preenchido QUANDO o sistema executa WRITE no arquivo TRANSACT ENTÃO o registro é adicionado com sucesso e exibe mensagem 'Transaction added successfully. Your Tran ID is [TRAN-ID].' em cor verde

40. DADO que o sistema tenta adicionar uma transação com ID duplicado QUANDO o arquivo TRANSACT retorna DFHRESP(DUPKEY) ou DFHRESP(DUPREC) ENTÃO exibe mensagem 'Tran ID already exist...' e posiciona cursor em ACTIDINL

41. DADO que ocorre um erro ao escrever no arquivo TRANSACT QUANDO o sistema não consegue completar a operação ENTÃO exibe mensagem 'Unable to Add Transaction...' e posiciona cursor em ACTIDINL

42. DADO que a transação foi adicionada com sucesso QUANDO o sistema completa a operação ENTÃO todos os campos do formulário são limpos e a tela é preparada para nova entrada

43. DADO que o operador pressiona PF5 (Copiar Última) QUANDO o sistema valida campos-chave de entrada ENTÃO o sistema recupera a última transação do arquivo TRANSACT e preenche automaticamente todos os campos do formulário

44. DADO que o operador pressiona PF5 mas ocorreu erro na validação de chave QUANDO o sistema tenta copiar dados ENTÃO a cópia não é realizada e mensagem de erro anterior é mantida

45. DADO que o arquivo TRANSACT não contém registros anteriores QUANDO o operador pressiona PF5 ENTÃO nenhuma ação é realizada

46. DADO que dados da última transação foram copiados com sucesso QUANDO o sistema preenche o formulário ENTÃO o sistema executa validação automática dos dados copiados

47. DADO que o operador pressiona PF3 (Sair) QUANDO o programa verifica CDEMO-FROM-PROGRAM ENTÃO se estiver vazio, retorna para menu principal (COMEN01C), caso contrário retorna para programa anterior

48. DADO que o operador pressiona PF4 (Limpar) QUANDO o sistema processa a solicitação ENTÃO todos os campos do formulário são limpos e o cursor é posicionado no primeiro campo

49. DADO que o operador pressiona uma tecla não reconhecida QUANDO o sistema valida a entrada ENTÃO exibe mensagem de erro de tecla inválida

50. DADO que o operador está na tela de adição de transação QUANDO o sistema envia a tela ENTÃO o mapa COTRN2A do mapset COTRN02 é exibido com informações de cabeçalho (data, hora, ID da transação, nome do programa)

51. DADO que o operador interage com a tela QUANDO o sistema recebe dados ENTÃO o mapa COTRN2A captura todos os campos de entrada e a tecla pressionada (EIBAID)

52. DADO que o sistema precisa exibir uma mensagem QUANDO o operador recebe a tela ENTÃO a mensagem é exibida no campo ERRMSGO com cor apropriada (verde para sucesso, vermelho para erro)

53. DADO que o operador fornece uma transação pré-selecionada na COMMAREA (CDEMO-CT02-TRN-SELECTED) QUANDO o programa é inicializado ENTÃO o número do cartão é copiado para CARDNINI e a transação é processada automaticamente

54. DADO que o programa recebe COMMAREA com dados compartilhados QUANDO o programa é inicializado ENTÃO os dados são copiados para CARDDEMO-COMMAREA para acesso durante a sessão

55. DADO que o operador conclui a operação e pressiona PF3 QUANDO o sistema executa retorno ENTÃO CDEMO-FROM-TRANID é definido como 'CT02' e CDEMO-FROM-PROGRAM como 'COTRN02C' para rastreamento

56. DADO que o sistema precisa retornar para programa anterior QUANDO executa XCTL ENTÃO a COMMAREA é passada com todos os dados compartilhados mantidos

57. DADO que o operador interage com a tela QUANDO o sistema retorna após cada operação ENTÃO a sessão CICS é mantida ativa com TRANSID 'CT02' para próxima entrada

58. O sistema deve validar campos-chave de entrada em ordem sequencial e retornar na primeira falha com mensagem específica

59. O sistema deve validar campos de dados de transação em ordem sequencial e retornar na primeira falha com mensagem específica

60. O sistema deve converter e normalizar valores numéricos usando FUNCTION NUMVAL para formato interno

61. O sistema deve reformatar valores monetários para formato editado (+99999999.99) para exibição consistente

62. O sistema deve validar datas através do programa utilitário CSUTLDTC com formato YYYY-MM-DD

63. O sistema deve gerar IDs de transação únicos incrementando o último ID existente no arquivo TRANSACT

64. O sistema deve posicionar o cursor no campo com erro para facilitar correção pelo usuário

65. O sistema deve limpar campos de dados se erro anterior foi detectado para evitar propagação de dados inválidos

66. O sistema deve exigir confirmação explícita (Y/N) antes de adicionar transação ao arquivo

67. O sistema deve manter a sessão CICS ativa entre interações do operador

68. O sistema deve retornar para programa anterior ou menu principal conforme contexto de navegação

69. O sistema deve preencher informações de cabeçalho (data, hora, ID da transação, nome do programa) em cada envio de tela

70. O sistema deve capturar e tratar erros de comunicação CICS implicitamente
 
 


## Cenários de Teste

1. Verificar que o sistema retorna para login quando nenhuma COMMAREA é fornecida na primeira entrada

2. Verificar que o sistema aceita ID da Conta válido (11 dígitos numéricos) e busca Número do Cartão correspondente

3. Verificar que o sistema aceita Número de Cartão válido (16 dígitos numéricos) e busca ID da Conta correspondente

4. Verificar que o sistema rejeita entrada quando ambos ID da Conta e Número de Cartão estão vazios

5. Verificar que o sistema rejeita ID da Conta com caracteres não-numéricos com mensagem apropriada

6. Verificar que o sistema rejeita Número de Cartão com caracteres não-numéricos com mensagem apropriada

7. Verificar que o sistema retorna erro quando ID da Conta não é encontrado no arquivo CXACAIX

8. Verificar que o sistema retorna erro quando Número de Cartão não é encontrado no arquivo CCXREF

9. Verificar que o sistema retorna erro genérico quando ocorre falha ao acessar arquivos de referência cruzada

10. Verificar que o sistema rejeita Código de Tipo de Transação vazio com mensagem apropriada

11. Verificar que o sistema rejeita Código de Categoria vazio com mensagem apropriada

12. Verificar que o sistema rejeita Fonte da Transação vazia com mensagem apropriada

13. Verificar que o sistema rejeita Descrição vazia com mensagem apropriada

14. Verificar que o sistema rejeita Valor da Transação vazio com mensagem apropriada

15. Verificar que o sistema rejeita Data Original vazia com mensagem apropriada

16. Verificar que o sistema rejeita Data de Processamento vazia com mensagem apropriada

17. Verificar que o sistema rejeita ID do Comerciante vazio com mensagem apropriada

18. Verificar que o sistema rejeita Nome do Comerciante vazio com mensagem apropriada

19. Verificar que o sistema rejeita Cidade do Comerciante vazia com mensagem apropriada

20. Verificar que o sistema rejeita CEP do Comerciante vazio com mensagem apropriada

21. Verificar que o sistema limpa campos de dados quando erro anterior foi detectado

22. Verificar que o sistema rejeita Código de Tipo de Transação não-numérico com mensagem apropriada

23. Verificar que o sistema rejeita Código de Categoria não-numérico com mensagem apropriada

24. Verificar que o sistema rejeita valor monetário em formato inválido (não ±99999999.99)

25. Verificar que o sistema aceita valor monetário válido e converte para formato numérico interno

26. Verificar que o sistema reformata valor monetário para exibição consistente

27. Verificar que o sistema rejeita data original em formato inválido (não YYYY-MM-DD)

28. Verificar que o sistema valida data original através do programa CSUTLDTC e rejeita datas inválidas

29. Verificar que o sistema rejeita data de processamento em formato inválido (não YYYY-MM-DD)

30. Verificar que o sistema valida data de processamento através do programa CSUTLDTC e rejeita datas inválidas

31. Verificar que o sistema rejeita ID de Comerciante não-numérico com mensagem apropriada

32. Verificar que o sistema exibe campo de confirmação após validação bem-sucedida de todos os dados

33. Verificar que o sistema rejeita confirmação vazia ou com espaços solicitando confirmação explícita

34. Verificar que o sistema rejeita confirmação com 'N' ou 'n' solicitando confirmação explícita

35. Verificar que o sistema rejeita confirmação com valor inválido (não Y/N) com mensagem apropriada

36. Verificar que o sistema processa adição quando operador confirma com 'Y' ou 'y'

37. Verificar que o sistema gera novo ID de transação incrementando o último ID existente

38. Verificar que o sistema define novo ID como 1 quando arquivo TRANSACT está vazio

39. Verificar que o sistema preenche todos os campos do registro de transação com dados validados

40. Verificar que o sistema adiciona registro ao arquivo TRANSACT com sucesso

41. Verificar que o sistema exibe mensagem de sucesso em cor verde com ID da transação gerado

42. Verificar que o sistema limpa todos os campos após adição bem-sucedida

43. Verificar que o sistema rejeita adição quando ID de transação já existe (DUPKEY)

44. Verificar que o sistema retorna erro genérico quando falha ao escrever no arquivo TRANSACT

45. Verificar que o sistema recupera última transação quando operador pressiona PF5

46. Verificar que o sistema preenche todos os campos do formulário com dados da última transação

47. Verificar que o sistema não copia dados quando erro foi detectado na validação de chave

48. Verificar que o sistema não realiza ação quando nenhuma transação anterior existe

49. Verificar que o sistema valida automaticamente dados copiados da última transação

50. Verificar que o sistema retorna para menu principal quando operador pressiona PF3 e CDEMO-FROM-PROGRAM está vazio

51. Verificar que o sistema retorna para programa anterior quando operador pressiona PF3 e CDEMO-FROM-PROGRAM contém valor

52. Verificar que o sistema limpa todos os campos quando operador pressiona PF4

53. Verificar que o sistema posiciona cursor no primeiro campo após limpeza

54. Verificar que o sistema exibe mensagem de erro para tecla não reconhecida

55. Verificar que o sistema exibe mapa COTRN2A com informações de cabeçalho corretas

56. Verificar que o sistema captura todos os campos de entrada do mapa COTRN2A

57. Verificar que o sistema captura tecla pressionada (EIBAID) corretamente

58. Verificar que o sistema exibe mensagem em cor verde para sucesso

59. Verificar que o sistema exibe mensagem em cor vermelha para erro

60. Verificar que o sistema processa transação pré-selecionada automaticamente na primeira entrada

61. Verificar que o sistema copia dados de COMMAREA para CARDDEMO-COMMAREA na inicialização

62. Verificar que o sistema define CDEMO-FROM-TRANID como 'CT02' ao retornar

63. Verificar que o sistema define CDEMO-FROM-PROGRAM como 'COTRN02C' ao retornar

64. Verificar que o sistema passa COMMAREA ao executar XCTL para programa anterior

65. Verificar que o sistema mantém sessão CICS ativa com TRANSID 'CT02' entre interações

66. Verificar que o sistema formata data atual em formato MM-DD-YY no cabeçalho

67. Verificar que o sistema formata hora atual em formato HH:MM:SS no cabeçalho

68. Verificar que o sistema exibe ID da transação 'CT02' no cabeçalho

69. Verificar que o sistema exibe nome do programa 'COTRN02C' no cabeçalho

70. Validar que o sistema executa validações em ordem sequencial e retorna na primeira falha

71. Validar que o sistema converte valores numéricos usando FUNCTION NUMVAL corretamente

72. Validar que o sistema reformata valores monetários para exibição consistente

73. Validar que o sistema valida datas através do programa CSUTLDTC com formato YYYY-MM-DD

74. Validar que o sistema gera IDs de transação únicos e sequenciais

75. Validar que o sistema posiciona cursor no campo com erro para facilitar correção

76. Validar que o sistema limpa campos de dados quando erro anterior foi detectado

77. Validar que o sistema exige confirmação explícita antes de adicionar transação

78. Validar que o sistema mantém contexto de navegação entre programas

79. Validar que o sistema trata erros de comunicação CICS implicitamente

80. Confirmar que o sistema aceita valores monetários positivos e negativos

81. Confirmar que o sistema aceita valores monetários com até 2 casas decimais

82. Confirmar que o sistema aceita datas em formato YYYY-MM-DD com validação de data real

83. Confirmar que o sistema rejeita datas inválidas (ex: 2024-02-30)

84. Confirmar que o sistema rejeita datas com mês inválido (ex: 2024-13-01)

85. Confirmar que o sistema rejeita datas com dia inválido (ex: 2024-01-32)

86. Confirmar que o sistema aceita IDs de Conta com até 11 dígitos

87. Confirmar que o sistema aceita Números de Cartão com até 16 dígitos

88. Confirmar que o sistema aceita IDs de Comerciante com até 10 dígitos

89. Confirmar que o sistema trata espaços em branco como valores vazios

90. Confirmar que o sistema trata LOW-VALUES como valores vazios

91. Confirmar que o sistema mantém integridade de dados durante conversão numérica

92. Confirmar que o sistema não permite duplicação de IDs de transação

93. Confirmar que o sistema incrementa corretamente o ID de transação

94. Confirmar que o sistema recupera corretamente a última transação do arquivo

95. Confirmar que o sistema preenche corretamente todos os campos com dados da última transação

96. Confirmar que o sistema limpa corretamente todos os campos após adição bem-sucedida

97. Confirmar que o sistema exibe mensagens de erro específicas para cada tipo de validação

98. Confirmar que o sistema exibe mensagens de sucesso com ID da transação gerado

99. Confirmar que o sistema navega corretamente entre programas usando XCTL

100. Confirmar que o sistema mantém COMMAREA durante navegação entre programas

101. Confirmar que o sistema retorna para programa anterior ou menu principal conforme contexto
 
 


## Diagrama
```mermaid
flowchart TD
    A["Operador de Transações"] -->|Acessa Tela| B["Interface COTRN2A<br/>Mapset COTRN02"]
    
    B -->|Entrada de Dados| C["Validação de Entrada<br/>Conta/Cartão"]
    
    C -->|ID Conta ou<br/>Número Cartão| D["Busca em Arquivos<br/>de Referência"]
    
    D -->|Consulta| E["Arquivo CXACAIX<br/>Contas"]
    D -->|Consulta| F["Arquivo CCXREF<br/>Referência Cruzada"]
    
    E -->|Retorna Dados| G["Validação de Dados<br/>de Transação"]
    F -->|Retorna Dados| G
    
    G -->|Valida Campos| H["Verificação de<br/>Campos Obrigatórios"]
    
    H -->|Valida Formatos| I["Validação de Formato<br/>Numérico e Data"]
    
    I -->|Consulta Programa| J["CSUTLDTC<br/>Validador de Datas"]
    
    J -->|Data Válida| K["Confirmação<br/>do Usuário"]
    
    K -->|Y/y Confirmado| L["Geração de ID<br/>de Transação"]
    
    L -->|Consulta Último ID| M["Arquivo TRANSACT<br/>Transações"]
    
    M -->|Incrementa ID| N["Preparação do<br/>Registro"]
    
    N -->|WRITE| M
    
    M -->|Sucesso| O["Mensagem de Sucesso<br/>ID Transação Gerado"]
    
    O -->|Limpa Campos| B
    
    C -->|Erro Validação| P["Exibição de Mensagem<br/>de Erro"]
    G -->|Erro Validação| P
    H -->|Erro Validação| P
    I -->|Erro Validação| P
    K -->|Erro Confirmação| P
    M -->|Erro WRITE| P
    
    P -->|Posiciona Cursor| B
    
    B -->|PF3 Sair| Q{"CDEMO-FROM-PROGRAM<br/>Definido?"}
    Q -->|Sim| R["Retorna para<br/>Programa Anterior"]
    Q -->|Não| S["Retorna para<br/>Menu Principal"]
    
    B -->|PF4 Limpar| T["Limpa Todos<br/>os Campos"]
    T --> B
    
    B -->|PF5 Copiar| U["Recupera Última<br/>Transação"]
    U --> M
    M -->|Preenche Campos| B
    
    R -->|XCTL com COMMAREA| V["Programa Anterior<br/>COSGN00C/COMEN01C"]
    S -->|XCTL com COMMAREA| V
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style C fill:#f3e5f5
    style D fill:#f3e5f5
    style E fill:#e8f5e9
    style F fill:#e8f5e9
    style M fill:#e8f5e9
    style G fill:#f3e5f5
    style H fill:#f3e5f5
    style I fill:#f3e5f5
    style J fill:#fce4ec
    style K fill:#fff3e0
    style L fill:#f3e5f5
    style N fill:#f3e5f5
    style O fill:#c8e6c9
    style P fill:#ffcdd2
    style Q fill:#fff9c4
    style R fill:#e1f5ff
    style S fill:#e1f5ff
    style T fill:#fff3e0
    style U fill:#f3e5f5
    style V fill:#e1f5ff
```
 


## Subtarefas

### Validação de Campos-Chave de Entrada

Subtarefa responsável por validar os campos-chave (ID da Conta ou Número do Cartão) fornecidos pelo usuário antes de processar uma nova transação. A validação implementa as seguintes regras de negócio:

1. **Validação de Entrada Obrigatória**: O usuário deve fornecer EITHER ID da Conta OR Número do Cartão. Se ambos estiverem vazios ou contiverem apenas espaços/valores baixos, a operação é rejeitada com mensagem 'Account or Card Number must be entered...'.

2. **Validação de Formato Numérico**: 
   - Se ID da Conta é fornecido: deve conter apenas dígitos numéricos (PIC 9(11)). Se contiver caracteres não-numéricos, retorna erro 'Account ID must be Numeric...'
   - Se Número do Cartão é fornecido: deve conter apenas dígitos numéricos (PIC 9(16)). Se contiver caracteres não-numéricos, retorna erro 'Card Number must be Numeric...'

3. **Conversão e Normalização**: Os valores são convertidos usando FUNCTION NUMVAL para formato numérico interno (WS-ACCT-ID-N ou WS-CARD-NUM-N) e então reformatados para exibição consistente no campo de entrada.

4. **Busca em Arquivo de Referência Cruzada**: 
   - Se ID da Conta é fornecido: realiza leitura no arquivo CXACAIX (índice alternativo de referência cruzada) usando XREF-ACCT-ID como chave para recuperar o Número do Cartão correspondente
   - Se Número do Cartão é fornecido: realiza leitura no arquivo CCXREF usando XREF-CARD-NUM como chave para recuperar o ID da Conta correspondente

5. **Tratamento de Erros de Busca**:
   - DFHRESP(NOTFND): Retorna 'Account ID NOT found...' ou 'Card Number NOT found...' conforme aplicável
   - DFHRESP(NORMAL): Continua processamento
   - Outros códigos de resposta: Retorna 'Unable to lookup Acct in XREF AIX file...' ou 'Unable to lookup Card # in XREF file...'

6. **Posicionamento de Cursor**: Define o cursor no campo com erro (ACTIDINL ou CARDNINL = -1) para facilitar correção pelo usuário.

Dependências: Arquivos CXACAIX e CCXREF devem estar disponíveis e acessíveis via CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN02C" class="badge">COTRN02C</a>
</div>
 

### Validação de Campos de Dados de Transação

Subtarefa responsável por validar todos os campos de dados da transação (tipo, categoria, fonte, descrição, valores monetários, datas e informações do comerciante). Implementa validações em múltiplas camadas:

1. **Validação de Campos Obrigatórios**: Todos os seguintes campos não podem estar vazios ou conter apenas espaços/valores baixos:
   - TTYPCDI (Código de Tipo de Transação): Retorna 'Type CD can NOT be empty...'
   - TCATCDI (Código de Categoria): Retorna 'Category CD can NOT be empty...'
   - TRNSRCI (Fonte da Transação): Retorna 'Source can NOT be empty...'
   - TDESCI (Descrição): Retorna 'Description can NOT be empty...'
   - TRNAMTI (Valor da Transação): Retorna 'Amount can NOT be empty...'
   - TORIGDTI (Data Original): Retorna 'Orig Date can NOT be empty...'
   - TPROCDTI (Data de Processamento): Retorna 'Proc Date can NOT be empty...'
   - MIDI (ID do Comerciante): Retorna 'Merchant ID can NOT be empty...'
   - MNAMEI (Nome do Comerciante): Retorna 'Merchant Name can NOT be empty...'
   - MCITYI (Cidade do Comerciante): Retorna 'Merchant City can NOT be empty...'
   - MZIPI (CEP do Comerciante): Retorna 'Merchant Zip can NOT be empty...'

2. **Limpeza de Campos em Caso de Erro Anterior**: Se a flag ERR-FLG-ON está ativa (indicando erro em validação anterior), todos os campos de dados são limpos (MOVE SPACES) para evitar propagação de dados inválidos.

3. **Validação de Formato Numérico para Códigos**:
   - TTYPCDI deve ser numérico (PIC 9). Se não-numérico: 'Type CD must be Numeric...'
   - TCATCDI deve ser numérico (PIC 9). Se não-numérico: 'Category CD must be Numeric...'

4. **Validação de Formato de Valor Monetário**:
   - Formato esperado: ±99999999.99 (sinal opcional, 8 dígitos, ponto decimal, 2 casas decimais)
   - Validações específicas:
     * Posição 1: Deve ser '-' ou '+' (ou espaço para valores positivos)
     * Posições 2-9: Devem ser dígitos numéricos
     * Posição 10: Deve ser ponto decimal '.'
     * Posições 11-12: Devem ser dígitos numéricos
   - Se não atender: 'Amount should be in format -99999999.99'
   - Conversão: FUNCTION NUMVAL-C converte string para número com sinal (WS-TRAN-AMT-N PIC S9(9)V99)
   - Reformatação: Número é convertido para formato editado (WS-TRAN-AMT-E PIC +99999999.99) para exibição

5. **Validação de Formato de Data (TORIGDTI - Data Original)**:
   - Formato esperado: YYYY-MM-DD (10 caracteres)
   - Validações específicas:
     * Posições 1-4: Devem ser dígitos numéricos (ano)
     * Posição 5: Deve ser hífen '-'
     * Posições 6-7: Devem ser dígitos numéricos (mês)
     * Posição 8: Deve ser hífen '-'
     * Posições 9-10: Devem ser dígitos numéricos (dia)
   - Se não atender formato: 'Orig Date should be in format YYYY-MM-DD'
   - Validação de data válida: Chama programa utilitário CSUTLDTC com parâmetros:
     * CSUTLDTC-DATE: Data a validar
     * CSUTLDTC-DATE-FORMAT: 'YYYY-MM-DD'
     * CSUTLDTC-RESULT: Retorna código de severidade (0000 = válido)
   - Se CSUTLDTC-RESULT-SEV-CD ≠ '0000' e CSUTLDTC-RESULT-MSG-NUM ≠ '2513': 'Orig Date - Not a valid date...'

6. **Validação de Formato de Data (TPROCDTI - Data de Processamento)**:
   - Mesmas validações que TORIGDTI
   - Se não atender formato: 'Proc Date should be in format YYYY-MM-DD'
   - Se data inválida: 'Proc Date - Not a valid date...'

7. **Validação de ID do Comerciante**:
   - MIDI deve ser numérico (PIC 9(10))
   - Se não-numérico: 'Merchant ID must be Numeric...'

8. **Posicionamento de Cursor**: Para cada erro, o cursor é posicionado no campo específico (TTYPCDL, TCATCDL, TRNAMTL, etc. = -1).

9. **Tratamento de Erros Sequencial**: As validações são executadas em ordem EVALUATE TRUE, e a primeira falha causa retorno imediato com mensagem de erro específica.

Dependências: Programa utilitário CSUTLDTC para validação de datas; arquivo de mensagens CCDA para textos de erro.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN02C" class="badge">COTRN02C</a>
</div>
 

### Adição de Nova Transação ao Arquivo

Subtarefa responsável por adicionar um novo registro de transação ao arquivo TRANSACT após todas as validações serem bem-sucedidas. Implementa a seguinte lógica:

1. **Geração de ID de Transação Único**:
   - Operação: STARTBR (Start Browse) no arquivo TRANSACT com TRAN-ID = HIGH-VALUES para posicionar no final do arquivo
   - Operação: READPREV (Read Previous) para ler o último registro (maior ID) do arquivo
   - Operação: ENDBR (End Browse) para encerrar navegação
   - Cálculo: ADD 1 TO WS-TRAN-ID-N (incrementa o último ID em 1)
   - Exemplo: Se último TRAN-ID = 1000000000000001, novo TRAN-ID = 1000000000000002
   - Tipo de dado: PIC 9(16) (16 dígitos numéricos)
   - Tratamento de arquivo vazio: Se READPREV retorna DFHRESP(ENDFILE), TRAN-ID é zerado e novo ID = 1

2. **Inicialização de Registro de Transação**:
   - INITIALIZE TRAN-RECORD limpa todos os campos do registro

3. **Preenchimento de Campos do Registro**:
   - TRAN-ID: Novo ID gerado (WS-TRAN-ID-N)
   - TRAN-TYPE-CD: Código de tipo (TTYPCDI do formulário)
   - TRAN-CAT-CD: Código de categoria (TCATCDI do formulário)
   - TRAN-SOURCE: Fonte da transação (TRNSRCI do formulário)
   - TRAN-DESC: Descrição (TDESCI do formulário)
   - TRAN-AMT: Valor monetário convertido (WS-TRAN-AMT-N PIC S9(9)V99)
   - TRAN-CARD-NUM: Número do cartão (CARDNINI do formulário)
   - TRAN-MERCHANT-ID: ID do comerciante (MIDI do formulário)
   - TRAN-MERCHANT-NAME: Nome do comerciante (MNAMEI do formulário)
   - TRAN-MERCHANT-CITY: Cidade do comerciante (MCITYI do formulário)
   - TRAN-MERCHANT-ZIP: CEP do comerciante (MZIPI do formulário)
   - TRAN-ORIG-TS: Timestamp original (TORIGDTI do formulário)
   - TRAN-PROC-TS: Timestamp de processamento (TPROCDTI do formulário)

4. **Escrita no Arquivo**:
   - Operação CICS WRITE com:
     * DATASET: 'TRANSACT' (arquivo de transações)
     * FROM: TRAN-RECORD (registro completo)
     * LENGTH: LENGTH OF TRAN-RECORD
     * RIDFLD: TRAN-ID (chave primária)
     * KEYLENGTH: LENGTH OF TRAN-ID

5. **Tratamento de Respostas**:
   - DFHRESP(NORMAL): Sucesso
     * Inicializa todos os campos do formulário
     * Define cor da mensagem como DFHGREEN (verde)
     * Constrói mensagem de sucesso: 'Transaction added successfully. Your Tran ID is [TRAN-ID].'
     * Envia tela com mensagem de confirmação
   - DFHRESP(DUPKEY) ou DFHRESP(DUPREC): Chave duplicada
     * Define ERR-FLG = 'Y'
     * Retorna 'Tran ID already exist...'
     * Posiciona cursor em ACTIDINL
   - Outros códigos: Erro genérico
     * Exibe 'Unable to Add Transaction...'
     * Posiciona cursor em ACTIDINL

6. **Limpeza Pós-Sucesso**: Após escrita bem-sucedida, PERFORM INITIALIZE-ALL-FIELDS limpa todos os campos do formulário para próxima entrada.

Dependências: Arquivo TRANSACT deve estar disponível e acessível via CICS; programa deve ter permissão de escrita; ID de transação deve ser único (chave primária).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN02C" class="badge">COTRN02C</a>
</div>
 

### Cópia de Dados da Última Transação

Subtarefa responsável por recuperar dados da última transação registrada para o cartão/conta selecionado e preencher automaticamente o formulário de adição de transação. Implementa a seguinte lógica:

1. **Validação de Campos-Chave**: Primeiro executa PERFORM VALIDATE-INPUT-KEY-FIELDS para garantir que ID da Conta ou Número do Cartão válidos foram fornecidos.

2. **Recuperação da Última Transação**:
   - Operação: STARTBR (Start Browse) no arquivo TRANSACT com TRAN-ID = HIGH-VALUES para posicionar no final
   - Operação: READPREV (Read Previous) para ler o último registro (transação mais recente)
   - Operação: ENDBR (End Browse) para encerrar navegação
   - Resultado: TRAN-RECORD contém dados da última transação

3. **Tratamento de Erros de Leitura**:
   - Se ERR-FLG-ON está ativo (erro na validação de chave), a cópia não é realizada
   - Se READPREV retorna DFHRESP(ENDFILE), nenhum registro anterior existe

4. **Preenchimento Automático do Formulário**:
   - Se nenhum erro ocorreu (NOT ERR-FLG-ON), os seguintes campos são copiados:
     * TRAN-AMT → WS-TRAN-AMT-E (conversão para formato editado) → TRNAMTI
     * TRAN-TYPE-CD → TTYPCDI
     * TRAN-CAT-CD → TCATCDI
     * TRAN-SOURCE → TRNSRCI
     * WS-TRAN-AMT-E → TRNAMTI
     * TRAN-DESC → TDESCI
     * TRAN-ORIG-TS → TORIGDTI
     * TRAN-PROC-TS → TPROCDTI
     * TRAN-MERCHANT-ID → MIDI
     * TRAN-MERCHANT-NAME → MNAMEI
     * TRAN-MERCHANT-CITY → MCITYI
     * TRAN-MERCHANT-ZIP → MZIPI

5. **Processamento Automático**: Após preencher os campos, executa PERFORM PROCESS-ENTER-KEY para validar os dados copiados e potencialmente processar a transação.

6. **Caso de Uso**: Funcionalidade acionada por PF5 (tecla de função 5), permitindo ao usuário reutilizar dados de transações anteriores para agilizar entrada de transações similares.

Dependências: Arquivo TRANSACT deve estar disponível; validação de chave deve ter sucesso; programa PROCESS-ENTER-KEY deve estar disponível.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN02C" class="badge">COTRN02C</a>
</div>
 

### Gerenciamento de Navegação de Telas e Retorno

Subtarefa responsável por gerenciar a navegação entre telas, tratamento de teclas de função e retorno para programas anteriores. Implementa a seguinte lógica:

1. **Inicialização de Sessão**:
   - Se EIBCALEN = 0 (primeira entrada sem COMMAREA): Retorna para programa de login (COSGN00C)
   - Se EIBCALEN > 0: Copia DFHCOMMAREA para CARDDEMO-COMMAREA para acesso aos dados compartilhados

2. **Primeira Entrada (CDEMO-PGM-REENTER = FALSE)**:
   - Define CDEMO-PGM-REENTER = TRUE para indicar que programa foi inicializado
   - Limpa mapa de saída (MOVE LOW-VALUES TO COTRN2AO)
   - Posiciona cursor no campo ACTIDINL = -1
   - Se CDEMO-CT02-TRN-SELECTED contém valor (transação pré-selecionada):
     * Copia para CARDNINI (campo de número de cartão)
     * Executa PERFORM PROCESS-ENTER-KEY para processar automaticamente
   - Envia tela inicial

3. **Reentrada (CDEMO-PGM-REENTER = TRUE)**:
   - Recebe dados do formulário via RECEIVE-TRNADD-SCREEN
   - Avalia tecla pressionada (EIBAID):

     a) **DFHENTER (Enter)**:
        - Executa PERFORM PROCESS-ENTER-KEY para validar e processar transação

     b) **DFHPF3 (PF3 - Sair)**:
        - Se CDEMO-FROM-PROGRAM está vazio ou LOW-VALUES: Define CDEMO-TO-PROGRAM = 'COMEN01C' (menu principal)
        - Caso contrário: Define CDEMO-TO-PROGRAM = CDEMO-FROM-PROGRAM (retorna para programa anterior)
        - Executa PERFORM RETURN-TO-PREV-SCREEN

     c) **DFHPF4 (PF4 - Limpar)**:
        - Executa PERFORM CLEAR-CURRENT-SCREEN para limpar todos os campos

     d) **DFHPF5 (PF5 - Copiar Última)**:
        - Executa PERFORM COPY-LAST-TRAN-DATA para preencher formulário com dados da última transação

     e) **Outras Teclas**:
        - Define ERR-FLG = 'Y'
        - Retorna mensagem CCDA-MSG-INVALID-KEY
        - Reenvia tela com mensagem de erro

4. **Retorno para Programa Anterior (RETURN-TO-PREV-SCREEN)**:
   - Se CDEMO-TO-PROGRAM está vazio ou LOW-VALUES: Define como 'COSGN00C'
   - Define CDEMO-FROM-TRANID = WS-TRANID ('CT02')
   - Define CDEMO-FROM-PROGRAM = WS-PGMNAME ('COTRN02C')
   - Define CDEMO-PGM-CONTEXT = ZEROS
   - Executa CICS XCTL (Transfer Control) para programa destino com COMMAREA

5. **Retorno Final**:
   - Após cada operação, executa CICS RETURN com:
     * TRANSID: WS-TRANID ('CT02')
     * COMMAREA: CARDDEMO-COMMAREA (dados compartilhados)
   - Mantém sessão CICS ativa para próxima entrada

6. **Tratamento de Erros de Comunicação**:
   - RECEIVE-TRNADD-SCREEN captura WS-RESP-CD e WS-REAS-CD
   - Erros são tratados implicitamente pelo CICS

Dependências: COMMAREA compartilhada (CARDDEMO-COMMAREA); programas destino (COSGN00C, COMEN01C, CDEMO-FROM-PROGRAM); mapa CICS (COTRN2A do mapset COTRN02).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN02C" class="badge">COTRN02C</a>
</div>
 

### Validação de Confirmação de Transação

Subtarefa responsável por validar a confirmação do usuário antes de adicionar a transação ao arquivo. Implementa a seguinte lógica:

1. **Avaliação do Campo de Confirmação (CONFIRMI)**:
   - Campo esperado: Caractere único (PIC X(01))
   - Valores válidos: 'Y', 'y', 'N', 'n', SPACES, LOW-VALUES

2. **Processamento de Confirmação Positiva**:
   - Se CONFIRMI = 'Y' ou 'y':
     * Executa PERFORM ADD-TRANSACTION para adicionar transação ao arquivo

3. **Processamento de Confirmação Negativa ou Vazia**:
   - Se CONFIRMI = 'N', 'n', SPACES, ou LOW-VALUES:
     * Define ERR-FLG = 'Y'
     * Define mensagem: 'Confirm to add this transaction...'
     * Posiciona cursor em CONFIRML = -1
     * Reenvia tela para solicitar confirmação explícita

4. **Tratamento de Valores Inválidos**:
   - Se CONFIRMI contém qualquer outro valor:
     * Define ERR-FLG = 'Y'
     * Define mensagem: 'Invalid value. Valid values are (Y/N)...'
     * Posiciona cursor em CONFIRML = -1
     * Reenvia tela com mensagem de erro

5. **Fluxo de Controle**:
   - Validação é executada após VALIDATE-INPUT-KEY-FIELDS e VALIDATE-INPUT-DATA-FIELDS
   - Se qualquer validação anterior falhou (ERR-FLG-ON), confirmação não é solicitada
   - Confirmação é obrigatória para prosseguir com adição

6. **Posicionamento de Cursor**: CONFIRML = -1 posiciona cursor no campo de confirmação para facilitar entrada.

Dependências: Campos CONFIRMI e CONFIRML do mapa COTRN2AI; programa ADD-TRANSACTION para processamento pós-confirmação.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN02C" class="badge">COTRN02C</a>
</div>
 

### Envio e Recebimento de Telas CICS

Subtarefa responsável por gerenciar a comunicação com o usuário através de mapas CICS (telas). Implementa as seguintes operações:

1. **Envio de Tela (SEND-TRNADD-SCREEN)**:
   - Executa PERFORM POPULATE-HEADER-INFO para preencher informações de cabeçalho
   - Copia mensagem de erro/sucesso para campo ERRMSGO do mapa de saída (COTRN2AO)
   - Executa CICS SEND com:
     * MAP: 'COTRN2A' (nome do mapa)
     * MAPSET: 'COTRN02' (nome do conjunto de mapas)
     * FROM: COTRN2AO (estrutura de saída)
     * ERASE: Limpa tela antes de enviar
     * CURSOR: Posiciona cursor no campo indicado (ACTIDINL, CONFIRML, etc.)
   - Após envio, executa CICS RETURN para manter sessão ativa

2. **Recebimento de Tela (RECEIVE-TRNADD-SCREEN)**:
   - Executa CICS RECEIVE com:
     * MAP: 'COTRN2A'
     * MAPSET: 'COTRN02'
     * INTO: COTRN2AI (estrutura de entrada)
     * RESP: WS-RESP-CD (código de resposta)
     * RESP2: WS-REAS-CD (código de razão)
   - Captura dados digitados pelo usuário nos campos de entrada
   - Captura tecla pressionada em EIBAID

3. **Preenchimento de Informações de Cabeçalho (POPULATE-HEADER-INFO)**:
   - Obtém data/hora atual: MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA
   - Preenche campos de cabeçalho:
     * TITLE01O: Título principal (CCDA-TITLE01)
     * TITLE02O: Título secundário (CCDA-TITLE02)
     * TRNNAMEO: ID da transação (WS-TRANID = 'CT02')
     * PGMNAMEO: Nome do programa (WS-PGMNAME = 'COTRN02C')
   - Formata data atual:
     * Extrai mês (WS-CURDATE-MONTH) → WS-CURDATE-MM
     * Extrai dia (WS-CURDATE-DAY) → WS-CURDATE-DD
     * Extrai ano (WS-CURDATE-YEAR(3:2)) → WS-CURDATE-YY
     * Concatena em formato MM-DD-YY → CURDATEO
   - Formata hora atual:
     * Extrai horas (WS-CURTIME-HOURS) → WS-CURTIME-HH
     * Extrai minutos (WS-CURTIME-MINUTE) → WS-CURTIME-MM
     * Extrai segundos (WS-CURTIME-SECOND) → WS-CURTIME-SS
     * Concatena em formato HH:MM:SS → CURTIMEO

4. **Tratamento de Erros de Comunicação**:
   - RESP-CD e REAS-CD são capturados para diagnóstico
   - Erros são tratados implicitamente pelo CICS

5. **Limpeza de Campos**:
   - INITIALIZE-ALL-FIELDS limpa todos os campos de entrada e mensagens
   - Define ACTIDINL = -1 para posicionar cursor no primeiro campo

Dependências: Mapas CICS COTRN2A (entrada/saída) do mapset COTRN02; programa deve estar registrado em CICS; terminal deve estar disponível.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN02C" class="badge">COTRN02C</a>
</div>
 
 
 