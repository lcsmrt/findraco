import type { Meta, StoryObj } from "@storybook/react-vite";
import { Icon } from "./Icon";
import { ICONS, type IconName } from "./icons";

const meta = { title: "Icon/Icon", component: Icon, args: { name: "check" } } satisfies Meta<typeof Icon>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Check: Story = {};

export const Labelled: Story = { args: { name: "x", label: "Fechar", size: 24 } };

export const All: Story = {
  render: () => (
    <ul className="flex flex-wrap gap-4 text-foreground">
      {(Object.keys(ICONS) as IconName[]).map((name) => (
        <li key={name} className="flex items-center gap-2">
          <Icon name={name} size={16} />
          <Icon name={name} size={24} />
          <span className="text-caption">{name}</span>
        </li>
      ))}
    </ul>
  ),
};
