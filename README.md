# DVM OS

Plataforma em planejamento para apoiar a Diretoria de Videomonitoramento da Bahia na gestão de equipamentos, atendimento técnico e planejamento operacional. O primeiro fluxo proposto liga a identificação de um equipamento ao histórico de atendimento e manutenção.

## Estado atual

**Decisão aprovada no PROMPT 003.** Luiz Henrique aprovou a investigação H01 e a reconstrução controlada da fundação técnica. O PROMPT 004-B autorizou a H03-FE. O frontend foi aceito no PROMPT 007 com 11 páginas provisórias, busca local e navegação responsiva. Luiz Henrique aprovou tecnicamente a H03-BE, concluída no PROMPT 010 com uma API local de saúde independente. O perfil local integra PostgreSQL via JDBC. O Flyway aplica migrações versionadas. A autenticação da aplicação permanece pendente.

Na H01, o GitHub confirmou a existência de `luizhenriqmatos/DVM-OS` com `main` configurada como padrão, sem branches, commits ou conteúdo disponíveis. A consulta a `core-001` retornou 404. A cópia local em `work` tinha zero objetos Git. A CORE-004 pode existir fora dos locais investigados. Se surgir uma cópia, conferir a origem antes de decidir sobre reaproveitamento.

**Histórico sem confirmação.** O relato CORE-004 mencionava React 19, TypeScript estrito, Vite 8, Tailwind CSS 4, React Router, ESLint 9, layout responsivo com navegação lateral, páginas provisórias e 19 testes aprovados. Segundo o mesmo relato, backend, banco e autenticação ainda não existiam. Não foi possível conferir código, versões ou resultados. A ausência de referências visíveis não esclarece o destino dessa implementação.

## Estrutura e tecnologias propostas

- Interface web em React, TypeScript, Vite, Tailwind CSS e React Router.
- API em Java e Spring Boot, organizada como monólito modular, com Spring Data JPA e Spring Security em avaliação para etapas futuras.
- PostgreSQL com migrações Flyway. Git para versionamento e Docker com Docker Compose para reprodução local, sujeitos à validação de compatibilidade.

## Como começar

1. Leia [CONTEXTO.md](CONTEXTO.md) para revisar usuários, requisitos e os 11 subsistemas candidatos.
2. Consulte [AGENTS.md](AGENTS.md) antes de qualquer intervenção.
3. Consulte a [matriz técnica proposta](docs/ARCHITECTURE.md) para a H03-FE. O lockfile fixa a árvore instalada.
4. Revise o [backlog](docs/BACKLOG.md) e o [plano de testes](docs/TEST_PLAN.md) com Luiz Henrique. A próxima fase exige autorização expressa.

Use somente exemplos fictícios. Não inclua informações operacionais nos documentos, testes ou registros de execução.

## Executar o frontend

Ambiente verificado com Node.js 24.22.3 e npm 11.19.1. Na raiz do repositório, execute:

```sh
cd frontend
npm ci
npm run dev
```

Abra o endereço local exibido pelo Vite. Se o cache padrão não for gravável, use `npm ci --cache /tmp/dvm-cache` no ambiente Linux. Em outro terminal, dentro de `frontend/`, valide a entrega:

```sh
npm run typecheck
npm run lint
npm test
npm run build
npm run preview
```

O preview serve a pasta gerada `dist/` localmente. Para testar, pesquise por “manutenção”, abra a página e retorne ao início. Uma URL desconhecida exibe a página 404 da interface. Não há dados operacionais.

## Executar o backend localmente

Use um **JDK 21** com `JAVA_HOME` apontando para o JDK e `java` disponível no PATH. O Maven Wrapper baixa o Maven 3.9.11 com verificação SHA-256. A primeira compilação requer acesso HTTPS ao Maven Central. Não é necessário iniciar o frontend ou um banco.

```sh
cd backend
./mvnw clean verify
java -jar target/dvm-os-0.1.0.jar
```

Em outro terminal, execute `curl -i http://127.0.0.1:8080/actuator/health`. Quando saudável, a aplicação retorna HTTP 200 e `{"status":"UP"}`. Esse é o único endpoint publicado intencionalmente. Use Ctrl+C para encerrar. Para desenvolvimento, também é possível iniciar com `./mvnw spring-boot:run`. No Windows, use `mvnw.cmd`.

O backend se destina a desenvolvimento isolado. Mantenha a escuta local. Não há autenticação ou chamadas operacionais. Consulte a [matriz técnica](docs/ARCHITECTURE.md) e a [verificação de reprodutibilidade](docs/TEST_PLAN.md).

A [regressão HTTP](docs/TEST_PLAN.md) cobre 13 casos no total, incluindo indisponibilidade de endpoints administrativos, método não permitido e negociação de conteúdo. Um `Accept` malformado pode resultar em HTTP 406 sem corpo. Consulte as [pendências da homologação](docs/BACKLOG.md) antes de ampliar o uso além do ambiente local. A execução no Windows e a segurança para produção não foram validadas.

## PostgreSQL local · H03-DB-02

Na raiz, use Docker Engine com Compose v2 e porta 5432 livre. O [Compose](compose.yaml) fixa PostgreSQL 17.12 Bookworm pelo digest. O serviço é opcional para executar a API atual.

Em uma instalação nova, com volume inexistente, gere uma única vez o segredo de provisionamento. O [exemplo](.env.example) indica o caminho padrão. Não coloque a senha em variáveis do Compose. Se mudar o caminho, mantenha o arquivo fora do Git e protegido.

```sh
git check-ignore -q .secrets/pg &&
  (umask 077 && mkdir -p .secrets && set -C && openssl rand -hex 32 > .secrets/pg)
```

