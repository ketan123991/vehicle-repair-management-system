package vrms.project.Security;

import org.springframework.boot.CommandLineRunner;
import vrms.project.entity.User;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.RequiredArgsConstructor;
import vrms.project.entity.Role;
import vrms.project.respo.UserRepository;
import java.util.Optional;

@Configuration
@RequiredArgsConstructor
public class AdminInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner createAdmin() {

        return args -> {
             Optional<User> userOpt = userRepository.findByEmail("ketanraskar@gmail.com");
                
            if(userOpt.isEmpty()) {
                User user = User.builder()
                        .fullName("Ketan Raskar")
                        .email("ketanraskar@gmail.com")
                        .password(passwordEncoder.encode("Raskar@123"))
                        .address("Pune, Maharashtra")
                        .phone("9309475052")
                        .role(Role.ROLE_ADMIN)
                        .build();
                        userRepository.save(user);
                        System.out.println("Admin user created: " + user.getEmail()+"\n with password"+user.getPassword());
            }

              
            
        };
    }
}