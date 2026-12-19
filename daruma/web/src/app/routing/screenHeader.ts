import { copy } from "@/copy/pt-BR";
import { PATHS } from "./paths";

export type ScreenHeader = { title: string; back?: { to: string; label: string } };

const HEADERS: Record<string, ScreenHeader> = {
  [PATHS.home]: { title: copy.app.nav.home },
  [PATHS.sheet]: { title: copy.sheet.title },
  [PATHS.week]: { title: copy.week.title },
  [PATHS.account]: { title: copy.account.title },
  [PATHS.training]: { title: copy.training.title, back: { to: PATHS.sheet, label: copy.app.nav.sheet } },
  [PATHS.registerWorkout]: { title: copy.training.register, back: { to: PATHS.training, label: copy.training.title } },
  [PATHS.evolution]: { title: copy.evolution.title, back: { to: PATHS.training, label: copy.training.title } },
  [PATHS.night]: { title: copy.sleep.title, back: { to: PATHS.home, label: copy.app.nav.home } },
  [PATHS.checkin]: { title: copy.checkin.title, back: { to: PATHS.home, label: copy.app.nav.home } },
  [PATHS.profile]: { title: copy.profile.title, back: { to: PATHS.account, label: copy.app.nav.account } },
};

/** The title, and the way back, of the signed-in screen at a location; an unknown one is Início. */
export function screenHeader(pathname: string): ScreenHeader {
  return HEADERS[pathname] ?? HEADERS[PATHS.home];
}
