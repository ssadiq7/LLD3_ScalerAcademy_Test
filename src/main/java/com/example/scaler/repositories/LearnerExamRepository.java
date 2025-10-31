package com.example.scaler.repositories;

import com.example.scaler.models.LearnerExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LearnerExamRepository extends JpaRepository<LearnerExam, Long> {

}
