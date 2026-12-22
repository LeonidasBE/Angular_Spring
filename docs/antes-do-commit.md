# Revisão antes do commit

Base local em 22/12/2026 — branch `master`, revisão `18939c6`. O conjunto inclui as mudanças da [fase 1](fase-1.md) e a separação de ambientes. Este registro descreve o estado anterior ao PR da [issue #4](https://github.com/LeonidasBE/Angular_Spring/issues/4). Os comandos de preparação abaixo são históricos.

## O que conferir

- **Índice antes do commit** — 41 remoções de rastreamento, sendo 31 arquivos de `helpdesk/target`, nove de `.idea` e o `helpdesk/HELP.md` gerado. Os arquivos da IDE e o HELP permanecem no computador. O Maven recria o conteúdo de target.
- **Alterações a adicionar** — regras do Git, wrapper, segurança JWT, perfis, testes, documentação, proxy Angular, variáveis do Gateway e Ticket e modelos de servidor. A remoção do filtro CORS antigo faz parte da centralização no Spring Security.
- **Arquivos privados** — conferir que o `helpdesk/.env` real, certificados, logs, builds e arquivos privados do servidor estejam fora do índice. Os modelos devem conter apenas valores públicos ou campos vazios.
- **Histórico** — a remoção de credenciais do código atual preserva os commits antigos. A chave JWT local foi renovada. Antes de publicar, rotacione no Keycloak o segredo que foi versionado e revise as contas administrativas legadas.

## Perfis do Helpdesk

| Perfil | Ativação | Banco e credenciais |
|---|---|---|
| `dev` | `SPRING_PROFILES_ACTIVE=dev` ou argumento do Maven no README | Lê `helpdesk/.env` a partir da pasta do módulo. MongoDB local por padrão. Administrador somente com opção explícita |
| `test` | Recursos de teste do Maven | Banco aleatório em 127.0.0.1 na porta 27992 e chave temporária |
| `prod` | Padrão da aplicação. Recomenda-se configurar explicitamente no serviço | `MONGODB_URI` e `JWT_SECRET` fornecidos pelo servidor. Inicialização de administrador desativada |

Use um perfil por execução. Mantenha o mesmo código nos ambientes. O GitHub recebe os modelos públicos. O servidor recebe artefatos identificados pelo SHA e configuração privada. Veja [ambientes e publicação](ambientes.md).

## Verificações realizadas

| Componente | Resultado |
|---|---|
| Helpdesk | 9 testes passaram na fase 1 com MongoDB isolado |
| Discovery | 1 teste passou na fase 1 |
| Ticket | 1 teste passou após externalizar URLs e endereço de registro |
| Gateway | Empacotamento com testes pulados. Keycloak pendente |
| Angular | Build passou. Proxy de desenvolvimento validado com serviço temporário em 8082, preservando `/api/user/1` |
| Angular e API reais | Fluxo completo pelo navegador pendente. Última suíte da fase 1 teve 5 sucessos e 12 falhas de injeção |

### Reproduzir a partir da raiz

Antes de executar, prepare o MongoDB descartável conforme o [README](../README.md). Use um terminal sem variáveis de produção.

```powershell
.\helpdesk\mvnw.cmd -f helpdesk/pom.xml clean verify
.\discovery\mvnw.cmd -f discovery/pom.xml verify
.\ticket\mvnw.cmd -f ticket/pom.xml verify
.\gateway\mvnw.cmd -f gateway/pom.xml -DskipTests package
Push-Location angular/helpdesk
npm.cmd ci
npm.cmd run build
npm.cmd test -- --watch=false --browsers=ChromeHeadless
Pop-Location
```

## Preparar o commit depois da revisão

Primeiro, confira os nomes. Os dois últimos comandos devem mostrar, respectivamente, as regras de exclusão e uma lista vazia.

```powershell
git status --short --untracked-files=all
git diff --cached --stat
git check-ignore -v helpdesk/.env server/private/helpdesk.env .idea/misc.xml
git ls-files -ci --exclude-standard
```

Se o conjunto estiver correto, adicione os caminhos abaixo. As 41 remoções já estão no índice. Confira o diff localmente, pois as linhas removidas podem conter credenciais antigas.

```powershell
git add -- .gitignore README.md docs server/*.env.example
git add -- helpdesk/.env.example helpdesk/.mvn/wrapper/maven-wrapper.properties helpdesk/src
git add -- gateway/src/main/resources/application.yml ticket/src/main/resources/application.yml
git add -- angular/helpdesk/README.md angular/helpdesk/angular.json angular/helpdesk/proxy.conf.json angular/helpdesk/src/app/services/helpdesk.api.ts
git diff --cached --check
git diff --cached --stat
git diff --cached
git status --short
```

Depois de revisar todo o conteúdo, a mensagem sugerida para este conjunto é

```powershell
git commit -m "feat: proteger JWT e separar configuracoes locais e de servidor"
```

Registre `git rev-parse HEAD` ao gerar os artefatos. A publicação no GitHub e a implantação no servidor são etapas separadas.
