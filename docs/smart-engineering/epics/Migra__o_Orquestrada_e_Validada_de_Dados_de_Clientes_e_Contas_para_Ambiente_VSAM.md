# Migração Orquestrada e Validada de Dados de Clientes e Contas para Ambiente VSAM

## Descrição
Este epic representa a capacidade de executar um processo completo, automatizado e orquestrado de migração de dados de clientes e contas do sistema CardDemo de arquivos sequenciais para estruturas VSAM, garantindo integridade, consistência e disponibilidade contínua do serviço.

**Objetivos de Negócio:**
Modernizar a infraestrutura de armazenamento de dados do mainframe CardDemo, migrando de arquivos sequenciais para estruturas VSAM KSDS (Key-Sequenced Data Set) que oferecem melhor performance, acesso direto por chave e maior eficiência operacional. Garantir que a transição ocorra sem interrupção de serviço, mantendo a integridade dos dados e permitindo que operações online continuem disponíveis.

**Escopo de Funcionalidades:**
O epic abrange um processo de migração de 12 etapas orquestradas sequencialmente:

1. **Validação de Conectividade**: Verificação automática da disponibilidade do túnel FTP para o mainframe Ensono (porta 2121) antes de iniciar qualquer operação.

2. **Gerenciamento de Ciclo de Vida CICS**: Fechamento controlado da região CICS CICSAWSA para garantir que nenhuma transação ativa acesse os arquivos durante a migração, e reabertura após conclusão bem-sucedida.

3. **Limpeza de Estruturas Anteriores**: Exclusão segura de clusters VSAM existentes usando IDCAMS, com tratamento robusto de códigos de retorno para cenários onde arquivos não existem.

4. **Criação de Estruturas VSAM**: Provisão de clusters KSDS com especificações otimizadas (1 cilindro primário + 5 secundários, chave de 9 bytes, registros de 500 bytes fixos, SHAREOPTIONS(2 3), erase ativo).

5. **Migração de Dados com Validação**: Cópia de registros de arquivos sequenciais para VSAM KSDS com validação de unicidade de chave, tamanho de registro e integridade estrutural.

6. **Backup de Dados de Teste**: Replicação byte-a-byte de datasets de teste para versões de backup com versionamento geracional automático.

7. **Pré-limpeza de Arquivos de Saída**: Remoção de datasets anteriores (PSCOMP, ARRYPS, VBPS) antes do processamento.

8. **Transformação e Exportação de Dados**: Execução do programa CBACT01C para ler dados mestres de contas do VSAM e gerar múltiplos formatos de saída (FB com 107 bytes, FB com 110 bytes, VB com máximo 84 bytes).

9. **Alocação Otimizada de Espaço**: Configuração de datasets com espaço primário e secundário apropriado, liberação automática (RLSE) e otimização de BLKSIZE.

10. **Geração de Relatórios e Auditoria**: Captura de mensagens de processamento, estatísticas (registros lidos/gravados), erros encontrados e códigos de retorno.

11. **Notificação de Usuários**: Envio automático de notificações ao usuário que submeteu o job ao término da execução.

12. **Orquestração com Delays Críticos**: Execução sequencial com delays de 5 segundos entre operações críticas para garantir sincronização.

**Capacidades Principais:**
- Validação de pré-requisitos (conectividade, espaço em disco, disponibilidade de CICS)
- Tratamento robusto de erros com interrupção de cascata (falha em um job impede execução dos subsequentes)
- Suporte a múltiplos formatos de saída (Fixed Block e Variable Block)
- Versionamento geracional automático para backups
- Transações atômicas (nenhum dado é inserido em caso de falha)
- Acesso compartilhado (SHR) durante leitura de dados mestres
- Limpeza automática de datasets temporários
- Relatórios detalhados com classe H (Hold) para revisão

**Resultados Esperados e Benefícios:**
- Migração bem-sucedida de 100% dos dados de clientes e contas para estruturas VSAM
- Eliminação de interrupção de serviço durante a migração
- Garantia de integridade e consistência dos dados através de validações em múltiplas camadas
- Disponibilidade imediata do sistema para operações online após conclusão
- Rastreabilidade completa do processo através de relatórios e logs
- Redução de riscos operacionais com orquestração automatizada
- Base sólida para operações de mainframe modernizadas

**Restrições e Dependências:**
- Requer túnel FTP ativo para o mainframe Ensono
- Depende da disponibilidade da região CICS CICSAWSA
- Necessita de espaço livre suficiente no volume AWSHJ1
- Arquivos de entrada devem conter registros de tamanho fixo (500 bytes) com chaves únicas
- Requer acesso a comandos CEMT, IDCAMS e REPRO
- Suporta apenas registros com tamanho exato de 500 bytes (validação rigorosa)
- Falha em qualquer etapa impede prosseguimento para etapas subsequentes
- Requer notificação de usuário configurada no sistema de jobs


## Histórias de Usuário
<div class="badges">

  <a href="/user_stories/Migra__o_Completa_de_Dados_de_Clientes_e_Contas_do_Sistema_CardDemo" class="badge">Migração Completa de Dados de Clientes e Contas do Sistema CardDemo</a>
 
</div>
 