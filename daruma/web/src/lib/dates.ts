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

/** "2026-12-05" as "sáb". */
export function weekdayShort(isoDate: string): string {
  return weekdayDay(isoDate).split(" ")[0];
}

/** "2026-12-06" as "dom 06/12". */
export function weekdayDayMonth(isoDate: string): string {
  return `${weekdayDay(isoDate).split(" ")[0]} ${dayMonth(isoDate)}`;
}

const MONTHS = ["jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez"];

/** "2026-12-02" as "02/12/2026". */
export function fullDate(isoDate: string): string {
  const { year, month, day } = parts(isoDate);
  return `${day}/${month}/${year}`;
}

/** "2026-12" as "dez". */
export function monthName(yearMonth: string): string {
  return MONTHS[Number(yearMonth.split("-")[1]) - 1];
}

/** The day `days` after (or before, when negative) an ISO day, as an ISO day: plain calendar steps, no zone. */
export function shiftDays(isoDate: string, days: number): string {
  const { year, month, day } = parts(isoDate);
  return new Date(Date.UTC(Number(year), Number(month) - 1, Number(day) + days)).toISOString().slice(0, 10);
}
