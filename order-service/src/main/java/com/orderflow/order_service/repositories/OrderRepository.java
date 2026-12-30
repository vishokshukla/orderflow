package com.orderflow.order_service.repositories;

import com.orderflow.order_service.config.OrderStatus;
import com.orderflow.order_service.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    Page<Order> findAllByStatus(Pageable pageable, OrderStatus orderStatus);

}
