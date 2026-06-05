package gagik.mirzoyam.teachme1;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SeventhGradeTestActivity extends BaseActivity {

    private TextView tvQuestion, tvQuestionNumber, tvTimer;
    private Button btnOption1, btnOption2, btnOption3, btnOption4;
    private View btnBack;
    private ProgressBar progressBar;

    private List<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int score = 0;
    private CountDownTimer timer;
    private boolean isAnswered = false;

    private static final long TOTAL_TIME = 60000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seventh_grade_test);

        tvQuestion = findViewById(R.id.tvQuestion);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvTimer = findViewById(R.id.tvTimer);
        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);
        btnOption4 = findViewById(R.id.btnOption4);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);

        loadQuestions();
        Collections.shuffle(questions);
        progressBar.setMax(questions.size());

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (timer != null) timer.cancel();
                finish();
            });
        }

        showNextQuestion();
        startTotalTimer();
    }

    private void loadQuestions() {
        questions.clear();
        String lang = LocaleHelper.getSavedLanguage(this);
        boolean isEn = lang.equals("en");

        addQuestion("2x + 5 = 15, x = ?", new String[]{"3","5","10","5"}, 1);
        addQuestion("-15 + (-10) = ?", new String[]{"-5","-25","25","5"}, 1);
        
        if (isEn) {
            addQuestion("The diameter of a circle is 10, radius = ?", new String[]{"5","20","100","2.5"}, 0);
            addQuestion("2/5 expressed as a percentage:", new String[]{"20%","40%","50%","60%"}, 1);
        } else {
            addQuestion("Շրջանակի տրամագիծը 10 է, շառավիղը = ?", new String[]{"5","20","100","2.5"}, 0);
            addQuestion("2/5-ը տոկոսով արտահայտած:", new String[]{"20%","40%","50%","60%"}, 1);
        }

        addQuestion("(-3) × (-4) = ?", new String[]{"-12","12","-7","7"}, 1);
        addQuestion("3³ = ?", new String[]{"9","27","81","12"}, 1);
        addQuestion("√(49) = ?", new String[]{"6","7","8","9"}, 1);
        
        if (isEn) {
            addQuestion("3/5 of 15 is:", new String[]{"3","6","9","12"}, 2);
        } else {
            addQuestion("15-ի 3/5 մասը:", new String[]{"3","6","9","12"}, 2);
        }

        addQuestion("x - 8 = -2, x = ?", new String[]{"-10","6","10","-6"}, 1);
        addQuestion("180° - 45° = ?", new String[]{"135°","145°","155°","125°"}, 0);
        addQuestion("0.25 × 4 = ?", new String[]{"0.5","1","1.25","0.1"}, 1);
        addQuestion("(-10) ÷ 2 = ?", new String[]{"5","-5","2","-2"}, 1);
        
        if (isEn) {
            addQuestion("10% of 500:", new String[]{"5","50","100","500"}, 1);
        } else {
            addQuestion("10%-ը 500:", new String[]{"5","50","100","500"}, 1);
        }

        addQuestion("2(x + 3) = 10, x = ?", new String[]{"1","2","3","4"}, 1);
        
        if (isEn) {
            addQuestion("Is 7 a prime number?", new String[]{"Yes","No"," "," "}, 0);
        } else {
            addQuestion("7-ը պարզ թիվ է՞։", new String[]{"Այո","Ոչ"," "," "}, 0);
        }
    }

    private void addQuestion(String q, String[] opts, int correct) {
        questions.add(new Question(q, opts, correct, ""));
    }

    private void showNextQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            if (timer != null) timer.cancel();
            showResult();
            return;
        }
        isAnswered = false;
        resetButtonColors();
        Question q = questions.get(currentQuestionIndex);
        q.shuffleOptions();
        tvQuestion.setText(q.getQuestionText());
        tvQuestionNumber.setText(getString(R.string.question_format, currentQuestionIndex + 1, questions.size()));
        progressBar.setProgress(currentQuestionIndex + 1);
        String[] opts = q.getOptions();
        btnOption1.setText(opts[0]); btnOption2.setText(opts[1]); btnOption3.setText(opts[2]); btnOption4.setText(opts[3]);
        btnOption1.setOnClickListener(v -> checkAnswer(0, btnOption1));
        btnOption2.setOnClickListener(v -> checkAnswer(1, btnOption2));
        btnOption3.setOnClickListener(v -> checkAnswer(2, btnOption3));
        btnOption4.setOnClickListener(v -> checkAnswer(3, btnOption4));
    }

    private void checkAnswer(int selectedIndex, Button selectedButton) {
        if (isAnswered) return;
        isAnswered = true;
        Question q = questions.get(currentQuestionIndex);
        int correctIndex = q.getCorrectAnswerIndex();
        if (selectedIndex == correctIndex) {
            score++;
            selectedButton.getBackground().setTint(Color.GREEN);
            selectedButton.setTextColor(Color.WHITE);
        } else {
            selectedButton.getBackground().setTint(Color.RED);
            selectedButton.setTextColor(Color.WHITE);
            highlightCorrectAnswer(correctIndex);
        }
        new Handler().postDelayed(() -> {
            currentQuestionIndex++;
            showNextQuestion();
        }, 1000);
    }

    private void highlightCorrectAnswer(int correctIndex) {
        if (correctIndex == 0) btnOption1.getBackground().setTint(Color.GREEN);
        else if (correctIndex == 1) btnOption2.getBackground().setTint(Color.GREEN);
        else if (correctIndex == 2) btnOption3.getBackground().setTint(Color.GREEN);
        else if (correctIndex == 3) btnOption4.getBackground().setTint(Color.GREEN);
    }

    private void resetButtonColors() {
        int defaultColor = Color.parseColor("#F1F5F9");
        btnOption1.getBackground().setTint(defaultColor); btnOption1.setTextColor(Color.BLACK);
        btnOption2.getBackground().setTint(defaultColor); btnOption2.setTextColor(Color.BLACK);
        btnOption3.getBackground().setTint(defaultColor); btnOption3.setTextColor(Color.BLACK);
        btnOption4.getBackground().setTint(defaultColor); btnOption4.setTextColor(Color.BLACK);
    }

    private void startTotalTimer() {
        timer = new CountDownTimer(TOTAL_TIME, 1000) {
            @Override
            public void onTick(long millis) {
                tvTimer.setText(getString(R.string.timer_format, (int)(millis / 1000)));
                if (millis < 10000) tvTimer.setTextColor(Color.RED);
            }
            @Override
            public void onFinish() { showResult(); }
        }.start();
    }

    private void showResult() {
        Intent intent = new Intent(this, TestResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questions.size());
        startActivity(intent);
        finish();
    }
}
