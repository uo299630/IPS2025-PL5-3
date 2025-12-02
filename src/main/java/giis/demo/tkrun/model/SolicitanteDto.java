package giis.demo.tkrun.model;

public class SolicitanteDto {

	private String dniSolicitantes;
	private String nombre;
	private String apellido;
	private boolean tieneTarjeta;
	private boolean esUniversitario;
	private String estado;
	private String telefono;
	private String correo;
	private String contraseña;
	private boolean esEntidad;

	public SolicitanteDto(String dniSolicitantes, String nombre, String apellido, boolean tieneTarjeta, String estado) {
		super();
		this.dniSolicitantes = dniSolicitantes;
		this.nombre = nombre;
		this.apellido = apellido;
		this.tieneTarjeta = tieneTarjeta;
		this.estado = estado;
		this.esUniversitario = true;
	}

	public SolicitanteDto(String dniSolicitantes, String nombre, String apellido, boolean tieneTarjeta, String estado,
			String telefono) {
		super();
		this.dniSolicitantes = dniSolicitantes;
		this.nombre = nombre;
		this.apellido = apellido;
		this.tieneTarjeta = tieneTarjeta;
		this.estado = estado;
		this.esUniversitario = true;
		this.telefono = telefono;
	}

	public SolicitanteDto(String dniSolicitantes, String nombre, String apellido, boolean tieneTarjeta, String estado,
			boolean esUniversitario) {
		this(dniSolicitantes, nombre, apellido, tieneTarjeta, estado);
		this.esUniversitario = esUniversitario;
	}

	public SolicitanteDto(String dniSolicitantes, String nombre, String apellido, boolean tieneTarjeta, String estado,
			String correo, String contraseña) {
		this(dniSolicitantes, nombre, apellido, tieneTarjeta, estado);
		this.correo = correo;
		this.contraseña = contraseña;
	}

<<<<<<< HEAD
	public SolicitanteDto(String dniSolicitantes, String nombre, String apellido, boolean tieneTarjeta, String estado,
			boolean esUniversitario2, String telefono) {
		this.dniSolicitantes = dniSolicitantes;
		this.nombre = nombre;
		this.apellido = apellido;
		this.tieneTarjeta = tieneTarjeta;
		this.estado = estado;
		this.esUniversitario = true;
		this.telefono = telefono;
=======
	public SolicitanteDto(String dniSolicitantes, String nombre, String apellido, boolean tieneTarjeta,
			boolean esUniversitario, String estado, String telefono, String correo, String contraseña,
			boolean esEntidad) {
		super();
		this.dniSolicitantes = dniSolicitantes;
		this.nombre = nombre;
		this.apellido = apellido;
		this.tieneTarjeta = tieneTarjeta;
		this.esUniversitario = esUniversitario;
		this.estado = estado;
		this.telefono = telefono;
		this.correo = correo;
		this.contraseña = contraseña;
		this.esEntidad = esEntidad;
>>>>>>> refs/heads/32351
	}

	public String getDniSolicitantes() {
		return dniSolicitantes;
	}

	public void setDniSolicitantes(String dniSolicitantes) {
		this.dniSolicitantes = dniSolicitantes;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellido() {
		return apellido;
	}

	public void setApellido(String apellido) {
		this.apellido = apellido;
	}

	public boolean isTieneTarjeta() {
		return tieneTarjeta;
	}

	public void setTieneTarjeta(boolean tieneTarjeta) {
		this.tieneTarjeta = tieneTarjeta;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public boolean isEsUniversitario() {
		return esUniversitario;
	}

	public void setEsUniversitario(boolean esUniversitario) {
		this.esUniversitario = esUniversitario;
	}

	public String toString() {
		return nombre + " " + apellido + " (" + dniSolicitantes + ")";
	}

	public String getTelefono() {
		return telefono;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getContrasena() {
		return contraseña;
	}

	public void setContrasena(String contrasena) {
		this.contraseña = contrasena;
	}

	public boolean getEsEntidad() {
		return esEntidad;
	}

	public void setEsEntidad(boolean esEntidad) {
		this.esEntidad = esEntidad;
	}
}