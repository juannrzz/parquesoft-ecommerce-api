package com.parquesoft.ecommerce.service;

import com.parquesoft.ecommerce.entity.OrderEntity;
import com.parquesoft.ecommerce.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void testCreateOrder_Success() {
        OrderEntity order = new OrderEntity();
        order.setCustomerId(1L);
        order.setTotalAmount(185000.5);
        order.setStatus("PAID");

        when(orderRepository.save(order)).thenAnswer(invocation -> invocation.getArgument(0));

        OrderEntity savedOrder = orderService.createOrder(order);

        assertEquals("PENDING", savedOrder.getStatus());
        assertNotNull(savedOrder.getOrderDate());
        verify(orderRepository).save(order);
    }

    @Test
    void testCreateOrder_ThrowsException_WhenTotalIsZeroOrNegative() {
        for (double amount : new double[]{0.0, -50.0}) {
            OrderEntity invalidOrder = new OrderEntity();
            invalidOrder.setTotalAmount(amount);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> orderService.createOrder(invalidOrder)
            );

            assertEquals("El monto total del pedido debe ser mayor a cero", exception.getMessage());
        }

        verify(orderRepository, never()).save(any(OrderEntity.class));
    }

    @Test
    void testCreateOrder_KeepsProvidedOrderDate() {
        LocalDateTime orderDate = LocalDateTime.of(2026, 11, 13, 19, 30);
        OrderEntity order = new OrderEntity();
        order.setTotalAmount(100.0);
        order.setOrderDate(orderDate);

        when(orderRepository.save(order)).thenAnswer(invocation -> invocation.getArgument(0));

        OrderEntity savedOrder = orderService.createOrder(order);

        assertEquals(orderDate, savedOrder.getOrderDate());
    }

    @Test
    void testGetOrderById_Success() {
        OrderEntity order = new OrderEntity();
        order.setId(1L);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertEquals(order, orderService.getOrderById(1L).orElseThrow());
    }

    @Test
    void testGetOrderById_NotFound() {
        when(orderRepository.findById(9L)).thenReturn(Optional.empty());

        assertTrue(orderService.getOrderById(9L).isEmpty());
    }

    @Test
    void testCancelOrder_RejectsShippedOrder() {
        OrderEntity order = new OrderEntity();
        order.setStatus("SHIPPED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class, () -> orderService.cancelOrder(1L));
        verify(orderRepository, never()).save(any(OrderEntity.class));
    }

    @Test
    void testCancelOrder_SetsCancelledStatus() {
        OrderEntity order = new OrderEntity();
        order.setStatus("PENDING");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.cancelOrder(1L);

        assertEquals("CANCELLED", order.getStatus());
        verify(orderRepository).save(order);
    }
}
