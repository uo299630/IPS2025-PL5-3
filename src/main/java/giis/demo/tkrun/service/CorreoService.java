package giis.demo.tkrun.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.CorreoDto;
import giis.demo.tkrun.model.CorreoDto.CorreoEstado;
import giis.demo.tkrun.model.MatriculaDto;

public class CorreoService {
	CorreoDao dao = new CorreoDao();
	ActividadDao adao = new ActividadDao();
	private MatriculaDao mdao = new MatriculaDao();

	public void mandarCorreoAceptadaListaDeEspera(String idSolicitante, int idActividad) {
		String asunto = "Aceptado lista de espera";
		String mensaje = "Has sido aceptado para la actividad" + adao.findById(idActividad).getNombre() + "\n"
				+ "Tiene un plazo de 7 dias, recuerde confirmar el pago para esta matricula\n fdo: Administración";

		dao.createCorreo(idSolicitante, asunto, mensaje);

	}

	public void mandarCorreoRechazarListaEspera(String idSolicitante, int idActividad) {
		String asunto = "Rechazado lista de espera";
		String mensaje = "Has rechazado la actividad" + adao.findById(idActividad).getNombre() + "\n";

		dao.createCorreo(idSolicitante, asunto, mensaje);

	}

	public void mandarCorreoModificacion(String dniSolicitante, int idActividad, String mensajeAdmin) {
		ActividadDto act = adao.findById(idActividad);
		String nombreActividad = (act != null) ? act.getNombre() : "actividad";

		String asunto = "Aviso importante: Modificación en " + nombreActividad;

		String cuerpo = "Estimado/a usuario/a,\n\n" + "Le notificamos un cambio importante en la actividad '"
				+ nombreActividad + "'.\n" + "Detalle del aviso:\n\n" + "   \"" + mensajeAdmin + "\"\n\n"
				+ "Por favor, revise su calendario.\n" + "Atentamente,\nAdministración.";

		dao.createCorreo(dniSolicitante, asunto, cuerpo);
	}

	public void mandarCorreoCancelacionDia(String dniSolicitante, int idActividad, LocalDate fechaAfectada) {
		ActividadDto act = adao.findById(idActividad);
		String nombreActividad = (act != null) ? act.getNombre() : "actividad";
		String fechaStr = (fechaAfectada != null) ? fechaAfectada.toString() : "fecha pendiente";

		String asunto = "URGENTE: Cancelación de sesión - " + nombreActividad;

		String cuerpo = "Estimado/a usuario/a,\n\n" + "Le informamos que la sesión de la actividad '" + nombreActividad
				+ "' " + "programada para el día: " + fechaStr + " ha sido CANCELADA.\n\n"
				+ "Lamentamos las molestias.\n" + "Atentamente,\nAdministración.";

		dao.createCorreo(dniSolicitante, asunto, cuerpo);
	}

	public void mostrarCorreos() {
//		List<CorreoDto> correos = dao.getCorreos();
//
//		if (correos.isEmpty()) {
//		} else {
//			for (CorreoDto correo : correos) {
//				System.out.println(correo.toString());
//				System.out.println("\t" + correo.getMensaje());
//			}
//		}
	}

	public void mandarCorreoCancelacionActividadIndividual(String dniSolicitante, String nombreActividad,
			BigDecimal precio, boolean tarjeta) {
		String asunto = "Cancelación Actividad: " + nombreActividad;

		String mensaje = "Estimado/a usuario/a,\n\n" + "Lamentamos comunicarle que la actividad '" + nombreActividad
				+ "' ha sido CANCELADA definitivamente.\n";

		if (tarjeta) {
			mensaje += "Se ha procedido a tramitar la devolución del importe de su matrícula (" + precio + " €).\n";
		} else {
			mensaje += "Se procederá con la devolución del importe abonado de manera personal en secretaría (" + precio
					+ " €).\n";
		}

		mensaje += "\nDisculpe las molestias ocasionadas.\n" + "Atentamente,\nAdministración.";

		dao.createCorreo(dniSolicitante, asunto, mensaje);
	}

	public void mandaCorreoCancelacionMatricula(int idMatricula, boolean conDevolucion, boolean isTarjeta) {
		MatriculaDto dto = mdao.findById(idMatricula);
		String dni = dto.getDniSolicitante();
		ActividadDto actividad = adao.findByIdCompleto(dto.getIdActividad());
		String nombreActividad = actividad.getNombre();
		String asunto = "Cancelacion Matricula: " + nombreActividad;
		String mensaje = "Estimado/a usuario/a,\n\n"
				+ "Se ha realizado con éxito la anulación de su matrícula en la actividad: '" + nombreActividad
				+ "'.\n";

		if (conDevolucion && isTarjeta) {
			mensaje += "Se ha procedido a tramitar la devolución del importe abonado (" + dto.getPrecio() + " €).\n";
		}
		if (conDevolucion && !isTarjeta) {
			mensaje += "Se ha procedera con la devolución del importe abonado de manera personal: (" + dto.getPrecio()
					+ " €).\n";
		}
		mensaje += "\nDisculpe las molestias ocasionadas.\n" + "Atentamente,\nAdministración.";

		dao.createCorreo(dni, asunto, mensaje);

	}

	public CorreoDto getCorreoPorId(int idCorreo) {
		return dao.getCorreoById(idCorreo);
	}

	public void marcarCorreoLeido(int idCorreo) {
		dao.marcarLeido(idCorreo);
	}

	public void eliminarCorreo(int idCorreo) {
		dao.eliminarCorreo(idCorreo);
	}

	public List<CorreoDto> getCorreosPorSolicitante(String dniSolicitantes) {
		List<CorreoDto> correos = new ArrayList<>();
		for (CorreoDto cs : dao.getCorreos()) {
			if (cs.getDniSolicitante().equals(dniSolicitantes) && !cs.getEstado().equals(CorreoEstado.BORRADO)) {
				correos.add(cs);
			}
		}
		return correos;
	}

	public boolean checkUserPassword(String correo, String pass, String dni) {
		SolicitanteDao s = new SolicitanteDao();
		return s.validarCredencialesCompletas(dni, correo, pass);
	}

}
