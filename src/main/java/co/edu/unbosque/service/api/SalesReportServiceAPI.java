package co.edu.unbosque.service.api;

import java.io.ByteArrayInputStream;
import java.io.IOException;

public interface SalesReportServiceAPI {
    ByteArrayInputStream generateSalesReport() throws IOException;
} 