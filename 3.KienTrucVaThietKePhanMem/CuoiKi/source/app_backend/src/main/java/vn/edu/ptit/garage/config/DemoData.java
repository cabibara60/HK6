package vn.edu.ptit.garage.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component @ConditionalOnProperty(name="app.demo-data",havingValue="true")
public class DemoData implements ApplicationRunner {
    private final JdbcTemplate jdbc;private final PasswordEncoder encoder;private final String password;
    public DemoData(JdbcTemplate jdbc,PasswordEncoder encoder,@Value("${app.demo-password}") String password) { this.jdbc=jdbc;this.encoder=encoder;this.password=password; }
    @Override @Transactional public void run(ApplicationArguments args) {
        if(jdbc.queryForObject("SELECT COUNT(*) FROM app_user",Integer.class)>0) return;
        if(password.length()<10) throw new IllegalStateException("DEMO_PASSWORD must contain at least 10 characters");
        String hash=encoder.encode(password);
        String[][] accounts={{"Quản trị gara","admin@garage.test","ADMIN"},{"Lễ tân","reception@garage.test","RECEPTIONIST"},{"Kỹ thuật viên","tech@garage.test","TECHNICIAN"},{"Nguyễn Đức Anh","customer@garage.test","CUSTOMER"},{"Khách hàng thứ hai","customer2@garage.test","CUSTOMER"}};
        for(var a:accounts) jdbc.update("INSERT INTO app_user(full_name,email,phone,password_hash,role) VALUES (?,?,?,?,?)",a[0],a[1],"0900000000",hash,a[2]);
        for(int i=1;i<=4;i++) jdbc.update("INSERT INTO bay(name) VALUES (?)","Khoang "+i);
        jdbc.update("INSERT INTO service_item(name,description,price,duration_minutes) VALUES (?,?,?,?)","Kiểm tra tổng quát","Kiểm tra ban đầu để xác định tình trạng xe.",150000,30);
        jdbc.update("INSERT INTO service_item(name,description,price,duration_minutes) VALUES (?,?,?,?)","Thay dầu động cơ","Thay dầu và kiểm tra mức dầu theo quy trình.",400000,30);
        jdbc.update("INSERT INTO service_item(name,description,price,duration_minutes) VALUES (?,?,?,?)","Kiểm tra hệ thống phanh","Kiểm tra má phanh, dầu phanh và vận hành.",250000,30);
        jdbc.update("INSERT INTO service_item(name,description,price,duration_minutes) VALUES (?,?,?,?)","Bảo dưỡng định kỳ","Kiểm tra và bảo dưỡng các hạng mục cơ bản.",800000,90);
        jdbc.update("INSERT INTO service_item(name,description,price,duration_minutes) VALUES (?,?,?,?)","Kiểm tra điều hòa","Kiểm tra khả năng làm lạnh và vệ sinh lọc gió.",350000,60);
        Long owner=jdbc.queryForObject("SELECT id FROM app_user WHERE email='customer@garage.test'",Long.class);
        Long other=jdbc.queryForObject("SELECT id FROM app_user WHERE email='customer2@garage.test'",Long.class);
        jdbc.update("INSERT INTO vehicle(customer_id,plate,brand,model,manufacture_year) VALUES (?,?,?,?,?)",owner,"30A12345","Toyota","Vios",2022);
        jdbc.update("INSERT INTO vehicle(customer_id,plate,brand,model,manufacture_year) VALUES (?,?,?,?,?)",other,"30G67890","Honda","City",2023);
    }
}
