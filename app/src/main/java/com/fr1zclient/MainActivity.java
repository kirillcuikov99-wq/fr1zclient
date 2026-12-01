package com.fr1zclient;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView text = new TextView(this);
        text.setText("fr1zclient");
        text.setTextSize(32);
        text.setGravity(Gravity.CENTER);
        setContentView(text);
    }
}
