package demo;

import com.yuanlrc.base.entity.admin.ReleaseVehicleInformation;
import com.yuanlrc.base.service.admin.ReleaseVehicleInformationService;
import com.yuanlrc.base.service.home.ReleaseVehicleInformationVo;
import java.util.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
@EntityScan("com.yuanlrc.base.entity")
@EnableJpaRepositories("com.yuanlrc.base.dao")
@Import(ReleaseVehicleInformationService.class)
@RestController
public class RentalDemo {
    private final ReleaseVehicleInformationService vehicles;
    public RentalDemo(ReleaseVehicleInformationService vehicles) { this.vehicles=vehicles; }
    public static void main(String[] args) { SpringApplication.run(RentalDemo.class,args); }

    @GetMapping("/vehicles")
    @Transactional(readOnly=true)
    public List<Map<String,Object>> search(@RequestParam(defaultValue="0") int band,
                                           @RequestParam(defaultValue="1") int sort) {
        if (band<0 || band>4 || sort<1 || sort>2) throw new IllegalArgumentException();
        ReleaseVehicleInformationVo q=new ReleaseVehicleInformationVo();
        q.setBrandList(Collections.emptyList());
        q.setRentSort(String.valueOf(sort));
        q.setEmissionSort("0");
        if(band!=0) q.setDailyRentalRate(String.valueOf(band));
        List<Map<String,Object>> rows=new ArrayList<>();
        for(ReleaseVehicleInformation car:vehicles.findListAll(q)){
            Map<String,Object> row=new LinkedHashMap<>();
            row.put("id",car.getId());
            row.put("name",car.getAutomobileInformation().getIntroduceName());
            row.put("price",car.getAutomobileInformation().getDailyRentalRate());
            row.put("stock",car.getMindmapTopiccarNumber());
            rows.add(row);
        }
        return rows;
    }
}
