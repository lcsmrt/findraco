export type SparkPoint = { label: string; value: number };

/**
 * Pairs each period's name with its value and drops the periods that had none: the empty months before the
 * first record never become columns, so the axis starts at the first value.
 */
export function trimSeries(labels: string[], values: (number | null)[]): SparkPoint[] {
  return values.flatMap((value, index) => (value === null ? [] : [{ label: labels[index], value }]));
}
