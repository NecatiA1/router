package com.route.repository;

import com.route.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring JPA'nın sihri: Sadece bu metodun adını yazıyoruz,
    // o arka planda "SELECT * FROM users WHERE email = ?" sorgusunu kendi yazıyor!
    boolean existsByEmail(String email);

    java.util.Optional<User> findByEmail(String email);
}