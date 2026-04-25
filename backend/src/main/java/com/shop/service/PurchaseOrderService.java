package com.shop.service;

import com.shop.dto.PurchaseOrderItemRequest;
import com.shop.dto.PurchaseOrderReceiveItemRequest;
import com.shop.dto.PurchaseOrderReceiveRequest;
import com.shop.dto.PurchaseOrderRequest;
import com.shop.entity.*;
import com.shop.repository.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class PurchaseOrderService {
    
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockAdjustmentRepository stockAdjustmentRepository;
    
    public PurchaseOrderService(PurchaseOrderRepository purchaseOrderRepository,
                               PurchaseOrderItemRepository purchaseOrderItemRepository,
                               SupplierRepository supplierRepository,
                               ProductRepository productRepository,
                               UserRepository userRepository,
                               StockAdjustmentRepository stockAdjustmentRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.stockAdjustmentRepository = stockAdjustmentRepository;
    }
    
    public List<PurchaseOrder> getAllPurchaseOrders(String keyword, PurchaseOrderStatus status, Long supplierId) {
        Specification<PurchaseOrder> spec = buildSpecification(keyword, status, supplierId);
        return purchaseOrderRepository.findAll(spec);
    }
    
    public org.springframework.data.domain.Page<PurchaseOrder> getAllPurchaseOrdersPageable(String keyword, PurchaseOrderStatus status, Long supplierId, org.springframework.data.domain.Pageable pageable) {
        Specification<PurchaseOrder> spec = buildSpecification(keyword, status, supplierId);
        return purchaseOrderRepository.findAll(spec, pageable);
    }
    
    private Specification<PurchaseOrder> buildSpecification(String keyword, PurchaseOrderStatus status, Long supplierId) {
        Specification<PurchaseOrder> spec = Specification.where(null);
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.like(root.get("orderNo"), "%" + keyword + "%")
            );
        }
        
        if (status != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }
        
        if (supplierId != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("supplier").get("id"), supplierId)
            );
        }
        
        return spec;
    }
    
    public PurchaseOrder getPurchaseOrderById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("采购单不存在"));
    }
    
    @Transactional
    public PurchaseOrder createPurchaseOrder(PurchaseOrderRequest request) {
        User currentUser = getCurrentUser();
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new RuntimeException("供应商不存在"));
        
        PurchaseOrder purchaseOrder = new PurchaseOrder();
        purchaseOrder.setOrderNo(generateOrderNo());
        purchaseOrder.setSupplier(supplier);
        purchaseOrder.setCreatedBy(currentUser);
        purchaseOrder.setStatus(PurchaseOrderStatus.DRAFT);
        purchaseOrder.setRemark(request.getRemark());
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        if (request.getItems() != null) {
            for (PurchaseOrderItemRequest itemReq : request.getItems()) {
                Product product = productRepository.findById(itemReq.getProductId())
                        .orElseThrow(() -> new RuntimeException("商品不存在"));
                
                PurchaseOrderItem item = new PurchaseOrderItem();
                item.setProduct(product);
                item.setQuantity(itemReq.getQuantity());
                item.setReceivedQuantity(0);
                item.setUnitPrice(itemReq.getUnitPrice());
                item.setTotalPrice(itemReq.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
                item.setRemark(itemReq.getRemark());
                
                purchaseOrder.addItem(item);
                totalAmount = totalAmount.add(item.getTotalPrice());
            }
        }
        
        purchaseOrder.setTotalAmount(totalAmount);
        
        return purchaseOrderRepository.save(purchaseOrder);
    }
    
    @Transactional
    public PurchaseOrder updatePurchaseOrder(Long id, PurchaseOrderRequest request) {
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);
        
        if (purchaseOrder.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new RuntimeException("只能编辑草稿状态的采购单");
        }
        
        if (request.getSupplierId() != null) {
            Supplier supplier = supplierRepository.findById(request.getSupplierId())
                    .orElseThrow(() -> new RuntimeException("供应商不存在"));
            purchaseOrder.setSupplier(supplier);
        }
        
        if (request.getRemark() != null) {
            purchaseOrder.setRemark(request.getRemark());
        }
        
        if (request.getItems() != null) {
            purchaseOrder.getItems().clear();
            BigDecimal totalAmount = BigDecimal.ZERO;
            
            for (PurchaseOrderItemRequest itemReq : request.getItems()) {
                Product product = productRepository.findById(itemReq.getProductId())
                        .orElseThrow(() -> new RuntimeException("商品不存在"));
                
                PurchaseOrderItem item = new PurchaseOrderItem();
                item.setProduct(product);
                item.setQuantity(itemReq.getQuantity());
                item.setReceivedQuantity(0);
                item.setUnitPrice(itemReq.getUnitPrice());
                item.setTotalPrice(itemReq.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
                item.setRemark(itemReq.getRemark());
                
                purchaseOrder.addItem(item);
                totalAmount = totalAmount.add(item.getTotalPrice());
            }
            
            purchaseOrder.setTotalAmount(totalAmount);
        }
        
        return purchaseOrderRepository.save(purchaseOrder);
    }
    
    @Transactional
    public PurchaseOrder submitForApproval(Long id) {
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);
        
        if (purchaseOrder.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new RuntimeException("只能提交草稿状态的采购单");
        }
        
        if (purchaseOrder.getItems().isEmpty()) {
            throw new RuntimeException("采购单没有商品明细");
        }
        
        purchaseOrder.setStatus(PurchaseOrderStatus.PENDING_APPROVAL);
        return purchaseOrderRepository.save(purchaseOrder);
    }
    
    @Transactional
    public PurchaseOrder approvePurchaseOrder(Long id, String remark) {
        User currentUser = getCurrentUser();
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);
        
        if (purchaseOrder.getStatus() != PurchaseOrderStatus.PENDING_APPROVAL) {
            throw new RuntimeException("只能审批待审批状态的采购单");
        }
        
        purchaseOrder.setStatus(PurchaseOrderStatus.APPROVED);
        purchaseOrder.setApprovedBy(currentUser);
        purchaseOrder.setApprovedAt(LocalDateTime.now());
        if (remark != null) {
            purchaseOrder.setRemark(purchaseOrder.getRemark() != null ? 
                    purchaseOrder.getRemark() + " | 审批备注：" + remark : "审批备注：" + remark);
        }
        
        return purchaseOrderRepository.save(purchaseOrder);
    }
    
    @Transactional
    public PurchaseOrder rejectPurchaseOrder(Long id, String remark) {
        User currentUser = getCurrentUser();
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);
        
        if (purchaseOrder.getStatus() != PurchaseOrderStatus.PENDING_APPROVAL) {
            throw new RuntimeException("只能拒绝待审批状态的采购单");
        }
        
        purchaseOrder.setStatus(PurchaseOrderStatus.REJECTED);
        purchaseOrder.setApprovedBy(currentUser);
        purchaseOrder.setApprovedAt(LocalDateTime.now());
        if (remark != null) {
            purchaseOrder.setRemark(purchaseOrder.getRemark() != null ? 
                    purchaseOrder.getRemark() + " | 拒绝原因：" + remark : "拒绝原因：" + remark);
        }
        
        return purchaseOrderRepository.save(purchaseOrder);
    }
    
    @Transactional
    public PurchaseOrder receivePurchaseOrder(Long id, PurchaseOrderReceiveRequest request) {
        User currentUser = getCurrentUser();
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);
        
        if (purchaseOrder.getStatus() != PurchaseOrderStatus.APPROVED && 
            purchaseOrder.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new RuntimeException("只能对已审批或部分入库的采购单进行入库操作");
        }
        
        boolean allItemsFullyReceived = true;
        
        for (PurchaseOrderReceiveItemRequest receiveItem : request.getItems()) {
            PurchaseOrderItem item = purchaseOrder.getItems().stream()
                    .filter(i -> i.getId().equals(receiveItem.getItemId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("采购单项不存在"));
            
            int newReceivedQuantity = item.getReceivedQuantity() + receiveItem.getQuantity();
            if (newReceivedQuantity > item.getQuantity()) {
                throw new RuntimeException("入库数量不能超过采购数量：" + item.getProduct().getName());
            }
            
            item.setReceivedQuantity(newReceivedQuantity);
            
            Product product = item.getProduct();
            product.setStock(product.getStock() + receiveItem.getQuantity());
            productRepository.save(product);
            
            StockAdjustment stockAdjustment = new StockAdjustment();
            stockAdjustment.setProduct(product);
            stockAdjustment.setUser(currentUser);
            stockAdjustment.setType(StockAdjustmentType.PURCHASE_IN);
            stockAdjustment.setQuantity(receiveItem.getQuantity());
            stockAdjustment.setBeforeQuantity(product.getStock() - receiveItem.getQuantity());
            stockAdjustment.setAfterQuantity(product.getStock());
            stockAdjustment.setRemark("采购入库：采购单 " + purchaseOrder.getOrderNo());
            stockAdjustmentRepository.save(stockAdjustment);
            
            if (newReceivedQuantity < item.getQuantity()) {
                allItemsFullyReceived = false;
            }
        }
        
        purchaseOrder.setStatus(allItemsFullyReceived ? 
                PurchaseOrderStatus.FULLY_RECEIVED : PurchaseOrderStatus.PARTIALLY_RECEIVED);
        
        return purchaseOrderRepository.save(purchaseOrder);
    }
    
    @Transactional
    public PurchaseOrder cancelPurchaseOrder(Long id) {
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);
        
        if (purchaseOrder.getStatus() == PurchaseOrderStatus.FULLY_RECEIVED || 
            purchaseOrder.getStatus() == PurchaseOrderStatus.CANCELLED) {
            throw new RuntimeException("当前状态的采购单无法取消");
        }
        
        purchaseOrder.setStatus(PurchaseOrderStatus.CANCELLED);
        return purchaseOrderRepository.save(purchaseOrder);
    }
    
    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String uuid = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "PO" + timestamp + uuid;
    }
    
    private User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            String username = ((UserDetails) principal).getUsername();
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
        }
        throw new RuntimeException("无法获取当前用户");
    }
}
