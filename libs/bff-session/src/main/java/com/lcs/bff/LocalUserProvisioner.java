package com.lcs.bff;

/**
 * The app's hook into a sign-in: it creates or updates its local profile of the account user before the session
 * opens. A failure here fails the sign-in.
 */
@FunctionalInterface
public interface LocalUserProvisioner {

    void provision(AccountIdentity identity);
}
