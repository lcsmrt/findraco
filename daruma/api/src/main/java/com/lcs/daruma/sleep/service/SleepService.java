package com.lcs.daruma.sleep.service;

import com.lcs.daruma.character.model.NightScore;
import com.lcs.daruma.character.model.NightScoring;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SettingsHistory;
import com.lcs.daruma.character.model.SleepNight;
import com.lcs.daruma.character.model.SleepRegularity;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.profile.service.ProfileService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.model.SleepTimes;
import com.lcs.daruma.sleep.repository.SleepFactRepository;
import com.lcs.daruma.sleep.response.SleepRecordedResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Records a night: resolves which night it is, refuses what the rules refuse, stores one immutable fact and answers
 * what it scored. The player's row is locked for the whole write, so two concurrent writes of one night run one after
 * the other. A night scores from its own times and the nights around it, never from when it was recorded.
 */
@Service
public class SleepService {

    private final PlayerService players;
    private final SleepFactRepository facts;
    private final ProfileService profiles;
    private final Clock clock;

    public SleepService(PlayerService players, SleepFactRepository facts, ProfileService profiles, Clock clock) {
        this.players = players;
        this.facts = facts;
        this.profiles = profiles;
        this.clock = clock;
    }

    @DarumaTransactional
    public SleepRecordedResponse record(PlayerRef ref, RecordSleepCommand command) {
        return record(ref, command, clock.instant());
    }

    @DarumaTransactional
    public SleepRecordedResponse record(PlayerRef ref, RecordSleepCommand command, Instant now) {
        Player player = players.lockForWrite(ref, command.zone(), now);
        if (command.idempotencyKey() != null) {
            Optional<SleepNight> stored = facts.findByKey(player.id(), command.idempotencyKey());
            if (stored.isPresent()) {
                return answer(player, stored.get());
            }
        }
        SleepTimes.Resolved resolved =
                SleepTimes.resolve(command.night(), command.slept(), command.woke(), now, player.zone());
        facts.insert(
                FactStamp.of(
                        player.id(),
                        resolved.night().toString(),
                        now,
                        player.zone(),
                        command.source(),
                        command.idempotencyKey()),
                resolved.night(),
                resolved.sleptAt().toInstant(),
                resolved.wokeAt().toInstant(),
                command.wakeFeeling());
        return answer(
                player,
                new SleepNight(
                        resolved.night(),
                        resolved.sleptAt().toInstant(),
                        resolved.wokeAt().toInstant(),
                        command.wakeFeeling(),
                        player.zone(),
                        LocalDateTime.ofInstant(now, player.zone())));
    }

    /** The effective night of each date, oldest first: what the engine reads. */
    @DarumaTransactional(readOnly = true)
    public List<SleepNight> nightsOf(long playerId) {
        return facts.effective(playerId);
    }

    /** The night as this fact recorded it, scored against the effective nights around it. */
    private SleepRecordedResponse answer(Player player, SleepNight recorded) {
        Rules rules = Rules.CURRENT;
        Map<LocalDate, SleepNight> byNight = new HashMap<>();
        facts.effective(player.id()).forEach(night -> byNight.put(night.night(), night));
        byNight.put(recorded.night(), recorded);
        NightScore score =
                NightScoring.score(recorded, SleepRegularity.of(byNight, recorded.night(), rules.sleep()), rules);
        return SleepRecordedResponse.of(
                score, NightScoring.wakeDrift(recorded, new SettingsHistory(profiles.settingsOf(player.id()), rules)));
    }
}
