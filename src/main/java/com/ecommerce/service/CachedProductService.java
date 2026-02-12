package com.ecommerce.service;

import com.ecommerce.entity.Product;
import com.ecommerce.dto.ProductDTO;
import java.util.Optional;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CachedProductService extends ProductService {

    @Override
    @Cacheable(value = "products", key = "#id")
    public Optional<ProductDTO> getProductById(Long id) {
        return super.getProductById(id);
    }

    @Override
    @Cacheable(value = "products", key = "'all-active'")
    public List<ProductDTO> getActiveProducts() {
        return super.getActiveProducts();
    }

    @Override
    @CachePut(value = "products", key = "#result.id")
    public ProductDTO createProduct(Product product) {
        return super.createProduct(product);
    }

    @Override
    @CacheEvict(value = "products", key = "#id")
    public boolean deleteProduct(Long id) {
        return super.deleteProduct(id);
    }
}