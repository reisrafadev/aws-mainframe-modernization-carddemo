# Gerar Relatório Formatado de Transações Processadas com Enriquecimento de Dados

## História de Usuário
Como um analista de transações, eu quero gerar um relatório formatado e legível das transações processadas com dados enriquecidos das tabelas de referência, para que eu possa revisar, auditar e analisar as transações de forma clara e organizada.


## Critérios de Aceitação

1. DADO que o programa CBTRN03C está compilado na LOADLIB E todos os arquivos de entrada estão disponíveis (TRANFILE, CARDXREF, TRANTYPE, TRANCATG, DATEPARM) QUANDO o programa é executado ENTÃO o arquivo de saída TRANREPT é criado com LRECL=133 bytes, RECFM=FB e BLKSIZE=0

2. DADO que transações existem no arquivo TRANFILE QUANDO o programa processa os registros ENTÃO cada transação é enriquecida com dados das tabelas VSAM (descrição de tipo, categoria e informações do cartão)

3. DADO que o programa realiza lookups nas tabelas de referência QUANDO uma transação possui correspondência em CARDXREF, TRANTYPE e TRANCATG ENTÃO os dados são mesclados e formatados no relatório de saída

4. DADO que campos numéricos e de data existem nos registros de transação QUANDO o programa formata os dados ENTÃO os valores são apresentados em formato legível (datas em DD/MM/AAAA, valores monetários com separadores de milhar)

5. DADO que múltiplas transações do mesmo cartão existem QUANDO o programa processa o arquivo ENTÃO subtotalizações por cartão são calculadas e incluídas no relatório

6. DADO que uma transação não possui correspondência em uma tabela de referência QUANDO o programa tenta fazer lookup ENTÃO a transação é registrada com valores padrão ou sinalizadores de erro para revisão manual

7. DADO que transações inválidas são detectadas QUANDO o programa valida os dados ENTÃO estas são marcadas com indicadores de erro no relatório para revisão manual

8. DADO que o relatório é gerado QUANDO o arquivo TRANREPT é criado ENTÃO ele é armazenado como AWS.M2.CARDDEMO.TRANREPT(+1) com versionamento automático

9. DADO que espaço em disco é necessário QUANDO o programa aloca espaço ENTÃO 1 cilindro primário com 1 cilindro secundário é alocado para o arquivo de saída

10. DADO que regras de negócio específicas existem QUANDO o programa processa as transações ENTÃO categorização e classificação são aplicadas conforme as regras definidas

11. DADO que o arquivo DATEPARM contém parâmetros de data QUANDO o programa é executado ENTÃO o contexto de data é utilizado para filtrar e contextualizar o relatório
 
 


## Cenários de Teste

1. Verificar que o arquivo TRANREPT é criado com as especificações corretas (LRECL=133, RECFM=FB, BLKSIZE=0) quando o programa CBTRN03C é executado com sucesso

2. Confirmar que dados de transações são enriquecidos corretamente quando lookups em CARDXREF, TRANTYPE e TRANCATG retornam correspondências válidas

3. Validar que campos numéricos são formatados com separadores de milhar quando o programa processa valores monetários

4. Validar que datas são formatadas no padrão DD/MM/AAAA quando o programa processa campos de data

5. Confirmar que subtotalizações por cartão são calculadas corretamente quando múltiplas transações do mesmo cartão existem no arquivo de entrada

6. Verificar que transações sem correspondência em CARDXREF são registradas com valores padrão ou sinalizadores de erro no relatório

7. Verificar que transações sem correspondência em TRANTYPE são registradas com valores padrão ou sinalizadores de erro no relatório

8. Verificar que transações sem correspondência em TRANCATG são registradas com valores padrão ou sinalizadores de erro no relatório

9. Confirmar que transações inválidas são marcadas com indicadores de erro quando validação de dados falha

10. Validar que o arquivo de saída é versionado corretamente como AWS.M2.CARDDEMO.TRANREPT(+1) quando múltiplas execuções ocorrem

11. Confirmar que espaço em disco é alocado corretamente (1 cilindro primário + 1 cilindro secundário) quando o arquivo TRANREPT é criado

12. Verificar que regras de negócio de categorização são aplicadas corretamente quando o programa processa transações

13. Confirmar que regras de negócio de classificação são aplicadas corretamente quando o programa processa transações

14. Validar que o contexto de data do arquivo DATEPARM é utilizado corretamente quando o programa filtra e contextualiza o relatório

