package com.example.quiz;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private TextView questionTextView;
    private Button optionButton1, optionButton2, optionButton3, optionButton4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //  NOTEE 3 LINE
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());

        questionTextView = findViewById(R.id.questionTextView);
        optionButton1 = findViewById(R.id.optionButton1);
        optionButton2 = findViewById(R.id.optionButton2);
        optionButton3 = findViewById(R.id.optionButton3);
        optionButton4 = findViewById(R.id.optionButton4);



        // chậm --> cho vào thread để ko ảnh hưởng tới ứng dụng
        new Thread(() -> {
            Question question = new Question();
            question.content = "What is the capital of France?";
            question.options = "[\"Paris\", \"London\", \"Berlin\", \"Madrid\"]";
            question.answer = "Paris";
            db.questionDao().insert(question);
        }).start();

        try {
            InputStream is = getAssets().open("questions.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");
            Log.d("debug", json);
        } catch (IOException ex) {
            ex.printStackTrace();

        }

//        new Thread(()->{
//            getPreferences(MODE_PRIVATE).getBoolean("data_ready", false);
//            List<Question> questions
//        })

        new Thread(() -> {
            // 1. Kiểm tra xem dữ liệu đã được nạp chưa
            boolean isDataReady = getPreferences(MODE_PRIVATE).getBoolean("data_ready", false);

            if (!isDataReady) {
                // 2. Lấy danh sách câu hỏi từ file assets/questions.json
                List<Question> questions = loadQuestionsFromAsset(this);

                if (questions != null && !questions.isEmpty()) {
                    // 3. Chèn tất cả câu hỏi vào Database
                    for (Question q : questions) {
                        db.questionDao().insert(q);
                    }

                    // 4. Đánh dấu đã nạp xong vào SharedPreferences
                    getPreferences(MODE_PRIVATE).edit().putBoolean("data_ready", true).apply();

                    Log.d("DB_CHECK", "Đã nạp " + questions.size() + " câu hỏi vào Database thành công!");
                }
            } else {
                Log.d("DB_CHECK", "Dữ liệu đã có sẵn, không cần nạp lại.");
            }
        }).start();

        new Thread(() -> {
            Question question = db.questionDao().getById(1);
            runOnUiThread(() -> showQuestion(question));
        }).start();












        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public static List<Question> loadQuestionsFromAsset(Context context) {
        try {
            InputStream is = context.getAssets().open("questions.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");
            Gson gson = new Gson();
            Type listType = new TypeToken<List<Question>>() {
            }.getType();
            return gson.fromJson(json, listType);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    private void showQuestion(Question question) {
        Type type = new TypeToken<List<String>>() {
        }.getType();
        List<String> options = new Gson().fromJson(question.options, type);
        optionButton1.setVisibility(View.VISIBLE);
        optionButton2.setVisibility(View.VISIBLE);
        optionButton3.setVisibility(View.VISIBLE);
        optionButton4.setVisibility(View.VISIBLE);

        questionTextView.setText(question.content);
        optionButton1.setText(options.get(0));
        optionButton2.setText(options.get(1));
        optionButton3.setText(options.get(2));
        optionButton4.setText(options.get(3));
    }



}