package vrms.project.service;



import vrms.project.ApiResponse.*;
import vrms.project.Dto.*;
import vrms.project.entity.*;
import vrms.project.Security.*;
import vrms.project.respo.*;
import vrms.project.Exception.*;

import lombok.RequiredArgsConstructor;



import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Service
// @RequiredArgsConstructor
// public class AuthServiceImpl implements AuthService {

//     private final UserRepository userRepository;
//     private final PasswordEncoder passwordEncoder;
//     private final JwtUtil jwtUtil;
//     private final AuthenticationManager authenticationManager;
//     private final UserDetailsService userDetailsService;

//     @Override
//     @Transactional
//     public AuthResponse register(RegisterRequest request) {
//         if (userRepository.existsByEmail(request.getEmail())) {
//             throw new BadRequestException("Email already registered: " + request.getEmail());
//         }
//         if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
//             throw new BadRequestException("Phone number already registered");
//         }

//         User user = User.builder()
//                 .fullName(request.getFullName())
//                 .email(request.getEmail())
//                 .password(passwordEncoder.encode(request.getPassword()))
//                 .phone(request.getPhone())
//                 .address(request.getAddress())
//                 .role(Role.ROLE_CUSTOMER)
//                 .active(true)
//                 .build();

//         userRepository.save(user);

//         UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
//         String token = jwtUtil.generateToken(userDetails);

//         return AuthResponse.builder()
//                 .accessToken(token)
//                 .userId(user.getId())
//                 .fullName(user.getFullName())
//                 .email(user.getEmail())
//                 .role(user.getRole())
//                 .build();
//     }

//     @Override
//     public AuthResponse login(LoginRequest request) {
//         try {
//             authenticationManager.authenticate(
//                     new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
//             );
//         } catch (BadCredentialsException e) {
//             throw new BadRequestException("Invalid email or password");
//         } catch (DisabledException e) {
//             throw new BadRequestException("Account is blocked. Contact support.");
//         }

//         User user = userRepository.findByEmail(request.getEmail())
//                 .orElseThrow(() -> new BadRequestException("User not found"));

//         UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
//         String token = jwtUtil.generateToken(userDetails);

//         return AuthResponse.builder()
//                 .accessToken(token)
//                 .userId(user.getId())
//                 .fullName(user.getFullName())
//                 .email(user.getEmail())
//                 .role(user.getRole())
//                 .build();
//     }
// }

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository     userRepository;

    private final PasswordEncoder    passwordEncoder;
    private final JwtUtil            jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService    userDetailsService;
   

    // ─────────────────────────────────────────────────────────────────
    // REGISTER
    // ─────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {


        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered: " + request.getEmail());
        }
        if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
            throw new BadRequestException("Phone number is already registered.");
        }

        // 3. Create User (all roles share the users table)
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .active(true)
                .emailVerified(false)
                .build();

        userRepository.save(user);

     
        // 5. Generate JWT and return
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return AuthResponse.builder()
                .accessToken(token)
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    // ─────────────────────────────────────────────────────────────────
    // LOGIN
    // ─────────────────────────────────────────────────────────────────
    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new BadRequestException("Invalid email or password.");
        } catch (DisabledException e) {
            throw new BadRequestException("Your account has been blocked. Please contact support.");
        } catch (LockedException e) {
            throw new BadRequestException("Your account is locked. Please contact support.");
        }

        
    
             User user = userRepository.findByEmail(request.getEmail())
                 .orElseThrow(() -> new BadRequestException("User not found"));

            UserDetails userDetails =userDetailsService.loadUserByUsername(user.getEmail());

            String token = jwtUtil.generateToken(userDetails);

            return AuthResponse.builder()
                    .accessToken(token)
                    .userId(user.getId())
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .build();
        }
          
    }
                            

                
