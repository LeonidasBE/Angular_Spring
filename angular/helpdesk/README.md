# Helpdesk Angular

O frontend usa Angular 19 e chama a API pelo caminho relativo `/api`. Consulte o [README da raiz](../../README.md) para iniciar o backend com o perfil `dev`.

## Desenvolvimento

Na pasta `angular/helpdesk`, execute `npm.cmd ci` e depois `npm.cmd start`. Abra http://localhost:4200. A configuração `development` do Angular CLI carrega [proxy.conf.json](proxy.conf.json) e encaminha `/api/**` para http://127.0.0.1:8082.

## Build e testes

- `npm.cmd run build` usa a configuração `production` e gera `dist/helpdesk/browser`. O servidor web precisa encaminhar `/api/` para o backend.
- `npm.cmd test -- --watch=false --browsers=ChromeHeadless` executa a suíte. Consulte as falhas conhecidas na [fase 1](../../docs/fase-1.md).
- `npm.cmd exec -- ng generate component nome` cria um componente com a CLI instalada no projeto.

As configurações Angular são independentes dos perfis Spring. Nunca inclua segredos no código, nos arquivos de configuração do frontend ou nos assets. Veja o [guia de ambientes](../../docs/ambientes.md).
