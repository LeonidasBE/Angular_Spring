## 🧪 Projeto de Aprendizado com Angular & Spring Boot

Este repositório é voltado para estudos e experimentações com diversas tecnologias, com foco principal em **Angular** e **Spring Boot**.

---

## 🚀 Objetivo

Este projeto surgiu como um laboratório pessoal para aprendizado contínuo e testes com diferentes stacks de desenvolvimento.  
Originalmente, ele utilizava:

- **Angular 5**
- **Spring Boot 1.5.10**
- **Java 8**

Como um **autodesafio**, decidi atualizar todo o stack para versões mais modernas:

- **Angular 19.2.25 e CLI 19.2.27**
- **Spring Boot 3.4.1**
- **Java 17 no helpdesk e 21 nos módulos Spring Cloud**

---

## Ambientes e versionamento

O GitHub guarda o código, os testes e os modelos de configuração. Cada instalação fornece as próprias credenciais. Para identificar uma publicação, registre o SHA do commit usado para gerar o JAR e o frontend.

| Ambiente | Configuração | Destino de `/api` |
|---|---|---|
| Desenvolvimento | Perfil `dev` e `helpdesk/.env` local | Proxy do Angular para `127.0.0.1:8082` |
| Testes do Helpdesk | Perfil `test`, chaves temporárias e MongoDB isolado | MockMvc |
| Servidor de laboratório | Perfil `prod` e variáveis do serviço | Proxy reverso para o Helpdesk |

Veja o [guia de ambientes](docs/ambientes.md) e a [revisão antes do commit](docs/antes-do-commit.md).

## Como executar e verificar o projeto

O repositório contém dois fluxos em desenvolvimento. A API de negócio usa JWT próprio e MongoDB. O experimento com Spring Cloud usa Eureka, Gateway e Keycloak. O serviço separado de chamados ainda responde apenas com uma saudação.

| Diretório | Porta | Dependências locais |
|---|---:|---|
| `angular/helpdesk` | 4200 | Node.js, npm e Chrome para testes |
| `helpdesk` | 8082 | Java 17, Spring Boot 3.4.1, MongoDB em 27017 |
| `discovery` | 8761 | Java 21, Spring Boot 3.5.4 |
| `ticket` | 8081 | Java 21, Eureka e emissor JWT do Keycloak |
| `gateway` | 9000 | Java 21, Eureka e cliente OIDC do Keycloak |

Use o JDK 21 para verificar todos os módulos. Execute os comandos PowerShell a partir da raiz. O primeiro build baixa dependências.

### API de negócio e frontend

Entre em `helpdesk`. Em um checkout novo, gere uma chave local uma única vez. O comando preserva qualquer arquivo existente.

```powershell
Set-Location helpdesk
if (!(Test-Path .env)) {
    node -e "require('fs').writeFileSync('.env','JWT_SECRET='+require('crypto').randomBytes(32).toString('base64'),{flag:'wx'})"
}
.\mvnw.cmd "-Dspring-boot.run.profiles=dev" spring-boot:run
```

O perfil `dev` lê `helpdesk/.env` como propriedades Java. Consulte [as variáveis](helpdesk/.env.example). O padrão mantém o MongoDB local em `helpdesk` e permite a origem `http://localhost:4200`. Para criar um administrador ausente, defina `ADMIN_ENABLED=true`, `ADMIN_EMAIL` e `ADMIN_PASSWORD` apenas na primeira inicialização e remova essas variáveis depois. Contas existentes mantêm a senha. Troque manualmente qualquer senha antiga conhecida.

O perfil padrão `prod` exige `MONGODB_URI` e `JWT_SECRET` no ambiente. Use 32 bytes aleatórios em Base64. Defina `CORS_ORIGINS` com origens exatas separadas por vírgula. Sem configuração, nenhuma origem externa é aceita. A troca de chave exige novo login.

Antes do login, faça `GET /api/csrf` (204). Preserve o cookie `XSRF-TOKEN` e copie seu valor para o cabeçalho `X-XSRF-TOKEN` em POST, PUT, PATCH e DELETE. O Angular faz isso pela mesma origem. Token CSRF ausente ou inválido retorna 403.

Use `POST /api/auth` com email e password. Envie o JWT diretamente em `Authorization` ou com o prefixo `Bearer `. Renove com `POST /api/refresh` antes de sete dias. Cada renovação gera outro token e o anterior continua válido até expirar. Falhas de autenticação retornam 401.

Para testar, inicie um MongoDB descartável em `127.0.0.1:27992` com diretório de dados vazio. Em `helpdesk`, execute `.\mvnw.cmd clean verify` sem sobrescrever configurações Spring. Os testes usam bancos com nomes aleatórios e chaves temporárias.

Em outro terminal, execute o frontend com o Angular CLI local.

```powershell
Set-Location angular/helpdesk
npm.cmd ci
npm.cmd start
```

Abra `http://localhost:4200`. O [proxy de desenvolvimento](angular/helpdesk/proxy.conf.json) encaminha as chamadas de `/api` para o Helpdesk. A porta 8080 continua reservada ao Keycloak. No servidor, configure o encaminhamento no servidor web.

### Experimento Spring Cloud

Prepare um Keycloak local em `http://localhost:8080/realms/helpdesk` com cliente confidencial `gateway`, escopos `openid profile email` e retorno local `http://localhost:9000/login/oauth2/code/keycloak`. Configure o segredo do cliente no ambiente do gateway por `KEYCLOAK_CLIENT_SECRET`. O repositório não fornece um realm pronto. Execute cada linha em um terminal separado.

```powershell
.\discovery\mvnw.cmd -f discovery/pom.xml spring-boot:run
.\ticket\mvnw.cmd -f ticket/pom.xml spring-boot:run
.\gateway\mvnw.cmd -f gateway/pom.xml spring-boot:run
```

A rota explícita para `ticket` está comentada. A descoberta automática e o repasse de tokens ainda precisam de verificação integrada.

Consulte os [resultados da fase 1](docs/fase-1.md) e o [diagnóstico da fase 0](docs/fase-0.md) para reproduzir os testes, conferir o mapa HTTP e consultar as pendências.

## Próximos passos

Priorizar segurança, testes de regressão e integridade dos chamados. A extração de serviços, CI/CD, Redis e monitoramento permanecem como objetivos de estudo.

---

## ⚠️ Aviso

Este projeto **não** é uma aplicação de produção.  
Funciona como um **"Frankenstein de testes"** — um ambiente totalmente livre para **experimentar, quebrar e reconstruir**.

---

## 🤝 Contribuições

Mesmo sendo um projeto pessoal, feedbacks, sugestões ou ideias são sempre bem-vindos!  
Sinta-se à vontade para abrir issues ou pull requests. 😊

---
