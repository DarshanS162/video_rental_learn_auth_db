package com.crio.rentalvdoauth.learnjwtauth.repository;

import com.crio.rentalvdoauth.learnjwtauth.entity.Rental;
import com.crio.rentalvdoauth.learnjwtauth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    @Query("SELECT COUNT(r) FROM Rental r WHERE r.user.id = :userId AND r.isActive = true")
    Long countActiveRentalsByUser(@Param("userId") Long userId);
    
    List<Rental> findByUserAndIsActiveTrue(User user);
    
    List<Rental> findByUser(User user);
}
