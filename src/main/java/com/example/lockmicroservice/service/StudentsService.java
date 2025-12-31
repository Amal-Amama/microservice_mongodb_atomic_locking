package com.example.lockmicroservice.service;

import com.example.lockmicroservice.model.JobLock;
import com.example.lockmicroservice.model.Student;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentsService {
    private final MongoTemplate mongoTemplate;
    private final String instanceId= UUID.randomUUID().toString();

   // @Scheduled(fixedDelay = 5000)
    public void processAllStudents(){
        //acquire lock
        Query query = new Query(Criteria.where("_id").is("process_students")
                .and("status").is("FREE"));
        Update update = new Update().set("status", "LOCKED")
                .set("lockedBy", instanceId);
        //JobLock lock=mongoTemplate.findAndModify(query,update,JobLock.class);
        JobLock lock = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                JobLock.class
        );

        if(lock==null){
            // Could not acquire lock → another instance is processing
            System.out.println(instanceId+" could not acquire lock,skipping.");
            return;
        }
        System.out.println(instanceId+" acquired lock!");
        //get all students
//        List<Student> students=mongoTemplate.findAll(Student.class);
//        for (Student s : students) {
//            System.out.println("Processing student: " + s.getFirstname());
//            // Step 3: Simulate processing time
//            try {
//                Thread.sleep(5000);
//            } catch (InterruptedException e) {
//                e.printStackTrace(); }
//
//            // Step 4: Release lock
//            Query releaseQuery = new Query(Criteria.where("_id").is("process_students"));
//            Update releaseUpdate = new Update().set("status", "FREE").set("lockedBy", null);
//            mongoTemplate.updateFirst(releaseQuery, releaseUpdate, JobLock.class);
//
//            System.out.println(instanceId + " finished processing and released lock.");
//        }
        try {
            List<Student> students = mongoTemplate.findAll(Student.class);
            for (Student s : students) {
                System.out.println("Processing student: " + s.getFirstname());
                Thread.sleep(5000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            Query releaseQuery = new Query(Criteria.where("_id").is("process_students"));
            Update releaseUpdate = new Update()
                    .set("status", "FREE")
                    .set("lockedBy", null);

            mongoTemplate.updateFirst(releaseQuery, releaseUpdate, JobLock.class);

            System.out.println(instanceId + " released lock.");
        }

    }
}
