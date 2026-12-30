// SPDX-License-Identifier: Apache-2.0
package com.example.monetsuclient;

import android.app.Application;

import com.monetcarlos.monetsu.MonetSUProvider;

public final class SampleApplication extends Application {
    static {
        // Set before ContentProvider creation. This is a MonetSU-only,
        // single-process client; it does not initialize Sui.
        MonetSUProvider.disableAutomaticSuiInitialization();
    }
}
