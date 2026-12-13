# Gestão Completa de Dados de Clientes no Arquivo Mestre

## História de Usuário
Como um analista de contas, eu quero recuperar e atualizar dados completos de clientes no arquivo mestre, para que eu possa manter informações precisas e atualizadas que suportem operações de relatório, comunicação e conformidade regulatória.


## Critérios de Aceitação

1. DADO que um ID de cliente válido (9 dígitos) é fornecido QUANDO o sistema executa uma leitura CICS READ no arquivo CUSTDAT com WS-CARD-RID-CUST-ID-X como RIDFLD ENTÃO o registro CUSTOMER-RECORD é carregado com sucesso e FOUND-CUST-IN-MASTER é definido como verdadeiro

2. DADO que o cliente existe no arquivo mestre QUANDO a busca é executada ENTÃO todos os campos demográficos são extraídos corretamente: CUST-ID, CUST-SSN (formatado como XXX-XX-XXXX via STRING), CUST-FICO-CREDIT-SCORE, CUST-DOB-YYYY-MM-DD, CUST-FIRST-NAME, CUST-MIDDLE-NAME, CUST-LAST-NAME

3. DADO que o cliente existe no arquivo mestre QUANDO a busca é executada ENTÃO todos os campos de endereço são extraídos corretamente: CUST-ADDR-LINE-1, CUST-ADDR-LINE-2, CUST-ADDR-LINE-3 (cidade), CUST-ADDR-STATE-CD, CUST-ADDR-ZIP, CUST-ADDR-COUNTRY-CD

4. DADO que o cliente existe no arquivo mestre QUANDO a busca é executada ENTÃO todos os campos de contato e identificação são extraídos corretamente: CUST-PHONE-NUM-1, CUST-PHONE-NUM-2, CUST-GOVT-ISSUED-ID, CUST-EFT-ACCOUNT-ID, CUST-PRI-CARD-HOLDER-IND

5. DADO que um ID de cliente inválido ou inexistente é fornecido QUANDO o sistema executa CICS READ e recebe DFHRESP(NOTFND) ENTÃO INPUT-ERROR é definido como verdadeiro, FLG-ACCTFILTER-NOT-OK é ativado e a mensagem 'Did not find associated customer in master file' é gerada

6. DADO que DFHRESP(NORMAL) é retornado QUANDO a leitura CICS é executada ENTÃO o cliente é considerado encontrado e o processamento continua com os dados carregados

7. DADO que arquivos CICS foram fechados com sucesso QUANDO o job JCL 'CUSTFILE.jcl' é executado ENTÃO o arquivo mestre de clientes é atualizado sincronizando dados pessoais, endereço, informações de contato, status de cliente e preferências

8. DADO que o job 'CUSTFILE.jcl' é processado como trabalho JES QUANDO a atualização é executada ENTÃO cada cliente tem pelo menos uma conta associada validada e os dados de cliente estão completos e válidos

9. DADO que 'ACCTFILE.jcl' foi executado anteriormente QUANDO 'CUSTFILE.jcl' é iniciado ENTÃO as contas válidas associadas aos clientes estão disponíveis para sincronização

10. DADO que dados de cliente são atualizados QUANDO o job de atualização é concluído ENTÃO as informações estão disponíveis para operações de relatório, comunicação com cliente e conformidade regulatória

11. O sistema deve validar que cada cliente possui pelo menos uma conta associada antes de permitir a atualização no arquivo mestre

12. O sistema deve garantir que dados de cliente estejam completos e válidos antes de sincronizar com o arquivo mestre

13. O sistema deve manter a integridade referencial entre contas de cliente e dados demográficos durante atualização

14. O sistema deve formatar corretamente o número de seguro social (SSN) no padrão XXX-XX-XXXX durante extração de dados
 
 


## Cenários de Teste

1. Verificar que quando um ID de cliente válido (9 dígitos) é fornecido, o CICS READ retorna DFHRESP(NORMAL) e todos os 21 campos de cliente são carregados corretamente no CUSTOMER-RECORD

2. Confirmar que o número de seguro social (SSN) é formatado corretamente como XXX-XX-XXXX usando STRING quando extraído do arquivo mestre

3. Validar que quando DFHRESP(NOTFND) é retornado, INPUT-ERROR é definido como verdadeiro e FLG-ACCTFILTER-NOT-OK é ativado imediatamente

4. Verificar que a mensagem 'Did not find associated customer in master file' é gerada quando o cliente não existe no arquivo CUSTDAT

5. Confirmar que FOUND-CUST-IN-MASTER é definido como verdadeiro apenas quando DFHRESP(NORMAL) é retornado

6. Validar que o job 'CUSTFILE.jcl' executa com sucesso após o fechamento de todos os arquivos CICS

7. Verificar que o job 'CUSTFILE.jcl' sincroniza corretamente nome, endereço, telefone, email, data de nascimento e informações de contato

8. Confirmar que o job 'CUSTFILE.jcl' valida que cada cliente tem pelo menos uma conta associada antes de atualizar

9. Validar que o job 'CUSTFILE.jcl' valida que os dados de cliente estão completos e válidos antes de sincronizar

10. Verificar que 'CUSTFILE.jcl' depende da conclusão bem-sucedida de 'ACCTFILE.jcl' e não executa se houver falha anterior

11. Confirmar que dados de cliente atualizados estão disponíveis para operações de relatório dentro de um período de tempo definido

12. Validar que dados de cliente atualizados estão disponíveis para comunicação com cliente após sincronização

13. Verificar que dados de cliente atualizados suportam conformidade regulatória com informações precisas e auditáveis

14. Confirmar que campos de endereço de múltiplas linhas (LINE-1, LINE-2, LINE-3) são extraídos e mantidos separadamente

