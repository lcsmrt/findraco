import { Navigate, Route, Routes } from "react-router-dom";
import { AccountPage } from "@/features/account/AccountPage";
import { CheckinFormPage } from "@/features/checkin/CheckinFormPage";
import { SheetPage } from "@/features/sheet/SheetPage";
import { EvolutionPage } from "@/features/training/EvolutionPage";
import { RegisterWorkoutPage } from "@/features/training/RegisterWorkoutPage";
import { TrainingPage } from "@/features/training/TrainingPage";
import { WeekPage } from "@/features/week/WeekPage";
import { ProfilePage } from "@/features/profile/ProfilePage";
import { HomePage } from "@/features/home/HomePage";
import { NightFormPage } from "@/features/sleep/NightFormPage";
import { AppLayout } from "../layout/AppLayout";
import { PATHS } from "./paths";
import { RequireSession } from "./RequireSession";

export function AppRouter() {
  return (
    <Routes>
      <Route element={<RequireSession />}>
        <Route element={<AppLayout />}>
          <Route path={PATHS.home} element={<HomePage />} />
          <Route path={PATHS.sheet} element={<SheetPage />} />
          <Route path={PATHS.week} element={<WeekPage />} />
          <Route path={PATHS.training} element={<TrainingPage />} />
          <Route path={PATHS.registerWorkout} element={<RegisterWorkoutPage />} />
          <Route path={PATHS.evolution} element={<EvolutionPage />} />
          <Route path={PATHS.night} element={<NightFormPage />} />
          <Route path={PATHS.checkin} element={<CheckinFormPage />} />
          <Route path={PATHS.profile} element={<ProfilePage />} />
          <Route path={PATHS.account} element={<AccountPage />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to={PATHS.home} replace />} />
    </Routes>
  );
}
