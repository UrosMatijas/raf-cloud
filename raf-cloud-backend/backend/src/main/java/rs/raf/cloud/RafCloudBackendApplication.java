package rs.raf.cloud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
public class RafCloudBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(RafCloudBackendApplication.class, args);
    }
}