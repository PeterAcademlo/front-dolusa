package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ReporteReservas {

    public static void exportar(Component parent, DefaultTableModel modeloTabla, String tituloHoja) {
        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent,
                "No hay reservas para exportar.",
                "Exportar", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("reporte_reservas.xlsx"));
        fc.setDialogTitle("Guardar reporte de reservas");
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File archivo = fc.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".xlsx")) {
            archivo = new File(archivo.getAbsolutePath() + ".xlsx");
        }

        try (Workbook wb = new XSSFWorkbook()) {
            String nombreHoja = tituloHoja.length() > 31 ? tituloHoja.substring(0, 31) : tituloHoja;
            Sheet sheet = wb.createSheet(nombreHoja);

            CellStyle headerStyle = crearEstiloEncabezado(wb);

            int colCount = modeloTabla.getColumnCount();
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < colCount; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(modeloTabla.getColumnName(i));
                cell.setCellStyle(headerStyle);
            }

            for (int row = 0; row < modeloTabla.getRowCount(); row++) {
                Row excelRow = sheet.createRow(row + 1);
                for (int col = 0; col < colCount; col++) {
                    Object val = modeloTabla.getValueAt(row, col);
                    if (val != null) {
                        Cell cell = excelRow.createCell(col);
                        if (val instanceof Number) {
                            cell.setCellValue(((Number) val).doubleValue());
                        } else {
                            cell.setCellValue(val.toString());
                        }
                    } else {
                        excelRow.createCell(col).setCellValue("");
                    }
                }
            }

            for (int i = 0; i < colCount; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(archivo)) {
                wb.write(fos);
            }
            JOptionPane.showMessageDialog(parent,
                "Reporte guardado en:\n" + archivo.getAbsolutePath(),
                "Exportación exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parent,
                "Error al generar el reporte:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static CellStyle crearEstiloEncabezado(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}