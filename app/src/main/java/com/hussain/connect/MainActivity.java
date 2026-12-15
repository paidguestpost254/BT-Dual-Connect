package com.hussain.connect;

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
    private Button scanBtn, connectBtn, clearBtn;
    private ProgressBar progressBar;
    private ScrollView scroll;
    private HussainBT btManager;
    private String selectedMac = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 20, 20, 20);
        root.setBackgroundColor(Color.parseColor("#0A0A1A"));

        TextView title = new TextView(this);
        title.setText("HUSSAIN CONNECT");
        title.setTextSize(24);
        title.setTextColor(Color.parseColor("#00FF88"));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 12, 0, 4);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("2 Devices | 1 Speaker | MAC Spoof");
        sub.setTextSize(12);
        sub.setTextColor(Color.parseColor("#666666"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 16);
        root.addView(sub);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        scanBtn = new Button(this);
        scanBtn.setText("SCAN");
        scanBtn.setBackgroundColor(Color.parseColor("#00CC66"));
        scanBtn.setTextColor(Color.WHITE);
        scanBtn.setTextSize(13);
        scanBtn.setPadding(12, 18, 12, 18);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp1.setMargins(0, 0, 6, 0);
        btnRow.addView(scanBtn, lp1);

        connectBtn = new Button(this);
        connectBtn.setText("CONNECT");
        connectBtn.setBackgroundColor(Color.parseColor("#0055FF"));
        connectBtn.setTextColor(Color.WHITE);
        connectBtn.setTextSize(13);
        connectBtn.setEnabled(false);
        connectBtn.setPadding(12, 18, 12, 18);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp2.setMargins(3, 0, 3, 0);
        btnRow.addView(connectBtn, lp2);

        clearBtn = new Button(this);
        clearBtn.setText("CLEAR");
        clearBtn.setBackgroundColor(Color.parseColor("#555555"));
        clearBtn.setTextColor(Color.WHITE);
        clearBtn.setTextSize(13);
        clearBtn.setPadding(12, 18, 12, 18);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp3.setMargins(6, 0, 0, 0);
        btnRow.addView(clearBtn, lp3);

        root.addView(btnRow);

        progressBar = new ProgressBar(this);
        progressBar.setIndeterminate(true);
        progressBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams lpP = new LinearLayout.LayoutParams(-1, -2);
        lpP.setMargins(0, 10, 0, 10);
        root.addView(progressBar, lpP);

        scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#000000"));
        scroll.setPadding(10, 10, 10, 10);
        LinearLayout.LayoutParams lpS = new LinearLayout.LayoutParams(-1, 0, 1f);
        lpS.setMargins(0, 10, 0, 0);

        statusText = new TextView(this);
        statusText.setTextColor(Color.parseColor("#00FF88"));
        statusText.setTextSize(11);
        statusText.setTypeface(Typeface.MONOSPACE);
        scroll.addView(statusText);
        root.addView(scroll, lpS);

        setContentView(root);

        btManager = new HussainBT(this);

        scanBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doScan(); }
        });
        connectBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doConnect(); }
        });
        clearBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                statusText.setText("");
                selectedMac = "";
                connectBtn.setEnabled(false);
            }
        });

        log("╔══════════════════════════╗");
        log("║  HUSSAIN CONNECT v3.0   ║");
        log("╚══════════════════════════╝");
        log("");
        log("Root: " + (btManager.isRoot() ? "YES ✓" : "NO ✗"));
        log("BT: " + (btManager.isBtOn() ? "ON ✓" : "OFF ✗"));
        log("");
        log("Instructions:");
        log("1. SCAN - Speaker dhoondo");
        log("2. CONNECT - Join karo");
        log("3. Done! Music enjoy karo");
        log("");
    }

    void doScan(){
        log("--- SCANNING ---");
        scanBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.scan(new HussainBT.ScanCB(){
            public void onFound(final BluetoothDevice d){
                runOnUiThread(new Runnable(){
                    public void run(){
                        String name = d.getName() != null ? d.getName() : "Unknown";
                        log("> " + name + " [" + d.getAddress() + "]");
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
                        log("--- SCAN DONE ---");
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
        log("=== CONNECTING ===");
        log("Target: " + selectedMac);
        connectBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.connect(selectedMac, new HussainBT.ConnCB(){
            public void step(final String s){
                runOnUiThread(new Runnable(){public void run(){log(s);}});
            }
            public void success(){
                runOnUiThread(new Runnable(){public void run(){
                    log("");
                    log("★★★ SUCCESS ★★★");
                    log("Speaker Connected!");
                    log("Music chalao ab!");
                    progressBar.setVisibility(View.GONE);
                    connectBtn.setEnabled(true);
                }});
            }
            public void fail(final String e){
                runOnUiThread(new Runnable(){public void run(){
                    log("");
                    log("ERROR: " + e);
                    log("Try: Settings > Bluetooth");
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
