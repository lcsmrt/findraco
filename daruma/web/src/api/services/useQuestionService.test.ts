import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { DARUMA_KEY } from "../queryKeys";
import { questionHandlers } from "./question.handlers";
import { useAnswerQuestion } from "./useQuestionService";

describe("useQuestionService", () => {
  it("posts the answer and refreshes home", async () => {
    server.use(questionHandlers.answer({ habit: "reading", day: "2026-12-06" }));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useAnswerQuestion());
    queryClient.setQueryData([...DARUMA_KEY, "home"], { stale: true });

    result.current.mutate({ habit: "reading", day: "2026-12-06" });

    await waitFor(() => expect(result.current.data).toEqual({ habit: "reading", day: "2026-12-06" }));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/questions/answers");
    expect(await requests[0].json()).toMatchObject({ habit: "reading", day: "2026-12-06" });
    expect(queryClient.getQueryState([...DARUMA_KEY, "home"])?.isInvalidated).toBe(true);
  });
});
