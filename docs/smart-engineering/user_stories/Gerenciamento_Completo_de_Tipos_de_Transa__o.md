# Gerenciamento Completo de Tipos de Transação

## História de Usuário
Como um administrador de sistema de processamento de cartões, eu quero gerenciar tipos de transação (inserir, atualizar e excluir) através de operações validadas no banco de dados, para que o sistema mantenha um catálogo atualizado e consistente de tipos de transação com suas categorias e descrições associadas.


## Critérios de Aceitação

1. DADO um arquivo de entrada com registros de operação de tipo de transação QUANDO o tipo de operação é 'A' (Add) ENTÃO um novo registro deve ser inserido na tabela CARDDEMO.TRANSACTION_TYPE com TR_TYPE (código de 2 caracteres) e TR_DESCRIPTION (até 50 caracteres), retornando SQLCODE = 0 e exibindo mensagem de confirmação

2. DADO um arquivo de entrada com registros de operação de tipo de transação QUANDO o tipo de operação é 'U' (Update) ENTÃO o registro existente com TR_TYPE correspondente deve ter sua TR_DESCRIPTION atualizada, retornando SQLCODE = 0 e exibindo mensagem de confirmação

3. DADO um arquivo de entrada com registros de operação de tipo de transação QUANDO o tipo de operação é 'D' (Delete) ENTÃO o registro com TR_TYPE correspondente deve ser removido da tabela CARDDEMO.TRANSACTION_TYPE, retornando SQLCODE = 0 e exibindo mensagem 'RECORD DELETED SUCCESSFULLY'

4. DADO um arquivo de entrada com registros de operação QUANDO o tipo de operação é '*' ENTÃO o registro deve ser tratado como comentário e ignorado no processamento

5. DADO um arquivo de entrada com registros de operação QUANDO o tipo de operação contém um valor inválido (diferente de 'A', 'U', 'D' ou '*') ENTÃO o programa deve gerar erro 'ERROR: TYPE NOT VALID', acionar procedimento ABEND com código de retorno 4 e encerrar o processamento

6. DADO uma operação de inserção QUANDO o TR_TYPE já existe na tabela (violação de constraint de chave primária) ENTÃO SQLCODE < 0 deve ser retornado, mensagem de erro com código SQL deve ser exibida e procedimento ABEND deve ser acionado

7. DADO uma operação de atualização QUANDO nenhum registro com o TR_TYPE especificado é encontrado ENTÃO SQLCODE = +100 deve ser retornado, erro 'No records found' deve ser gerado e procedimento ABEND deve ser acionado

8. DADO uma operação de exclusão QUANDO nenhum registro com o TR_TYPE especificado é encontrado ENTÃO SQLCODE = +100 deve ser retornado, erro 'No records found' deve ser gerado e procedimento ABEND deve ser acionado

9. DADO uma operação de exclusão QUANDO existem registros de transações em outras tabelas referenciando este tipo de transação através de constraint de chave estrangeira ENTÃO SQLCODE < 0 deve ser retornado, mensagem de erro com código SQL deve ser exibida e procedimento ABEND deve ser acionado

10. DADO qualquer operação SQL QUANDO ocorre erro de acesso ao banco de dados (problemas de conexão, permissões insuficientes) ENTÃO SQLCODE < 0 deve ser retornado, mensagem de erro contendo o código SQL deve ser exibida e procedimento ABEND deve ser acionado

11. DADO o programa em execução QUANDO estruturas de dados DCLGEN são utilizadas ENTÃO os campos DCL-TR-TYPE (PIC X(2)), DCL-TR-DESCRIPTION-LEN (PIC S9(4) USAGE COMP) e DCL-TR-DESCRIPTION-TEXT (PIC X(50)) devem estar corretamente mapeados para a tabela CARDDEMO.TRANSACTION_TYPE

