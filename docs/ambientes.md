# Ambientes e publicação

## O que pertence a cada lugar

| Local | Conteúdo | Tratamento |
|---|---|---|
| GitHub | Fontes, testes, POMs, wrappers, `package-lock.json`, YAMLs, proxy de desenvolvimento e modelos `*.env.example` | Revisar em cada alteração |
| Computador | `helpdesk/.env`, IDE, logs, dependências e builds | Ignorados pelo Git. Manter a chave de desenvolvimento só no computador |
| Servidor | Variáveis privadas de cada serviço, certificados, dados e backups | Manter fora do checkout, com acesso restrito à conta do serviço |
| Publicação | JAR executável, arquivos do Angular e SHA da revisão | Gerar a partir do mesmo commit e guardar a versão anterior para retorno |

Os arquivos em `angular/helpdesk/src/assets/bower_components` incluem diretórios `dist` usados pela aplicação. Eles continuam versionados. A saída do build fica em `angular/helpdesk/dist`.

## Desenvolvimento

Siga o [README](../README.md) para gerar a chave e iniciar os processos. Execute o Helpdesk a partir da pasta do módulo para que o perfil `dev` encontre `.env`. Use o formato `NOME=valor`, sem comandos de shell. O [modelo local](../helpdesk/.env.example) lista as opções. Variáveis de ambiente do processo têm precedência sobre o arquivo.

Para testar outra porta da API, copie o proxy do Angular para `proxy.local.json` dentro de `angular/helpdesk`, ajuste o destino e execute `npm.cmd start -- --proxy-config proxy.local.json`. O conteúdo entregue ao navegador é público.

## Servidor de laboratório

1. Escolha uma revisão verificada e registre `git rev-parse HEAD` em um checkout limpo. Gere os artefatos com os comandos do [guia de revisão](antes-do-commit.md). Use o JAR executável de `helpdesk/target` e o conteúdo de `angular/helpdesk/dist/helpdesk/browser`.
2. Use o [modelo do Helpdesk](../server/helpdesk.env.example) para configurar o ambiente do serviço. Os modelos são referências. O Spring em `prod` não lê esses arquivos automaticamente. Injete as variáveis pelo gerenciador do serviço antes de executar `java -jar caminho-do-jar`.
3. Defina a URI do banco do servidor e uma chave própria de 32 bytes aleatórios em Base64. Mantenha a chave entre publicações para preservar sessões. A rotação encerra as sessões anteriores. O perfil `prod` não cria administrador. Um banco novo precisa de provisionamento separado.
4. Publique o Angular na raiz do site via HTTPS. Encaminhe `/api/` para a porta do Helpdesk preservando o caminho, os cookies e os cabeçalhos `Authorization` e `X-XSRF-TOKEN`. Use `index.html` como fallback somente para as rotas do frontend. Para a mesma origem, deixe `CORS_ORIGINS` vazio. Use a mesma origem para o login do Angular. Configurar CORS por si só não habilita o envio de cookies entre origens.
5. Confira se `POST /api/refresh` sem CSRF retorna 403. Após `GET /api/csrf`, repita com o cookie e o cabeçalho CSRF, sem JWT, e verifique o retorno 401 e faça login com uma conta de teste. Se necessário, restaure os dois artefatos da versão anterior após verificar compatibilidade com o banco.

### Experimento Spring Cloud

Discovery usa `SERVER_PORT` com padrão 8761. Configure [Gateway](../server/gateway.env.example) e [Ticket](../server/ticket.env.example) separadamente. Preencha o emissor do realm em `KEYCLOAK_ISSUER_URI`, a URL completa do Eureka terminada em `/eureka/` em `EUREKA_URL` e o nome resolvível de cada serviço em `EUREKA_HOSTNAME`. Se preferir registrar IP, use `EUREKA_PREFER_IP=true` e informe `EUREKA_IP` alcançável pelos demais serviços. Os padrões locais usam loopback.

O segredo do cliente pertence somente ao Gateway. Rotacione a credencial antiga no Keycloak antes de reutilizar o cliente. O histórico do Git ainda contém valores antigos. A integração OIDC continua pendente.
