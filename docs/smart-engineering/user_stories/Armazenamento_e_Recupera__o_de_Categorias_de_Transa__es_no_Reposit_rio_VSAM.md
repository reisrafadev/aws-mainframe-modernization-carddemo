# Armazenamento e Recuperação de Categorias de Transações no Repositório VSAM

## História de Usuário
Como um administrador de sistema de cartão de crédito, eu quero armazenar e recuperar dados de categorias de transações em um repositório VSAM persistente, para que as categorias de transações (compras, saques, transferências, pagamentos, etc.) estejam sempre disponíveis e acessíveis de forma confiável, mesmo após reinicializações do sistema.


## Critérios de Aceitação

1. DADO que o dataset VSAM TRANCATG.PS está configurado no mainframe QUANDO um programa COBOL executa uma operação de escrita de uma nova categoria de transação ENTÃO o registro é persistido em disco com sucesso e pode ser recuperado posteriormente

2. DADO que uma categoria de transação já existe no repositório QUANDO um programa solicita a leitura dessa categoria pelo código único ENTÃO o sistema retorna o registro completo com todos os campos estruturados (código, descrição, tipo de transação)

3. DADO que múltiplas categorias de transações estão armazenadas QUANDO o programa realiza uma leitura sequencial do dataset VSAM ENTÃO todas as categorias são recuperadas em ordem, sem omissões ou duplicatas

4. DADO que um código de categoria já existe no dataset QUANDO um programa tenta inserir uma nova categoria com o mesmo código ENTÃO o sistema detecta o conflito de chave duplicada e retorna um código de erro apropriado, rejeitando a operação

5. DADO que um registro de categoria de transação possui campos obrigatórios (código, descrição, tipo de transação) QUANDO o programa tenta armazenar um registro com campos obrigatórios vazios ENTÃO o sistema valida e rejeita o registro, retornando mensagem de erro indicando qual campo está faltando

6. DADO que os campos de categoria possuem comprimento máximo definido no schema QUANDO um programa tenta armazenar um registro com campos excedendo o limite ENTÃO o sistema valida o comprimento e rejeita ou trunca conforme a política de validação, retornando código de erro

7. DADO que uma operação de I/O falha durante leitura ou escrita QUANDO o sistema detecta o erro de I/O ENTÃO o erro é capturado, reportado ao programa chamador com código de erro específico, e mecanismos de retry ou fallback são acionados conforme configurado

8. DADO que um programa solicita acesso a uma categoria de transação inexistente QUANDO o sistema realiza a busca no dataset VSAM ENTÃO retorna um código de erro apropriado indicando que o registro não foi encontrado

9. DADO que o sistema foi reinicializado QUANDO um programa solicita a recuperação de categorias de transações previamente armazenadas ENTÃO os dados persistidos em disco estão disponíveis e íntegros, sem perda de informações

10. DADO que o dataset VSAM está configurado para acesso direto por chave QUANDO um programa realiza uma busca por código de categoria específico ENTÃO o acesso é realizado de forma otimizada, recuperando apenas o registro solicitado

11. DADO que caracteres especiais podem ser restritos em certos campos QUANDO um programa tenta armazenar uma categoria com caracteres não permitidos ENTÃO o sistema valida e rejeita o registro, retornando mensagem de erro indicando os caracteres inválidos
 
 


## Cenários de Teste

1. Verificar que uma nova categoria de transação (ex: 'COMPRA_VAREJO' com descrição 'Compras em Varejo') é armazenada com sucesso no dataset VSAM e pode ser recuperada com todos os dados intactos

2. Confirmar que o sistema rejeita a inserção de uma categoria com código duplicado, retornando código de erro de conflito de chave e mantendo o registro original intacto

3. Validar que o sistema rejeita um registro de categoria quando o campo 'código' está vazio, retornando erro de campo obrigatório

4. Validar que o sistema rejeita um registro de categoria quando o campo 'descrição' está vazio, retornando erro de campo obrigatório

5. Validar que o sistema rejeita um registro de categoria quando o campo 'tipo de transação' está vazio, retornando erro de campo obrigatório

6. Verificar que o sistema rejeita ou trata adequadamente um registro com descrição excedendo o comprimento máximo definido (ex: 100 caracteres)

7. Confirmar que uma leitura sequencial do dataset VSAM retorna todas as categorias de transações armazenadas em ordem consistente

8. Confirmar que uma busca por código de categoria específico retorna apenas o registro solicitado, sem recuperar registros desnecessários

9. Validar que uma tentativa de acesso a uma categoria inexistente (ex: código 'INEXISTENTE') retorna código de erro apropriado sem causar exceção no programa

10. Verificar que um erro de I/O durante escrita (ex: disco cheio) é capturado e reportado ao programa chamador com código de erro específico

11. Verificar que um erro de I/O durante leitura é capturado e reportado ao programa chamador com código de erro específico

12. Confirmar que após uma reinicialização do sistema, as categorias de transações previamente armazenadas estão disponíveis e íntegras no dataset VSAM

