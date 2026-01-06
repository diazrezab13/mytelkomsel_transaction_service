package com.mytelkomsel.mytelkomsel_transaction_service.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

@Slf4j
@Component
public class LogFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Pastikan menggunakan org.springframework.web.util.ContentCachingRequestWrapper
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request, 10000);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            String requestBody = new String(requestWrapper.getContentAsByteArray(), request.getCharacterEncoding());
            String responseBody = new String(responseWrapper.getContentAsByteArray(), response.getCharacterEncoding());

            log.info("\n" +
                    "==================== [API LOG] ====================\n" +
                    "METHOD      : {}\n" +
                    "URI         : {}\n" +
                    "REQUEST     : {}\n" +
                    "RESPONSE    : {}\n" +
                    "STATUS      : {}\n" +
                    "===================================================",
                    request.getMethod(), request.getRequestURI(), requestBody, responseBody, response.getStatus());

            // PENTING: copy body kembali agar data tidak hilang di client
            responseWrapper.copyBodyToResponse();
        }
    }
}