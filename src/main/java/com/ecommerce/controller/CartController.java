package com.ecommerce.controller;

import com.ecommerce.dto.CartDTO;
import com.ecommerce.dto.AddToCartRequest;
import com.ecommerce.dto.UpdateCartRequest;
import com.ecommerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<CartDTO> getUserCart(@PathVariable Long userId) {
        CartDTO cart = cartService.getOrCreateCart(userId);
        return ResponseEntity.ok(cart);
    }

    @GetMapping("/guest/{sessionId}")
    public ResponseEntity<CartDTO> getGuestCart(@PathVariable String sessionId) {
        CartDTO cart = cartService.getOrCreateGuestCart(sessionId);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/add")
    public ResponseEntity<CartDTO> addToCart(@RequestBody AddToCartRequest request) {
        try {
            CartDTO cart = cartService.addToCart(request);
            return ResponseEntity.ok(cart);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/update")
    public ResponseEntity<CartDTO> updateCartItem(@RequestBody UpdateCartRequest request) {
        try {
            CartDTO cart = cartService.updateCartItem(
                    request.getUserId(),
                    request.getSessionId(),
                    request.getProductId(),
                    request.getQuantity()
            );
            return ResponseEntity.ok(cart);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/remove")
    public ResponseEntity<CartDTO> removeFromCart(@RequestBody UpdateCartRequest request) {
        try {
            CartDTO cart = cartService.removeFromCart(
                    request.getUserId(),
                    request.getSessionId(),
                    request.getProductId()
            );
            return ResponseEntity.ok(cart);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/clear/user/{userId}")
    public ResponseEntity<Void> clearUserCart(@PathVariable Long userId) {
        cartService.clearCart(userId, null);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/clear/guest/{sessionId}")
    public ResponseEntity<Void> clearGuestCart(@PathVariable String sessionId) {
        cartService.clearCart(null, sessionId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/merge")
    public ResponseEntity<CartDTO> mergeGuestCart(
            @RequestParam String sessionId,
            @RequestParam Long userId) {
        CartDTO cart = cartService.mergeGuestCartToUser(sessionId, userId);
        return ResponseEntity.ok(cart);
    }
}
