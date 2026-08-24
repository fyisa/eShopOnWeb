package com.eshop.mall.repo;

import com.eshop.mall.domain.Address;
import com.eshop.mall.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUserOrderByDefaultAddressDescIdDesc(User user);
    Optional<Address> findByIdAndUser(Long id, User user);
    Optional<Address> findFirstByUserAndDefaultAddressTrue(User user);
}
