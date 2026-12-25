package tn.eniso.computehive.modules.users.ws.rest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import tn.eniso.computehive.core.infra.ref.UserRef;
import tn.eniso.computehive.modules.users.infra.UserInfo;
import tn.eniso.computehive.modules.users.infra.UserRole;
import tn.eniso.computehive.modules.users.infra.UserStatus;
import tn.eniso.computehive.modules.users.service.api.UsersModule;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class SessionAuthenticationFilter
    extends OncePerRequestFilter {

    public static final String USER_ID_ATTRIBUTE =
        "computehive.userId";

    private final UsersModule users;

    public SessionAuthenticationFilter(UsersModule users) {
        this.users = users;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain
    ) throws ServletException, IOException {

        if (SecurityContextHolder.getContext()
            .getAuthentication() == null) {

            HttpSession session = request.getSession(false);

            if (session != null) {
                Object value = session.getAttribute(
                    USER_ID_ATTRIBUTE
                );

                if (value instanceof String userId) {
                    Optional<UserInfo> optional =
                        users.findById(userId);

                    if (optional.isPresent()) {
                        UserInfo user = optional.get();

                        if (user.status() == UserStatus.ACTIVE) {
                            authenticate(user);
                        } else {
                            session.invalidate();
                        }
                    } else {
                        session.invalidate();
                    }
                }
            }
        }

        chain.doFilter(request, response);
    }

    private void authenticate(UserInfo user) {
        String authority = user.role() == UserRole.ADMIN
            ? "ROLE_ADMIN"
            : "ROLE_MEMBER";

        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(
                user.id(),
                null,
                List.of(new SimpleGrantedAuthority(authority))
            );

        authentication.setDetails(new UserRef(
            user.id(),
            user.name(),
            user.role().name()
        ));

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);
    }
}
