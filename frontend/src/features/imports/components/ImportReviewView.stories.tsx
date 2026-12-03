import type { ImportDraftRow, ImportLinkCandidate } from "@/api/dtos";
import type { Meta, StoryObj } from "@storybook/react-vite";
import { expect, fn } from "storybook/test";
import { ImportReviewView } from "./ImportReviewView";

function row(id: number, overrides: Partial<ImportDraftRow>): ImportDraftRow {
  return {
    id,
    position: id,
    date: "2026-11-03",
    amount: -42.5,
    type: "DEBIT",
    sourceText: "Pix ENEL",
    action: "IMPORT",
    description: "Pix ENEL",
    category: null,
    kind: null,
    people: [{ memberId: 1, contactId: null, name: "Ana" }],
    linkTransactionId: null,
    linked: null,
    candidates: [],
    nearMatches: [],
    categorySuggested: false,
    peopleSuggested: false,
    touched: false,
    ...overrides,
  };
}

const energy = { id: 4, version: 0, type: "DEBIT" as const, description: "Energy" };

function recorded(overrides: Partial<ImportLinkCandidate>): ImportLinkCandidate {
  return {
    id: 90,
    description: "Netflix subscription",
    date: "2026-11-03",
    category: null,
    status: "ACTUAL",
    people: [{ memberId: 1, contactId: null, name: "Ana" }],
    ...overrides,
  };
}

const mixed: ImportDraftRow[] = [
  row(1, { description: "Mercado Bom Preco", amount: -120.9 }),
  row(2, {
    description: "Netflix",
    amount: -55.9,
    action: "LINK",
    linkTransactionId: 90,
    linked: recorded({}),
    candidates: [recorded({})],
  }),
  row(3, { description: "Estorno loja", amount: 30, type: "CREDIT", action: "IGNORE" }),
  row(4, { description: "Padaria", amount: -12, action: "ALREADY_IMPORTED" }),
];

const meta = {
  title: "Imports/ImportReviewView",
  component: ImportReviewView,
  args: {
    fileName: "nubank-novembro.csv",
    rows: mixed,
    isCommitting: false,
    onSelectRow: fn(),
    onLinkNearMatch: fn(),
    onCommit: fn(),
    onDiscard: fn(),
  },
} satisfies Meta<typeof ImportReviewView>;
export default meta;

type Story = StoryObj<typeof meta>;

export const MixedActions: Story = {
  play: async ({ args, canvas, userEvent }) => {
    const rows = canvas.getAllByRole("listitem");
    await expect(rows).toHaveLength(4);
    await expect(rows[0]).toHaveTextContent("Mercado Bom Preco");
    await expect(rows[0]).toHaveTextContent("03/11/2026");
    await expect(rows[0]).toHaveTextContent("Expense");
    await expect(rows[0]).toHaveTextContent("120,90");
    await expect(rows[0]).toHaveTextContent("New");
    await expect(rows[1]).toHaveTextContent("Netflix subscription");
    await expect(rows[1]).toHaveTextContent("Already recorded");
    await expect(rows[2]).toHaveTextContent("Income");
    await expect(rows[2]).toHaveTextContent("Ignore");
    await expect(rows[3]).toHaveTextContent("Already imported");
    // New rows make N, matched rows M; the ignored and the already imported rows are counted apart.
    const commit = canvas.getByRole("button", { name: "Add 1 · confirm 1 · ignore 2" });
    await expect(commit).toBeEnabled();

    await userEvent.click(rows[1].querySelector("button")!);
    await expect(args.onSelectRow).toHaveBeenCalledWith(mixed[1]);
    await userEvent.click(commit);
    await expect(args.onCommit).toHaveBeenCalled();
  },
};

export const Suggestions: Story = {
  args: {
    rows: [
      row(1, {
        description: "Enel distribuicao",
        category: energy,
        categorySuggested: true,
        peopleSuggested: true,
      }),
      row(2, { description: "Farmacia", category: energy, touched: true }),
    ],
  },
  play: async ({ canvas }) => {
    const rows = canvas.getAllByRole("listitem");
    await expect(rows[0]).toHaveTextContent("New");
    await expect(rows[0]).toHaveTextContent("Energy (suggested)");
    await expect(rows[0]).toHaveTextContent("Ana (suggested)");
    await expect(rows[1]).toHaveTextContent("Energy");
    await expect(rows[1]).not.toHaveTextContent("suggested");
  },
};

