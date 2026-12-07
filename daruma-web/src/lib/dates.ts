const WEEKDAYS = ["dom", "seg", "ter", "qua", "qui", "sex", "sáb"];

// The API names a night by its calendar date, so every label is read from that text. Going through a
// `Date` in the device's zone would shift the date for a player abroad.
function parts(isoDate: string) {
  const [year, month, day] = isoDate.split("-");
  return { year, month, day };
}

/** "2026-12-02" as "02/12". */
export function dayMonth(isoDate: string): string {
  const { month, day } = parts(isoDate);
  return `${day}/${month}`;
}

/** "2026-12-11" as "sex 11". */
export function weekdayDay(isoDate: string): string {
  const { year, month, day } = parts(isoDate);
  const weekday = new Date(Date.UTC(Number(year), Number(month) - 1, Number(day))).getUTCDay();
  return `${WEEKDAYS[weekday]} ${day}`;
}
