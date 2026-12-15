# Atualização de Saldo em Tempo Real após Aprovação de Transação

## História de Usuário
Como um sistema de processamento de transações, eu quero atualizar o saldo e a posição da conta do cliente em tempo real após a aprovação de uma transação, para que o cliente tenha visibilidade imediata de seus recursos disponíveis e o banco mantenha registros precisos e auditáveis de todas as movimentações.


## Critérios de Aceitação

1. DADO um cliente com saldo anterior de R$ 10.000,00 QUANDO uma transação de débito de R$ 1.500,00 com taxa de R$ 30,00 é aprovada ENTÃO o novo saldo deve ser calculado como R$ 8.470,00 (10.000 - 1.500 - 30)

2. DADO um cliente com saldo anterior de R$ 5.000,00 QUANDO uma transação de crédito de R$ 2.000,00 com taxa de R$ 15,00 é aprovada ENTÃO o novo saldo deve ser calculado como R$ 6.985,00 (5.000 + 2.000 - 15)

3. O sistema deve validar que o novo saldo não viola restrições de conta (limite de crédito, saldo mínimo obrigatório) antes de confirmar a atualização

4. O sistema deve verificar overflow/underflow garantindo que o saldo não ultrapasse limites permitidos e não fique negativo além do limite de crédito autorizado

5. O sistema deve atualizar simultaneamente: saldo disponível (limite total menos transações pendentes), saldo bloqueado (para transações em processamento), posição de crédito rotativo (para cartões de crédito) e saldo de pontos/rewards se aplicável

6. O sistema deve implementar controle de concorrência para evitar race conditions quando múltiplas transações são processadas simultaneamente para a mesma conta

7. DADO uma falha durante a atualização de saldo QUANDO o sistema detecta erro na operação ENTÃO a transação deve ser revertida e marcada como pendente para reprocessamento

8. DADO uma inconsistência detectada entre saldo anterior e novo saldo QUANDO o sistema identifica divergência ENTÃO um alerta deve ser gerado para auditoria com detalhes da operação

9. O sistema deve manter logs de auditoria completos registrando: saldo anterior, valor da transação, taxas aplicadas, novo saldo, timestamp e identificação do usuário/sistema que originou a transação

10. O sistema deve confirmar que a atualização de saldo é persistida no banco de dados de contas com integridade transacional garantida
 
 


## Cenários de Teste

1. Verificar que o cálculo de débito está correto quando uma transação de R$ 1.500,00 com taxa de R$ 30,00 é processada em uma conta com saldo de R$ 10.000,00, resultando em R$ 8.470,00

2. Verificar que o cálculo de crédito está correto quando uma transação de R$ 2.000,00 com taxa de R$ 15,00 é processada em uma conta com saldo de R$ 5.000,00, resultando em R$ 6.985,00

3. Confirmar que a atualização é rejeitada quando o novo saldo violaria o limite de crédito negativo permitido para a conta

4. Confirmar que a atualização é rejeitada quando o novo saldo ficaria abaixo do saldo mínimo obrigatório configurado para a conta

5. Validar que o saldo disponível é recalculado corretamente subtraindo transações pendentes do limite total após a aprovação

6. Validar que o saldo bloqueado é atualizado adequadamente para transações em processamento paralelo

7. Validar que a posição de crédito rotativo é atualizada corretamente para cartões de crédito após débito ou crédito

8. Validar que o saldo de pontos/rewards é incrementado ou decrementado conforme regras de programa de fidelidade quando aplicável

9. Confirmar que race conditions são evitadas quando 10 transações simultâneas são processadas para a mesma conta, mantendo consistência de saldo

10. Confirmar que quando uma atualização falha, a transação é marcada como pendente e pode ser reprocessada sem duplicação de débito/crédito

11. Confirmar que inconsistências de saldo geram alertas de auditoria com informações completas para investigação

12. Validar que logs de auditoria registram: saldo anterior (R$ 10.000,00), valor (R$ 1.500,00), taxa (R$ 30,00), novo saldo (R$ 8.470,00), timestamp e identificação da origem

13. Validar que a persistência no banco de dados garante que o saldo atualizado está disponível imediatamente em consultas subsequentes

14. Validar que em caso de rollback transacional, o saldo retorna ao estado anterior sem deixar registros inconsistentes

15. Confirmar que o sistema mantém histórico completo de todas as alterações de saldo para auditoria e reconciliação

16. Validar comportamento quando taxa é zero (transações sem custo administrativo)

17. Validar comportamento quando valor da transação é zero (apenas cobrança de taxa)

18. Validar que múltiplas contas do mesmo cliente são atualizadas independentemente sem interferência
 
 

 


## Subtarefas

### Atualização de Saldo e Posição de Conta

Este subtask atualiza o saldo da conta do cliente e a posição geral após aprovação da transação. Fórmula: Novo Saldo = Saldo Anterior ± Valor da Transação ± Taxas. Para débito: Novo Saldo = Saldo Anterior - Valor - Taxas. Para crédito: Novo Saldo = Saldo Anterior + Valor - Taxas. Exemplo: cliente com saldo de R$ 10.000,00 faz compra de R$ 1.500,00 com taxa de R$ 30,00 = 10.000 - 1.500 - 30 = R$ 8.470,00. O subtask também atualiza: saldo disponível (limite total menos transações pendentes), saldo bloqueado (para transações em processamento), posição de crédito rotativo (para cartões de crédito), e saldo de pontos/rewards se aplicável. Validações: verificação de overflow/underflow (saldo não pode ser negativo além do limite permitido), confirmação de que atualização não viola restrições de conta, verificação de consistência entre saldo anterior e novo saldo. Tratamento de erros: se atualização falhar, transação é revertida e marcada como pendente para reprocessamento, se houver inconsistência de saldo, gera alerta para auditoria. Dependências incluem banco de dados de contas, sistema de controle de concorrência para evitar race conditions, e logs de auditoria.
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.DALYTRAN.PS" class="badge">AWS.M2.CARDDEMO.DALYTRAN.PS</a>
</div>
 
 
 