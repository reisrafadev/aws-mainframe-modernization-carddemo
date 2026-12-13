# Consulta, Classificação e Análise de Transações por Categoria

## História de Usuário
Como um analista de negócios, eu quero consultar, classificar e gerar relatórios de transações agrupadas por categoria, para que eu possa analisar padrões de gasto, distribuição de transações e métricas de negócio por tipo de categoria.


## Critérios de Aceitação

1. DADO um período válido de consulta (data_início ≤ data_fim) QUANDO o usuário solicita um relatório de transações por categoria ENTÃO o sistema retorna todas as transações classificadas corretamente por categoria dentro do período especificado

2. DADO um conjunto de transações em um período QUANDO o sistema processa a consulta ENTÃO cada transação é associada a exatamente uma categoria ativa do dataset TRANCATG.PS

3. DADO transações agrupadas por categoria QUANDO o sistema calcula métricas ENTÃO o Total de Transações por Categoria é calculado como COUNT(transações WHERE categoria_id = X)

4. DADO transações agrupadas por categoria QUANDO o sistema calcula métricas ENTÃO o Valor Total por Categoria é calculado como SUM(valor_transação WHERE categoria_id = X)

5. DADO um Valor Total por Categoria e Valor Total Geral QUANDO o sistema calcula distribuição ENTÃO o Percentual de Distribuição é calculado como (Valor Total Categoria / Valor Total Geral) × 100

6. DADO um Valor Total por Categoria e Total de Transações QUANDO o sistema calcula ticket médio ENTÃO o Ticket Médio por Categoria é calculado como Valor Total Categoria / Total de Transações

7. DADO um Total de Transações e número de dias no período QUANDO o sistema calcula frequência ENTÃO a Frequência de Transações é calculada como Total de Transações / Dias no Período

8. DADO um período de consulta inválido (data_início > data_fim) QUANDO o usuário submete a consulta ENTÃO o sistema retorna erro de validação sem processar a requisição

9. DADO uma consulta com filtro de categoria QUANDO o código de categoria não existe no dataset ENTÃO o sistema reporta aviso em log de auditoria e não inclui a categoria no resultado

10. DADO uma consulta que retornaria mais de 10.000 registros QUANDO o sistema processa a requisição ENTÃO o sistema aplica paginação e retorna os resultados em lotes

11. DADO uma consulta de longa duração QUANDO o sistema detecta timeout ENTÃO o mecanismo de paginação é acionado automaticamente

12. DADO categorias ativas e inativas no dataset QUANDO o usuário solicita um relatório padrão ENTÃO apenas categorias ativas são incluídas nos resultados

13. DADO uma categoria que foi modificada QUANDO transações anteriormente classificadas nesta categoria são consultadas ENTÃO as transações podem ser reclassificadas conforme as regras de roteamento atualizadas

14. DADO categorias com regras de roteamento especiais QUANDO transações são processadas ENTÃO o sistema aplica o processamento especial definido nas regras de roteamento

15. DADO dados inconsistentes detectados durante a consulta QUANDO o sistema identifica a inconsistência ENTÃO a situação é reportada em log de auditoria com detalhes do problema

16. DADO uma consulta frequente QUANDO o sistema processa a requisição ENTÃO o mecanismo de cache é utilizado para otimizar a performance

17. DADO índices secundários disponíveis QUANDO o sistema executa busca por categoria ENTÃO os índices são utilizados para melhorar a performance de busca
 
 


## Cenários de Teste

1. Verificar que transações são corretamente classificadas por categoria quando um período válido é fornecido (ex: 01/01/2024 a 31/01/2024)

2. Confirmar que o sistema rejeita consultas com período inválido (ex: data_início = 31/01/2024 e data_fim = 01/01/2024) com mensagem de erro apropriada

3. Validar que o cálculo de Total de Transações por Categoria está correto para uma categoria com 100 transações registradas

4. Validar que o cálculo de Valor Total por Categoria está correto quando a categoria COMPRA possui R$ 5.000 em transações

5. Validar que o Percentual de Distribuição é calculado corretamente (ex: categoria com R$ 5.000 de R$ 10.000 total = 50%)

