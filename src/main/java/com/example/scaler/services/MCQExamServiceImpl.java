package com.example.scaler.services;

import com.example.scaler.exceptions.InvalidExamException;
import com.example.scaler.exceptions.InvalidLearnerException;
import com.example.scaler.models.LearnerExam;
import com.example.scaler.models.LearnerQuestionResponse;
import org.springframework.stereotype.Service;

@Service
public class MCQExamServiceImpl implements MCQExamService {

    @Override
    public LearnerExam startExam(Long learnerId, Long examId) throws InvalidLearnerException, InvalidExamException {

        return null;

    }

    @Override
    public LearnerExam submitExam(Long learnerId, Long examId) throws InvalidLearnerException, InvalidExamException {

        return null;

    }

    @Override
    public LearnerQuestionResponse answerQuestion(Long learnerId, Long questionId, Long optionId) throws InvalidLearnerException, InvalidExamException {

        return null;

    }

}
