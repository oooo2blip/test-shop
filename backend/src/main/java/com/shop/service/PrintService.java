package com.shop.service;

import com.shop.entity.*;
import com.shop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class PrintService {
    
    private final OrderRepository orderRepository;
    private final ReceiptTemplateService receiptTemplateService;
    private final PrinterConfigService printerConfigService;
    
    public PrintService(OrderRepository orderRepository,
                       ReceiptTemplateService receiptTemplateService,
                       PrinterConfigService printerConfigService) {
        this.orderRepository = orderRepository;
        this.receiptTemplateService = receiptTemplateService;
        this.printerConfigService = printerConfigService;
    }
    
    public String generateReceiptContent(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        ReceiptTemplate template;
        try {
            template = receiptTemplateService.getDefaultTemplate();
        } catch (Exception e) {
            template = createDefaultTemplate();
        }
        
        return buildReceiptContent(order, template);
    }
    
    public String generateReceiptContent(Long orderId, Long templateId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        ReceiptTemplate template = receiptTemplateService.getTemplateById(templateId);
        
        return buildReceiptContent(order, template);
    }
    
    private String buildReceiptContent(Order order, ReceiptTemplate template) {
        StringBuilder receipt = new StringBuilder();
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        if (template.getShopName() != null && !template.getShopName().isEmpty()) {
            receipt.append(centerText(template.getShopName(), 32)).append("\n");
        }
        
        if (template.getShopAddress() != null && !template.getShopAddress().isEmpty()) {
            receipt.append(centerText(template.getShopAddress(), 32)).append("\n");
        }
        
        if (template.getShopPhone() != null && !template.getShopPhone().isEmpty()) {
            receipt.append(centerText("电话：" + template.getShopPhone(), 32)).append("\n");
        }
        
        receipt.append("--------------------------------\n");
        
        if (template.getShowOrderNo() != null && template.getShowOrderNo()) {
            receipt.append("订单号：").append(order.getOrderNo()).append("\n");
        }
        
        if (template.getShowDateTime() != null && template.getShowDateTime()) {
            receipt.append("时间：").append(order.getCreatedAt().format(dateFormatter)).append("\n");
        }
        
        if (template.getShowCashier() != null && template.getShowCashier() && order.getUser() != null) {
            receipt.append("收银员：").append(order.getUser().getRealName() != null ? 
                    order.getUser().getRealName() : order.getUser().getUsername()).append("\n");
        }
        
        if (template.getShowMember() != null && template.getShowMember() && order.getMember() != null) {
            receipt.append("会员：").append(order.getMember().getName()).append("\n");
        }
        
        receipt.append("--------------------------------\n");
        receipt.append("商品名称        数量  单价  金额\n");
        receipt.append("--------------------------------\n");
        
        for (OrderItem item : order.getItems()) {
            String name = item.getProduct().getName();
            if (name.length() > 12) {
                name = name.substring(0, 12);
            }
            
            String line = String.format("%-12s %4d %6s %6s",
                    name,
                    item.getQuantity(),
                    item.getUnitPrice().toString(),
                    item.getTotalPrice().toString());
            receipt.append(line).append("\n");
        }
        
        receipt.append("--------------------------------\n");
        
        receipt.append(String.format("%-16s %16s", "商品总计：", 
                order.getTotalAmount().toString())).append("\n");
        
        if (template.getShowDiscount() != null && template.getShowDiscount() && 
            order.getDiscountAmount() != null && 
            order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            receipt.append(String.format("%-16s %16s", "优惠金额：", 
                    "-" + order.getDiscountAmount().toString())).append("\n");
        }
        
        if (template.getShowPoints() != null && template.getShowPoints() && order.getMember() != null) {
            int earnedPoints = order.getActualPaid().intValue();
            if (earnedPoints > 0) {
                receipt.append(String.format("%-16s %16s", "获得积分：", 
                        "+" + earnedPoints)).append("\n");
            }
        }
        
        receipt.append("--------------------------------\n");
        receipt.append(String.format("%-16s %16s", "应付金额：", 
                order.getPayableAmount().toString())).append("\n");
        receipt.append(String.format("%-16s %16s", "实付金额：", 
                order.getActualPaid().toString())).append("\n");
        receipt.append(String.format("%-16s %16s", "支付方式：", 
                order.getPaymentMethod())).append("\n");
        
        receipt.append("--------------------------------\n");
        
        if (template.getFooter() != null && !template.getFooter().isEmpty()) {
            receipt.append(centerText(template.getFooter(), 32)).append("\n");
        }
        
        receipt.append(centerText("谢谢惠顾，欢迎下次光临！", 32)).append("\n");
        receipt.append("\n\n\n");
        
        return receipt.toString();
    }
    
    private String centerText(String text, int width) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        
        int textLength = text.length();
        if (textLength >= width) {
            return text.substring(0, width);
        }
        
        int leftPadding = (width - textLength) / 2;
        int rightPadding = width - textLength - leftPadding;
        
        return " ".repeat(leftPadding) + text + " ".repeat(rightPadding);
    }
    
    private ReceiptTemplate createDefaultTemplate() {
        ReceiptTemplate template = new ReceiptTemplate();
        template.setName("默认模板");
        template.setType("SALES");
        template.setShopName("商店管理系统");
        template.setShowDateTime(true);
        template.setShowOrderNo(true);
        template.setShowCashier(true);
        template.setShowMember(true);
        template.setShowDiscount(true);
        template.setShowPoints(true);
        template.setIsDefault(true);
        template.setEnabled(true);
        return template;
    }
    
    public List<String> getAvailablePrinters() {
        List<String> printers = new ArrayList<>();
        
        List<PrinterConfig> configs = printerConfigService.getAllConfigs();
        for (PrinterConfig config : configs) {
            printers.add(config.getName() + " (" + config.getType() + ")");
        }
        
        return printers;
    }
    
    public void testPrint(Long printerConfigId) {
        PrinterConfig config;
        if (printerConfigId != null) {
            config = printerConfigService.getConfigById(printerConfigId);
        } else {
            config = printerConfigService.getDefaultConfig();
        }
        
        String testContent = generateTestReceipt(config);
        
        sendToPrinter(config, testContent);
    }
    
    private String generateTestReceipt(PrinterConfig config) {
        StringBuilder receipt = new StringBuilder();
        
        receipt.append(centerText("测试打印", 32)).append("\n");
        receipt.append("--------------------------------\n");
        receipt.append("打印机名称：").append(config.getName()).append("\n");
        receipt.append("打印机类型：").append(config.getType()).append("\n");
        receipt.append("纸张宽度：").append(config.getPaperWidth()).append("mm\n");
        receipt.append("--------------------------------\n");
        
        receipt.append("商品名称        数量  单价  金额\n");
        receipt.append("--------------------------------\n");
        receipt.append("示例商品A        2  10.00  20.00\n");
        receipt.append("示例商品B        1  15.50  15.50\n");
        receipt.append("--------------------------------\n");
        receipt.append(String.format("%-16s %16s", "总计：", "35.50")).append("\n");
        receipt.append("--------------------------------\n");
        receipt.append(centerText("测试打印成功！", 32)).append("\n");
        receipt.append("\n\n\n");
        
        return receipt.toString();
    }
    
    private void sendToPrinter(PrinterConfig config, String content) {
        System.out.println("=== 打印内容 ===");
        System.out.println(content);
        System.out.println("=== 打印结束 ===");
        System.out.println("打印机配置：" + config.getName());
        System.out.println("打印机类型：" + config.getType());
        
        if ("NETWORK".equals(config.getType())) {
            System.out.println("网络打印机地址：" + config.getIpAddress() + ":" + config.getPort());
        } else if ("SERIAL".equals(config.getType())) {
            System.out.println("串口：" + config.getSerialPort() + "，波特率：" + config.getBaudRate());
        } else if ("USB".equals(config.getType())) {
            System.out.println("USB路径：" + config.getUsbPath());
        }
    }
}
