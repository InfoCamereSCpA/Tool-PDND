package it.infocamere.sisu.inpd.lib;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class InpdLibApplication {

    public static void main(String[] args) {
        SpringApplication.run(InpdLibApplication.class, args);
    }
    // --
}
