package com.btdual.connect;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        
        TextView tv = new TextView(this);
        tv.setText("BT DUAL CONNECT WORKING!");
        tv.setTextSize(30);
        tv.setTextColor(Color.GREEN);
        tv.setGravity(Gravity.CENTER);
        tv.setBackgroundColor(Color.BLACK);
        
        setContentView(tv);
    }
}
