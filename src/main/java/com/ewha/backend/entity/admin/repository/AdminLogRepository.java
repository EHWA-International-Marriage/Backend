package com.ewha.backend.entity.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ewha.backend.entity.admin.AdminLog;

public interface AdminLogRepository extends JpaRepository<AdminLog, Long> {
}
