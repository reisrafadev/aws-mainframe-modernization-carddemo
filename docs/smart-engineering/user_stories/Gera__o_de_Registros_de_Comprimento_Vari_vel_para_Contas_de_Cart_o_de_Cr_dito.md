# Geração de Registros de Comprimento Variável para Contas de Cartão de Crédito

## História de Usuário
Como um processador de lote de contas de cartão de crédito, eu quero gerar registros de comprimento variável (VBR) estruturados com informações da conta, para que os dados sejam formatados corretamente e possam ser transmitidos ou armazenados em sistemas downstream.


## Critérios de Aceitação

1. DADO que uma conta de cartão de crédito foi processada com ID 12345678901, status 'A', saldo 5000.50, limite 10000.00 e data de reemissão 2025-12-31 QUANDO o sistema gera os registros VBR ENTÃO o VBRC-REC1 deve conter exatamente '12345678901A' com 12 bytes totais

2. DADO que uma conta de cartão de crédito foi processada com ID 12345678901, status 'A', saldo 5000.50, limite 10000.00 e data de reemissão 2025-12-31 QUANDO o sistema gera os registros VBR ENTÃO o VBRC-REC2 deve conter exatamente '123456789015000.5010000.002025' com 39 bytes totais

3. DADO que o sistema está pronto para gerar registros VBR QUANDO os registros são inicializados ENTÃO ambos VBRC-REC1 e VBRC-REC2 devem estar vazios e prontos para preenchimento antes do processamento

4. DADO que uma data de reemissão está disponível no formato AAAA-MM-DD QUANDO o sistema extrai o ano de reemissão ENTÃO apenas os primeiros 4 caracteres (ano) devem ser utilizados no campo de ano do VBRC-REC2

5. DADO que o VBRC-REC1 está sendo construído QUANDO o ID da conta (11 dígitos) e status ativo (1 caractere) são concatenados ENTÃO o resultado deve ter exatamente 12 bytes sem espaçamento adicional

6. DADO que o VBRC-REC2 está sendo construído QUANDO o ID da conta, saldo (formato S9(10)V99), limite de crédito (formato S9(10)V99) e ano de reemissão são concatenados ENTÃO o resultado deve ter exatamente 39 bytes sem espaçamento adicional

7. Sistema deve utilizar o copybook CVACT01Y para garantir conformidade estrutural dos registros VBR

8. Recurso deve validar que os dados de conta já foram processados antes de gerar os registros VBR
 
 


## Cenários de Teste

1. Verificar que o VBRC-REC1 é gerado corretamente quando a conta possui ID '12345678901' e status 'A', resultando em '12345678901A' com 12 bytes

2. Verificar que o VBRC-REC2 é gerado corretamente quando a conta possui ID '12345678901', saldo '5000.50', limite '10000.00' e ano '2025', resultando em '123456789015000.5010000.002025' com 39 bytes

3. Confirmar que a inicialização dos registros VBRC-REC1 e VBRC-REC2 limpa qualquer dado anterior antes do preenchimento

4. Validar que o ano de reemissão é extraído corretamente da data de reemissão (primeiros 4 caracteres) quando a data está no formato AAAA-MM-DD

5. Confirmar que o formato numérico S9(10)V99 é aplicado corretamente ao saldo atual no VBRC-REC2

6. Confirmar que o formato numérico S9(10)V99 é aplicado corretamente ao limite de crédito no VBRC-REC2

7. Validar que o sistema rejeita a geração de registros VBR quando os dados de conta não foram previamente processados

8. Verificar que o VBRC-REC1 mantém exatamente 12 bytes mesmo com variações de ID ou status

9. Verificar que o VBRC-REC2 mantém exatamente 39 bytes mesmo com variações de saldo, limite ou ano

10. Confirmar que a concatenação dos campos não introduz espaços em branco ou caracteres de separação não esperados

11. Validar o comportamento quando saldo ou limite contêm valores negativos (formato S9 com sinal)

12. Confirmar que o copybook CVACT01Y é aplicado corretamente na estruturação dos registros VBR
 
 


## Diagrama
```mermaid
flowchart TD
    A["Processador de Lote<br/>de Contas"] --> B["Validador de<br/>Dados de Conta"]
    B -->|Conta Processada| C["Inicializador de<br/>Registros VBR"]
    C --> D["Construtor VBRC-REC1"]
    C --> E["Construtor VBRC-REC2"]
    
    D -->|ID 11 dígitos +<br/>Status 1 char| F["Formatador<br/>12 bytes"]
    E -->|ID + Saldo +<br/>Limite + Ano| G["Formatador<br/>39 bytes"]
    
    H["Copybook CVACT01Y<br/>Conformidade Estrutural"] -.->|Valida Estrutura| F
    H -.->|Valida Estrutura| G
    
    I["Extrator de Data<br/>Reemissão"] -->|AAAA-MM-DD| J["Extrator de Ano<br/>4 caracteres"]
    J -->|Ano| E
    
    F -->|VBRC-REC1<br/>12 bytes| K["Registro VBR<br/>Formatado"]
    G -->|VBRC-REC2<br/>39 bytes| K
    
    K --> L["Sistema Downstream<br/>Transmissão/Armazenamento"]
    
    B -->|Rejeição| M["Erro: Conta não<br/>Processada"]
    M --> N["Falha na Geração"]
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style C fill:#f3e5f5
    style D fill:#e8f5e9
    style E fill:#e8f5e9
    style F fill:#fce4ec
    style G fill:#fce4ec
    style H fill:#fff9c4
    style K fill:#c8e6c9
    style L fill:#b3e5fc
    style M fill:#ffcdd2
    style N fill:#ffcdd2
```
 


## Subtarefas

### Construção de Registros de Comprimento Variável (VBR)

Cria dois registros de comprimento variável (VBR) a partir dos dados da conta: VBRC-REC1 e VBRC-REC2. VBRC-REC1 contém: ID da conta (11 dígitos) + status ativo (1 caractere) = 12 bytes totais. VBRC-REC2 contém: ID da conta (11 dígitos) + saldo atual (S9(10)V99) + limite de crédito (S9(10)V99) + ano de reemissão (4 caracteres) = 39 bytes totais. Exemplo: para conta 12345678901 com status 'A', saldo 5000.50, limite 10000.00, ano 2025: VBRC-REC1 = '12345678901A' (12 bytes), VBRC-REC2 = '123456789015000.5010000.002025' (39 bytes). Os registros são inicializados antes do preenchimento. Regra de negócio: o ano de reemissão é extraído do campo de data de reemissão (primeiros 4 caracteres). Dependências: dados de conta já processados, copybook CVACT01Y.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 