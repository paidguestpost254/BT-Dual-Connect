package com.btdual.connect;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Set;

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
        setContentView(R.layout.activity_main);
        statusText = (TextView) findViewById(R.id.statusText);
        scanBtn = (Button) findViewById(R.id.scanBtn);
        connectBtn = (Button) findViewById(R.id.connectBtn);
        progressBar = (ProgressBar) findViewById(R.id.progressBar);
        scroll = (ScrollView) findViewById(R.id.scroll);
        btManager = new BluetoothManager(this);
        scanBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doScan(); }
        });
        connectBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doConnect(); }
        });
        log("BT Dual Connect Ready!");
        log("Root: " + btManager.isRoot());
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
                    log("=== SUCCESS! Connected! ===");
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
