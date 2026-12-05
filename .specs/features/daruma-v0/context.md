# Daruma v0 Context

**Gathered:** 2026-12-02
**Spec:** `.specs/features/daruma-v0/spec.md` (a escrever)
**Status:** Spec aprovada em 2026-12-02

Fonte do levantamento: página "Levantamento do Raifu App" (https://claude.ai/artifact/4GVGphnDCHrPnSKjtgvoaH, v19), com rascunho v2 e duas deliberações.

## Feature Boundary

v0 "O ritual e o sono": um hábito em foco (sono, área Corpo), check-in pelo Claude (MCP) e por toque numa tela de celular, personagem com nível/XP/HP, áreas Corpo e Finanças. Hipótese: o ritual com placar faz o Lucas voltar depois de falhar.

## Decisions

| # | Decisão | Palavras do Lucas |
|---|---------|-------------------|
| D1 | Daruma vive como módulo do backend do findraco (opção A reforçada): schema e role Postgres próprios, PWA própria, conector MCP próprio, fronteira no build. Migra para serviço separado no primeiro usuário externo ou se deploys do findraco quebrarem o Daruma com frequência. | "Vamos fechar com a opção A." |
| D2 | Produtos visualmente distintos; conta de marca neutra; se houver produto central, é o Daruma. | "precisa ser totalmente separado, distinto. Visualmente... como se fossem produtos diferentes. E se fosse para ter um central, faria mais sentido ser esse" |
| D3 | Áreas da v0: Corpo e Finanças. Finanças aparece na tela sem pontos ("em breve"). | "Só Corpo e Finanças"; "Aparece, ainda sem pontos" |
| D4 | Fórmulas e regras do jogo são globais, versionadas, mudam a qualquer momento por balanceamento e realismo; o jogador não as edita. | "Essas mudanças tem que valer pra todo mundo, então tem que ser a qualquer momento. O critério tem que ser mais pra balanceamento e realismo" |
| D5 | Sono "fiz" = na cama até 23h30. | "Na cama até 23h30" |
| D6 | Uma meta só: 5 noites por semana (a mínima de 3 saiu). | "Semanal 5, mínima 3"; depois "Deixa so uma meta mesmo. Mais simples" |
| D7 | O registro de uma noite pode ser feito na hora de deitar ou depois (dia seguinte ou atrasado), sem dano. | "Na hora de deitar OU no dia seguinte. Não vejo por que escolher uma só" |
| D8 | Sem domínio novo; dois hosts sob lcsmrt.com: findraco (inalterado) e o do Daruma. Cada front tem sua tela de login, ambos usam o mesmo backend de autenticação. Host: daruma.lcsmrt.com. | "a gente não pode ter uma tela de login diferente para cada... consumiriam o mesmo back-end"; "eu não quero mudar a tela do Findraco"; "eu gostaria de pensar em mais opções" |
| D11 | Nome do produto: Daruma (subdomínio daruma.lcsmrt.com). O sistema em Markdown continua raifu. | "Bora de daruma" |
| D12 | Sem modo fôlego, sem aposta, sem bônus de 3 noites na v0: alívio = folga (escolhida). Único bônus semanal: +30 com 5 noites. | "Sem aposta agora, só folga e bônus padrão"; "não entendi isso de bonus com 3 dias, pra mim não tem sentido" |
| D13 | Registro/correção de uma noite até a semana fechar (seg 23h59 depois do domingo), com aviso na tela e nas respostas do Claude das noites sem registro e do prazo. Semana com noite sem registro não dá bônus semanal. | "faz sentido ficar até o fechamento da semana, com aviso" (substitui "até o fim do dia seguinte") |
| D14 | Folga pode ser marcada com antecedência para noite futura e desmarcada até 23h30 daquela noite; 1 por semana. | "Pode marcar com antecedência" |
| D15 | Front do Daruma: só pt-BR (textos num arquivo único) e sem Storybook na v0; o resto das regras do front do findraco vale. | "Só pt-BR, sem Storybook na v0" |
| D9 | Sem trava técnica de horário; o limite das 22h45 é disciplina. | "Não precisa de trava real, não." |

## Pending

- Folga: relação com a meta e limite (em discussão).

## 2026-12-04 — Pause removed from v0 (D16)

After the Verifier found the shown level could fall when a pause scaled the goal, three rules were mapped (https://claude.ai/artifact/F6SSAjU3aQkxxS7VaQ8A6X): A, today's (the pause scales the goal); B, a paused week earns no bonus; C, the goal is always 5 and a pause only removes nights (recommended). User: "Tira a pausa agora. Não quero esquentar cabeça com isso agora. Deixa só a folga." Rule C is the starting point when the pause comes back.
