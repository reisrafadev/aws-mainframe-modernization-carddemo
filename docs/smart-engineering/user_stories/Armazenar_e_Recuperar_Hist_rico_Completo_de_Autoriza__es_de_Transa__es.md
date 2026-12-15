# Armazenar e Recuperar Histórico Completo de Autorizações de Transações

## História de Usuário
Como um analista de fraude e reconciliação de transações, eu quero armazenar e recuperar registros detalhados de todas as autorizações de cartão de crédito com validações rigorosas de dados, para que eu possa investigar transações suspeitas, conciliar operações e manter um histórico auditável de todas as tentativas de autorização.


## Critérios de Aceitação

1. DADO que uma transação de autorização é processada QUANDO o sistema persiste o registro na tabela AUTHFRDS ENTÃO o registro deve conter exatamente 26 campos com tipos de dados e comprimentos conforme especificação DCLGEN

2. DADO um novo registro de autorização QUANDO os campos CARD_NUM (16 dígitos) e AUTH_TS (timestamp) são fornecidos ENTÃO estes campos devem ser obrigatórios (NOT NULL) e formar a chave primária única do registro

3. DADO uma transação com AUTH_TYPE QUANDO o registro é armazenado ENTÃO o campo AUTH_TYPE deve aceitar valores válidos ('AUTH', 'VOID', 'RVRSL') com exatamente 4 caracteres

4. DADO um registro de autorização QUANDO o campo AUTH_FRAUD é preenchido ENTÃO deve aceitar apenas 'Y' (fraude) ou 'N' (sem fraude) com 1 caractere

5. DADO uma transação QUANDO o campo MATCH_STATUS é definido ENTÃO deve indicar se a transação foi conciliada com registros de liquidação usando 1 caractere

6. DADO um número de cartão QUANDO é armazenado no campo CARD_NUM ENTÃO deve conter exatamente 16 caracteres numéricos

7. DADO uma data de expiração de cartão QUANDO é armazenada em CARD_EXPIRY_DATE ENTÃO deve estar no formato MMYY com exatamente 4 caracteres (ex: '1225' para dezembro de 2025)

8. DADO um código de resposta de autorização QUANDO é armazenado em AUTH_RESP_CODE ENTÃO deve conter exatamente 2 caracteres (ex: '00' para aprovado, '05' para recusado)

9. DADO um valor de transação QUANDO é armazenado em TRANSACTION_AMT ENTÃO deve ser um decimal com até 10 dígitos inteiros e 2 casas decimais (máximo 9999999999.99) em formato COMP-3

10. DADO um valor aprovado QUANDO é armazenado em APPROVED_AMT ENTÃO deve seguir o mesmo formato de TRANSACTION_AMT e pode ser menor ou igual a TRANSACTION_AMT

11. DADO uma transação com APPROVED_AMT = 0 QUANDO é consultada ENTÃO deve indicar recusa total da autorização

12. DADO uma transação com APPROVED_AMT < TRANSACTION_AMT QUANDO é consultada ENTÃO deve indicar aprovação parcial (ex: limite de crédito insuficiente)

13. DADO um código de categoria de comerciante QUANDO é armazenado em MERCHANT_CATAGORY_CODE ENTÃO deve conter exatamente 4 caracteres (ex: '5411' para supermercados)

14. DADO um código de país QUANDO é armazenado em ACQR_COUNTRY_CODE ENTÃO deve conter exatamente 3 caracteres no padrão ISO (ex: 'USA', 'BRA')

15. DADO um modo de entrada de POS QUANDO é armazenado em POS_ENTRY_MODE ENTÃO deve ser um número inteiro entre 0-99 (ex: 01 para chip, 02 para contactless, 05 para e-commerce)

16. DADO um identificador de comerciante QUANDO é armazenado em MERCHANT_ID ENTÃO deve conter exatamente 15 caracteres

17. DADO um nome de comerciante QUANDO é armazenado em MERCHANT_NAME ENTÃO deve ser VARCHAR com comprimento variável até 22 caracteres com prefixo de comprimento (MERCHANT_NAME-LEN)

18. DADO um nome de comerciante QUANDO excede 22 caracteres ENTÃO o sistema deve rejeitar a inserção com erro de validação

19. DADO uma cidade de comerciante QUANDO é armazenada em MERCHANT_CITY ENTÃO deve conter exatamente 13 caracteres

20. DADO um estado de comerciante QUANDO é armazenado em MERCHANT_STATE ENTÃO deve conter exatamente 2 caracteres (ex: 'SP', 'RJ')

21. DADO um CEP de comerciante QUANDO é armazenado em MERCHANT_ZIP ENTÃO deve conter exatamente 9 caracteres

