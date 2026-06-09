package com.assignment.backend.service;


import com.assignment.backend.dto.LoginResponse;
import com.assignment.backend.dto.RegisterRequest;
import com.assignment.backend.dto.RequestLogin;
import com.assignment.backend.entity.Role;
import com.assignment.backend.entity.User;
import com.assignment.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String register(RegisterRequest request){

        if (userRepository.findByUsername(request.getUserName()).isPresent()) {
            throw new RuntimeException("Username is already taken!");
        }

        User user = new User();
        user.setUsername(request.getUserName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(Role.USER);

        userRepository.save(user);

        return "User Registered Successfully...!";
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();

    }

    public LoginResponse login(RequestLogin login){

        User user = userRepository
                .findByUsername(login.getUserName())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        boolean matches =
                passwordEncoder.matches(
                        login.getPassword(),
                        user.getPassword());

        if(!matches){
            throw new RuntimeException("Invalid credentials");
        }
        LoginResponse loginResponse = new LoginResponse();

        loginResponse.setToken(jwtService.generateToken(user));
        loginResponse.setRole(user.getRole().name());

        return loginResponse;
    }

}
