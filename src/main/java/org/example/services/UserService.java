package org.example.services;

import org.example.User;
import org.example.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));  // 🔐 Aquí se encripta
        return userRepository.save(user);
    }

    public User findAdmin() {
        return userRepository.findByRole("admin");
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User authenticateUser(String name, String password) {
        User user = userRepository.findByName(name);
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    public User findByName(String name) {
        return userRepository.findByName(name);
    }
    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
    }

    public void promoteToAdmin(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        user.setRole("admin");
        userRepository.save(user);
    }

    public void demoteToUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        user.setRole("user");
        userRepository.save(user);
    }


}
