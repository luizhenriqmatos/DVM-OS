# Contexto do DVM OS

## Visão e origem

Segundo o contexto fornecido por Luiz Henrique, a Diretoria de Videomonitoramento (DVM) integra a estrutura da segurança pública da Bahia. O produto pretende reunir informações técnicas e administrativas para que as equipes consigam acompanhar o ciclo de vida de equipamentos e planejar intervenções. O [diagnóstico inicial](README.md) registra os limites da evidência disponível.

## Problemas a validar

Uma equipe consegue identificar qual equipamento originou um chamado? Consegue distinguir uma falha recorrente de uma ocorrência isolada? Há como saber quais intervenções ficaram pendentes e como foram calculados os indicadores? Essas perguntas orientam o levantamento. Os processos atuais da instituição ainda precisam ser descritos pelos responsáveis.

## Perfis candidatos

| Perfil | Necessidade provável | Limite a validar |
|---|---|---|
| Solicitante | Registrar e consultar solicitações | Visibilidade de chamados de terceiros |
| Técnico | Consultar ativos e documentar intervenções | Escopo dos equipamentos atribuídos |
| Operador | Acompanhar sinais e ocorrências | Acesso a localização e detalhes de rede |
| Gestor | Planejar manutenção e consultar indicadores | Detalhamento e exportação permitidos |
| Administrador | Manter acessos e parâmetros | Separação entre administração e consulta operacional |

Nenhum perfil concede permissões por si só. A instituição deve validar atribuições e escopos.

## Subsistemas e requisitos funcionais preliminares

O catálogo é candidato. Cada linha descreve uma capacidade a validar com dados sintéticos.

| ID | Subsistema | Capacidade proposta |
|---|---|---|
| RF01 | DVM Assets | Cadastrar, identificar e consultar equipamentos e seu estado cadastral |
| RF02 | DVM Tickets | Abrir chamado ligado a um ativo, acompanhar mudanças e registrar desfecho |
| RF03 | DVM Monitor | Exibir último sinal disponível, origem e horário, distinguindo ausência de leitura |
| RF04 | DVM Map | Consultar distribuição espacial de ativos conforme permissão |
| RF05 | DVM Reports | Gerar relatórios filtrados com período e critérios visíveis |
| RF06 | DVM Network | Associar equipamentos à infraestrutura de rede e consultar dependências |
| RF07 | DVM Events | Registrar ocorrências e vinculá-las a chamados quando pertinente |
| RF08 | DVM Knowledge | Publicar e localizar procedimentos técnicos revisados |
| RF09 | DVM Analytics | Calcular indicadores com fórmula, período e origem rastreáveis |
| RF10 | DVM Maintenance | Planejar intervenções e registrar execução e resultado por ativo |
| RF11 | DVM Integrations | Receber dados de fontes autorizadas e tratar repetições sem duplicá-los |

## Requisitos não funcionais propostos

- **Segurança e privacidade.** Negar acesso sem autorização explícita, limitar campos retornados e auditar alterações sem gravar conteúdo sensível.
- **Integridade.** Impedir identificadores duplicados e vínculos inválidos. Preservar o histórico após encerramento.
- **Manutenção.** Isolar regras por módulo e testar contratos e migrações de forma repetível.
- **Usabilidade.** Permitir navegação por teclado, leitura em telas pequenas e recuperação de erros sem perda desnecessária de dados.
- **Operação.** Medir latência, volume, disponibilidade e recuperação em cenário representativo. Metas, retenção e periodicidade de atualização estão pendentes.

## Restrições e dependências

A H01 foi aprovada. A decisão de reconstruir a fundação de forma incremental preserva o catálogo como proposta. O PROMPT 003 cobre apenas documentação, planejamento e versionamento local. A escolha de autenticação depende do provedor institucional e da matriz de acesso. Mapas e integrações dependem de classificação dos dados, autorização e contratos das fontes. Validar exigências legais, infraestrutura disponível e responsáveis por cada processo antes de usar dados institucionais.

## Decisões de negócio em aberto

| Referência | Pergunta para validação institucional | Impacto no aceite |
|---|---|---|
| D01 · RF10 · H07 | Pode haver manutenção preventiva sem chamado? | Se permitido, aceitar intervenção por ativo sem chamado. Caso contrário, exigir chamado válido. |
| D02 · RF07 · H11 | É permitido cadastrar eventos manualmente, sem monitoramento? | Se permitido, definir perfis e registrar origem manual. Caso contrário, exigir origem automatizada autorizada. |

Os dois caminhos são hipóteses. A decisão dos responsáveis deve preceder a implementação de cada regra.

## Glossário

- **Ativo** é um equipamento individual identificado no inventário.
- **Sinal** é uma leitura datada de uma fonte. **Evento** é uma ocorrência registrada. **Chamado** é uma solicitação acompanhada até o desfecho.
- **Intervenção** é uma ação de manutenção planejada ou realizada.
- **API** é o contrato de comunicação entre aplicações.
- **JPA** é a especificação Java para persistir objetos em estruturas relacionais.
- **Migração** é uma alteração versionada no esquema do banco.
- **Monólito modular** é uma aplicação implantada como unidade, com responsabilidades internas separadas.
