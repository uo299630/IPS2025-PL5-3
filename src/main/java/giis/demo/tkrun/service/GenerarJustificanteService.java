package giis.demo.tkrun.service;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import giis.demo.util.Database;

public class GenerarJustificanteService {

    private static Database db = new Database();

    // ============================================================
    // MÉTODO PRINCIPAL
    // ============================================================
    public static void generarJustificante(String dni) throws Exception {

	String nombre = obtenerNombreSolicitante(dni);
	List<RegistroActividad> actividades = obtenerRegistroCompleto(dni);

	generarPDF(nombre, dni, actividades);
    }

    // ============================================================
    // OBTENER DATOS DEL SOLICITANTE
    // ============================================================
    private static String obtenerNombreSolicitante(String dni)
	throws Exception {

	String sql = "SELECT nombre, apellido FROM Solicitantes WHERE dniSolicitantes=?";

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sql)) {

	    ps.setString(1, dni);

	    try (ResultSet rs = ps.executeQuery()) {
		if (rs.next()) {
		    return rs.getString("nombre") + " "
			+ rs.getString("apellido");
		}
	    }
	}
	return "Nombre no encontrado";
    }

    // ============================================================
    // OBTENER ACTIVIDADES + TRIMESTRE + DURACIÓN + ASISTENCIAS
    // ============================================================
    private static List<RegistroActividad> obtenerRegistroCompleto(String dni)
	throws Exception {

	String sql = "SELECT a.idActividad, a.nombre, a.duracion, a.idTrimestre, "
	    + "COUNT(asi.fecha) AS asistencias " + "FROM Matriculas m "
	    + "JOIN Actividades a ON m.idActividad = a.idActividad "
	    + "LEFT JOIN Asistencias asi "
	    + "    ON asi.idActividad = a.idActividad "
	    + "   AND asi.dniSolicitante = m.dniSolicitante "
	    + "   AND asi.presente = 1 " + "WHERE m.dniSolicitante = ? "
	    + "  AND m.estado = 'activo' " + "GROUP BY a.idActividad "
	    + "ORDER BY a.idTrimestre, a.nombre";

	List<RegistroActividad> lista = new ArrayList<>();

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sql)) {

	    ps.setString(1, dni);
	    ResultSet rs = ps.executeQuery();

	    while (rs.next()) {
		RegistroActividad r = new RegistroActividad();
		r.idActividad = rs.getInt("idActividad");
		r.nombre = rs.getString("nombre");
		r.duracionMin = rs.getInt("duracion");
		r.trimestre = rs.getInt("idTrimestre");
		r.asistencias = rs.getInt("asistencias");
		lista.add(r);
	    }
	}

	return lista;
    }

    // ============================================================
    // GENERACIÓN COMPLETA DEL PDF
    // ============================================================
    private static void generarPDF(String nombre, String dni,
	List<RegistroActividad> actividades) throws Exception {

	// Carpeta dentro del proyecto
	File carpeta = new File("justificantes");
	if (!carpeta.exists()) {
	    carpeta.mkdirs();
	}

	int year = LocalDate.now()
			    .getYear();
	String rutaFinal = carpeta.getAbsolutePath() + "/" + dni + "_" + year
	    + "-" + (year + 1) + ".pdf";

	PDDocument doc = new PDDocument();
	PDPage page = new PDPage();
	doc.addPage(page);

	PDPageContentStream cs = new PDPageContentStream(doc, page);
	int y = 750;

	// ============================================================
	// TÍTULO
	// ============================================================
	cs.beginText();
	cs.setFont(PDType1Font.HELVETICA_BOLD, 22);
	cs.newLineAtOffset(50, y);
	cs.showText("Justificante de Asistencia");
	cs.endText();
	y -= 30;

	// Curso académico
	cs.beginText();
	cs.setFont(PDType1Font.HELVETICA_BOLD, 13);
	cs.newLineAtOffset(50, y);
	cs.showText("Curso académico: " + year + " / " + (year + 1));
	cs.endText();
	y -= 20;

	// Fecha emisión
	cs.beginText();
	cs.setFont(PDType1Font.HELVETICA, 12);
	cs.newLineAtOffset(50, y);
	cs.showText("Fecha de emisión: " + LocalDate.now());
	cs.endText();
	y -= 30;

	// Línea
	cs.moveTo(50, y);
	cs.lineTo(550, y);
	cs.stroke();
	y -= 30;

	// ============================================================
	// DATOS DEL SOLICITANTE
	// ============================================================
	cs.beginText();
	cs.setFont(PDType1Font.HELVETICA_BOLD, 13);
	cs.newLineAtOffset(50, y);
	cs.showText("Solicitante: ");
	cs.setFont(PDType1Font.HELVETICA, 13);
	cs.showText(nombre);
	cs.endText();
	y -= 20;

	cs.beginText();
	cs.setFont(PDType1Font.HELVETICA_BOLD, 13);
	cs.newLineAtOffset(50, y);
	cs.showText("DNI: ");
	cs.setFont(PDType1Font.HELVETICA, 13);
	cs.showText(dni);
	cs.endText();
	y -= 30;

	// Línea
	cs.moveTo(50, y);
	cs.lineTo(550, y);
	cs.stroke();
	y -= 30;

	// ============================================================
	// AGRUPAR ACTIVIDADES POR TRIMESTRE
	// ============================================================
	Map<Integer, List<RegistroActividad>> porTrimestre = new TreeMap<>();

	for (RegistroActividad r : actividades) {
	    porTrimestre.computeIfAbsent(r.trimestre, k -> new ArrayList<>())
			.add(r);
	}

	int horasTotales = 0;

	// ============================================================
	// IMPRIMIR POR TRIMESTRE
	// ============================================================
	for (int trimestre : porTrimestre.keySet()) {

	    // Salto de página si falta espacio
	    if (y < 140) {
		cs.close();
		page = new PDPage();
		doc.addPage(page);
		cs = new PDPageContentStream(doc, page);
		y = 750;
	    }

	    // Encabezado trimestre
	    cs.beginText();
	    cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
	    cs.newLineAtOffset(50, y);
	    cs.showText("Trimestre " + trimestre);
	    cs.endText();
	    y -= 25;

	    int horasTrimestre = 0;

	    // ---------- Actividades ----------
	    for (RegistroActividad r : porTrimestre.get(trimestre)) {

		if (y < 100) {
		    cs.close();
		    page = new PDPage();
		    doc.addPage(page);
		    cs = new PDPageContentStream(doc, page);
		    y = 750;
		}

		int horas = (r.asistencias * r.duracionMin) / 60;
		horasTotales += horas;
		horasTrimestre += horas;

		cs.beginText();
		cs.setFont(PDType1Font.HELVETICA, 12);
		cs.newLineAtOffset(60, y);
		cs.showText("- " + r.nombre + " | Asistencias: " + r.asistencias
		    + " | Horas: " + horas);
		cs.endText();
		y -= 20;
	    }

	    // ---------- Resumen trimestral ----------
	    cs.beginText();
	    cs.setFont(PDType1Font.HELVETICA_BOLD, 13);
	    cs.newLineAtOffset(60, y);
	    cs.showText("Horas totales del trimestre " + trimestre + ": "
		+ horasTrimestre);
	    cs.endText();
	    y -= 25;

	    // Separador
	    cs.moveTo(50, y);
	    cs.lineTo(550, y);
	    cs.stroke();
	    y -= 25;
	}

	// ============================================================
	// TOTAL HORAS CERTIFICADAS
	// ============================================================
	cs.beginText();
	cs.setFont(PDType1Font.HELVETICA_BOLD, 15);
	cs.newLineAtOffset(50, y);
	cs.showText("TOTAL HORAS CERTIFICADAS: " + horasTotales + " horas");
	cs.endText();

	cs.close();
	doc.save(rutaFinal);
	doc.close();

	System.out.println("PDF generado correctamente en: " + rutaFinal);
    }

    // ============================================================
    // CLASE INTERNA PARA REGISTRO ACTIVIDAD
    // ============================================================
    public static class RegistroActividad {
	public int idActividad;
	public String nombre;
	public int duracionMin;
	public int trimestre;
	public int asistencias;
    }
}
