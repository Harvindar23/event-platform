package com.eventplatform.common.web;

import com.eventplatform.common.constants.HttpHeaderConstants;
import com.eventplatform.common.constants.LoggingConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String correlationId = resolveCorrelationId(request.getHeader(HttpHeaderConstants.CORRELATION_ID));
        MDC.put(LoggingConstants.MDC_CORRELATION_ID, correlationId);
        response.setHeader(HttpHeaderConstants.CORRELATION_ID, correlationId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(LoggingConstants.MDC_CORRELATION_ID);
        }
    }

    private String resolveCorrelationId(String header) {
        if (StringUtils.hasText(header) && header.length() <= LoggingConstants.MAX_CORRELATION_ID_LENGTH) {
            return header;
        }
        return UUID.randomUUID().toString();
    }
}
