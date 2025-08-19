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
import org.example.demo2.service.CartService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartProductRepository cartProductRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public CartSummaryResponseDTO addItem(Integer productId) {
        User user = userRepository.findByEmail(JwtFilter.CURRENT_USER);
        Cart cart = cartRepository.findByUserIdAndIsActive(user.getId(), true)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(user.getId());
                    newCart.setUpdateBy(user.getUsername());
                    newCart.setCreateBy(user.getUsername());
                    newCart.setUpdateAt(LocalDate.now());
                    newCart.setCreateAt(LocalDate.now());
                    newCart.setIsActive(true);
                    return cartRepository.save(newCart);
                });

        CartProduct cartProduct = cartProductRepository.findByCartIdAndProductId(cart.getId(), productId).orElse(null);
        if (cartProduct == null) {
            CartProduct newProduct = new CartProduct();
            newProduct.setProductId(productId);
            newProduct.setCartId(cart.getId());
            newProduct.setQuantity(1);
            newProduct.setUpdateBy(user.getUsername());
            newProduct.setCreateBy(user.getUsername());
            newProduct.setUpdateAt(LocalDate.now());
            newProduct.setCreateAt(LocalDate.now());
            cartProductRepository.save(newProduct);
        } else {
            cartProduct.setQuantity(cartProduct.getQuantity() + 1);
            cartProduct.setUpdateBy(user.getUsername());
            cartProduct.setCreateBy(user.getUsername());
            cartProduct.setUpdateAt(LocalDate.now());
            cartProduct.setCreateAt(LocalDate.now());
            cartProductRepository.save(cartProduct);

        }
        return getActiveCart();
    }

    @Override
    public CartSummaryResponseDTO getActiveCart() {
        CartSummaryResponseDTO response = new CartSummaryResponseDTO();

        // Lấy user hiện tại
        User user = userRepository.findByEmail(JwtFilter.CURRENT_USER);
        Cart cart = cartRepository.findByUserIdAndIsActive(user.getId(), true)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + JwtFilter.CURRENT_USER));

        // Lấy danh sách cartProduct
        List<CartProduct> cartProductList = cartProductRepository.findCartProductsByCartId(cart.getId());
        List<CartProductDTO> cartProductDTOList = new ArrayList<>();

        // Lấy danh sách productId
        List<Integer> listProductId = cartProductList.stream()
                .map(CartProduct::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // Query tất cả product từ DB
        List<Product> listProduct = productRepository.findAllById(listProductId);

        // Map thủ công tránh lỗi ClassCastException
        cartProductList.forEach(cartProduct -> {
            CartProductDTO cartProductDTO = new CartProductDTO();
            cartProductDTO.setProductId(cartProduct.getProductId());
            cartProductDTO.setQuantity(cartProduct.getQuantity());
            cartProductDTO.setQuantity(cartProduct.getQuantity());

            listProduct.stream()
                    .filter(product -> product.getId().equals(cartProduct.getProductId()))
                    .findFirst()
                    .ifPresent(product -> {
                        ProductDTO productDTO = new ProductDTO();
                        productDTO.setId(product.getId());
                        productDTO.setName(product.getName());
                        productDTO.setPrice(product.getPrice());
                        // nếu ProductDTO có thêm field thì set tiếp ở đây
                        cartProductDTO.setProduct(productDTO);
                    });

            cartProductDTOList.add(cartProductDTO);
        });

        // Set dữ liệu cho response
        response.setCartId(cart.getId());
        response.setUserId(cart.getUserId());
        response.setListCartProduct(cartProductDTOList);

        // Tổng số lượng
        response.setTotalQuantity(cartProductList.stream()
                .mapToInt(CartProduct::getQuantity)
                .sum());

        // Tổng giá trị
        response.setTotalPrice(cartProductList.stream()
                .mapToInt(cp -> cp.getQuantity() * cp.getQuantity())
                .sum());

        return response;
    }


    @Override
    public CartSummaryResponseDTO getCartSummary(Integer cartId) {
        CartSummaryResponseDTO response = new CartSummaryResponseDTO();
        // Get  cart by cartId
        Cart cart = cartRepository.findById(cartId).orElse(null);
        if (cart == null) {
            throw new ResourceNotFoundException(JwtFilter.CURRENT_USER);
        }

        // Get list cart product by cartid
        List<CartProduct> cartProductList = cartProductRepository.findCartProductsByCartId(cart.getId());

        // Get list product id from cartProductList
        List<Integer> listProductId = cartProductList.stream()
                .map(CartProduct :: getProductId)
                .collect(Collectors.toList());

        // Query product list by product list id
        List<Product> listProduct = productRepository.findAllById(listProductId);

        //Tao map de tra cuu product theo if
        Map<Integer,Product> productMap = listProduct.stream().collect(Collectors.toMap(Product::getId, product -> product));


        // Ánh xạ cartProduct sang cartProductDTO và set productDTO tương ứng
        List<CartProductDTO> cartProductDTOList1 = cartProductList.stream()
                        .map(cartProduct -> {
                            CartProductDTO cartProductDTO = modelMapper.map(cartProduct, CartProductDTO.class);
                            Product matchedProduct = productMap.get(cartProduct.getProductId());
                            if (matchedProduct != null) {
                                ProductDTO productDTO = modelMapper.map(matchedProduct, ProductDTO.class);
                                cartProductDTO.setProduct(productDTO);
                            }
                            return cartProductDTO;
                        })

                .collect(Collectors.toList());

        // Get product list by productid
        response.setListCartProduct(cartProductDTOList1);
        response.setCartId(cart.getId());
        response.setTotalQuantity(cartProductList.size());
        return response;
    }


    @Override
    public CartSummaryResponseDTO updateItem(Integer userId, Integer productId) {
        Cart cart = cartRepository.findByUserIdAndIsActive(userId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user ID: " + userId));

        CartProduct cartProduct = cartProductRepository.findByCartIdAndProductId(cart.getId(), productId).orElse(null);

        if (cartProduct != null) {
            Integer currentQty = cartProduct.getQuantity();
            if (currentQty == null || currentQty < 0) {
                cartProduct.setQuantity(1);
            } else {
                cartProduct.setQuantity(currentQty + 1);
            }
        } else {
            cartProduct = new CartProduct();
            cartProduct.setCartId(cart.getId());
            cartProduct.setProductId(productId);
            cartProduct.setQuantity(1);
        }

        cartProductRepository.save(cartProduct);

        return getActiveCart();
    }



    @Override
    public CartSummaryResponseDTO removeItem(Integer userId, Integer productId) {
        Cart cart = cartRepository.findByUserIdAndIsActive(userId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user ID: " + userId));

        CartProduct cartProduct = cartProductRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in cart"));

        if (cartProduct.getQuantity() != null && cartProduct.getQuantity() > 1) {
            cartProduct.setQuantity(cartProduct.getQuantity() - 1);
            cartProductRepository.save(cartProduct);
        } else {
            cartProductRepository.delete(cartProduct);
        }

        return getActiveCart();
    }


    @Override
    public CartSummaryResponseDTO clearCart(Integer userId) {
        Cart cart = cartRepository.findByUserIdAndIsActive(userId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user ID: " + userId));

        List<CartProduct> cartProductList = cartProductRepository.findCartProductsByCartId(cart.getId());
        cartProductRepository.deleteAll(cartProductList);

        return getActiveCart();
    }
}
