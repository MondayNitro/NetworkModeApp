package com.blair.networkmodetile;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.SubscriptionManager;

/**
 * Android 15 TileService has no onLongClick(). The documented long-press hook
 * for custom tiles is an activity in the QS_TILE_PREFERENCES category, so this
 * activity immediately forwards to the operator/network settings of the SIM
 * that carries mobile data.
 */
public class TilePreferencesActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = new Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS);
        int subId = SubscriptionManager.getDefaultDataSubscriptionId();
        if (SubscriptionManager.isValidSubscriptionId(subId)) {
            intent.putExtra(Settings.EXTRA_SUB_ID, subId);
        }
        startActivity(intent);
        finish();
    }
}
