package com.csit321g3.agenda.eduverse.config;

import com.csit321g3.agenda.eduverse.repository.UserActivityRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.ZoneId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Records, at most once per session per day, that the signed-in user was active.
 * This is what the "Active Students" numbers on the Reports page count.
 */
@Component
public class ActivityTrackingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(ActivityTrackingInterceptor.class);
    private static final String SESSION_KEY = "eduverse.activityRecordedOn";

    private final UserActivityRepository userActivityRepository;
    private final ZoneId zone;

    public ActivityTrackingInterceptor(
            UserActivityRepository userActivityRepository,
            @Value("${eduverse.timezone:Asia/Manila}") String timezone
    ) {
        this.userActivityRepository = userActivityRepository;
        this.zone = ZoneId.of(timezone);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return true;
        }

        HttpSession session = request.getSession(false);
        LocalDate today = LocalDate.now(zone);
        if (session != null && today.equals(session.getAttribute(SESSION_KEY))) {
            return true;
        }

        try {
            userActivityRepository.recordActivity(auth.getName(), today);
            if (session != null) {
                session.setAttribute(SESSION_KEY, today);
            }
        } catch (RuntimeException ex) {
            // Never fail the user's request because analytics could not be written.
            log.warn("Could not record activity for {}: {}", auth.getName(), ex.getMessage());
        }
        return true;
    }
}
