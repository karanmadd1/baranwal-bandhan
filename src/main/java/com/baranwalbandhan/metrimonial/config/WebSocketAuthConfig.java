package com.baranwalbandhan.metrimonial.config;

import com.baranwalbandhan.metrimonial.security.JwtUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
public class WebSocketAuthConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public WebSocketAuthConfig(JwtUtil jwtUtil, UserDetailsService userDetailsService) {

        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {

        registration.interceptors(new ChannelInterceptor() {

            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {

                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                if (accessor == null) {
                    throw new AccessDeniedException("Invalid STOMP message");
                }

                StompCommand command = accessor.getCommand();

                if (StompCommand.CONNECT.equals(command)) {

                    authenticateConnection(accessor);

                } else if (StompCommand.SUBSCRIBE.equals(command)) {

                    validateSubscription(accessor);

                } else if (StompCommand.SEND.equals(command)) {

                    throw new AccessDeniedException("Client messages are not allowed");
                }

                return message;
            }
        });
    }

    private void authenticateConnection(StompHeaderAccessor accessor) {

        String authorization = accessor.getFirstNativeHeader("Authorization");

        if (authorization == null || !authorization.startsWith("Bearer ")) {

            throw new AccessDeniedException("JWT token required");
        }

        String token = authorization.substring(7).trim();

        if (token.isEmpty()) {
            throw new AccessDeniedException("JWT token required");
        }

        try {

            String email = jwtUtil.extractEmail(token);

            if (email == null || email.isBlank()) {
                throw new AccessDeniedException("Invalid JWT subject");
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            if (!jwtUtil.validateToken(token, userDetails)) {

                throw new AccessDeniedException("Invalid or expired JWT token");
            }

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            accessor.setUser(authentication);

        } catch (Exception exception) {

            throw new AccessDeniedException("WebSocket authentication failed", exception);
        }
    }

    private void validateSubscription(StompHeaderAccessor accessor) {

        // Check whether the user is authenticated
        if (!(accessor.getUser() instanceof Authentication authentication) || !authentication.isAuthenticated()) {

            throw new AccessDeniedException("Authentication required");
        }

        // Get requested subscription destination
        String destination = accessor.getDestination();

        // Allow only private notification subscriptions
        if (!"/user/queue/notifications".equals(destination)) {

            throw new AccessDeniedException("Subscription not allowed");
        }
    }
}