15. Verificar que o programa trata corretamente a indisponibilidade de tabelas VSAM de referência com mensagens de erro apropriadas

16. Confirmar que o programa trata corretamente a falta de espaço em disco com mensagens de erro apropriadas

17. Validar que o programa trata corretamente a integridade comprometida dos dados nas tabelas de lookup com sinalizadores de erro

18. Verificar que o relatório gerado é legível e bem formatado quando visualizado em um visualizador de texto padrão

19. Confirmar que o programa processa corretamente arquivos TRANFILE com grande volume de transações sem degradação de performance

20. Validar que o programa mantém a ordem das transações do arquivo TRANFILE no relatório de saída
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Transações"] -->|Executa| B["Programa CBTRN03C"]
    
    B -->|Lê| C["Arquivo de Entrada<br/>TRANFILE"]
    B -->|Lê| D["Parâmetros de Data<br/>DATEPARM"]
    
    B -->|Lookup| E["Tabelas de Referência VSAM"]
    E -->|CARDXREF| F["Dados do Cartão"]
    E -->|TRANTYPE| G["Tipo de Transação"]
    E -->|TRANCATG| H["Categoria de Transação"]
    
    C -->|Transações| I["Motor de Processamento<br/>e Enriquecimento"]
    F -->|Enriquecimento| I
    G -->|Enriquecimento| I
    H -->|Enriquecimento| I
    D -->|Contexto| I
    
    I -->|Validação| J["Validador de Dados"]
    J -->|Erros/Avisos| K["Marcadores de Erro"]
    
    I -->|Formatação| L["Formatador de Saída"]
    L -->|Datas DD/MM/AAAA| M["Formatação de Campos"]
    L -->|Valores Monetários| M
    
    I -->|Agregação| N["Subtotalizador por Cartão"]
    N -->|Subtotais| O["Dados Agregados"]
    
    M -->|Dados Formatados| P["Construtor de Relatório"]
    K -->|Indicadores| P
    O -->|Subtotais| P
    
    P -->|Gera| Q["Arquivo de Saída<br/>TRANREPT"]
    Q -->|LRECL=133, RECFM=FB| R["Armazenamento com Versionamento<br/>AWS.M2.CARDDEMO.TRANREPT+1"]
    
    R -->|Alocação| S["Espaço em Disco<br/>1 Cilindro Primário<br/>+ 1 Cilindro Secundário"]
    
    A -->|Revisa, Audita e Analisa| Q
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style E fill:#f3e5f5
    style I fill:#e8f5e9
    style Q fill:#fce4ec
    style R fill:#fce4ec
```
 


## Subtarefas

### Geração de Relatório Formatado de Transações Processadas

Este subtask executa o programa COBOL CBTRN03C para produzir um relatório formatado e legível das transações processadas. O programa processa múltiplas fontes de dados de entrada: (1) TRANFILE (AWS.M2.CARDDEMO.TRANSACT.DALY(+1)) - arquivo de transações filtradas e ordenadas; (2) CARDXREF (AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS) - referência cruzada de cartões para enriquecimento de dados; (3) TRANTYPE (AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS) - tabela de tipos de transação para descrição; (4) TRANCATG (AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS) - tabela de categorias de transação; (5) DATEPARM (AWS.M2.CARDDEMO.DATEPARM) - parâmetros de data para contexto do relatório. O arquivo de saída TRANREPT é criado com especificações: LRECL=133 bytes (comprimento padrão para relatórios de 132 caracteres mais 1 para controle de impressão), RECFM=FB (formato fixo), BLKSIZE=0 (otimizado), armazenado como AWS.M2.CARDDEMO.TRANREPT(+1) com versionamento. O espaço alocado é 1 cilindro primário com 1 cilindro secundário. O programa realiza: (1) Enriquecimento de dados através de lookups nas tabelas VSAM; (2) Formatação de campos numéricos e de data para apresentação legível; (3) Cálculos de totalizações e subtotalizações por cartão; (4) Aplicação de regras de negócio específicas para categorização e classificação de transações. Tratamento de erros: registros sem correspondência nas tabelas de referência são registrados com valores padrão ou sinalizadores de erro; transações inválidas são marcadas para revisão manual. Dependências incluem: programa CBTRN03C compilado na LOADLIB, acesso a todas as tabelas VSAM de referência, disponibilidade de espaço em disco, e integridade dos dados nas tabelas de lookup.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANREPT" class="badge">TRANREPT</a>
</div>
 
 
 