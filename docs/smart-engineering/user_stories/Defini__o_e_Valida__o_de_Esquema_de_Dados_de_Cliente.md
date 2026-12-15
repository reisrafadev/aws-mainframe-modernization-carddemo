# Definição e Validação de Esquema de Dados de Cliente

## História de Usuário
Como um desenvolvedor de integração de sistemas, eu quero estruturar e validar registros de cliente com esquema de dados bem definido, para que os dados sejam armazenados de forma consistente e compatível com sistemas legados em mainframe.


## Critérios de Aceitação

1. DADO um registro de cliente a ser armazenado QUANDO o sistema recebe os dados do cliente ENTÃO o registro deve ser estruturado com campos de tamanho fixo seguindo o padrão EBCDIC com offsets calculados corretamente

2. DADO um campo de customer ID QUANDO o registro é formatado ENTÃO o campo deve ocupar exatamente 8 bytes com preenchimento (padding) de zeros à esquerda se necessário

3. DADO um campo de nome QUANDO o registro é formatado ENTÃO o campo deve ocupar exatamente 30 bytes com preenchimento de espaços à direita se necessário

4. DADO um campo de endereço QUANDO o registro é formatado ENTÃO o campo deve ocupar exatamente 50 bytes com preenchimento de espaços à direita se necessário

5. DADO um valor numérico para um campo QUANDO o sistema valida o tipo de dado ENTÃO o sistema deve aceitar apenas valores numéricos válidos e rejeitar valores alfanuméricos

6. DADO um valor alfanumérico para um campo QUANDO o sistema valida o tipo de dado ENTÃO o sistema deve aceitar caracteres alfanuméricos e rejeitar valores que não correspondem ao tipo esperado

7. DADO um campo de data QUANDO o sistema valida o tipo de dado ENTÃO o sistema deve aceitar apenas datas em formato válido e rejeitar valores malformados

8. DADO um nome com caracteres especiais QUANDO o registro é processado ENTÃO o sistema deve tratar corretamente caracteres especiais mantendo a integridade do dado

9. DADO um endereço incompleto QUANDO o registro é validado ENTÃO o sistema deve aplicar regras de preenchimento apropriadas e manter o tamanho fixo do campo

10. DADO um campo opcional não preenchido QUANDO o registro é estruturado ENTÃO o sistema deve preencher o campo com espaços ou zeros conforme definido no esquema

11. DADO múltiplas versões de esquema em uso QUANDO um registro é processado ENTÃO o sistema deve manter compatibilidade com versões anteriores sem quebrar aplicações legadas

12. DADO um conjunto de campos estruturados QUANDO o offset total é calculado ENTÃO a soma dos tamanhos dos campos deve corresponder ao tamanho total esperado do registro
 
 


## Cenários de Teste

1. Verificar que um customer ID '12345' é formatado como '00012345' (8 bytes com padding de zeros à esquerda)

2. Verificar que um nome 'João Silva' é formatado com 30 bytes totais, preenchido com espaços à direita

3. Verificar que um endereço 'Rua A, 123' é formatado com 50 bytes totais, preenchido com espaços à direita

4. Verificar que o sistema rejeita um customer ID contendo caracteres alfabéticos quando o campo é definido como numérico

5. Verificar que o sistema rejeita uma data em formato inválido como '32/13/2024'

6. Verificar que o sistema aceita um nome contendo caracteres especiais como 'José da Silva-Santos' e o processa corretamente

7. Verificar que um endereço incompleto como 'Rua B' é preenchido com espaços até atingir 50 bytes

8. Verificar que um campo opcional vazio é preenchido com espaços em branco mantendo o tamanho fixo

9. Verificar que o offset do campo de status da conta é calculado corretamente como 88 bytes (8 + 30 + 50) quando os três primeiros campos estão preenchidos

10. Verificar que o sistema mantém compatibilidade ao processar registros em formato de esquema versão 1.0 enquanto suporta versão 2.0

11. Verificar que um registro com todos os campos preenchidos resulta em um tamanho total de registro consistente e previsível

12. Verificar que dados de cartão de crédito são estruturados com campos de tamanho fixo e validação apropriada de tipo numérico

13. Verificar que o sistema trata corretamente nomes com acentuação em padrão EBCDIC

14. Verificar que campos com valores nulos são preenchidos com espaços ou zeros conforme a definição do esquema

15. Verificar que a validação de tipos de dados é aplicada antes da estruturação do registro, rejeitando dados inválidos na origem
 
 


## Diagrama
```mermaid
flowchart TD
    A["Desenvolvedor de Integração"] -->|Submete Registro de Cliente| B["Camada de Entrada de Dados"]
    
    B -->|Dados Brutos| C["Validador de Tipos de Dados"]
    
    C -->|Validação de Campo| D{Tipo de Dado Válido?}
    D -->|Não| E["Rejeição com Erro"]
    D -->|Sim| F["Estruturador de Registro"]
    
    E -->|Feedback de Erro| A
    
    F -->|Aplica Esquema| G["Formatador EBCDIC"]
    
    G -->|Processa Campos| H["Calculador de Offsets"]
    
    H -->|Define Posições| I["Aplicador de Padding"]
    
    I -->|Padding de Zeros/Espaços| J["Gerenciador de Compatibilidade de Versão"]
    
    J -->|Valida Compatibilidade| K{Compatível com Versões Legadas?}
    K -->|Não| E
    K -->|Sim| L["Registro Estruturado"]
    
    L -->|Registro Formatado| M["Armazenamento em Mainframe"]
    
    M -->|Confirmação| A
    
    N["Esquema de Dados"] -.->|Define Campos e Tamanhos| F
    N -.->|Define Regras de Validação| C
    N -.->|Define Versões| J
    
    style A fill:#e1f5ff
    style C fill:#fff3e0
    style F fill:#f3e5f5
    style G fill:#f3e5f5
    style H fill:#f3e5f5
    style I fill:#f3e5f5
    style J fill:#e8f5e9
    style M fill:#fce4ec
    style E fill:#ffebee
```
 


## Subtarefas

### Estruturação e Formatação de Registros de Cliente

Este subtask implementa a estrutura lógica e física dos registros de cliente armazenados no dataset. Define o layout exato de cada registro, incluindo campos como identificador único de cliente (customer ID), nome, endereço, informações de contato, status da conta e dados relacionados a cartões de crédito. A estruturação segue padrões EBCDIC (Extended Binary Coded Decimal Interchange Code) típicos de mainframes, garantindo compatibilidade com sistemas legados. Cada campo possui tamanho fixo definido, permitindo cálculo determinístico da posição de cada dado dentro do registro. Por exemplo, se o customer ID ocupa 8 bytes, nome ocupa 30 bytes, endereço ocupa 50 bytes, o offset total para o próximo campo é calculado como 8 + 30 + 50 = 88 bytes. O componente implementa validação de tipos de dados para cada campo, rejeitando valores que não correspondem ao tipo esperado (numérico, alfanumérico, data). Implementa regras de preenchimento (padding) com espaços ou zeros à esquerda conforme necessário. Trata edge cases como nomes com caracteres especiais, endereços incompletos ou campos opcionais. Mantém compatibilidade com múltiplas versões de esquema para suportar evolução do sistema sem quebrar aplicações legadas.
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.CUSTDATA.PS" class="badge">AWS.M2.CARDDEMO.CUSTDATA.PS</a>
</div>
 
 
 