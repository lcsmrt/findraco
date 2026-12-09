package com.lcs.findraco.user.repository;

import com.lcs.findraco.user.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    /**
     * The local row of an account user, under the account's id; does nothing when it exists already (two first
     * sign-ins at once). Answers how many rows it inserted.
     */
    @Modifying
    @Query(
            value = "INSERT INTO users (id, email, name) VALUES (:id, :email, :name) ON CONFLICT (id) DO NOTHING",
            nativeQuery = true)
    int insertAccountUser(@Param("id") long id, @Param("email") String email, @Param("name") String name);
}