Confirme modos 700 no diretório e 600 no arquivo. Preserve o segredo enquanto usar o volume. A imagem só define a senha ao inicializar dados vazios. Substituir o arquivo não altera a senha no banco.

```sh
docker compose config -q
docker compose up -d --wait postgres
docker compose ps
docker compose port postgres 5432
```

Espere `healthy` e `127.0.0.1:5432`. Com psql no host, valide por TCP com entrada oculta da senha de provisionamento.

```sh
psql -h 127.0.0.1 -U dvm_provisioner -d dvm_os_dev -W -c 'SELECT current_database(), current_user, version()'
```

Pare com `docker compose stop postgres`. Retome com o mesmo comando de inicialização. Preserve o volume `dvm_postgres_data`. Não há garantia de retenção após substituir o workspace. Consulte as [verificações](docs/TEST_PLAN.md).

## JDBC de desenvolvimento · H03-DB-03

Na raiz, com JDK 21, use `(cd backend && ./mvnw spring-boot:run)` para iniciar em `nodb` por padrão, sem credenciais ou conexão. Para usar `local`, inicie o PostgreSQL conforme acima.

### Somente para um volume novo e autorizado

Não repita em uma instalação provisionada. Com a pasta protegida já criada, gere duas senhas locais independentes. Execute na raiz em Bash sem rastreamento de comandos.

```bash
(
  set -euC -o pipefail
  umask 077
  for role in app migrator; do
    git check-ignore -q ".secrets/$role" || exit 1
    openssl rand -hex 32 > ".secrets/$role"
  done
  cat .secrets/{app,app,migrator,migrator} |
    docker compose exec -T postgres psql -X -1 -v ON_ERROR_STOP=1 -U dvm_provisioner -d dvm_os_dev \
      -c 'CREATE ROLE dvm_app LOGIN; CREATE ROLE dvm_migrator LOGIN;' \
      -c 'REVOKE TEMPORARY, CONNECT ON DATABASE dvm_os_dev FROM PUBLIC; GRANT CONNECT ON DATABASE dvm_os_dev TO dvm_app,dvm_migrator;' \
      -c 'CREATE SCHEMA dvm; GRANT USAGE ON SCHEMA dvm TO dvm_app; GRANT USAGE, CREATE ON SCHEMA dvm TO dvm_migrator;' \
      -c '\password dvm_app' -c '\password dvm_migrator'
)
```

### Verificar e iniciar com o banco provisionado

O perfil local exige o segredo da aplicação e o do migrador. A suíte completa exige Docker, a imagem do Compose disponível localmente e suporte a tmpfs. O bloco limita as variáveis ao subprocesso. Não imprima o ambiente nem habilite logs de depuração com os segredos presentes.

```bash
(
  set -e
  export DVM_DB_URL=jdbc:postgresql://127.0.0.1:5432/dvm_os_dev
  export DVM_DB_USERNAME=dvm_app
  export DVM_DB_PASSWORD="$(cat .secrets/app)"
  export DVM_MIGRATION_USERNAME=dvm_migrator
  export DVM_MIGRATION_PASSWORD="$(cat .secrets/migrator)"
  cd backend
  DVM_TEST_POSTGRES=true ./mvnw clean verify
  java -jar target/dvm-os-0.1.0.jar --spring.profiles.active=local
)
```

Confira `curl -fsS http://127.0.0.1:8080/actuator/health`. Encerre o processo com Ctrl+C. O banco permanece independente. Sem DVM_TEST_POSTGRES=true, os testes que exigem PostgreSQL são ignorados. Com a opção ativa, indisponibilidade causa falha.

## Aceite local da persistência · PROMPT 018

Luiz Henrique aprovou tecnicamente H03-DB-01 (ambiente), H03-DB-02 (Compose), H03-DB-03 (JDBC) e H03-DB-04 (Flyway). Os quatro incrementos estão concluídos para desenvolvimento local. H03-DB continua em desenvolvimento, sem homologação de produção. Consulte os [dez achados abertos](docs/BACKLOG.md) e a [regressão](docs/TEST_PLAN.md).

## Migrações locais · H03-DB-04

O comando de verificação acima e cada início em `local` podem aplicar migrações pendentes em `dvm_os_dev`. Revise o SQL antes da execução. Com o perfil padrão `nodb`, use `cd backend && ./mvnw clean verify` sem variáveis DVM para a regressão parcial. Não use essa execução como homologação completa.

Crie scripts em `backend/src/main/resources/db/migration` com versão crescente, por exemplo `V001__initialize_schema.sql`. Nunca edite um script aplicado. A V001 confirma a identidade, o banco e o esquema existentes. O Flyway cria apenas seu histórico. Para conferir a execução sem exibir segredos, use na raiz:

```sh
docker compose exec -T postgres psql -U dvm_migrator -d dvm_os_dev \
  -c 'SELECT version, script, checksum, installed_by, success FROM dvm.flyway_schema_history ORDER BY installed_rank'
```

Se houver divergência, interrompa a execução e confira a versão do código e o histórico. Não faça limpeza, baseline ou reparo automático.

## Testes de persistência descartáveis · H03-DB-05

Para verificar a candidata sem banco compartilhado, use JDK 21, Docker local e execute em `backend/`:

```sh
./mvnw -B -ntp -Ppostgres-it clean verify
```

No Windows, use `mvnw.cmd`. Não habilite `DVM_TEST_POSTGRES` nesse procedimento. O perfil adicional usa PostgreSQL descartável e credenciais sintéticas, preserva a V001 e falha caso Docker não esteja disponível. Confira sete casos efetivamente executados sem falhas ou omissões no relatório Failsafe e o [plano de testes](docs/TEST_PLAN.md). A candidata ainda requer evidência e aceite técnico.
