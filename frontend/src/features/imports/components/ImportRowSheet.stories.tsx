import type { ImportDraftRow, ImportLinkCandidate, PlanMember } from "@/api/dtos";
import type { Meta, StoryObj } from "@storybook/react-vite";
import { expect, fn, screen, waitFor, within } from "storybook/test";
import { ImportRowSheet } from "./ImportRowSheet";

const members: PlanMember[] = [
  { userId: 1, name: "Ana", email: "ana@example.com", role: "OWNER" },
  { userId: 2, name: "Bia", email: "bia@example.com", role: "EDITOR" },
];

const energy = { id: 4, version: 0, type: "DEBIT" as const, description: "Energy" };

const importRow: ImportDraftRow = {
  id: 11,
  position: 0,
  date: "2026-11-03",
  amount: -42.5,
  type: "DEBIT",
  sourceText: "Pix ENEL DISTRIBUICAO",
  action: "IMPORT",
  description: "Pix ENEL",
  category: energy,
  kind: null,
  people: [{ memberId: 1, contactId: null, name: "Ana" }],
  linkTransactionId: null,
  linked: null,
  candidates: [],
  nearMatches: [],
  categorySuggested: true,
  peopleSuggested: false,
  touched: false,
};

const energyBill: ImportLinkCandidate = {
  id: 90,
  description: "Energy bill",
  date: "2026-11-02",
  category: energy,
  status: "ACTUAL",
  people: [{ memberId: 1, contactId: null, name: "Ana" }],
};

const linkRow: ImportDraftRow = {
  ...importRow,
  id: 12,
  action: "LINK",
  linkTransactionId: 90,
  linked: energyBill,
  candidates: [energyBill, { ...energyBill, id: 91, description: "Energy bill (copy)", date: "2026-11-05", category: null }],
  nearMatches: [{ ...energyBill, id: 77, description: "Pagamento de Michael", date: "2026-11-29", category: null }],
};

const meta = {
  title: "Imports/ImportRowSheet",
  component: ImportRowSheet,
  args: {
    row: importRow,
    onOpenChange: fn(),
    members,
    contacts: [],
    isSaving: false,
    onSave: fn(),
    renderCategory: ({ id, value }) => <span id={id}>{value ? value.description : "No category"}</span>,
  },
} satisfies Meta<typeof ImportRowSheet>;
export default meta;

type Story = StoryObj<typeof meta>;

// The sheet renders in a portal, outside the story canvas, so queries go through `screen`.
export const ImportRow: Story = {
  play: async ({ args, userEvent }) => {
    await expect(await screen.findByText("Pix ENEL DISTRIBUICAO")).toBeVisible();
    const description = screen.getByRole("textbox", { name: "Description" });
    await expect(description).toHaveValue("Pix ENEL");

    await userEvent.clear(description);
    await userEvent.type(description, "Energy bill");
    await userEvent.click(screen.getByRole("checkbox", { name: "Bia" }));
    await userEvent.click(screen.getByRole("button", { name: "Save" }));

    await expect(args.onSave).toHaveBeenCalledWith(importRow, {
      action: "IMPORT",
      description: "Energy bill",
      categoryId: 4,
      kind: null,
      people: [{ memberId: 1 }, { memberId: 2 }],
      linkTransactionId: null,
    });
  },
};

export const MatchedWithOneCandidate: Story = {
  args: { row: { ...linkRow, candidates: [linkRow.candidates[0]], nearMatches: [] } },
  play: async ({ args, userEvent }) => {
    await expect(await screen.findByText("Energy bill")).toBeVisible();
    await expect(screen.queryByRole("radio")).toBeNull();
    await expect(screen.queryByRole("textbox")).toBeNull();
    await expect(screen.queryByText("Category")).toBeNull();
    await expect(screen.queryByText("People")).toBeNull();

    await userEvent.click(screen.getByRole("button", { name: "Save" }));

    await expect(args.onSave).toHaveBeenCalledWith(
      args.row,
      expect.objectContaining({ action: "LINK", linkTransactionId: 90 }),
    );
  },
};

