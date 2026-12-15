package com.btdual.connect;

import android.app.Activity;
import android.bluetooth.BluetoothDevice;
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
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.parseColor("#0D0D1A"));

        TextView title = new TextView(this);
        title.setText("BT DUAL CONNECT");
        title.setTextSize(22);
        title.setTextColor(Color.parseColor("#00FF88"));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 16, 0, 8);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("2 Devices - 1 Speaker - MAC Spoof");
        sub.setTextSize(13);
        sub.setTextColor(Color.parseColor("#888888"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 20);
        root.addView(sub);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        scanBtn = new Button(this);
        scanBtn.setText("SCAN DEVICES");
        scanBtn.setBackgroundColor(Color.parseColor("#00AA55"));
        scanBtn.setTextColor(Color.WHITE);
        scanBtn.setTextSize(14);
        scanBtn.setPadding(16, 20, 16, 20);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp1.setMargins(0, 0, 8, 0);
        btnRow.addView(scanBtn, lp1);

        connectBtn = new Button(this);
        connectBtn.setText("CONNECT");
        connectBtn.setBackgroundColor(Color.parseColor("#0066FF"));
        connectBtn.setTextColor(Color.WHITE);
        connectBtn.setTextSize(14);
        connectBtn.setEnabled(false);
        connectBtn.setPadding(16, 20, 16, 20);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp2.setMargins(8, 0, 0, 0);
        btnRow.addView(connectBtn, lp2);

        root.addView(btnRow);

        progressBar = new ProgressBar(this);
        progressBar.setIndeterminate(true);
        progressBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams lpP = new LinearLayout.LayoutParams(-1, -2);
        lpP.setMargins(0, 12, 0, 12);
        root.addView(progressBar, lpP);

        scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#000000"));
        scroll.setPadding(12, 12, 12, 12);
        LinearLayout.LayoutParams lpS = new LinearLayout.LayoutParams(-1, 0, 1f);
        lpS.setMargins(0, 12, 0, 0);

        statusText = new TextView(this);
        statusText.setTextColor(Color.parseColor("#00FF88"));
        statusText.setTextSize(12);
        statusText.setTypeface(Typeface.MONOSPACE);
        scroll.addView(statusText);
        root.addView(scroll, lpS);

        setContentView(root);

        btManager = new BluetoothManager(this);

        scanBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doScan(); }
        });
        connectBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doConnect(); }
        });

        log("=== BT Dual Connect v2.0 ===");
        log("Root: " + (btManager.isRoot() ? "YES" : "NO"));
        log("");
        log("Steps:");
        log("1. SCAN dabao");
        log("2. Speaker select karo");
        log("3. CONNECT dabao");
        log("");
    }

    void doScan(){
        log("--- Scanning Bluetooth ---");
        scanBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.scan(new BluetoothManager.ScanCB(){
            public void onFound(final BluetoothDevice d){
                runOnUiThread(new Runnable(){
                    public void run(){
                        String name = d.getName() != null ? d.getName() : "Unknown";
                        log("[FOUND] " + name + " [" + d.getAddress() + "]");
                        selectedMac = d.getAddress();
                        connectBtn.setEnabled(true);
                    }
                });
            }
            public void done(){
                runOnUiThread(new Runnable(){
                    public void run(){
                        progressBar.setVisibility(View.GONE);
                        scanBtn.setEnabled(true);
                        log("--- Scan Complete ---");
                        if(!selectedMac.isEmpty()){
                            log("Selected: " + selectedMac);
                        }
                    }
                });
            }
        });
    }

    void doConnect(){
        if(selectedMac.isEmpty()){
            Toast.makeText(this, "Pehle SCAN karo!", Toast.LENGTH_SHORT).show();
            return;
        }
        log("");
        log("--- Connecting ---");
        log("Target: " + selectedMac);
        connectBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.connect(selectedMac, new BluetoothManager.ConnCB(){
            public void step(final String s){
                runOnUiThread(new Runnable(){public void run(){log(s);}});
            }
            public void success(){
                runOnUiThread(new Runnable(){public void run(){
                    log("");
                    log("=========================");
                    log("  SUCCESS! CONNECTED!");
                    log("=========================");
                    progressBar.setVisibility(View.GONE);
                    connectBtn.setEnabled(true);
                }});
            }
            public void fail(final String e){
                runOnUiThread(new Runnable(){public void run(){
                    log("");
                    log("ERROR: " + e);
                    log("Manual try: Settings > Bluetooth");
                    progressBar.setVisibility(View.GONE);
                    connectBtn.setEnabled(true);
                }});
            }
        });
    }

    void log(String msg){
        statusText.append(msg + "\n");
        scroll.post(new Runnable(){
            public void run(){scroll.fullScroll(View.FOCUS_DOWN);}
        });
    }
}
