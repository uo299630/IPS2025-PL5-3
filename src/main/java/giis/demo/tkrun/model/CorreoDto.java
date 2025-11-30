package giis.demo.tkrun.model;

public class CorreoDto {

	public enum CorreoEstado {
		ENVIADO, BORRADO, LEIDO
	}

	private int idCorreo;
	private String dniSolicitante;
	private String asunto;
	private String mensaje;
	private String fechaEnvio;
	private boolean leido;
	private CorreoEstado estado;

	public CorreoDto(String dniSolicitante, String asunto, String mensaje) {
		this.dniSolicitante = dniSolicitante;
		this.asunto = asunto;
		this.mensaje = mensaje;
		this.fechaEnvio = null;
		this.leido = false;
		this.estado = CorreoEstado.ENVIADO;
	}

	public CorreoDto(int idCorreo, String dniSolicitante, String asunto, String mensaje, String fechaEnvio,
			boolean leido, CorreoEstado estado) {
		this.idCorreo = idCorreo;
		this.dniSolicitante = dniSolicitante;
		this.asunto = asunto;
		this.mensaje = mensaje;
		this.fechaEnvio = fechaEnvio;
		this.leido = leido;
		this.estado = estado;
	}

	public int getIdCorreo() {
		return idCorreo;
	}

	public void setIdCorreo(int idCorreo) {
		this.idCorreo = idCorreo;
	}

	public String getDniSolicitante() {
		return dniSolicitante;
	}

	public void setDniSolicitante(String dniSolicitante) {
		this.dniSolicitante = dniSolicitante;
	}

	public String getAsunto() {
		return asunto;
	}

	public void setAsunto(String asunto) {
		this.asunto = asunto;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	public String getFechaEnvio() {
		return fechaEnvio;
	}

	public void setFechaEnvio(String fechaEnvio) {
		this.fechaEnvio = fechaEnvio;
	}

	public boolean isLeido() {
		return leido;
	}

	public void setLeido(boolean leido) {
		this.leido = leido;
	}

	public CorreoEstado getEstado() {
		return estado;
	}

	public void setEstado(CorreoEstado estado) {
		this.estado = estado;
	}

	@Override
	public String toString() {
		return "[" + (fechaEnvio != null ? fechaEnvio : "sin fecha") + "] " + asunto + (leido ? " (leído)" : "");
	}
}
