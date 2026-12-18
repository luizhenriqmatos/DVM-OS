# Arquitetura proposta

## Limites da decisão

A reconstrução controlada foi aprovada após a H01. O desenho abaixo é uma proposta técnica. O monólito modular foi aprovado no PROMPT 008. Provedor, permissões e regras institucionais ainda precisam de validação.

## Fundação incremental

- **H03-FE** entrega uma interface autônoma com dados fictícios, sem API, autenticação ou banco. A estrutura organiza a inicialização e as rotas em `src/app`, a estrutura visual compartilhada em `src/layout` e as telas provisórias em `src/pages`.
- **H03-BE** entrega uma API mínima com contrato verificável e inicialização independente de armazenamento e interface.
- **H03-DB** integra persistência ao backend em ambiente isolado autorizado. Só então avaliar a integração completa com identidade em H04 e o primeiro cadastro em H05.

### Matriz instalada na H03-FE

Consulta aos metadados públicos do [registro npm](https://registry.npmjs.org/) durante o PROMPT 003. Node.js 24.22.3 foi observado no ambiente. As faixas declaradas em `engines` e `peerDependencies` permitem a combinação direta abaixo. O PROMPT 004-B confirmou a árvore direta com npm ls, a reinstalação pelo lockfile, os testes e o build.

| Finalidade | Versões instaladas | Verificação |
|---|---|---|
| Interface | React e React DOM 19.3.1, React Router 8.5.5 | O roteador exige Node ≥22.22 e React e React DOM ≥19.2.7 |
| Tipos | @types/react 19.3.4 e @types/react-dom 19.3.0 | Os tipos do DOM aceitam os tipos React 19.3.x |
| Build | Vite 8.4.4 e @vitejs/plugin-react 6.3.1 | O plugin requer Vite 8 e ambos aceitam Node 24 |
| Estilos | tailwindcss e @tailwindcss/vite 4.3.5 | O plugin aceita Vite 8 |
| Análise | TypeScript 6.0.3 em modo estrito, ESLint 10.17.0 e typescript-eslint 8.76.0 | O adaptador aceita ESLint 10 e TypeScript ≥4.8.4 e <6.1.0, excluindo 7.0.2 |
| Testes | Vitest 5.1.2 e jsdom 31.3.0 | Vitest aceita Vite 8. O jsdom exige ao menos Node 24.15 na série 24 |
| Interface em teste | @testing-library/react 16.3.3 e @testing-library/dom 10.4.2 | A biblioteca para React aceita React 19 e requer DOM 10 |

Os ícones locais de lucide-react 1.94.0 mantêm a navegação consistente sem fontes ou imagens externas. A identidade visual é provisória.

Em `frontend/src`, `main.tsx` inicia o BrowserRouter. O catálogo de `app/catalog.ts` alimenta menu, busca e rotas de `app/routes`. Cada nome gera um caminho em minúsculas, como `/assets`. Uma página compartilhada com carregamento sob demanda evita duplicar onze telas provisórias. O servidor que hospedar a aplicação precisará encaminhar URLs internas para `index.html`.

O layout usa diálogo nativo abaixo de 1024 px para controlar foco e Escape. A pasta `components` guarda a ilustração SVG e o tratamento de erros de renderização. A pasta `styles` reúne CSS e Tailwind. A suíte de `test` usa jsdom e requer validação visual complementar em navegador. Ver [plano de testes](TEST_PLAN.md).

## Organização

O projeto adota um monólito modular Java com Spring Boot e uma interface React. Uma única aplicação de backend simplifica transações e operação inicial. O custo é compartilhar recursos e ciclos de implantação. Reavaliar a separação de processamento de sinais quando houver medidas de carga.

```mermaid
flowchart LR
  U[Usuário] --> Web[React e TypeScript]
  Web -->|HTTPS e JSON| API[API Spring Boot]
  API --> A[Assets e Network]
  API --> T[Tickets e Maintenance]
  API --> L[Map, Reports, Analytics e Knowledge]
  API --> E[Monitor, Events e Integrations]
  T -->|Consulta por ID| A
  L -->|Consultas autorizadas| A
  E -->|Referência de ativo| A
  A --> DB[(PostgreSQL)]
  T --> DB
  L --> DB
  E --> DB
```

Os agrupamentos facilitam a leitura. Cada subsistema do [catálogo](../CONTEXTO.md) mantém fronteira própria. Assets responde pela identidade do equipamento, Network pelas relações de rede e Monitor pelas leituras. Events registra ocorrências. Tickets controla o atendimento e Maintenance as intervenções. Map, Reports e Analytics usam consultas autorizadas. Knowledge mantém procedimentos e Integrations adapta fontes externas.

## Camadas por módulo

| Camada | Responsabilidade |
|---|---|
| Interface HTTP | Validar formato, converter entradas e saídas e traduzir erros |
| Aplicação | Autorizar o caso de uso, coordenar módulos e delimitar transações |
| Domínio | Aplicar invariantes e transições permitidas |
| Infraestrutura | Implementar persistência JPA e adaptadores externos |

O frontend organiza rotas e formulários por capacidade. A validação local orienta o usuário. O servidor repete as verificações relevantes e decide o acesso. Módulos chamam contratos públicos internos e evitam importar repositórios ou entidades alheios.

## Exemplo de abertura de chamado

```mermaid
sequenceDiagram
  participant UI as Interface
  participant T as Tickets
  participant A as Assets
  participant DB as PostgreSQL
  UI->>T: Solicitar abertura com ID do ativo
  T->>T: Verificar identidade e permissão
  alt Acesso negado
    T-->>UI: Recusar sem expor dados do ativo
  else Acesso permitido
    T->>A: Consultar ativo no escopo autorizado
    A-->>T: Resultado da consulta
    alt Ativo elegível
      T->>DB: Gravar chamado e histórico na mesma transação
      DB-->>T: Confirmar gravação
      T-->>UI: Retornar identificador e estado inicial
    else Ativo indisponível
      T-->>UI: Rejeitar sem gerar chamado
    end
  end
```

## Contratos, persistência e identidade

- Propor API REST com JSON sobre HTTPS, paginação, filtros explícitos e erros com código estável e identificador de correlação. Documentar o contrato antes de integrar a interface. Evitar expor entidades JPA diretamente.
- Começar com PostgreSQL compartilhado e tabelas sob responsabilidade de cada módulo. Aplicar unicidade e integridade referencial no banco. Avaliar concorrência entre alteração de ativo e abertura de chamado. Usar Flyway com ordem global de migrações, sem editar migrações já aplicadas. Testar atualização e recuperação em base descartável autorizada.
- Avaliar provedor institucional via OpenID Connect e Spring Security. Para uso no navegador, considerar sessão de servidor com cookie Secure, HttpOnly e SameSite e proteção CSRF nas escritas. Validar expiração e encerramento. Autorizar por ação e objeto, com negação por padrão. Auditar ator, ação, instante, referência e resultado, sujeitos à política de retenção.

## Decisões pendentes e riscos

Manter em aberto a obrigatoriedade de chamado em Maintenance e a origem manual em Events. As decisões D01 e D02 do [contexto](../CONTEXTO.md) afetam contratos, validações e vínculos persistidos.

| Decisão | Risco | Evidência necessária |
|---|---|---|
| Avaliar eventual cópia da CORE-004 e validar versões | Incompatibilidade ou retrabalho | Fonte, manifestos, lockfiles e testes reproduzidos |
| Definir identidade, escopos e auditoria | Acesso indevido a ativos e mapas | Matriz aprovada e regras de classificação e retenção |
| Definir ingestão e consultas | Leituras antigas tratadas como atuais ou sobrecarga | Volumes, frequência, metas e tolerância a atrasos |
| Definir operação e recuperação | Perda de histórico ou indisponibilidade | Política de backup e ensaio de restauração |

## H03-BE · Fundação do servidor

| Componente | Versão validada | Decisão |
|---|---|---|
| Debian GNU/Linux | 13, amd64 | Execução sem privilégios administrativos |
| OpenJDK | 21.0.13 LTS | Compilação com release 21. O POM pai do Spring Boot define 17 como base |
| Maven Wrapper | 3.3.4, only-script | Maven 3.9.11 fixado e verificado por SHA-256 |
| Spring Boot | 4.2.1 | Versão estável do Maven Central, pai e plugin de empacotamento alinhados |
| Spring Framework e Tomcat embarcado | 7.1.1 e 11.0.30 | Fornecidos pelo starter Web MVC |
| Actuator | 4.2.1 | Saúde agregada, sem descoberta, componentes, detalhes ou grupos de sondagem |
| Spring Boot Test e JUnit Jupiter | 4.2.1 e 6.1.3 | Escopo de teste, servidor real em porta aleatória |

A matriz registra a combinação exercitada. As referências são o [POM pai](https://repo.maven.apache.org/maven2/org/springframework/boot/spring-boot-starter-parent/4.2.1/spring-boot-starter-parent-4.2.1.pom) e o [BOM](https://repo.maven.apache.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom). O namespace provisório `example.dvm` não representa um domínio institucional.

Em `backend/src/main/java/example/dvm`, `DvmApplication` inicia o servidor e delimita a descoberta de componentes. `shared/http/HttpErrors` preserva status e cabeçalhos de erros MVC tratados pelo Spring e gera Problem Details (RFC 9457) sem copiar mensagens internas. A configuração está em `src/main/resources/application.properties`. Apenas a interface de loopback é usada. A saúde verifica a aplicação local e não atesta disponibilidade de câmeras ou serviços externos.

Quando autorizados, os módulos serão pacotes irmãos sob `example.dvm`. Assets será responsável pelo inventário, Tickets pelo atendimento, Maintenance por intervenções, Network por dependências de rede e Monitor pelas leituras. Map, Reports, Events, Knowledge, Analytics e Integrations seguirão as responsabilidades do catálogo. Cada módulo exporá contratos de aplicação e manterá domínio, adaptadores HTTP e infraestrutura internos conforme a necessidade. Apenas responsabilidades técnicas comuns pertencem a `shared`. Não há pacotes de negócio vazios, persistência, JPA ou autenticação. A saúde não recebe DTOs de entrada que justifiquem Bean Validation.

## PostgreSQL local independente · H03-DB-02

O único serviço do Compose usa `postgres:17.12-bookworm@sha256:d37cf83f425854e3332fe14def56d7f1562ee512fe7b7888b9754e3b62d32a85`. A rede bridge dedicada `dvm_data` contém apenas o PostgreSQL. A publicação TCP limita o acesso pelo host a 127.0.0.1 na porta 5432. A rede permite saída e outros contêineres anexados a ela poderiam alcançar o serviço. Não conectar serviços adicionais.

O banco de desenvolvimento `dvm_os_dev` usa `dvm_postgres_data` em `/var/lib/postgresql/data`. Sem reinício automático, o serviço verifica prontidão com pg_isready a cada 5 s, timeout de 5 s, 10 tentativas e carência inicial de 10 s.

A imagem lê POSTGRES_PASSWORD_FILE de uma montagem somente leitura. O arquivo local não é um cofre criptografado. Proteger o host e o acesso ao daemon. Docker rootless depende do mapeamento de usuários e da visibilidade do arquivo pelo daemon. Revalidar permissões ao trocar de ambiente. O login inicial, `dvm_provisioner`, é superusuário de inicialização, exclusivo de provisionamento. Na DB-02 a API ainda não usava o banco.

## H03-DB-03 · Conexão JDBC

O Spring Boot 4.2.1 gerencia spring-boot-starter-jdbc, Spring JDBC 7.1.1, HikariCP 7.1.0 e org.postgresql:postgresql 42.7.15 em runtime. Sem JPA ou inicialização automática por schema.sql e data.sql.

A criação automática de DataSource fica desativada. Apenas LocalDatabase em shared/database cria o pool no perfil local, rejeitando a combinação com nodb, perfil padrão. As três variáveis JDBC do [README](../README.md) são obrigatórias. A URL aceita apenas loopback IPv4, porta explícita e dvm_os_dev sem parâmetros. O pool usa até três conexões, espera de 4 s por conexão, timeout TCP de conexão de 3 s e leitura de 5 s. Não são um limite global de inicialização.

Antes de liberar o pool, a aplicação executa SELECT 1 e valida banco, usuário, esquema e atributos administrativos. Uma falha encerra a inicialização sem fallback. O Actuator mantém apenas saúde agregada. A conta da aplicação não pode ser substituída pelo provisionador ou migrador.

O provisionador é dono de dvm. Em dvm_os_dev retiramos CONNECT e TEMPORARY de PUBLIC, pois privilégios herdados permitiriam tabelas temporárias. Ambos os logins receberam CONNECT e USAGE em dvm, apenas dvm_migrator recebeu CREATE no esquema. Nenhum é membro de outros papéis ou recebe administração. Os privilégios padrão em outros bancos do cluster ficaram intactos. Os arquivos locais 600 são a origem dos segredos. Proteger também o ambiente do processo. Não há tabelas de negócio nem permissões DML definidas.

## H03-DB-04 · Migrações

O Spring Boot 4.2.1 gerencia flyway-core e flyway-database-postgresql 12.11.0. A API direta dispensa o starter e mantém a inicialização explícita em LocalDatabase. O bean Flyway depende do pool já validado de dvm_app. Reutiliza apenas a URL local e abre conexões próprias com DVM_MIGRATION_USERNAME obrigatório igual a dvm_migrator e DVM_MIGRATION_PASSWORD externo. O processo local tem acesso às duas credenciais. Os limites do pool Hikari não se aplicam à conexão do Flyway.

Em local, o método de inicialização migrate valida nomes e histórico, inclusive versões futuras desconhecidas, e aplica scripts pendentes de classpath:db/migration em ordem crescente. Uma falha cancela a inicialização. Clean, baseline automático, execução fora de ordem e criação de esquemas estão desabilitados. Em nodb não há bean de conexão ou migração. O histórico dvm.flyway_schema_history pertence ao migrador. V001 verifica o contexto sem recriar dvm ou definir estruturas de negócio.

Conceder DML por objeto em migrações futuras conforme cada contrato. Evitar concessões gerais que incluam o histórico. A V001 não concede privilégios. Nenhum ajuste nos demais bancos do cluster. Antes de compartilhar o ambiente, revisar o CONNECT herdado em postgres e template1 e as regras trust internas ao contêiner.

## Escopo aceito no PROMPT 018

Luiz Henrique aprovou para desenvolvimento local os incrementos concluídos H03-DB-01 a H03-DB-04, do ambiente PostgreSQL à execução do Flyway. H03-DB segue em desenvolvimento e a produção permanece fora do aceite.

Dois limites afetam a evolução. **HDB-AUD-006** registra que a espera de prontidão do PostgreSQL não limita a duração total dos comandos Docker no auxiliar de testes. **HDB-AUD-007** registra que a V001 exige banco dvm_os_dev, usuário dvm_migrator e esquema dvm. Definir a estratégia para outros ambientes antes de alterar esses nomes, preservando a V001 e seu checksum. Os [dez achados](BACKLOG.md) permanecem abertos.
