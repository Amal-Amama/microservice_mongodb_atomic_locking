package com.example.lockmicroservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "job_locks")
public class JobLock {
    @Id
    private String id; // e.g., "process_students"
    private String lockedBy; // instanceId
    private String status; // FREE | LOCKED
}
