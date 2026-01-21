package com.example.spring01.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.spring01.entities.Permission;
import com.example.spring01.entities.PermissionType;
import com.example.spring01.entities.User;


@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long>{

	Permission findByPermissionType(PermissionType permissionType);

}
