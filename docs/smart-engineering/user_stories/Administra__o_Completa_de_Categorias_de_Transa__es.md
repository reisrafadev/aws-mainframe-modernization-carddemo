# Administração Completa de Categorias de Transações

## História de Usuário
Como um administrador do sistema, eu quero gerenciar o ciclo de vida completo das categorias de transações (criar, modificar, desativar e excluir), para que eu possa manter o dataset de categorias atualizado conforme as mudanças nas políticas de negócio e requisitos operacionais.


## Critérios de Aceitação

1. DADO que sou um usuário com permissão de administrador QUANDO eu acesso o módulo de administração de categorias ENTÃO o sistema exibe a lista completa de categorias com seus status (ativo/inativo)

2. DADO que desejo criar uma nova categoria QUANDO eu submeto um formulário com código alfanumérico válido (ex: COMPRA), descrição entre 10-50 caracteres e tipo de transação válido (débito, crédito, neutro) ENTÃO a categoria é criada com sucesso e registrada na auditoria com data/hora e usuário responsável

3. DADO que o código de categoria já existe no sistema QUANDO eu tento criar uma nova categoria com o mesmo código ENTÃO o sistema rejeita a operação com mensagem de erro 'Código de categoria duplicado'

4. DADO que desejo modificar uma categoria existente QUANDO eu altero seus dados (descrição, tipo ou status) ENTÃO as mudanças são salvas, auditadas com registro de data/hora e usuário responsável, e o cache da aplicação é invalidado

5. DADO que uma categoria possui transações associadas QUANDO eu tento excluir essa categoria ENTÃO o sistema bloqueia a operação e exibe mensagem informando o número de transações dependentes

6. DADO que uma categoria não possui transações associadas QUANDO eu solicito sua exclusão ENTÃO a categoria é removida do sistema e a operação é registrada na auditoria

7. DADO que desejo desativar uma categoria sem perder seu histórico QUANDO eu altero seu status para 'inativo' ENTÃO a categoria deixa de aparecer em listas de seleção para novas transações, mas permanece disponível para consultas históricas

8. DADO que o sistema possui limite de 100 categorias ativas simultâneas QUANDO eu tento criar a 101ª categoria ativa ENTÃO o sistema rejeita a operação com mensagem 'Limite de categorias ativas atingido'

9. DADO que submeto dados malformados (código com caracteres especiais, descrição com menos de 10 caracteres, tipo inválido) QUANDO o sistema valida a entrada ENTÃO rejeita com mensagem descritiva indicando qual campo está inválido

10. DADO que uma operação de atualização falha durante a execução QUANDO o sistema detecta o erro ENTÃO a transação é revertida (rollback) e o estado anterior da categoria é restaurado

11. DADO que uma categoria foi modificada QUANDO eu consulto o histórico de auditoria ENTÃO vejo registro completo com data/hora, usuário responsável e mudanças realizadas

12. DADO que categorias foram modificadas em um nó do sistema QUANDO a sincronização é acionada ENTÃO eventos são disparados para replicação em sistemas secundários
 
 


## Cenários de Teste

1. Verificar que apenas usuários com role de administrador conseguem acessar o módulo de administração de categorias

2. Confirmar que a criação de categoria com código 'COMPRA', descrição 'Compras em estabelecimentos comerciais' e tipo 'débito' é bem-sucedida

3. Validar que a tentativa de criar categoria com código vazio é rejeitada com mensagem de erro apropriada

4. Validar que a tentativa de criar categoria com descrição contendo 9 caracteres é rejeitada

5. Validar que a tentativa de criar categoria com descrição contendo 51 caracteres é rejeitada

6. Validar que a tentativa de criar categoria com tipo 'inválido' é rejeitada

7. Confirmar que a tentativa de criar categoria com código duplicado retorna erro de chave duplicada

8. Verificar que ao modificar a descrição de uma categoria, a auditoria registra a mudança com timestamp e usuário

9. Verificar que ao modificar o status de uma categoria para 'inativo', ela não aparece mais em listas de seleção para novas transações

10. Confirmar que a tentativa de excluir uma categoria com 5 transações associadas é bloqueada com mensagem informando as dependências

11. Confirmar que a exclusão de uma categoria sem transações associadas é bem-sucedida e auditada

12. Verificar que após a exclusão de uma categoria, o cache da aplicação é invalidado

13. Validar que ao atingir o limite de 100 categorias ativas, a criação da 101ª é rejeitada

14. Verificar que uma falha de banco de dados durante atualização causa rollback e restaura o estado anterior

15. Confirmar que o histórico de auditoria mostra todas as operações (criação, modificação, exclusão) com detalhes completos

