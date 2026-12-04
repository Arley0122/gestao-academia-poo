# Sistema de Gestão de Academia — Modelagem UML

Repositório dedicado à modelagem UML e especificação orientada a objetos do **Sistema de Gestão de Academia** para a disciplina de **Análise e Projeto de Sistemas**, contemplando os diagramas comportamentais e estruturais do domínio além da implementação de referência em Java puro (`src/`).

## Visão Geral dos Diagramas (`docs/`)

| Diagrama | Tipo UML | Foco Principal |
| :--- | :--- | :--- |
| [Diagrama de Casos de Uso](docs/Diagrama%20de%20casos%20de%20uso.drawio.png) | Comportamental | Atores, funcionalidades (`UC01`–`UC11`) e relações `<<include>>` / `<<extend>>` |
| [Diagrama de Classes de Domínio](docs/Diagrama%20de%20classe%20dom%C3%ADnio.drawio.png) | Estrutural | Pacotes `enums` e `modelo`, atributos, métodos, multiplicidades e composições |
| [Sequência — Contratar Plano](docs/Sequencial-Contratar-Plano.drawio.png) | Comportamental | Orquestração de contrato, cobrança inicial, ativação do aluno e treino ativo |
| [Sequência — Acesso na Catraca](docs/Sequencial-acesso-a-catraca.drawio.png) | Comportamental | Validação de entrada, carência de 2 dias, notificações e bloqueios |
| [Estados — Entidade Cobrança](docs/Diagrama%20de%20Estado%20da%20Entidade%20Cobran%C3%A7a.drawio.png) | Comportamental | Ciclo de vida dos estados `PENDENTE`, `ATRASADO` e `PAGO` |

---

## 1. Diagrama de Casos de Uso

Apresenta os atores primários (**Recepcionista**, **Administrador / Instrutor**, **Catraca / Aluno**, **Rotina Automática**), o ator secundário (**Serviço WhatsApp**) e os 11 casos de uso principais (`UC01` a `UC11`), destacando as inclusões obrigatórias (`<<include>>`) e extensões condicionais (`<<extend>>`).

![Diagrama de Casos de Uso](docs/Diagrama%20de%20casos%20de%20uso.drawio.png)

---

## 2. Diagrama de Classes de Domínio

Modela a estrutura interna das enumerações (`enums`) e entidades de domínio (`modelo`), incluindo a interface `Identificavel`, o `record` `ResultadoAcesso`, visibilidade de atributos/métodos, associações com multiplicidades (`1`, `0..*`) e composições (`ProgramaTreino` → `DiaTreino` → `DiaTreinoExercicio`).

![Diagrama de Classes de Domínio](docs/Diagrama%20de%20classe%20dom%C3%ADnio.drawio.png)

---

## 3. Diagramas de Sequência

### 3.1. Contratar Plano (`UC04`)

Detalha o fluxo de contratação de plano: verificação de contrato ativo único por aluno, criação do contrato com cálculo da data de término, geração automática da cobrança inicial (`PENDENTE`), ativação do aluno e sincronização do treino ativo.

![Sequência - Contratar Plano](docs/Sequencial-Contratar-Plano.drawio.png)

### 3.2. Verificar Acesso na Catraca (`UC10`)

Detalha o processo de liberação na catraca: atualização prévia das cobranças vencidas após 2 dias de carência (com disparo de notificação), seguida das validações de aluno ativo, contrato ativo e adimplência até o retorno de `ResultadoAcesso`.

![Sequência - Acesso na Catraca](docs/Sequencial-acesso-a-catraca.drawio.png)

---

## 4. Diagrama de Máquina de Estados — Entidade `Cobranca`

Representa as transições de estado da entidade `Cobranca` desde a criação (`PENDENTE`), passando pela marcação de inadimplência após a carência (`ATRASADO`) até a quitação (`PAGO`).

![Diagrama de Estado da Entidade Cobrança](docs/Diagrama%20de%20Estado%20da%20Entidade%20Cobran%C3%A7a.drawio.png)

---

## Implementação de Referência (`src/`)

O código-fonte em `src/` implementa integralmente as regras modeladas nos diagramas em Java 17+ sem dependências externas:

```powershell
New-Item -ItemType Directory -Force -Path "out" | Out-Null
$files = Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object { '"' + ($_.FullName -replace '\\','/') + '"' }
[System.IO.File]::WriteAllLines((Resolve-Path ".").Path + "\sources.txt", $files, [System.Text.UTF8Encoding]::new($false))
javac -encoding UTF-8 -d "out" "@sources.txt"
Remove-Item "sources.txt"

# Executar suíte automatizada de verificação
java -cp "out" br.edu.ifpb.academia.Main --test

# Executar menu interativo no console
java -cp "out" br.edu.ifpb.academia.Main
```
