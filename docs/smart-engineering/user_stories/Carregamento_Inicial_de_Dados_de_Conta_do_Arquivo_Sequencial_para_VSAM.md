# Carregamento Inicial de Dados de Conta do Arquivo Sequencial para VSAM

## História de Usuário
Como um administrador de dados de migração, eu quero reproduzir os dados de contas do arquivo sequencial (PS) para o arquivo VSAM KSDS indexado, para que os dados de contas estejam organizados e acessíveis através de chaves indexadas no novo sistema.


## Critérios de Aceitação

1. DADO que o arquivo sequencial AWS.M2.CARDDEMO.ACCTDATA.PS existe e está acessível QUANDO a operação REPRO do IDCAMS é executada ENTÃO todos os registros do arquivo sequencial são copiados para o arquivo VSAM AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS

2. DADO que os registros estão sendo copiados para o VSAM QUANDO a operação REPRO é concluída ENTÃO cada registro mantém seus 300 bytes de dados intactos sem corrupção ou truncamento

3. DADO que os registros possuem chaves de 11 bytes QUANDO os registros são inseridos no VSAM ENTÃO os registros são indexados e organizados pela chave no arquivo VSAM, permitindo acesso rápido por chave primária

4. DADO que múltiplos registros existem no arquivo sequencial QUANDO a operação REPRO é executada ENTÃO a ordem sequencial dos registros é preservada durante a cópia, mas o VSAM os reorganiza internamente de acordo com a indexação por chave

5. DADO que o arquivo sequencial de entrada não existe QUANDO a operação REPRO é iniciada ENTÃO a operação falha com mensagem de erro apropriada e nenhum dado é gravado no arquivo VSAM

6. DADO que dois registros possuem a mesma chave de 11 bytes QUANDO a operação REPRO tenta copiar o segundo registro duplicado ENTÃO o REPRO rejeita o segundo registro e a operação falha, preservando a integridade da chave primária

7. DADO que um registro possui tamanho diferente de 300 bytes QUANDO a operação REPRO processa este registro ENTÃO a operação falha e o registro não é copiado para o arquivo VSAM

8. DADO que o arquivo VSAM não possui espaço suficiente para acomodar todos os registros QUANDO a operação REPRO tenta copiar os dados ENTÃO a operação falha, e o arquivo VSAM permanece em estado consistente sem registros parcialmente copiados

9. DADO que o arquivo VSAM foi criado com sucesso no subtask anterior QUANDO a operação REPRO é executada ENTÃO o arquivo VSAM está pronto para receber os dados com status DISP=SHR (compartilhado)

10. DADO que ambos os arquivos (sequencial e VSAM) estão com status DISP=SHR QUANDO a operação REPRO é executada ENTÃO os arquivos podem ser acessados simultaneamente sem conflitos de acesso
 
 


## Cenários de Teste

1. Verificar que todos os registros do arquivo sequencial AWS.M2.CARDDEMO.ACCTDATA.PS são copiados com sucesso para o arquivo VSAM quando a operação REPRO é executada sem erros

2. Confirmar que cada registro mantém exatamente 300 bytes de dados após a cópia para o VSAM, comparando o tamanho dos registros antes e depois da migração

3. Validar que os registros podem ser recuperados do arquivo VSAM utilizando a chave de 11 bytes como índice, demonstrando que a indexação foi criada corretamente

4. Verificar que a ordem sequencial original dos registros é preservada durante a cópia, mesmo que o VSAM os reorganize internamente por chave

5. Confirmar que a operação REPRO falha com código de erro apropriado quando o arquivo sequencial de entrada AWS.M2.CARDDEMO.ACCTDATA.PS não existe

6. Validar que a operação REPRO rejeita e falha quando detecta registros duplicados com a mesma chave de 11 bytes, impedindo violação de chave primária

7. Verificar que a operação REPRO falha quando encontra um registro com tamanho diferente de 300 bytes, rejeitando o registro inválido

8. Confirmar que a operação REPRO falha graciosamente quando o arquivo VSAM não possui espaço suficiente, sem deixar o arquivo em estado inconsistente com registros parcialmente copiados

9. Validar que o arquivo VSAM está acessível com status DISP=SHR após a conclusão bem-sucedida da operação REPRO

