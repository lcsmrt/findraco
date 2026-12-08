import { useChooseCompanion } from "@/api/services/useProfileService";
import { useGetSheet } from "@/api/services/useSheetService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { SheetView } from "./SheetView";

export function SheetPage() {
  const { data: sheet, isPending, refetch } = useGetSheet();
  const choose = useChooseCompanion();

  if (isPending) return <LoadingState />;
  if (!sheet) return <LoadFailedView onRetry={() => void refetch()} />;
  return (
    <SheetView
      sheet={sheet}
      isSaving={choose.isPending}
      saveFailed={choose.isError}
      onChooseCompanion={(animal) => choose.mutate(animal)}
    />
  );
}
