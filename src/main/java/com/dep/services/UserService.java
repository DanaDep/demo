package com.dep.services;
import java.util.Optional;
import com.dep.entities.User;
import com.dep.repositories.UserRepository;
import jakarta.inject.Singleton;

@Singleton
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public Optional<User> findById(Long id) {
		return userRepository.findById(id);
	}
}
