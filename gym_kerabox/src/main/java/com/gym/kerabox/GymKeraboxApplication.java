package com.gym.kerabox;

import java.awt.Frame;
import java.util.Optional;

import org.bytedeco.javacv.CanvasFrame;
import org.bytedeco.javacv.OpenCVFrameGrabber;
import org.springframework.boot.CommandLineRunner;
/**
 * UserController class for managing users.
 *
 * @author Kundan Kumar
 * @version 1.0
 * @since 2026-03-17
 */
/*Developer : Kundan Kumar
 * date : 14-12-2025
 * Project - Gym Management
 * 
 * 
 * */
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

import com.gym.kerabox.auth.entity.Role;
import com.gym.kerabox.auth.entity.User;
import com.gym.kerabox.auth.reposistory.UserRepository;
import com.gym.kerabox.auth.service.AuthenticationService;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@SpringBootApplication
@OpenAPIDefinition(security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class GymKeraboxApplication {

	public static void main(String[] args) {
		
		SpringApplication.run(GymKeraboxApplication.class, args);
		
	}

	@Bean
	public RestTemplate getRestTemplate() {
		return new RestTemplate();
	}

	@Bean
	CommandLineRunner initData(UserRepository userRepository, AuthenticationService authSer) {
		return args -> {

//		for super admin creation----
//			getCameraAccess();
			Optional<User> byEmail = userRepository.findByEmail("superadmin@gmail.com");
			if (!byEmail.isPresent()) {
				User user = new User();
				user.setFirstName("super");
				user.setLastName("admin");
				user.setEmail("superadmin@gmail.com");
				String password = "admin";
				String encrtpassword = authSer.passwordEncode(password);
				user.setPassword(encrtpassword);
				user.setRole(Role.SUPERADMIN);
				userRepository.save(user);
				System.out.println("super admin created ");
			} else {
				System.out.println("super admin already existed");
			}

				System.out.println("UI Url :"+"http://localhost:8889/swagger-ui/index.html#/");
		};
	}
	
	public static void getCameraAccess()throws Exception  {
		System.out.println("camera accessing ...................");
		OpenCVFrameGrabber grabber = new OpenCVFrameGrabber(0);
        grabber.start();

        // Create a window to display the video feed
        CanvasFrame canvas = new CanvasFrame("Webcam Feed", CanvasFrame.getDefaultGamma() / grabber.getGamma());
        canvas.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);

        // Continuously grab and display frames
        while (canvas.isVisible()) {
            org.bytedeco.javacv.Frame frame = grabber.grab();
            if (frame != null) {
                canvas.showImage(frame);
            }
        }

        // Release camera resources
        grabber.stop();
        canvas.dispose();
	}
}