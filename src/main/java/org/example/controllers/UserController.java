package org.example.controllers;

import org.example.LoginRequest;
import org.example.User;
import org.example.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@RequestBody User user) {
        User savedUser = userService.registerUser(user);
        return ResponseEntity.ok(savedUser);
    }

    @GetMapping("/admin")
    public ResponseEntity<User> getAdmin() {
        User admin = userService.findAdmin();
        return ResponseEntity.ok(admin);
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllUsers(@RequestParam String name) {
        User user = userService.findByName(name);

        if (user == null) {
            return ResponseEntity.status(401).body("Usuario no encontrado");
        }

        if (!user.getRole().equalsIgnoreCase("admin")) {
            return ResponseEntity.status(403).body("Acceso denegado: solo administradores");
        }

        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginUser(@RequestBody LoginRequest loginRequest) {
        User user = userService.authenticateUser(loginRequest.getName(), loginRequest.getPassword());

        Map<String, String> response = new HashMap<>();

        if (user == null) {
            response.put("message", "Invalid credentials");
            return ResponseEntity.status(401).body(response);
        }


        response.put("userName", user.getName());


        if (user.getRole().equals("admin")) {
            response.put("redirectUrl", "http://localhost:63342/Tesis/MostrarDatosLocalhost/static/admin-dashboard.html");
        } else {
            response.put("redirectUrl", "http://localhost:63342/Tesis/MostrarDatosLocalhost/static/question.html?name=" + user.getName());
        }

        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.ok("Usuario eliminado");
    }

    @PutMapping("/{id}/promote")
    public ResponseEntity<String> promoteToAdmin(@PathVariable Long id) {
        userService.promoteToAdmin(id);
        return ResponseEntity.ok("Usuario promovido a admin");
    }
    @PutMapping("/{id}/demote")
    public ResponseEntity<String> demoteToUser(@PathVariable Long id) {
        userService.demoteToUser(id);
        return ResponseEntity.ok("Usuario cambiado a rol 'user'");
    }

    @GetMapping("/current")
    public ResponseEntity<User> getCurrentUser(@RequestParam String name) {
        User user = userService.findByName(name);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(404).body(null);
        }
    }
}
