# Daruma treino-registro Context

**Gathered:** 2026-12-07
**Spec:** `.specs/features/daruma-treino-registro/spec.md` (not written yet)
**Status:** Discussing

## Decisions

- **D1 — No load suggestion now.** User: "Ele não precisa sugerir carga. Eu vou informando os treinos, e ele pode sugerir coisas tipo: aumentar as reps hoje, aumentar a carga no exercício tal, tipo insights com base no histórico e algum embasamento científico, saca? Pode ser depois". Insights are a deferred feature.
- **D2 — Prefill from the last record.** User: "agora só trazer preenchido com base no ultimo registro".
- **D3 — Machine equivalence (de-para) is the most important part.** User: "Mais importante é ter o de-para entre maquinas".
- **D4 — His exercises in the catalog are essential.** User (earlier): "tem que colocar os meus exercícios no catálogo, isso é essencial, senão não consigo nem registrar meus treinos" (e.g. desenvolvimento na máquina, rosca martelo, abdominal infra).
- **D5 — A new "Registrar treino" screen in the app**, prefilled with the last session; Claude keeps recording too. User chose "Tela nova no app (Recomendado)".
- Raised earlier by the user: a first-time player should be able to give their starting load ("se for uma pessoa que está começando a usar o app agora, tiver como ela informar para a primeira vez, faz sentido também").

## Deferred Ideas

- Insights from history (reps/load nudges with scientific grounding) — D1.
- **D6 — Equivalence that prefills.** User: "Pra mim a que preenche é melhor, mas tem esse 'caso de borda' ai que talvez valha a pena pensar" — two machines of the same exercise can differ inside one gym ("Pode ter diferença entre maquinas da mesma academia, e ai?").
- **D7 — De-para per machine, not per gym.** Each gym lists its machines per exercise; an equivalence links any two machines of the same exercise, same gym included; the register screen asks which machine only when the gym has more than one for that exercise (proposed and accepted together with D8).
- **D8 — No equivalence → empty load with a hint.** User chose "Vazio, com aviso (Recomendado)": load blank, hint "última vez: 40 kg na flexora da Bernal"; never a guessed conversion.
- **D9 — Equivalence proposed at registration.** User chose "Proposta no registro (Recomendado)": the first session on a new machine compares with the last session on the other machine and offers "40 kg na Bernal ≈ 30 kg aqui? Salvar"; the user confirms or adjusts; no separate setup screen.
- **D10 — Catalog grows with his exercises.** User: "Pode colocar no catálogo uai, seloco, essencial!!". Proposed list (user may correct): desenvolvimento na máquina, supino na máquina, rosca martelo, rosca direta com halteres, abdominal infra (elevação de pernas), abdominal na máquina, abdominal nas argolas, panturrilha sentada. The catalog stays coded (H42).
- **D11 — Unilateral sets.** User: "E tem que ter como marcar unilateral, não??". Default proposed: a set can be marked unilateral; load and reps are per side; its progression is kept apart from the bilateral one.
- **D12 — Many gyms (proposed, awaiting the user's OK).** User asked: "E se a pessoa vai em 5 academias? Como fica a pergunta do registro?". Proposal: the equivalence question compares with the most recent session of that exercise on any other machine; equivalences chain (A≈B and B≈C convert A→C); each new machine is asked once; after its first session a machine prefills from its own last session.

## Council review (2026-12-07) and answers

Five independent lenses (pré-mortem, capacidade real, UX na academia, ciência do treino, arquitetura): 4 conditional, 1 yes-with-conditions. All five: the equivalence from the heaviest set is wrong (his 27,5 kg extensora test vs 20 kg working load).

- **D13 — Each set counts only when checked.** User chose "Toque ✓ por série (Recomendado)": prefilled sets show last time's values and enter the workout only when checked.
- **D14 — No note per exercise now.** User chose "Não por agora".
- **D15 — Swap an exercise for the day.** User chose "Trocar com um toque (Recomendado)": "Trocar exercício" replaces the routine's exercise for that workout only, pulling the new exercise's history; no equivalence between different exercises.
- Adopted from the council without a product question (quality fixes): working load (load of most sets) instead of heaviest set, reps shown on both sides; equivalence only for machine and cable equipment; last gym and last machine as defaults (Claude too, no refusal); draft kept on the device; load convention (dumbbell per dumbbell, barbell total); converted load rounded down; rename a machine; `cadastrar_academia` upserts machines by name and never deletes; migration builds machines from equipment and from recorded sets; unilateral mark raises the fact schema version; machine names unique per gym and exercise, case-insensitive.
- **D16 — Edit a machine (rename, base weight) in both places.** Asked "Na tela de registro" or "Na tela Treino"; user: "Acho interessante ambos". To be added to tasks before approval.
- **D17 — e1RM records per machine and side.** Asked whether a record stays per gym or follows the progression lines; user: "Por máquina". A record is per exercise, machine and side, like the progression; the four ruler lifts' bilateral records stay across gyms.
