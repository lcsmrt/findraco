import type { Meta, StoryObj } from "@storybook/react-vite";
import { expect, fn, within } from "storybook/test";
import { AgendaWeek } from "./AgendaWeek";
import { agenda, block, week } from "./agendaStoryData";

const SLEEP = block("Sono", "Sono", 0, 420, { habit: "sleep", seriesId: null });
const WORKDAY = agenda([SLEEP, block("Trabalho", "Trabalho", 540, 1080), block("Treino B", "Treino", 1110, 1180), block("Leitura", "Leitura", 1320, 1350)], 1060);
const QUIET = agenda([SLEEP], 420);
const PAST = agenda([SLEEP, block("Trabalho", "Trabalho", 540, 1080, { done: true })], 960, null);
const OVERLOADED = agenda(
  [
    SLEEP,
    block("Trabalho", "Trabalho", 420, 1440),
    block("Estudo", "Estudo", 0, 0, { untimed: true, start: null, end: null, startMinute: null, endMinute: null, durationMinutes: 90 }),
  ],
  1530,
);
const CLASHING = agenda(
  [
    SLEEP,
    block("Trabalho", "Trabalho", 540, 1080, { clash: true, lane: 0, lanes: 2 }),
    block("Consulta", "Compromisso", 1020, 1110, { clash: true, lane: 1, lanes: 2 }),
  ],
  1050,
);

const meta = {
  title: "Week/AgendaWeek",
  component: AgendaWeek,
  args: { gameDay: "2026-12-02", onOpenDay: fn() },
} satisfies Meta<typeof AgendaWeek>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Normal: Story = {
  args: { days: week([QUIET, WORKDAY, WORKDAY, WORKDAY, WORKDAY, WORKDAY, QUIET]) },
};

/** Row of Thursday 03/12, the fifth day of the story week. */
const THURSDAY = /qui 03/;

export const DoesNotFit: Story = {
  args: { days: week([QUIET, WORKDAY, WORKDAY, WORKDAY, OVERLOADED, WORKDAY, QUIET]) },
  play: async ({ canvasElement }) => {
    const row = within(within(canvasElement).getByRole("button", { name: THURSDAY }));

    await expect(row.getByText("Não cabe: passa 1h30")).toBeInTheDocument();
    await expect(row.queryByText(/livre/)).toBeNull();
  },
};

export const Clash: Story = {
  args: { days: week([QUIET, WORKDAY, WORKDAY, WORKDAY, CLASHING, WORKDAY, QUIET]) },
  play: async ({ canvasElement }) => {
    const canvas = within(canvasElement);

    await expect(within(canvas.getByRole("button", { name: THURSDAY })).getByText("choque")).toBeInTheDocument();
    await expect(canvas.getAllByText("choque")).toHaveLength(1);
  },
};

export const PastDays: Story = {
  args: { days: week([PAST, PAST, PAST, WORKDAY, WORKDAY, WORKDAY, QUIET]) },
  play: async ({ canvasElement }) => {
    const sunday = within(within(canvasElement).getByRole("button", { name: /dom 29/ }));

    await expect(sunday.queryByText(/livre/)).toBeNull();
    await expect(sunday.queryByText(/Não cabe/)).toBeNull();
    await expect(sunday.queryByText("choque")).toBeNull();
  },
};

export const EmptyWeek: Story = {
  args: { days: week([QUIET, QUIET, QUIET, QUIET, QUIET, QUIET, QUIET]) },
};
