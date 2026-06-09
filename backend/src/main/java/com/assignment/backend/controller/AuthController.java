package com.assignment.backend.controller;

import com.assignment.backend.dto.LoginResponse;
import com.assignment.backend.dto.RegisterRequest;
import com.assignment.backend.dto.RequestLogin;
import com.assignment.backend.entity.User;
import com.assignment.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public LoginResponse userLogin(@RequestBody RequestLogin requestLogin){
        return userService.login(requestLogin);
    }

    @PostMapping("/register")
    public String userRegister(@RequestBody RegisterRequest request){
        return userService.register(request);
    }

    @GetMapping("/get-all-users")
    public List<User> getAllUsers(){
        return userService.getAllUsers();
    }

    @GetMapping("/hello")
    public String greet(){
        return "hello mawa...!";
    }


}
