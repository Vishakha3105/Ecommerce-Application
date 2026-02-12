package com.ecommerce.service;

import com.ecommerce.dto.AddressDTO;
import com.ecommerce.entity.Address;
import com.ecommerce.entity.User;
import com.ecommerce.repository.AddressRepository;
import com.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    public List<AddressDTO> getUserAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<AddressDTO> getAddressById(Long addressId, Long userId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .map(this::convertToDTO);
    }

    public AddressDTO createAddress(Long userId, Address addressDetails) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        addressDetails.setUser(user);

        // If this is set as default, remove default from other addresses
        if (addressDetails.getIsDefault()) {
            addressRepository.findByUserIdAndIsDefaultTrue(userId)
                    .forEach(addr -> {
                        addr.setIsDefault(false);
                        addressRepository.save(addr);
                    });
        }

        // If this is the first address, make it default
        if (addressRepository.countByUserId(userId) == 0) {
            addressDetails.setIsDefault(true);
        }

        Address savedAddress = addressRepository.save(addressDetails);
        return convertToDTO(savedAddress);
    }

    public Optional<AddressDTO> updateAddress(Long addressId, Long userId, Address addressDetails) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .map(existingAddress -> {
                    existingAddress.setStreetAddress(addressDetails.getStreetAddress());
                    existingAddress.setApartmentNumber(addressDetails.getApartmentNumber());
                    existingAddress.setCity(addressDetails.getCity());
                    existingAddress.setState(addressDetails.getState());
                    existingAddress.setPostalCode(addressDetails.getPostalCode());
                    existingAddress.setCountry(addressDetails.getCountry());
                    existingAddress.setAddressType(addressDetails.getAddressType());

                    // Handle default address logic
                    if (addressDetails.getIsDefault() && !existingAddress.getIsDefault()) {
                        // Remove default from other addresses
                        addressRepository.findByUserIdAndIsDefaultTrue(userId)
                                .forEach(addr -> {
                                    addr.setIsDefault(false);
                                    addressRepository.save(addr);
                                });
                        existingAddress.setIsDefault(true);
                    }

                    Address updatedAddress = addressRepository.save(existingAddress);
                    return convertToDTO(updatedAddress);
                });
    }

    public boolean deleteAddress(Long addressId, Long userId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .map(address -> {
                    boolean wasDefault = address.getIsDefault();
                    addressRepository.delete(address);

                    // If deleted address was default, make another address default
                    if (wasDefault) {
                        addressRepository.findByUserIdOrderByCreatedAtAsc(userId)
                                .stream()
                                .findFirst()
                                .ifPresent(addr -> {
                                    addr.setIsDefault(true);
                                    addressRepository.save(addr);
                                });
                    }
                    return true;
                }).orElse(false);
    }

    public Optional<AddressDTO> setDefaultAddress(Long addressId, Long userId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .map(address -> {
                    // Remove default from other addresses
                    addressRepository.findByUserIdAndIsDefaultTrue(userId)
                            .forEach(addr -> {
                                addr.setIsDefault(false);
                                addressRepository.save(addr);
                            });

                    // Set this address as default
                    address.setIsDefault(true);
                    Address savedAddress = addressRepository.save(address);
                    return convertToDTO(savedAddress);
                });
    }

    private AddressDTO convertToDTO(Address address) {
        return new AddressDTO(
                address.getId(),
                address.getStreetAddress(),
                address.getApartmentNumber(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getAddressType() != null ? address.getAddressType().name() : null,
                address.getIsDefault(),
                address.getFullAddress()
        );
    }


}

