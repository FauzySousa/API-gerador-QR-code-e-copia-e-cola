package fauzy.dev.generatepix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GeneratepixApplication {

	public static void main(String[] args) {
        
        System.setProperty("java.awt.headless", "true");
        
        SpringApplication.run(GeneratepixApplication.class, args);
    }

}