package com.android.networkmodetile;

import android.graphics.drawable.Icon;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;

/**
 * Quick Settings tile that toggles the NR bit of the USER allowed-network-types
 * bitmask for the default data subscription.
 *
 * <p>All APIs used here are public SDK APIs. TelephonyCallback.AllowedNetworkTypesListener
 * is hidden from the public SDK, so this tile refreshes on {@link #onStartListening()}
 * and after each click rather than registering a callback.</p>
 */
public class NetworkModeTileService extends TileService {

    private static final String TAG = "NetworkModeTileService";

    @Override
    public void onStartListening() {
        updateTile();
    }

    @Override
    public void onClick() {
        int subId = getDataSubscriptionId();
        if (!SubscriptionManager.isValidSubscriptionId(subId)) {
            updateTile();
            return;
        }

        TelephonyManager base = getSystemService(TelephonyManager.class);
        if (base == null) {
            return;
        }
        TelephonyManager tm = base.createForSubscriptionId(subId);

        long current;
        try {
            current = tm.getAllowedNetworkTypesForReason(
                    TelephonyManager.ALLOWED_NETWORK_TYPES_REASON_USER);
        } catch (RuntimeException e) {
            Log.w(TAG, "Failed to read allowed network types", e);
            current = TelephonyManager.NETWORK_TYPE_BITMASK_NR
                    | TelephonyManager.NETWORK_TYPE_BITMASK_LTE;
        }

        // If telephony is up but the mask is empty, seed with LTE so the first
        // tap lands on LTE + NR instead of NR alone.
        if (current == 0) {
            current = TelephonyManager.NETWORK_TYPE_BITMASK_LTE;
        }

        long next = (current & TelephonyManager.NETWORK_TYPE_BITMASK_NR) != 0
                ? current & ~TelephonyManager.NETWORK_TYPE_BITMASK_NR
                : current | TelephonyManager.NETWORK_TYPE_BITMASK_NR;

        try {
            tm.setAllowedNetworkTypesForReason(
                    TelephonyManager.ALLOWED_NETWORK_TYPES_REASON_USER, next);
        } catch (RuntimeException e) {
            Log.w(TAG, "Failed to set allowed network types", e);
        }
        updateTile();
    }

    private int getDataSubscriptionId() {
        return SubscriptionManager.getDefaultDataSubscriptionId();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }

        tile.setIcon(Icon.createWithResource(this, R.drawable.ic_qs_network_mode));
        tile.setLabel(getString(R.string.tile_label));

        int subId = getDataSubscriptionId();
        if (getSystemService(TelephonyManager.class) == null
                || !SubscriptionManager.isValidSubscriptionId(subId)) {
            tile.setState(Tile.STATE_UNAVAILABLE);
            tile.setSubtitle(getString(R.string.tile_unavailable));
            tile.setContentDescription(getString(R.string.cd_unavailable));
            tile.updateTile();
            return;
        }

        boolean nrAllowed = false;
        try {
            TelephonyManager tm = getSystemService(TelephonyManager.class)
                    .createForSubscriptionId(subId);
            long mask = tm.getAllowedNetworkTypesForReason(
                    TelephonyManager.ALLOWED_NETWORK_TYPES_REASON_USER);
            nrAllowed = (mask & TelephonyManager.NETWORK_TYPE_BITMASK_NR) != 0;
        } catch (RuntimeException e) {
            Log.w(TAG, "Failed to read allowed network types", e);
        }

        tile.setState(nrAllowed ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setSubtitle(getString(nrAllowed ? R.string.tile_5g : R.string.tile_lte));
        tile.setContentDescription(getString(nrAllowed ? R.string.cd_5g : R.string.cd_lte));
        tile.updateTile();
    }
}
