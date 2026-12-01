package com.gtech.securitydemo.Services;

import com.gtech.securitydemo.Util.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.Map;

/**
 * 1000-->1sec
 * 60000->60sec
 * 5*60,000-->30,0,000 mili Sec
 */
@Service
public class AuthServiceImpl implements AuthService {
    public AuthServiceImpl(JwtUtil jwtUtil, AuthenticationManager authenticationManager) {
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    private AuthenticationManager authenticationManager;


    private final JwtUtil jwtUtil;

    @Override
    public Map<String,String> userLogin(String sendUsername,String password ) {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(sendUsername,password);

        Authentication authentication=authenticationManager.authenticate(token);

        String verifiedUserName= ((User)authentication.getPrincipal()).getUsername();
        System.out.println("verifiedUserName:"+verifiedUserName);

        String access_token=jwtUtil.generateToken(verifiedUserName);
        String refresh_token=jwtUtil.generateRefreshToken(verifiedUserName);

        return Map.of("access_token",access_token,"refresh_token",refresh_token);
    }
}
