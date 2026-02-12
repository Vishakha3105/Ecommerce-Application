package com.ecommerce.controller;

import com.ecommerce.dto.AddressDTO;
import com.ecommerce.entity.Address;
import com.ecommerce.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@CrossOrigin(origins = "*")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @GetMapping
    public ResponseEntity<List<AddressDTO>> getUserAddresses(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        List<AddressDTO> addresses = addressService.getUserAddresses(userId);
        return ResponseEntity.ok(addresses);
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressDTO> getAddress(@PathVariable Long addressId,
                                                 HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return addressService.getAddressById(addressId, userId)
                .map(address -> ResponseEntity.ok(address))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AddressDTO> createAddress(@RequestBody Address address,
                                                    HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            AddressDTO createdAddress = addressService.createAddress(userId, address);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdAddress);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressDTO> updateAddress(@PathVariable Long addressId,
                                                    @RequestBody Address addressDetails,
                                                    HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return addressService.updateAddress(addressId, userId, addressDetails)
                .map(address -> ResponseEntity.ok(address))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<String> deleteAddress(@PathVariable Long addressId,
                                                HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (addressService.deleteAddress(addressId, userId)) {
            return ResponseEntity.ok("Address deleted successfully");
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{addressId}/set-default")
    public ResponseEntity<AddressDTO> setDefaultAddress(@PathVariable Long addressId,
                                                        HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return addressService.setDefaultAddress(addressId, userId)
                .map(address -> ResponseEntity.ok(address))
                .orElse(ResponseEntity.notFound().build());
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("User not authenticated");
        }
        return userId;
    }
}
