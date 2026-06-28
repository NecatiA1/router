package com.route.controller;

import com.route.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Neden GET endpoint'i ekledik?
    // İleride frontend harita ekranında kullanıcının stamina ve avatar bilgilerini
    // veritabanından çekip ekranda göstermek için bu temiz kapıya ihtiyacımız
    // olacak.
    @GetMapping("/check-email")
    public ResponseEntity<?> checkEmail(@RequestParam String email) {
        boolean exists = userService.emailExists(email);
        return ResponseEntity.ok(Map.of("exists", exists));
    }
}