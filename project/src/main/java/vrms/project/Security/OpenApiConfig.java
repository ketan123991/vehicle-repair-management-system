package vrms.project.Security;


import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title       = "Vehicle Service Management API",
                version     = "1.0",
                description = "Complete backend for Customer Dashboard + Admin Dashboard",
                contact     = @Contact(name = "AutoCare", email = "support@autocare.in")
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local Server")
)
@SecurityScheme(
        name         = "bearerAuth",
        type         = SecuritySchemeType.HTTP,
        scheme       = "bearer",
        bearerFormat = "JWT",
        description  = "Paste your JWT token here (without 'Bearer ' prefix)"
)
public class OpenApiConfig {
}