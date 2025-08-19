package org.example.demo2.service.impl;

import org.example.demo2.exception.BadRequestException;
import org.example.demo2.exception.ResourceNotFoundException;
import org.example.demo2.model.dto.OrderItemDTO;
import org.example.demo2.model.dto.OrderResponseDTO;
import org.example.demo2.model.dto.OrderStatus;
import org.example.demo2.model.entity.*;
import org.example.demo2.repository.*;
import org.example.demo2.security.JwtFilter;
import org.example.demo2.service.CartService;
import org.example.demo2.service.OrderService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.nio.file.AccessDeniedException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.example.demo2.model.dto.OrderStatus.*;


@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CartProductRepository cartProductRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private UserRepository userRepository;


    @Override
    public OrderResponseDTO createOrder(String shippingAddress) {
        OrderResponseDTO responseDTO = new OrderResponseDTO();
        User user = userRepository.findByEmail(JwtFilter.CURRENT_USER);

        Cart cart = cartRepository.findByUserIdAndIsActive(user.getId(), true).orElseThrow(
                () -> new ResourceNotFoundException("Active cart not found"));
        List<CartProduct> cartProducts = cartProductRepository.findCartProductsByCartId(cart.getId());
        if (cartProducts.isEmpty()) throw new ResourceNotFoundException("Cart not found");

        Order order = new Order();
        order.setUserId(user.getId());
        order.setCartId(cart.getId());
        order.setShippingAddress(shippingAddress);
        order.setStatus(PENDING);
        order.setCreateAt(LocalDate.now());
        order.setUpdateAt(LocalDate.now());

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        List<Integer> listProductId = new ArrayList<>();
        cartProducts.forEach(cartProduct -> {
            listProductId.add(cartProduct.getProductId());
        });
        List<Product> productList = productRepository.findAllById(listProductId);
        order.setTotalAmount(totalAmount);
        orderRepository.save(order);

        List<OrderItemDTO> listOderItemsResponse = new ArrayList<>();
        for (CartProduct cartProduct : cartProducts) {
            OrderItem items = new OrderItem();
            items.setOrderId(order.getId());
            items.setQuantity(cartProduct.getQuantity());

            Product products = productList.stream().filter(

                            product -> product.getId().equals(cartProduct.getProductId())).findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found in cart"));
            items.setProductId(products.getId());
            items.setPrice(products.getPrice());
            OrderItemDTO orderItemDTO = new OrderItemDTO();
            orderItemDTO.setProductId(products.getId());
            orderItemDTO.setProductName(products.getName());
            orderItemDTO.setUnitPrice(products.getPrice());
            orderItemDTO.setQuantity(products.getStockQuantity());

            orderItems.add(items);
            listOderItemsResponse.add(orderItemDTO);
            totalAmount = totalAmount.add(items.getPrice().multiply(BigDecimal.valueOf(cartProduct.getQuantity())));
        }
        // Luu tat ca item o cart vao order
        orderItemRepository.saveAll(orderItems);
        cart.setIsActive(false);
        cartRepository.save(cart);
        responseDTO.setOrderId(order.getId());
        responseDTO.setUserId(user.getId());
        responseDTO.setShippingAddress(shippingAddress);
        responseDTO.setTotalAmount(totalAmount);
        responseDTO.setDiscount(BigDecimal.ZERO);
        responseDTO.setCreatAt(LocalDate.now());
        responseDTO.setUpdateAt(LocalDate.now());
        responseDTO.setCartId(cart.getId());
        responseDTO.setStatus(responseDTO.getStatus());
        responseDTO.setListOderItems(listOderItemsResponse);
        return responseDTO;
    }

    @Override
    public List<OrderResponseDTO> getOrdersByUserId(Integer userId) {
        return orderRepository.findAllByUserId(userId).stream()
                .map(order -> modelMapper.map(order, OrderResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancelOrder(Integer orderId) {

        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() == PENDING || order.getStatus() == CONFIRMED) {
            order.setStatus(CANCELLED);
        } else {
            throw new BadRequestException("Cannot cancel order at this stage");
        }

        order.setStatus(CANCELLED);
        order.setUpdateAt(LocalDate.now());

        orderRepository.save(order);
    }

    @Override
    public void nextStepOrder(Integer orderId, boolean isStepFailed) {
        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new ResourceNotFoundException("Order not found")
        );

        if (isStepFailed &&
                (order.getStatus() == PENDING ||
                        order.getStatus() == CANCELLED ||
                        order.getStatus() == OrderStatus.PROCESSING)) {

            order.setStatus(OrderStatus.FAILED);
        } else {
            switch (order.getStatus()) {
                case PENDING:
                    order.setStatus(CONFIRMED);
                    break;
                case CONFIRMED:
                    order.setStatus(OrderStatus.PROCESSING);
                    break;
                case PROCESSING:
                    order.setStatus(OrderStatus.SHIPPED);
                    break;
                case SHIPPED:
                    order.setStatus(OrderStatus.DELIVERED);
                    break;
                default:
                    throw new BadRequestException("Cannot advance order from status: " + order.getStatus());
            }
            orderRepository.save(order);
        }
    }

    public void returnOrder(Integer orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != DELIVERED) {
            throw new BadRequestException("Only delivered orders can be returned.");
        }

        order.setStatus(RETURNED);
        orderRepository.save(order);
    }


}






