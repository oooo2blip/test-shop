package com.shop.service;

import com.shop.dto.PrinterConfigRequest;
import com.shop.entity.PrinterConfig;
import com.shop.repository.PrinterConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PrinterConfigService {
    
    private final PrinterConfigRepository printerConfigRepository;
    
    public PrinterConfigService(PrinterConfigRepository printerConfigRepository) {
        this.printerConfigRepository = printerConfigRepository;
    }
    
    public List<PrinterConfig> getAllConfigs() {
        return printerConfigRepository.findByEnabledTrue();
    }
    
    public PrinterConfig getConfigById(Long id) {
        return printerConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("打印机配置不存在"));
    }
    
    public PrinterConfig getDefaultConfig() {
        return printerConfigRepository.findByIsDefaultTrue()
                .orElseThrow(() -> new RuntimeException("默认打印机配置不存在"));
    }
    
    @Transactional
    public PrinterConfig createConfig(PrinterConfigRequest request) {
        PrinterConfig config = new PrinterConfig();
        config.setName(request.getName());
        config.setType(request.getType() != null ? request.getType() : "NETWORK");
        config.setIpAddress(request.getIpAddress());
        config.setPort(request.getPort());
        config.setSerialPort(request.getSerialPort());
        config.setBaudRate(request.getBaudRate());
        config.setUsbPath(request.getUsbPath());
        config.setPaperWidth(request.getPaperWidth());
        config.setLinesPerPage(request.getLinesPerPage());
        config.setAutoCut(request.getAutoCut());
        config.setOpenCashDrawer(request.getOpenCashDrawer());
        config.setBeepAfterPrint(request.getBeepAfterPrint());
        config.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        
        if (request.getIsDefault() != null && request.getIsDefault()) {
            setDefaultConfig(config);
        } else {
            config.setIsDefault(false);
        }
        
        return printerConfigRepository.save(config);
    }
    
    @Transactional
    public PrinterConfig updateConfig(Long id, PrinterConfigRequest request) {
        PrinterConfig config = getConfigById(id);
        
        if (request.getName() != null) {
            config.setName(request.getName());
        }
        if (request.getType() != null) {
            config.setType(request.getType());
        }
        if (request.getIpAddress() != null) {
            config.setIpAddress(request.getIpAddress());
        }
        if (request.getPort() != null) {
            config.setPort(request.getPort());
        }
        if (request.getSerialPort() != null) {
            config.setSerialPort(request.getSerialPort());
        }
        if (request.getBaudRate() != null) {
            config.setBaudRate(request.getBaudRate());
        }
        if (request.getUsbPath() != null) {
            config.setUsbPath(request.getUsbPath());
        }
        if (request.getPaperWidth() != null) {
            config.setPaperWidth(request.getPaperWidth());
        }
        if (request.getLinesPerPage() != null) {
            config.setLinesPerPage(request.getLinesPerPage());
        }
        if (request.getAutoCut() != null) {
            config.setAutoCut(request.getAutoCut());
        }
        if (request.getOpenCashDrawer() != null) {
            config.setOpenCashDrawer(request.getOpenCashDrawer());
        }
        if (request.getBeepAfterPrint() != null) {
            config.setBeepAfterPrint(request.getBeepAfterPrint());
        }
        if (request.getEnabled() != null) {
            config.setEnabled(request.getEnabled());
        }
        
        if (request.getIsDefault() != null) {
            if (request.getIsDefault()) {
                setDefaultConfig(config);
            } else {
                config.setIsDefault(false);
            }
        }
        
        return printerConfigRepository.save(config);
    }
    
    @Transactional
    public void setDefaultConfig(PrinterConfig config) {
        List<PrinterConfig> configs = printerConfigRepository.findAll();
        for (PrinterConfig c : configs) {
            c.setIsDefault(false);
        }
        printerConfigRepository.saveAll(configs);
        config.setIsDefault(true);
    }
    
    @Transactional
    public void deleteConfig(Long id) {
        PrinterConfig config = getConfigById(id);
        printerConfigRepository.delete(config);
    }
}
