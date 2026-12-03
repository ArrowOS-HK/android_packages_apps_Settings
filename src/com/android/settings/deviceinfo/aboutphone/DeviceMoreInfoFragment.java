/*
 * Copyright (C) 2026 HK Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.deviceinfo.aboutphone;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.content.Intent;

import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.deviceinfo.BluetoothAddressPreferenceController;
import com.android.settings.deviceinfo.BuildNumberPreferenceController;
import com.android.settings.deviceinfo.FccEquipmentIdPreferenceController;
import com.android.settings.deviceinfo.FeedbackPreferenceController;
import com.android.settings.deviceinfo.IpAddressPreferenceController;
import com.android.settings.deviceinfo.ManualPreferenceController;
import com.android.settings.deviceinfo.RegulatoryInfoPreferenceController;
import com.android.settings.deviceinfo.SafetyInfoPreferenceController;
import com.android.settings.deviceinfo.UptimePreferenceController;
import com.android.settings.deviceinfo.WifiMacAddressPreferenceController;
import com.android.settings.deviceinfo.imei.ImeiInfoPreferenceController;
import com.android.settings.deviceinfo.simstatus.SimStatusPreferenceController;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.core.AbstractPreferenceController;
import com.android.settingslib.core.lifecycle.Lifecycle;
import com.android.settingslib.search.SearchIndexable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Secondary About Phone page holding Version, Build number, SIM, IMEI, network, and legal cards.
 */
@SearchIndexable
public class DeviceMoreInfoFragment extends DashboardFragment {

    private static final String LOG_TAG = "DeviceMoreInfoFragment";

    private BuildNumberPreferenceController mBuildNumberPreferenceController;

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DEVICEINFO;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        use(ImeiInfoPreferenceController.class).setHost(this);
        mBuildNumberPreferenceController = use(BuildNumberPreferenceController.class);
        mBuildNumberPreferenceController.setHost(this);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (mBuildNumberPreferenceController != null
                && mBuildNumberPreferenceController.onActivityResult(requestCode, resultCode, data)) {
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected String getLogTag() {
        return LOG_TAG;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.device_more_info;
    }

    @Override
    protected void displayResourceTilesToScreen(PreferenceScreen screen) {
        super.displayResourceTilesToScreen(screen);
        applyCardLayouts();
    }

    @Override
    protected void updatePreferenceStates() {
        super.updatePreferenceStates();
        applyCardLayouts();
    }

    /**
     * Recomputes top/middle/bottom/single card corners for each category based on currently
     * visible preferences so hidden device-specific items never leave flat bottom corners.
     */
    private void applyCardLayouts() {
        final PreferenceScreen screen = getPreferenceScreen();
        if (screen == null) {
            return;
        }
        final int groupCount = screen.getPreferenceCount();
        for (int i = 0; i < groupCount; i++) {
            final Preference groupPref = screen.getPreference(i);
            if (!(groupPref instanceof PreferenceGroup)) {
                continue;
            }
            final PreferenceGroup group = (PreferenceGroup) groupPref;
            final List<Preference> visiblePrefs = new ArrayList<>();
            for (int j = 0; j < group.getPreferenceCount(); j++) {
                final Preference child = group.getPreference(j);
                if (child != null && child.isVisible()) {
                    visiblePrefs.add(child);
                }
            }
            visiblePrefs.sort(Comparator.comparingInt(Preference::getOrder));
            final int size = visiblePrefs.size();
            for (int k = 0; k < size; k++) {
                final int layoutRes;
                if (size == 1) {
                    layoutRes = R.layout.card_preference_single;
                } else if (k == 0) {
                    layoutRes = R.layout.card_preference_top;
                } else if (k == size - 1) {
                    layoutRes = R.layout.card_preference_bottom;
                } else {
                    layoutRes = R.layout.card_preference_middle;
                }
                final Preference pref = visiblePrefs.get(k);
                if (pref.getLayoutResource() != layoutRes) {
                    pref.setLayoutResource(layoutRes);
                }
            }
        }
    }

    @Override
    protected List<AbstractPreferenceController> createPreferenceControllers(Context context) {
        return buildPreferenceControllers(context, this, getSettingsLifecycle());
    }

    private static List<AbstractPreferenceController> buildPreferenceControllers(
            Context context, DeviceMoreInfoFragment fragment, Lifecycle lifecycle) {
        final List<AbstractPreferenceController> controllers = new ArrayList<>();
        controllers.add(new SimStatusPreferenceController(context, fragment));
        controllers.add(new IpAddressPreferenceController(context, lifecycle));
        controllers.add(new WifiMacAddressPreferenceController(context, lifecycle));
        controllers.add(new BluetoothAddressPreferenceController(context, lifecycle));
        controllers.add(new RegulatoryInfoPreferenceController(context));
        controllers.add(new SafetyInfoPreferenceController(context));
        controllers.add(new ManualPreferenceController(context));
        controllers.add(new FeedbackPreferenceController(fragment, context));
        controllers.add(new FccEquipmentIdPreferenceController(context));
        controllers.add(new UptimePreferenceController(context, lifecycle));
        return controllers;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.device_more_info) {
                @Override
                public List<AbstractPreferenceController> createPreferenceControllers(Context context) {
                    return buildPreferenceControllers(context, null, null);
                }
            };
}
