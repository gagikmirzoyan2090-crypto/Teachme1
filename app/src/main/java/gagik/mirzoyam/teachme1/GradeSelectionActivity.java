package gagik.mirzoyam.teachme1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class GradeSelectionActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade_selection);

        setupGradeButton(R.id.btnGrade1, 1);
        setupGradeButton(R.id.btnGrade2, 2);
        setupGradeButton(R.id.btnGrade3, 3);
        setupGradeButton(R.id.btnGrade4, 4);
        setupGradeButton(R.id.btnGrade5, 5);
        setupGradeButton(R.id.btnGrade6, 6);
        setupGradeButton(R.id.btnGrade7, 7);
        setupGradeButton(R.id.btnGrade8, 8);
        setupGradeButton(R.id.btnGrade9, 9);
        setupGradeButton(R.id.btnGrade10, 10);
        setupGradeButton(R.id.btnGrade11_12, 11);

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void setupGradeButton(int resId, final int grade) {
        View button = findViewById(resId);
        if (button != null) {
            button.setOnClickListener(v -> startTest(grade));
        }
    }

    private void startTest(int grade) {
        Class<?> targetActivity;
        switch (grade) {
            case 1: targetActivity = FirstGradeTestActivity.class; break;
            case 2: targetActivity = SecondGradeTestActivity.class; break;
            case 3: targetActivity = ThirdGradeTestActivity.class; break;
            case 4: targetActivity = FourthGradeTestActivity.class; break;
            case 5: targetActivity = FifthGradeTestActivity.class; break;
            case 6: targetActivity = SixthGradeTestActivity.class; break;
            case 7: targetActivity = SeventhGradeTestActivity.class; break;
            case 8: targetActivity = EighthGradeTestActivity.class; break;
            case 9: targetActivity = NinthGradeTestActivity.class; break;
            case 10: 
            case 11: 
                targetActivity = TenthGradeTestActivity.class; 
                break;
            default: return;
        }
        Intent intent = new Intent(this, targetActivity);
        startActivity(intent);
    }
}
