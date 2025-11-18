package com.pg.leverx.RatingSystem.repositories.user;

import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    List<User> findAllByRole(UserRole role);

    List<User> findAllByApproved(Boolean approved);

    List<User> findAllByRoleAndApproved(UserRole role, Boolean approved);

    @Query("""
                    SELECT s as seller, COALESCE(AVG(c.rating), 0.0) as rating, COUNT(c.id) as commentCount 
                    FROM User s LEFT JOIN s.receivedComments c ON c.approved
                    WHERE s.id = :userId AND s.role = UserRole.SELLER AND s.approved
                    GROUP BY s
            """)
    Tuple getSellerRating(UUID userId);

    @Query("""
                    SELECT s as seller, COALESCE(AVG(c.rating), 0.0) as rating, COUNT(c.id) as commentCount 
                    FROM User s LEFT JOIN s.receivedComments c ON c.approved
                    WHERE s.role = UserRole.SELLER AND s.approved  
                    GROUP BY s
            """)
    List<Tuple> getSellersRatings(Pageable pageable);
}
