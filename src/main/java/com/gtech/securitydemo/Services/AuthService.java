package com.gtech.securitydemo.Services;

import java.util.Map;

public interface AuthService {
    Map<String,String> userLogin(String sendUsername, String password );
}
