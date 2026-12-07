/** What a Perfil section gets from the page: how to save its form and what to say about the last save. */
export type SectionProps<Values> = {
  onSubmit: (values: Values) => void;
  isSubmitting: boolean;
  successMessage: string | null;
  errorMessage: string | null;
};
