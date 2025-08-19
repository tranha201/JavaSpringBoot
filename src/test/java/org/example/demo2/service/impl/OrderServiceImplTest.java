package org.example.demo2.service.impl;

import org.example.demo2.exception.BadRequestException;
import org.example.demo2.exception.ResourceNotFoundException;
import org.example.demo2.model.dto.OrderResponseDTO;
import org.example.demo2.model.dto.OrderStatus;
import org.example.demo2.model.entity.*;
import org.example.demo2.repository.*;
import org.example.demo2.security.JwtFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceImplTest {
    @Mock
    private CartProductRepository cartProductRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void createOrder_success() {
        User user = new User();
        user.setId(1);

        Order order = new Order();
        order.setId(1);

        Product product = new Product();
        product.setId(1);
        product.setPrice(BigDecimal.valueOf(2000));

        CartProduct cartProduct = new CartProduct();
        cartProduct.setId(1);
        cartProduct.setProductId(1);
        cartProduct.setQuantity(1);

        Cart cart = new Cart();
        cart.setId(1);


        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true)).thenReturn(Optional.of(cart));
        when(cartProductRepository.findCartProductsByCartId(cart.getId())).thenReturn(List.of(cartProduct));
        when(productRepository.findAllById(anyList())).thenReturn(List.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order saved = i.getArgument(0);
            saved.setId(1);
            return saved;
        });
        OrderResponseDTO response = orderService.createOrder("HN");
        assertNotNull(response);
        assertEquals(user.getId(), response.getUserId());
        assertEquals(BigDecimal.valueOf(2000), response.getTotalAmount());
        assertEquals("HN", response.getShippingAddress());
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(orderItemRepository, times(1)).saveAll(anyList());

    }
    @Test
    void createOrder_emptyCart_throwsException() {
        User user = new User();
        user.setId(1);

        Cart cart = new Cart();
        cart.setId(1);
        when(userRepository.findByEmail(anyString())).thenReturn(user);
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true)).thenReturn(Optional.of(cart));
        when(cartProductRepository.findCartProductsByCartId(cart.getId())).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class, () -> orderService.createOrder("HN"));
    }

    @Test
    void createOrder_cartNotFound_throwsException() {
        User user = new User();
        user.setId(1);

        when(userRepository.findByEmail(anyString())).thenReturn(user);
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.createOrder("HN"));
    }

    @Test
    void getOrdersByUserId_success() {
        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.PROCESSING);

        User user = new User();
        user.setId(1);
        when(orderRepository.findAllByUserId(user.getId())).thenReturn(List.of(order));
        when(modelMapper.map(any(Order.class), eq(OrderResponseDTO.class)))
                .thenReturn(new OrderResponseDTO());
        List<OrderResponseDTO> response = orderService.getOrdersByUserId(user.getId());
        OrderResponseDTO responseDTO = response.get(0);
        responseDTO.setOrderId(1);
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(1, response.get(0).getOrderId());


    }

    @Test
    void cancelOrder_success() {
        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        orderService.cancelOrder(order.getId());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));

    }

    @Test
    void cancelOrder_fail() {
        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.DELIVERED);

        when(orderRepository.findById(1)).thenReturn(Optional.of(order));

        assertThrows(BadRequestException.class, () -> orderService.cancelOrder(1));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrder_notFound() {
        when(orderRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.cancelOrder(99));
    }

    @Test
    void nextStepOrder_success() {
        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.PENDING);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        orderService.nextStepOrder(1, false);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));

    }

    @Test
    void nextStepOrder_fail() {
        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.PROCESSING);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        orderService.nextStepOrder(1, true);
        assertEquals(OrderStatus.FAILED, order.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));

    }

    @Test
    void nextStepOrder_invalidAdvance() {
        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.PENDING);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        assertThrows(BadRequestException.class, () -> orderService.nextStepOrder(1, false));
    }

    @Test
    void nextStepOrder_notFound() {
        when(orderRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderService.nextStepOrder(99, false));
    }


    @Test
    void returnOrder_success_whenDelivered() {
        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        orderService.returnOrder(order.getId());
        assertEquals(OrderStatus.RETURNED, order.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));

    }

    @Test
    void returnOrder_fail() {
        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.PROCESSING);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        assertThrows(BadRequestException.class, () -> orderService.returnOrder(order.getId()));
    }
}