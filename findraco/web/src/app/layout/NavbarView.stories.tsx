import type { Meta, StoryObj } from "@storybook/react-vite";
import { ChevronsUpDown, Moon } from "lucide-react";
import { page } from "@vitest/browser/context";
import { expect, fn, screen, waitFor } from "storybook/test";
import { Button } from "@/components/button/base/Button";
import { NavbarView } from "./NavbarView";

const meta = {
  title: "App/NavbarView",
  component: NavbarView,
  parameters: { layout: "fullscreen" },
  args: {
    userName: "Ada Lovelace",
    changePasswordUrl: "https://account.example/password?client_id=findraco",
    onSignOut: fn(),
    onOpenTimeZone: fn(),
    onOpenLanguage: fn(),
    timeZoneDialog: null,
    languageDialog: null,
    planSwitcher: (
      <Button variant="ghost">
        Household
        <ChevronsUpDown />
      </Button>
    ),
    themeToggle: (
      <Button variant="ghost" size="icon" aria-label="Toggle theme">
        <Moon />
      </Button>
    ),
  },
} satisfies Meta<typeof NavbarView>;
export default meta;

type Story = StoryObj<typeof meta>;

export const SignedIn: Story = {
  play: async ({ args, canvas, userEvent }) => {
    await expect(canvas.getByText("AL")).toBeVisible();
    await expect(canvas.queryByText("Update available")).toBeNull();
    await userEvent.click(canvas.getByText("AL"));
    await userEvent.click(await screen.findByRole("menuitem", { name: "Logout" }));
    await expect(args.onSignOut).toHaveBeenCalledTimes(1);
    // Choosing an item closes the menu; the a11y check runs once it has left.
    await waitFor(() => expect(screen.queryByRole("menu")).toBeNull());
  },
};

export const UpdateWaiting: Story = {
  args: { update: { version: "1.0.0-beta.99", onUpdate: fn() } },
  play: async ({ args, canvas, userEvent }) => {
    await expect(canvas.getByText("Update available")).toBeInTheDocument();
    await userEvent.click(canvas.getByText("AL"));
    await userEvent.click(
      await screen.findByRole("menuitem", { name: "Update to 1.0.0-beta.99" }),
    );
    await expect(args.update?.onUpdate).toHaveBeenCalledTimes(1);
    await waitFor(() => expect(screen.queryByRole("menu")).toBeNull());
  },
};

export const Installable: Story = {
  args: { install: { onInstall: fn() } },
  play: async ({ args, canvas, userEvent }) => {
    await userEvent.click(canvas.getByText("AL"));
    await userEvent.click(await screen.findByRole("menuitem", { name: "Install app" }));
    await expect(args.install?.onInstall).toHaveBeenCalledTimes(1);
    await waitFor(() => expect(screen.queryByRole("menu")).toBeNull());
  },
};

export const UpdateWaitingAndInstallable: Story = {
  args: {
    update: { version: "1.0.0-beta.99", onUpdate: fn() },
    install: { onInstall: fn() },
  },
  play: async ({ canvas, userEvent }) => {
    await userEvent.click(canvas.getByText("AL"));
    const items = await screen.findAllByRole("menuitem");
    await expect(items.map((item) => item.textContent)).toEqual([
      "Update to 1.0.0-beta.99",
      "Install app",
      "Time zone",
      "Language / Idioma",
      "Change password",
      "Logout",
    ]);
  },
};

export const OpenTimeZone: Story = {
  play: async ({ args, canvas, userEvent }) => {
    await userEvent.click(canvas.getByText("AL"));
    await userEvent.click(
      await screen.findByRole("menuitem", { name: "Time zone" }),
    );
    await expect(args.onOpenTimeZone).toHaveBeenCalledTimes(1);
    await waitFor(() => expect(screen.queryByRole("menu")).toBeNull());
  },
};

export const OpenLanguage: Story = {
  play: async ({ args, canvas, userEvent }) => {
    await userEvent.click(canvas.getByText("AL"));
    await userEvent.click(await screen.findByRole("menuitem", { name: "Language / Idioma" }));
    await expect(args.onOpenLanguage).toHaveBeenCalledTimes(1);
    await waitFor(() => expect(screen.queryByRole("menu")).toBeNull());
  },
};

// The avatar is the only way to the menu: it draws the ring for the keyboard and is a 44 px target on a phone.
export const AvatarFocusAndSize: Story = {
  play: async ({ canvas, userEvent }) => {
    await page.viewport(414, 896);
    const trigger = canvas.getByText("AL").closest("button");
    if (!trigger) throw new Error("The avatar has no menu trigger");
    // Tab walks from the start of the page: the plan switcher, the theme toggle, then the avatar.
    await userEvent.tab();
    await userEvent.tab();
    await userEvent.tab();
    await expect(trigger).toHaveFocus();
    await waitFor(() => {
      const { width, height } = trigger.getBoundingClientRect();
      expect([width, height]).toEqual([44, 44]);
      const style = getComputedStyle(trigger);
      expect(style.boxShadow).toContain("rgb(161, 74, 7)");
    });
  },
};

export const LongPlanName: Story = {
  tags: ["!test"],
  args: {
    userName: "Maria Fernanda da Silva Albuquerque Mendes",
    planSwitcher: (
      <Button variant="ghost">
        Household finances shared with the whole family
        <ChevronsUpDown />
      </Button>
    ),
  },
};

export const Mobile: Story = {
  tags: ["!test"],
  globals: { viewport: { value: "mobile1" } },
};
