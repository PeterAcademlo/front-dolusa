package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Genera reportes en Excel a partir de los datos del panel de pagos.
 */
public class ReportePagos {

    /**
     * Exporta los datos del panel de pagos a un archivo Excel (.xlsx).
     */
    public static void exportar(Component parent, int idEvento,
                                DefaultTableModel modeloTabla,
                                JPanel panelResumen,
                                JLabel lblTotal, JLabel lblEfectivo,
                                JLabel lblDigital, JLabel lblPendientes,
                                JLabel lblTotalEvento) {
        // Validación rápida
        if (idEvento == -1 || modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent,
                "No hay datos para exportar. Selecciona un evento primero.",
                "Exportar", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Elegir dónde guardar
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("reporte_pagos_" + idEvento + ".xlsx"));
        fc.setDialogTitle("Guardar reporte Excel");
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File archivo = fc.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".xlsx")) {
            archivo = new File(archivo.getAbsolutePath() + ".xlsx");
        }

        // Generar Excel
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheetPagos = wb.createSheet("Pagos");
            llenarHojaPagos(sheetPagos, modeloTabla);

            Sheet sheetResumen = wb.createSheet("Resumen por área");
            llenarHojaResumen(sheetResumen, panelResumen);

            Sheet sheetStats = wb.createSheet("Estadísticas");
            llenarHojaEstadisticas(sheetStats, lblTotal, lblEfectivo, lblDigital, lblPendientes, lblTotalEvento);

            try (FileOutputStream fos = new FileOutputStream(archivo)) {
                wb.write(fos);
            }
            JOptionPane.showMessageDialog(parent,
                "Reporte guardado correctamente:\n" + archivo.getAbsolutePath(),
                "Exportación exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parent,
                "Error al generar el reporte:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ========== MÉTODOS PRIVADOS ==========

    private static void llenarHojaPagos(Sheet sheet, DefaultTableModel model) {
        String[] cols = {"Comprobante", "Cliente", "Área", "Monto (S/)", "Método", "Fecha"};
        Row header = sheet.createRow(0);
        CellStyle headerStyle = crearEstiloEncabezado(sheet.getWorkbook());
        for (int i = 0; i < cols.length; i++) {
            Cell c = header.createCell(i);
            c.setCellValue(cols[i]);
            c.setCellStyle(headerStyle);
        }

        CellStyle moneyStyle = crearEstiloMoneda(sheet.getWorkbook());
        for (int row = 0; row < model.getRowCount(); row++) {
            Row r = sheet.createRow(row + 1);
            for (int col = 0; col < model.getColumnCount(); col++) {
                Object val = model.getValueAt(row, col);
                if (col == 3 && val != null) {
                    String montoStr = val.toString().replace("S/", "").trim();
                    try {
                        double monto = Double.parseDouble(montoStr);
                        Cell c = r.createCell(col);
                        c.setCellValue(monto);
                        c.setCellStyle(moneyStyle);
                    } catch (NumberFormatException e) {
                        r.createCell(col).setCellValue(montoStr);
                    }
                } else {
                    r.createCell(col).setCellValue(val == null ? "" : val.toString());
                }
            }
        }
        for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
    }

    private static void llenarHojaResumen(Sheet sheet, JPanel panelResumen) {
        Row header = sheet.createRow(0);
        CellStyle headerStyle = crearEstiloEncabezado(sheet.getWorkbook());
        header.createCell(0).setCellValue("Área");
        header.createCell(1).setCellValue("Cantidad reservas");
        header.createCell(2).setCellValue("Total recaudado (S/)");
        for (int i = 0; i < 3; i++) header.getCell(i).setCellStyle(headerStyle);

        int rowIdx = 1;
        CellStyle moneyStyle = crearEstiloMoneda(sheet.getWorkbook());

        for (Component comp : panelResumen.getComponents()) {
            if (comp instanceof JPanel && ((JPanel) comp).getComponentCount() > 0) {
                JPanel fila = (JPanel) comp;
                String area = "";
                int cantidad = 0;
                double total = 0.0;

                for (Component sub : fila.getComponents()) {
                    if (sub instanceof JPanel) {
                        JPanel izquierda = (JPanel) sub;
                        if (izquierda.getComponentCount() >= 2 && izquierda.getComponent(1) instanceof JPanel) {
                            JPanel textos = (JPanel) izquierda.getComponent(1);
                            for (Component txt : textos.getComponents()) {
                                if (txt instanceof JLabel) {
                                    JLabel lbl = (JLabel) txt;
                                    String texto = lbl.getText();
                                    if (area.isEmpty() && !texto.matches(".*\\d+.*")) {
                                        area = texto;
                                    } else if (texto.matches(".*\\d+.*")) {
                                        String num = texto.replaceAll("[^\\d]", "");
                                        if (!num.isEmpty()) cantidad = Integer.parseInt(num);
                                    }
                                }
                            }
                        }
                    } else if (sub instanceof JLabel) {
                        String txt = ((JLabel) sub).getText().replace("S/", "").trim();
                        try {
                            total = Double.parseDouble(txt);
                        } catch (NumberFormatException ignored) {}
                    }
                }

                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(area);
                row.createCell(1).setCellValue(cantidad);
                Cell totalCell = row.createCell(2);
                totalCell.setCellValue(total);
                totalCell.setCellStyle(moneyStyle);
            }
        }
        for (int i = 0; i < 3; i++) sheet.autoSizeColumn(i);
    }

    private static void llenarHojaEstadisticas(Sheet sheet, JLabel lblTotal, JLabel lblEfectivo,
                                               JLabel lblDigital, JLabel lblPendientes, JLabel lblTotalEvento) {
        String[] etiquetas = {"Total recaudado", "Efectivo", "Digital (Yape/Transfer.)", "Reservas pendientes", "Total del evento"};
        JLabel[] valores = {lblTotal, lblEfectivo, lblDigital, lblPendientes, lblTotalEvento};
        CellStyle moneyStyle = crearEstiloMoneda(sheet.getWorkbook());

        for (int i = 0; i < etiquetas.length; i++) {
            Row row = sheet.createRow(i);
            row.createCell(0).setCellValue(etiquetas[i]);
            String texto = valores[i].getText().replace("S/", "").trim();
            if (i != 3) {
                try {
                    double num = Double.parseDouble(texto);
                    Cell cell = row.createCell(1);
                    cell.setCellValue(num);
                    cell.setCellStyle(moneyStyle);
                } catch (NumberFormatException e) {
                    row.createCell(1).setCellValue(texto);
                }
            } else {
                row.createCell(1).setCellValue(texto);
            }
        }
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private static CellStyle crearEstiloEncabezado(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = wb.createFont(); // CORREGIDO: nombre completo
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

    private static CellStyle crearEstiloMoneda(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setDataFormat(wb.createDataFormat().getFormat("#,##0.00"));
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}