package com.sidbi.onlinepan.security.config;


import com.sidbi.onlinepan.common.dto.Res;
import com.sidbi.onlinepan.common.enums.APICodes;
import com.sidbi.onlinepan.common.utils.JSONUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.PrintWriter;
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        PrintWriter writer = response.getWriter();
        Res res = new Res(APICodes.UNAUTHORIZED.getStatusCode(), APICodes.UNAUTHORIZED.getStatusMsg());
        writer.write(JSONUtils.getStringfromObjectExcluedeNull(res));
        writer.flush();
    }
}
