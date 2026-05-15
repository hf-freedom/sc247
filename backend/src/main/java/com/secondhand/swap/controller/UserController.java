package com.secondhand.swap.controller;

import com.secondhand.swap.dto.Result;
import com.secondhand.swap.entity.User;
import com.secondhand.swap.repository.InMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3007")
public class UserController {

    @Autowired
    private InMemoryRepository repository;

    @GetMapping
    public Result<List<User>> getAllUsers() {
        return Result.success(repository.findAllUsers());
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable String id) {
        User user = repository.findUserById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    @PostMapping
    public Result<User> createUser(@RequestBody User user) {
        user.setId(null);
        user.setUpdateTime(user.getCreateTime());
        return Result.success(repository.saveUser(user));
    }

    @PostMapping("/login")
    public Result<User> login(@RequestParam String username, @RequestParam String password) {
        List<User> users = repository.findAllUsers();
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return Result.success(user);
            }
        }
        return Result.error("用户名或密码错误");
    }
}
