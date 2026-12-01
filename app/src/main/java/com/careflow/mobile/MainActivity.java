package com.careflow.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

/** Start screen of the app. The booking rules live in the booking package. */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView welcome = new TextView(this);
        welcome.setText(R.string.welcome);
        welcome.setPadding(48, 48, 48, 48);
        setContentView(welcome);
    }
}
