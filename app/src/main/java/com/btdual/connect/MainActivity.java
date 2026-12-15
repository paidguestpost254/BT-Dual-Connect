package com.btdual.connect;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.bluetooth.BluetoothDevice;

public class MainActivity extends Activity {
    private TextView statusText;
    private Button scanBtn, connectBtn;
    private ProgressBar progressBar;
    private ScrollView scroll;
    private BluetoothManager btManager;
    private String selectedMac = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(Color.parseColor("#1A1A2E"));

        TextView title = new TextView(this);
        title.setText("BT Dual Connect");
        title.setTextSize(24);
        title.setTextColor(Color.parseColor("#00FF88"));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 16, 0, 16);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Connect 2 devices to 1 BT Speaker");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.parseColor("#AAAAAA"));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 24);
        root.addView(subtitle);

        LinearLayout btnLayout = new LinearLayout(this);
        btnLayout.setOrientation(LinearLayout.HORIZONTAL);
        btnLayout.setGravity(Gravity.CENTER);

        scanBtn = new Button(this);
        scanBtn.setText("SCAN");
        scanBtn.setBackgroundColor(Color.parseColor("#00AA55"));
        scanBtn.setTextColor(Color.WHITE);
        scanBtn.setPadding(32, 24, 32, 24);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp1.setMargins(0, 0, 16, 0);
        btnLayout.addView(scanBtn, lp1);

        connectBtn = new Button(this);
        connectBtn.setText("CONNECT");
        connectBtn.setBackgroundColor(Color.parseColor("#0066FF"));
        connectBtn.setTextColor(Color.WHITE);
        connectBtn.setEnabled(false);
        connectBtn.setPadding(32, 24, 32, 24);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp2.setMargins(16, 0, 0, 0);
        btnLayout.addView(connectBtn, lp2);

        root.addView(btnLayout);

        progressBar = new ProgressBar(this);
        progressBar.setIndeterminate(true);
        progressBar.setVisibility(View.GONE);
        root.addView(progressBar);

        scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0D0D1A"));
        scroll.setPadding(16, 16, 16, 16);
        LinearLayout.LayoutParams lpScroll = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        lpScroll.setMargins(0, 16, 0, 0);

        statusText = new TextView(this);
        statusText.setTextColor(Color.parseColor("#00FF88"));
        statusText.setTextSize(13);
        statusText.setTypeface(Typeface.MONOSPACE);
        scroll.addView(statusText);
        root.addView(scroll, lpScroll);

        setContentView(root);

        btManager = new BluetoothManager(this);

        scanBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doScan(); }
        });
        connectBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doConnect(); }
        });

        log("BT Dual Connect v1.2 Ready!");
        log("Root: " + (btManager.isRoot() ? "YES" : "NO"));
    }

    void doScan(){
        log("--- Scanning ---");
        scanBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.scan(new BluetoothManager.ScanCB(){
            public void onFound(final BluetoothDevice d){
                runOnUiThread(new Runnable(){
                    public void run(){
                        log("Found: "+d.getName()+" ["+d.getAddress()+"]");
                        selectedMac=d.getAddress();
                        connectBtn.setEnabled(true);
                    }
                });
            }
            public void done(){
                runOnUiThread(new Runnable(){
                    public void run(){
                        progressBar.setVisibility(View.GONE);
                        scanBtn.setEnabled(true);
                        log("Scan done!");
                    }
                });
            }
        });
    }

    void doConnect(){
        if(selectedMac.isEmpty()){
            Toast.makeText(this,"Scan pehle!",Toast.LENGTH_SHORT).show();
            return;
        }
        log("--- Connecting to "+selectedMac+" ---");
        connectBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.connect(selectedMac,new BluetoothManager.ConnCB(){
            public void step(final String s){
                runOnUiThread(new Runnable(){public void run(){log(s);}});
            }
            public void success(){
                runOnUiThread(new Runnable(){public void run(){
                    log("=== SUCCESS! ===");
                    progressBar.setVisibility(View.GONE);
                    connectBtn.setEnabled(true);
                }});
            }
            public void fail(final String e){
                runOnUiThread(new Runnable(){public void run(){
                    log("ERROR: "+e);
                    progressBar.setVisibility(View.GONE);
                    connectBtn.setEnabled(true);
                }});
            }
        });
    }

    void log(String msg){
        statusText.append(msg+"\n");
        scroll.post(new Runnable(){
            public void run(){scroll.fullScroll(View.FOCUS_DOWN);}
        });
    }
}