12. DADO o programa em execução QUANDO estruturas de dados DCLGEN para categoria são utilizadas ENTÃO os campos TRC_TYPE_CODE (PIC X(2)), TRC_TYPE_CATEGORY (PIC X(4)) e TRC_CAT_DATA (VARCHAR(50)) devem estar corretamente mapeados para a tabela CARDDEMO.TRANSACTION_TYPE_CATEGORY

13. DADO o job JCL 'TRANTYPE.jcl' em execução QUANDO o arquivo de tipo de transação é atualizado ENTÃO todos os tipos de transação suportados devem ser sincronizados, cada tipo deve ter uma categoria associada válida, códigos de tipo devem ser únicos e o job deve validar integridade referencial com TCATBALF.jcl

14. DADO múltiplos registros no arquivo de entrada QUANDO o processamento é executado ENTÃO cada registro deve ser validado e roteado para a operação apropriada (inserção, atualização, exclusão ou ignorado) de forma sequencial e consistente

15. DADO um registro de tipo de transação QUANDO validações são aplicadas ENTÃO TR_TYPE não pode estar vazio, TR_DESCRIPTION não pode estar vazio, TR_TYPE deve ter exatamente 2 caracteres e TR_DESCRIPTION não pode exceder 50 caracteres
 
 


## Cenários de Teste

1. Verificar que uma inserção bem-sucedida com TR_TYPE='01' e TR_DESCRIPTION='Compra em Loja' cria um novo registro na tabela CARDDEMO.TRANSACTION_TYPE e retorna SQLCODE = 0

2. Verificar que uma atualização bem-sucedida com TR_TYPE='01' alterando TR_DESCRIPTION para 'Compra Online' modifica apenas o registro com esse código específico e retorna SQLCODE = 0

3. Verificar que uma exclusão bem-sucedida com TR_TYPE='01' remove permanentemente esse tipo do sistema e retorna SQLCODE = 0 com mensagem 'RECORD DELETED SUCCESSFULLY'

4. Verificar que uma tentativa de inserção com TR_TYPE='01' quando este código já existe retorna SQLCODE < 0 e aciona ABEND

5. Verificar que uma tentativa de atualização com TR_TYPE='99' quando nenhum registro existe retorna SQLCODE = +100 com erro 'No records found' e aciona ABEND

6. Verificar que uma tentativa de exclusão com TR_TYPE='99' quando nenhum registro existe retorna SQLCODE = +100 com erro 'No records found' e aciona ABEND

7. Verificar que um registro com INPUT-REC-TYPE='*' é tratado como comentário e ignorado no processamento

8. Verificar que um registro com INPUT-REC-TYPE='X' (inválido) gera erro 'ERROR: TYPE NOT VALID', aciona ABEND com código de retorno 4 e encerra o programa

9. Verificar que um arquivo contendo registros com INPUT-REC-TYPE='A', 'U', 'D' e '*' processa inserção, atualização, exclusão e ignora comentários respectivamente

10. Verificar que uma tentativa de exclusão de tipo de transação referenciado por constraint de chave estrangeira retorna SQLCODE < 0 e aciona ABEND

11. Verificar que erro de conexão ao banco de dados retorna SQLCODE < 0, exibe mensagem de erro com código SQL e aciona ABEND

12. Verificar que erro de permissão insuficiente ao banco de dados retorna SQLCODE < 0, exibe mensagem de erro com código SQL e aciona ABEND

13. Verificar que a estrutura DCLGEN para TRANSACTION_TYPE mapeia corretamente os campos DCL-TR-TYPE, DCL-TR-DESCRIPTION-LEN e DCL-TR-DESCRIPTION-TEXT

14. Verificar que a estrutura DCLGEN para TRANSACTION_TYPE_CATEGORY mapeia corretamente os campos TRC_TYPE_CODE, TRC_TYPE_CATEGORY e TRC_CAT_DATA

15. Verificar que o job JCL 'TRANTYPE.jcl' sincroniza tipos de transação como 'Autorização', 'Reversão', 'Ajuste' e 'Reembolso' com suas propriedades

16. Verificar que o job JCL 'TRANTYPE.jcl' valida que cada tipo de transação tem uma categoria associada válida

