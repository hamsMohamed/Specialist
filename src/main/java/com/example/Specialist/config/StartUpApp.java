package com.example.Specialist.config;

import com.example.Specialist.entity.RoleModel;
import com.example.Specialist.entity.User;
import com.example.Specialist.service.RoleService;
import com.example.Specialist.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StartUpApp implements CommandLineRunner {
    private final UserService userService;

    private final RoleService roleService;

    @Override
    public void run(String... args) throws Exception {


        if (roleService.findAll().isEmpty()) {
            roleService.save(new RoleModel(null, "admin"));
            roleService.save(new RoleModel(null, "user"));
        }


        if (userService.findAll().isEmpty()) {

//            RoleModel roleModel=new RoleModel(null, "admin",null);
//            RoleModel roleModel1=new RoleModel(null, "user",null);
//            --------------------------------------------------------------------------

            List<RoleModel> adminRoles = new ArrayList<>();
//            RoleModel roleModel=roleService.findByName("admin");
//            System.out.println(roleModel.toString());

            adminRoles.add(roleService.findByName("admin"));
//            adminRoles.add(roleModel);

            List<RoleModel> userRoles = new ArrayList<>();
            userRoles.add(roleService.findByName("user"));
//            userRoles.add(roleModel1);

            userService.save(new User(null, "eslam_daghash","daghash.eslam@gmail.com", "E130890Dcoach", "01012158963", "Eslam Daghash", adminRoles,true,true,true,true));

//
        }

    }
}