15. Validar que indicadores como CUST-PRI-CARD-HOLDER-IND são preservados corretamente durante atualização

16. Verificar que IDs de contas EFT (CUST-EFT-ACCOUNT-ID) são sincronizados corretamente com o arquivo mestre

17. Confirmar que dados de identificação do governo (CUST-GOVT-ISSUED-ID) são tratados com segurança durante extração e atualização

18. Validar que múltiplos números de telefone (CUST-PHONE-NUM-1, CUST-PHONE-NUM-2) são mantidos corretamente

19. Verificar que pontuação de crédito FICO (CUST-FICO-CREDIT-SCORE) é extraída e armazenada com precisão

20. Confirmar que data de nascimento (CUST-DOB-YYYY-MM-DD) é formatada corretamente no padrão YYYY-MM-DD
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Contas"] -->|Fornece ID Cliente| B["Interface de Consulta"]
    
    B -->|Valida ID 9 dígitos| C["Validador de Entrada"]
    C -->|ID válido| D["CICS READ"]
    C -->|ID inválido| E["Gerador de Erro"]
    
    D -->|DFHRESP NORMAL| F["Arquivo Mestre CUSTDAT"]
    D -->|DFHRESP NOTFND| E
    
    F -->|Carrega CUSTOMER-RECORD| G["Extrator de Dados Demográficos"]
    G -->|Extrai campos pessoais| H["Formatador de Dados"]
    
    H -->|Formata SSN XXX-XX-XXXX| I["Dados Demográficos Formatados"]
    H -->|Extrai endereço| J["Dados de Endereço"]
    H -->|Extrai contato e ID| K["Dados de Contato e Identificação"]
    
    E -->|INPUT-ERROR = true| L["Mensagem de Erro"]
    L -->|Did not find associated customer| A
    
    I --> M["Validador de Integridade"]
    J --> M
    K --> M
    
    M -->|Valida dados completos| N["Verificador de Contas Associadas"]
    N -->|Valida ACCTFILE.jcl executado| O["Job CUSTFILE.jcl"]
    
    O -->|Sincroniza dados| P["Arquivo Mestre Atualizado"]
    
    P -->|Dados precisos e atualizados| Q["Operações de Relatório"]
    P -->|Dados precisos e atualizados| R["Comunicação com Cliente"]
    P -->|Dados precisos e atualizados| S["Conformidade Regulatória"]
    
    Q --> A
    R --> A
    S --> A
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style F fill:#f3e5f5
    style P fill:#e8f5e9
    style Q fill:#c8e6c9
    style R fill:#c8e6c9
    style S fill:#c8e6c9
```
 


## Subtarefas

### Busca de Dados de Cliente no Arquivo Mestre

Esta subtarefa recupera informações demográficas e de contato do cliente do arquivo CUSTDAT (Customer Master File) usando o ID do cliente como chave. O processo utiliza CICS READ com WS-CARD-RID-CUST-ID-X (9 dígitos) como RIDFLD. Se DFHRESP(NORMAL) é retornado, o registro CUSTOMER-RECORD é carregado e FOUND-CUST-IN-MASTER é definido como verdadeiro. Os campos extraídos incluem: CUST-ID (ID do cliente), CUST-SSN (número de seguro social - formatado como XXX-XX-XXXX através de STRING), CUST-FICO-CREDIT-SCORE (pontuação de crédito FICO), CUST-DOB-YYYY-MM-DD (data de nascimento), CUST-FIRST-NAME (primeiro nome), CUST-MIDDLE-NAME (nome do meio), CUST-LAST-NAME (sobrenome), CUST-ADDR-LINE-1 (endereço linha 1), CUST-ADDR-LINE-2 (endereço linha 2), CUST-ADDR-LINE-3 (cidade), CUST-ADDR-STATE-CD (código do estado), CUST-ADDR-ZIP (CEP), CUST-ADDR-COUNTRY-CD (código do país), CUST-PHONE-NUM-1 (telefone 1), CUST-PHONE-NUM-2 (telefone 2), CUST-GOVT-ISSUED-ID (ID emitido pelo governo), CUST-EFT-ACCOUNT-ID (ID da conta EFT), CUST-PRI-CARD-HOLDER-IND (indicador de titular principal). Se DFHRESP(NOTFND) é retornado, o cliente não existe - INPUT-ERROR é definido como verdadeiro, FLG-ACCTFILTER-NOT-OK é ativado, e a mensagem 'Did not find associated customer in master file' é gerada. Esta subtarefa fornece o contexto completo do cliente associado à conta.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Atualização do Arquivo Mestre de Clientes

Subtarefa que executa o job JCL 'CUSTFILE.jcl' para atualizar o arquivo mestre de clientes no mainframe. Este job sincroniza informações de cliente incluindo dados pessoais, endereço, informações de contato, status de cliente, preferências e outras informações de perfil de cliente. O job é processado como um trabalho JES. O arquivo mestre de clientes é fundamental para operações de relatório, comunicação com cliente e conformidade regulatória. A subtarefa depende do fechamento prévio de arquivos CICS e é uma dependência para operações que requerem informações de cliente como geração de extratos ou notificações.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_refresh.sh" class="badge">remote_refresh.sh</a>
</div>
 

### Atualização de Dados de Clientes

Executa o job JCL 'CUSTFILE.jcl' para atualizar o arquivo mestre de clientes. Este job sincroniza informações de clientes incluindo nome, endereço, telefone, email, data de nascimento e informações de contato. O job valida que cada cliente tem pelo menos uma conta associada e que os dados de cliente estão completos e válidos. Dependências: Depende da conclusão de ACCTFILE.jcl pois cada cliente deve ter contas válidas associadas.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/run_full_batch.sh" class="badge">run_full_batch.sh</a>
</div>
 
 
 