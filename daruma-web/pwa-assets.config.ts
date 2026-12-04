import { defineConfig, minimal2023Preset } from "@vite-pwa/assets-generator/config";

// The source already carries its own margin, so the preset's extra padding would shrink the doll.
// The ink fills the area a transparent PNG would show as white or black on a launcher.
const background = { fit: "contain", background: "#1b1412" } as const;

export default defineConfig({
  headLinkOptions: { preset: "2023" },
  preset: {
    ...minimal2023Preset,
    transparent: { ...minimal2023Preset.transparent, padding: 0 },
    maskable: { ...minimal2023Preset.maskable, padding: 0, resizeOptions: background },
    apple: { ...minimal2023Preset.apple, padding: 0, resizeOptions: background },
  },
  images: ["public/daruma-icon.svg"],
});
