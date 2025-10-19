package giis.demo.tkrun.model;

public class MatriculaDisplayDto {
	private SolicitanteDto solicitante;
    private String estadoActSolicitante;

    public MatriculaDisplayDto(SolicitanteDto solicitante, String estadoActSolicitante) {
        this.solicitante = solicitante;
        this.estadoActSolicitante = estadoActSolicitante;
    }

    public SolicitanteDto getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(SolicitanteDto solicitante) {
        this.solicitante = solicitante;
    }

    public String getEstadoActSolicitante() {
        return estadoActSolicitante;
    }

    public void setEstadoActSolicitante(String estadoActSolicitante) {
        this.estadoActSolicitante = estadoActSolicitante;
    }

    @Override
    public String toString() {
        return solicitante.getNombre() + " " + solicitante.getApellido() +
               " - Estado: " + estadoActSolicitante;
    }
}
