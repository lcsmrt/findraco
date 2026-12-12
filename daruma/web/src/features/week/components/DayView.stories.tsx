import type { Meta, StoryObj } from "@storybook/react-vite";
import { fn } from "storybook/test";
import { agenda, block } from "./agendaStoryData";
import { DayView } from "./DayView";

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
          block("Trabalho", "Trabalho", 540, 1080),
          block("Treino B", "Treino", 1110, 1180, MOVABLE),
          block("Leitura", "Leitura", 1320, 1350, { ...MOVABLE, seriesId: 8 }),
        ],
        640,
      ),
    },
  },
};

export const Overlap: Story = {
  args: {
    day: {
      ...BASE,
      agenda: agenda(
        [
          block("Reunião", "Compromisso", 600, 720, { lane: 0, lanes: 2 }),
          block("Estudo de inglês", "Estudo", 660, 780, { lane: 1, lanes: 2 }),
          block("Lazer", "Lazer", 840, 900),
        ],
        300,
      ),
    },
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
        [block("Trabalho", "Trabalho", 540, 1080), block("Treino A", "Treino", 1110, 1180, { done: true }), block("Leitura", "Leitura", 1320, 1350, { done: true })],
        640,
      ),
    },
  },
};
