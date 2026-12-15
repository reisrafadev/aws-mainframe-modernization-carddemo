# Manutenção e Sincronização do Índice de Referência Cruzada de Cartões

## História de Usuário
Como um administrador de dados de cartões de crédito, eu quero manter um índice de referência cruzada sincronizado que mapeia números de cartão para seus registros mestres, para que eu possa realizar buscas rápidas e garantir a integridade referencial dos dados de cartões no sistema CardDemo.


## Critérios de Aceitação

1. DADO que um novo cartão é criado no arquivo CARDMASTER QUANDO o cartão é registrado ENTÃO uma entrada correspondente deve ser automaticamente adicionada ao arquivo CARDXREF.PS com o número do cartão e a referência ao registro mestre

2. DADO que um cartão existe no índice CARDXREF.PS QUANDO uma busca é realizada pelo número do cartão ENTÃO o sistema deve retornar a localização do registro correspondente no arquivo principal em tempo aceitável

3. DADO que um cartão é atualizado no arquivo mestre QUANDO a atualização é concluída ENTÃO o índice CARDXREF.PS deve ser sincronizado para refletir o novo status do cartão

4. DADO que um cartão é cancelado ou inativado QUANDO a operação é processada ENTÃO o registro no índice deve ser marcado com a flag de status apropriada (inativo/cancelado)

5. DADO que um número de cartão duplicado é tentado QUANDO a validação de unicidade é executada ENTÃO o sistema deve rejeitar a operação e retornar mensagem de erro indicando duplicata

6. DADO que um número de cartão é fornecido QUANDO a validação de formato é executada ENTÃO o sistema deve aceitar apenas números com 16 dígitos em formato válido (Visa/Mastercard)

7. DADO que uma referência cruzada aponta para um registro inexistente QUANDO a validação de integridade referencial é executada ENTÃO o sistema deve detectar e reportar a referência órfã

8. DADO que uma operação de atualização em lote falha QUANDO o erro é detectado ENTÃO o sistema deve executar rollback de todas as alterações no índice para manter consistência

9. DADO que o arquivo CARDXREF.PS está desincronizado com CARDMASTER QUANDO uma rotina de manutenção de dados é executada ENTÃO o sistema deve sincronizar automaticamente os dois arquivos

10. DADO que uma falha de acesso ao arquivo CARDXREF.PS ocorre QUANDO a operação é tentada ENTÃO o sistema deve retornar mensagem de erro apropriada e registrar o incidente em log

11. DADO que o arquivo CARDXREF.PS é mantido QUANDO operações de acesso são realizadas ENTÃO os registros devem estar em sequência ordenada para otimizar buscas

12. DADO que múltiplas operações de criação, atualização e exclusão de cartões são processadas QUANDO as operações são concluídas ENTÃO o índice deve permanecer sincronizado e íntegro com o arquivo mestre
 
 


## Cenários de Teste

1. Verificar que ao criar um novo cartão com número válido (16 dígitos), uma entrada é automaticamente criada no CARDXREF.PS com referência correta ao CARDMASTER

2. Confirmar que uma busca por número de cartão existente retorna a localização do registro em menos de 100ms

3. Validar que um número de cartão com menos de 16 dígitos é rejeitado durante a validação de formato

4. Validar que um número de cartão com mais de 16 dígitos é rejeitado durante a validação de formato

5. Verificar que um número de cartão duplicado é detectado e a operação é rejeitada com mensagem apropriada

6. Confirmar que ao atualizar o status de um cartão para 'cancelado' no CARDMASTER, o índice CARDXREF.PS é atualizado com a flag de status correspondente

7. Validar que uma referência cruzada apontando para um registro inexistente é detectada durante validação de integridade

8. Verificar que durante uma operação de atualização em lote com falha, todas as alterações no índice são revertidas

9. Confirmar que uma rotina de sincronização detecta e corrige desincronizações entre CARDXREF.PS e CARDMASTER

10. Validar que quando o acesso ao arquivo CARDXREF.PS falha, uma mensagem de erro apropriada é retornada e registrada em log

11. Verificar que os registros no CARDXREF.PS estão mantidos em ordem sequencial após múltiplas operações de inserção

12. Confirmar que após operações de criação, atualização e exclusão em lote, o índice permanece sincronizado com o arquivo mestre

13. Validar que referências órfãs são identificadas e reportadas durante validação de integridade referencial

14. Verificar que cartões inativos podem ser buscados no índice e retornam a flag de status correto

