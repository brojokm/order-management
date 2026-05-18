package com.oms.repository;

import com.oms.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"lineItems"})
    List<Order> findAllByCustomer_IdOrderByOrderDateDesc(Long customerId);

    @EntityGraph(attributePaths = {"lineItems"})
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findWithLineItemsById(@Param("id") Long id);

    @Query(value = "SELECT COUNT(*) FROM oms_orders WHERE customer_id = :customerId", nativeQuery = true)
    long countAllOrdersForCustomer(@Param("customerId") Long customerId);
}
