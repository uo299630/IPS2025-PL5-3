package giis.demo.tkrun.model;

import java.time.LocalDate;

public class TrimestreDTO {
private int id;
private LocalDate fechaIni, fechaFin;
private LocalDate iniMatUni, finMatUni;
private LocalDate iniMatFam, finMatFam;
private LocalDate iniMatPub, finMatPub;
private String estado;
private String nombre;

// Getters y setters
public int getId() { return id; }
public void setId(int id) { this.id = id; }
public LocalDate getFechaIni() { return fechaIni; }
public void setFechaIni(LocalDate fechaIni) { this.fechaIni = fechaIni; }
public LocalDate getFechaFin() { return fechaFin; }
public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
public LocalDate getIniMatUni() { return iniMatUni; }
public void setIniMatUni(LocalDate iniMatUni) { this.iniMatUni = iniMatUni; }
public LocalDate getFinMatUni() { return finMatUni; }
public void setFinMatUni(LocalDate finMatUni) { this.finMatUni = finMatUni; }
public LocalDate getIniMatFam() { return iniMatFam; }
public void setIniMatFam(LocalDate iniMatFam) { this.iniMatFam = iniMatFam; }
public LocalDate getFinMatFam() { return finMatFam; }
public void setFinMatFam(LocalDate finMatFam) { this.finMatFam = finMatFam; }
public LocalDate getIniMatPub() { return iniMatPub; }
public void setIniMatPub(LocalDate iniMatPub) { this.iniMatPub = iniMatPub; }
public LocalDate getFinMatPub() { return finMatPub; }
public void setFinMatPub(LocalDate finMatPub) { this.finMatPub = finMatPub; }
public String getEstado() { return estado; }
public void setEstado(String estado) { this.estado = estado; }
public String getNombre() { return nombre; }
public void setNombre(String nombre) { this.nombre = nombre; }


@Override
public String toString() {

    return "Trimestre " + id + " (" + fechaIni + " a " + fechaFin + ")";
}




}
