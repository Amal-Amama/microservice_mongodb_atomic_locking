package com.example.lockmicroservice.service;

import com.example.lockmicroservice.model.JobLock;
import com.example.lockmicroservice.model.Student;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentsService {

    private final MongoTemplate mongoTemplate;
    private final String instanceId = UUID.randomUUID().toString();

    @PostConstruct
    public void initLock() {
        Query query = Query.query(Criteria.where("_id").is("process_students"));
        if (!mongoTemplate.exists(query, JobLock.class)) {
            mongoTemplate.save(new JobLock("process_students", null, "FREE"));
            log.info("Lock {} initialized", "process_students");
        }
    }
    @Scheduled(fixedDelay = 5000)
    public void processAllStudents() {
        // Try to acquire lock
        JobLock lock =acquireLock();

        if (lock == null) {
            log.info(instanceId + " could not acquire lock, skipping.");
            return;
        }

        System.out.println(instanceId + " acquired lock!");

        try {
            // Process all students
            List<Student> students = mongoTemplate.findAll(Student.class);
            for (Student s : students) {
                log.info("Processing student: " + s.getFirstname());
                Thread.sleep(2000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Release lock only if this instance owns it
           releaseLock();
            log.info(instanceId + " released lock.");
        }
    }
    private JobLock acquireLock(){
        Query query = Query.query(
                Criteria.where("_id").is("process_students")
                        .and("status").is("FREE")
        );
        Update update = new Update()
                .set("status", "LOCKED")
                .set("lockedBy", instanceId);

        return mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                JobLock.class
        );

    }
    private void releaseLock(){
        Query releaseQuery = new Query(Criteria.where("_id").is("process_students")
                .and("lockedBy").is(instanceId));
        Update releaseUpdate = new Update()
                .set("status", "FREE")
                .set("lockedBy",null);

        mongoTemplate.updateFirst(releaseQuery, releaseUpdate, JobLock.class);
    }
}
