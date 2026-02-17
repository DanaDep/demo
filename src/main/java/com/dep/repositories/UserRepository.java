package com.dep.repositories;
import java.util.Optional;
import com.dep.entities.User;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.repository.CrudRepository;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {

	Optional<User> findById(Long id);
}
