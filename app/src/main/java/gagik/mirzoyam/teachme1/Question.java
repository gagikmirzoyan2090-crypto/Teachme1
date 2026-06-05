package gagik.mirzoyam.teachme1;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Question {

    private final String questionText;
    private final String[] options;
    private int correctAnswerIndex;
    private final String explanation;

    public Question(String questionText, String[] options, int correctAnswerIndex, String explanation) {
        this.questionText = questionText;
        this.options = options;
        this.correctAnswerIndex = correctAnswerIndex;
        this.explanation = explanation;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String[] getOptions() {
        return options;
    }

    public int getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    public String getCorrectAnswer() {
        return options[correctAnswerIndex];
    }

    public String getExplanation() {
        return explanation;
    }

    public void shuffleOptions() {
        List<String> list = new ArrayList<>();
        Collections.addAll(list, options);

        String correctAnswer = options[correctAnswerIndex];

        Collections.shuffle(list);

        for (int i = 0; i < list.size(); i++) {
            options[i] = list.get(i);
            if (options[i].equals(correctAnswer)) {
                correctAnswerIndex = i;
            }
        }
    }
}