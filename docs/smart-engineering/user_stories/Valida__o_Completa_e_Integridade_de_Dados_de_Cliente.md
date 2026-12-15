# Validação Completa e Integridade de Dados de Cliente

## História de Usuário
Como um analista de qualidade de dados, eu quero validar e garantir a integridade de todos os dados de clientes no sistema, para que os registros sejam confiáveis, completos e estejam em conformidade com as regras de negócio estabelecidas.


## Critérios de Aceitação

1. DADO um novo cliente sendo registrado no sistema QUANDO os dados são submetidos ENTÃO o sistema valida que o customer ID é único e não existe duplicação no dataset

2. DADO um formulário de cliente QUANDO campos obrigatórios (nome, endereço) estão vazios ENTÃO o sistema rejeita o registro com mensagem de erro descritiva indicando qual campo é obrigatório

3. DADO dados de contato de um cliente QUANDO o telefone contém caracteres inválidos (diferentes de dígitos e caracteres de formatação válidos) ENTÃO o sistema rejeita com mensagem indicando o formato esperado

4. DADO um email de cliente QUANDO o email não contém o símbolo @ ENTÃO o sistema rejeita o registro com mensagem de erro específica

5. DADO uma data de nascimento informada QUANDO o cliente tem idade inferior a 18 anos ENTÃO o sistema rejeita o registro com mensagem indicando a idade mínima legal

6. DADO um status de conta sendo atribuído QUANDO o valor não está no conjunto pré-definido (ATIVO, INATIVO, SUSPENSO, ENCERRADO) ENTÃO o sistema rejeita com mensagem listando valores válidos

7. DADO dados de cliente armazenados ou transmitidos QUANDO o checksum ou hash é calculado ENTÃO o sistema detecta qualquer corrupção de dados e alerta sobre integridade comprometida

8. DADO um cliente com cartões associados QUANDO os cartões não existem no dataset de cartões ENTÃO o sistema rejeita o relacionamento com mensagem de erro indicando inconsistência

9. DADO um cliente QUANDO tenta associar mais cartões do que o limite máximo permitido (X cartões) ENTÃO o sistema rejeita a operação com mensagem indicando limite atingido

10. DADO um limite de crédito sendo definido QUANDO o valor é negativo ou excede o limite máximo do sistema ENTÃO o sistema rejeita com mensagem indicando intervalo válido

11. DADO um nome de cliente muito longo (excedendo limite de caracteres) QUANDO o sistema processa o registro ENTÃO o sistema trunca ou rejeita o nome com mensagem clara sobre o limite

12. DADO um cliente com múltiplos endereços QUANDO os dados são armazenados ENTÃO o sistema permite endereço principal e secundário com clara distinção entre eles

13. DADO qualquer validação falhando QUANDO o sistema rejeita o registro ENTÃO a mensagem de erro é descritiva, indicando exatamente qual campo falhou e por qual motivo

14. DADO um cliente sendo criado ou atualizado QUANDO todas as validações são executadas ENTÃO o sistema aplica todas as regras de negócio definidas pela área de Conformidade
 
 


## Cenários de Teste

1. Verificar que o sistema rejeita um novo cliente quando o customer ID já existe no dataset

2. Confirmar que o sistema rejeita registro quando campo 'nome' está vazio com mensagem 'Campo obrigatório: nome'

3. Confirmar que o sistema rejeita registro quando campo 'endereço' está vazio com mensagem 'Campo obrigatório: endereço'

