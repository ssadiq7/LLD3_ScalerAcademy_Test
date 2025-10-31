package com.example.scaler.services;

import com.example.scaler.exceptions.InvalidExamException;
import com.example.scaler.exceptions.InvalidLearnerException;
import com.example.scaler.models.*;
import com.example.scaler.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MCQExamServiceImpl implements MCQExamService {

    private final LearnerRepository learnerRepository;
    private final LearnerExamRepository learnerExamRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final LearnerQuestionResponseRepository learnerQuestionResponseRepository;

    @Autowired
    public MCQExamServiceImpl(LearnerRepository learnerRepository, LearnerExamRepository learnerExamRepository, ExamRepository examRepository, QuestionRepository questionRepository, OptionRepository optionRepository, LearnerQuestionResponseRepository learnerQuestionResponseRepository) {
        this.learnerRepository = learnerRepository;
        this.learnerExamRepository = learnerExamRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.learnerQuestionResponseRepository = learnerQuestionResponseRepository;
    }

    @Override
    public LearnerExam startExam(Long learnerId, Long examId) throws InvalidLearnerException, InvalidExamException {

        /*1. Start an exam:
        We will get learner id and exam id as input.
        We need to create a new entry in the learner_exams table (LearnerExam entity). Set the status as STARTED and capture the start time.
        If the learner has already started the exam, then we should not allow them to start the exam again.
        If the learner has already submitted the exam, then we should not allow them to start the exam again.
        If an entry is already present in the learner_exams table for the given learner and exam, then we should not allow them to start the exam again.
        Return the learner exam object in response.*/

        // Sanity checks
        // Validate that the learner is a valid learner
        Optional<Learner> learnerOptional = learnerRepository.findById(learnerId);
        if(learnerOptional.isEmpty()) {
            throw new InvalidLearnerException("Learner not found");
        }

        // Validate that the exam is a valid exam
        Optional<Exam> examOptional = examRepository.findById(examId);
        if(examOptional.isEmpty()) {
            throw new InvalidExamException("Exam not found");
        }

        // Validate that the learner is not already present in the learner_exams table
        Optional<LearnerExam> learnerExamOptional = learnerExamRepository.findByLearnerIdAndExamId(learnerId, examId);
        if(learnerExamOptional.isPresent()) {
//            return learnerExamOptional.get(); // because of this, 1 test case failed: TestMCQExamController.testStartExam_ExamAlreadyStarted:167 Response status should be failure ==> expected: <FAILURE> but was: <SUCCESS>
            throw new InvalidExamException("Exam already started");
        }

        LearnerExam learnerExam = new LearnerExam();
        learnerExam.setLearner(learnerOptional.get());
        learnerExam.setExam(examOptional.get());
        learnerExam.setStartedAt(new Date());
        learnerExam.setStatus(ExamStatus.STARTED);
        learnerExam = learnerExamRepository.save(learnerExam);

        return learnerExam;

    }

    @Override
    public LearnerExam submitExam(Long learnerId, Long examId) throws InvalidLearnerException, InvalidExamException {

        /*3. Submit an exam
        We will get learner id and exam id as input.
        We need to update the entry in the learner_exams table (LearnerExam entity). Set the status as SUBMITTED and capture the end time.
        We should only allow the learner to submit the exam if they have started the exam, else we should throw an error.
        A learner can leave few questions unanswered and submit the exam.
        We need to calculate the score of the learner and store it in the learner_exams table.
        We can assume that each question will have its own score. If a learner answers a question correctly, then they will get the full score of that question. If a learner answers a question incorrectly or leaves the question, then they will get 0 score for that question.
        We can assume for now that there is no cap on the duration of the exam.
        Return the learner exam object in response.*/

        Learner learner = learnerRepository.findById(learnerId).orElseThrow(() -> new InvalidLearnerException("Learner not found"));

        LearnerExam learnerExam = learnerExamRepository.findByLearnerIdAndExamId(learnerId, examId).orElseThrow(() -> new InvalidExamException("Exam not found"));

        if(learnerExam.getStatus().equals(ExamStatus.STARTED)) {

            List<Question> questions = questionRepository.findAllByExamId(examId);
            if(questions.isEmpty()) {
                throw new InvalidExamException("Questions not found");
            }

//        List<Pair<Question, LearnerQuestionResponse>> questionAndAnswerPair = new ArrayList<>();

            Map<Question, LearnerQuestionResponse> questionAndAnswerMap = new HashMap<>();
            for(Question question : questions) {
                Optional<LearnerQuestionResponse> learnerQuestionResponseOptional = learnerQuestionResponseRepository.findByLearnerIdAndQuestionId(learnerId, question.getId());
                if(learnerQuestionResponseOptional.isPresent()) {
                    questionAndAnswerMap.put(question, learnerQuestionResponseOptional.get());
//                questionAndAnswerPair.add(Pair.of(question, learnerQuestionResponseOptional.get()));
                }
            }

            // Calculate the score of the learner and set it
            int scoreObtained = 0;

            for(Map.Entry<Question, LearnerQuestionResponse> entry : questionAndAnswerMap.entrySet()) {
                Question question = entry.getKey();
                LearnerQuestionResponse learnerQuestionResponse = entry.getValue();
                if(question.getCorrectOption().getText().equalsIgnoreCase(learnerQuestionResponse.getOption().getText())) {
                    scoreObtained = scoreObtained + question.getScore();
                }
            }
//            questionAndAnswerPair.forEach();
            learnerExam.setScoreObtained(scoreObtained);

            learnerExam.setStatus(ExamStatus.ENDED);
            learnerExam.setEndedAt(new Date());

        }
        else {
            throw new InvalidExamException("Exam already submitted");
        }

        return learnerExamRepository.save(learnerExam);

    }

    @Override
    public LearnerQuestionResponse answerQuestion(Long learnerId, Long questionId, Long optionId) throws InvalidLearnerException, InvalidExamException {

        /*2. Answer questions
        We will get learner id, question id and the option id as input.
        We need to create a new entry in the learner_question_responses table (LearnerQuestionResponse entity).
        We should only capture the answer if the learner has started the exam, else we should throw an error.
        We can assume that each question will have multiple options, but only one option will be correct.
        A learner can update their answer as many times as they want before submitting the exam.*/

        // Sanity checks
        // Validate that the learner is a valid learner
        Optional<Learner> learnerOptional = learnerRepository.findById(learnerId);
        if(learnerOptional.isEmpty()) {
            throw new InvalidLearnerException("Learner not found");
        }

        // Validate the supplied questionId
        Optional<Question> questionOptional = questionRepository.findById(questionId);
        if(questionOptional.isEmpty()) {
            throw new InvalidExamException("Question not found");
        }
        Question question = questionOptional.get();
        // Find the LearnerExam using the examId from the Question object
        Optional<LearnerExam> learnerExamOptional = learnerExamRepository.findByLearnerIdAndExamId(learnerId, question.getExam().getId());
        if(learnerExamOptional.isEmpty()) {
            throw new InvalidExamException("Exam not found");
        }
        LearnerExam learnerExam = learnerExamOptional.get();

        // Finally, extract the Option object
        Optional<Option> optionOptional = optionRepository.findById(optionId);
        if(optionOptional.isEmpty()) {
            throw new InvalidExamException("Option not found");
        }
        Option option = optionOptional.get();

        // Validate that the learner has already started the exam
        if(learnerExam.getStartedAt().before(new Date()) && learnerExam.getEndedAt() == null && learnerExam.getStatus().equals(ExamStatus.STARTED)) {
            LearnerQuestionResponse learnerQuestionResponse = new LearnerQuestionResponse();
            learnerQuestionResponse.setQuestion(question);
            learnerQuestionResponse.setLearner(learnerOptional.get());
            learnerQuestionResponse.setOption(option);
            return learnerQuestionResponseRepository.save(learnerQuestionResponse);
        }
        else {
            throw new InvalidExamException("The learner has not started the exam yet");
        }

    }

}
