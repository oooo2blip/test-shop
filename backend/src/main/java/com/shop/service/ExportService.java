package com.shop.service;

import com.shop.entity.*;
import com.shop.repository.*;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportService {
    
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final MemberRepository memberRepository;
    private final CategoryRepository categoryRepository;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public ExportService(ProductRepository productRepository,
                        OrderRepository orderRepository,
                        MemberRepository memberRepository,
                        CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.memberRepository = memberRepository;
        this.categoryRepository = categoryRepository;
    }
    
    public byte[] exportProductsToExcel() throws IOException {
        List<Product> products = productRepository.findAll();
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("商品列表");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "商品名称", "条码", "分类", "售价", "进价", "库存", "最小库存", "状态", "创建时间"};
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            CellStyle dataStyle = createDataStyle(workbook);
            int rowNum = 1;
            for (Product product : products) {
                Row row = sheet.createRow(rowNum++);
                
                createCell(row, 0, product.getId(), dataStyle);
                createCell(row, 1, product.getName(), dataStyle);
                createCell(row, 2, product.getBarcode(), dataStyle);
                createCell(row, 3, product.getCategory() != null ? product.getCategory().getName() : "", dataStyle);
                createCell(row, 4, product.getPrice() != null ? product.getPrice().toString() : "", dataStyle);
                createCell(row, 5, product.getPurchasePrice() != null ? product.getPurchasePrice().toString() : "", dataStyle);
                createCell(row, 6, product.getStock() != null ? product.getStock().toString() : "0", dataStyle);
                createCell(row, 7, product.getMinStock() != null ? product.getMinStock().toString() : "0", dataStyle);
                createCell(row, 8, product.getStatus() != null ? product.getStatus().getDescription() : "", dataStyle);
                createCell(row, 9, product.getCreatedAt() != null ? product.getCreatedAt().format(DATE_FORMATTER) : "", dataStyle);
            }
            
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    public byte[] exportOrdersToExcel() throws IOException {
        List<Order> orders = orderRepository.findAll();
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("订单列表");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "订单号", "会员", "收银员", "商品金额", "优惠金额", "应付金额", "实付金额", "支付方式", "状态", "创建时间"};
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            CellStyle dataStyle = createDataStyle(workbook);
            int rowNum = 1;
            for (Order order : orders) {
                Row row = sheet.createRow(rowNum++);
                
                createCell(row, 0, order.getId(), dataStyle);
                createCell(row, 1, order.getOrderNo(), dataStyle);
                createCell(row, 2, order.getMember() != null ? order.getMember().getName() : "", dataStyle);
                createCell(row, 3, order.getUser() != null ? order.getUser().getRealName() : "", dataStyle);
                createCell(row, 4, order.getTotalAmount() != null ? order.getTotalAmount().toString() : "", dataStyle);
                createCell(row, 5, order.getDiscountAmount() != null ? order.getDiscountAmount().toString() : "", dataStyle);
                createCell(row, 6, order.getPayableAmount() != null ? order.getPayableAmount().toString() : "", dataStyle);
                createCell(row, 7, order.getActualPaid() != null ? order.getActualPaid().toString() : "", dataStyle);
                createCell(row, 8, order.getPaymentMethod() != null ? order.getPaymentMethod() : "", dataStyle);
                createCell(row, 9, order.getStatus() != null ? order.getStatus().getDescription() : "", dataStyle);
                createCell(row, 10, order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FORMATTER) : "", dataStyle);
            }
            
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    public byte[] exportMembersToExcel() throws IOException {
        List<Member> members = memberRepository.findAll();
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("会员列表");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "会员姓名", "手机号", "邮箱", "积分", "等级", "状态", "创建时间"};
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            CellStyle dataStyle = createDataStyle(workbook);
            int rowNum = 1;
            for (Member member : members) {
                Row row = sheet.createRow(rowNum++);
                
                createCell(row, 0, member.getId(), dataStyle);
                createCell(row, 1, member.getName(), dataStyle);
                createCell(row, 2, member.getPhone(), dataStyle);
                createCell(row, 3, member.getEmail() != null ? member.getEmail() : "", dataStyle);
                createCell(row, 4, member.getPoints() != null ? member.getPoints().toString() : "0", dataStyle);
                createCell(row, 5, member.getLevel() != null ? member.getLevel() : "", dataStyle);
                createCell(row, 6, member.getActive() != null && member.getActive() ? "激活" : "禁用", dataStyle);
                createCell(row, 7, member.getCreatedAt() != null ? member.getCreatedAt().format(DATE_FORMATTER) : "", dataStyle);
            }
            
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    public byte[] exportProductsToPdf() throws IOException {
        List<Product> products = productRepository.findAll();
        
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            Paragraph title = new Paragraph("商品列表")
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);
            
            document.add(new Paragraph("\n"));
            
            float[] columnWidths = {1, 3, 2, 2, 2, 2, 1, 1, 1, 2};
            Table table = new Table(UnitValue.createPercentArray(columnWidths));
            table.setWidth(UnitValue.createPercentValue(100));
            
            String[] headers = {"ID", "商品名称", "条码", "分类", "售价", "进价", "库存", "最小库存", "状态", "创建时间"};
            for (String header : headers) {
                Cell cell = new Cell()
                        .add(new Paragraph(header).setBold())
                        .setBackgroundColor(new DeviceRgb(200, 200, 200))
                        .setTextAlignment(TextAlignment.CENTER);
                table.addHeaderCell(cell);
            }
            
            for (Product product : products) {
                table.addCell(createPdfCell(product.getId() != null ? product.getId().toString() : ""));
                table.addCell(createPdfCell(product.getName()));
                table.addCell(createPdfCell(product.getBarcode() != null ? product.getBarcode() : ""));
                table.addCell(createPdfCell(product.getCategory() != null ? product.getCategory().getName() : ""));
                table.addCell(createPdfCell(product.getPrice() != null ? product.getPrice().toString() : ""));
                table.addCell(createPdfCell(product.getPurchasePrice() != null ? product.getPurchasePrice().toString() : ""));
                table.addCell(createPdfCell(product.getStock() != null ? product.getStock().toString() : "0"));
                table.addCell(createPdfCell(product.getMinStock() != null ? product.getMinStock().toString() : "0"));
                table.addCell(createPdfCell(product.getStatus() != null ? product.getStatus().getDescription() : ""));
                table.addCell(createPdfCell(product.getCreatedAt() != null ? product.getCreatedAt().format(DATE_FORMATTER) : ""));
            }
            
            document.add(table);
            document.close();
            
            return outputStream.toByteArray();
        }
    }
    
    public byte[] exportOrdersToPdf() throws IOException {
        List<Order> orders = orderRepository.findAll();
        
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            Paragraph title = new Paragraph("订单列表")
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);
            
            document.add(new Paragraph("\n"));
            
            float[] columnWidths = {1, 3, 2, 2, 2, 2, 2, 2, 2, 1, 2};
            Table table = new Table(UnitValue.createPercentArray(columnWidths));
            table.setWidth(UnitValue.createPercentValue(100));
            
            String[] headers = {"ID", "订单号", "会员", "收银员", "商品金额", "优惠金额", "应付金额", "实付金额", "支付方式", "状态", "创建时间"};
            for (String header : headers) {
                Cell cell = new Cell()
                        .add(new Paragraph(header).setBold())
                        .setBackgroundColor(new DeviceRgb(200, 200, 200))
                        .setTextAlignment(TextAlignment.CENTER);
                table.addHeaderCell(cell);
            }
            
            for (Order order : orders) {
                table.addCell(createPdfCell(order.getId() != null ? order.getId().toString() : ""));
                table.addCell(createPdfCell(order.getOrderNo()));
                table.addCell(createPdfCell(order.getMember() != null ? order.getMember().getName() : ""));
                table.addCell(createPdfCell(order.getUser() != null ? order.getUser().getRealName() : ""));
                table.addCell(createPdfCell(order.getTotalAmount() != null ? order.getTotalAmount().toString() : ""));
                table.addCell(createPdfCell(order.getDiscountAmount() != null ? order.getDiscountAmount().toString() : ""));
                table.addCell(createPdfCell(order.getPayableAmount() != null ? order.getPayableAmount().toString() : ""));
                table.addCell(createPdfCell(order.getActualPaid() != null ? order.getActualPaid().toString() : ""));
                table.addCell(createPdfCell(order.getPaymentMethod() != null ? order.getPaymentMethod() : ""));
                table.addCell(createPdfCell(order.getStatus() != null ? order.getStatus().getDescription() : ""));
                table.addCell(createPdfCell(order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FORMATTER) : ""));
            }
            
            document.add(table);
            document.close();
            
            return outputStream.toByteArray();
        }
    }
    
    public byte[] exportMembersToPdf() throws IOException {
        List<Member> members = memberRepository.findAll();
        
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            Paragraph title = new Paragraph("会员列表")
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);
            
            document.add(new Paragraph("\n"));
            
            float[] columnWidths = {1, 2, 2, 2, 1, 1, 1, 2};
            Table table = new Table(UnitValue.createPercentArray(columnWidths));
            table.setWidth(UnitValue.createPercentValue(100));
            
            String[] headers = {"ID", "会员姓名", "手机号", "邮箱", "积分", "等级", "状态", "创建时间"};
            for (String header : headers) {
                Cell cell = new Cell()
                        .add(new Paragraph(header).setBold())
                        .setBackgroundColor(new DeviceRgb(200, 200, 200))
                        .setTextAlignment(TextAlignment.CENTER);
                table.addHeaderCell(cell);
            }
            
            for (Member member : members) {
                table.addCell(createPdfCell(member.getId() != null ? member.getId().toString() : ""));
                table.addCell(createPdfCell(member.getName()));
                table.addCell(createPdfCell(member.getPhone()));
                table.addCell(createPdfCell(member.getEmail() != null ? member.getEmail() : ""));
                table.addCell(createPdfCell(member.getPoints() != null ? member.getPoints().toString() : "0"));
                table.addCell(createPdfCell(member.getLevel() != null ? member.getLevel() : ""));
                table.addCell(createPdfCell(member.getActive() != null && member.getActive() ? "激活" : "禁用"));
                table.addCell(createPdfCell(member.getCreatedAt() != null ? member.getCreatedAt().format(DATE_FORMATTER) : ""));
            }
            
            document.add(table);
            document.close();
            
            return outputStream.toByteArray();
        }
    }
    
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        
        return style;
    }
    
    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }
    
    private void createCell(Row row, int column, Object value, CellStyle style) {
        Cell cell = row.createCell(column);
        if (value != null) {
            cell.setCellValue(value.toString());
        }
        cell.setCellStyle(style);
    }
    
    private Cell createPdfCell(String content) {
        return new Cell()
                .add(new Paragraph(content))
                .setTextAlignment(TextAlignment.CENTER);
    }
}
