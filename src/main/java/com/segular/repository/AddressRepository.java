package com.segular.repository;

import com.segular.entities.core.Address;
import com.segular.entities.core.User;
import com.segular.entities.core.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUserId(Long userId);
    Optional<Address> findByIdAndUserId(Long id, Long userId);
    List<Address> findByUserIdAndPrimaryTrue(Long userId);
    List<Address> findByUserIdAndShippingAddressTrue(Long userId);
    List<Address> findByUserIdAndBillingAddressTrue(Long userId);

    @Query("SELECT a FROM Address a WHERE a.user.id = :userId AND a.primary = true")
    Optional<Address> findPrimaryAddressByUserId(@Param("userId") Long userId);
}

