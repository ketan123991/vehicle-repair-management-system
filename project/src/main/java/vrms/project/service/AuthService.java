package vrms.project.service;


import vrms.project.ApiResponse.*;
import vrms.project.Dto.*;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}