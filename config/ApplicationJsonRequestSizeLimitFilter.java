package com.sidbi.onlinepan.security.config;

import com.sidbi.onlinepan.common.dto.Res;
import com.sidbi.onlinepan.common.enums.APICodes;
import com.sidbi.onlinepan.common.utils.JSONUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.io.PrintWriter;

@Slf4j
@Configuration
@WebFilter
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApplicationJsonRequestSizeLimitFilter extends OncePerRequestFilter {


    @Autowired
    private  DispatcherServlet dispatcherServlet;


    public ApplicationJsonRequestSizeLimitFilter(){
        //
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (request.getContentLengthLong() > 50000000) {
            throw new IOException("Request content exceeded limit of 50 MB");
        }
        boolean flag = validateUrl(request, response);
        if (flag)
            filterChain.doFilter(request, response);
        else {
            log.info("ApplicationJsonRequestSizeLimitFilter ::[URL_NOT_FOUND]");
            Res apiError = new Res(APICodes.URL_NOT_FOUND.getStatusCode(), APICodes.URL_NOT_FOUND.getStatusMsg());
            response.setStatus(HttpStatus.NOT_FOUND.value());
            PrintWriter writer = response.getWriter();
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(JSONUtils.getStringfromObject(apiError));
            writer.flush();
        }
    }

    private boolean validateUrl(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (null == getHandler(request)) {
            return false;
        }
        return true;
    }

    protected HandlerExecutionChain getHandler(HttpServletRequest request) {
        if (dispatcherServlet.getHandlerMappings() != null) {
            for (HandlerMapping mapping : dispatcherServlet.getHandlerMappings()) {
                try {
                    HandlerExecutionChain handler = mapping.getHandler(request);
                    if (handler != null) {
                        return handler;
                    }
                } catch (Exception ex) {
                    log.error("Exeception In getHandler::[{}]", ex.getMessage());
                }
            }
        }
        return null;
    }
}

