package com.sidbi.onlinepan.security.service;

import com.sidbi.onlinepan.common.dto.Res;
import com.sidbi.onlinepan.common.enums.APICodes;
import com.sidbi.onlinepan.security.config.JwtTokenProvider;
import com.sidbi.onlinepan.security.dto.LoginRequest;
import com.sidbi.onlinepan.security.dto.LoginRes;
import com.sidbi.onlinepan.security.dto.Users;
import com.sidbi.onlinepan.security.dto.UsersRes;
import com.sidbi.onlinepan.security.model.CustomUserDtls;
import io.jsonwebtoken.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.Optional;

import static com.sidbi.onlinepan.common.utils.Utils.findNullOrEmptyFields;
import static com.sidbi.onlinepan.common.utils.Utils.isObjectNull;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;

    private final JwtTokenProvider tokenProvider;



    private final CustomUserDetailsService userDetailsService;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtTokenProvider tokenProvider, CustomUserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public ResponseEntity<Res> generateToken(LoginRequest req,String clientId) {
        if (isObjectNull(req)) {
            return new ResponseEntity<>(new Res(APICodes.MISSING_INPUTS.getStatusCode(), "Request can not be null.", null), HttpStatus.OK);
        }
        List<String> nullOrEmptyFields = findNullOrEmptyFields(req);
        if (!nullOrEmptyFields.isEmpty()) {
            return new ResponseEntity<>(new Res(APICodes.MISSING_INPUTS.getStatusCode(), "Fields " + nullOrEmptyFields + " cannot be null or Empty", null), HttpStatus.OK);
        }
        Res res = new Res();
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("client-id", clientId);
        try {
            Object response =getToken(req);
            res.setPayload(response);
            res.setUtilsDetails(req.getUtilsDetails());
            res.setStatusMsg(APICodes.SUCCESS.getStatusMsg());
            res.setStatusCode(APICodes.SUCCESS.getStatusCode());
        } catch (Exception e) {
            log.info("Exception In validatePan:[{}]", e.getMessage());
            if(e instanceof  BadCredentialsException ){
                res.setStatusMsg(APICodes.BAD_CREDENTIALS.getStatusMsg());
                res.setStatusCode(APICodes.BAD_CREDENTIALS.getStatusCode());
            }
            else{
                res.setStatusMsg(APICodes.TECHNICAL_ERROR.getStatusMsg());
                res.setStatusCode(APICodes.TECHNICAL_ERROR.getStatusCode());
            }
        }
        return new ResponseEntity<>(res,httpHeaders, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<UsersRes> createUser(Users req) {
        if (isObjectNull(req)) {
            return new ResponseEntity<>(new UsersRes(APICodes.MISSING_INPUTS.getStatusCode(), "Request can not be null."), HttpStatus.OK);
        }
        List<String> nullOrEmptyFields = findNullOrEmptyFields(req);
        if (!nullOrEmptyFields.isEmpty()) {
            return new ResponseEntity<>(new UsersRes(APICodes.MISSING_INPUTS.getStatusCode(), "Fields " + nullOrEmptyFields + " cannot be null or Empty"), HttpStatus.OK);
        }
        UsersRes res = new UsersRes();
        try {
            userDetailsService.createUser(req);
            res.setStatuscode(APICodes.ALLOW_SUCCESS.getStatusCode());
            res.setMessage("User created successfully[clientId:" + req.getClientId() + "]");
        } catch (Exception e) {
            log.error("Exception in createUser method::[{}]", e.getLocalizedMessage());
            res.setStatuscode(APICodes.TECHNICAL_ERROR.getStatusCode());
            res.setMessage("Unable to createUser ");
        }
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<Resource> obterLog() {
        Resource resource = new FileSystemResource(new File("logs/onlinepaninfo.log"));
        String contentType = "application/octet-stream";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }


    private Object getToken(LoginRequest req) {
        Authentication authentication = authenticateUser(req)
                .orElseThrow(() -> new IOException("Couldn't login user [" + req + "]"));
        CustomUserDtls customUserDetails = (CustomUserDtls) authentication.getPrincipal();
        log.info("Logged in User returned [API]: " + customUserDetails.getUsername());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        LoginRes loginRes = new LoginRes();
        loginRes.setStatusCode(APICodes.ALLOW_SUCCESS.getStatusCode());
        loginRes.setStatusMsg("token generated successfully");
        loginRes.setToken(generateToken(customUserDetails));
        return loginRes;
    }


    private Optional<Authentication> authenticateUser(LoginRequest loginRequest) {
        return Optional.ofNullable(authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())));
    }

    private String generateToken(CustomUserDtls customUserDetails) {
        return tokenProvider.generateToken(customUserDetails);
    }

}
