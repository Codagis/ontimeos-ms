package com.ontimeos.ms.util;

import com.ontimeos.ms.model.Cliente;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Utilitário para geração de relatórios Excel.
 * Fornece funcionalidades para criar planilhas com dados de clientes.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

public class ExcelHelper {

    public static String[] HEADERS = { "Id", "Nome", "CPF/CNPJ", "Email", "Telefone", "Endereço", "Cidade", "Estado" };
    public static String SHEET = "Clientes";

    public static ByteArrayInputStream clientesToExcel(List<Cliente> clientes) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream();) {
            Sheet sheet = workbook.createSheet(SHEET);
            
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 14);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontName("Arial");
			
            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCellStyle.setAlignment(HorizontalAlignment.CENTER);
            headerCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerCellStyle.setBorderTop(BorderStyle.THIN);
            headerCellStyle.setBorderBottom(BorderStyle.THIN);
            headerCellStyle.setBorderLeft(BorderStyle.THIN);
            headerCellStyle.setBorderRight(BorderStyle.THIN);
            headerCellStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
            headerCellStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());
            headerCellStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
            headerCellStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());
			
            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < HEADERS.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(HEADERS[col]);
                cell.setCellStyle(headerCellStyle);
            }
            
            headerRow.setHeightInPoints((float) 30);
			
            Font dataFont = workbook.createFont();
            dataFont.setFontHeightInPoints((short) 11);
            dataFont.setFontName("Arial");
            
            CellStyle dataCellStyle = workbook.createCellStyle();
            dataCellStyle.setFont(dataFont);
            dataCellStyle.setAlignment(HorizontalAlignment.LEFT);
            dataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataCellStyle.setBorderTop(BorderStyle.THIN);
            dataCellStyle.setBorderBottom(BorderStyle.THIN);
            dataCellStyle.setBorderLeft(BorderStyle.THIN);
            dataCellStyle.setBorderRight(BorderStyle.THIN);
            dataCellStyle.setTopBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            dataCellStyle.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            dataCellStyle.setLeftBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            dataCellStyle.setRightBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            dataCellStyle.setWrapText(true);
            
            CellStyle alternateRowStyle = workbook.createCellStyle();
            alternateRowStyle.cloneStyleFrom(dataCellStyle);
            alternateRowStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
            alternateRowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            int rowIdx = 1;
            for (Cliente cliente : clientes) {
                Row row = sheet.createRow(rowIdx++);
                boolean isEvenRow = (rowIdx - 1) % 2 == 0;
                CellStyle currentStyle = isEvenRow ? alternateRowStyle : dataCellStyle;

                Cell idCell = row.createCell(0);
                idCell.setCellValue(cliente.getId());
                idCell.setCellStyle(currentStyle);
                
                Cell nomeCell = row.createCell(1);
                nomeCell.setCellValue(cliente.getNomeCompleto());
                nomeCell.setCellStyle(currentStyle);
                
                Cell cpfCell = row.createCell(2);
                cpfCell.setCellValue(cliente.getCpfCnpj());
                cpfCell.setCellStyle(currentStyle);
                
                Cell emailCell = row.createCell(3);
                emailCell.setCellValue(cliente.getEmail());
                emailCell.setCellStyle(currentStyle);
                
                Cell telefoneCell = row.createCell(4);
                telefoneCell.setCellValue(cliente.getTelefonePrincipal());
                telefoneCell.setCellStyle(currentStyle);
                
                String endereco = cliente.getRua() + ", " + cliente.getNumero() + " " + cliente.getBairro();
                Cell enderecoCell = row.createCell(5);
                enderecoCell.setCellValue(endereco);
                enderecoCell.setCellStyle(currentStyle);
                
                Cell cidadeCell = row.createCell(6);
                cidadeCell.setCellValue(cliente.getCidade());
                cidadeCell.setCellStyle(currentStyle);
                
                Cell estadoCell = row.createCell(7);
                estadoCell.setCellValue(cliente.getEstado());
                estadoCell.setCellStyle(currentStyle);
                
                row.setHeightInPoints((float) 20);
            }
			
            for (int col = 0; col < HEADERS.length; col++) {
                sheet.autoSizeColumn(col);
                int currentWidth = sheet.getColumnWidth(col);
                sheet.setColumnWidth(col, Math.max(currentWidth + 1000, 3000));
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("fail to import data to Excel file: " + e.getMessage());
        }
    }
} 