6. Validar que o Ticket Médio por Categoria é calculado corretamente (ex: COMPRA com R$ 5.000 em 100 transações = R$ 50)

7. Validar que a Frequência de Transações é calculada corretamente (ex: 100 transações em 30 dias = 3,33 transações/dia)

8. Confirmar que apenas categorias ativas são incluídas em relatórios padrão quando categorias inativas existem no dataset

9. Confirmar que o sistema reporta aviso quando uma categoria filtrada não é encontrada no dataset TRANCATG.PS

10. Confirmar que o sistema aplica paginação quando uma consulta retornaria mais de 10.000 registros

11. Confirmar que o sistema ativa mecanismo de paginação automaticamente quando detecta timeout em consulta de longa duração

12. Validar que dados inconsistentes são detectados e registrados em log de auditoria com informações detalhadas

13. Validar que transações são reclassificadas corretamente quando a categoria original é modificada

14. Validar que regras de roteamento especiais de categorias são aplicadas durante o processamento de transações

15. Confirmar que o cache é utilizado para otimizar consultas frequentes com os mesmos parâmetros

16. Confirmar que índices secundários melhoram a performance de busca por categoria em grandes volumes de dados

17. Verificar que o sistema correlaciona corretamente dados do dataset de transações com metadados do dataset TRANCATG.PS

18. Verificar que resultados de relatórios podem ser formatados e distribuídos através do sistema de relatórios integrado

19. Confirmar que o sistema respeita limite máximo de 10.000 registros por consulta em todas as operações

20. Validar comportamento do sistema quando período de consulta abrange múltiplos meses com diferentes volumes de transações por categoria
 
 

 


## Subtarefas

### Consulta e Classificação de Transações por Categoria

Este subtask permite que o sistema consulte o dataset de categorias para classificar, filtrar e gerar relatórios sobre transações agrupadas por categoria. Suporta análises de padrões de gasto, distribuição de transações e métricas de negócio por tipo de categoria.

Regras de Negócio Implementadas:
- Cada transação processada deve ser associada a exatamente uma categoria
- Categorias podem ter regras de roteamento que determinam processamento especial
- Transações podem ser reclassificadas se a categoria original for modificada
- Relatórios devem consolidar dados de todas as transações dentro de um período

Cálculos e Fórmulas:
- Total de Transações por Categoria = COUNT(transações WHERE categoria_id = X)
- Valor Total por Categoria = SUM(valor_transação WHERE categoria_id = X)
- Percentual de Distribuição = (Valor Total Categoria / Valor Total Geral) × 100
  * Exemplo: Se categoria COMPRA tem R$ 5.000 de R$ 10.000 total = 50%
- Ticket Médio por Categoria = Valor Total Categoria / Total de Transações
  * Exemplo: COMPRA com R$ 5.000 em 100 transações = R$ 50 de ticket médio
- Frequência de Transações = Total de Transações / Dias no Período
  * Exemplo: 100 transações em 30 dias = 3,33 transações/dia

Validações e Restrições:
- Período de consulta deve ser válido (data_início ≤ data_fim)
- Apenas categorias ativas devem ser incluídas em relatórios padrão
- Filtros de categoria devem corresponder a códigos existentes no dataset
- Limites de resultado (ex: máximo 10.000 registros por consulta) devem ser respeitados

Tratamento de Erros:
- Consultas com período inválido retornam erro de validação
- Categorias não encontradas são reportadas com aviso (não falha crítica)
- Timeouts em consultas longas acionam mecanismo de paginação
- Dados inconsistentes são detectados e reportados em log de auditoria

Dependências:
- Depende do dataset de transações para correlação de dados
- Requer acesso ao dataset TRANCATG.PS para metadados de categorias
- Integra-se com mecanismo de cache para otimizar consultas frequentes
- Pode utilizar índices secundários para melhorar performance de busca
- Depende de sistema de relatórios para formatação e distribuição de resultados
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.TRANCATG.PS" class="badge">AWS.M2.CARDDEMO.TRANCATG.PS</a>
</div>
 
 
 