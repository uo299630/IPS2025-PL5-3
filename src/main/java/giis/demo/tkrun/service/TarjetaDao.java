package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import giis.demo.util.Database;

public class TarjetaDao {

	private Database db = new Database();
	
	public void guardarTarjeta(String dniSolicitante, String numero, String fecha, int cvv, String titular) {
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
}
