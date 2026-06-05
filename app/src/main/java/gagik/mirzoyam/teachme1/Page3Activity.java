package gagik.mirzoyam.teachme1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class Page3Activity extends BaseActivity {

    private View btnCamera, btnTests, btnAI;
    private View btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_page3);

        btnCamera = findViewById(R.id.btnCamera);
        btnTests = findViewById(R.id.btnTests);
        btnAI = findViewById(R.id.btnAI);
        btnBack = findViewById(R.id.btnBack);

        if (btnCamera != null) {
            btnCamera.setOnClickListener(v -> {
                Intent intent = new Intent(this, CameraActivity.class);
                startActivity(intent);
            });
        }

        if (btnTests != null) {
            btnTests.setOnClickListener(v -> {
                Intent i = new Intent(this, GradeSelectionActivity.class);
                startActivity(i);
            });
        }

        if (btnAI != null) {
            btnAI.setOnClickListener(v -> {
                Intent intent = new Intent(this, AIChatActivity.class);
                startActivity(intent);
            });
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }
}
