package com.lcs.account.oauth.service;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The grants the provider issued, one row each in {@code oauth2_authorization}, whose principal name is the user id:
 * the apps' sign-ins and the connectors'.
 */
@Service
public class GrantService {

    private final JdbcOperations jdbc;

    public GrantService(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    /** Ends every grant of the user: their refresh tokens fail and no new token is issued. */
    @Transactional
    public void revokeAll(String subject) {
        jdbc.update("DELETE FROM oauth2_authorization WHERE principal_name = ?", subject);
    }
}
