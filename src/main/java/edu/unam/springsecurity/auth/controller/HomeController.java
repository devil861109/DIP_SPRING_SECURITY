package edu.unam.springsecurity.auth.controller;

import edu.unam.springsecurity.auth.dto.UserInfoDTO;
import edu.unam.springsecurity.auth.dto.UserInfoRoleDTO;
import edu.unam.springsecurity.auth.exception.UserInfoNotFoundException;
import edu.unam.springsecurity.auth.service.UserInfoService;
import edu.unam.springsecurity.system.service.AdminService;
import edu.unam.springsecurity.system.service.HomeService;
import edu.unam.springsecurity.system.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.HashSet;
import java.util.Set;

@Controller
public class HomeController {
	private final HomeService homeService;
	private final UserService userService;
	private final AdminService adminService;
	private final UserInfoService userInfoService;

	// Controller Injection
	public HomeController(HomeService homeService, UserService userService, AdminService adminService, UserInfoService userInfoService) {
		this.homeService = homeService;
		this.userService = userService;
		this.adminService = adminService;
		this.userInfoService = userInfoService;
	}

	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("text", homeService.getText());
		return "index";
	}

	@GetMapping("/index")
	public String index() {
		return "redirect:/";
	}

	@GetMapping("/user")
	@PreAuthorize("hasAuthority('USER')")
	public String user(Model model) {
		model.addAttribute("text", userService.getText());
		return "user";
	}

	@GetMapping("/admin")
	@PreAuthorize("hasAuthority('ADMIN')")
	public String admin(Model model) {
		model.addAttribute("text", adminService.getText());
		return "admin";
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@PostMapping("/login_success_handler")
	public String loginSuccessHandler() {
		System.out.println("Logging user login success...");
		return "index";
	}

	@PostMapping("/login_failure_handler")
	public String loginFailureHandler() {
		System.out.println("Login failure handler....");
		return "login";
	}

	@GetMapping("/register")
	public String showRegistrationForm(Model model) {
		model.addAttribute("user", new UserInfoDTO());
		return "signup_form";
	}

	@PostMapping("/process_register")
	public String processRegister(@Valid @ModelAttribute("user") UserInfoDTO user, BindingResult errores, Model model) {
		if (errores.hasErrors()) {
			return regresar(user, model, "La contraseña debe tener entre 8 y 64 caracteres.");
		}
		// El id nunca viene del formulario: con un id existente, save() sobrescribiria a ese usuario
		user.setUseId(null);
		user.setUseIdStatus(1);
		Set<UserInfoRoleDTO> roles = new HashSet<>();
		roles.add(UserInfoRoleDTO.builder().usrId(1L).build());
		user.setUseInfoRoles(roles);
		user.setUseCreatedBy(1L);
		user.setUseModifiedBy(1L);
		try {
			userInfoService.save(user);
		} catch (UserInfoNotFoundException e) {
			return regresar(user, model, "Ese correo ya tiene una cuenta.");
		}
		return "register_success";
	}

	@GetMapping("/usuarios")
	@PreAuthorize("hasAuthority('ADMIN')")
	public String usuarios(Model model) {
		// Solo lo que muestra la pagina: el hash no sale de aqui
		model.addAttribute("usuarios", userInfoService.findAll().stream()
				.map(u -> new UsuarioDeLista(u.getUseFirstName() + " " + u.getUseLastName(), u.getUseEmail(),
						u.getUseIdStatus() == 1 ? "Activo" : "Inactivo"))
				.toList());
		return "usuarios";
	}

	public record UsuarioDeLista(String nombre, String correo, String estado) {
	}

	private String regresar(UserInfoDTO user, Model model, String mensaje) {
		user.setUsePasswd(null);
		model.addAttribute("mensaje", mensaje);
		return "signup_form";
	}
}
