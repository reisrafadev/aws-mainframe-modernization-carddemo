# Gerenciamento Completo de Cartões de Crédito com Consulta, Listagem e Persistência de Dados

## Descrição
Este epic representa a implementação de um sistema abrangente de gerenciamento de dados de cartões de crédito no ambiente mainframe legado, fornecendo capacidades integradas de consulta, listagem, navegação e persistência segura de informações de cartões. O objetivo principal é modernizar e padronizar o acesso aos dados de cartões de crédito, mantendo a compatibilidade com a arquitetura z/OS enquanto oferece uma experiência de usuário intuitiva e segura.

**Objetivos de Negócio:**
- Centralizar o gerenciamento de dados de cartões de crédito em uma plataforma unificada e segura
- Implementar controles de acesso baseados em perfil de usuário (administrador vs. usuário comum)
- Garantir integridade, segurança e auditoria de todas as operações com dados sensíveis de cartão
- Facilitar a navegação e consulta de informações de cartão através de interfaces intuitivas
- Manter conformidade com padrões legados de mainframe enquanto prepara a base para modernização

**Escopo de Funcionalidades:**

1. **Consulta de Detalhes de Cartão (CCRDSLA/COCRDSLC):**
   - Busca por número de conta (11 dígitos) e/ou número de cartão (16 dígitos)
   - Validação rigorosa de entrada com mensagens de erro específicas
   - Recuperação de informações críticas: nome gravado, data de expiração, status do cartão
   - Tratamento de caracteres especiais e espaços em branco como valores não fornecidos
   - Acesso a arquivos CARDDAT (chave primária) e CARDAIX (índice alternativo)
   - Mensagens de erro detalhadas para falhas de acesso a arquivo
   - Navegação contextual com suporte a programa de origem

2. **Listagem e Filtragem de Cartões (CCRDLIA/COCRDLIC):**
   - Listagem paginada de cartões (7 linhas por página)
   - Controle de acesso: administradores visualizam todos os cartões; usuários comuns veem apenas seus cartões
   - Filtros avançados por número de conta e/ou número de cartão
   - Navegação entre páginas (PF7 para página anterior, PF8 para próxima página)
   - Seleção de cartão individual para visualização (S) ou atualização (U)
   - Validação de seleção única com mensagens de erro apropriadas
   - Transferência de contexto para programas de visualização (COCRDSLC) ou atualização (COCRDUPC)
   - Leitura progressiva e regressiva de registros com indicador de próxima página

3. **Persistência Segura em Arquivo Sequencial Particionado (PS):**
   - Armazenamento de registros de cartão em formato EBCDIC com tamanho fixo
   - Manutenção de integridade estrutural do arquivo PS
   - Suporte a múltiplos registros com acesso direto eficiente
   - Validação de integridade antes de operações de leitura/escrita
   - Detecção e tratamento de condições de arquivo cheio
   - Recuperação automática de falhas de I/O
   - Backup automático para proteção contra corrupção de dados
   - Registro em log de todas as operações para auditoria e rastreamento

**Capacidades e Características Principais:**

- **Validação Robusta:** Verificação de formato (numérico, tamanho exato), tratamento de caracteres especiais, posicionamento automático do cursor em campos com erro
- **Interface Amigável:** Mensagens de erro claras e específicas, codificação de cores (vermelho para erro, neutro para informação), exibição de data/hora formatadas
- **Controle de Acesso:** Proteção de campos baseada em contexto de chamada, diferenciação de permissões por tipo de usuário
- **Navegação Contextual:** Rastreamento de programa de origem, transferência de controle via XCTL, manutenção de contexto em COMMAREA
- **Gerenciamento de Estado:** Paginação com indicadores de página, armazenamento de primeira/última chave de cartão, suporte a múltiplas telas
- **Tratamento de Erros:** Mensagens detalhadas de erro de arquivo (operação, arquivo, código de resposta, código de razão), recuperação graceful
- **Auditoria e Logging:** Registro de todas as operações críticas com timestamp, usuário e resultado

**Resultados Esperados e Benefícios:**

- **Para Usuários Finais:** Acesso rápido e seguro a informações de cartão, interface intuitiva com navegação clara, mensagens de erro compreensíveis que facilitam correção de entrada
- **Para Administradores:** Visibilidade completa de todos os cartões do sistema, controle granular de acesso, auditoria completa de operações
- **Para o Negócio:** Redução de erros operacionais através de validação rigorosa, conformidade com requisitos de segurança e auditoria, base sólida para modernização futura
- **Para a Arquitetura:** Manutenção de compatibilidade com ambiente z/OS legado, preparação para migração para AWS e tecnologias modernas, demonstração de padrões de modernização

**Restrições e Dependências:**

- Dependência do arquivo CARDDAT (VSAM KSDS) e índice CARDAIX para acesso aos dados
- Dependência do job JCL 'CARDFILE.jcl' para sincronização de dados de cartão com dados de conta
- Requisito de ambiente mainframe z/OS com suporte a CICS e VSAM
- Necessidade de manutenção de COMMAREA para gerenciamento de contexto entre programas
- Conformidade com padrões EBCDIC e formato de registro fixo do mainframe
- Integração com sistema de menu principal (COMEN01C/CM00) para navegação global


## Histórias de Usuário
<div class="badges">

  <a href="/user_stories/Consulta_de_Detalhes_de_Cart_o_de_Cr_dito_com_Valida__o_e_Navega__o" class="badge">Consulta de Detalhes de Cartão de Crédito com Validação e Navegação</a>

  <a href="/user_stories/Gerenciamento_Completo_de_Dados_de_Cart_o_de_Cr_dito_com_Listagem__Filtro_e_Navega__o" class="badge">Gerenciamento Completo de Dados de Cartão de Crédito com Listagem, Filtro e Navegação</a>

  <a href="/user_stories/Persist_ncia_Segura_de_Informa__es_de_Cart_o_de_Cr_dito_em_Arquivo_Sequencial_Particionado" class="badge">Persistência Segura de Informações de Cartão de Crédito em Arquivo Sequencial Particionado</a>
 
</div>
 