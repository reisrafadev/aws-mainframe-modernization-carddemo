# Detecção de Fraude e Validação de Limites de Transações

## História de Usuário
Como um analista de risco de fraude, eu quero que o sistema valide automaticamente cada transação contra limites estabelecidos e regras de detecção de fraude, para que transações fraudulentas ou fora dos limites sejam identificadas e bloqueadas antes de serem processadas, protegendo assim a instituição e os clientes contra perdas financeiras.


## Critérios de Aceitação

1. DADO um cliente com limite diário de R$ 50.000,00 QUANDO o cliente tenta realizar uma transação de R$ 6.000,00 após já ter utilizado R$ 45.000,00 no dia ENTÃO a transação deve ser rejeitada com mensagem de limite diário excedido

2. DADO uma transação dentro dos limites diários QUANDO o valor da transação individual excede o limite por operação (ex: R$ 10.000,00) ENTÃO a transação deve ser rejeitada

3. DADO um cliente que já realizou 20 transações em uma hora QUANDO o cliente tenta realizar a 21ª transação na mesma hora ENTÃO a transação deve ser rejeitada por limite de quantidade de transações

4. DADO uma transação em categoria de comerciante com limite específico QUANDO o valor da transação excede o limite da categoria ENTÃO a transação deve ser rejeitada

5. DADO um cliente com transação registrada em São Paulo QUANDO o sistema detecta uma segunda transação em Tóquio em menos de 30 minutos ENTÃO a transação deve ser marcada como suspeita e colocada em fila de revisão manual

6. DADO um cliente que normalmente gasta R$ 500,00 por mês QUANDO o cliente tenta realizar uma transação de R$ 50.000,00 ENTÃO o sistema deve detectar padrão anormal de gasto e colocar a transação em fila de revisão manual

7. DADO uma transação em horário incomum para o padrão do cliente QUANDO o sistema analisa o histórico de transações do cliente ENTÃO a transação deve ser marcada como suspeita e colocada em fila de revisão manual

8. DADO múltiplas tentativas de transação falhadas em sequência QUANDO o cliente tenta realizar nova transação ENTÃO o sistema deve marcar como suspeita e colocar em fila de revisão manual

9. DADO um cliente inativo ou em lista de bloqueio QUANDO o cliente tenta realizar uma transação ENTÃO a transação deve ser rejeitada imediatamente

10. DADO um cartão reportado como perdido ou roubado QUANDO o cartão é utilizado para uma transação ENTÃO a transação deve ser rejeitada

11. DADO um comerciante inválido ou em lista de bloqueio QUANDO uma transação é tentada neste comerciante ENTÃO a transação deve ser rejeitada

12. DADO uma transação suspeita identificada pelo sistema QUANDO a transação é colocada em fila de revisão manual ENTÃO o cliente deve ser notificado da tentativa de transação suspeita

13. DADO uma transação identificada como fraudulenta QUANDO a transação é rejeitada ENTÃO a transação deve ser registrada para investigação com todos os detalhes relevantes

14. O sistema deve calcular o saldo disponível utilizando a fórmula: Saldo Disponível = Limite Total - (Transações Aprovadas do Dia + Transação Atual)

15. O sistema deve consultar banco de dados de limites por cliente, tabelas de padrões de fraude, lista de comerciantes bloqueados e sistema de geolocalização para validação completa
 
 


## Cenários de Teste

1. Verificar que uma transação é rejeitada quando o saldo disponível fica negativo após cálculo do limite diário

2. Confirmar que o sistema valida corretamente transações dentro de todos os limites (diário, por operação, quantidade por hora, categoria)

3. Validar que a detecção geográfica impossível funciona comparando localização e timestamp de transações consecutivas

4. Verificar que o sistema identifica padrão anormal de gasto comparando valor da transação com histórico de gastos do cliente

5. Confirmar que transações em horários incomuns são detectadas analisando padrão histórico de horários de transação do cliente

6. Validar que múltiplas tentativas falhadas consecutivas acionam a regra de suspeita

7. Verificar que cliente inativo é bloqueado antes de qualquer validação de limite

8. Confirmar que cartão em lista de perdido/roubado é rejeitado imediatamente

9. Validar que comerciante em lista de bloqueio causa rejeição da transação

10. Verificar que cliente em lista de bloqueio é rejeitado antes de processar a transação

11. Confirmar que transações suspeitas são colocadas em fila de revisão manual com status apropriado

12. Validar que cliente recebe notificação quando transação suspeita é detectada

13. Verificar que transações fraudulentas são registradas com timestamp, valor, localização, comerciante e motivo da fraude

