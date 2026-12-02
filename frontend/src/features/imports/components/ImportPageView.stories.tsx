import type { Meta, StoryObj } from "@storybook/react-vite";
import { expect, fn, screen } from "storybook/test";
import { Text } from "@/components/typography/base/Text";
import { ImportPageView } from "./ImportPageView";

const meta = {
  title: "Imports/ImportPageView",
  component: ImportPageView,
  args: {
    mode: "upload",
    draft: null,
    result: null,
    isUploading: false,
    isDiscarding: false,
    conflictOpen: false,
    onFile: fn(),
    onContinue: fn(),
    onDiscard: fn(),
    onConflictContinue: fn(),
    onConflictDiscard: fn(),
    onConflictDismiss: fn(),
    onViewTransactions: fn(),
    onImportAnother: fn(),
    review: <Text as="p">Review</Text>,
    history: <Text as="p">History</Text>,
  },
} satisfies Meta<typeof ImportPageView>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Upload: Story = {
  play: async ({ args, canvas, userEvent }) => {
    await expect(canvas.getByRole("heading", { level: 1, name: "Import" })).toBeVisible();
    await expect(canvas.getByText("History")).toBeVisible();

    await userEvent.upload(canvas.getByLabelText("Statement file"), new File(["a"], "nubank.csv", { type: "text/csv" }));

    await expect(args.onFile).toHaveBeenCalledWith(expect.objectContaining({ name: "nubank.csv" }));
  },
};

export const ContinueDraft: Story = {
  args: { mode: "continue", draft: { fileName: "nubank.csv", touchedCount: 3 } },
  play: async ({ args, canvas, userEvent }) => {
    await expect(canvas.getByText("nubank.csv")).toBeVisible();
    await expect(canvas.getByText("3 rows changed")).toBeVisible();

    await userEvent.click(canvas.getByRole("button", { name: "Continue review" }));
    await userEvent.click(canvas.getByRole("button", { name: "Discard" }));

    await expect(args.onContinue).toHaveBeenCalled();
    await expect(args.onDiscard).toHaveBeenCalled();
  },
};

export const Reviewing: Story = {
  args: { mode: "review" },
  play: async ({ canvas }) => {
    await expect(canvas.getByText("Review")).toBeVisible();
    await expect(canvas.queryByText("History")).toBeNull();
  },
};

export const Result: Story = {
  args: { mode: "result", result: { created: 12, linked: 2, ignored: 3 } },
  play: async ({ args, canvas, userEvent }) => {
    await expect(canvas.getByText("12 created · 2 linked · 3 ignored")).toBeVisible();

    await userEvent.click(canvas.getByRole("button", { name: "View transactions" }));

    await expect(args.onViewTransactions).toHaveBeenCalled();
  },
};

export const Conflict: Story = {
  args: { mode: "continue", draft: { fileName: "nubank.csv", touchedCount: 0 }, conflictOpen: true },
  play: async ({ args, userEvent }) => {
    await expect(await screen.findByText("You already have an import in review")).toBeVisible();

    await userEvent.click(screen.getByRole("button", { name: "Discard and use the new file" }));

    await expect(args.onConflictDiscard).toHaveBeenCalled();
  },
};

export const Loading: Story = {
  args: { mode: "loading" },
  play: async ({ canvas }) => {
    await expect(canvas.queryByText("History")).toBeNull();
  },
};