17. Verificar que o job JCL 'TRANTYPE.jcl' valida que códigos de tipo de transação são únicos

18. Verificar que o job JCL 'TRANTYPE.jcl' depende de TCATBALF.jcl para validação de categorias

19. Verificar que descrição com menos de 50 caracteres é processada corretamente com DCL-TR-DESCRIPTION-LEN armazenando o comprimento real

20. Verificar que descrição com exatamente 50 caracteres é processada corretamente sem truncamento

21. Verificar que descrição vazia é rejeitada por validação de campo obrigatório

22. Verificar que TR_TYPE com menos de 2 caracteres é rejeitado por validação de comprimento fixo

23. Verificar que TR_TYPE com mais de 2 caracteres é rejeitado por validação de comprimento fixo

24. Verificar que múltiplos registros de operação são processados sequencialmente sem interferência entre eles

25. Verificar que após ABEND, o programa encerra corretamente e não continua processando registros subsequentes

26. Verificar que mensagens de confirmação e erro são exibidas com informações suficientes para auditoria e troubleshooting
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Sistema"]
    InputFile["Arquivo de Entrada<br/>Registros de Operação"]
    
    Admin -->|Submete| InputFile
    InputFile -->|Processa| Parser["Parser de Registros<br/>Validação de Tipo de Operação"]
    
    Parser -->|Tipo: A, U, D| Validator["Validador de Dados<br/>TR_TYPE e TR_DESCRIPTION"]
    Parser -->|Tipo: *| Comment["Tratamento de Comentário<br/>Ignorar Registro"]
    Parser -->|Tipo: Inválido| ErrorHandler["Gerenciador de Erros<br/>ERROR: TYPE NOT VALID"]
    
    Validator -->|Válido| Router["Roteador de Operações<br/>A/U/D"]
    Validator -->|Inválido| ErrorHandler
    
    Router -->|Operação A| Insert["Inserção<br/>INSERT INTO TRANSACTION_TYPE"]
    Router -->|Operação U| Update["Atualização<br/>UPDATE TRANSACTION_TYPE"]
    Router -->|Operação D| Delete["Exclusão<br/>DELETE FROM TRANSACTION_TYPE"]
    
    Insert --> DBAccess["Camada de Acesso<br/>ao Banco de Dados"]
    Update --> DBAccess
    Delete --> DBAccess
    
    DBAccess -->|Executa| TransactionDB["Banco de Dados<br/>CARDDEMO.TRANSACTION_TYPE"]
    DBAccess -->|Valida FK| CategoryDB["Banco de Dados<br/>CARDDEMO.TRANSACTION_TYPE_CATEGORY"]
    
    TransactionDB -->|SQLCODE = 0| Success["Sucesso<br/>Mensagem de Confirmação"]
    TransactionDB -->|SQLCODE < 0| DBError["Erro de Banco de Dados<br/>Violação de Constraint"]
    TransactionDB -->|SQLCODE = +100| NotFound["Registro Não Encontrado<br/>No records found"]
    
    CategoryDB -->|FK Violada| FKError["Erro de Integridade<br/>Referencial"]
    
    DBError --> ErrorHandler
    NotFound --> ErrorHandler
    FKError --> ErrorHandler
    
    ErrorHandler -->|ABEND| Abort["Procedimento ABEND<br/>Código de Retorno"]
    Success -->|Próximo Registro| Parser
    Comment -->|Próximo Registro| Parser
    
    Abort -->|Encerramento| End["Fim do Processamento"]
    Success -->|Fim do Arquivo| End
    
    End -->|Relatório| Report["Relatório de Execução<br/>Auditoria e Status"]
    
    style Admin fill:#e1f5ff
    style InputFile fill:#fff3e0
    style Parser fill:#f3e5f5
    style Validator fill:#f3e5f5
    style Router fill:#f3e5f5
    style Insert fill:#e8f5e9
    style Update fill:#e8f5e9
    style Delete fill:#e8f5e9
    style DBAccess fill:#fce4ec
    style TransactionDB fill:#ffe0b2
    style CategoryDB fill:#ffe0b2
    style Success fill:#c8e6c9
    style ErrorHandler fill:#ffcdd2
    style Abort fill:#ef5350
    style End fill:#b3e5fc
    style Report fill:#fff9c4
