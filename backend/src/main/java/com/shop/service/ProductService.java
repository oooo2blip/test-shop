package com.shop.service;

import com.shop.entity.Product;
import com.shop.entity.ProductStatus;
import com.shop.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.util.List;

@Service
public class ProductService {
    
    private final ProductRepository productRepository;
    
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    public List<Product> getAllProducts(String keyword, Long categoryId, ProductStatus status) {
        Specification<Product> spec = Specification.where(null);
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(root.get("name"), "%" + keyword + "%"),
                            cb.like(root.get("description"), "%" + keyword + "%"),
                            cb.like(root.get("barcode"), "%" + keyword + "%")
                    )
            );
        }
        
        if (categoryId != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("category").get("id"), categoryId)
            );
        }
        
        if (status != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }
        
        return productRepository.findAll(spec);
    }
    
    public Page<Product> getAllProductsPageable(String keyword, Long categoryId, ProductStatus status, Pageable pageable) {
        Specification<Product> spec = Specification.where(null);
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(root.get("name"), "%" + keyword + "%"),
                            cb.like(root.get("description"), "%" + keyword + "%"),
                            cb.like(root.get("barcode"), "%" + keyword + "%")
                    )
            );
        }
        
        if (categoryId != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("category").get("id"), categoryId)
            );
        }
        
        if (status != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }
        
        return productRepository.findAll(spec, pageable);
    }
    
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
    }
    
    @Transactional
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }
    
    @Transactional
    public Product updateProduct(Long id, Product productDetails) {
        Product product = getProductById(id);
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setPurchasePrice(productDetails.getPurchasePrice());
        product.setStock(productDetails.getStock());
        product.setMinStock(productDetails.getMinStock());
        product.setImage(productDetails.getImage());
        product.setBarcode(productDetails.getBarcode());
        product.setCategory(productDetails.getCategory());
        product.setStatus(productDetails.getStatus());
        return productRepository.save(product);
    }
    
    @Transactional
    public Product deactivateProduct(Long id) {
        Product product = getProductById(id);
        product.setStatus(ProductStatus.INACTIVE);
        return productRepository.save(product);
    }
    
    @Transactional
    public Product activateProduct(Long id) {
        Product product = getProductById(id);
        product.setStatus(ProductStatus.ACTIVE);
        return productRepository.save(product);
    }
    
    public List<Product> getLowStockProducts() {
        return productRepository.findByStatusAndStockLessThan(ProductStatus.ACTIVE, 10);
    }
}
