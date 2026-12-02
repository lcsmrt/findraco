import type { ImportBatch } from "@/api/dtos";
import type { Meta, StoryObj } from "@storybook/react-vite";
import { expect, fn, screen } from "storybook/test";
import { ImportHistoryView } from "./ImportHistoryView";

const batches: ImportBatch[] = [
  {
    id: 2,
    fileName: "nubank-novembro.csv",
    importedAt: "2026-11-10T13:30:00Z",
    importedBy: { id: 1, name: "Ana" },
    created: 12,
    linked: 2,
    ignored: 3,
    undoneAt: null,
  },
  {
    id: 1,
    fileName: "nubank-outubro.csv",
    importedAt: "2026-10-10T13:30:00Z",
    importedBy: { id: 1, name: "Ana" },
    created: 8,
    linked: 0,
    ignored: 0,
    undoneAt: "2026-10-11T09:00:00Z",
  },
];

const meta = {
  title: "Imports/ImportHistoryView",
  component: ImportHistoryView,
  args: { batches, undoingId: null, onUndo: fn() },
} satisfies Meta<typeof ImportHistoryView>;
export default meta;

type Story = StoryObj<typeof meta>;

export const WithAnUndoneBatch: Story = {
  play: async ({ canvas }) => {
    const [open, undone] = canvas.getAllByRole("listitem");
    await expect(open).toHaveTextContent("nubank-novembro.csv");
    await expect(open).toHaveTextContent("12 created · 2 linked · 3 ignored");
    await expect(open).toHaveTextContent("Ana");
    await expect(open).toHaveTextContent("Undo import");
    await expect(undone).toHaveTextContent("Undone");
    await expect(undone).not.toHaveTextContent("Undo import");
  },
};

export const UndoAsksForConfirmation: Story = {
  play: async ({ args, canvas, userEvent }) => {
    await userEvent.click(canvas.getByRole("button", { name: "Undo import" }));

    await expect(args.onUndo).not.toHaveBeenCalled();
    await expect(await screen.findByText(/Undo this import\?/)).toBeVisible();

    await userEvent.click(screen.getByRole("button", { name: "Undo import" }));

    await expect(args.onUndo).toHaveBeenCalledWith(batches[0]);
  },
};

export const Empty: Story = {
  args: { batches: [] },
  play: async ({ canvas }) => {
    await expect(canvas.getByText("No imports yet.")).toBeVisible();
  },
};
