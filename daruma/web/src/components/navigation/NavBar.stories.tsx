import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { NavBar } from "./NavBar";

const TABS = [
  { to: "/", label: "Início" },
  { to: "/ficha", label: "Ficha" },
  { to: "/semana", label: "Semana" },
  { to: "/conta", label: "Conta" },
];

const meta = {
  title: "Navigation/NavBar",
  component: NavBar,
  args: { tabs: TABS, activeTo: "/" },
  parameters: { layout: "fullscreen" },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <div className="h-24">
          <Story />
        </div>
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof NavBar>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Home: Story = {};
export const Sheet: Story = { args: { activeTo: "/ficha" } };
export const Account: Story = { args: { activeTo: "/conta" } };
