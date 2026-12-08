package com.qst.login.controller;


import com.qst.domain.entity.Mess;
import com.qst.domain.entity.User;
import com.qst.login.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/login")
public class LoginController {
    @Autowired
    UserService userService;

    @PostMapping("/register")
    public Mess Register(@RequestBody User user){
        return userService.register(user);
    }
    @GetMapping("/activation")
    public String getActivation(String token){
        return userService.activation(token);
    }


    @PostMapping("/login")
    public Mess Login(@RequestBody User user){
        return userService.login(user);
    }
    @GetMapping("/getInfo")
    public Mess getInfo(@RequestHeader(value = "id",required = false)Integer id){
        return userService.getInfo(id);
    }
}
