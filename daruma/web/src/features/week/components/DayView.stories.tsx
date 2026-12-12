import type { Meta, StoryObj } from "@storybook/react-vite";
import { expect, fn, userEvent, within } from "storybook/test";
import { agenda, block } from "./agendaStoryData";
import { DayView } from "./DayView";

const SLEEP = block("Sono", "Sono", 0, 420, { habit: "sleep", seriesId: null });
const MOVABLE = { movable: true, movableDays: ["2026-12-03", "2026-12-04", "2026-12-05"], seriesId: 7 };

const meta = {
  title: "Week/DayView",
  component: DayView,
  args: { onBack: fn(), onMove: fn() },
} satisfies Meta<typeof DayView>;
export default meta;

type Story = StoryObj<typeof meta>;

const BASE = { date: "2026-12-02", checkin: false, workouts: 0, pages: 0, folgas: [] };

export const Normal: Story = {
  args: {
    day: {
      ...BASE,
      agenda: agenda(
        [
          SLEEP,
          block("Trabalho", "Trabalho", 540, 1080),
          block("Treino B", "Treino", 1110, 1180, MOVABLE),
          block("Leitura", "Leitura", 1320, 1350, { ...MOVABLE, seriesId: 8 }),
        ],
        1060,
      ),
    },
  },
  play: async ({ canvasElement }) => {
    const canvas = within(canvasElement);

    await expect(canvas.getByText("00:00")).toBeInTheDocument();
    await expect(canvas.getByText("12:00")).toBeInTheDocument();
    await expect(canvas.getByText("24:00")).toBeInTheDocument();
  },
};

export const Overlap: Story = {
  args: {
    day: {
      ...BASE,
      agenda: agenda(
        [
          block("Reunião", "Compromisso", 600, 720, { lane: 0, lanes: 2, clash: true }),
          block("Estudo de inglês", "Estudo", 660, 780, { lane: 1, lanes: 2, clash: true }),
          block("Lazer", "Lazer", 840, 900),
        ],
        300,
      ),
    },
  },
  play: async ({ canvasElement }) => {
    const items = within(canvasElement).getAllByRole("listitem");
    const clashing = items.filter((item) => item.dataset.clash === "true");

    await expect(clashing.map((item) => item.textContent)).toEqual([expect.stringContaining("Reunião"), expect.stringContaining("Estudo de inglês")]);
  },
};

export const Untimed: Story = {
  args: {
    day: {
      ...BASE,
      agenda: agenda(
        [
          block("Trabalho", "Trabalho", 540, 1080),
          block("Treino B", "Treino", 0, 0, { ...MOVABLE, untimed: true, start: null, end: null, startMinute: null, endMinute: null, durationMinutes: 70 }),
        ],
        610,
      ),
    },
  },
};

const PARTY = { fullStart: "2026-12-11T22:00:00", fullEnd: "2026-12-12T02:00:00" };

export const ContinuesTomorrow: Story = {
  args: {
    day: {
      ...BASE,
      date: "2026-12-11",
      agenda: agenda([SLEEP, block("Festa", "Lazer", 1320, 1440, { continuesNext: true, fullStart: PARTY.fullStart, fullEnd: PARTY.fullEnd })], 540),
    },
  },
  play: async ({ canvasElement }) => {
    const canvas = within(canvasElement);

    await expect(canvas.getByText("continua amanhã")).toBeInTheDocument();
    await expect(canvas.queryByText("vem de ontem")).toBeNull();
  },
};

const FROM_YESTERDAY = block("Festa", "Lazer", 0, 120, { day: "2026-12-11", fromPrevious: true, fullStart: PARTY.fullStart, fullEnd: PARTY.fullEnd });

export const FromYesterday: Story = {
  args: { day: { ...BASE, date: "2026-12-12", agenda: agenda([FROM_YESTERDAY, block("Sono", "Sono", 120, 540, { habit: "sleep", seriesId: null })], 540) } },
  play: async ({ canvasElement }) => {
    const canvas = within(canvasElement);

    await expect(canvas.getByText("vem de ontem")).toBeInTheDocument();
    await expect(canvas.queryByText("continua amanhã")).toBeNull();
  },
};

export const WholeBlock: Story = {
  args: { day: { ...BASE, date: "2026-12-12", agenda: agenda([FROM_YESTERDAY], 120) } },
  play: async ({ canvasElement }) => {
    const canvas = within(canvasElement);

    await expect(canvas.queryByText("sex 22:00 - sáb 02:00")).toBeNull();
    await userEvent.click(canvas.getByRole("button", { name: /Festa/ }));
    await expect(canvas.getByText("sex 22:00 - sáb 02:00")).toBeInTheDocument();
  },
};

export const PastDay: Story = {
  args: {
    day: {
      ...BASE,
      date: "2026-11-30",
      checkin: true,
      workouts: 1,
      pages: 12,
      night: { points: 3, good: true, wakeDriftMinutes: 12, wokeAt: "06:42", wakeTarget: "06:30" },
      agenda: agenda(
        [SLEEP, block("Trabalho", "Trabalho", 540, 1080), block("Treino A", "Treino", 1110, 1180, { done: true }), block("Leitura", "Leitura", 1320, 1350, { done: true })],
        1060,
        null,
      ),
    },
  },
};
