package vn.edu.ptit.garage.vehicle;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.ptit.garage.common.ApiException;

@Repository
public class VehicleRepository {
    private final JdbcTemplate jdbc;
    public VehicleRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    private static Vehicle map(ResultSet rs,int n) throws SQLException {
        return new Vehicle(rs.getLong("id"),rs.getLong("customer_id"),rs.getString("plate"),rs.getString("brand"),rs.getString("model"),(Integer)rs.getObject("manufacture_year"),rs.getBoolean("active"));
    }
    public List<Vehicle> list(long owner) { return jdbc.query("SELECT * FROM vehicle WHERE customer_id=? ORDER BY id DESC",VehicleRepository::map,owner); }
    public Vehicle owned(long id,long owner) {
        return jdbc.query("SELECT * FROM vehicle WHERE id=? AND customer_id=?",VehicleRepository::map,id,owner).stream().findFirst().orElseThrow(ApiException::notFound);
    }
    public Vehicle save(Long id,long owner,VehicleController.VehicleInput dto) {
        String plate=dto.plate().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]","");
        if(id==null) {
            jdbc.update("INSERT INTO vehicle(customer_id,plate,brand,model,manufacture_year) VALUES (?,?,?,?,?)",owner,plate,dto.brand().trim(),dto.model().trim(),dto.manufactureYear());
            return jdbc.query("SELECT * FROM vehicle WHERE plate=? AND customer_id=?",VehicleRepository::map,plate,owner).getFirst();
        }
        owned(id,owner);
        jdbc.update("UPDATE vehicle SET plate=?,brand=?,model=?,manufacture_year=? WHERE id=? AND customer_id=?",plate,dto.brand().trim(),dto.model().trim(),dto.manufactureYear(),id,owner);
        return owned(id,owner);
    }
}
