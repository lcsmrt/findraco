package com.lcs.daruma.night.config;

import com.lcs.bff.AccountIdentity;
import com.lcs.bff.LocalUserProvisioner;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import org.springframework.stereotype.Component;

/**
 * At each sign-in through the account, finds the player of the account user (the account as issuer, its id of the
 * user as subject) or creates it: a player who played before the account keeps every record, since the cutover
 * rewrote their issuer to the account's and the subject was already the same id.
 */
@Component
public class AccountPlayerProvisioner implements LocalUserProvisioner {

    private final PlayerService players;
    private final Clock clock;

    public AccountPlayerProvisioner(PlayerService players, Clock clock) {
        this.players = players;
        this.clock = clock;
    }

    @Override
    public void provision(AccountIdentity identity) {
        players.findOrCreate(new PlayerRef(identity.issuer(), identity.subject()), clock.instant());
    }
}