14. Confirmar que o sistema mantém histórico de transações aprovadas do dia para cálculo correto do saldo disponível

15. Validar que limites por categoria de comerciante são aplicados corretamente independente de outros limites

16. Verificar comportamento do sistema quando múltiplas regras de fraude são acionadas simultaneamente

17. Confirmar que o sistema trata corretamente transações no limite exato (ex: transação de exatamente R$ 10.000,00 com limite de R$ 10.000,00)

18. Validar que dados de geolocalização são precisos e atualizados para detecção de impossibilidade geográfica

19. Verificar que o sistema reseta contadores de quantidade de transações por hora corretamente

20. Confirmar que transações aprovadas do dia anterior não são contabilizadas no cálculo do saldo disponível do novo dia
 
 


## Diagrama
```mermaid
flowchart TD
    A["Cliente"] -->|Inicia Transação| B["Interface de Transação"]
    
    B -->|Dados da Transação| C["Motor de Validação de Fraude"]
    
    C -->|Consulta| D["Base de Dados de Cliente"]
    C -->|Consulta| E["Base de Dados de Limites"]
    C -->|Consulta| F["Base de Dados de Padrões"]
    C -->|Consulta| G["Sistema de Geolocalização"]
    C -->|Consulta| H["Lista de Bloqueios"]
    
    D -->|Informações do Cliente| C
    E -->|Limites Diários, por Operação, por Hora, por Categoria| C
    F -->|Histórico de Transações, Padrões de Gasto, Horários Usuais| C
    G -->|Localização Atual| C
    H -->|Clientes, Cartões, Comerciantes Bloqueados| C
    
    C -->|Aplica Regras de Validação| I["Mecanismo de Decisão"]
    
    I -->|Validação de Limites| J["Validador de Limites"]
    I -->|Detecção de Anomalias| K["Detector de Anomalias"]
    I -->|Verificação de Bloqueios| L["Verificador de Bloqueios"]
    
    J -->|Resultado| I
    K -->|Resultado| I
    L -->|Resultado| I
    
    I -->|Decisão Final| M{Transação Válida?}
    
    M -->|Aprovada| N["Processar Transação"]
    M -->|Suspeita| O["Fila de Revisão Manual"]
    M -->|Rejeitada| P["Rejeitar Transação"]
    
    N -->|Registrar| Q["Base de Dados de Transações"]
    O -->|Registrar e Notificar| Q
    O -->|Notificação| R["Sistema de Notificação"]
    P -->|Registrar para Investigação| Q
    P -->|Mensagem de Erro| B
    
    Q -->|Atualizar Histórico| D
    Q -->|Atualizar Histórico| F
    
    R -->|Alerta ao Cliente| A
    N -->|Confirmação| A
    P -->|Rejeição| A
```
 


## Subtarefas

### Validação de Limites e Controles de Fraude

Este subtask valida se cada transação respeita os limites estabelecidos e aplica regras de detecção de fraude. Limites verificados: limite diário por cliente (ex: máximo R$ 50.000,00 por dia), limite por transação (ex: máximo R$ 10.000,00 por operação), limite de quantidade de transações (ex: máximo 20 transações por hora), limite por categoria de comerciante. Fórmula de verificação: Saldo Disponível = Limite Total - (Transações Aprovadas do Dia + Transação Atual). Se Saldo Disponível < 0, transação é rejeitada. Exemplo: cliente com limite de R$ 50.000,00 já utilizou R$ 45.000,00, tenta fazer transação de R$ 6.000,00 = 50.000 - (45.000 + 6.000) = -1.000, transação rejeitada. Regras de fraude: detecção de múltiplas transações em locais geograficamente impossíveis em curto período (ex: transação em São Paulo seguida de transação em Tóquio em 30 minutos), padrão anormal de gasto (ex: cliente que normalmente gasta R$ 500/mês tenta gastar R$ 50.000), transações em horários incomuns para o cliente, múltiplas tentativas de transação falhadas em sequência. Validações: confirmação de que cliente está ativo e não está em lista de bloqueio, verificação se cartão não foi reportado como perdido/roubado, confirmação de que comerciante é válido e não está em lista de bloqueio. Tratamento de erros: transações suspeitas são colocadas em fila de revisão manual, cliente é notificado de tentativa de transação suspeita, transações fraudulentas são rejeitadas e registradas para investigação. Dependências incluem banco de dados de limites por cliente, tabelas de padrões de fraude, lista de comerciantes bloqueados, e sistema de geolocalização.
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.DALYTRAN.PS" class="badge">AWS.M2.CARDDEMO.DALYTRAN.PS</a>
</div>
 
 
 