10. Verificar que o programa IDCAMS executa a operação REPRO com os parâmetros corretos: INFILE(ACCTDATA) apontando para o arquivo sequencial e OUTFILE(ACCTVSAM) apontando para o arquivo VSAM

11. Confirmar que a operação REPRO pode ser executada novamente após uma falha anterior, desde que os dados inconsistentes sejam limpos do arquivo VSAM

12. Validar que o tempo de execução da operação REPRO é aceitável para o volume de dados esperado (performance baseline)
 
 


## Diagrama
```mermaid
flowchart TD
    Admin["Administrador de Dados<br/>de Migração"]
    
    Admin -->|Inicia Operação| IDCAMS["IDCAMS<br/>Utility"]
    
    IDCAMS -->|Lê Dados| ArqSeq["Arquivo Sequencial<br/>AWS.M2.CARDDEMO.ACCTDATA.PS<br/>300 bytes/registro"]
    
    IDCAMS -->|Processa com REPRO| Validacao["Validação de Dados<br/>- Tamanho: 300 bytes<br/>- Chave: 11 bytes<br/>- Duplicatas<br/>- Integridade"]
    
    Validacao -->|Válido| Indexacao["Indexação e<br/>Reorganização<br/>por Chave Primária"]
    
    Indexacao -->|Escreve Dados| ArqVSAM["Arquivo VSAM KSDS<br/>AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS<br/>Indexado por Chave"]
    
    Validacao -->|Inválido| TratErro["Tratamento de Erros<br/>- Arquivo não existe<br/>- Tamanho incorreto<br/>- Chaves duplicadas<br/>- Espaço insuficiente"]
    
    TratErro -->|Falha| LogErro["Log de Erro<br/>Mensagem Apropriada"]
    
    ArqVSAM -->|Status DISP=SHR| Acesso["Acesso Indexado<br/>por Chave Primária<br/>11 bytes"]
    
    Acesso -->|Recuperação Rápida| Admin
    
    LogErro -->|Falha| Admin
    
    ArqSeq -.->|Preserva Ordem| ArqVSAM
    
    style Admin fill:#e1f5ff
    style IDCAMS fill:#fff3e0
    style ArqSeq fill:#f3e5f5
    style ArqVSAM fill:#e8f5e9
    style Validacao fill:#fce4ec
    style Indexacao fill:#f1f8e9
    style Acesso fill:#e0f2f1
    style TratErro fill:#ffebee
    style LogErro fill:#ffcdd2
```
 


## Subtarefas

### Reprodução de Dados de Arquivo Sequencial para VSAM

Este subtask executa a migração de dados de um arquivo sequencial (PS - Physical Sequential) para o novo arquivo VSAM KSDS recém-criado, utilizando a função REPRO (Reproduce) do IDCAMS.

Fluxo de Dados:
- Arquivo de Entrada: AWS.M2.CARDDEMO.ACCTDATA.PS (arquivo sequencial com dados de contas)
- Arquivo de Saída: AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS (arquivo VSAM indexado)
- Operação: REPRO INFILE(ACCTDATA) OUTFILE(ACCTVSAM)

Regras de Negócio:
- Todos os registros do arquivo sequencial são copiados para o arquivo VSAM
- Os registros são organizados no VSAM de acordo com a chave de 11 bytes
- A ordem dos registros no arquivo sequencial é preservada durante a cópia, mas o VSAM os indexa pela chave
- Cada registro mantém seus 300 bytes de dados intactos

Validação e Tratamento de Erros:
- Se o arquivo sequencial de entrada não existir, a operação falha
- Se houver registros duplicados (mesma chave de 11 bytes), o REPRO rejeita o segundo registro
- Se um registro tiver tamanho diferente de 300 bytes, a operação falha
- Se o arquivo VSAM não tiver espaço suficiente, a operação falha e registros parcialmente copiados podem deixar o arquivo em estado inconsistente

Dependências:
- Arquivo sequencial AWS.M2.CARDDEMO.ACCTDATA.PS deve existir e estar acessível
- Arquivo VSAM AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS deve ter sido criado com sucesso no subtask anterior
- Programa IDCAMS
- Ambos os arquivos devem estar com status DISP=SHR (compartilhado)
 

#### Referências
<div class="badges">
  <a href="/BATCH/ACCTFILE" class="badge">ACCTFILE</a>
</div>
 
 
 