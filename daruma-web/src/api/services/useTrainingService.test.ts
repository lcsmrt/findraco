import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildTraining } from "@/test/trainingFixture";
import { trainingHandlers } from "./training.handlers";
import { useGetTraining } from "./useTrainingService";

describe("useTrainingService", () => {
  it("reads Treino with GET /api/daruma/training", async () => {
    const training = buildTraining();
    server.use(trainingHandlers.get(training));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetTraining());

    await waitFor(() => expect(result.current.data).toEqual(training));
    expect(requests[0].method).toBe("GET");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/training");
  });
});
