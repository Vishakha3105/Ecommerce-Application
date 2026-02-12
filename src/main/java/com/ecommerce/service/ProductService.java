package com.ecommerce.service;

import com.ecommerce.dto.ProductDTO;
import com.ecommerce.dto.ProductSearchRequest;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    // Basic CRUD operations
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    public Page<ProductDTO> getActiveProducts(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        return productRepository.findAll(pageable)
                .map(this::convertToDTO);
    }
    public Page<ProductDTO> searchProducts(ProductSearchRequest request) {
        Sort sort = createSort(request.getSortBy(), request.getSortDirection());
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        // Get category and children IDs if category filter is applied
        List<Long> categoryIds = null;
        if (request.getCategoryId() != null) {
            categoryIds = categoryRepository.findCategoryAndChildrenIds(request.getCategoryId());
        }

        Page<Product> products;
        if (categoryIds != null && !categoryIds.isEmpty()) {
            products = productRepository.findByCategoryIds(categoryIds, pageable);
        } else {
            products = productRepository.findProductsWithFilters(
                    request.getKeyword(),
                    request.getCategoryId(),
                    request.getMinPrice(),
                    request.getMaxPrice(),
                    request.isInStockOnly(),
                    pageable
            );
        }

        return products.map(this::convertToDTO);
    }

    public Optional<ProductDTO> getProductById(Long id) {
        return productRepository.findById(id)
                .map(this::convertToDTO);
    }

    public ProductDTO createProduct(Product product) {
        Product savedProduct = productRepository.save(product);
        return convertToDTO(savedProduct);
    }

    public Optional<ProductDTO> updateProduct(Long id, Product productDetails) {
        return productRepository.findById(id)
                .map(product -> {
                    updateProductFields(product, productDetails);
                    return convertToDTO(productRepository.save(product));
                });
    }

    public boolean deleteProduct(Long id) {
        return productRepository.findById(id)
                .map(product -> {
                    productRepository.delete(product);
                    return true;
                }).orElse(false);
    }

    // Inventory management
    public List<ProductDTO> getLowStockProducts() {
        return productRepository.findLowStockProducts()
                .stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<ProductDTO> getOutOfStockProducts() {
        return productRepository.findOutOfStockProducts()
                .stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    // Featured and discounted products
    public Page<ProductDTO> getFeaturedProducts(Pageable pageable) {
        return productRepository.findByIsFeaturedTrue(pageable)  // You need this method in repository
                .map(this::convertToDTO);
    }

    public Page<ProductDTO> getDiscountedProducts(Pageable pageable) {
        return productRepository.findDiscountedProducts(pageable)
                .map(this::convertToDTO);
    }
    // Add this method to your ProductService
    public List<ProductDTO> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }
    // Add this method to your ProductService
    public List<ProductDTO> getActiveProducts() {
        return productRepository.findByIsActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    // Private helper methods
    private Sort createSort(String sortBy, String sortDirection) {
        if (sortBy == null) sortBy = "createdAt";
        Sort sort = Sort.by(sortBy);
        return "desc".equalsIgnoreCase(sortDirection) ? sort.descending() : sort.ascending();
    }

    private void updateProductFields(Product product, Product details) {
        product.setName(details.getName());
        product.setDescription(details.getDescription());
        product.setShortDescription(details.getShortDescription());
        product.setPrice(details.getPrice());
        product.setComparePrice(details.getComparePrice());
        product.setDiscountPrice(details.getDiscountPrice());
        product.setStockQuantity(details.getStockQuantity());
        product.setLowStockThreshold(details.getLowStockThreshold());
        product.setIsActive(details.getIsActive());
        product.setIsFeatured(details.getIsFeatured());
        if (details.getCategory() != null) {
            product.setCategory(details.getCategory());
        }
        product.setUpdatedAt(java.time.LocalDateTime.now());
    }

    private ProductDTO convertToDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getEffectivePrice(),
                product.getStockQuantity(),
                product.getImageUrls() != null && !product.getImageUrls().isEmpty() ?
                        product.getImageUrls().get(0) : null,
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getIsActive()
        );
    }
}


