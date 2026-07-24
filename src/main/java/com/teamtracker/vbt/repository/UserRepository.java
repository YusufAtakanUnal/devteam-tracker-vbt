package com.teamtracker.vbt.repository;

import com.teamtracker.vbt.model.Role;
import com.teamtracker.vbt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    User findByEmail(String email);

    // Faz gecisinde ilgili role sahip ilk kullaniciyi bulmak icin
    Optional<User> findFirstByRole(Role role);

    // Faz gecisinde uygun rollerden (or. tum gelistiriciler) ilk kullaniciyi bulmak icin
    Optional<User> findFirstByRoleIn(Collection<Role> roles);
}
