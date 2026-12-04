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
  pending: {
    soon: "Esta tela chega em breve.",
  },
} as const;
