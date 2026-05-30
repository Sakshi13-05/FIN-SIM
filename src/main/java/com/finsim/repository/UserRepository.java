package com.finsim.repository;

import com.finsim.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {

    List<User> findByBalanceBetween(double minBalance, double maxBalance);
}