22. DADO um identificador de transação QUANDO é armazenado em TRANSACTION_ID ENTÃO deve conter exatamente 15 caracteres

23. DADO uma data de reporte de fraude QUANDO é armazenada em FRAUD_RPT_DATE ENTÃO deve estar no formato YYYY-MM-DD ou ser nula

24. DADO um registro com AUTH_FRAUD = 'Y' QUANDO FRAUD_RPT_DATE é nulo ENTÃO deve indicar fraude detectada mas ainda não reportada

25. DADO um identificador de conta QUANDO é armazenado em ACCT_ID ENTÃO deve ser um número decimal com até 11 dígitos

26. DADO um identificador de cliente QUANDO é armazenado em CUST_ID ENTÃO deve ser um número decimal com até 9 dígitos

27. DADO um registro com MATCH_STATUS = 'N' QUANDO é consultado ENTÃO deve indicar transação autorizada mas ainda não liquidada

28. DADO uma tentativa de inserção QUANDO CARD_NUM ou AUTH_TS não são fornecidos ENTÃO o sistema deve rejeitar com erro de constraint NOT NULL

29. DADO um valor de TRANSACTION_AMT ou APPROVED_AMT QUANDO excede 9(10)V9(2) ENTÃO o sistema deve rejeitar com erro de overflow

30. DADO um campo de comprimento fixo QUANDO recebe dados maiores que o permitido ENTÃO o sistema deve truncar ou rejeitar conforme política de validação

31. DADO um registro de autorização QUANDO é consultado ENTÃO deve retornar todos os 26 campos com integridade de dados mantida

32. DADO múltiplos registros de autorização QUANDO são consultados com filtros (CARD_NUM, AUTH_TS, AUTH_TYPE, AUTH_FRAUD, MATCH_STATUS) ENTÃO o sistema deve retornar apenas registros que correspondem aos critérios
 
 


## Cenários de Teste

1. Verificar que um registro de autorização com CARD_NUM válido (16 dígitos) e AUTH_TS válido é armazenado com sucesso na tabela AUTHFRDS

2. Confirmar que a tentativa de inserir um registro sem CARD_NUM resulta em erro de constraint NOT NULL

3. Confirmar que a tentativa de inserir um registro sem AUTH_TS resulta em erro de constraint NOT NULL

4. Validar que um CARD_NUM com menos de 16 dígitos é rejeitado ou truncado conforme política

5. Validar que um CARD_EXPIRY_DATE no formato MMYY (ex: '1225') é armazenado corretamente

6. Validar que um CARD_EXPIRY_DATE em formato inválido é rejeitado

7. Verificar que AUTH_TYPE aceita valores válidos ('AUTH', 'VOID', 'RVRSL') com exatamente 4 caracteres

8. Verificar que AUTH_TYPE com valor inválido é rejeitado

9. Verificar que AUTH_FRAUD com valor 'Y' marca a transação como fraude

10. Verificar que AUTH_FRAUD com valor 'N' marca a transação como sem fraude

11. Verificar que AUTH_FRAUD com valor inválido é rejeitado

12. Verificar que MATCH_STATUS com valor 'Y' indica transação conciliada

13. Verificar que MATCH_STATUS com valor 'N' indica transação não conciliada

14. Validar que AUTH_RESP_CODE com 2 caracteres (ex: '00', '05') é armazenado corretamente

15. Validar que TRANSACTION_AMT com valor 1234567890.99 é armazenado em formato COMP-3 sem perda de precisão

16. Validar que TRANSACTION_AMT com valor que excede 9999999999.99 resulta em erro de overflow

17. Validar que APPROVED_AMT = 0 indica recusa total da autorização

18. Validar que APPROVED_AMT < TRANSACTION_AMT indica aprovação parcial

19. Validar que APPROVED_AMT > TRANSACTION_AMT é rejeitado ou tratado conforme política

20. Verificar que MERCHANT_CATAGORY_CODE com 4 caracteres (ex: '5411') é armazenado corretamente

21. Verificar que ACQR_COUNTRY_CODE com 3 caracteres ISO (ex: 'BRA', 'USA') é armazenado corretamente

22. Verificar que POS_ENTRY_MODE com valor 01 (chip) é armazenado corretamente

23. Verificar que POS_ENTRY_MODE com valor 02 (contactless) é armazenado corretamente

24. Verificar que POS_ENTRY_MODE com valor 05 (e-commerce) é armazenado corretamente

25. Verificar que POS_ENTRY_MODE com valor fora do intervalo 0-99 é rejeitado

26. Verificar que MERCHANT_ID com 15 caracteres é armazenado corretamente

