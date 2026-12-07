package com.isgt.app.commerciale.utils;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Génération d'exports PDF (OpenPDF) et Excel (.xlsx via Apache POI) (D026, D080).
 */
public final class ExportUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private ExportUtil() {
    }

    public static void exporterPdf(OutputStream out, String titre, String sousTitre,
                                   List<String> entetes, List<List<String>> lignes) throws IOException {
        Document doc = new Document(entetes.size() > 6 ? PageSize.A4.rotate() : PageSize.A4, 24, 24, 28, 28);
        try {
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font fontTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, new Color(15, 39, 68));
            Font fontSousTitre = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(90, 102, 118));
            Font fontTh = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font fontTd = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, new Color(30, 41, 59));

            Paragraph pTitre = new Paragraph(titre, fontTitre);
            pTitre.setSpacingAfter(4f);
            doc.add(pTitre);

            String meta = (sousTitre != null ? sousTitre + " — " : "") + "Généré le " + LocalDateTime.now().format(FMT);
            Paragraph pMeta = new Paragraph(meta, fontSousTitre);
            pMeta.setSpacingAfter(12f);
            doc.add(pMeta);

            PdfPTable table = new PdfPTable(entetes.size());
            table.setWidthPercentage(100);

            for (String h : entetes) {
                PdfPCell cell = new PdfPCell(new Phrase(h, fontTh));
                cell.setBackgroundColor(new Color(23, 58, 94));
                cell.setPadding(6f);
                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                cell.setBorderColor(new Color(203, 213, 225));
                table.addCell(cell);
            }
            table.setHeaderRows(1);

            boolean alt = false;
            for (List<String> ligne : lignes) {
                Color bg = alt ? new Color(248, 250, 252) : Color.WHITE;
                for (int i = 0; i < entetes.size(); i++) {
                    String val = i < ligne.size() && ligne.get(i) != null ? ligne.get(i) : "";
                    PdfPCell cell = new PdfPCell(new Phrase(val, fontTd));
                    cell.setBackgroundColor(bg);
                    cell.setPadding(5f);
                    cell.setBorderColor(new Color(226, 232, 240));
                    table.addCell(cell);
                }
                alt = !alt;
            }
            doc.add(table);
        } catch (DocumentException e) {
            throw new IOException("Erreur lors de la génération PDF", e);
        } finally {
            if (doc.isOpen()) {
                doc.close();
            }
        }
    }

    public static void exporterExcel(OutputStream out, String nomFeuille, String titre,
                                     List<String> entetes, List<List<String>> lignes) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            String safeSheet = nomFeuille.replaceAll("[\\\\/?*\\[\\]:]", "_");
            if (safeSheet.length() > 30) {
                safeSheet = safeSheet.substring(0, 30);
            }
            Sheet sheet = wb.createSheet(safeSheet);

            org.apache.poi.ss.usermodel.Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 13);
            CellStyle titleStyle = wb.createCellStyle();
            titleStyle.setFont(titleFont);

            org.apache.poi.ss.usermodel.Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            CellStyle bodyStyle = wb.createCellStyle();
            bodyStyle.setBorderBottom(BorderStyle.THIN);
            bodyStyle.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());

            Row rTitle = sheet.createRow(0);
            Cell cTitle = rTitle.createCell(0);
            cTitle.setCellValue(titre + " (" + LocalDateTime.now().format(FMT) + ")");
            cTitle.setCellStyle(titleStyle);

            Row rHead = sheet.createRow(2);
            for (int i = 0; i < entetes.size(); i++) {
                Cell cell = rHead.createCell(i);
                cell.setCellValue(entetes.get(i));
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 3;
            for (List<String> ligne : lignes) {
                Row row = sheet.createRow(rowIdx++);
                for (int i = 0; i < entetes.size(); i++) {
                    Cell cell = row.createCell(i);
                    String val = i < ligne.size() && ligne.get(i) != null ? ligne.get(i) : "";
                    cell.setCellValue(val);
                    cell.setCellStyle(bodyStyle);
                }
            }

            for (int i = 0; i < entetes.size(); i++) {
                sheet.autoSizeColumn(i);
                int w = sheet.getColumnWidth(i);
                if (w > 12000) {
                    sheet.setColumnWidth(i, 12000);
                }
            }

            wb.write(out);
        }
    }
}
