package com.android.networkmodetile;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.SubscriptionManager;

/**
 * Android 15 TileService has no onLongClick(). CustomTile.getLongClickIntent()
 * resolves the QS_TILE_PREFERENCES action and launches this activity, which
 * immediately forwards to the operator/network settings of the SIM that
 * carries mobile data.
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
