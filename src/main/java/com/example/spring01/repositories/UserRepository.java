package com.example.spring01.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.spring01.entities.User;


@Repository
public interface UserRepository extends JpaRepository<User, Long>{

	User findByEmail(String email);

    User findByUsername(String username);
    
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByUsernameAndIdNot(String username, Long id);


}
