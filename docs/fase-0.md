# Fase 0 · Referência para a refatoração

Inspeção em 22/12/2026, Windows e PowerShell, revisão `18939c6`. O objetivo é reproduzir o estado anterior às correções. Os resultados abaixo não medem cobertura nem validam o fluxo ponta a ponta.

## Ambiente e resultados

Temurin 21.0.10, Maven 3.9.11 pelo wrapper, Node 24.21.0, npm 12.2.0, Angular Core 19.1.4, CLI 19.1.5 e Chrome Headless 159. O Docker Engine estava indisponível. Não havia serviços nas portas locais do projeto no início da verificação.

| Componente | Resultado | Interpretação |
|---|---|---|
| discovery | `verify` passou, 1 teste | O servidor precisa do bean ApplicationInfoManager. Desativar o cliente Eureka por completo quebrou o primeiro ensaio. A configuração original passou. |
| ticket | `verify` passou, 1 teste | A tentativa de conexão com Eureka em 8761 falhou sem reprovar o teste de contexto. Registro e autenticação seguem sem validação integrada. |
| gateway | 1 erro de contexto, empacotamento com `-DskipTests` passou | A descoberta OIDC em `http://localhost:8080/realms/helpdesk/.well-known/openid-configuration` recebeu conexão recusada. Repetir com o realm ativo. |
| helpdesk | Em cópia limpa com MongoDB 8.0.12 na porta 27992, `verify` passou com 2 testes. Sem banco, ambos falharam. No checkout original, a compilação dos testes falhou. | O checkout inclui classes antigas em `target/classes/com/leonidas/helpdesk`. As fontes usam `com.leonidas.HelpDesk`. A diferença entre os dois ensaios aponta para interferência dos artefatos antigos no Windows. |
| Angular | Build concluído. 17 testes executados, 5 passaram e 12 falharam. | Há falhas de injeção de HttpClient no TestBed. Revisar também a expectativa de título em `app.component.spec.ts`, ausente no template. |

O build Angular avisou que não localizou seis folhas de estilo na etapa de compilação, incluindo Bootstrap e AdminLTE. Conferir a renderização no navegador antes de concluir que os estilos faltam em execução. O npm bloqueou scripts de instalação de quatro dependências e concluiu a instalação sem liberar esses scripts.

## Reprodução a partir da raiz

Use um terminal PowerShell por etapa. Os testes do gateway exigem o Keycloak descrito no [README](../README.md). Para diagnóstico, o comando de empacotamento separado permite distinguir uma falha de contexto de uma falha de compilação.

```powershell
.\discovery\mvnw.cmd -f discovery/pom.xml verify
.\ticket\mvnw.cmd -f ticket/pom.xml verify
.\gateway\mvnw.cmd -f gateway/pom.xml verify
.\gateway\mvnw.cmd -f gateway/pom.xml -DskipTests package
```

O `helpdesk` não inclui `.mvn/wrapper/maven-wrapper.properties`. Para manter intactos os artefatos versionados, copie somente as fontes e o POM para um diretório temporário. Use uma instância MongoDB descartável em 127.0.0.1 na porta indicada. A inicialização grava uma conta administrativa. Verifique se não há configurações externas de conexão apontando para outro banco.

```powershell
$work = New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid().ToString()))
Copy-Item helpdesk/src,helpdesk/pom.xml -Destination $work.FullName -Recurse
.\discovery\mvnw.cmd -f "$($work.FullName)/pom.xml" "-Dspring.data.mongodb.port=27992" "-Dspring.data.mongodb.database=helpdesk_phase0" verify
```

Consulte `target/surefire-reports` dentro de cada diretório de build. Evite publicar os logs brutos, que podem conter informações sensíveis.

```powershell
Set-Location angular/helpdesk
npm.cmd ci --no-audit --no-fund
npm.cmd run build
npm.cmd test -- --watch=false --browsers=ChromeHeadless
```

## Contratos HTTP atuais

Mapeamento estático dos controllers. Os perfis refletem as anotações atuais e não garantem autorização por proprietário. O cliente legado envia o token diretamente em `Authorization`. O serviço experimental usa o emissor do Keycloak.

| Método | Caminho | Perfil ou finalidade |
|---|---|---|
| POST | `/api/auth` | Público, login |
| POST | `/api/refresh` | Autenticado, renovação |
| POST, PUT | `/api/user` | ADMIN, criar ou atualizar |
| GET, DELETE | `/api/user/{id}` | ADMIN, consultar ou excluir |
| GET | `/api/user/{page}/{count}` | ADMIN, listar |
| POST, PUT | `/api/ticket` | CUSTOMER, criar ou atualizar |
| DELETE | `/api/ticket/{id}` | CUSTOMER |
| GET | `/api/ticket/{id}` | CUSTOMER ou TECHNICIAN |
| GET | `/api/ticket/{page}/{count}` | CUSTOMER ou TECHNICIAN |
| GET | `/api/ticket/{page}/{count}/{number}/{title}/{status}/{priority}/{assigned}` | CUSTOMER ou TECHNICIAN, filtros posicionais |
| PUT | `/api/ticket/{id}/{status}` | CUSTOMER ou TECHNICIAN, recebe também um corpo de chamado |
| GET | `/api/ticket/summary` | CUSTOMER ou TECHNICIAN |
| GET | `/` no serviço ticket, porta 8081 | Saudação de demonstração |

Os demais caminhos da tabela pertencem ao helpdesk na porta 8082. A busca usa zero para número ausente e `uninformed` nos filtros textuais vazios. O Angular aponta para 8080. Não há rota explícita ativa no gateway para a API legada.

## Decisões e sequência proposta

1. Preservar os contratos durante a caracterização. Adiar a extração do domínio de chamados até cobrir propriedade, transições e histórico.
2. Tratar primeiro credenciais versionadas, inicialização administrativa e exposição de senhas. Testar autorização com dois clientes distintos.
3. Corrigir o wrapper do helpdesk e retirar artefatos gerados do controle de versão em mudança própria. Verificar o build em checkout novo no Windows.
4. Isolar MongoDB e a descoberta OIDC nos testes. Manter uma verificação integrada com serviços reais separada. Corrigir os provedores HTTP e as expectativas dos testes Angular.
5. Antes de declarar o ambiente integrado, verificar login, criação, consulta, alteração de status e histórico pela interface. No fluxo experimental, verificar registro no Eureka, login OIDC e encaminhamento pelo gateway.
