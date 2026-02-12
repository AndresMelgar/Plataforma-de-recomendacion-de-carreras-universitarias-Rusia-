package org.example.repositories;

import org.example.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByRole(String role);
    User findByNameAndPassword(String name, String password);
    User findByName(String name);
}
