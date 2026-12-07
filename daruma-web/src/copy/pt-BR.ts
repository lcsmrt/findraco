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
      home: "Início",
      sheet: "Ficha",
      week: "Semana",
      account: "Conta",
    },
    loading: "Abrindo o Daruma…",
    comingSoon: "Em breve.",
    loadFailed: "Não deu para carregar. Verifique a conexão.",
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
  home: {
    energia: "Energia",
    saude: "Saúde",
    fadiga: "Fadiga",
    estresse: "Estresse",
    bands: { sem_dados: "sem dados", alta: "alta", media: "média", baixa: "baixa" },
    barValue: (value: number) => `${value} / 100`,
    conditions: { title: "Condições", exit: (exit: string) => `Para sair: ${exit}`, until: (date: string) => `até ${date}` },
    still: { title: "Ainda?", answer: "Responder no check-in" },
    today: {
      title: "Hoje",
      night: (date: string, points: number) => `Noite de ${date}: ${points} pontos`,
      noNight: "Nenhuma noite registrada ainda.",
      recordNight: "Registrar a noite",
      checkinDone: "Check-in feito",
      checkinPending: "Check-in ainda não feito",
      doCheckin: "Fazer o check-in",
      workouts: (count: number) => (count === 1 ? "1 treino hoje" : `${count} treinos hoje`),
      pages: (count: number) => (count === 1 ? "1 página lida hoje" : `${count} páginas lidas hoje`),
      training: "Ver o treino",
    },
    habits: {
      title: "Hábitos da semana",
      progress: (done: number, target: number) => `${done} / ${target}`,
      folgas: (count: number) => (count === 1 ? "1 folga" : `${count} folgas`),
      folgaEarned: "folga ganha",
      good: "semana boa",
    },
    achievements: { title: "Conquistas" },
  },
  sleep: {
    title: "Registrar a noite",
    night: "Noite (vazio: a última)",
    slept: "Dormiu",
    woke: "Acordou",
    wakeFeeling: "Como acordou",
    wakeAnchors: { min: "péssimo", max: "ótimo" },
    submit: "Registrar",
    submitting: "Registrando…",
    back: "Voltar",
    validation: {
      timeRequired: "Informe a hora.",
      timeInvalid: "Use o formato hh:mm.",
      wakeFeelingRequired: "Diga como acordou.",
    },
    recorded: (date: string, points: number) => `Noite de ${date} registrada · ${points} pontos`,
  },
  companion: {
    alt: (animal: string, mood: string) => `${animal === "dog" ? "Cachorro" : "Gatinho"}, ${mood}`,
  },
  record: {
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
      description: "Baixe todas as suas noites em um arquivo JSON.",
      button: "Exportar meus dados",
      filename: "daruma-meus-dados.json",
    },
    delete: {
      title: "Apagar meus dados",
      description: "Isso apaga todas as suas noites do Daruma. Não dá para desfazer.",
      confirmLabel: (word: string) => `Digite ${word} para confirmar`,
      button: "Apagar meus dados",
      deleting: "Apagando…",
    },
  },
} as const;
