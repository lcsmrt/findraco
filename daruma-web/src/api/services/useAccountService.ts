import { useMutation } from "@tanstack/react-query";
import { darumaApi } from "../clients/darumaApi";
import type { DeleteDataRequest, ExportResponse } from "../dtos";

async function exportData(): Promise<ExportResponse> {
  const { data } = await darumaApi.get<ExportResponse>("/daruma/export");
  return data;
}

async function deleteData(payload: DeleteDataRequest): Promise<void> {
  await darumaApi.delete("/daruma/data", { data: payload.body });
}

/** Reads every fact and pause of the player; the caller decides what to do with the file. */
export function useExportData() {
  return useMutation({ mutationFn: exportData });
}

/** Erases every Daruma row of the player once the confirmation word is sent. */
export function useDeleteData() {
  return useMutation({ mutationFn: deleteData });
}