13. Validar que caracteres especiais restritos (ex: caracteres de controle, símbolos não permitidos) são rejeitados em campos específicos, retornando erro de validação

14. Verificar que múltiplas operações CRUD (Create, Read, Update, Delete) podem ser executadas sequencialmente sem corrupção de dados ou conflitos de acesso

15. Confirmar que o dataset VSAM mantém a integridade estrutural dos registros com campos fixos conforme definição do schema

16. Validar que o sistema suporta acesso concorrente ao dataset VSAM sem perda ou corrupção de dados, quando aplicável
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Sistema<br/>de Cartão de Crédito"]
    
    Admin -->|Solicita Operações| AppCOBOL["Programa COBOL<br/>de Categorias"]
    
    AppCOBOL -->|Valida Dados| ValidadorCampos["Validador de Campos<br/>- Campos Obrigatórios<br/>- Comprimento Máximo<br/>- Caracteres Especiais"]
    
    ValidadorCampos -->|Dados Válidos| GerenciadorVSAM["Gerenciador VSAM<br/>- Create<br/>- Read<br/>- Update<br/>- Delete"]
    
    ValidadorCampos -->|Dados Inválidos| TratadorErros["Tratador de Erros<br/>- Erro de Validação<br/>- Código de Erro"]
    
    GerenciadorVSAM -->|Operações I/O| RepositorioVSAM["Repositório VSAM<br/>Dataset: TRANCATG.PS<br/>- Chave: Código Categoria<br/>- Acesso Direto/Sequencial"]
    
    GerenciadorVSAM -->|Detecta Conflitos| ValidadorChave["Validador de Chave<br/>- Verifica Duplicatas<br/>- Verifica Existência"]
    
    ValidadorChave -->|Chave Duplicada| TratadorErros
    ValidadorChave -->|Chave Válida| RepositorioVSAM
    
    RepositorioVSAM -->|Sucesso| CacheMemoria["Cache em Memória<br/>- Categorias Recuperadas<br/>- Integridade de Dados"]
    
    RepositorioVSAM -->|Erro I/O| TratadorErros
    
    CacheMemoria -->|Dados Recuperados| AppCOBOL
    TratadorErros -->|Código de Erro| AppCOBOL
    
    AppCOBOL -->|Resposta| Admin
    
    RepositorioVSAM -->|Persistência em Disco| Disco["Armazenamento Persistente<br/>Mainframe"]
    Disco -->|Recuperação Pós-Reinicialização| RepositorioVSAM
    
    style Admin fill:#e1f5ff
    style AppCOBOL fill:#fff3e0
    style ValidadorCampos fill:#f3e5f5
    style ValidadorChave fill:#f3e5f5
    style GerenciadorVSAM fill:#e8f5e9
    style RepositorioVSAM fill:#fce4ec
    style TratadorErros fill:#ffebee
    style CacheMemoria fill:#e0f2f1
    style Disco fill:#ede7f6
```
 


## Subtarefas

### Armazenamento e Recuperação de Dados de Categorias de Transações

Este subtask implementa a persistência de dados relacionados às categorias de transações de cartão de crédito em um dataset VSAM (Virtual Storage Access Method) ou arquivo sequencial no mainframe. O componente TRANCATG.PS atua como um repositório de dados que armazena informações estruturadas sobre as diferentes categorias de transações (como compras, saques, transferências, pagamentos, etc.) que podem ser processadas no sistema de cartão de crédito.

Regras de Negócio Implementadas:
- Cada categoria de transação possui um identificador único (código de categoria)
- As categorias são armazenadas em formato de registro estruturado com campos fixos
- O acesso aos dados segue o padrão VSAM, permitindo leitura sequencial e acesso direto por chave
- Os dados são persistidos em disco, garantindo disponibilidade após reinicializações do sistema

Validações e Restrições:
- Códigos de categoria devem ser únicos dentro do dataset
- Campos obrigatórios devem estar preenchidos (código, descrição, tipo de transação)
- Comprimento máximo dos campos deve ser respeitado conforme definição do schema
- Caracteres especiais podem ser restritos em certos campos

Tratamento de Erros:
- Erros de I/O (Input/Output) são capturados e reportados ao programa chamador
- Tentativas de acesso a categorias inexistentes retornam código de erro apropriado
- Conflitos de chave duplicada são detectados e rejeitados
- Falhas de leitura/escrita em disco acionam mecanismos de retry ou fallback

Dependências:
- Depende do sistema de arquivos VSAM do mainframe
- Integra-se com programas COBOL que realizam operações CRUD (Create, Read, Update, Delete)
- Requer acesso ao catálogo de datasets do z/OS para gerenciamento de espaço em disco
- Pode ser replicado ou sincronizado com sistemas de backup para recuperação de desastres
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.TRANCATG.PS" class="badge">AWS.M2.CARDDEMO.TRANCATG.PS</a>
</div>
 
 
 