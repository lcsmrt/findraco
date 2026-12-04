/**
 * Every text the product shows, keyed. The product is pt-BR only (D15), so there is no translation
 * layer: a component reads `copy.<screen>.<key>` and never writes a literal.
 */
export const copy = {
  app: {
    name: "Daruma",
    version: (version: string) => `Daruma v${version}`,
    nav: {
      label: "Navegação",
      character: "Personagem",
      account: "Conta",
    },
    loading: "Abrindo o Daruma…",
  },
  session: {
    unreachable: "Não deu para abrir o Daruma. Verifique a conexão.",
    retry: "Tentar de novo",
  },
  login: {
    title: "Entrar",
    email: "E-mail",
    password: "Senha",
    submit: "Entrar",
    submitting: "Entrando…",
    validation: {
      emailRequired: "Informe o e-mail.",
      emailInvalid: "Esse e-mail não parece certo.",
      passwordRequired: "Informe a senha.",
    },
    errors: {
      invalidCredentials: "E-mail ou senha incorretos.",
      tooManyAttempts: "Muitas tentativas. Espere um pouco e tente de novo.",
      offline: "Sem conexão — não deu para entrar.",
      unknown: "Não deu para entrar agora. Tente de novo.",
    },
  },
  character: {
    level: (level: number) => `Nível ${level}`,
    xpProgress: (into: number, next: number) => `${into} / ${next} XP`,
    hp: (hp: number) => `HP ${hp}`,
    xpLabel: "Experiência",
    soon: "em breve",
    loadFailed: "Não deu para carregar o personagem.",
    retry: "Tentar de novo",
    week: {
      title: "Esta semana",
      progress: (done: number, goal: number) => `${done}/${goal}`,
      night: (label: string, state: string) => `${label}: ${state}`,
    },
    states: {
      FIZ: "fiz",
      FALHEI: "falhei",
      FOLGA: "folga",
      PAUSA: "pausa",
      SEM_REGISTRO: "sem registro",
    },
    openNights: {
      title: "Noites sem registro",
      list: (nights: string, deadline: string) => `${nights} · prazo ${deadline}`,
    },
    record: {
      question: (date: string) => `Como foi a noite de ${date}?`,
      registered: (date: string, result: string) => `Noite de ${date} registrada · ${result}`,
      xpGained: (xp: number) => `+${xp} XP`,
      change: "mudar",
    },
    errors: {
      offline: "Sem conexão — nada foi registrado.",
      unknown: "Não deu para registrar agora. Tente de novo.",
    },
  },
  account: {
    title: "Conta",
    error: "Não deu certo agora. Verifique a conexão e tente de novo.",
    export: {
      title: "Meus dados",
      description: "Baixe todas as suas noites e pausas em um arquivo JSON.",
      button: "Exportar meus dados",
      filename: "daruma-meus-dados.json",
    },
    delete: {
      title: "Apagar meus dados",
      description: "Isso apaga todas as suas noites e pausas do Daruma. Não dá para desfazer.",
      confirmLabel: (word: string) => `Digite ${word} para confirmar`,
      button: "Apagar meus dados",
      deleting: "Apagando…",
    },
  },
} as const;
