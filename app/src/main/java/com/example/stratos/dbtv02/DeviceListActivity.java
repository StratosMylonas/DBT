package com.example.stratos.dbtv02;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.Set;

public class DeviceListActivity extends Activity {
    private static final String TAG = "DBT";
    private BluetoothAdapter bluetoothAdapter;
    private ArrayAdapter<String> pairedDevicesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_INDETERMINATE_PROGRESS);
        setContentView(R.layout.device_list);

        setResult(Activity.RESULT_CANCELED);
        pairedDevicesAdapter = new ArrayAdapter<>(this, R.layout.device_name);

        ListView pairedListView = findViewById(R.id.paired_devices);
        pairedListView.setAdapter(pairedDevicesAdapter);
        pairedListView.setOnItemClickListener(deviceClickListener);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            pairedDevicesAdapter.add("Bluetooth is not available");
            return;
        }

        try {
            Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
            if (pairedDevices.size() > 0) {
                findViewById(R.id.title_paired_devices).setVisibility(View.VISIBLE);
                for (BluetoothDevice device : pairedDevices) {
                    pairedDevicesAdapter.add(device.getName() + "\n" + device.getAddress());
                }
            } else {
                pairedDevicesAdapter.add("None Paired");
            }
        } catch (SecurityException ex) {
            Log.e(TAG, "Bluetooth permission is missing", ex);
            pairedDevicesAdapter.add("Bluetooth permission is required");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bluetoothAdapter != null) {
            try {
                bluetoothAdapter.cancelDiscovery();
            } catch (SecurityException ex) {
                Log.e(TAG, "Bluetooth permission is missing", ex);
            }
        }
    }

    private final OnItemClickListener deviceClickListener = new OnItemClickListener() {
        public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
            if (bluetoothAdapter == null) {
                return;
            }
            try {
                bluetoothAdapter.cancelDiscovery();
            } catch (SecurityException ex) {
                Log.e(TAG, "Bluetooth permission is missing", ex);
                return;
            }
            String deviceInfo = ((TextView) view).getText().toString();
            if (deviceInfo.length() < 17 || !deviceInfo.contains(":")) {
                return;
            }
            String deviceAddress = deviceInfo.substring(deviceInfo.length() - 17);

            Bundle bundle = new Bundle();
            bundle.putString("DeviceAddress", deviceAddress);
            Intent result = new Intent();
            result.putExtras(bundle);
            setResult(Activity.RESULT_OK, result);
            finish();
        }
    };
}
