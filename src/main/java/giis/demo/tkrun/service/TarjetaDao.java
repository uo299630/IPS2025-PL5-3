package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import giis.demo.util.Database;

public class TarjetaDao {

    private Database db = new Database();

    public void guardarTarjeta(String dniSolicitante, String numero,
	String fecha, int cvv, String titular) {
	String sql = "INSERT INTO Tarjetas (dniSolicitante, numeroTarjeta, fechaCaducidad, cvv, titular) VALUES (?,?,?,?,?)";

	try (Connection con = db.getConnection();
	    PreparedStatement ps = con.prepareStatement(sql)) {
	    ps.setString(1, dniSolicitante);
	    ps.setString(2, numero);
	    ps.setString(3, fecha);
	    ps.setInt(4, cvv);
	    ps.setString(5, titular);
	    ps.executeUpdate();
	} catch (SQLException e) {
	    e.printStackTrace();
	}
    }

    // Obtiene el número de tarjeta de un solicitante
    public String obtenerTarjetaPorSolicitante(String dniSolicitante) {
	String sql = "SELECT numeroTarjeta FROM Tarjetas WHERE dniSolicitante = ?";
	try (Connection con = db.getConnection();
	    PreparedStatement ps = con.prepareStatement(sql)) {
	    ps.setString(1, dniSolicitante);
	    try (ResultSet rs = ps.executeQuery()) {
		if (rs.next()) {
		    return rs.getString("numeroTarjeta");
		}
	    }
	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error obteniendo tarjeta de " + dniSolicitante, e);
	}
	return null;
    }

    // Simula la devolución a la tarjeta (sin tabla de devoluciones)
    public void simularDevolucion(String numeroTarjeta, double importe) {
	// En un sistema real aquí se conectaría con el gateway de pago.
	System.out.println(
	    "Procesando devolución de " + importe + "€ a la tarjeta ****"
		+ numeroTarjeta.substring(numeroTarjeta.length() - 4));
    }
}
