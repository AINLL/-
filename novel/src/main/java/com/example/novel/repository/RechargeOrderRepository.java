package com.example.novel.repository;

import com.example.novel.domain.RechargeOrder;
import com.example.novel.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RechargeOrderRepository extends JpaRepository<RechargeOrder, Long> {
    List<RechargeOrder> findByUserOrderByCreatedAtDesc(User user);
}