```
 


## Subtarefas

### Inserção de Novo Tipo de Transação no Banco de Dados

Esta subtarefa executa a inserção de um novo registro de tipo de transação na tabela CARDDEMO.TRANSACTION_TYPE quando o tipo de operação é 'A' (Add). O comando SQL INSERT insere dois campos: TR_TYPE (recebe o valor de INPUT-REC-NUMBER, um código de 2 caracteres que identifica unicamente o tipo de transação) e TR_DESCRIPTION (recebe o valor de INPUT-REC-DESC, uma descrição de até 50 caracteres do tipo de transação). Após a execução, o SQLCODE é avaliado: se SQLCODE = 0, a inserção foi bem-sucedida e uma mensagem de confirmação é exibida; se SQLCODE < 0, indica um erro de acesso ao banco de dados (como violação de constraint de chave primária, se TR_TYPE já existe, ou problemas de conexão), resultando em uma mensagem de erro contendo o código SQL e acionamento do procedimento de encerramento (ABEND). Exemplo: inserir tipo de transação com TR_TYPE='01' e TR_DESCRIPTION='Compra em Loja' cria um novo registro na tabela.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBTUPDT" class="badge">COBTUPDT</a>
</div>
 

### Atualização de Tipo de Transação Existente no Banco de Dados

Esta subtarefa executa a atualização de um registro de tipo de transação existente na tabela CARDDEMO.TRANSACTION_TYPE quando o tipo de operação é 'U' (Update). O comando SQL UPDATE modifica o campo TR_DESCRIPTION baseado no critério WHERE TR_TYPE = INPUT-REC-NUMBER, onde INPUT-REC-NUMBER é o código de 2 caracteres que identifica o tipo de transação a ser atualizado. O novo valor de descrição é fornecido por INPUT-REC-DESC (até 50 caracteres). O tratamento de SQLCODE após a execução segue três cenários: (1) SQLCODE = 0 indica sucesso na atualização e exibe mensagem de confirmação; (2) SQLCODE = +100 indica que nenhum registro foi encontrado com o TR_TYPE especificado, gerando erro 'No records found' e acionando ABEND; (3) SQLCODE < 0 indica erro de acesso ao banco de dados (problemas de conexão, permissões insuficientes, etc.), exibindo mensagem de erro com o código SQL e acionando ABEND. Exemplo: atualizar tipo de transação com TR_TYPE='01' para nova descrição 'Compra Online' modifica apenas o registro com esse código específico.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBTUPDT" class="badge">COBTUPDT</a>
</div>
 

### Exclusão de Tipo de Transação do Banco de Dados

Esta subtarefa executa a exclusão de um registro de tipo de transação da tabela CARDDEMO.TRANSACTION_TYPE quando o tipo de operação é 'D' (Delete). O comando SQL DELETE remove o registro onde TR_TYPE = INPUT-REC-NUMBER, sendo INPUT-REC-NUMBER o código de 2 caracteres que identifica unicamente o tipo de transação a ser removido. O tratamento de SQLCODE após a execução segue três cenários: (1) SQLCODE = 0 indica sucesso na exclusão e exibe mensagem de confirmação 'RECORD DELETED SUCCESSFULLY'; (2) SQLCODE = +100 indica que nenhum registro foi encontrado com o TR_TYPE especificado, gerando erro 'No records found' e acionando ABEND; (3) SQLCODE < 0 indica erro de acesso ao banco de dados (problemas de conexão, permissões insuficientes, constraints de chave estrangeira se existem transações referenciando este tipo, etc.), exibindo mensagem de erro com o código SQL e acionando ABEND. Importante: a exclusão pode falhar se existem registros de transações (em outras tabelas) que referenciam este tipo de transação através de constraint de chave estrangeira. Exemplo: deletar tipo de transação com TR_TYPE='01' remove permanentemente esse tipo do sistema.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBTUPDT" class="badge">COBTUPDT</a>
</div>
 

### Validação e Roteamento de Operações de Tipos de Transação

Esta subtarefa valida o tipo de operação especificado em INPUT-REC-TYPE e roteia o processamento para a operação apropriada. O programa utiliza uma estrutura EVALUATE para validar o primeiro caractere do campo INPUT-REC-TYPE: (1) 'A' roteia para inserção (10031-INSERT-DB); (2) 'U' roteia para atualização (10032-UPDATE-DB); (3) 'D' roteia para exclusão (10033-DELETE-DB); (4) '*' é tratado como linha de comentário e ignorado; (5) qualquer outro valor gera erro 'ERROR: TYPE NOT VALID' e aciona o procedimento ABEND com código de retorno 4. A validação ocorre para cada registro lido do arquivo de entrada. Exemplo: um arquivo contendo registros com INPUT-REC-TYPE='A', 'U', 'D' e '*' processará inserção, atualização, exclusão e ignorará comentários respectivamente. Registros com INPUT-REC-TYPE='X' ou qualquer outro caractere inválido resultarão em erro e encerramento do programa.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBTUPDT" class="badge">COBTUPDT</a>
</div>
 

### Definição de Estrutura de Dados para Categoria de Tipo de Transação

Este subtask implementa a declaração COBOL (DCLGEN) para a tabela de banco de dados CARDDEMO.TRANSACTION_TYPE_CATEGORY, que mapeia a estrutura de dados SQL para variáveis COBOL. A estrutura define três campos principais: (1) TRC_TYPE_CODE (PIC X(2)) - código de tipo de transação com 2 caracteres alfanuméricos, obrigatório (NOT NULL); (2) TRC_TYPE_CATEGORY (PIC X(4)) - categoria do tipo de transação com 4 caracteres alfanuméricos, obrigatório (NOT NULL); (3) TRC_CAT_DATA (VARCHAR(50)) - dados descritivos da categoria com até 50 caracteres de comprimento variável, obrigatório (NOT NULL). A declaração inclui um campo de controle DCL-TRC-CAT-DATA-LEN (PIC S9(4) USAGE COMP) que armazena o comprimento real da string VARCHAR em formato numérico comprimido, permitindo manipulação eficiente de dados de tamanho variável. Regras de negócio: todos os três campos são obrigatórios, garantindo integridade referencial; o código de tipo é limitado a 2 caracteres, padronizando a identificação de transações; a categoria é limitada a 4 caracteres, facilitando classificação e agrupamento; os dados descritivos permitem até 50 caracteres para documentação flexível. Validações: o componente não implementa validação direta, mas fornece a estrutura para que programas COBOL validem: (a) se TRC_TYPE_CODE não está vazio; (b) se TRC_TYPE_CATEGORY não está vazio; (c) se TRC_CAT-DATA-TEXT não excede 50 caracteres. Tratamento de erros: erros de acesso ao banco de dados (SQLCODE) devem ser verificados pelo programa chamador após operações SQL usando esta declaração. Dependências: este componente depende da tabela CARDDEMO.TRANSACTION_TYPE_CATEGORY no banco de dados DB2/mainframe; é utilizado por programas COBOL que executam operações FETCH, INSERT, UPDATE ou DELETE nesta tabela; integra-se com o sistema de processamento de transações que necessita classificar e categorizar tipos de transações para relatórios e análises.
 

#### Referências
<div class="badges">
  <a href="/CODE/DCLTRCAT.dcl" class="badge">DCLTRCAT.dcl</a>
</div>
 

### Definição de Estrutura de Dados para Tipos de Transação

Esta subtarefa implementa a declaração COBOL (DCLGEN) que define a estrutura de dados para a tabela CARDDEMO.TRANSACTION_TYPE do banco de dados. A estrutura mapeia os campos da tabela de banco de dados para variáveis COBOL utilizáveis em programas mainframe.

Campos Definidos:
1. DCL-TR-TYPE (PIC X(2)): Campo de chave primária que armazena o código do tipo de transação com exatamente 2 caracteres alfanuméricos. Exemplos de valores: 'PU' (Purchase/Compra), 'PA' (Payment/Pagamento), 'FE' (Fee/Taxa), 'CR' (Credit/Crédito), 'DB' (Debit/Débito).

2. DCL-TR-DESCRIPTION (VARCHAR com comprimento máximo de 50 caracteres): Campo que armazena a descrição textual do tipo de transação. Inclui dois componentes:
   - DCL-TR-DESCRIPTION-LEN (PIC S9(4) USAGE COMP): Variável numérica com sinal de 4 dígitos que armazena dinamicamente o comprimento real da string de descrição (0 a 50 caracteres).
   - DCL-TR-DESCRIPTION-TEXT (PIC X(50)): Buffer de 50 caracteres que armazena o texto da descrição.

Regras de Negócio:
- O campo TR_TYPE é obrigatório (NOT NULL) e serve como identificador único para cada tipo de transação.
- O campo TR_DESCRIPTION é obrigatório (NOT NULL) e deve conter uma descrição legível do tipo de transação.
- A estrutura suporta até 2 colunas conforme documentado.

Validação e Restrições:
- TR_TYPE deve ter exatamente 2 caracteres (validação de comprimento fixo).
- TR_DESCRIPTION não pode exceder 50 caracteres (validação de comprimento máximo).
- Ambos os campos não podem ser nulos, exigindo preenchimento obrigatório.

Tratamento de Casos Extremos:
- Descrições com menos de 50 caracteres: O campo DCL-TR-DESCRIPTION-LEN armazena o comprimento real, permitindo processamento eficiente de strings de tamanho variável.
- Descrições vazias: Embora o banco de dados não permita NULL, a estrutura COBOL suporta strings vazias através do mecanismo de comprimento variável.

Dependências:
- Esta declaração depende da tabela CARDDEMO.TRANSACTION_TYPE no banco de dados DB2.
- É utilizada por programas COBOL que precisam executar operações EXEC SQL (SELECT, INSERT, UPDATE, DELETE) contra a tabela de tipos de transação.
- Suporta operações de processamento em lote e consultas interativas de tipos de transação.

Mecanismo de Integração:
- Gerada através do comando DCLGEN (Declaration Generator) do DB2, garantindo sincronização automática entre a definição de tabela SQL e a estrutura COBOL.
- Permite que programas COBOL acessem dados de tipos de transação com type-safety e validação de esquema em tempo de compilação.
 

#### Referências
<div class="badges">
  <a href="/CODE/DCLTRTYP.dcl" class="badge">DCLTRTYP.dcl</a>
</div>
 

### Atualização do Arquivo de Tipo de Transação

Subtarefa que executa o job JCL 'TRANTYPE.jcl' para atualizar o arquivo de tipo de transação no mainframe. Este arquivo define os tipos de transação disponíveis no sistema (por exemplo, 'Autorização', 'Reversão', 'Ajuste', 'Reembolso') e suas propriedades como código de tipo, descrição, regras de processamento, códigos de resposta válidos e outras configurações. O job sincroniza as definições de tipo com configurações atualizadas. O arquivo é essencial para roteamento de transações e aplicação de lógica de processamento específica por tipo. A subtarefa depende do fechamento prévio de arquivos CICS. Mudanças neste arquivo afetam como diferentes tipos de transação são processados e validados.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Atualização de Tipos de Transação

Executa o job JCL 'TRANTYPE.jcl' para atualizar o arquivo mestre de tipos de transação. Este job sincroniza a definição de todos os tipos de transação suportados pelo sistema (por exemplo: compra no débito, compra no crédito, saque, transferência, pagamento, juros, taxa). O job valida que cada tipo de transação tem uma categoria associada e que os códigos de tipo são únicos. Dependências: Depende de TCATBALF.jcl pois os tipos de transação devem estar associados a categorias válidas.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 
 
 