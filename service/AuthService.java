package com.sidbi.onlinepan.security.service;


import com.sidbi.onlinepan.common.dto.Res;
import com.sidbi.onlinepan.security.dto.LoginRequest;
import com.sidbi.onlinepan.security.dto.LoginRes;
import com.sidbi.onlinepan.security.dto.Users;
import com.sidbi.onlinepan.security.dto.UsersRes;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

public interface AuthService {
    ResponseEntity<Res> generateToken(LoginRequest req,String clientId);

    ResponseEntity<UsersRes> createUser(Users req);

    ResponseEntity<Resource> obterLog();
}
