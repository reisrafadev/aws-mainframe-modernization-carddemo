# Inicializar Estrutura de Dados de Conta VSAM com Limpeza Segura

## História de Usuário
Como um administrador de dados de mainframe, eu quero executar um processo automatizado de limpeza e inicialização de arquivo VSAM para dados de contas, para que eu possa garantir uma estrutura de dados limpa e consistente para operações de cartão de crédito.


## Critérios de Aceitação

1. DADO que existe um arquivo VSAM existente com nome AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS QUANDO o processo de inicialização é executado ENTÃO o arquivo existente deve ser deletado com sucesso utilizando o programa IDCAMS

2. DADO que o arquivo VSAM foi deletado QUANDO um novo arquivo KSDS é criado ENTÃO o arquivo deve ser criado com nome AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS no volume AWSHJ1

3. DADO que o novo arquivo VSAM KSDS foi criado QUANDO registros são armazenados ENTÃO cada registro deve ter exatamente 300 bytes de tamanho fixo

4. DADO que o arquivo VSAM KSDS foi criado QUANDO dados são inseridos ENTÃO a chave primária deve ser de 11 bytes, iniciando na posição 0 do registro

5. DADO que o arquivo VSAM KSDS foi criado QUANDO múltiplos usuários acessam o arquivo ENTÃO o arquivo deve permitir leitura concorrente por múltiplos usuários (SHAREOPTIONS 2) e apenas um escritor por vez (SHAREOPTIONS 3)

6. DADO que o arquivo VSAM KSDS foi criado QUANDO o espaço é alocado ENTÃO deve ser alocado 1 cilindro primário e 5 cilindros secundários no volume AWSHJ1

7. DADO que o arquivo VSAM KSDS foi criado QUANDO registros são deletados ENTÃO o espaço deve ser automaticamente sobrescrito (opção ERASE ativada)

8. DADO que o arquivo VSAM KSDS foi criado QUANDO o processo é executado ENTÃO o código de retorno máximo (MAXCC) menor ou igual a 08 deve ser normalizado para 0, indicando sucesso

9. DADO que o arquivo VSAM não existe ou já foi deletado QUANDO o processo de exclusão é executado ENTÃO o job deve continuar normalmente com MAXCC normalizado para 0

10. DADO que o processo de inicialização é executado QUANDO ocorre um erro com MAXCC maior que 08 ENTÃO o job deve falhar e reportar o erro

11. DADO que o arquivo VSAM KSDS foi criado QUANDO tentativas de inserção de registros com chaves duplicadas são realizadas ENTÃO o sistema deve rejeitar a operação e manter a integridade da chave única

12. DADO que o arquivo VSAM KSDS foi criado ENTÃO componentes separados de DATA e INDEX devem ser criados para otimização de performance
 
 


## Cenários de Teste

1. Verificar que o arquivo AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS existente é deletado com sucesso quando o programa IDCAMS executa o comando DELETE com opção CLUSTER

2. Confirmar que o processo continua normalmente quando o arquivo a ser deletado não existe (MAXCC normalizado para 0)

3. Validar que um novo arquivo VSAM KSDS é criado no volume AWSHJ1 após a exclusão bem-sucedida do arquivo anterior

4. Verificar que a alocação de espaço é de 1 cilindro primário e 5 cilindros secundários conforme especificado

5. Confirmar que registros inseridos no arquivo possuem exatamente 300 bytes de tamanho

6. Validar que a chave primária de 11 bytes é corretamente posicionada nos primeiros 11 bytes (posição 0) de cada registro

7. Verificar que múltiplos usuários podem ler o arquivo simultaneamente (SHAREOPTIONS 2 3)

8. Confirmar que apenas um usuário pode escrever no arquivo por vez enquanto outros leem

9. Validar que tentativas de inserir registros com chaves duplicadas são rejeitadas pelo sistema

10. Verificar que o espaço de registros deletados é sobrescrito automaticamente (ERASE ativado)

11. Confirmar que componentes DATA e INDEX são criados como estruturas separadas

12. Validar que o job falha apropriadamente quando MAXCC é maior que 08

13. Verificar que o catálogo VSAM registra corretamente o novo arquivo com todas as especificações

14. Confirmar que o volume AWSHJ1 possui espaço suficiente (mínimo 6 cilindros) antes da criação

15. Validar que operações de leitura, escrita e exclusão funcionam corretamente no arquivo criado

16. Verificar que o arquivo criado é do tipo INDEXED com índice primário baseado na chave de 11 bytes

