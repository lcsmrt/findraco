package com.lcs.daruma.pause.service;

import com.lcs.daruma.pause.model.PauseRange;
import com.lcs.daruma.pause.repository.PauseRepository;
import com.lcs.daruma.shared.config.DarumaTransactional;
import java.util.List;
import org.springframework.stereotype.Service;

/** The planned pauses of a player. */
@Service
public class PauseService {

    private final PauseRepository pauses;

    public PauseService(PauseRepository pauses) {
        this.pauses = pauses;
    }

    @DarumaTransactional(readOnly = true)
    public List<PauseRange> rangesOf(long playerId) {
        return pauses.ranges(playerId);
    }
}
