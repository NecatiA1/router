package com.route.repository;

import com.route.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    // Bir kullanıcının tüm rotaları — en yeni önce
    List<Route> findByUserIdOrderByCreatedAtDesc(Long userId);
}
