import { useAppUpdate } from "@/app/providers/useAppUpdate";
import { useAuth } from "@/app/providers/useAuth";
import { useInstallApp } from "@/app/providers/useInstallApp";
import { ThemeToggle } from "@/components/themeToggle/ThemeToggle";
import { LanguageDialog } from "@/features/profile/components/LanguageDialog";
import { TimeZoneDialog } from "@/features/profile/components/TimeZoneDialog";
import { PlanSwitcher } from "@/features/plans/components/PlanSwitcher";
import { useState } from "react";
import { InstallInstructionsDialogView } from "./InstallInstructionsDialogView";
import { NavbarView } from "./NavbarView";

// The account names the app on its pages and sends the user back to it.
const CLIENT_ID = "findraco";

export function Navbar() {
  const { user, accountUrl, signOut } = useAuth();
  const { state, update } = useAppUpdate();
  const { mode, install, instructionsOpen, closeInstructions } = useInstallApp();
  const [timeZoneOpen, setTimeZoneOpen] = useState(false);
  const [languageOpen, setLanguageOpen] = useState(false);

  return (
    <>
      <NavbarView
        userName={user?.name ?? ""}
        changePasswordUrl={accountUrl ? `${accountUrl}/password?client_id=${CLIENT_ID}` : undefined}
        onSignOut={signOut}
        onOpenTimeZone={() => setTimeZoneOpen(true)}
        onOpenLanguage={() => setLanguageOpen(true)}
        timeZoneDialog={
          <TimeZoneDialog open={timeZoneOpen} onOpenChange={setTimeZoneOpen} />
        }
        languageDialog={<LanguageDialog open={languageOpen} onOpenChange={setLanguageOpen} />}
        planSwitcher={<PlanSwitcher />}
        themeToggle={<ThemeToggle />}
        update={state.kind === "available" ? { version: state.version, onUpdate: update } : undefined}
        install={mode ? { onInstall: install } : undefined}
      />
      {mode === "ios" && (
        <InstallInstructionsDialogView
          open={instructionsOpen}
          onOpenChange={(open) => {
            if (!open) closeInstructions();
          }}
        />
      )}
    </>
  );
}
