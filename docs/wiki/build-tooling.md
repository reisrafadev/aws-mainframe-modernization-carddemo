# Build, Compilação e Tooling

[← Voltar ao Índice](./README.md)

## Ordem Recomendada de Compilação

Para evitar erros de copybooks ausentes ou módulos desatualizados no CICS, siga sempre esta ordem de build:

```mermaid
flowchart LR
    A["1. Mapas BMS<br/>(BMSCMP / BUILDBMS)<br/>Gera cpy-bms + mapas físicos"] --> B["2. Assembler / Macros<br/>(MVSWAIT, COBDATFT)"]
    B --> C["3. Programas Batch COBOL<br/>(BATCMP / BUILDBAT)"]
    B --> D["4. Programas Online CICS<br/>(CICCMP / BUILDONL)"]
    D --> E["5. Extensões DB2 / IMS / MQ<br/>(CICDBCMP / BLDCIDB2 / IMSMQCMP)<br/>+ DB2 BIND"]
    E --> F["6. CICS CSD + NEWCOPY<br/>(DFHCSDUP / CEDA / CEMT)"]
```

---

## JCLs e PROCs de Compilação (`samples/`)

O diretório `samples/` contém templates de compilação e utilitários para adaptação ao seu ambiente z/OS (substituindo `HLQ`, `SSID`, bibliotecas do compilador COBOL e datasets CICS/DB2/IMS/MQ).

### JCLs de Exemplo (`samples/jcl/`)

| JCL | Finalidade | Observações |
| :--- | :--- | :--- |
| `BMSCMP.jcl` | Compila mapas BMS | Gera o mapa físico na `LOADLIB` e o copybook simbólico (`DSECT`) na biblioteca de copybooks. Substitua `CICSMAP` e `HLQ`. |
| `BATCMP.jcl` | Compila programas COBOL batch | Compila e faz link-edit para `LOADLIB`. Substitua `BATCHPGM`. |
| `CICCMP.jcl` | Compila programas COBOL CICS | Executa tradutor CICS + compilador COBOL + link-edit. Deve rodar **após** `BMSCMP`. Substitua `CICSPGMN`. |
| `CICDBCMP.jcl` | Compila programas CICS + DB2 | Inclui pré-compilação DB2, tradução CICS, compilação COBOL e geração de DBRM para BIND. Defina `HLQ` e `SSID`. |
| `IMSMQCMP.jcl` | Compila programas CICS + IMS DB + MQ | Usa `DFHECP1$` com `PARM='CICS,DLI,COBOL3'` e bibliotecas `CICSHLQ`, `IMSHLQ`, `MQHLQ`. |
| `LISTCAT.jcl` | Executa `IDCAMS LISTCAT` | Inspeciona atributos dos clusters VSAM e GDGs (exemplo de saída em `app/catlg/LISTCAT.txt`). |
| `RACFCMDS.jcl` | Comandos RACF de exemplo | Configuração de perfis de segurança para datasets/transações. |
| `REPRTEST.jcl` / `SORTTEST.jcl` | Testes de `IDCAMS REPRO` e `SORT` | Validação rápida de utilitários batch no ambiente. |

### PROCs de Compilação (`samples/proc/`)

| PROC | Finalidade | Parâmetros Principais |
| :--- | :--- | :--- |
| `BUILDBMS.prc` | Montagem de mapas BMS | `MAPNAME`, `HLQ`, `SRCCODE`, `LOADLIB`, `CPYBKS`, `CICSMAC`, `LISTING` |
| `BUILDBAT.prc` | Compilação de programas COBOL batch | `MEM`, `HLQ`, `COBLIB` (ex.: `IGY.SIGYCOMP.V63`), `CPYBKS`, `SOURCE`, `LOADLIB`, `LISTING` |
| `BUILDONL.prc` | Compilação de programas COBOL CICS | `MEM`, `HLQ`, `COBLIB`, `DFHLOAD`, `DFHCOB`, `DFHSAMP` |
| `BLDCIDB2.prc` | Compilação de programas COBOL CICS + DB2 | `MEMNAME`, `HLQ`, `SSID`, `PLAN`, `SDSNEXIT`, `SDSNLOAD` |

---

## Atualização Dinâmica no CICS

Após recompilar um mapa BMS ou programa online, atualize a cópia em memória da região CICS sem reiniciar o subsistema:

```text
CEDA INSTALL GROUP(CARDDEMO)
CECI LOAD PROG(COCRDUP)
CECI LOAD PROG(COCRDUPC)
CEMT SET PROG(COCRDUP) NEWCOPY
CEMT SET PROG(COCRDUPC) NEWCOPY
```

Para os módulos de extensão:
- **Autorizações (IMS/DB2/MQ)**: `CEMT SET PROG(COPAUA0C) NEWCOPY`, `CEMT SET PROG(COPAU0*) NEWCOPY`, `CEMT SET PROG(COPAUS*C) NEWCOPY`.
- **Tipos de Transação (DB2)**: `CEMT SET PROG(COTRT*) NEWCOPY` após realizar o `BIND PLAN`/`PACKAGE` no DB2.

---

## Scripts de Automação (`scripts/`)

O diretório `scripts/` reúne scripts shell e AWK para agilizar o ciclo de desenvolvimento entre uma estação local e um mainframe acessível via túnel FTP (`localhost:2121` com `tnftp` e `quote site filetype=JES`):

| Script / Arquivo | Finalidade |
| :--- | :--- |
| `local_compile.sh` | Exemplo de compilação local de validação sintática usando **GnuCOBOL** (`cobc --std=ibm-strict -I ../cpy/`). |
| `upld_module.sh` | Ajusta registros para largura fixa de 80 colunas usando `pad.awk` e faz upload de módulos para PDSs no mainframe via FTP. |
| `pad.awk` | Script AWK que preenche linhas com espaços até 80 caracteres (formato `FB LRECL=80`). |
| `remote_compile.sh` | Executa `make`, gera um JCL temporário a partir de `compile_batch.jcl.template` substituindo `ZZZZZZZZ` pelo nome do programa `.cbl` e submete ao JES. |
| `compile_batch.jcl.template` | Template JCL de compilação batch utilizado pelo `remote_compile.sh`. |
| `remote_submit.sh` | Submete qualquer arquivo `.jcl` ao JES do mainframe via `tnftp` (`filetype=JES`). |
| `remote_refresh.sh` | Submete em lote a sequência de recarga dos arquivos VSAM (`CLOSEFIL` → `ACCTFILE`, `CARDFILE`, `XREFFILE`, `CUSTFILE`, `TRANFILE`, etc.). |
| `run_full_batch.sh` | Dispara a cadeia completa de jobs batch via JES. |
| `run_posting.sh` / `run_interest_calc.sh` | Atalhos para submeter os jobs de postagem (`POSTTRAN`) e cálculo de juros (`INTCALC`). |
| `git-addSrcVersionInfo.sh` | Insere ou atualiza comentários com informações de versão Git (`CardDemo_v2.0-...`) nos arquivos-fonte. |
| `markers/` | Arquivos marcadores utilizados por automação de sincronização/upload incremental. |

---

## Pacotes de Runtime AWS Mainframe Modernization (`samples/m2/`)

Para cenários de replatforming no **AWS Mainframe Modernization (AWS M2)**, o repositório inclui pacotes de runtime pré-montados:

- **`samples/m2/mf/CardDemo_runtime.zip`**: pacote de runtime para **Micro Focus Enterprise Server** no AWS M2.
- **`samples/m2/unikix/UniKix_CardDemo_runtime_v1.zip`**: pacote de runtime para **AWS M2 / UniKix**.
