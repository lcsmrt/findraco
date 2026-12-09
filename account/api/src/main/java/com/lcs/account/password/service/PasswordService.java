package com.lcs.account.password.service;

import com.lcs.account.logout.service.LogoutService;
import com.lcs.account.password.request.ChangePasswordRequest;
import com.lcs.account.shared.security.AuthenticatedUser;
import com.lcs.account.shared.security.BrowserSessions;
import com.lcs.account.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordService {

    private final UserService users;
    private final BrowserSessions browserSessions;
    private final LogoutService logoutService;

    public PasswordService(UserService users, BrowserSessions browserSessions, LogoutService logoutService) {
        this.users = users;
        this.browserSessions = browserSessions;
        this.logoutService = logoutService;
    }

    /**
     * Changes the password, proven by the current one, like other systems do: this browser stays signed in; every
     * other account session of the user, every app signed in from them and every connector grant ends.
     */
    @Transactional
    public void change(AuthenticatedUser user, ChangePasswordRequest dto, String currentSessionId) {
        users.changePassword(user.id(), dto.currentPassword(), dto.newPassword());
        browserSessions.endOthers(user.subject(), currentSessionId);
        logoutService.endEveryGrant(user.subject());
    }
}
