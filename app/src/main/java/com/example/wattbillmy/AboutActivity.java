package com.example.wattbillmy;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.text.method.LinkMovementMethod;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about);
        androidx.core.view.WindowCompat
                .getInsetsController(
                        getWindow(),
                        getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        // Handle system bar spacing
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        // Use dark status bar icons for the light background
        WindowInsetsCompat.Type.systemBars();

        WindowInsetsControllerSetup();

        // Connect XML components
        TextView textGithubLink =
                findViewById(R.id.textGithubLink);

        Button btnBackAbout =
                findViewById(R.id.btnBackAbout);

        // Enable clickable GitHub URL
        textGithubLink.setMovementMethod(
                LinkMovementMethod.getInstance());

        // Return to Calculator page
        btnBackAbout.setOnClickListener(v -> finish());
    }

    private void WindowInsetsControllerSetup() {

        androidx.core.view.WindowInsetsControllerCompat controller =
                ViewCompat.getWindowInsetsController(
                        getWindow().getDecorView());

        if (controller != null) {
            controller.setAppearanceLightStatusBars(true);
            controller.setAppearanceLightNavigationBars(true);
        }
    }
}
