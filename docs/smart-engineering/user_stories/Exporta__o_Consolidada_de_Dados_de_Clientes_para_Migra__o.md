# Exportação Consolidada de Dados de Clientes para Migração

## História de Usuário
Como um analista de migração de dados, eu quero consolidar dados de clientes de múltiplas fontes VSAM em um único arquivo de exportação, para que eu possa transferir informações completas e íntegras entre branches ou sistemas.


## Critérios de Aceitação

1. DADO que todos os cinco arquivos VSAM (CUSTDATA, ACCTDATA, CARDXREF, TRANSACT e CARDDATA) estão disponíveis e compartilháveis QUANDO o programa CBEXPORT é executado ENTÃO todos os dados são consolidados em um único arquivo de exportação (EXPFILE) com integridade referencial preservada

2. DADO que existem clientes com contas e cartões associados QUANDO o programa processa os registros ENTÃO os dados são correlacionados corretamente através das chaves de referência cruzada e consolidados em registros únicos

3. DADO que um cliente possui múltiplas contas QUANDO o programa executa a consolidação ENTÃO todas as contas associadas ao cliente são incluídas no arquivo de exportação

4. DADO que um cartão possui histórico de transações QUANDO o programa processa o cartão ENTÃO o histórico completo de transações é incluído no registro consolidado

5. DADO que um cliente não possui contas associadas QUANDO o programa executa a consolidação ENTÃO o cliente é exportado com dados de conta vazios mantendo a estrutura de registro

6. DADO que uma conta não possui cartões associados QUANDO o programa processa a conta ENTÃO a conta é incluída no export com seção de cartões vazia

7. DADO que um cartão não possui transações QUANDO o programa processa o cartão ENTÃO o cartão é exportado com seção de transações vazia

8. DADO que existem registros órfãos sem referência cruzada QUANDO o programa executa o processamento ENTÃO esses registros são tratados com valores padrão e registrados em SYSOUT para auditoria

9. DADO que um arquivo de entrada não está disponível QUANDO o programa CBEXPORT é iniciado ENTÃO o programa valida a disponibilidade antes de processar e retorna mensagem de erro apropriada

10. DADO que ocorre erro de leitura em um dos arquivos VSAM QUANDO o programa está processando ENTÃO o erro é registrado em SYSOUT e o processamento continua com os demais arquivos

11. DADO que o processamento é concluído QUANDO o programa finaliza ENTÃO um relatório detalhado com estatísticas é gerado em SYSPRINT contendo quantidade de registros processados, correlacionados e erros encontrados

12. DADO que o arquivo de exportação será criado QUANDO o programa é executado ENTÃO o espaço em disco disponível é suficiente (mínimo 10 cilindros) para armazenar o arquivo consolidado

13. DADO que os registros estão em formato VSAM KSDS QUANDO o programa processa os dados ENTÃO todos os registros mantêm o formato compatível de 500 bytes na estrutura de saída
 
 


## Cenários de Teste

1. Verificar que o programa CBEXPORT consolida com sucesso dados de um cliente com uma conta, um cartão e múltiplas transações quando todos os arquivos estão disponíveis

2. Confirmar que o programa trata corretamente um cliente sem contas associadas exportando-o com dados de conta vazios mantendo a integridade do registro

3. Validar que o programa processa uma conta sem cartões associados incluindo-a no export com seção de cartões vazia

4. Verificar que o programa exporta um cartão sem transações com seção de transações vazia

5. Confirmar que registros órfãos sem referência cruzada são tratados com valores padrão e registrados em SYSOUT para auditoria

6. Validar que quando CUSTFILE não está disponível o programa retorna erro de validação antes de iniciar o processamento

7. Verificar que quando ACCTFILE não está disponível o programa retorna erro de validação antes de iniciar o processamento

8. Confirmar que quando XREFFILE não está disponível o programa retorna erro de validação antes de iniciar o processamento

9. Validar que quando CARDFILE não está disponível o programa retorna erro de validação antes de iniciar o processamento

10. Verificar que quando TRANSACT não está disponível o programa retorna erro de validação antes de iniciar o processamento

11. Confirmar que um erro de leitura em CUSTFILE não interrompe o processamento dos demais arquivos e é registrado em SYSOUT

12. Validar que um erro de leitura em ACCTFILE não interrompe o processamento dos demais arquivos e é registrado em SYSOUT

13. Verificar que um erro de leitura em CARDFILE não interrompe o processamento dos demais arquivos e é registrado em SYSOUT

14. Confirmar que um erro de leitura em TRANSACT não interrompe o processamento dos demais arquivos e é registrado em SYSOUT

15. Validar que o relatório em SYSPRINT contém estatísticas de quantidade total de clientes processados

16. Verificar que o relatório em SYSPRINT contém estatísticas de quantidade total de contas correlacionadas

17. Confirmar que o relatório em SYSPRINT contém estatísticas de quantidade total de cartões consolidados

18. Validar que o relatório em SYSPRINT contém estatísticas de quantidade total de transações incluídas

19. Verificar que o relatório em SYSPRINT contém quantidade de erros encontrados durante o processamento

20. Confirmar que o arquivo EXPFILE é criado com sucesso quando há espaço em disco suficiente (mínimo 10 cilindros)

