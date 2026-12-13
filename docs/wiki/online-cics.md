# Processamento Online (CICS)

[← Voltar ao Índice](./README.md)

## Arquitetura Online

A camada online do CardDemo utiliza **CICS Transaction Server** com arquitetura **pseudo-conversacional** em COBOL e telas 3270 definidas com **BMS (Basic Mapping Support)**.

### Padrões Técnicos Principais

- **Comunicação entre transações (`COMMAREA`)**: definida em `app/cpy/COCOM01Y.cpy` (`CARDDEMO-COMMAREA`), trafega o contexto da sessão entre programas via `EXEC CICS XCTL` e `EXEC CICS RETURN TRANSID(...) COMMAREA(...)`.
- **Mapas BMS e Copybooks Simbólicos**: cada tela possui uma definição fonte em `app/bms/<MAP>.bms` e o copybook simbólico correspondente em `app/cpy-bms/<MAP>.CPY`.
- **Menus orientados por tabela em Copybook**:
  - `app/cpy/COMEN02Y.cpy` define as **11 opções** do Menu Principal (`CM00` / `COMEN01C`).
  - `app/cpy/COADM02Y.cpy` define as **6 opções** do Menu Administrativo (`CA00` / `COADM01C`).
- **Submissão de Jobs a partir do CICS**: o programa `CORPT00C` (transação `CR00`) grava JCL diretamente no **Internal Reader (INTRDR)** via CICS Spool para disparar o procedimento `TRANREPT` em batch.

### Estrutura da COMMAREA (`COCOM01Y.cpy`)

```cobol
01 CARDDEMO-COMMAREA.
   05 CDEMO-GENERAL-INFO.
      10 CDEMO-FROM-TRANID             PIC X(04).
      10 CDEMO-FROM-PROGRAM            PIC X(08).
      10 CDEMO-TO-TRANID               PIC X(04).
      10 CDEMO-TO-PROGRAM              PIC X(08).
      10 CDEMO-USER-ID                 PIC X(08).
      10 CDEMO-USER-TYPE               PIC X(01).  *> 'A' = Admin, 'U' = User
      10 CDEMO-PGM-CONTEXT             PIC 9(01).  *> 0 = Enter, 1 = Reenter
   05 CDEMO-CUSTOMER-INFO.
      10 CDEMO-CUST-ID                 PIC 9(09).
      10 CDEMO-CUST-FNAME              PIC X(25).
      10 CDEMO-CUST-MNAME              PIC X(25).
      10 CDEMO-CUST-LNAME              PIC X(25).
   05 CDEMO-ACCOUNT-INFO.
      10 CDEMO-ACCT-ID                 PIC 9(11).
      10 CDEMO-ACCT-STATUS             PIC X(01).
   05 CDEMO-CARD-INFO.
      10 CDEMO-CARD-NUM                PIC 9(16).
   05 CDEMO-MORE-INFO.
      10 CDEMO-LAST-MAP                PIC X(7).
      10 CDEMO-LAST-MAPSET             PIC X(7).
```

---

## Fluxos de Telas

### Fluxo de Autenticação e Navegação Geral

