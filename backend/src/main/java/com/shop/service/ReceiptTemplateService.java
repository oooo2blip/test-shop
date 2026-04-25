package com.shop.service;

import com.shop.dto.ReceiptTemplateRequest;
import com.shop.entity.ReceiptTemplate;
import com.shop.repository.ReceiptTemplateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ReceiptTemplateService {
    
    private final ReceiptTemplateRepository receiptTemplateRepository;
    
    public ReceiptTemplateService(ReceiptTemplateRepository receiptTemplateRepository) {
        this.receiptTemplateRepository = receiptTemplateRepository;
    }
    
    public List<ReceiptTemplate> getAllTemplates() {
        return receiptTemplateRepository.findByEnabledTrue();
    }
    
    public ReceiptTemplate getTemplateById(Long id) {
        return receiptTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("小票模板不存在"));
    }
    
    public ReceiptTemplate getDefaultTemplate() {
        return receiptTemplateRepository.findByIsDefaultTrue()
                .orElseThrow(() -> new RuntimeException("默认小票模板不存在"));
    }
    
    @Transactional
    public ReceiptTemplate createTemplate(ReceiptTemplateRequest request) {
        ReceiptTemplate template = new ReceiptTemplate();
        template.setName(request.getName());
        template.setType(request.getType() != null ? request.getType() : "SALES");
        template.setContent(request.getContent());
        template.setHeader(request.getHeader());
        template.setFooter(request.getFooter());
        template.setShopName(request.getShopName());
        template.setShopAddress(request.getShopAddress());
        template.setShopPhone(request.getShopPhone());
        template.setLogo(request.getLogo());
        template.setShowLogo(request.getShowLogo());
        template.setShowDateTime(request.getShowDateTime());
        template.setShowOrderNo(request.getShowOrderNo());
        template.setShowCashier(request.getShowCashier());
        template.setShowMember(request.getShowMember());
        template.setShowDiscount(request.getShowDiscount());
        template.setShowPoints(request.getShowPoints());
        template.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        
        if (request.getIsDefault() != null && request.getIsDefault()) {
            setDefaultTemplate(template);
        } else {
            template.setIsDefault(false);
        }
        
        return receiptTemplateRepository.save(template);
    }
    
    @Transactional
    public ReceiptTemplate updateTemplate(Long id, ReceiptTemplateRequest request) {
        ReceiptTemplate template = getTemplateById(id);
        
        if (request.getName() != null) {
            template.setName(request.getName());
        }
        if (request.getType() != null) {
            template.setType(request.getType());
        }
        if (request.getContent() != null) {
            template.setContent(request.getContent());
        }
        if (request.getHeader() != null) {
            template.setHeader(request.getHeader());
        }
        if (request.getFooter() != null) {
            template.setFooter(request.getFooter());
        }
        if (request.getShopName() != null) {
            template.setShopName(request.getShopName());
        }
        if (request.getShopAddress() != null) {
            template.setShopAddress(request.getShopAddress());
        }
        if (request.getShopPhone() != null) {
            template.setShopPhone(request.getShopPhone());
        }
        if (request.getLogo() != null) {
            template.setLogo(request.getLogo());
        }
        if (request.getShowLogo() != null) {
            template.setShowLogo(request.getShowLogo());
        }
        if (request.getShowDateTime() != null) {
            template.setShowDateTime(request.getShowDateTime());
        }
        if (request.getShowOrderNo() != null) {
            template.setShowOrderNo(request.getShowOrderNo());
        }
        if (request.getShowCashier() != null) {
            template.setShowCashier(request.getShowCashier());
        }
        if (request.getShowMember() != null) {
            template.setShowMember(request.getShowMember());
        }
        if (request.getShowDiscount() != null) {
            template.setShowDiscount(request.getShowDiscount());
        }
        if (request.getShowPoints() != null) {
            template.setShowPoints(request.getShowPoints());
        }
        if (request.getEnabled() != null) {
            template.setEnabled(request.getEnabled());
        }
        
        if (request.getIsDefault() != null) {
            if (request.getIsDefault()) {
                setDefaultTemplate(template);
            } else {
                template.setIsDefault(false);
            }
        }
        
        return receiptTemplateRepository.save(template);
    }
    
    @Transactional
    public void setDefaultTemplate(ReceiptTemplate template) {
        List<ReceiptTemplate> templates = receiptTemplateRepository.findAll();
        for (ReceiptTemplate t : templates) {
            t.setIsDefault(false);
        }
        receiptTemplateRepository.saveAll(templates);
        template.setIsDefault(true);
    }
    
    @Transactional
    public void deleteTemplate(Long id) {
        ReceiptTemplate template = getTemplateById(id);
        receiptTemplateRepository.delete(template);
    }
}
