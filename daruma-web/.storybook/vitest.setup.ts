import * as a11yAddonAnnotations from "@storybook/addon-a11y/preview";
import { setProjectAnnotations } from "@storybook/react-vite";
import * as projectAnnotations from "./preview";

// The a11y annotations run axe after each story; without them `a11y.test` in preview.tsx has no effect.
setProjectAnnotations([a11yAddonAnnotations, projectAnnotations]);