27. Verificar que MERCHANT_NAME com até 22 caracteres é armazenado com prefixo de comprimento

28. Verificar que MERCHANT_NAME com mais de 22 caracteres é rejeitado

29. Verificar que MERCHANT_CITY com 13 caracteres é armazenado corretamente

30. Verificar que MERCHANT_STATE com 2 caracteres (ex: 'SP', 'RJ') é armazenado corretamente

31. Verificar que MERCHANT_ZIP com 9 caracteres é armazenado corretamente

32. Verificar que TRANSACTION_ID com 15 caracteres é armazenado corretamente

33. Verificar que FRAUD_RPT_DATE no formato YYYY-MM-DD é armazenado corretamente

34. Verificar que um registro com AUTH_FRAUD = 'Y' e FRAUD_RPT_DATE nulo indica fraude detectada mas não reportada

35. Verificar que ACCT_ID com até 11 dígitos é armazenado corretamente

36. Verificar que CUST_ID com até 9 dígitos é armazenado corretamente

37. Confirmar que a combinação única de CARD_NUM + AUTH_TS previne duplicatas

38. Confirmar que a tentativa de inserir dois registros com mesma combinação CARD_NUM + AUTH_TS resulta em erro de constraint de chave primária

39. Validar que um registro com MATCH_STATUS = 'N' pode ser consultado e atualizado posteriormente para 'Y'

40. Validar que múltiplos registros para o mesmo CARD_NUM com diferentes AUTH_TS são armazenados e recuperados corretamente

41. Validar que a consulta filtrando por AUTH_FRAUD = 'Y' retorna apenas transações marcadas como fraude

42. Validar que a consulta filtrando por AUTH_TYPE = 'VOID' retorna apenas transações de cancelamento

43. Validar que a consulta filtrando por MATCH_STATUS = 'N' retorna apenas transações não conciliadas

44. Validar que a recuperação de um registro específico por CARD_NUM e AUTH_TS retorna todos os 26 campos com integridade

45. Validar que campos com valores nulos (exceto CARD_NUM e AUTH_TS) são armazenados e recuperados corretamente

46. Validar que a atualização de AUTH_FRAUD de 'N' para 'Y' é permitida

47. Validar que a atualização de FRAUD_RPT_DATE quando AUTH_FRAUD = 'Y' é permitida

48. Validar que a atualização de MATCH_STATUS de 'N' para 'Y' é permitida

49. Validar que valores COMP-3 em TRANSACTION_AMT e APPROVED_AMT mantêm precisão decimal após armazenamento e recuperação

50. Validar que campos VARCHAR como MERCHANT_NAME com comprimento variável são recuperados com comprimento correto

51. Validar que a integração com sistema de processamento de autorizações popula registros corretamente

52. Validar que a integração com módulo de detecção de fraude atualiza AUTH_FRAUD e FRAUD_RPT_DATE corretamente

53. Validar que a integração com sistema de liquidação atualiza MATCH_STATUS corretamente

54. Validar que a integração com banco de dados de clientes valida CUST_ID e ACCT_ID antes de inserção

55. Validar que a integração com banco de dados de comerciantes valida MERCHANT_ID e dados do comerciante antes de inserção
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Fraude e Reconciliação"] -->|Consulta e Investiga| B["Interface de Consulta"]
    
    C["Sistema de Processamento de Autorizações"] -->|Registra Transação| D["Camada de Validação de Dados"]
    E["Módulo de Detecção de Fraude"] -->|Atualiza Status| D
    F["Sistema de Liquidação"] -->|Concilia Transação| D
    
    D -->|Valida 26 Campos| G["Regras de Negócio"]
    G -->|Chave Primária: CARD_NUM + AUTH_TS| H["Tabela AUTHFRDS"]
    G -->|Valida Tipos de Dados| H
    G -->|Valida Comprimentos| H
    G -->|Valida Formatos| H
    
    B -->|Filtra por Critérios| I["Motor de Consulta"]
    I -->|Recupera Registros| H
    
    H -->|Retorna 26 Campos| J["Histórico Auditável"]
    J -->|Exibe Dados| B
    
    B -->|Investiga Transações| K["Análise de Fraude"]
    B -->|Concilia Operações| L["Reconciliação"]
    B -->|Rastreia Tentativas| M["Auditoria"]
    
    K -->|Marca AUTH_FRAUD| N["Atualização de Status"]
    L -->|Atualiza MATCH_STATUS| N
    N -->|Persiste Mudanças| H
    
    H -->|Mantém Integridade| O["Validação de Constraints"]
    O -->|NOT NULL: CARD_NUM, AUTH_TS| H
    O -->|Chave Única| H
    O -->|Formatos COMP-3, MMYY, ISO| H