17. Confirmar que o processo de inicialização é idempotente (pode ser executado múltiplas vezes sem efeitos colaterais)
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Dados<br/>Mainframe"]
    
    Admin -->|Inicia Processo| AutomationEngine["Motor de Automação<br/>de Inicialização"]
    
    AutomationEngine -->|Executa| IDCAMSDelete["IDCAMS<br/>Comando DELETE"]
    
    IDCAMSDelete -->|Deleta Cluster| ExistingVSAM["Arquivo VSAM<br/>Existente<br/>AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS"]
    
    IDCAMSDelete -->|Valida Retorno| ReturnCodeCheck1{"MAXCC <= 08<br/>ou Arquivo<br/>Não Existe?"}
    
    ReturnCodeCheck1 -->|Sim| NormalizeRC1["Normaliza MAXCC<br/>para 0"]
    ReturnCodeCheck1 -->|Não| JobFailure["Job Falha<br/>com Erro"]
    
    NormalizeRC1 -->|Prossegue| IDCAMSCreate["IDCAMS<br/>Comando DEFINE CLUSTER"]
    
    IDCAMSCreate -->|Cria Estrutura| VSAMCreation["Criação VSAM KSDS<br/>Volume: AWSHJ1"]
    
    VSAMCreation -->|Aloca Espaço| SpaceAllocation["Alocação de Espaço<br/>1 Cilindro Primário<br/>5 Cilindros Secundários"]
    
    VSAMCreation -->|Define Componentes| DataComponent["Componente DATA<br/>Tamanho: 300 bytes/registro"]
    VSAMCreation -->|Define Componentes| IndexComponent["Componente INDEX<br/>Chave: 11 bytes<br/>Posição: 0"]
    
    DataComponent -->|Configura| RecordStructure["Estrutura de Registro<br/>Tamanho Fixo: 300 bytes"]
    IndexComponent -->|Configura| KeyStructure["Estrutura de Chave<br/>Primária: 11 bytes"]
    
    RecordStructure -->|Define| ShareOptions["Opções de Compartilhamento<br/>SHAREOPTIONS 2 3<br/>Leitura Concorrente<br/>Escrita Exclusiva"]
    KeyStructure -->|Define| ShareOptions
    
    ShareOptions -->|Ativa| EraseOption["Opção ERASE<br/>Sobrescrita Automática<br/>de Registros Deletados"]
    
    EraseOption -->|Valida Criação| ReturnCodeCheck2{"MAXCC <= 08?"}
    
    ReturnCodeCheck2 -->|Sim| NormalizeRC2["Normaliza MAXCC<br/>para 0"]
    ReturnCodeCheck2 -->|Não| JobFailure
    
    NormalizeRC2 -->|Sucesso| CatalogRegistry["Registro no Catálogo<br/>VSAM"]
    
    CatalogRegistry -->|Arquivo Pronto| NewVSAM["Arquivo VSAM KSDS<br/>Inicializado<br/>AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS"]
    
    NewVSAM -->|Operações| DataOperations["Operações de Dados<br/>Leitura/Escrita/Exclusão<br/>com Integridade de Chave"]
    
    DataOperations -->|Resultado| Admin
    JobFailure -->|Resultado| Admin
    
    style Admin fill:#e1f5ff
    style AutomationEngine fill:#fff3e0
    style IDCAMSDelete fill:#f3e5f5
    style IDCAMSCreate fill:#f3e5f5
    style NewVSAM fill:#e8f5e9
    style JobFailure fill:#ffebee
    style DataOperations fill:#e8f5e9
```
 


## Subtarefas

### Exclusão de Arquivo VSAM Existente

Este subtask é responsável pela exclusão segura de um arquivo VSAM (Virtual Storage Access Method) de cluster de dados de conta existente antes de criar uma nova estrutura. Utiliza o programa IDCAMS (Integrated Data Cluster Access Method Services) para executar a operação DELETE.

Regras de Negócio:
- O arquivo a ser deletado é identificado pelo nome completo: AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS
- A operação é executada como um cluster completo, incluindo dados e índices
- O código de retorno máximo (MAXCC) é verificado: se for menor ou igual a 08, é normalizado para 0, indicando sucesso mesmo se o arquivo não existir

Tratamento de Erros:
- Se o arquivo não existir, a operação retorna um código de condição que é capturado e normalizado
- A normalização do MAXCC para 0 permite que o job continue mesmo se a exclusão falhar (arquivo já deletado ou não encontrado)
- Qualquer erro com MAXCC > 08 causará falha do job

Dependências:
- Programa IDCAMS do mainframe
- Permissões de acesso ao catálogo VSAM
- Volume AWSHJ1 deve estar disponível
 

#### Referências
<div class="badges">
  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>
</div>
 

### Definição de Novo Arquivo VSAM KSDS

Este subtask cria uma nova estrutura de arquivo VSAM do tipo KSDS (Keyed Sequential Data Set) para armazenar dados de contas de cartão de crédito. A definição especifica a alocação de espaço, formato de registros e características de acesso.

Especificações Técnicas:
- Nome do Cluster: AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS
- Alocação de Espaço: 1 cilindro primário + 5 cilindros secundários
- Volume de Armazenamento: AWSHJ1
- Tamanho da Chave: 11 bytes, iniciando na posição 0 (primeiro campo do registro)
- Tamanho do Registro: 300 bytes fixos (tanto tamanho mínimo quanto máximo)
- Opções de Compartilhamento: SHAREOPTIONS(2 3) - permite leitura concorrente por múltiplos usuários, mas apenas um escritor por vez

Regras de Negócio:
- Cada registro de conta possui uma chave única de 11 bytes (tipicamente número de conta)
- O arquivo é do tipo INDEXED (índice primário baseado na chave)
- A opção ERASE garante que o espaço seja sobrescrito quando registros são deletados
- Componentes separados para dados (DATA) e índice (INDEX) para otimização de performance

Validação e Restrições:
- Registros devem ter exatamente 300 bytes
- Chave deve estar nos primeiros 11 bytes do registro
- Não é permitido adicionar registros com chaves duplicadas
- O arquivo suporta operações de leitura, escrita e exclusão

Dependências:
- Programa IDCAMS
- Volume AWSHJ1 deve ter espaço disponível (mínimo 6 cilindros)
- Catálogo VSAM deve estar operacional
 

#### Referências
<div class="badges">
  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>
</div>
 
 
 