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
  pending: {
    soon: "Esta tela chega em breve.",
  },
} as const;
