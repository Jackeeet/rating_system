package com.pg.leverx.RatingSystem.repositories.user;

import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserRepository extends CrudRepository<User, UUID> {
    List<User> findAllByRole(UserRole role);

    List<User> findAllByApproved(Boolean approved);

    List<User> findAllByRoleAndApproved(UserRole role, Boolean approved);
}
