package com.sidbi.onlinepan.security.config;

import java.io.IOException;
import java.io.PrintWriter;



import com.sidbi.onlinepan.common.dto.Res;
import com.sidbi.onlinepan.common.enums.APICodes;
import com.sidbi.onlinepan.common.utils.JSONUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final HandlerExceptionResolver resolver;

    @Autowired
    public JwtAuthenticationEntryPoint(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse httpServletResponse, AuthenticationException ex) throws IOException {
        if (request.getAttribute("jakarta.servlet.error.exception") != null) {
            Throwable throwable = (Throwable) request.getAttribute("jakarta.servlet.error.exception");
            resolver.resolveException(request, httpServletResponse, null, (Exception) throwable);
            Res res = getRes(throwable);
            httpServletResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            httpServletResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
            PrintWriter writer = httpServletResponse.getWriter();
            writer.write(JSONUtils.getStringfromObjectExcluedeNull(res));
            writer.flush();
        }
        if (!httpServletResponse.isCommitted()) {
            httpServletResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpServletResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
            PrintWriter writer = httpServletResponse.getWriter();
            Res res = new Res(APICodes.UNAUTHORIZED.getStatusCode(), APICodes.UNAUTHORIZED.getStatusMsg());
            writer.write(JSONUtils.getStringfromObjectExcluedeNull(res));
            writer.flush();
        }
    }

    private static Res getRes(Throwable throwable) {
        Res res = new Res();
        if (throwable instanceof IOException e) {
            log.info("JwtAuthenticationEntryPoint ::IOException::[{}]",e.getMessage());
            res.setStatusMsg(e.getLocalizedMessage());
            res.setStatusCode(APICodes.TECHNICAL_ERROR.getStatusCode());
        } else if (throwable instanceof BadCredentialsException e) {
            log.info("JwtAuthenticationEntryPoint ::[Credentials are not matching with client-id]");
            res.setStatusMsg(e.getMessage());
            res.setStatusCode(APICodes.CLIENT_ID_MISMATCH.getStatusCode());
        } else {
            log.info("JwtAuthenticationEntryPoint ::TECHNICAL_ERROR::[{}]",throwable.getMessage());
            res.setStatusMsg(APICodes.TECHNICAL_ERROR.getStatusMsg());
            res.setStatusCode(APICodes.TECHNICAL_ERROR.getStatusCode());
        }
        return res;
    }
}
