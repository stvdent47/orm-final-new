package mephi.ormfinalnew.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    @Value("${server.servlet.context-path:/api}")
    private String contextPath;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(
                new Info()
                    .title("ORM Learning Platform API")
                    .version("1.0.0")
                    .description("""
                        REST API for the ORM Learning Platform - an educational platform 
                        for online courses built with Spring Boot and Hibernate.
                        
                        ## Features
                        - Course management (create, read, update, delete)
                        - User management with role-based access (Student, Teacher, Admin)
                        - Course enrollment and progress tracking
                        - Assignment submission and grading
                        - Quiz/test functionality with automatic scoring
                        - Course reviews and ratings
                        
                        ## Authentication
                        Currently, the API does not require authentication. 
                        User identification is done via user ID in requests.
                        
                        ## Error Handling
                        All errors follow a consistent response format with error codes.
                        """
                    )
                    .contact(
                        new Contact()
                            .name("ORM Learning Platform Team")
                            .email("support@example.com")
                    )
                    .license(
                        new License()
                            .name("MIT License")
                            .url("https://opensource.org/licenses/MIT")
                    )
            )
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080" + contextPath)
                    .description("Local Development Server")
            ));
    }
}