export const NewWithSuggestedKind: Story = {
  args: {
    rows: [row(1, { description: "Pagamento de fatura", amount: -1500, kind: "CARD_BILL_PAYMENT" })],
  },
  play: async ({ canvas }) => {
    const [card] = canvas.getAllByRole("listitem");
    await expect(card).toHaveTextContent("New");
    await expect(card).toHaveTextContent("Card bill (suggested)");
    await expect(card).not.toHaveTextContent("No category");
  },
};

export const NewWithoutCategory: Story = {
  args: { rows: [row(1, { description: "Pix DESCONHECIDO" })] },
  play: async ({ canvas }) => {
    await expect(canvas.getByRole("listitem")).toHaveTextContent("No category · tap to complete");
  },
};

export const MatchedSameDate: Story = {
  args: {
    rows: [
      row(1, {
        action: "LINK",
        description: "Pix NETFLIX",
        sourceText: "Pix NETFLIX",
        linkTransactionId: 90,
        linked: recorded({ category: energy }),
      }),
    ],
  },
  play: async ({ canvas }) => {
    const [card] = canvas.getAllByRole("listitem");
    await expect(card).toHaveTextContent("Netflix subscription");
    await expect(card).toHaveTextContent("Already recorded");
    await expect(card).toHaveTextContent("Pix NETFLIX");
    await expect(card).not.toHaveTextContent("Date moves");
    await expect(card).not.toHaveTextContent("→ confirmed");
  },
};

export const MatchedMovedDate: Story = {
  args: {
    rows: [
      row(1, {
        action: "LINK",
        date: "2026-11-13",
        linkTransactionId: 90,
        linked: recorded({ date: "2026-11-12" }),
      }),
    ],
  },
  play: async ({ canvas }) => {
    await expect(canvas.getByRole("listitem")).toHaveTextContent("Date moves to 13/11/2026");
  },
};

export const MatchedForecast: Story = {
  args: {
    rows: [
      row(1, {
        action: "LINK",
        linkTransactionId: 90,
        linked: recorded({ status: "FORECAST" }),
      }),
    ],
  },
  play: async ({ canvas }) => {
    await expect(canvas.getByRole("listitem")).toHaveTextContent("Forecast → confirmed");
  },
};

export const NearMatch: Story = {
  args: {
    rows: [
      row(1, {
        description: "Pix Michael",
        amount: 6.66,
        type: "CREDIT",
        date: "2026-11-14",
        nearMatches: [recorded({ id: 77, description: "Pagamento de Michael", date: "2026-11-29" })],
      }),
    ],
  },
  play: async ({ args, canvas, userEvent }) => {
    await expect(canvas.getByText("Similar to Pagamento de Michael (29/11/2026)")).toBeVisible();
    await userEvent.click(canvas.getByRole("button", { name: "That's it" }));
    await expect(args.onLinkNearMatch).toHaveBeenCalledWith(args.rows[0], 77);
  },
};

export const AllAlreadyImported: Story = {
  args: {
    rows: [row(1, { action: "ALREADY_IMPORTED" }), row(2, { action: "ALREADY_IMPORTED", description: "Padaria" })],
  },
  play: async ({ args, canvas, userEvent }) => {
    const commit = canvas.getByRole("button", { name: "Add 0 · confirm 0 · ignore 2" });
    await expect(commit).toBeDisabled();
    await userEvent.click(canvas.getByRole("button", { name: "Discard" }));
    await expect(args.onDiscard).toHaveBeenCalled();
  },
};

export const Committing: Story = {
  args: { isCommitting: true },
  play: async ({ canvas }) => {
    await expect(canvas.getByRole("button", { name: /Add 1 · confirm 1 · ignore 2/ })).toBeDisabled();
  },
};
