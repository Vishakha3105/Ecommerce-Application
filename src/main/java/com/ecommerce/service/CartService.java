package com.ecommerce.service;

import com.ecommerce.dto.CartDTO;
import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.dto.AddToCartRequest;
import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    public CartDTO getOrCreateCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart(user);
                    return cartRepository.save(newCart);
                });

        return convertToDTO(cart);
    }

    public CartDTO getOrCreateGuestCart(String sessionId) {
        Optional<Cart> existingCart = cartRepository.findBySessionId(sessionId);

        Cart cart = existingCart.orElseGet(() -> {
            Cart newCart = new Cart(sessionId);
            return cartRepository.save(newCart);
        });

        return convertToDTO(cart);
    }

    public CartDTO addToCart(AddToCartRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getIsActive()) {
            throw new RuntimeException("Product is not available");
        }

        if (product.getStockQuantity() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getStockQuantity());
        }

        Cart cart = getCartForRequest(request);

        // Check if item already exists in cart
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(request.getProductId()))
                .findFirst();

        if (existingItem.isPresent()) {
            // Update existing item
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + request.getQuantity();

            if (product.getStockQuantity() < newQuantity) {
                throw new RuntimeException("Insufficient stock. Available: " + product.getStockQuantity());
            }

            item.setQuantity(newQuantity);
        } else {
            // Add new item
            CartItem newItem = new CartItem(cart, product, request.getQuantity());
            cart.addItem(newItem);
        }

        Cart savedCart = cartRepository.save(cart);
        return convertToDTO(savedCart);
    }

    public CartDTO updateCartItem(Long userId, String sessionId, Long productId, Integer quantity) {
        Cart cart = getCart(userId, sessionId);

        CartItem item = cart.getItems().stream()
                .filter(cartItem -> cartItem.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        if (quantity <= 0) {
            cart.removeItem(item);
        } else {
            // Check stock availability
            if (item.getProduct().getStockQuantity() < quantity) {
                throw new RuntimeException("Insufficient stock. Available: " + item.getProduct().getStockQuantity());
            }
            item.setQuantity(quantity);
        }

        Cart savedCart = cartRepository.save(cart);
        return convertToDTO(savedCart);
    }

    public CartDTO removeFromCart(Long userId, String sessionId, Long productId) {
        Cart cart = getCart(userId, sessionId);

        CartItem itemToRemove = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        cart.removeItem(itemToRemove);
        Cart savedCart = cartRepository.save(cart);
        return convertToDTO(savedCart);
    }

    public void clearCart(Long userId, String sessionId) {
        Cart cart = getCart(userId, sessionId);
        cart.clearItems();
        cartRepository.save(cart);
    }

    public CartDTO mergeGuestCartToUser(String sessionId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Cart> guestCart = cartRepository.findBySessionId(sessionId);
        if (guestCart.isEmpty()) {
            return getOrCreateCart(userId);
        }

        Cart userCart = cartRepository.findByUser(user)
                .orElseGet(() -> cartRepository.save(new Cart(user)));

        // Merge items from guest cart to user cart
        for (CartItem guestItem : guestCart.get().getItems()) {
            Optional<CartItem> existingItem = userCart.getItems().stream()
                    .filter(item -> item.getProduct().getId().equals(guestItem.getProduct().getId()))
                    .findFirst();

            if (existingItem.isPresent()) {
                existingItem.get().setQuantity(existingItem.get().getQuantity() + guestItem.getQuantity());
            } else {
                CartItem newItem = new CartItem(userCart, guestItem.getProduct(), guestItem.getQuantity());
                userCart.addItem(newItem);
            }
        }

        // Delete guest cart
        cartRepository.delete(guestCart.get());

        Cart savedCart = cartRepository.save(userCart);
        return convertToDTO(savedCart);
    }

    private Cart getCartForRequest(AddToCartRequest request) {
        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return cartRepository.findByUser(user)
                    .orElseGet(() -> cartRepository.save(new Cart(user)));
        } else if (request.getSessionId() != null) {
            return cartRepository.findBySessionId(request.getSessionId())
                    .orElseGet(() -> cartRepository.save(new Cart(request.getSessionId())));
        }
        throw new RuntimeException("Either userId or sessionId must be provided");
    }

    private Cart getCart(Long userId, String sessionId) {
        if (userId != null) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return cartRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Cart not found"));
        } else if (sessionId != null) {
            return cartRepository.findBySessionId(sessionId)
                    .orElseThrow(() -> new RuntimeException("Cart not found"));
        }
        throw new RuntimeException("Either userId or sessionId must be provided");
    }

    private CartDTO convertToDTO(Cart cart) {
        List<CartItemDTO> items = cart.getItems().stream()
                .map(this::convertItemToDTO)
                .collect(Collectors.toList());

        return new CartDTO(
                cart.getId(),
                cart.getUser() != null ? cart.getUser().getId() : null,
                cart.getSessionId(),
                items,
                cart.getTotalAmount(),
                cart.getTotalItems()
        );
    }

    private CartItemDTO convertItemToDTO(CartItem item) {
        return new CartItemDTO(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getPrice(),
                item.getQuantity(),
                item.getTotalPrice(),
                item.getProduct().getImageUrls() != null && !item.getProduct().getImageUrls().isEmpty()
                        ? item.getProduct().getImageUrls().get(0) : null,
                item.getProduct().getStockQuantity()
        );
    }
}
