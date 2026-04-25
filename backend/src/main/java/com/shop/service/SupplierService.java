package com.shop.service;

import com.shop.dto.SupplierRequest;
import com.shop.entity.Supplier;
import com.shop.repository.SupplierRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.util.List;

@Service
public class SupplierService {
    
    private final SupplierRepository supplierRepository;
    
    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }
    
    public List<Supplier> getAllSuppliers(String keyword, Boolean active) {
        Specification<Supplier> spec = buildSpecification(keyword, active);
        return supplierRepository.findAll(spec);
    }
    
    public org.springframework.data.domain.Page<Supplier> getAllSuppliersPageable(String keyword, Boolean active, org.springframework.data.domain.Pageable pageable) {
        Specification<Supplier> spec = buildSpecification(keyword, active);
        return supplierRepository.findAll(spec, pageable);
    }
    
    private Specification<Supplier> buildSpecification(String keyword, Boolean active) {
        Specification<Supplier> spec = Specification.where(null);
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(root.get("name"), "%" + keyword + "%"),
                            cb.like(root.get("contactPerson"), "%" + keyword + "%"),
                            cb.like(root.get("phone"), "%" + keyword + "%")
                    )
            );
        }
        
        if (active != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("active"), active)
            );
        }
        
        return spec;
    }
    
    public Supplier getSupplierById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("供应商不存在"));
    }
    
    @Transactional
    public Supplier createSupplier(SupplierRequest request) {
        Supplier supplier = new Supplier();
        supplier.setName(request.getName());
        supplier.setContactPerson(request.getContactPerson());
        supplier.setPhone(request.getPhone());
        supplier.setEmail(request.getEmail());
        supplier.setAddress(request.getAddress());
        supplier.setRemark(request.getRemark());
        supplier.setActive(request.getActive() != null ? request.getActive() : true);
        return supplierRepository.save(supplier);
    }
    
    @Transactional
    public Supplier updateSupplier(Long id, SupplierRequest request) {
        Supplier supplier = getSupplierById(id);
        supplier.setName(request.getName());
        supplier.setContactPerson(request.getContactPerson());
        supplier.setPhone(request.getPhone());
        supplier.setEmail(request.getEmail());
        supplier.setAddress(request.getAddress());
        supplier.setRemark(request.getRemark());
        if (request.getActive() != null) {
            supplier.setActive(request.getActive());
        }
        return supplierRepository.save(supplier);
    }
    
    @Transactional
    public Supplier deactivateSupplier(Long id) {
        Supplier supplier = getSupplierById(id);
        supplier.setActive(false);
        return supplierRepository.save(supplier);
    }
    
    @Transactional
    public Supplier activateSupplier(Long id) {
        Supplier supplier = getSupplierById(id);
        supplier.setActive(true);
        return supplierRepository.save(supplier);
    }
}