4. Validar que telefone com caracteres especiais inválidos (ex: @, #, %) é rejeitado com mensagem de formato

5. Validar que telefone com apenas dígitos e formatação válida (ex: (11) 98765-4321) é aceito

6. Validar que email sem símbolo @ é rejeitado com mensagem específica

7. Validar que email com símbolo @ (ex: cliente@empresa.com) é aceito

8. Verificar que cliente com 17 anos é rejeitado com mensagem de idade mínima de 18 anos

9. Verificar que cliente com 18 anos é aceito

10. Validar que status 'ATIVO' é aceito

11. Validar que status 'INATIVO' é aceito

12. Validar que status 'SUSPENSO' é aceito

13. Validar que status 'ENCERRADO' é aceito

14. Validar que status 'BLOQUEADO' é rejeitado com lista de valores válidos

15. Confirmar que checksum/hash detecta corrupção quando dados são alterados durante transmissão

16. Confirmar que checksum/hash valida integridade quando dados não foram alterados

17. Validar que cliente com cartão associado que não existe no dataset de cartões é rejeitado

18. Validar que cliente com cartão associado que existe no dataset de cartões é aceito

19. Validar que cliente não pode ter mais de X cartões simultâneos (rejeita ao tentar adicionar cartão X+1)

20. Validar que cliente pode ter até X cartões simultâneos

21. Validar que limite de crédito negativo é rejeitado com mensagem de valor positivo obrigatório

22. Validar que limite de crédito zero é rejeitado

23. Validar que limite de crédito acima do máximo do sistema é rejeitado com mensagem de limite máximo

24. Validar que limite de crédito dentro do intervalo válido é aceito

25. Confirmar que nome com 500 caracteres é truncado ou rejeitado com mensagem de limite

26. Confirmar que nome com comprimento válido é aceito

27. Validar que múltiplos endereços são armazenados com distinção clara entre principal e secundário

28. Validar que endereço principal é identificável e diferente do secundário

29. Verificar que mensagem de erro para validação falhada especifica o campo e o motivo da falha

30. Verificar que mensagem de erro não é genérica ou ambígua

31. Validar que todas as regras de negócio de Conformidade são aplicadas durante criação de cliente

32. Validar que todas as regras de negócio de Conformidade são aplicadas durante atualização de cliente

33. Confirmar que validação de integridade de dados funciona em cenário de lote (múltiplos clientes)

34. Confirmar que validação de integridade de dados funciona em cenário individual (um cliente)
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Qualidade de Dados"] -->|Submete Dados| B["Interface de Registro de Cliente"]
    
    B -->|Dados do Cliente| C["Motor de Validação"]
    
    C -->|Valida| D["Validador de Campos Obrigatórios"]
    C -->|Valida| E["Validador de Formato"]
    C -->|Valida| F["Validador de Regras de Negócio"]
    C -->|Valida| G["Validador de Integridade de Dados"]
    
    D -->|Verifica Nome, Endereço| D1["Repositório de Clientes"]
    E -->|Verifica Email, Telefone, Data| E1["Regras de Formato"]
    F -->|Verifica Idade, Status, Limite Crédito| F1["Regras de Conformidade"]
    G -->|Calcula Checksum/Hash| G1["Detector de Corrupção"]
    
    C -->|Valida Relacionamentos| H["Validador de Integridade Referencial"]
    H -->|Verifica Cartões, Endereços| H1["Repositório de Cartões"]
    H -->|Verifica Limites| H2["Repositório de Configurações"]
    
    D1 -->|Consulta| I["Base de Dados de Clientes"]
    H1 -->|Consulta| I
    H2 -->|Consulta| I
    
    C -->|Resultado da Validação| J{Todas as Validações Passaram?}
    
    J -->|Sim| K["Armazenar Dados do Cliente"]
    J -->|Não| L["Gerar Mensagem de Erro Descritiva"]
    
    K -->|Registra| I
    K -->|Calcula Hash| M["Armazenar Checksum/Hash"]
    M -->|Registra| I
    
    L -->|Retorna Erro| B
    K -->|Sucesso| B
    
    B -->|Feedback ao Usuário| A
    
    style A fill:#e1f5ff
    style C fill:#fff3e0
    style J fill:#f3e5f5
    style K fill:#e8f5e9
    style L fill:#ffebee
    style I fill:#fce4ec
```
 


## Subtarefas

### Validação e Integridade de Dados de Cliente

Este subtask implementa regras de validação para garantir qualidade e integridade dos dados de clientes. Valida que customer ID é único e não duplicado no dataset. Verifica que campos obrigatórios (nome, endereço) não estão vazios. Valida formato de dados de contato (telefone deve conter apenas dígitos e caracteres de formatação válidos, email deve conter símbolo @). Implementa validação de data de nascimento, garantindo que cliente tem idade mínima legal (por exemplo, 18 anos). Valida que status de conta está em conjunto pré-definido de valores válidos (ATIVO, INATIVO, SUSPENSO, ENCERRADO). Implementa checksum ou hash para detectar corrupção de dados durante transmissão ou armazenamento. Valida relacionamentos entre dados (por exemplo, se cliente tem cartões associados, estes devem existir no dataset de cartões). Implementa regras de negócio como: cliente não pode ter mais de X cartões simultâneos, limite de crédito deve ser positivo e não exceder limite máximo do sistema. Trata edge cases como clientes com nomes muito longos (trunca ou rejeita), clientes com múltiplos endereços (armazena endereço principal e secundário). Implementa mecanismo de rejeição com mensagens de erro descritivas indicando qual campo falhou validação e por quê. Dependências incluem tabelas de referência para valores válidos e regras de negócio definidas pela área de Conformidade.
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.CUSTDATA.PS" class="badge">AWS.M2.CARDDEMO.CUSTDATA.PS</a>
</div>
 
 
 