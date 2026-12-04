const HINT_KEY = "daruma-has-session";

// Storage can be blocked (private windows, site data off): without the hint the app only skips the
// start-up renewal and opens on sign-in, so every access is guarded.
export function hasSessionHint(): boolean {
  try {
    return localStorage.getItem(HINT_KEY) === "1";
  } catch {
    return false;
  }
}

export function setSessionHint(present: boolean): void {
  try {
    if (present) localStorage.setItem(HINT_KEY, "1");
    else localStorage.removeItem(HINT_KEY);
  } catch {
    // Nothing to recover: see above.
  }
}
