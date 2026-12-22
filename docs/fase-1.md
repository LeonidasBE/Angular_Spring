# Fase 1 — Build e autenticação

Em 22/12/2026, o Helpdesk passou em `clean verify` com JDK 21, Maven 3.9.11 e MongoDB 8.0.12 isolado em 127.0.0.1 na porta 27992. Os nove testes passaram. A remoção dos 31 arquivos gerados do índice permite reconstruir o módulo sem reutilizar classes antigas.

O MockMvc exercitou login com BCrypt, renovação nas duas formas de cabeçalho, consulta autenticada, respostas 401 e preflight CORS. Testes adicionais verificaram o prazo de sete dias, tokens sem validade ou com outra assinatura, serialização de chamados e histórico e ausência do inicializador em produção mesmo com a opção ligada.

O DTO UserResponse limita os dados públicos a id, email e profile. A anotação de escrita no campo password protege referências aninhadas sem mudar o armazenamento no MongoDB. A atualização sem nova senha mantém o hash existente.

Discovery e Ticket passaram em `verify`. Gateway passou com `-DskipTests verify`. A integração Keycloak ficou para outra fase. O build Angular passou. No ChromeHeadless, 5 testes passaram e 12 falharam por falta de provedor, como na fase 0. A integração pelo navegador continua pendente.

## Próximos passos

- Rotacionar o segredo no próprio Keycloak antes de reutilizar o cliente. A remoção do YAML preserva o histórico Git.
- Revisar as credenciais dos administradores antigos, sem sobrescrever contas automaticamente.
- Validar autorização de chamados com dois clientes distintos e corrigir o TestBed do Angular.
- Ver o [README](../README.md) para configuração e execução. O diagnóstico da fase 0 é histórico.
