# Persistência Segura de Informações de Cartão de Crédito em Arquivo Sequencial Particionado

## História de Usuário
Como um administrador de sistemas mainframe, eu quero armazenar e recuperar informações de cartões de crédito em um arquivo sequencial particionado (PS) com integridade estrutural garantida, para que os dados de cartão sejam mantidos de forma persistente, segura e compatível com o ambiente legado z/OS.


## Critérios de Aceitação

1. DADO um arquivo PS vazio no ambiente mainframe QUANDO um novo registro de cartão é inserido ENTÃO o registro deve ser armazenado em formato EBCDIC com tamanho fixo e todos os campos padronizados (número do cartão, titular, data de validade, saldo disponível, status, limite de crédito, histórico de transações) devem ser persistidos corretamente

2. DADO múltiplos registros de cartão para armazenar QUANDO os registros são inseridos sequencialmente ENTÃO o arquivo PS deve manter todos os registros em uma única estrutura sem perda de dados e permitir acesso direto eficiente a cada registro

3. DADO um arquivo PS com registros existentes QUANDO uma operação de leitura é realizada ENTÃO o sistema deve validar a integridade estrutural do arquivo e retornar os dados em formato EBCDIC sem corrupção

4. DADO uma tentativa de inserção de novo registro QUANDO o espaço disponível no arquivo PS é insuficiente ENTÃO o sistema deve detectar a condição de arquivo cheio, rejeitar a operação e retornar mensagem de erro apropriada

5. DADO uma falha de I/O durante operação de leitura ou escrita QUANDO o erro é detectado ENTÃO o sistema deve implementar recuperação automática e registrar o evento em log para auditoria

6. DADO operações críticas de acesso ao arquivo PS QUANDO as operações são executadas ENTÃO o sistema deve manter backup automático dos dados para proteção contra corrupção e perda de informações

7. DADO qualquer operação de acesso ao arquivo PS QUANDO a operação é concluída ENTÃO o sistema deve registrar em log a operação (tipo, timestamp, usuário, resultado) para rastreamento e auditoria

8. DADO um arquivo PS com dados de cartão QUANDO o sistema valida a integridade antes de qualquer operação ENTÃO deve verificar o formato EBCDIC, tamanho fixo dos registros e consistência estrutural
 
 


## Cenários de Teste

1. Verificar que um novo registro de cartão com todos os campos obrigatórios (número, titular, validade, saldo, status, limite, histórico) é armazenado com sucesso em formato EBCDIC com tamanho fixo no arquivo PS

2. Confirmar que múltiplos registros de cartão podem ser inseridos sequencialmente e cada um é acessível através de acesso direto sem degradação de performance

3. Validar que a leitura de um registro existente retorna todos os dados intactos no formato EBCDIC original sem corrupção ou perda de informações

4. Verificar que a tentativa de inserir um registro quando o arquivo PS está cheio resulta em rejeição da operação com mensagem de erro específica e o arquivo permanece inalterado

5. Confirmar que uma falha simulada de I/O durante escrita dispara mecanismo de recuperação automática e a operação é retentada com sucesso

6. Validar que uma falha simulada de I/O durante leitura é detectada, tratada automaticamente e um log de erro é gerado para auditoria

7. Verificar que após cada operação de acesso ao arquivo PS (inserção, leitura, atualização), um registro de log é criado contendo tipo de operação, timestamp, identificação do usuário/sistema e resultado

8. Confirmar que o backup automático é acionado antes de operações críticas e os dados de backup são consistentes com os dados primários

9. Validar que a validação de integridade estrutural detecta e rejeita arquivos PS corrompidos ou com formato inválido antes de qualquer operação de acesso

10. Verificar que o sistema mantém a compatibilidade com o gerenciador de recursos DASD (Direct Access Storage Device) do z/OS durante todas as operações

11. Confirmar que registros de cartão com campos de tamanho variável são normalizados para tamanho fixo sem perda de dados ou truncamento indevido

