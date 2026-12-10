package com.lifelink.model;

import com.lifelink.exception.DonorNotEligibleException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * A BASIC, NON-DIAGNOSTIC pre-screening questionnaire.
 *
 * It only helps people decide whether to register now. Individual answers are NOT
 * stored (to avoid keeping health data) — only the overall result and date.
 * Final eligibility is always determined by qualified medical professionals at the
 * blood bank.
 */
public class EligibilityQuestionnaire {

    /** One yes/no question and the answer that allows registration. */
    public static final class Question {
        private final String text;
        private final boolean expectedAnswer;
        private final String failReason;

        public Question(String text, boolean expectedAnswer, String failReason) {
            this.text = text;
            this.expectedAnswer = expectedAnswer;
            this.failReason = failReason;
        }

        public String getText() { return text; }
        public boolean getExpectedAnswer() { return expectedAnswer; }
        public String getFailReason() { return failReason; }
    }

    public static final String DISCLAIMER =
            "This questionnaire is a basic preliminary check only. It is not a medical assessment. "
            + "Final eligibility is determined by qualified medical professionals at the blood bank "
            + "before every donation.";

    private static final List<Question> QUESTIONS = Collections.unmodifiableList(Arrays.asList(
            new Question("Do you weigh at least 50 kg?", true,
                    "Donors generally need to weigh at least 50 kg."),
            new Question("Are you feeling healthy and well today?", true,
                    "You should feel well on the day you register and donate."),
            new Question("Have you donated blood in the last 3 months?", false,
                    "A gap is required between whole-blood donations."),
            new Question("Have you had a tattoo, piercing or surgery in the last 6 months?", false,
                    "Recent tattoos, piercings or surgery usually require a waiting period."),
            new Question("Are you currently taking antibiotics or being treated for an infection?", false,
                    "Please wait until your treatment is finished and you have recovered."),
            new Question("Are you pregnant, or have you given birth in the last 6 months?", false,
                    "Pregnancy and the months after childbirth require a waiting period."),
            new Question("Has a doctor ever advised you not to donate blood?", false,
                    "Please follow your doctor's advice and consult the blood bank.")
    ));

    public static List<Question> getQuestions() {
        return QUESTIONS;
    }

    /**
     * Evaluates the answers. answers[i] corresponds to getQuestions().get(i).
     *
     * @throws DonorNotEligibleException listing every reason that failed
     */
    public static void evaluate(boolean[] answers, int age) throws DonorNotEligibleException {
        List<String> reasons = new ArrayList<>();
        if (age < Donor.MIN_AGE || age > Donor.MAX_AGE) {
            reasons.add("Donors are generally between " + Donor.MIN_AGE + " and " + Donor.MAX_AGE + " years old.");
        }
        if (answers == null || answers.length != QUESTIONS.size()) {
            reasons.add("Please answer every screening question.");
        } else {
            for (int i = 0; i < QUESTIONS.size(); i++) {
                if (answers[i] != QUESTIONS.get(i).getExpectedAnswer()) {
                    reasons.add(QUESTIONS.get(i).getFailReason());
                }
            }
        }
        if (!reasons.isEmpty()) {
            throw new DonorNotEligibleException(reasons);
        }
    }
}
