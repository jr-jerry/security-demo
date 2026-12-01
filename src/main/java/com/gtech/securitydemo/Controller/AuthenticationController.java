package com.gtech.securitydemo.Controller;

import com.gtech.securitydemo.Entity.Person;
import com.gtech.securitydemo.Services.AuthService;
import com.gtech.securitydemo.Services.PersonService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/authenticate")
public class AuthenticationController {

    public AuthenticationController(AuthService authService, PersonService personService) {
        this.authService = authService;
        this.personService = personService;
    }

    private final AuthService authService;
    private final PersonService personService;


    @PostMapping("/signUp")
    public ResponseEntity<String> signUp(@RequestBody Person person){
        personService.save(person);
       return new ResponseEntity<>("Success full SignUp",HttpStatus.CREATED) ;
    }
    @PostMapping("/login")
    public ResponseEntity<Map<String,String>> login(@RequestBody Person person){
        // authentication mechanism trigger for incoming user credentail !
        Map<String,String> map=authService.userLogin(person.getUsername(),person.getPassword());

        ResponseCookie responseCookie= ResponseCookie
                .from("refresh_token",map.get("refresh_token"))
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .maxAge(10*24*60*60)
                .build();

        // return that access-token to user
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,responseCookie.toString())
                .body(Map.of("Access_token",map.get("access_token")));

    }
}
