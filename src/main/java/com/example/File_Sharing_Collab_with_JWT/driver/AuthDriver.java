package com.example.File_Sharing_Collab_with_JWT.driver;


import com.example.File_Sharing_Collab_with_JWT.model.Role;
import com.example.File_Sharing_Collab_with_JWT.model.User;
import com.example.File_Sharing_Collab_with_JWT.repository.UserRepository;
import com.example.File_Sharing_Collab_with_JWT.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthDriver {
    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    UserRepository userRepository;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/register")
    public String registerUser(@RequestBody RegisterRequest  req) {
        if (userRepository.existsByUsername(req.username)){
            return "Username is already in use";
        }

        User user = User.builder()
                .username(req.username)
                .email(req.email)
                .password(passwordEncoder.encode(req.password))
                .role(Role.ROLE_USER)
                .build();
        
        userRepository.save(user);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public String authenticateUser(@RequestBody LoginRequest req) {
        System.out.println("Attempting to log in for: " + req.username);
       try {
           Authentication authentication = authenticationManager.authenticate(
                   new UsernamePasswordAuthenticationToken(req.username, req.password)
           );
           System.out.println("Authentication Successful");
           SecurityContextHolder.getContext().setAuthentication(authentication);
           return jwtUtils.generateJwtToken(authentication);
           }
       catch (BadCredentialsException e) {
           System.err.println("ERROR: Password mismatch for user " + req.username);
           throw new RuntimeException("Invalid Password lol");
       }
       catch (Exception e){
           System.err.println("LOGIN ERROR: " + e.getMessage());
           e.printStackTrace();
           throw new RuntimeException("Login Failed: " + e.getMessage());
       }
    }

    static class RegisterRequest {
        public String username;
        public String password;
        public String email;
    }
    static class LoginRequest {
        public String username;
        public String password;
    }

}
