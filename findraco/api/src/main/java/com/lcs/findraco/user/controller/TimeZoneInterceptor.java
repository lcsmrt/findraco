package com.lcs.findraco.user.controller;

import com.lcs.findraco.shared.security.AuthenticatedUser;
import com.lcs.findraco.shared.web.RequestHeaders;
import com.lcs.findraco.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Keeps {@code users.time_zone} in step with the device: an authenticated request carrying a different,
 * valid {@code Time-Zone} header stores it while the user's mode is automatic. A request whose header
 * matches costs one read and no write.
 */
public class TimeZoneInterceptor implements HandlerInterceptor {

    private final UserService userService;

    public TimeZoneInterceptor(UserService userService) {
        this.userService = userService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String zone = request.getHeader(RequestHeaders.TIME_ZONE);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (zone != null) {
            AuthenticatedUser.of(authentication).ifPresent(user -> userService.adoptDeviceTimeZone(user.id(), zone));
        }
        return true;
    }
}
