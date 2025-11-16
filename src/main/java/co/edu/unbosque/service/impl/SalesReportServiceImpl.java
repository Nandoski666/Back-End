package co.edu.unbosque.service.impl;

import co.edu.unbosque.entity.Transaccion;
import co.edu.unbosque.repository.TransaccionRepository;
import co.edu.unbosque.service.api.SalesReportServiceAPI;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class SalesReportServiceImpl implements SalesReportServiceAPI {

    @Autowired
    private TransaccionRepository transaccionRepository;

    @Override
    public ByteArrayInputStream generateSalesReport() throws IOException {
        List<Transaccion> transacciones = new ArrayList<>();
        transaccionRepository.findAll().forEach(transacciones::add);

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Crear hoja de trabajo
            Sheet sheet = workbook.createSheet("Reporte de Ventas");

            // Estilos
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Estilo para números
            CellStyle numberStyle = workbook.createCellStyle();
            numberStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));

            // Estilo para fechas
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd/MM/yyyy HH:mm:ss"));

            // Encabezados
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID Transacción",
                "Fecha y Hora",
                "Estado",
                "Banco",
                "ID Compra",
                "Franquicia",
                "Método de Pago",
                "Identificación",
                "Número Tarjeta",
                "Valor"
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 15 * 256);
            }

            // Datos
            int rowNum = 1;
            for (Transaccion transaccion : transacciones) {
                Row row = sheet.createRow(rowNum++);

                // ID Transacción
                row.createCell(0).setCellValue(transaccion.getId());

                // Fecha y Hora
                Cell fechaCell = row.createCell(1);
                if (transaccion.getFechaHora() != null) {
                    fechaCell.setCellValue(transaccion.getFechaHora());
                    fechaCell.setCellStyle(dateStyle);
                }

                // Estado
                row.createCell(2).setCellValue(getEstadoTransaccion(transaccion.getEstado()));

                // Banco
                row.createCell(3).setCellValue(transaccion.getIdBanco());

                // ID Compra
                row.createCell(4).setCellValue(transaccion.getIdCompra());

                // Franquicia
                row.createCell(5).setCellValue(transaccion.getIdFranquicia());

                // Método de Pago
                row.createCell(6).setCellValue(getMetodoPago(transaccion.getIdMetodoPago()));

                // Identificación
                row.createCell(7).setCellValue(transaccion.getIdentificacion());

                // Número Tarjeta (enmascarado)
                row.createCell(8).setCellValue(enmascararTarjeta(transaccion.getNumTarjeta()));

                // Valor
                Cell valorCell = row.createCell(9);
                valorCell.setCellValue(transaccion.getValorTx());
                valorCell.setCellStyle(numberStyle);
            }

            // Ajustar columnas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }

    private String getEstadoTransaccion(byte estado) {
        return switch (estado) {
            case 1 -> "Aprobada";
            case 2 -> "Rechazada";
            case 3 -> "Pendiente";
            case 4 -> "Anulada";
            default -> "Desconocido";
        };
    }

    private String getMetodoPago(short idMetodoPago) {
        return switch (idMetodoPago) {
            case 1 -> "Tarjeta de Crédito";
            case 2 -> "Tarjeta Débito";
            case 3 -> "PSE";
            case 4 -> "Efectivo";
            default -> "Otro";
        };
    }

    private String enmascararTarjeta(String numTarjeta) {
        if (numTarjeta == null || numTarjeta.length() < 4) {
            return numTarjeta;
        }
        return "**** **** **** " + numTarjeta.substring(numTarjeta.length() - 4);
    }
} 