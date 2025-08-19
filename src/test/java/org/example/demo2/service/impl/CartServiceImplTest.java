package org.example.demo2.service.impl;

import org.example.demo2.exception.ResourceNotFoundException;
import org.example.demo2.model.dto.CartProductDTO;
import org.example.demo2.model.dto.CartSummaryResponseDTO;
import org.example.demo2.model.dto.ProductDTO;
import org.example.demo2.model.entity.Cart;
import org.example.demo2.model.entity.CartProduct;
import org.example.demo2.model.entity.Product;
import org.example.demo2.model.entity.User;
import org.example.demo2.repository.CartProductRepository;
import org.example.demo2.repository.CartRepository;
import org.example.demo2.repository.ProductRepository;
import org.example.demo2.repository.UserRepository;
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

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartProductRepository cartProductRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartServiceImpl cartService;



    // CASE 1: Cart chưa tồn tại => tạo mới
    @Test
    void addItem_whenCartNotExist_thenCreateNewCartAndAddProduct() {
        // given
        User user = new User();
        user.setId(1);
        user.setUserName("testUser");


        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.empty());

        Cart newCart = new Cart();
        newCart.setId(10);
        newCart.setUserId(user.getId());
        newCart.setIsActive(true);
        when(cartRepository.save(any(Cart.class))).thenReturn(newCart);

        when(cartProductRepository.findByCartIdAndProductId(anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        when(cartProductRepository.save(any(CartProduct.class))).thenReturn(new CartProduct());

        when(productRepository.findById(100)).thenReturn(Optional.of(new org.example.demo2.model.entity.Product()));

        // when
        CartSummaryResponseDTO response = cartService.addItem(100);

        // then
        assertThat(response).isNotNull();
        verify(cartRepository, times(1)).save(any(Cart.class));
        verify(cartProductRepository, times(1)).save(any(CartProduct.class));
    }

    // CASE 2: Cart đã tồn tại nhưng product chưa có trong cart
    @Test
    void addItem_whenCartExistButProductNotExist_thenAddNewProduct() {
        // given
        User user = new User();
        user.setId(1);
        user.setUserName("testUser");
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);

        Cart cart = new Cart();
        cart.setId(10);
        cart.setUserId(user.getId());
        cart.setIsActive(true);
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.of(cart));

        when(cartProductRepository.findByCartIdAndProductId(cart.getId(), 100))
                .thenReturn(Optional.empty());

        CartProduct saved = new CartProduct();
        saved.setCartId(cart.getId());
        saved.setProductId(100);
        saved.setQuantity(1);
        saved.setCreateAt(LocalDate.now());
        saved.setUpdateAt(LocalDate.now());
        when(cartProductRepository.save(any(CartProduct.class))).thenReturn(saved);

        when(productRepository.findById(100)).thenReturn(Optional.of(new org.example.demo2.model.entity.Product()));

        // when
        CartSummaryResponseDTO response = cartService.addItem(100);

        // then
        assertThat(response).isNotNull();
        verify(cartProductRepository, times(1)).save(any(CartProduct.class));
    }

    // CASE 3: Cart + product đã tồn tại => tăng số lượng
    @Test
    void addItem_whenCartExistAndProductExist_thenIncreaseQuantity() {
        // given
        User user = new User();
        user.setId(1);
        user.setUserName("testUser");
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);

        Cart cart = new Cart();
        cart.setId(10);
        cart.setUserId(user.getId());
        cart.setIsActive(true);
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.of(cart));

        CartProduct existing = new CartProduct();
        existing.setCartId(cart.getId());
        existing.setProductId(100);
        existing.setQuantity(2);
        when(cartProductRepository.findByCartIdAndProductId(cart.getId(), 100))
                .thenReturn(Optional.of(existing));

        when(cartProductRepository.save(any(CartProduct.class))).thenReturn(existing);

        when(productRepository.findById(100)).thenReturn(Optional.of(new org.example.demo2.model.entity.Product()));

        // when
        CartSummaryResponseDTO response = cartService.addItem(100);

        // then
        assertThat(response).isNotNull();
        verify(cartProductRepository, times(1)).save(any(CartProduct.class));
    }

    // CASE 4: Product không tồn tại trong DB => throw exception
    @Test
    void addItem_whenProductNotExist_thenThrowException() {
        // given
        User user = new User();
        user.setId(1);
        user.setUserName("testUser");
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);

        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.of(new Cart()));

        when(productRepository.findById(999)).thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> cartService.addItem(999))
                .isInstanceOf(ResourceNotFoundException.class);
    }
    @Test
    void getActiveCart_cartNotFound() {
        User user = new User();
        user.setId(1);
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> cartService.getActiveCart())
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cart not found for user");
    }

    @Test
    void getActiveCart_whenCartExists() {
        // given
        User user = new User();
        user.setId(1);
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);

        Cart cart = new Cart();
        cart.setId(10);
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.of(cart));

        CartProduct cartProduct = new CartProduct();
        cartProduct.setCartId(10);
        cartProduct.setProductId(100);
        when(cartProductRepository.findCartProductsByCartId(10))
                .thenReturn(List.of(cartProduct));

        Product product = new Product();
        product.setId(100);
        product.setName("Test Product");
        when(productRepository.findAllById(List.of(100)))
                .thenReturn(List.of(product));

        CartProductDTO mappedCartProductDTO = new CartProductDTO();
        ProductDTO mappedProductDTO = new ProductDTO();
        mappedProductDTO.setId(100);
        mappedProductDTO.setName("Test Product");

        when(modelMapper.map(cartProduct, CartProductDTO.class)).thenReturn(mappedCartProductDTO);
        when(modelMapper.map(product, ProductDTO.class)).thenReturn(mappedProductDTO);

        // when
        CartSummaryResponseDTO response = cartService.getActiveCart();

        // then
        assertThat(response).isNotNull();
        assertThat(response.getCartId()).isEqualTo(10);
        assertThat(response.getListCartProduct()).isInstanceOf(List.class)
                .asList()
                .hasSize(1);
        assertThat(response.getListCartProduct().get(0).getProduct().getName())
                .isEqualTo("Test Product");

        verify(cartProductRepository, times(1)).findCartProductsByCartId(10);
        verify(productRepository, times(1)).findAllById(List.of(100));
    }

    @Test
    void getCartSummary_whenCartNotFound() {
        // given
        when(cartRepository.findById(99)).thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> cartService.getCartSummary(99))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getCartSummary_whenCartExists() {
        // given
        Cart cart = new Cart();
        cart.setId(20);
        when(cartRepository.findById(20)).thenReturn(Optional.of(cart));

        CartProduct cartProduct = new CartProduct();
        cartProduct.setCartId(20);
        cartProduct.setProductId(200);
        when(cartProductRepository.findCartProductsByCartId(20))
                .thenReturn(List.of(cartProduct));

        Product product = new Product();
        product.setId(200);
        product.setName("Another Product");
        when(productRepository.findAllById(List.of(200)))
                .thenReturn(List.of(product));

        CartProductDTO mappedCartProductDTO = new CartProductDTO();
        ProductDTO mappedProductDTO = new ProductDTO();
        mappedProductDTO.setId(200);
        mappedProductDTO.setName("Another Product");

        when(modelMapper.map(cartProduct, CartProductDTO.class)).thenReturn(mappedCartProductDTO);
        when(modelMapper.map(product, ProductDTO.class)).thenReturn(mappedProductDTO);

        // when
        CartSummaryResponseDTO response = cartService.getCartSummary(20);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getCartId()).isEqualTo(20);
        assertThat(response.getListCartProduct()).isInstanceOf(List.class)
                .asList()
                .hasSize(1);
        assertThat(response.getListCartProduct().get(0).getProduct().getName())
                .isEqualTo("Another Product");

        verify(cartProductRepository, times(1)).findCartProductsByCartId(20);
        verify(productRepository, times(1)).findAllById(List.of(200));
    }

    @Test
    void updateItem_whenProductExistInCart() {
        // given
        User user = new User();
        user.setId(1);
        user.setUserName("testUser");
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);

        Cart cart = new Cart();
        cart.setId(10);
        cart.setUserId(user.getId());
        cart.setIsActive(true);
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.of(cart));

        CartProduct cartProduct = new CartProduct();
        cartProduct.setId(2);
        cartProduct.setCartId(cart.getId());
        cartProduct.setProductId(1);
        cartProduct.setQuantity(2);
        when(cartProductRepository.findByCartIdAndProductId(cart.getId(), 100))
                .thenReturn(Optional.of(cartProduct));

        when(cartProductRepository.save(any(CartProduct.class))).thenReturn(cartProduct);

        // when
        CartSummaryResponseDTO response = cartService.updateItem(1, 5);

        // then
        assertThat(response).isNotNull();
        verify(cartProductRepository, times(1)).save(cartProduct);
        assertThat(cartProduct.getQuantity()).isEqualTo(5);
    }

    // CASE 2: Product không có trong cart => throw exception
    @Test
    void updateItem_whenProductNotInCart() {
        // given
        User user = new User();
        user.setId(1);
        user.setUserName("testUser");
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);

        Cart cart = new Cart();
        cart.setId(10);
        cart.setUserId(user.getId());
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.of(cart));

        when(cartProductRepository.findByCartIdAndProductId(cart.getId(), 100))
                .thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> cartService.updateItem(100, 5))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeItem_success() {
        // given
        Integer userId = 1;
        Integer productId = 100;

        User user = new User();
        user.setId(userId);
        user.setEmail("test@example.com");

        Cart cart = new Cart();
        cart.setId(10);
        cart.setUserId(userId);
        cart.setIsActive(true);

        CartProduct cartProduct = new CartProduct();
        cartProduct.setId(50);
        cartProduct.setCartId(cart.getId());
        cartProduct.setProductId(productId);

        // mock user
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);

        // mock cart
        when(cartRepository.findByUserIdAndIsActive(userId, true)).thenReturn(Optional.of(cart));

        // mock cartProduct
        when(cartProductRepository.findByCartIdAndProductId(cart.getId(), productId))
                .thenReturn(Optional.of(cartProduct));

        // mock delete
        doNothing().when(cartProductRepository).delete(cartProduct);

        // mock getActiveCart
        CartSummaryResponseDTO expectedResponse = new CartSummaryResponseDTO();
        expectedResponse.setCartId(cart.getId());
        expectedResponse.setListCartProduct(Collections.emptyList());
        when(cartService.getActiveCart()).thenReturn(expectedResponse); // nếu em mock bean thật thì cần @Spy

        // when
        CartSummaryResponseDTO result = cartService.removeItem(productId, userId);

        // then
        assertThat(result.getCartId()).isEqualTo(cart.getId());
        assertThat(result.getListCartProduct()).isNotNull();

        verify(cartProductRepository).delete(cartProduct);
    }

    // CASE 2: Xóa sản phẩm không tồn tại => throw exception
    @Test
    void removeItem_whenProductNotExist_thenThrowException() {
        // given
        User user = new User();
        user.setId(1);
        user.setUserName("testUser");
        when(userRepository.findByEmail(JwtFilter.CURRENT_USER)).thenReturn(user);

        Cart cart = new Cart();
        cart.setId(10);
        cart.setUserId(user.getId());
        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.of(cart));

        when(cartProductRepository.findByCartIdAndProductId(cart.getId(), 100))
                .thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> cartService.removeItem(100, 1))
                .isInstanceOf(ResourceNotFoundException.class);

    }

    @Test
    void clearCart_success() {
        User user = new User();
        user.setId(1);

        Cart cart = new Cart();
        cart.setId(1);
        cart.setUserId(cart.getUserId());
        cart.setIsActive(true);

        CartProduct cp1 = new CartProduct();
        cp1.setId(1);
        cp1.setCartId(cart.getId());
        cp1.setProductId(5);
        cp1.setQuantity(2);

        CartProduct cp2 = new CartProduct();
        cp2.setId(1);
        cp2.setCartId(cart.getId());
        cp2.setProductId(6);
        cp2.setQuantity(1);

        List<CartProduct> cartProducts = Arrays.asList(cp1, cp2);

        when(cartRepository.findByUserIdAndIsActive(user.getId(), true))
                .thenReturn(Optional.of(cart));
        when(cartProductRepository.findCartProductsByCartId(cart.getId()))
                .thenReturn(cartProducts);
        // Sau khi xóa giỏ thì getActiveCart() sẽ gọi lại, giả sử trả giỏ rỗng
        when(cartProductRepository.findCartProductsByCartId(cart.getId()))
                .thenReturn(List.of());

        // Act
        CartSummaryResponseDTO result = cartService.clearCart(cart.getId());

        // Assert
        verify(cartProductRepository, times(1)).deleteAll(cartProducts);
        assertThat(result).isNotNull();
        assertThat(result.getCartId()).isEqualTo(cart.getId());
        assertThat(result.getTotalQuantity()).isZero();
        assertThat(result.getListCartProduct()).isNotNull();
    }

    @Test
    void clearCart_cartNotFound_throwsException() {
        // Arrange
        Integer userId = 1;
        when(cartRepository.findByUserIdAndIsActive(userId, true))
                .thenReturn(Optional.empty());

        // Act + Assert
        org.junit.jupiter.api.Assertions.assertThrows(ResourceNotFoundException.class,
                () -> cartService.clearCart(userId));

        verify(cartProductRepository, never()).deleteAll(anyList());
    }




}