```mermaid
flowchart TD
    CC00["CC00 / COSGN00C<br/>Signon Screen"] -->|Usuário Regular 'U'| CM00["CM00 / COMEN01C<br/>Main Menu (11 opções)"]
    CC00 -->|Administrador 'A'| CA00["CA00 / COADM01C<br/>Admin Menu (6 opções)"]

    CM00 --> CAVW["1. CAVW / COACTVWC<br/>Account View"]
    CM00 --> CAUP["2. CAUP / COACTUPC<br/>Account Update"]
    CM00 --> CCLI["3. CCLI / COCRDLIC<br/>Credit Card List"]
    CM00 --> CCDL["4. CCDL / COCRDSLC<br/>Credit Card View"]
    CM00 --> CCUP["5. CCUP / COCRDUPC<br/>Credit Card Update"]
    CM00 --> CT00["6. CT00 / COTRN00C<br/>Transaction List"]
    CM00 --> CT01["7. CT01 / COTRN01C<br/>Transaction View"]
    CM00 --> CT02["8. CT02 / COTRN02C<br/>Transaction Add"]
    CM00 --> CR00["9. CR00 / CORPT00C<br/>Transaction Reports"]
    CM00 --> CB00["10. CB00 / COBIL00C<br/>Bill Payment"]
    CM00 --> CPVS["11. CPVS / COPAUS0C<br/>Pending Auth Summary (Opcional)"]
    CPVS -->|Selecionar 'S'| CPVD["CPVD / COPAUS1C<br/>Pending Auth Details"]

    CA00 --> CU00["1. CU00 / COUSR00C<br/>List Users"]
    CA00 --> CU01["2. CU01 / COUSR01C<br/>Add User"]
    CA00 --> CU02["3. CU02 / COUSR02C<br/>Update User"]
    CA00 --> CU03["4. CU03 / COUSR03C<br/>Delete User"]
    CA00 --> CTLI["5. CTLI / COTRTLIC<br/>Tran Type List/Update (DB2)"]
    CA00 --> CTTU["6. CTTU / COTRTUPC<br/>Tran Type Maintenance (DB2)"]
```

### Fluxo de Funções do Usuário Regular

![Fluxo de Funções do Usuário](../../diagrams/Application-Flow-User.png)

### Fluxo de Funções do Administrador

![Fluxo de Funções do Administrador](../../diagrams/Application-Flow-Admin.png)

### Principais Telas 3270

- **Tela de Signon (`CC00`)**: ![Signon Screen](../../diagrams/Signon-Screen.png)
- **Menu Principal (`CM00`)**: ![Main Menu](../../diagrams/Main-Menu.png)
  - *Nota*: a opção 11 (*Pending Authorization View*) requer a extensão opcional `app-authorization-ims-db2-mq`.
- **Menu Administrativo (`CA00`)**: ![Admin Menu](../../diagrams/Admin-Menu.png)
  - *Nota*: as opções 5 e 6 (*Transaction Type List/Update* e *Transaction Type Maintenance*) requerem a extensão opcional `app-transaction-type-db2`.

---

## Inventário Completo de Transações Online

