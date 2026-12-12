package com.lcs.daruma.agenda.controller;

import com.lcs.daruma.agenda.model.MoveCommand;
import com.lcs.daruma.agenda.request.MoveEventRequest;
import com.lcs.daruma.agenda.response.MovedResponse;
import com.lcs.daruma.agenda.service.AgendaMoveService;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Agenda")
public class AgendaController {

    private final AgendaMoveService moves;

    public AgendaController(AgendaMoveService moves) {
        this.moves = moves;
    }

    @Operation(
            summary = "Moves a planned habit to another day of the week, keeping its time; refused for a past or "
                    + "done block, for a day outside today through Saturday, and for a block that changed since it "
                    + "was read")
    @PostMapping(AgendaRoutes.MOVES)
    public ResponseEntity<MovedResponse> move(
            @RequestBody @Valid MoveEventRequest request, @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(moves.move(
                player,
                new MoveCommand(
                        request.eventId(), request.seriesId(), request.day(), request.version(), request.toDay())));
    }
}
