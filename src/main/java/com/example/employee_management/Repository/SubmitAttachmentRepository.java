package com.example.employee_management.Repository;

import com.example.employee_management.Entity.SubmitAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubmitAttachmentRepository extends JpaRepository<SubmitAttachment, UUID> {

}
