# Transformação e Extração de Dados de Conta de Cartão de Crédito em Lote

## História de Usuário
Como um analista de processamento de dados de cartão de crédito, eu quero extrair e transformar os dados de conta em um formato estruturado e padronizado, para que os registros de saída contenham informações consistentes e validadas prontas para processamento subsequente.


## Critérios de Aceitação

1. DADO um registro de conta de entrada com todos os campos obrigatórios QUANDO o programa executa a extração de dados ENTÃO todos os campos são mapeados corretamente para o registro de saída estruturado

2. DADO um ID de conta com 11 dígitos QUANDO o registro é processado ENTÃO o ID é extraído e copiado integralmente para o registro de saída

3. DADO um status ativo representado por 1 caractere QUANDO a extração ocorre ENTÃO o status é preservado no registro de saída

4. DADO valores numéricos de saldo atual, limite de crédito e limite de crédito em dinheiro no formato S9(10)V99 QUANDO a extração é realizada ENTÃO os valores são copiados com precisão de até 10 dígitos inteiros e 2 casas decimais para o registro de saída

5. DADO datas de abertura, expiração e reemissão em formato de 10 caracteres QUANDO o processamento ocorre ENTÃO as datas de abertura e expiração são copiadas integralmente e a data de reemissão é formatada através do programa ASSEMBLER 'COBDATFT' convertendo do tipo '2' para tipo '2'

6. DADO crédito do ciclo atual em formato S9(10)V99 QUANDO a extração é executada ENTÃO o valor é copiado para o registro de saída

7. DADO débito do ciclo atual em formato COMP-3 QUANDO o valor é zero ENTÃO o programa atribui automaticamente o valor 2525.00 ao registro de saída

8. DADO débito do ciclo atual em formato COMP-3 com valor diferente de zero QUANDO a extração ocorre ENTÃO o valor original é preservado no registro de saída

9. DADO um ID do grupo com 10 caracteres QUANDO o processamento é realizado ENTÃO o ID é extraído e copiado para o registro de saída

10. DADO uma chamada ao programa externo 'COBDATFT' QUANDO a formatação de data de reemissão é necessária ENTÃO o programa é invocado com sucesso utilizando a estrutura de dados do copybook CODATECN

11. Sistema deve validar que todos os campos obrigatórios estão presentes no registro de entrada antes de processar a transformação

12. Recurso deve garantir que a precisão numérica seja mantida durante a cópia de valores monetários com 2 casas decimais
 
 


## Cenários de Teste

1. Verificar que um registro de conta com saldo atual de 5000.50 e limite de crédito de 10000.00 é extraído corretamente com os valores preservados no registro de saída

2. Confirmar que quando o débito do ciclo atual é zero, o valor 2525.00 é automaticamente atribuído ao registro de saída

3. Confirmar que quando o débito do ciclo atual possui um valor diferente de zero (ex: 1500.75), esse valor original é mantido no registro de saída sem alteração

4. Validar que a data de reemissão é formatada corretamente através da chamada ao programa 'COBDATFT' com conversão do tipo '2' para tipo '2'

5. Verificar que o ID da conta com 11 dígitos é extraído e copiado integralmente para o registro de saída

6. Confirmar que o status ativo (1 caractere) é preservado durante a transformação dos dados

7. Validar que o ID do grupo com 10 caracteres é extraído corretamente para o registro de saída

8. Verificar que valores monetários com precisão de 2 casas decimais (S9(10)V99) são mantidos sem perda de precisão durante a cópia para o registro de saída

9. Confirmar que o copybook CODATECN é utilizado corretamente na estrutura de dados de data durante a formatação

10. Validar o comportamento quando múltiplos registros de conta são processados em lote, garantindo que cada um é transformado independentemente

11. Verificar tratamento de erro quando o programa externo 'COBDATFT' não está disponível ou falha na formatação de data

12. Confirmar que registros com campos faltantes ou inválidos são identificados e tratados apropriadamente antes da transformação
 
 

 


## Subtarefas

### Extração e Formatação de Dados de Conta

Extrai campos específicos do registro de conta lido e os mapeia para um registro de saída estruturado. Os campos extraídos incluem: ID da conta (11 dígitos), status ativo (1 caractere), saldo atual (S9(10)V99 - número com sinal de até 10 dígitos inteiros e 2 decimais), limite de crédito (S9(10)V99), limite de crédito em dinheiro (S9(10)V99), data de abertura (10 caracteres), data de expiração (10 caracteres), data de reemissão (10 caracteres), crédito do ciclo atual (S9(10)V99), débito do ciclo atual (S9(10)V99 em COMP-3), e ID do grupo (10 caracteres). Exemplo: se o saldo atual é 5000.50 e o limite de crédito é 10000.00, estes valores são copiados para o registro de saída. A data de reemissão passa por formatação especial através de chamada ao programa ASSEMBLER 'COBDATFT', que converte o formato de entrada (tipo '2') para o formato de saída (tipo '2'). Regra de negócio especial: se o débito do ciclo atual for zero, o programa atribui automaticamente o valor 2525.00. Dependências: programa externo 'COBDATFT' para formatação de datas, copybook CODATECN para estrutura de dados de data.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 