16. Verificar que eventos de sincronização são disparados após modificações em categorias

17. Validar que o código de categoria aceita apenas caracteres alfanuméricos (A-Z, 0-9)

18. Validar que o código de categoria rejeita caracteres especiais (@, #, $, etc)

19. Confirmar que múltiplas modificações consecutivas em uma categoria são todas registradas na auditoria

20. Verificar que a reativação de uma categoria inativa (alterando status para 'ativo') é permitida e auditada
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador do Sistema"]
    
    Admin -->|Acessa| UI["Interface de Administração de Categorias"]
    
    UI -->|Visualiza| ListaCat["Lista de Categorias<br/>Status: Ativo/Inativo"]
    
    UI -->|Submete Operação| Validacao["Validador de Entrada<br/>Código | Descrição | Tipo"]
    
    Validacao -->|Válido| LogicaNegocio["Lógica de Negócio<br/>Gerenciador de Categorias"]
    Validacao -->|Inválido| Erro1["Rejeição com<br/>Mensagem de Erro"]
    
    LogicaNegocio -->|Verifica| Regras["Verificador de Regras<br/>Duplicação | Limite 100<br/>Dependências"]
    
    Regras -->|Bloqueado| Erro2["Rejeição com<br/>Mensagem de Erro"]
    Regras -->|Permitido| Operacao["Operação Aprovada<br/>Criar | Modificar<br/>Desativar | Excluir"]
    
    Operacao -->|Executa| BD["Banco de Dados<br/>Categorias"]
    
    BD -->|Sucesso| Auditoria["Sistema de Auditoria<br/>Data/Hora | Usuário<br/>Operação | Mudanças"]
    
    Auditoria -->|Registra| HistoricoAudit["Histórico de Auditoria"]
    
    Operacao -->|Invalida| Cache["Gerenciador de Cache<br/>Invalidação"]
    
    Cache -->|Atualiza| Aplicacao["Cache da Aplicação"]
    
    Operacao -->|Dispara| Sincronizacao["Sistema de Sincronização<br/>Eventos"]
    
    Sincronizacao -->|Replica| SistSecundario["Sistemas Secundários"]
    
    BD -->|Erro| Rollback["Mecanismo de Rollback<br/>Restauração de Estado"]
    
    Rollback -->|Restaura| BD
    
    ListaCat -->|Consulta| HistoricoAudit
    
    Erro1 -->|Feedback| UI
    Erro2 -->|Feedback| UI
    
    style Admin fill:#e1f5ff
    style UI fill:#fff3e0
    style Validacao fill:#f3e5f5
    style LogicaNegocio fill:#e8f5e9
    style Regras fill:#e8f5e9
    style BD fill:#fce4ec
    style Auditoria fill:#f1f8e9
    style Cache fill:#ede7f6
    style Sincronizacao fill:#e0f2f1
    style Rollback fill:#ffebee
```
 


## Subtarefas

### Manutenção e Atualização de Categorias de Transações

Este subtask fornece funcionalidades para manutenção do dataset de categorias de transações, permitindo que administradores do sistema adicionem, modifiquem ou removam categorias conforme necessário para refletir mudanças nas políticas de negócio ou requisitos operacionais.

Regras de Negócio Implementadas:
- Novas categorias podem ser adicionadas apenas por usuários com permissão de administrador
- Categorias em uso (com transações associadas) podem ter restrições para exclusão
- Modificações em categorias existentes devem ser auditadas com registro de data/hora e usuário responsável
- Categorias podem ter status ativo/inativo para desativar sem perder histórico

Validações e Restrições:
- Código de categoria deve seguir padrão alfanumérico (ex: COMPRA, SAQUE, TRANSF)
- Descrição deve ter entre 10 e 50 caracteres
- Tipo de transação deve estar em lista pré-definida (débito, crédito, neutro)
- Limite de categorias ativas simultâneas pode ser definido (ex: máximo 100 categorias)

Tratamento de Erros:
- Validação de entrada rejeita dados malformados com mensagem descritiva
- Tentativas de duplicação de código retornam erro de chave duplicada
- Operações de exclusão em categorias com dependências são bloqueadas com aviso
- Falhas de atualização no dataset são revertidas (rollback) para manter consistência

Dependências:
- Requer integração com sistema de auditoria para rastreamento de mudanças
- Depende de mecanismo de controle de acesso baseado em roles/permissões
- Pode disparar eventos de sincronização para replicação em sistemas secundários
- Integra-se com cache de aplicação para invalidação de dados em memória
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.TRANCATG.PS" class="badge">AWS.M2.CARDDEMO.TRANCATG.PS</a>
</div>
 
 
 