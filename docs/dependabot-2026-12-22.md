# Dependabot · Angular_Spring

Consulta de 22/12/2026 à [API de alertas abertos](https://github.com/LeonidasBE/Angular_Spring/security/dependabot) da master em 18939c6. O PR #5 não altera os manifestos de dependências. Os 176 alertas correspondem a 164 avisos GHSA distintos. Um aviso pode afetar mais de um pacote ou intervalo.

| Escopo no GitHub | Crítica | Alta | Média | Baixa | Total |
|---|---:|---:|---:|---:|---:|
| Angular · desenvolvimento | 4 | 68 | 54 | 14 | 140 |
| Angular · execução | 0 | 16 | 7 | 0 | 23 |
| Helpdesk · execução | 0 | 5 | 8 | 0 | 13 |
| Total | 4 | 89 | 69 | 14 | 176 |

## Resultado local após as atualizações

Na branch fix/dependabot-compatibilidade, o JAR contém Jackson 2.18.13 gerenciado por BOM. Angular foi atualizado para 19.2.25 e CLI 19.2.27. O lockfile resolve Vite 6.4.6, websocket-driver 0.8.3 e shell-quote 1.12.0. O campo overrides em package.json substitui versões transitivas fixadas pelas ferramentas. Em especial, websocket-driver excede a faixa declarada por SockJS. O teste local de eco via WebSocket passou. Revisar as substituições a cada atualização da CLI e removê-las quando as dependências resolverem versões corrigidas por conta própria.

Dos 163 alertas npm originais, 30 ainda correspondem a alguma versão no lockfile pelo intervalo semântico do alerta. Os 13 alertas do Jackson indicam correções anteriores à versão instalada. Assim, 146 dos 176 alertas originais parecem atendidos. O GitHub só poderá confirmar a contagem depois da integração na branch padrão e de uma nova análise.

O npm audit do novo lockfile apontou 46 pacotes afetados, sendo 17 de gravidade alta e 29 moderada. A ferramenta também contabiliza dependências afetadas indiretamente. Não restaram críticos nessa auditoria. Para os alertas restantes, avaliar migração do Angular e das ferramentas que dependem de tar, sigstore, uuid e serialize-javascript. Evitar forçar mudanças de versão principal sem validar os consumidores.

O Helpdesk passou em 10 testes. O npm ci e o build Angular passaram. A suíte ChromeHeadless manteve os mesmos 11 testes com falha e 7 sucessos antes e depois da atualização de dependências. O build avisou sobre folhas de estilo na otimização, mas os arquivos referenciados estão no diretório publicado. Com banco temporário e proxy Angular, foram validados GET do CSRF (204), bloqueio sem CSRF (403), login (200) e renovação (200).

## Prioridades da análise inicial

1. Manter o servidor de desenvolvimento restrito ao computador local. O [alerta do Vite](https://github.com/advisories/GHSA-p4f5-76q4-ffq7) exige exposição à rede. Não encontrei essa opção nos scripts ou no angular.json. O lockfile registra Vite 6.0.11 fixado por @angular/build. Atualizar a cadeia de build para resolver Vite corrigido (6.4.6 na linha 6). Para websocket-driver 0.7.4, buscar 0.8.0 ou posterior, revisando sockjs que exige ^0.7.4. Para shell-quote 1.8.2 via launch-editor, considerar 1.9.0 para incluir também o alerta alto #590. Validar as versões resolvidas após a instalação.
2. Corrigir jackson-databind 2.18.2, confirmado no JAR do Helpdesk. A maior primeira versão corrigida dos 13 alertas na linha 2.18 é 2.18.11. Verificar alinhamento do conjunto Jackson e executar clean verify com MongoDB isolado. A inspeção do código principal não encontrou configuração explícita de tipagem polimórfica ou uso de JsonView. Isso não elimina todo o risco de desserialização.
3. Planejar migração coordenada do Angular 19.1.4. Em 12 alertas o GitHub informa a faixa até 19.2.25 sem indicar primeira correção para essa faixa. Confirmar as versões de destino em cada aviso. Não identifiquei SSR ou hidratação configurados. Os formatos de data em ticket-detail são constantes. Revisar sanitização e chamadas HTTP e testar autenticação, usuários e chamados.
4. Revalidar o lockfile, os builds e os testes. Separar as 12 falhas de injeção já conhecidas no Angular de eventuais regressões. Consultar novamente o Dependabot após a integração na branch padrão.

## Limites

A análise cruza os alertas com o código e os artefatos locais. A classificação de escopo vem do GitHub e não comprova exposição em uma implantação. Não foram realizados testes de exploração. A ausência de alertas nos outros módulos ou nos assets copiados não certifica sua segurança. As versões abaixo são as primeiras correções por alerta registradas pela API, sem garantia de compatibilidade com o projeto.

## Inventário

### Críticos

| Alerta | Gravidade | Pacote | Faixa afetada | Correção | Aviso |
|---|---|---|---|---|---|
| [#545](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/545) | Crítica | shell-quote | >= 1.1.0, &lt;= 1.8.3 | 1.8.4 | [CVE-2026-9277](https://github.com/advisories/GHSA-w7jw-789q-3m8p) |
| [#716](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/716) | Crítica | vite | >= 4.0.0, &lt; 6.4.6 | 6.4.6 | [CVE-2026-140097](https://github.com/advisories/GHSA-p4f5-76q4-ffq7) |
| [#679](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/679) | Crítica | websocket-driver | &lt; 0.8.0 | 0.8.0 | [CVE-2026-140004](https://github.com/advisories/GHSA-v36f-rjg3-3v46) |
| [#573](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/573) | Crítica | websocket-driver | &lt; 0.7.5 | 0.7.5 | [CVE-2026-54466](https://github.com/advisories/GHSA-xv26-6w52-cph6) |

### Execução

| Alerta | Gravidade | Pacote | Faixa afetada | Correção | Aviso |
|---|---|---|---|---|---|
| [#605](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/605) | Alta | @angular/common | &lt;= 19.2.25 | Não indicada | [CVE-2026-68945](https://github.com/advisories/GHSA-jhpw-976m-542j) |
| [#559](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/559) | Alta | @angular/common | &lt;= 19.2.25 | Não indicada | [CVE-2026-54268](https://github.com/advisories/GHSA-48r7-hpm6-gfxm) |
| [#557](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/557) | Alta | @angular/common | &lt;= 19.2.25 | Não indicada | [CVE-2026-54266](https://github.com/advisories/GHSA-39pv-4j6c-2g6v) |
| [#549](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/549) | Alta | @angular/common | >= 19.0.0-next.0, &lt; 19.2.23 | 19.2.23 | [CVE-2026-50171](https://github.com/advisories/GHSA-p3vc-36g9-x9gr) |
| [#547](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/547) | Alta | @angular/common | >= 19.0.0-next.0, &lt; 19.2.23 | 19.2.23 | [CVE-2026-50170](https://github.com/advisories/GHSA-q6f4-qqrg-jv6x) |
| [#482](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/482) | Alta | @angular/common | &lt; 19.2.16 | 19.2.16 | [CVE-2025-66035](https://github.com/advisories/GHSA-58c5-g7wp-6w37) |
| [#606](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/606) | Alta | @angular/compiler | &lt;= 19.2.25 | Não indicada | [CVE-2026-69151](https://github.com/advisories/GHSA-jj27-h5hq-8x99) |
| [#514](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/514) | Alta | @angular/compiler | >= 19.0.0-next.0, &lt; 19.2.20 | 19.2.20 | [CVE-2026-32635](https://github.com/advisories/GHSA-g93w-mfhg-p222) |
| [#485](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/485) | Alta | @angular/compiler | >= 19.0.0-next.0, &lt; 19.2.18 | 19.2.18 | [CVE-2026-22610](https://github.com/advisories/GHSA-jrmj-c5cx-3cw6) |
| [#483](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/483) | Alta | @angular/compiler | >= 19.0.0-next.0, &lt; 19.2.17 | 19.2.17 | [CVE-2025-66412](https://github.com/advisories/GHSA-v4hv-rgfq-gp49) |
| [#607](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/607) | Alta | @angular/core | &lt;= 19.2.25 | Não indicada | [CVE-2026-69151](https://github.com/advisories/GHSA-jj27-h5hq-8x99) |
| [#558](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/558) | Alta | @angular/core | &lt;= 19.2.25 | Não indicada | [CVE-2026-54267](https://github.com/advisories/GHSA-rgjc-h3x7-9mwg) |
| [#515](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/515) | Alta | @angular/core | >= 19.0.0-next.0, &lt; 19.2.20 | 19.2.20 | [CVE-2026-32635](https://github.com/advisories/GHSA-g93w-mfhg-p222) |
| [#506](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/506) | Alta | @angular/core | >= 19.0.0-next.0, &lt;= 19.2.18 | 19.2.19 | [CVE-2026-27970](https://github.com/advisories/GHSA-prjf-86w9-mfqv) |
| [#486](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/486) | Alta | @angular/core | >= 19.0.0-next.0, &lt; 19.2.18 | 19.2.18 | [CVE-2026-22610](https://github.com/advisories/GHSA-jrmj-c5cx-3cw6) |
| [#654](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/654) | Alta | @angular/router | &lt;= 19.2.25 | Não indicada | [CVE-2026-111752](https://github.com/advisories/GHSA-62vg-58rm-qff7) |
| [#643](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/643) | Alta | com.fasterxml.jackson.core:jackson-databind | >= 2.5.0, &lt;= 2.18.10 | 2.18.11 | [CVE-2026-91777](https://github.com/advisories/GHSA-cxp5-3px4-pw24) |
| [#642](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/642) | Alta | com.fasterxml.jackson.core:jackson-databind | >= 2.0.0, &lt;= 2.18.10 | 2.18.11 | [CVE-2026-91776](https://github.com/advisories/GHSA-wv8q-qhhj-9h54) |
| [#630](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/630) | Alta | com.fasterxml.jackson.core:jackson-databind | >= 2.14.0, &lt; 2.18.10 | 2.18.10 | [CVE-2026-68497](https://github.com/advisories/GHSA-q4xh-88c3-wmh7) |
| [#565](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/565) | Alta | com.fasterxml.jackson.core:jackson-databind | >= 2.10.0, &lt;= 2.18.7 | 2.18.8 | [CVE-2026-54512](https://github.com/advisories/GHSA-j3rv-43j4-c7qm) |
| [#564](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/564) | Alta | com.fasterxml.jackson.core:jackson-databind | >= 2.10.0, &lt; 2.18.8 | 2.18.8 | [CVE-2026-54513](https://github.com/advisories/GHSA-rmj7-2vxq-3g9f) |
| [#655](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/655) | Média | @angular/common | &lt;= 19.2.25 | Não indicada | [CVE-2026-111753](https://github.com/advisories/GHSA-jfgx-762w-99vr) |
| [#626](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/626) | Média | @angular/common | &lt;= 19.2.25 | Não indicada | [CVE-2026-88059](https://github.com/advisories/GHSA-p297-fm68-3q8c) |
| [#627](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/627) | Média | @angular/compiler | &lt;= 19.2.25 | Não indicada | [CVE-2026-88057](https://github.com/advisories/GHSA-hh8m-fm6v-7cvg) |
| [#555](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/555) | Média | @angular/compiler | &lt;= 19.2.25 | Não indicada | [CVE-2026-54265](https://github.com/advisories/GHSA-58w9-8g37-x9v5) |
| [#628](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/628) | Média | @angular/core | &lt;= 19.2.25 | Não indicada | [CVE-2026-88057](https://github.com/advisories/GHSA-hh8m-fm6v-7cvg) |
| [#551](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/551) | Média | @angular/core | >= 19.0.0-next.0, &lt; 19.2.22 | 19.2.22 | [CVE-2026-50557](https://github.com/advisories/GHSA-f3m7-gqxr-g87x) |
| [#548](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/548) | Média | @angular/core | >= 19.0.0-next.0, &lt; 19.2.22 | 19.2.23 | [CVE-2026-52725](https://github.com/advisories/GHSA-692r-grfm-v8x7) |
| [#650](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/650) | Média | com.fasterxml.jackson.core:jackson-databind | >= 2.0.0-RC1, &lt; 2.18.9 | 2.18.9 | [CVE-2026-59889](https://github.com/advisories/GHSA-5gvw-p9qm-jgwh) |
| [#633](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/633) | Média | com.fasterxml.jackson.core:jackson-databind | >= 2.0.0, &lt; 2.18.9 | 2.18.9 | [CVE-2026-77310](https://github.com/advisories/GHSA-vvgp-rfg2-7rr6) |
| [#632](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/632) | Média | com.fasterxml.jackson.core:jackson-databind | >= 2.8.0, &lt; 2.18.10 | 2.18.10 | [CVE-2026-19032](https://github.com/advisories/GHSA-wjgm-6hv5-3cvf) |
| [#631](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/631) | Média | com.fasterxml.jackson.core:jackson-databind | >= 2.11.0, &lt; 2.18.10 | 2.18.10 | [CVE-2026-83557](https://github.com/advisories/GHSA-gx83-3vf8-gh7j) |
| [#586](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/586) | Média | com.fasterxml.jackson.core:jackson-databind | >= 2.15.0, &lt; 2.18.8 | 2.18.8 | [CVE-2026-59888](https://github.com/advisories/GHSA-3pjw-73gf-8qr5) |
| [#585](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/585) | Média | com.fasterxml.jackson.core:jackson-databind | >= 2.18.0, &lt;= 2.18.8 | 2.18.9 | [GHSA-mhm7-754m-9p8w](https://github.com/advisories/GHSA-mhm7-754m-9p8w) |
| [#567](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/567) | Média | com.fasterxml.jackson.core:jackson-databind | >= 2.0.0, &lt; 2.18.8 | 2.18.8 | [CVE-2026-54514](https://github.com/advisories/GHSA-hgj6-7826-r7m5) |
| [#566](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/566) | Média | com.fasterxml.jackson.core:jackson-databind | >= 2.8.0, &lt; 2.18.9 | 2.18.9 | [CVE-2026-54515](https://github.com/advisories/GHSA-5jmj-h7xm-6q6v) |

### Desenvolvimento · demais alertas

| Alerta | Gravidade | Pacote | Faixa afetada | Correção | Aviso |
|---|---|---|---|---|---|
| [#538](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/538) | Alta | @babel/plugin-transform-modules-systemjs | >= 7.12.0, &lt;= 7.29.3 | 7.29.4 | [CVE-2026-44728](https://github.com/advisories/GHSA-fv7c-fp4j-7gwp) |
| [#582](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/582) | Alta | brace-expansion | &lt; 1.1.16 | 1.1.16 | [CVE-2026-13149](https://github.com/advisories/GHSA-3jxr-9vmj-r5cp) |
| [#575](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/575) | Alta | brace-expansion | >= 2.0.0, &lt; 2.1.2 | 2.1.2 | [CVE-2026-13149](https://github.com/advisories/GHSA-3jxr-9vmj-r5cp) |
| [#623](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/623) | Alta | browserslist | &lt;= 4.28.6 | 4.28.7 | [CVE-2026-73088](https://github.com/advisories/GHSA-73wf-gq98-2v4g) |
| [#646](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/646) | Alta | compression | &lt; 1.8.2 | 1.8.2 | [CVE-2026-87776](https://github.com/advisories/GHSA-vc2v-76pw-4v95) |
| [#709](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/709) | Alta | cross-spawn | >= 7.0.0, &lt; 7.1.1 | 7.1.1 | [CVE-2026-137197](https://github.com/advisories/GHSA-w3gc-668g-rf8f) |
| [#697](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/697) | Alta | cross-spawn | >= 7.0.4, &lt; 7.1.0 | 7.1.0 | [CVE-2026-137198](https://github.com/advisories/GHSA-m6qr-m48x-3xhh) |
| [#618](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/618) | Alta | engine.io | >= 6.5.0, &lt; 6.6.7 | 6.6.7 | [CVE-2026-59724](https://github.com/advisories/GHSA-gr94-w7qr-f4j3) |
| [#581](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/581) | Alta | engine.io | >= 4.1.0, &lt; 6.6.7 | 6.6.7 | [CVE-2026-59725](https://github.com/advisories/GHSA-r635-g3xr-vw7x) |
| [#634](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/634) | Alta | fast-uri | >= 3.0.0, &lt; 3.1.7 | 3.1.7 | [CVE-2026-84292](https://github.com/advisories/GHSA-qw65-cvwx-89v3) |
| [#620](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/620) | Alta | fast-uri | >= 3.0.0, &lt; 3.1.6 | 3.1.6 | [CVE-2026-76172](https://github.com/advisories/GHSA-jqff-g426-hqxp) |
| [#619](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/619) | Alta | fast-uri | >= 3.0.0, &lt; 3.1.6 | 3.1.6 | [CVE-2026-75975](https://github.com/advisories/GHSA-f65p-4m7j-42xc) |
| [#615](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/615) | Alta | fast-uri | >= 3.0.0, &lt;= 3.1.0 | 3.1.1 | [CVE-2026-6321](https://github.com/advisories/GHSA-q3j6-qgpj-74h6) |
| [#614](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/614) | Alta | fast-uri | >= 3.0.0, &lt;= 3.1.1 | 3.1.2 | [CVE-2026-6322](https://github.com/advisories/GHSA-v39h-62p7-jpjc) |
| [#602](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/602) | Alta | fast-uri | >= 3.0.0, &lt; 3.1.5 | 3.1.5 | [CVE-2026-18446](https://github.com/advisories/GHSA-7p8r-x3mc-p8w7) |
| [#589](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/589) | Alta | fast-uri | >= 3.0.0, &lt;= 3.1.3 | 3.1.4 | [CVE-2026-16221](https://github.com/advisories/GHSA-v2hh-gcrm-f6hx) |
| [#588](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/588) | Alta | fast-uri | >= 3.0.0, &lt; 3.1.3 | 3.1.3 | [CVE-2026-13676](https://github.com/advisories/GHSA-4c8g-83qw-93j6) |
| [#517](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/517) | Alta | flatted | &lt;= 3.4.1 | 3.4.2 | [CVE-2026-33228](https://github.com/advisories/GHSA-rf6f-7fwh-wjgh) |
| [#478](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/478) | Alta | glob | >= 10.2.0, &lt; 10.5.0 | 10.5.0 | [CVE-2025-64756](https://github.com/advisories/GHSA-5j98-mcp5-4vw2) |
| [#717](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/717) | Alta | http-cache-semantics | &lt; 4.3.0 | 4.3.0 | [CVE-2026-93750](https://github.com/advisories/GHSA-f27v-pv5m-c5g6) |
| [#584](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/584) | Alta | immutable | >= 5.0.0-beta.1, &lt; 5.1.8 | 5.1.8 | [CVE-2026-59880](https://github.com/advisories/GHSA-xvcm-6775-5m9r) |
| [#583](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/583) | Alta | immutable | >= 5.0.0-beta.1, &lt; 5.1.8 | 5.1.8 | [CVE-2026-59879](https://github.com/advisories/GHSA-v56q-mh7h-f735) |
| [#508](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/508) | Alta | immutable | >= 5.0.0, &lt; 5.1.5 | 5.1.5 | [CVE-2026-29063](https://github.com/advisories/GHSA-wf6x-7x77-mvgw) |
| [#601](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/601) | Alta | ip-address | &lt;= 10.3.0 | 10.3.1 | [CVE-2026-69192](https://github.com/advisories/GHSA-mwp4-54f8-5fhr) |
| [#625](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/625) | Alta | js-yaml | >= 4.0.0, &lt; 4.3.2 | 4.3.2 | [CVE-2026-84375](https://github.com/advisories/GHSA-2883-xcg3-v3hh) |
| [#608](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/608) | Alta | js-yaml | >= 4.0.0, &lt; 4.3.1 | 4.3.1 | [GHSA-5p4m-2wfm-xmqj](https://github.com/advisories/GHSA-5p4m-2wfm-xmqj) |
| [#580](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/580) | Alta | js-yaml | >= 4.0.0, &lt; 4.3.0 | 4.3.0 | [CVE-2026-59869](https://github.com/advisories/GHSA-52cp-r559-cp3m) |
| [#653](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/653) | Alta | launch-editor | &lt;= 2.14.1 | 2.14.2 | [CVE-2026-112942](https://github.com/advisories/GHSA-587h-7wmj-h5pm) |
| [#529](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/529) | Alta | lodash | >= 4.0.0, &lt;= 4.17.23 | 4.18.0 | [CVE-2026-4800](https://github.com/advisories/GHSA-r5fr-rjxr-66jc) |
| [#505](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/505) | Alta | minimatch | >= 9.0.0, &lt; 9.0.7 | 9.0.7 | [CVE-2026-27903](https://github.com/advisories/GHSA-7r86-cg39-jmmj) |
| [#502](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/502) | Alta | minimatch | &lt; 3.1.3 | 3.1.3 | [CVE-2026-27903](https://github.com/advisories/GHSA-7r86-cg39-jmmj) |
| [#621](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/621) | Alta | nanoid | &lt; 3.3.12 | 3.3.12 | [CVE-2026-73086](https://github.com/advisories/GHSA-xwg4-73v4-xw9w) |
| [#674](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/674) | Alta | node-forge | &lt;= 1.4.0 | 1.4.1 | [CVE-2026-85393](https://github.com/advisories/GHSA-2g46-22mc-6gwp) |
| [#665](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/665) | Alta | node-forge | &lt;= 1.4.0 | 1.4.1 | [CVE-2026-119192](https://github.com/advisories/GHSA-6qrw-m8cv-hcxf) |
| [#525](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/525) | Alta | node-forge | &lt;= 1.3.3 | 1.4.0 | [CVE-2026-33896](https://github.com/advisories/GHSA-2328-f5f3-gj25) |
| [#524](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/524) | Alta | node-forge | &lt; 1.4.0 | 1.4.0 | [CVE-2026-33895](https://github.com/advisories/GHSA-q67f-28xg-22rw) |
| [#523](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/523) | Alta | node-forge | &lt; 1.4.0 | 1.4.0 | [CVE-2026-33894](https://github.com/advisories/GHSA-ppp5-5v6c-4jwp) |
| [#480](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/480) | Alta | node-forge | &lt; 1.3.2 | 1.3.2 | [CVE-2025-12816](https://github.com/advisories/GHSA-5gfm-wpxj-wjgq) |
| [#553](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/553) | Alta | piscina | &lt;= 4.9.2 | 4.9.3 | [CVE-2026-55388](https://github.com/advisories/GHSA-x9g3-xrwr-cwfg) |
| [#597](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/597) | Alta | postcss | &lt;= 8.5.17 | 8.5.18 | [CVE-2026-73646](https://github.com/advisories/GHSA-r28c-9q8g-f849) |
| [#596](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/596) | Alta | postcss | &lt;= 8.5.11 | 8.5.12 | [CVE-2026-45623](https://github.com/advisories/GHSA-6g55-p6wh-862q) |
| [#501](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/501) | Alta | rollup | >= 4.0.0, &lt; 4.59.0 | 4.59.0 | [CVE-2026-27606](https://github.com/advisories/GHSA-mw96-cpmx-2vgc) |
| [#507](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/507) | Alta | serialize-javascript | &lt;= 7.0.2 | 7.0.3 | [GHSA-5c6j-r48x-rmvq](https://github.com/advisories/GHSA-5c6j-r48x-rmvq) |
| [#590](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/590) | Alta | shell-quote | &lt;= 1.8.4 | 1.9.0 | [CVE-2026-13311](https://github.com/advisories/GHSA-395f-4hp3-45gv) |
| [#572](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/572) | Alta | sigstore | &lt;= 4.1.0 | 4.1.1 | [CVE-2026-48815](https://github.com/advisories/GHSA-52v5-jr5w-gjxr) |
| [#600](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/600) | Alta | socket.io-parser | >= 4.0.0, &lt; 4.2.7 | 4.2.7 | [CVE-2026-69185](https://github.com/advisories/GHSA-2m8v-j782-fhvr) |
| [#645](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/645) | Alta | source-map-js | >= 1.0.0, &lt; 1.2.2 | 1.2.2 | [CVE-2026-93749](https://github.com/advisories/GHSA-68fv-2mgg-jv7q) |
| [#706](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/706) | Alta | tar | &lt; 8.0.0 | 8.0.0 | [CVE-2026-140118](https://github.com/advisories/GHSA-343g-5v7x-x325) |
| [#705](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/705) | Alta | tar | &lt; 8.0.0 | 8.0.0 | [CVE-2026-140119](https://github.com/advisories/GHSA-5qxq-cgm8-6j7r) |
| [#691](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/691) | Alta | tar | &lt; 8.0.0 | 8.0.0 | [CVE-2026-140234](https://github.com/advisories/GHSA-wpwg-r92p-fjjh) |
| [#690](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/690) | Alta | tar | &lt; 8.0.0 | 8.0.0 | [CVE-2026-140236](https://github.com/advisories/GHSA-qv2w-fc3h-pm27) |
| [#687](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/687) | Alta | tar | &lt; 8.0.0 | 8.0.0 | [CVE-2026-140238](https://github.com/advisories/GHSA-mpg7-vg3p-wc3m) |
| [#686](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/686) | Alta | tar | &lt; 8.0.0 | 8.0.0 | [CVE-2026-140239](https://github.com/advisories/GHSA-ffhw-4r4q-5cwv) |
| [#685](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/685) | Alta | tar | &lt; 8.0.2 | 8.0.2 | [CVE-2026-140240](https://github.com/advisories/GHSA-7c32-79xj-j3jp) |
| [#683](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/683) | Alta | tar | &lt; 8.0.0 | 8.0.0 | [CVE-2026-140244](https://github.com/advisories/GHSA-mhqm-9wj8-w7r4) |
| [#682](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/682) | Alta | tar | &lt; 8.0.0 | 8.0.0 | [CVE-2026-140246](https://github.com/advisories/GHSA-hqgx-p3r3-2cfg) |
| [#681](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/681) | Alta | tar | &lt; 8.0.0 | 8.0.0 | [CVE-2026-140247](https://github.com/advisories/GHSA-gvrf-jx37-rjv5) |
| [#677](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/677) | Alta | tar | >= 7.0.0, &lt; 7.5.24 | 7.5.24 | [CVE-2026-140242](https://github.com/advisories/GHSA-ph3c-p786-j4rp) |
| [#510](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/510) | Alta | tar | &lt;= 7.5.10 | 7.5.11 | [CVE-2026-31802](https://github.com/advisories/GHSA-9ppj-qmqm-q256) |
| [#509](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/509) | Alta | tar | &lt;= 7.5.9 | 7.5.10 | [CVE-2026-29786](https://github.com/advisories/GHSA-qffp-2rhf-9h96) |
| [#495](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/495) | Alta | tar | &lt; 7.5.8 | 7.5.8 | [CVE-2026-26960](https://github.com/advisories/GHSA-83g3-92jg-28cx) |
| [#490](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/490) | Alta | tar | &lt; 7.5.7 | 7.5.7 | [CVE-2026-24842](https://github.com/advisories/GHSA-34x7-hfp2-rc4v) |
| [#488](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/488) | Alta | tar | &lt;= 7.5.3 | 7.5.4 | [CVE-2026-23950](https://github.com/advisories/GHSA-r6q2-hw4h-h46w) |
| [#487](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/487) | Alta | tar | &lt;= 7.5.2 | 7.5.3 | [CVE-2026-23745](https://github.com/advisories/GHSA-8qq5-rm4j-mr97) |
| [#543](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/543) | Alta | tmp | &lt; 0.2.6 | 0.2.6 | [CVE-2026-44705](https://github.com/advisories/GHSA-ph9p-34f9-6g65) |
| [#662](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/662) | Alta | vite | &lt;= 6.4.3 | 6.4.4 | [CVE-2026-112942](https://github.com/advisories/GHSA-587h-7wmj-h5pm) |
| [#531](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/531) | Alta | vite | >= 6.0.0, &lt;= 6.4.1 | 6.4.2 | [CVE-2026-39363](https://github.com/advisories/GHSA-p9ff-h696-f583) |
| [#713](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/713) | Alta | webpack-dev-middleware | &lt; 7.4.6 | 7.4.6 | [CVE-2026-76844](https://github.com/advisories/GHSA-g84c-rxfj-3j2c) |
| [#570](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/570) | Média | @sigstore/core | &lt;= 3.2.0 | 3.2.1 | [CVE-2026-48758](https://github.com/advisories/GHSA-jfc7-64v2-mr8c) |
| [#638](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/638) | Média | brace-expansion | >= 2.0.0, &lt; 2.1.7 | 2.1.7 | [CVE-2026-102277](https://github.com/advisories/GHSA-q2hr-2g5m-vwhr) |
| [#711](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/711) | Média | css-what | >= 3.0.0, &lt; 8.1.0 | 8.1.0 | [CVE-2026-141401](https://github.com/advisories/GHSA-4x64-245j-54h4) |
| [#424](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/424) | Média | esbuild | &lt;= 0.24.2 | 0.25.0 | [GHSA-67mh-4wv8-2f99](https://github.com/advisories/GHSA-67mh-4wv8-2f99) |
| [#658](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/658) | Média | fast-uri | >= 3.0.0, &lt; 3.1.9 | 3.1.9 | [CVE-2026-110306](https://github.com/advisories/GHSA-w74x-v6f9-j3xg) |
| [#533](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/533) | Média | follow-redirects | &lt;= 1.15.11 | 1.16.0 | [CVE-2026-40895](https://github.com/advisories/GHSA-r4q5-vmmm-2653) |
| [#568](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/568) | Média | http-proxy-middleware | >= 0.16.0, &lt; 2.0.10 | 2.0.10 | [CVE-2026-55602](https://github.com/advisories/GHSA-64mm-vxmg-q3vj) |
| [#563](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/563) | Média | http-proxy-middleware | >= 3.0.0, &lt; 3.0.6 | 3.0.6 | [CVE-2026-55602](https://github.com/advisories/GHSA-64mm-vxmg-q3vj) |
| [#432](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/432) | Média | http-proxy-middleware | >= 1.3.0, &lt; 2.0.8 | 2.0.8 | [CVE-2025-32996](https://github.com/advisories/GHSA-4www-5p9h-95mh) |
| [#429](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/429) | Média | http-proxy-middleware | >= 3.0.0, &lt; 3.0.4 | 3.0.4 | [CVE-2025-32996](https://github.com/advisories/GHSA-4www-5p9h-95mh) |
| [#636](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/636) | Média | ip-address | &lt;= 10.7.0 | 10.7.1 | [CVE-2026-101912](https://github.com/advisories/GHSA-j6r3-76f7-8jcv) |
| [#629](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/629) | Média | ip-address | &lt;= 10.5.0 | 10.5.1 | [CVE-2026-101913](https://github.com/advisories/GHSA-rpw4-54j3-4h4q) |
| [#535](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/535) | Média | ip-address | &lt;= 10.1.0 | 10.1.1 | [CVE-2026-42338](https://github.com/advisories/GHSA-v2v4-37r5-5v8g) |
| [#571](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/571) | Média | js-yaml | >= 4.0.0, &lt;= 4.1.1 | 4.2.0 | [CVE-2026-53550](https://github.com/advisories/GHSA-h67p-54hq-rp68) |
| [#475](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/475) | Média | js-yaml | >= 4.0.0, &lt; 4.1.1 | 4.1.1 | [CVE-2025-64718](https://github.com/advisories/GHSA-mh29-5h37-fv8m) |
| [#652](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/652) | Média | launch-editor | &lt;= 2.14.1 | 2.14.2 | [CVE-2026-112944](https://github.com/advisories/GHSA-r825-w8mm-5pxw) |
| [#651](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/651) | Média | launch-editor | &lt;= 2.14.1 | 2.14.2 | [CVE-2026-112943](https://github.com/advisories/GHSA-698v-4r3x-3vcv) |
| [#552](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/552) | Média | launch-editor | &lt;= 2.14.0 | 2.14.1 | [CVE-2026-53632](https://github.com/advisories/GHSA-v6wh-96g9-6wx3) |
| [#489](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/489) | Média | lodash | >= 4.0.0, &lt;= 4.17.22 | 4.17.23 | [CVE-2025-13465](https://github.com/advisories/GHSA-xxjr-mmjv-4gpg) |
| [#695](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/695) | Média | minimatch | >= 7.4.0, &lt;= 11.0.7 | 11.0.8 | [CVE-2026-140006](https://github.com/advisories/GHSA-c859-jr93-m5j4) |
| [#670](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/670) | Média | node-forge | &lt;= 1.4.2 | 1.4.3 | [CVE-2026-125332](https://github.com/advisories/GHSA-w4xr-hqv8-ch44) |
| [#669](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/669) | Média | node-forge | &lt;= 1.4.2 | 1.4.3 | [CVE-2026-125334](https://github.com/advisories/GHSA-j8rw-jp99-435v) |
| [#664](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/664) | Média | node-forge | &lt;= 1.4.0 | 1.4.1 | [CVE-2026-119189](https://github.com/advisories/GHSA-h46v-rmh6-fq4f) |
| [#479](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/479) | Média | node-forge | &lt; 1.3.2 | 1.3.2 | [CVE-2025-66030](https://github.com/advisories/GHSA-65ch-62r8-g69g) |
| [#521](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/521) | Média | picomatch | &lt; 2.3.2 | 2.3.2 | [CVE-2026-33672](https://github.com/advisories/GHSA-3v7f-55p6-f55p) |
| [#519](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/519) | Média | picomatch | >= 4.0.0, &lt; 4.0.4 | 4.0.4 | [CVE-2026-33672](https://github.com/advisories/GHSA-3v7f-55p6-f55p) |
| [#611](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/611) | Média | postcss | &lt;= 8.5.22 | 8.5.23 | [CVE-2026-69153](https://github.com/advisories/GHSA-fxqj-rqcc-2cmp) |
| [#719](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/719) | Média | postcss-selector-parser | >= 7.0.0, &lt; 7.1.8 | 7.1.8 | [CVE-2026-144684](https://github.com/advisories/GHSA-67xj-gfww-g738) |
| [#660](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/660) | Média | postcss-selector-parser | >= 7.0.0, &lt; 7.1.6 | 7.1.6 | [CVE-2026-104844](https://github.com/advisories/GHSA-rj75-hqrm-r3gf) |
| [#542](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/542) | Média | qs | >= 6.11.1, &lt;= 6.15.1 | 6.15.2 | [CVE-2026-8723](https://github.com/advisories/GHSA-q8mj-m7cp-5q26) |
| [#484](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/484) | Média | qs | &lt; 6.14.1 | 6.14.1 | [CVE-2025-15284](https://github.com/advisories/GHSA-6rw7-vpxm-498p) |
| [#541](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/541) | Média | serialize-javascript | >= 5.0.0, &lt; 7.0.5 | 7.0.5 | [CVE-2026-34043](https://github.com/advisories/GHSA-qj8w-gfj5-8c6v) |
| [#684](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/684) | Média | tar | >= 7.0.0, &lt; 8.0.0 | 8.0.0 | [CVE-2026-140237](https://github.com/advisories/GHSA-p96f-8xj2-g85p) |
| [#579](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/579) | Média | tar | &lt;= 7.5.17 | 7.5.18 | [CVE-2026-59871](https://github.com/advisories/GHSA-w8wr-v893-vjvp) |
| [#550](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/550) | Média | tar | &lt;= 7.5.15 | 7.5.16 | [CVE-2026-53655](https://github.com/advisories/GHSA-vmf3-w455-68vh) |
| [#698](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/698) | Média | terser | >= 5.0.0, &lt; 5.51.3 | 5.51.3 | [CVE-2026-140012](https://github.com/advisories/GHSA-6jpm-p5cq-9q44) |
| [#540](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/540) | Média | uuid | &lt; 11.1.1 | 11.1.1 | [CVE-2026-41907](https://github.com/advisories/GHSA-w5hq-g745-h8pq) |
| [#663](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/663) | Média | vite | &lt;= 6.4.3 | 6.4.4 | [CVE-2026-112946](https://github.com/advisories/GHSA-rq7h-c2jc-7f22) |
| [#661](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/661) | Média | vite | &lt;= 6.4.3 | 6.4.4 | [CVE-2026-112943](https://github.com/advisories/GHSA-698v-4r3x-3vcv) |
| [#562](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/562) | Média | vite | &lt;= 6.4.2 | 6.4.3 | [CVE-2026-53632](https://github.com/advisories/GHSA-v6wh-96g9-6wx3) |
| [#561](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/561) | Média | vite | &lt;= 6.4.2 | 6.4.3 | [CVE-2026-53571](https://github.com/advisories/GHSA-fx2h-pf6j-xcff) |
| [#532](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/532) | Média | vite | &lt;= 6.4.1 | 6.4.2 | [CVE-2026-39365](https://github.com/advisories/GHSA-4w7w-66w2-5vf9) |
| [#473](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/473) | Média | vite | >= 6.0.0, &lt;= 6.4.0 | 6.4.1 | [CVE-2025-62522](https://github.com/advisories/GHSA-93m4-6634-74q7) |
| [#468](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/468) | Média | vite | >= 6.0.0, &lt; 6.0.15 | 6.0.15 | [CVE-2025-32395](https://github.com/advisories/GHSA-356w-63v5-8wf4) |
| [#433](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/433) | Média | vite | >= 6.0.0, &lt;= 6.1.5 | 6.1.6 | [CVE-2025-46565](https://github.com/advisories/GHSA-859w-5945-r5v3) |
| [#428](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/428) | Média | vite | >= 6.0.0, &lt; 6.0.14 | 6.0.14 | [CVE-2025-31486](https://github.com/advisories/GHSA-xcj6-pq6g-qj4x) |
| [#427](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/427) | Média | vite | >= 6.0.0, &lt; 6.0.13 | 6.0.13 | [CVE-2025-31125](https://github.com/advisories/GHSA-4r4m-qw57-chr8) |
| [#426](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/426) | Média | vite | >= 6.0.0, &lt; 6.0.12 | 6.0.12 | [CVE-2025-30208](https://github.com/advisories/GHSA-x574-m823-4x7w) |
| [#592](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/592) | Média | webpack-dev-server | &lt;= 5.2.5 | 5.2.6 | [CVE-2026-14631](https://github.com/advisories/GHSA-m28w-2pqf-7qgj) |
| [#591](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/591) | Média | webpack-dev-server | &lt;= 5.2.5 | 5.2.6 | [CVE-2026-14620](https://github.com/advisories/GHSA-f5vj-f2hx-8m93) |
| [#569](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/569) | Média | webpack-dev-server | &lt; 5.2.5 | 5.2.5 | [CVE-2026-9595](https://github.com/advisories/GHSA-mx8g-39q3-5c79) |
| [#539](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/539) | Média | webpack-dev-server | &lt;= 5.2.3 | 5.2.4 | [CVE-2026-6402](https://github.com/advisories/GHSA-79cf-xcqc-c78w) |
| [#441](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/441) | Média | webpack-dev-server | &lt;= 5.2.0 | 5.2.1 | [CVE-2025-30360](https://github.com/advisories/GHSA-9jgg-88mc-972h) |
| [#440](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/440) | Média | webpack-dev-server | &lt;= 5.2.0 | 5.2.1 | [CVE-2025-30359](https://github.com/advisories/GHSA-4v9v-hfq4-rm2v) |
| [#560](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/560) | Baixa | @babel/core | &lt;= 7.29.0 | 7.29.6 | [CVE-2026-49356](https://github.com/advisories/GHSA-4x5r-pxfx-6jf8) |
| [#659](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/659) | Baixa | fast-uri | >= 3.0.0, &lt; 3.1.9 | 3.1.9 | [CVE-2026-110095](https://github.com/advisories/GHSA-xhq7-xmqj-769h) |
| [#657](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/657) | Baixa | fast-uri | >= 3.0.0, &lt; 3.1.9 | 3.1.9 | [CVE-2026-110725](https://github.com/advisories/GHSA-333x-w4r6-6crp) |
| [#676](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/676) | Baixa | node-forge | &lt;= 1.4.3 | 1.4.4 | [CVE-2026-140099](https://github.com/advisories/GHSA-w73w-hhm4-q25p) |
| [#672](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/672) | Baixa | node-forge | &lt;= 1.4.2 | 1.4.3 | [CVE-2026-125335](https://github.com/advisories/GHSA-6889-vf6x-f3g5) |
| [#668](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/668) | Baixa | node-forge | &lt;= 1.4.0 | 1.4.1 | [CVE-2026-118774](https://github.com/advisories/GHSA-9wg5-mj3p-v49q) |
| [#667](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/667) | Baixa | node-forge | &lt;= 1.4.0 | 1.4.1 | [CVE-2026-118776](https://github.com/advisories/GHSA-2vgq-wchc-25w7) |
| [#453](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/453) | Baixa | on-headers | &lt; 1.1.0 | 1.1.0 | [CVE-2025-7339](https://github.com/advisories/GHSA-76c9-3jph-rj3q) |
| [#493](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/493) | Baixa | qs | >= 6.7.0, &lt;= 6.14.1 | 6.14.2 | [CVE-2026-2391](https://github.com/advisories/GHSA-w7fw-mjwx-w883) |
| [#470](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/470) | Baixa | tmp | &lt;= 0.2.3 | 0.2.4 | [CVE-2025-54798](https://github.com/advisories/GHSA-52f5-9888-hmc6) |
| [#472](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/472) | Baixa | vite | >= 6.0.0, &lt;= 6.3.5 | 6.3.6 | [CVE-2025-58752](https://github.com/advisories/GHSA-jqfw-vq24-v9c3) |
| [#471](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/471) | Baixa | vite | >= 6.0.0, &lt;= 6.3.5 | 6.3.6 | [CVE-2025-58751](https://github.com/advisories/GHSA-g4jq-h2w9-997c) |
| [#492](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/492) | Baixa | webpack | >= 5.49.0, &lt;= 5.104.0 | 5.104.1 | [CVE-2025-68458](https://github.com/advisories/GHSA-8fgc-7cc6-rx7x) |
| [#491](https://github.com/LeonidasBE/Angular_Spring/security/dependabot/491) | Baixa | webpack | >= 5.49.0, &lt; 5.104.0 | 5.104.0 | [CVE-2025-68157](https://github.com/advisories/GHSA-38r7-794h-5758) |