| Transação | Mapa BMS | Programa COBOL | Função | Módulo | Observações |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `CC00` | `COSGN00` | `COSGN00C` | Tela de Login (Signon) | Base | Valida credenciais no VSAM `USRSEC` e direciona para `CM00` ou `CA00`. |
| `CM00` | `COMEN01` | `COMEN01C` | Menu Principal | Base | Carrega opções de `COMEN02Y.cpy` e transfere controle via `XCTL`. |
| `CAVW` | `COACTVW` | `COACTVWC` | Consulta de Conta | Base | Lê `ACCTDAT`, `CUSTDAT` e `CXACAIX`. |
| `CAUP` | `COACTUP` | `COACTUPC` | Atualização de Conta | Base | Atualiza dados da conta e do cliente com validações (`CSUTLDTC`). |
| `CCLI` | `COCRDLI` | `COCRDLIC` | Listagem de Cartões | Base | Lista paginada de cartões com filtro por conta/cartão (`CARDAIX` / `CARDDAT`). |
| `CCDL` | `COCRDSL` | `COCRDSLC` | Detalhes do Cartão | Base | Exibe dados detalhados de um cartão específico. |
| `CCUP` | `COCRDUP` | `COCRDUPC` | Atualização de Cartão | Base | Permite editar nome gravado, data de expiração e status ativo. |
| `CT00` | `COTRN00` | `COTRN00C` | Listagem de Transações | Base | Navegação paginada no VSAM `TRANSACT`. |
| `CT01` | `COTRN01` | `COTRN01C` | Detalhes da Transação | Base | Exibe todos os campos de uma transação pelo `TRAN-ID`. |
| `CT02` | `COTRN02` | `COTRN02C` | Inclusão de Transação | Base | Insere nova transação no `TRANSACT` após validar cartão/conta. |
| `CR00` | `CORPT00` | `CORPT00C` | Relatórios de Transação | Base | Submete o job `TRANREPT` ao Internal Reader (mensal, anual ou período customizado). |
| `CB00` | `COBIL00` | `COBIL00C` | Pagamento de Fatura | Base | Quita saldo atual da conta (`ACCT-CURR-BAL`) e grava transação de pagamento. |
| `CA00` | `COADM01` | `COADM01C` | Menu Administrativo | Base / DB2 | Carrega opções de `COADM02Y.cpy`. Opções 5 e 6 usam DB2. |
| `CU00` | `COUSR00` | `COUSR00C` | Listagem de Usuários | Base | Lista usuários do arquivo `USRSEC`. |
| `CU01` | `COUSR01` | `COUSR01C` | Inclusão de Usuário | Base | Cria novo registro em `USRSEC`. |
| `CU02` | `COUSR02` | `COUSR02C` | Atualização de Usuário | Base | Altera dados/perfil/senha em `USRSEC`. |
| `CU03` | `COUSR03` | `COUSR03C` | Exclusão de Usuário | Base | Remove usuário de `USRSEC`. |
| `CPVS` | `COPAU00` | `COPAUS0C` | Resumo de Autorizações Pendentes | Opcional (IMS/DB2/MQ) | Lê IMS (`DBPAUTP0`) e VSAM. |
| `CPVD` | `COPAU01` | `COPAUS1C` | Detalhes de Autorização Pendente | Opcional (IMS/DB2/MQ) | Atualiza IMS e chama `COPAUS2C` para registrar fraude no DB2 (`PF5`). |
| `CP00` | — | `COPAUA0C` | Processamento de Autorizações | Opcional (IMS/DB2/MQ) | Disparada por trigger MQ; processa pedido, responde via MQ e grava no IMS. |
| `CTLI` | `COTRTLI` | `COTRTLIC` | Listagem/Edição/Exclusão de Tipos de Transação | Opcional (DB2) | Usa cursores DB2 forward/backward e `DELETE` com integridade referencial. |
| `CTTU` | `COTRTUP` | `COTRTUPC` | Inclusão/Edição de Tipos de Transação | Opcional (DB2) | `INSERT` e `UPDATE` com SQL estático embarcado em DB2. |
| `CDRD` | — | `CODATE01` | Consulta de Data do Sistema via MQ | Opcional (VSAM/MQ) | Padrão Request/Response assíncrono em filas IBM MQ. |
| `CDRA` | — | `COACCT01` | Consulta de Dados de Conta via MQ | Opcional (VSAM/MQ) | Lê conta em VSAM e responde via IBM MQ. |

---

## Definições de Recursos CICS (CSD)

Os recursos da aplicação base estão definidos no grupo `CARDDEMO` em `app/csd/CARDDEMO.CSD` (e os das extensões em `CRDDEMO2.csd`, `CRDDEMOD.csd` e `CRDDEMOM.csd`).

### Arquivos VSAM Mapeados no CICS (`CARDDEMO.CSD`)

| Nome do Arquivo CICS | Dataset VSAM (`DSNAME`) | Finalidade |
| :--- | :--- | :--- |
| `ACCTDAT` | `AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS` | Mestre de contas |
| `CARDDAT` | `AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS` | Mestre de cartões |
| `CARDAIX` | `AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX.PATH` | Índice alternativo de cartões por `CARD-ACCT-ID` |
| `CUSTDAT` | `AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS` | Mestre de clientes |
| `CCXREF` | `AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS` | Referência cruzada cartão → cliente/conta |
| `CXACAIX` | `AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH` | Índice alternativo de XREF por `XREF-ACCT-ID` |
| `TRANSACT` | `AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS` | Mestre de transações online |
| `USRSEC` | `AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS` | Usuários e credenciais de segurança |

Todos os arquivos base são configurados no CSD com `STATUS(ENABLED)`, `OPENTIME(FIRSTREF)`, `DISPOSITION(SHARE)`, `LSRPOOLNUM(1)` e operações `ADD/BROWSE/DELETE/READ/UPDATE(YES)`.
