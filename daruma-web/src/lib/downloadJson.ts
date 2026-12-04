/**
 * Hands `data` to the browser as a JSON file download.
 * @param filename Name the file is saved under.
 * @param data Anything JSON can carry.
 */
export function downloadJson(filename: string, data: unknown): void {
  const url = URL.createObjectURL(new Blob([JSON.stringify(data, null, 2)], { type: "application/json" }));
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  link.click();
  URL.revokeObjectURL(url);
}
