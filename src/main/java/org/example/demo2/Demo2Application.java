package org.example.demo2;

import org.example.demo2.constant.Constants;
import org.example.demo2.model.entity.Role;
import org.example.demo2.repository.RoleRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Demo2Application implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;


    public static void main(String[] args) {
        SpringApplication.run(Demo2Application.class, args);
    }

    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }

    @Override
    public void run(String... args) throws Exception {
//        Role adminRole = new Role(Constants.ADMIN_USER, "ADMIN_USER");
//        roleRepository.save(adminRole);
//
//        Role userRole = new Role(Constants.NORMAL_USER, "NORMAL_USER");
//        roleRepository.save(userRole);
   }
}
