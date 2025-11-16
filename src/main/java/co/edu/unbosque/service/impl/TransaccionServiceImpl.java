package co.edu.unbosque.service.impl;

import co.edu.unbosque.entity.Transaccion;
import co.edu.unbosque.repository.TransaccionRepository;
import co.edu.unbosque.service.api.TransaccionServiceAPI;
import co.edu.unbosque.utils.GenericServiceImpl;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransaccionServiceImpl extends GenericServiceImpl<Transaccion, Long> implements TransaccionServiceAPI {

    @Autowired
    private TransaccionRepository transaccionRepository;

    @Override
    public CrudRepository<Transaccion, Long> getDao() {
        return transaccionRepository;
    }

    // 1) Filtrar por usuario_id en la tabla transaccion
    @Override
    public List<Transaccion> findByUsuarioId(Long usuarioId) {
        return transaccionRepository.findByUsuario_Id(usuarioId);
    }

    // 2) Para invitados (filtra por campo identificacion)
    @Override
    public List<Transaccion> findByIdentificacion(String identificacion) {
        return transaccionRepository.findByIdentificacion(identificacion);
    }
    @Override
    public List<Transaccion> getAll() {
        System.out.println("TransaccionServiceImpl.getAll() - Iniciando búsqueda de transacciones");
        List<Transaccion> resultList = new ArrayList<>();
        transaccionRepository.findAll().forEach(resultList::add);
        System.out.println("TransaccionServiceImpl.getAll() - Encontradas " + resultList.size() + " transacciones");
        return resultList;
    }

    @Override
    public ByteArrayInputStream generateTransactionReport() throws IOException {
        try {
            List<Transaccion> transacciones = new ArrayList<>();
            transaccionRepository.findAll().forEach(transacciones::add);

            try (Workbook workbook = new XSSFWorkbook();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {

                Sheet sheet = workbook.createSheet("Historial de Transacciones");

                // Estilos
                CellStyle headerStyle = workbook.createCellStyle();
                headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                headerStyle.setAlignment(HorizontalAlignment.CENTER);
                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerStyle.setFont(headerFont);

                CellStyle numberStyle = workbook.createCellStyle();
                numberStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));

                CellStyle dateStyle = workbook.createCellStyle();
                dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd/MM/yyyy HH:mm:ss"));

                // Encabezados
                Row headerRow = sheet.createRow(0);
                String[] headers = {
                        "ID Transacción", "Fecha y Hora", "Estado", "Banco",
                        "ID Compra", "Franquicia", "Método de Pago",
                        "Identificación", "Número Tarjeta", "Valor"
                };

                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headerStyle);
                    sheet.setColumnWidth(i, 15 * 256);
                }

                int rowNum = 1;
                for (Transaccion t : transacciones) {
                    try {
                        Row row = sheet.createRow(rowNum++);

                        row.createCell(0).setCellValue(t.getId());

                        Cell fechaCell = row.createCell(1);
                        if (t.getFechaHora() != null) {
                            fechaCell.setCellValue(t.getFechaHora());
                            fechaCell.setCellStyle(dateStyle);
                        } else {
                            fechaCell.setCellValue("");
                        }

                        row.createCell(2).setCellValue(getEstadoTransaccion(t.getEstado()));
                        row.createCell(3).setCellValue(t.getIdBanco() != null ? t.getIdBanco() : "");
                        row.createCell(4).setCellValue(t.getIdCompra());
                        row.createCell(5).setCellValue(t.getIdFranquicia() != null ? t.getIdFranquicia() : "");
                        row.createCell(6).setCellValue(getMetodoPago(t.getIdMetodoPago()));
                        row.createCell(7).setCellValue(t.getIdentificacion() != null ? t.getIdentificacion() : "");
                        row.createCell(8).setCellValue(enmascararTarjeta(t.getNumTarjeta()));

                        Cell valorCell = row.createCell(9);
                        valorCell.setCellValue(t.getValorTx());
                        valorCell.setCellStyle(numberStyle);
                    } catch (Exception e) {
                        System.err.println("Error procesando transacción ID: " + t.getId());
                        e.printStackTrace();
                    }
                }

                for (int i = 0; i < headers.length; i++) {
                    sheet.autoSizeColumn(i);
                }

                workbook.write(out);
                return new ByteArrayInputStream(out.toByteArray());
            }
        } catch (Exception e) {
            System.err.println("Error generando el reporte de transacciones");
            e.printStackTrace();
            throw new IOException("Error generando el reporte: " + e.getMessage(), e);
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

	@Override
	public boolean existsById(Long id) {
		// TODO Auto-generated method stub
		return false;
	}


	}

	
	

