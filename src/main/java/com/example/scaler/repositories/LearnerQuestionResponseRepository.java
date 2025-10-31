package com.example.scaler.repositories;

import com.example.scaler.models.LearnerQuestionResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LearnerQuestionResponseRepository extends JpaRepository<LearnerQuestionResponse, Long> {


}