15. Confirmar que operações de manutenção do índice utilizam utilitários VSAM do mainframe corretamente
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Dados<br/>de Cartões"]
    
    Admin -->|Operações de Cartão| UI["Interface de Gerenciamento<br/>de Cartões"]
    
    UI -->|Requisições| BL["Camada de Lógica de Negócio"]
    
    BL -->|Validação| VAL["Módulo de Validação<br/>- Formato 16 dígitos<br/>- Unicidade<br/>- Integridade Referencial"]
    
    VAL -->|Dados Válidos| SYNC["Módulo de Sincronização<br/>de Índice"]
    
    VAL -->|Rejeição| ERR["Tratamento de Erros<br/>e Logging"]
    
    SYNC -->|Criar/Atualizar| CARDMASTER["Arquivo CARDMASTER<br/>Registro Mestre de Cartões"]
    
    SYNC -->|Sincronizar| CARDXREF["Arquivo CARDXREF.PS<br/>Índice de Referência Cruzada<br/>- Número do Cartão<br/>- Referência ao Mestre<br/>- Flag de Status"]
    
    CARDMASTER -->|Leitura| SEARCH["Módulo de Busca<br/>e Recuperação"]
    
    CARDXREF -->|Índice Ordenado| SEARCH
    
    SEARCH -->|Resultado Rápido| UI
    
    SEARCH -->|Falha de Acesso| ERR
    
    BL -->|Operações em Lote| BATCH["Módulo de Processamento<br/>em Lote"]
    
    BATCH -->|Transação| TRANS["Gerenciador de Transações<br/>- Commit<br/>- Rollback"]
    
    TRANS -->|Sincronizar| CARDMASTER
    
    TRANS -->|Sincronizar| CARDXREF
    
    TRANS -->|Falha| ERR
    
    BL -->|Manutenção| MAINT["Rotina de Manutenção<br/>de Dados"]
    
    MAINT -->|Validar Integridade| INTEG["Validador de Integridade<br/>- Detectar Órfãs<br/>- Sincronizar Desincronizações"]
    
    INTEG -->|Correções| CARDMASTER
    
    INTEG -->|Correções| CARDXREF
    
    INTEG -->|Relatório| UI
    
    ERR -->|Log e Mensagem| UI
    
    UI -->|Feedback| Admin
    
    style Admin fill:#e1f5ff
    style UI fill:#fff3e0
    style BL fill:#f3e5f5
    style VAL fill:#fce4ec
    style SYNC fill:#e8f5e9
    style CARDMASTER fill:#ede7f6
    style CARDXREF fill:#ede7f6
    style SEARCH fill:#e0f2f1
    style BATCH fill:#fce4ec
    style TRANS fill:#fce4ec
    style MAINT fill:#f1f8e9
    style INTEG fill:#f1f8e9
    style ERR fill:#ffebee
```
 


## Subtarefas

### Armazenamento de Dados de Referência Cruzada de Cartões

Este componente implementa um arquivo de dados (VSAM ou dataset sequencial) que funciona como um índice de referência cruzada para cartões de crédito no sistema CardDemo. O arquivo CARDXREF.PS (Physical Sequential) armazena mapeamentos entre diferentes identificadores de cartão e seus registros associados no banco de dados principal.

Funcionalidades principais:
- Armazenamento de pares chave-valor que relacionam números de cartão com localizações de registros no arquivo principal
- Suporte a buscas rápidas de cartões através de diferentes critérios de identificação
- Manutenção de integridade referencial entre o índice e os dados mestres de cartões

Regras de negócio implementadas:
- Cada entrada no arquivo deve conter um identificador único de cartão e uma referência ao registro correspondente
- O arquivo é mantido em sequência ordenada para otimizar operações de busca e acesso
- Duplicatas de cartões são prevenidas através de validação de unicidade de chaves
- Registros inativos ou cancelados são marcados com flags de status apropriadas

Validações e restrições:
- Números de cartão devem estar em formato válido (tipicamente 16 dígitos para cartões Visa/Mastercard)
- Referências cruzadas devem apontar para registros existentes no arquivo principal
- Não são permitidas referências órfãs (referências para registros que não existem)
- O arquivo deve ser sincronizado com operações de criação, atualização e exclusão de cartões

Tratamento de erros:
- Falhas de acesso ao arquivo resultam em mensagens de erro apropriadas
- Inconsistências entre o índice e os dados mestres são detectadas durante validações de integridade
- Operações de atualização em lote incluem mecanismos de rollback em caso de falha

Dependências:
- Depende do arquivo principal de cartões (CARDMASTER ou equivalente) para validação de referências
- Integra-se com rotinas de manutenção de dados para sincronização periódica
- Utiliza utilitários VSAM do mainframe para operações de acesso e manutenção de índices
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.CARDXREF.PS" class="badge">AWS.M2.CARDDEMO.CARDXREF.PS</a>
</div>
 
 
 