21. Validar que todos os registros no arquivo de exportação mantêm o formato compatível de 500 bytes

22. Verificar que a integridade referencial entre clientes, contas e cartões é preservada no arquivo consolidado

23. Confirmar que o histórico de transações é mantido completo para cada cartão no arquivo de exportação

24. Validar que múltiplos clientes com diferentes combinações de contas e cartões são processados corretamente em uma única execução

25. Verificar que o programa CBEXPORT está disponível na biblioteca AWS.M2.CARDDEMO.LOADLIB e pode ser carregado com sucesso
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Migração"] -->|Inicia Execução| B["Programa CBEXPORT"]
    
    B -->|Valida Disponibilidade| C["Validador de Arquivos"]
    C -->|Verifica Existência| D["Arquivos VSAM de Entrada"]
    
    D --> E["CUSTDATA<br/>Clientes"]
    D --> F["ACCTDATA<br/>Contas"]
    D --> G["CARDXREF<br/>Referência Cruzada"]
    D --> H["CARDDATA<br/>Cartões"]
    D --> I["TRANSACT<br/>Transações"]
    
    C -->|Status OK| J["Motor de Consolidação"]
    C -->|Erro Validação| K["Retorna Erro"]
    K --> L["SYSOUT<br/>Mensagem de Erro"]
    
    J -->|Lê e Processa| E
    J -->|Lê e Processa| F
    J -->|Lê e Processa| G
    J -->|Lê e Processa| H
    J -->|Lê e Processa| I
    
    J -->|Correlaciona via Chaves| M["Mecanismo de Correlação"]
    M -->|Agrupa Dados| N["Consolidador de Registros"]
    
    N -->|Trata Órfãos| O["Tratador de Exceções"]
    O -->|Registra Anomalias| L
    
    N -->|Valida Espaço| P["Validador de Disco"]
    P -->|Mínimo 10 Cilindros| Q{Espaço Suficiente?}
    
    Q -->|Sim| R["Gerador de Arquivo"]
    Q -->|Não| K
    
    R -->|Cria Arquivo| S["EXPFILE<br/>Arquivo Consolidado<br/>500 bytes/registro"]
    
    J -->|Coleta Métricas| T["Gerador de Relatório"]
    T -->|Estatísticas| U["SYSPRINT<br/>Relatório Detalhado"]
    
    S --> V["Arquivo de Exportação<br/>Íntegro e Correlacionado"]
    U --> V
    L --> V
    
    V -->|Transferência Entre| W["Branches/Sistemas"]
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style J fill:#f3e5f5
    style S fill:#e8f5e9
    style V fill:#c8e6c9
    style W fill:#e1f5ff
```
 


## Subtarefas

### Extração e Consolidação de Dados de Múltiplas Fontes VSAM

Esta subtarefa executa o programa CBEXPORT que consolida dados de cinco arquivos VSAM distintos em um único arquivo de exportação, preparando os dados para migração ou transferência entre branches. O processo implementa as seguintes funcionalidades:

**Regras de Negócio Implementadas:**
- Integração de dados de cinco fontes: dados de clientes (CUSTDATA), dados de contas (ACCTDATA), referência cruzada cartão-cliente (CARDXREF), transações (TRANSACT) e dados de cartões (CARDDATA)
- Consolidação de informações relacionadas em registros únicos para facilitar migração
- Preservação de integridade referencial entre clientes, contas e cartões
- Manutenção de histórico de transações associadas aos cartões

**Fluxo de Processamento:**
- Leitura sequencial de CUSTFILE (arquivo de clientes KSDS)
- Correlação com ACCTFILE (contas associadas ao cliente)
- Busca em XREFFILE (referência cruzada entre cartões e clientes)
- Recuperação de CARDFILE (dados dos cartões)
- Inclusão de TRANSACT (histórico de transações)
- Escrita consolidada em EXPFILE

**Validação e Restrições:**
- Todos os arquivos de entrada devem estar disponíveis e compartilháveis (DISP=SHR)
- Registros devem estar em formato compatível com estrutura de 500 bytes
- Chaves de correlação devem existir em todos os arquivos para manter integridade

**Tratamento de Casos Extremos:**
- Clientes sem contas associadas são exportados com dados de conta vazios
- Contas sem cartões associados são incluídas no export
- Cartões sem transações são exportados com seção de transações vazia
- Registros órfãos (sem referência cruzada) são tratados com valores padrão

**Mecanismo de Tratamento de Erros:**
- Programa CBEXPORT valida disponibilidade de todos os arquivos antes de iniciar
- Erros de leitura em um arquivo não interrompem o processamento de outros
- Registros com erro de correlação são registrados em SYSOUT para auditoria
- SYSPRINT fornece relatório detalhado de processamento e estatísticas

**Dependências:**
- Programa CBEXPORT (programa COBOL/Assembler de exportação)
- Biblioteca de carregamento: AWS.M2.CARDDEMO.LOADLIB
- Cinco arquivos VSAM KSDS em estado consistente
- Cluster VSAM de destino criado pela STEP01
- Espaço em disco suficiente para arquivo de exportação (mínimo 10 cilindros)
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 
 
 