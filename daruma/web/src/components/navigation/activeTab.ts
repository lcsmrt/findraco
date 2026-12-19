export type TabPath = "/" | "/ficha" | "/semana" | "/conta";

/** A screen that is not a tab belongs to the tab it was reached from. */
const PARENT: Record<string, TabPath> = {
  "/noite": "/",
  "/checkin": "/",
  "/treino": "/ficha",
  "/treino/registrar": "/ficha",
  "/treino/evolucao": "/ficha",
  "/perfil": "/conta",
};

const TABS: readonly string[] = ["/", "/ficha", "/semana", "/conta"];

/** The tab to light up for a location: a tab route is itself, a child route is its parent, anything else is Início. */
export function activeTab(pathname: string): TabPath {
  if (TABS.includes(pathname)) return pathname as TabPath;
  return PARENT[pathname] ?? "/";
}
