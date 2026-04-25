package com.shop.repository;

import com.shop.entity.Product;
import com.shop.entity.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    List<Product> findByStatus(ProductStatus status);
    List<Product> findByStatusAndStockLessThan(ProductStatus status, Integer stock);
    java.util.Optional<Product> findByBarcode(String barcode);
}