```
 


## Subtarefas

### Definição de Estrutura de Dados de Registros de Autorização

Este subtask define a estrutura DCLGEN (Data Control Language Generation) para a tabela AUTHFRDS no DB2, que armazena registros detalhados de todas as transações de autorização de cartão de crédito. A estrutura contém 26 colunas que capturam informações completas sobre cada tentativa de autorização.

Regras de Negócio Implementadas:
- Cada registro de autorização é identificado unicamente pela combinação de CARD_NUM (número do cartão de 16 dígitos) e AUTH_TS (timestamp de autorização), ambos obrigatórios (NOT NULL)
- O campo AUTH_TYPE (4 caracteres) classifica o tipo de autorização (ex: 'AUTH', 'VOID', 'RVRSL' para reversal)
- O campo AUTH_FRAUD (1 caractere) marca se a transação foi identificada como fraude ('Y' ou 'N')
- O campo MATCH_STATUS (1 caractere) indica se a transação foi conciliada com registros de liquidação

Campos de Validação e Restrições:
- CARD_NUM: Exatamente 16 caracteres, representando o número do cartão de crédito
- CARD_EXPIRY_DATE: 4 caracteres no formato MMYY (ex: '1225' para dezembro de 2025)
- AUTH_RESP_CODE: 2 caracteres representando o código de resposta da autorização (ex: '00' para aprovado, '05' para recusado)
- TRANSACTION_AMT: Valor decimal com até 10 dígitos inteiros e 2 casas decimais (ex: 1234567890.99), armazenado em COMP-3 (formato compactado)
- APPROVED_AMT: Mesmo formato que TRANSACTION_AMT, pode ser menor que TRANSACTION_AMT em caso de aprovação parcial
- MERCHANT_CATAGORY_CODE: 4 caracteres representando a categoria do comerciante (ex: '5411' para supermercados)
- ACQR_COUNTRY_CODE: 3 caracteres com código ISO do país do adquirente (ex: 'USA', 'BRA')
- POS_ENTRY_MODE: Número inteiro pequeno (0-99) indicando o modo de entrada do ponto de venda (ex: 01 para chip, 02 para contactless, 05 para e-commerce)
- MERCHANT_ID: 15 caracteres identificando unicamente o comerciante
- MERCHANT_NAME: Campo VARCHAR com comprimento variável até 22 caracteres, armazenado com prefixo de comprimento (MERCHANT_NAME-LEN)
- MERCHANT_CITY: 13 caracteres com a cidade do comerciante
- MERCHANT_STATE: 2 caracteres com a unidade federativa (ex: 'SP', 'RJ')
- MERCHANT_ZIP: 9 caracteres com o CEP do comerciante
- TRANSACTION_ID: 15 caracteres identificando unicamente a transação
- FRAUD_RPT_DATE: Data no formato YYYY-MM-DD quando a fraude foi reportada
- ACCT_ID: Número decimal de até 11 dígitos identificando a conta do cliente
- CUST_ID: Número decimal de até 9 dígitos identificando o cliente

Tratamento de Casos Extremos:
- Transações com APPROVED_AMT = 0 indicam recusas totais
- Transações com APPROVED_AMT < TRANSACTION_AMT indicam aprovações parciais (ex: limite de crédito insuficiente)
- Registros com AUTH_FRAUD = 'Y' e FRAUD_RPT_DATE nulo indicam fraudes detectadas mas ainda não reportadas
- Registros com MATCH_STATUS = 'N' indicam transações autorizadas mas ainda não liquidadas

Mecanismos de Tratamento de Erros:
- Violação de constraint NOT NULL em CARD_NUM ou AUTH_TS resultará em erro de inserção
- Valores de TRANSACTION_AMT ou APPROVED_AMT que excedem 9(10)V9(2) causarão erro de overflow
- Campos de comprimento fixo que recebem dados maiores serão truncados
- O campo MERCHANT_NAME com comprimento variável será rejeitado se exceder 22 caracteres

Dependências:
- Integração com o sistema de processamento de autorizações em tempo real que popula estes registros
- Integração com o módulo de detecção de fraude que atualiza AUTH_FRAUD e FRAUD_RPT_DATE
- Integração com o sistema de liquidação que atualiza MATCH_STATUS
- Integração com o banco de dados de clientes para validar CUST_ID e ACCT_ID
- Integração com o banco de dados de comerciantes para validar MERCHANT_ID e dados do comerciante
 

#### Referências
<div class="badges">
  <a href="/CODE/AUTHFRDS.dcl" class="badge">AUTHFRDS.dcl</a>
</div>
 
 
 