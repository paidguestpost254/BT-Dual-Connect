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
    private Button scanBtn, connectBtn;
    private ProgressBar progressBar;
    private ScrollView scroll;
    private HussainBT btManager;
    private String selectedMac = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        // --- VIP DARK BACKGROUND ---
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(30, 40, 30, 30);
        root.setBackgroundColor(Color.parseColor("#050510")); // Deep Space Black

        // --- HEADER ---
        TextView title = new TextView(this);
        title.setText("HUSSAIN CONNECT");
        title.setTextSize(26);
        title.setTextColor(Color.parseColor("#00FF88")); // Neon Green
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 5);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Premium BT Dual Edition");
        sub.setTextSize(14);
        sub.setTextColor(Color.parseColor("#888888"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 30);
        root.addView(sub);

        // --- BUTTONS ROW ---
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER);

        scanBtn = new Button(this);
        scanBtn.setText("🔍 SCAN");
        scanBtn.setBackgroundColor(Color.parseColor("#00CC66"));
        scanBtn.setTextColor(Color.WHITE);
        scanBtn.setTypeface(Typeface.DEFAULT_BOLD);
        scanBtn.setPadding(20, 25, 20, 25);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp1.setMargins(0, 0, 10, 0);
        btnRow.addView(scanBtn, lp1);

        connectBtn = new Button(this);
        connectBtn.setText("⚡ CONNECT");
        connectBtn.setBackgroundColor(Color.parseColor("#0066FF"));
        connectBtn.setTextColor(Color.WHITE);
        connectBtn.setTypeface(Typeface.DEFAULT_BOLD);
        connectBtn.setEnabled(false);
        connectBtn.setPadding(20, 25, 20, 25);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp2.setMargins(10, 0, 0, 0);
        btnRow.addView(connectBtn, lp2);

        root.addView(btnRow);

        // --- LOADER ---
        progressBar = new ProgressBar(this);
        progressBar.setIndeterminate(true);
        progressBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams lpP = new LinearLayout.LayoutParams(-1, -2);
        lpP.setMargins(0, 20, 0, 20);
        root.addView(progressBar, lpP);

        // --- TERMINAL LOG AREA ---
        scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#000000"));
        scroll.setPadding(15, 15, 15, 15);
        LinearLayout.LayoutParams lpS = new LinearLayout.LayoutParams(-1, 0, 1f);
        lpS.setMargins(0, 20, 0, 0);

        statusText = new TextView(this);
        statusText.setTextColor(Color.parseColor("#00FF88"));
        statusText.setTextSize(12);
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

        log("╔══════════════════════════╗");
        log("║  SYSTEM INITIALIZED      ║");
        log("╚══════════════════════════╝");
        log("");
        log("Root Access: " + (btManager.isRoot() ? "GRANTED ✔" : "DENIED ✖"));
        log("Bluetooth:   " + (btManager.isBtOn() ? "ACTIVE ✔" : "INACTIVE ✖"));
        log("");
        log("Status: Ready to scan.");
    }

    void doScan(){
        log("> Initiating scan...");
        scanBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.scan(new HussainBT.ScanCB(){
            public void onFound(final BluetoothDevice d){
                runOnUiThread(new Runnable(){
                    public void run(){
                        String name = d.getName() != null ? d.getName() : "Unknown Device";
                        log("[+] FOUND: " + name + " (" + d.getAddress() + ")");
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
                        log("> Scan cycle complete.");
                    }
                });
            }
        });
    }

    void doConnect(){
        if(selectedMac.isEmpty()){
            Toast.makeText(this, "Pehle device scan karo!", Toast.LENGTH_SHORT).show();
            return;
        }
        log("");
        log("> Target locked: " + selectedMac);
        connectBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.connect(selectedMac, new HussainBT.ConnCB(){
            public void step(final String s){
                runOnUiThread(new Runnable(){public void run(){log(s);}});
            }
            public void success(){
                runOnUiThread(new Runnable(){public void run(){
                    log("");
                    log("=================================");
                    log("  CONNECTION ESTABLISHED! 🎉");
                    log("  Enjoy your music, Boss! 🎧");
                    log("=================================");
                    progressBar.setVisibility(View.GONE);
                    connectBtn.setEnabled(true);
                }});
            }
            public void fail(final String e){
                runOnUiThread(new Runnable(){public void run(){
                    log("");
                    log("[-] ERROR: " + e);
                    log("> Try manual connection in settings.");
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
