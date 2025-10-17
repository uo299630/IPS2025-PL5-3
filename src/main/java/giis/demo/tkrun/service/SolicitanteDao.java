package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.util.Database;

public class SolicitanteDao {

	Database db = new Database();

	public SolicitanteDto findByDni(String dni) {
		String sql = "SELECT * from Solicitantes WHERE dniSolicitantes = ? AND estado = 'activo'";
		try (Connection cn = db.getConnection(); 
			 PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, dni);
			try(ResultSet rs = ps.executeQuery()){
				if(rs.next()) {
					return mapSolicitante(rs);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	private SolicitanteDto mapSolicitante(ResultSet rs) throws SQLException{
		boolean tieneTarjeta = rs.getInt("tieneTarjeta") == 1;
		return new SolicitanteDto(
                rs.getString("dniSolicitantes"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                tieneTarjeta,
                rs.getString("estado")
        );
	}
}