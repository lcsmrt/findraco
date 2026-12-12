import { useState } from "react";
import type { AgendaBlockResponse } from "@/api/dtos";
import { useMoveEvent } from "@/api/services/useAgendaService";
import { recordErrorMessage } from "@/lib/recordError";
import { moveReply } from "./utils/moveReply";

/** The agenda tab's steps: a day opened full screen, a block being moved, and the Daruma's reply once it moved. */
export function useAgendaFlow() {
  const [openDate, setOpenDate] = useState<string | null>(null);
  const [moving, setMoving] = useState<AgendaBlockResponse | null>(null);
  const [reply, setReply] = useState<string | null>(null);
  const moveEvent = useMoveEvent();

  function openDay(date: string) {
    setReply(null);
    setOpenDate(date);
  }

  function cancelMove() {
    moveEvent.reset();
    setMoving(null);
  }

  function pickDay(toDay: string) {
    if (!moving) return;
    const { eventId, seriesId, day, version } = moving;
    moveEvent.mutate(
      { eventId, seriesId, day, version, toDay },
      {
        onSuccess: (moved) => {
          setReply(moveReply(moved));
          setMoving(null);
          setOpenDate(null);
        },
      },
    );
  }

  return {
    openDate,
    moving,
    reply,
    openDay,
    closeDay: () => setOpenDate(null),
    startMove: setMoving,
    cancelMove,
    pickDay,
    closeReply: () => setReply(null),
    isMoving: moveEvent.isPending,
    moveError: recordErrorMessage(moveEvent.error),
  };
}