export const MatchedWithSeveralCandidates: Story = {
  args: { row: linkRow },
  play: async ({ args, userEvent }) => {
    const first = await screen.findByRole("radio", { name: /Energy bill · 02\/11\/2026/ });
    await expect(first).toBeChecked();
    await expect(screen.getAllByRole("radio")).toHaveLength(3);
    await expect(screen.getByRole("radio", { name: /Pagamento de Michael · 29\/11\/2026/ })).toBeVisible();

    await userEvent.click(screen.getByRole("radio", { name: /Energy bill \(copy\)/ }));
    await userEvent.click(screen.getByRole("button", { name: "Save" }));

    await expect(args.onSave).toHaveBeenCalledWith(
      linkRow,
      expect.objectContaining({ action: "LINK", linkTransactionId: 91 }),
    );
  },
};

export const MatchedIgnored: Story = {
  args: { row: linkRow },
  play: async ({ args, userEvent }) => {
    await userEvent.click(await screen.findByRole("button", { name: "Ignore" }));

    await expect(args.onSave).toHaveBeenCalledWith(
      linkRow,
      expect.objectContaining({ action: "IGNORE", linkTransactionId: null }),
    );
  },
};

export const MatchedAddedAsNew: Story = {
  args: { row: linkRow },
  play: async ({ args, userEvent }) => {
    await userEvent.click(await screen.findByRole("button", { name: "Not this one, add as new" }));

    const description = await screen.findByRole("textbox", { name: "Description" });
    await expect(screen.queryByRole("radio")).toBeNull();
    await userEvent.clear(description);
    await userEvent.type(description, "Energy bill again");
    await userEvent.click(screen.getByRole("button", { name: "Save" }));

    await expect(args.onSave).toHaveBeenCalledWith(
      expect.objectContaining({ id: 12 }),
      expect.objectContaining({ action: "IMPORT", description: "Energy bill again", linkTransactionId: null }),
    );
  },
};

export const NeutralKindHidesCategory: Story = {
  play: async ({ userEvent }) => {
    await expect(await screen.findByText("Energy")).toBeVisible();

    await userEvent.click(screen.getByRole("combobox", { name: "Movement kind" }));
    await userEvent.click(await within(document.body).findByRole("option", { name: "Card bill" }));
    await waitFor(() => expect(screen.queryByRole("listbox")).toBeNull());

    await expect(screen.queryByText("Energy")).toBeNull();
  },
};

export const NeutralKindDropsContacts: Story = {
  args: {
    row: {
      ...importRow,
      people: [
        { memberId: 1, contactId: null, name: "Ana" },
        { memberId: null, contactId: 3, name: "Rui" },
      ],
    },
    contacts: [{ id: 3, name: "Rui", archived: false, owed: 0, credit: 0, version: 0 }],
  },
  play: async ({ args, userEvent }) => {
    await expect(await screen.findByRole("checkbox", { name: "Rui" })).toBeVisible();

    await userEvent.click(screen.getByRole("combobox", { name: "Movement kind" }));
    await userEvent.click(await within(document.body).findByRole("option", { name: "Card bill" }));

    await expect(screen.queryByRole("checkbox", { name: "Rui" })).toBeNull();
    await userEvent.click(screen.getByRole("button", { name: "Save" }));
    await expect(args.onSave).toHaveBeenCalledWith(
      args.row,
      expect.objectContaining({ kind: "CARD_BILL_PAYMENT", people: [{ memberId: 1 }] }),
    );
  },
};

export const AlreadyImported: Story = {
  args: { row: { ...importRow, action: "ALREADY_IMPORTED" } },
  play: async ({ args, userEvent }) => {
    await expect(await screen.findByText("This row is already in the plan and cannot be changed.")).toBeVisible();
    await expect(screen.queryByRole("textbox")).toBeNull();
    await expect(screen.queryByRole("button", { name: "Save" })).toBeNull();

    await userEvent.click(screen.getByRole("button", { name: "Close" }));

    await expect(args.onOpenChange).toHaveBeenCalledWith(false);
  },
};
