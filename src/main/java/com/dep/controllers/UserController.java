package com.dep.controllers;
import java.util.Optional;
import com.dep.entities.User;
import com.dep.services.UserService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;

@Controller("/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@Get("/{id}")
	public HttpResponse<User> getUserById(Long id) {
		Optional<User> userOptional = userService.findById(id);
		if (userOptional.isPresent()) {
			return HttpResponse.ok(userOptional.get());
		} else {
			return HttpResponse.notFound();
		}
	}

}
