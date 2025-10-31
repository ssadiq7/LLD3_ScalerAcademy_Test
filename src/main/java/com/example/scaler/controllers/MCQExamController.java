package com.example.scaler.controllers;

import com.example.scaler.dtos.*;
import com.example.scaler.services.MCQExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class MCQExamController {

    private final MCQExamService mcqExamService;

    @Autowired
    public MCQExamController(MCQExamService mcqExamService) {
        this.mcqExamService = mcqExamService;
    }

    public StartExamResponseDto startExam(StartExamRequestDto requestDto) {

        StartExamResponseDto responseDto = new StartExamResponseDto();

        try {
            responseDto.setLearnerExam(mcqExamService.startExam(requestDto.getLearnerId(), requestDto.getExamId()));
            responseDto.setResponseStatus(ResponseStatus.SUCCESS);
        } catch (Exception e) {
            System.out.println("Exception in startExam method of MCQExamController. Message => " + e.getMessage());
            responseDto.setResponseStatus(ResponseStatus.FAILURE);
        }

        return responseDto;

    }

    public SubmitExamResponseDto submitExam(SubmitExamRequestDto requestDto) {

        SubmitExamResponseDto responseDto = new SubmitExamResponseDto();

        try {
            responseDto.setLearnerExam(mcqExamService.submitExam(requestDto.getLearnerId(), requestDto.getExamId()));
            responseDto.setResponseStatus(ResponseStatus.SUCCESS);
        } catch (Exception e) {
            System.out.println("Exception in submitExam method of MCQExamController. Message => " + e.getMessage());
            responseDto.setResponseStatus(ResponseStatus.FAILURE);
        }

        return responseDto;

    }

    public AnswerQuestionResponseDto answerQuestion(AnswerQuestionRequestDto requestDto) {

        AnswerQuestionResponseDto responseDto = new AnswerQuestionResponseDto();

        try {
            responseDto.setResponse(mcqExamService.answerQuestion(requestDto.getLearnerId(), requestDto.getQuestionId(), requestDto.getOptionId()));
            responseDto.setResponseStatus(ResponseStatus.SUCCESS);
        } catch (Exception e) {
            System.out.println("Exception in answerQuestion method of MCQExamController. Message => " + e.getMessage());
            responseDto.setResponseStatus(ResponseStatus.FAILURE);
        }

        return responseDto;

    }

}
