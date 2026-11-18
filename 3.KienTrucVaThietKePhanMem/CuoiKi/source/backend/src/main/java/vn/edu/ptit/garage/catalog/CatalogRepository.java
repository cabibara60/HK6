package vn.edu.ptit.garage.catalog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.ptit.garage.common.ApiException;

@Repository
public class CatalogRepository {
    private final JdbcTemplate jdbc;
    public CatalogRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    private static ServiceItem map(ResultSet rs,int row) throws SQLException {
        return new ServiceItem(rs.getLong("id"),rs.getString("name"),rs.getString("description"),rs.getBigDecimal("price"),rs.getInt("duration_minutes"),rs.getBoolean("active"));
    }
    public List<ServiceItem> list(boolean includeInactive) {
        return jdbc.query("SELECT * FROM service_item"+(includeInactive?"":" WHERE active=TRUE")+" ORDER BY id",CatalogRepository::map);
    }
    public List<ServiceItem> selected(List<Long> ids) {
        if(ids==null || ids.isEmpty() || ids.size()>10 || ids.stream().distinct().count()!=ids.size())
            throw ApiException.rule("INVALID_SERVICES","Chọn từ 1 đến 10 dịch vụ khác nhau.");
        var found=jdbc.query("SELECT * FROM service_item WHERE active=TRUE AND id IN ("+String.join(",",Collections.nCopies(ids.size(),"?"))+") ORDER BY id",CatalogRepository::map,ids.toArray());
        if(found.size()!=ids.size()) throw ApiException.rule("INVALID_SERVICES","Có dịch vụ không tồn tại hoặc đã ngừng nhận.");
        return found;
    }
    public ServiceItem save(Long id,CatalogController.ServiceInput dto) {
        if(dto.durationMinutes()%30!=0) throw ApiException.rule("INVALID_DURATION","Thời lượng phải là bội số của 30 phút.");
        if(id==null) {
            var key=new org.springframework.jdbc.support.GeneratedKeyHolder();
            jdbc.update(connection->{var ps=connection.prepareStatement("INSERT INTO service_item(name,description,price,duration_minutes,active) VALUES (?,?,?,?,?)",new String[]{"id"});
                ps.setString(1,dto.name().trim());ps.setString(2,dto.description());ps.setBigDecimal(3,dto.price());ps.setInt(4,dto.durationMinutes());ps.setBoolean(5,dto.active());return ps;},key);
            id=key.getKey().longValue();
        } else if(jdbc.update("UPDATE service_item SET name=?,description=?,price=?,duration_minutes=?,active=? WHERE id=?",dto.name().trim(),dto.description(),dto.price(),dto.durationMinutes(),dto.active(),id)==0) throw ApiException.notFound();
        return jdbc.query("SELECT * FROM service_item WHERE id=?",CatalogRepository::map,id).getFirst();
    }
    public record Bay(long id,String name,boolean active) {}
    public List<Bay> bays(boolean all) { return jdbc.query("SELECT * FROM bay"+(all?"":" WHERE active=TRUE")+" ORDER BY id",(r,n)->new Bay(r.getLong("id"),r.getString("name"),r.getBoolean("active"))); }
    public void updateBay(long id,String name,boolean active) {
        if(jdbc.update("UPDATE bay SET name=?,active=? WHERE id=?",name.trim(),active,id)==0) throw ApiException.notFound();
    }
}
