package com.bluejack.app;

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
    private BlueJackBT btManager;
    private String selectedMac = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(Color.parseColor("#050510"));

        // === HEADER ===
        TextView header = new TextView(this);
        header.setText("BLUEJACK");
        header.setTextSize(30);
        header.setTextColor(Color.parseColor("#00BFFF"));
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setGravity(Gravity.CENTER);
        header.setPadding(0, 20, 0, 4);
        root.addView(header);

        TextView tagline = new TextView(this);
        tagline.setText("// DANGEROUSLY SMART BLUETOOTH //");
        tagline.setTextSize(11);
        tagline.setTextColor(Color.parseColor("#FF4444"));
        tagline.setTypeface(Typeface.MONOSPACE);
        tagline.setGravity(Gravity.CENTER);
        tagline.setPadding(0, 0, 0, 6);
        root.addView(tagline);

        TextView byLine = new TextView(this);
        byLine.setText("by Hussain");
        byLine.setTextSize(13);
        byLine.setTextColor(Color.parseColor("#666666"));
        byLine.setGravity(Gravity.CENTER);
        byLine.setPadding(0, 0, 0, 24);
        root.addView(byLine);

        // === STATUS CARDS ===
        LinearLayout statusRow = new LinearLayout(this);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER);

        TextView rootCard = new TextView(this);
        rootCard.setText(" ROOT ");
        rootCard.setTextSize(12);
        rootCard.setTextColor(Color.WHITE);
        rootCard.setTypeface(Typeface.MONOSPACE);
        rootCard.setGravity(Gravity.CENTER);
        rootCard.setPadding(16, 10, 16, 10);
        rootCard.setBackgroundColor(Color.parseColor("#1A1A3A"));
        LinearLayout.LayoutParams rcLP = new LinearLayout.LayoutParams(0, -2, 1f);
        rcLP.setMargins(0, 0, 6, 0);
        statusRow.addView(rootCard, rcLP);

        TextView btCard = new TextView(this);
        btCard.setText(" BT ");
        btCard.setTextSize(12);
        btCard.setTextColor(Color.WHITE);
        btCard.setTypeface(Typeface.MONOSPACE);
        btCard.setGravity(Gravity.CENTER);
        btCard.setPadding(16, 10, 16, 10);
        btCard.setBackgroundColor(Color.parseColor("#1A1A3A"));
        LinearLayout.LayoutParams bcLP = new LinearLayout.LayoutParams(0, -2, 1f);
        bcLP.setMargins(6, 0, 0, 0);
        statusRow.addView(btCard, bcLP);

        root.addView(statusRow);

        // === BUTTONS ===
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brLP = new LinearLayout.LayoutParams(-1, -2);
        brLP.setMargins(0, 20, 0, 0);

        scanBtn = new Button(this);
        scanBtn.setText("SCAN DEVICES");
        scanBtn.setBackgroundColor(Color.parseColor("#00BFFF"));
        scanBtn.setTextColor(Color.parseColor("#050510"));
        scanBtn.setTypeface(Typeface.DEFAULT_BOLD);
        scanBtn.setTextSize(14);
        scanBtn.setPadding(16, 22, 16, 22);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, -2, 1f);
        slp.setMargins(0, 0, 8, 0);
        btnRow.addView(scanBtn, slp);

        connectBtn = new Button(this);
        connectBtn.setText("CONNECT");
        connectBtn.setBackgroundColor(Color.parseColor("#FF4444"));
        connectBtn.setTextColor(Color.WHITE);
        connectBtn.setTypeface(Typeface.DEFAULT_BOLD);
        connectBtn.setTextSize(14);
        connectBtn.setEnabled(false);
        connectBtn.setPadding(16, 22, 16, 22);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1f);
        clp.setMargins(8, 0, 0, 0);
        btnRow.addView(connectBtn, clp);

        root.addView(btnRow, brLP);

        // === PROGRESS ===
        progressBar = new ProgressBar(this);
        progressBar.setIndeterminate(true);
        progressBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams pLP = new LinearLayout.LayoutParams(-1, -2);
        pLP.setMargins(0, 16, 0, 16);
        root.addView(progressBar, pLP);

        // === LOG TERMINAL ===
        scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#000000"));
        scroll.setPadding(14, 14, 14, 14);
        LinearLayout.LayoutParams sLP = new LinearLayout.LayoutParams(-1, 0, 1f);
        sLP.setMargins(0, 16, 0, 0);

        statusText = new TextView(this);
        statusText.setTextColor(Color.parseColor("#00FF88"));
        statusText.setTextSize(11);
        statusText.setTypeface(Typeface.MONOSPACE);
        scroll.addView(statusText);
        root.addView(scroll, sLP);

        setContentView(root);
        btManager = new BlueJackBT(this);

        scanBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doScan(); }
        });
        connectBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doConnect(); }
        });

        boolean rootOk = btManager.isRoot();
        boolean btOk = btManager.isBtOn();

        rootCard.setText(rootOk ? " ROOT: YES " : " ROOT: NO ");
        rootCard.setBackgroundColor(rootOk ? Color.parseColor("#004400") : Color.parseColor("#440000"));
        btCard.setText(btOk ? " BT: ON " : " BT: OFF ");
        btCard.setBackgroundColor(btOk ? Color.parseColor("#004400") : Color.parseColor("#440000"));

        log("================================");
        log("  BLUEJACK v1.0 by Hussain");
        log("  Dangerous BT Hack Tool");
        log("================================");
        log("");
        log("How to use:");
        log("  1. Press SCAN to find speakers");
        log("  2. Select your BT speaker");
        log("  3. Press CONNECT to hack it");
        log("  4. Enjoy music on 2 devices!");
        log("");
        log("Ready. Waiting for input...");
    }

    void doScan(){
        log("");
        log("[*] Scanning Bluetooth devices...");
        scanBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.scan(new BlueJackBT.ScanCB(){
            public void onFound(final BluetoothDevice d){
                runOnUiThread(new Runnable(){
                    public void run(){
                        String name = d.getName() != null ? d.getName() : "Unknown";
                        log("  [+] " + name + " :: " + d.getAddress());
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
                        log("[*] Scan complete.");
                        if(!selectedMac.isEmpty()){
                            log("[*] Selected: " + selectedMac);
                            log("[*] Ready to connect. Press CONNECT.");
                        }
                    }
                });
            }
        });
    }

    void doConnect(){
        if(selectedMac.isEmpty()){
            Toast.makeText(this, "Pehle SCAN karo bhai!", Toast.LENGTH_SHORT).show();
            return;
        }
        log("");
        log("[*] Starting connection hack...");
        log("[*] Target: " + selectedMac);
        connectBtn.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        btManager.connect(selectedMac, new BlueJackBT.ConnCB(){
            public void step(final String s){
                runOnUiThread(new Runnable(){public void run(){log(s);}});
            }
            public void success(){
                runOnUiThread(new Runnable(){public void run(){
                    log("");
                    log("================================");
                    log("  HACK SUCCESSFUL!");
                    log("  Speaker Connected!");
                    log("  2 devices = 1 speaker!");
                    log("================================");
                    progressBar.setVisibility(View.GONE);
                    connectBtn.setEnabled(true);
                }});
            }
            public void fail(final String e){
                runOnUiThread(new Runnable(){public void run(){
                    log("");
                    log("[-] ERROR: " + e);
                    log("[!] Try: Settings > Bluetooth");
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