12. Validar que o histórico de transações dentro de cada registro de cartão é preservado completamente durante operações de armazenamento e recuperação
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Sistemas<br/>Mainframe"]
    
    Admin -->|Solicita Operação| Interface["Interface de Acesso<br/>ao Arquivo PS"]
    
    Interface -->|Valida Requisição| ValidadorIntegridade["Validador de<br/>Integridade Estrutural"]
    
    ValidadorIntegridade -->|Verifica Formato EBCDIC<br/>e Tamanho Fixo| VerificadorEstrutura["Verificador de<br/>Estrutura do Arquivo PS"]
    
    VerificadorEstrutura -->|Estrutura Válida| GerenciadorOperacoes["Gerenciador de<br/>Operações de I/O"]
    
    VerificadorEstrutura -->|Estrutura Inválida| TratadorErro["Tratador de Erros<br/>e Exceções"]
    
    GerenciadorOperacoes -->|Inserção/Leitura| ArmazenamentoPS["Armazenamento PS<br/>Sequencial Particionado<br/>z/OS DASD"]
    
    GerenciadorOperacoes -->|Monitora Espaço| VerificadorEspaco["Verificador de<br/>Espaço Disponível"]
    
    VerificadorEspaco -->|Espaço Insuficiente| TratadorErro
    
    GerenciadorOperacoes -->|Operação Crítica| GerenciadorBackup["Gerenciador de<br/>Backup Automático"]
    
    GerenciadorBackup -->|Cria Cópia| ArmazenamentoBackup["Armazenamento de<br/>Backup Redundante"]
    
    ArmazenamentoPS -->|Sucesso/Falha| MonitorI_O["Monitor de I/O<br/>e Recuperação"]
    
    MonitorI_O -->|Falha Detectada| MecanismoRecuperacao["Mecanismo de<br/>Recuperação Automática"]
    
    MecanismoRecuperacao -->|Retenta Operação| GerenciadorOperacoes
    
    MonitorI_O -->|Operação Concluída| RegistradorAuditoria["Registrador de<br/>Auditoria e Logs"]
    
    TratadorErro -->|Erro Processado| RegistradorAuditoria
    
    RegistradorAuditoria -->|Registra Evento<br/>Tipo, Timestamp, Usuário| ArmazenamentoLogs["Armazenamento de<br/>Logs de Auditoria"]
    
    RegistradorAuditoria -->|Retorna Resultado| Interface
    
    Interface -->|Resposta ao Admin| Admin
    
    ArmazenamentoLogs -.->|Rastreamento| Admin
    ArmazenamentoBackup -.->|Proteção de Dados| ArmazenamentoPS
```
 


## Subtarefas

### Armazenamento de Estrutura de Dados de Cartão

Este componente implementa o armazenamento em formato de arquivo de dados (Partitioned Sequential - PS) para manter as estruturas de dados de cartões de crédito no ambiente mainframe. Funciona como um repositório de dados bruto que armazena registros de cartões em formato binário/EBCDIC, típico de sistemas mainframe legados.

Regras de Negócio Implementadas:
- Armazenamento persistente de registros de cartão em formato de arquivo sequencial particionado
- Manutenção da integridade estrutural dos dados de cartão através de formato fixo
- Suporte a múltiplos registros de cartão em uma única estrutura de arquivo

Estrutura de Dados:
- O arquivo PS armazena registros de cartão com campos padronizados incluindo: número do cartão, titular, data de validade, saldo disponível, status do cartão, limite de crédito, e histórico de transações
- Cada registro mantém um tamanho fixo para garantir acesso direto e eficiente
- Formato de codificação EBCDIC (padrão mainframe) para compatibilidade com sistemas legados

Validação e Restrições:
- Validação de integridade estrutural do arquivo durante leitura/escrita
- Verificação de espaço disponível antes de inserção de novos registros
- Proteção contra corrupção de dados através de mecanismos de backup automático

Tratamento de Erros:
- Detecção de falhas de I/O (Input/Output) e recuperação automática
- Tratamento de condições de arquivo cheio com mensagens de erro apropriadas
- Logging de operações de acesso para auditoria e rastreamento

Dependências:
- Sistema de arquivos mainframe (z/OS)
- Gerenciador de recursos de armazenamento (DASD - Direct Access Storage Device)
- Componentes de acesso a dados que leem/escrevem neste arquivo PS
- Utilitários de backup e recuperação do mainframe
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.CARDDATA.PS" class="badge">AWS.M2.CARDDEMO.CARDDATA.PS</a>
</div>
 
 
 