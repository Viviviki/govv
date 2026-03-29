package com.example.gotovka;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        int titleRes = getIntent().getIntExtra("title_res", 0);
        int contentRes = getIntent().getIntExtra("content_res", 0);

        TextView tvTitle = findViewById(R.id.tv_detail_title);
        TextView tvContent = findViewById(R.id.tv_detail_content);
        Button btnBack = findViewById(R.id.btn_back);

        if (titleRes != 0) tvTitle.setText(getString(titleRes));
        if (contentRes != 0) tvContent.setText(getString(contentRes));

        btnBack.setOnClickListener(v -> finish());
    }
}
