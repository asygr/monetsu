// SPDX-License-Identifier: Apache-2.0
package com.example.monetsuclient;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.monetcarlos.monetsu.MonetSU;

import java.util.concurrent.atomic.AtomicInteger;

import moe.shizuku.server.IShizukuService;

/**
 * A native MonetSU client: explicitly request authorization, observe the lifecycle,
 * and read only the authorized service's API version and UID.
 */
public final class MainActivity extends Activity {
    private static final AtomicInteger NEXT_REQUEST = new AtomicInteger(1000);

    private TextView status;
    private TextView details;
    private Button authorize;
    private Button readInfo;
    private boolean attached;
    private boolean destroyed;
    private int pendingRequest;

    private final MonetSU.OnBinderReceivedListener binderReceived = () -> {
        if (destroyed) return;
        attached = true;
        pendingRequest = 0;
        refresh();
    };

    private final MonetSU.OnBinderDeadListener binderDead = () -> {
        if (destroyed) return;
        attached = false;
        pendingRequest = 0;
        refresh();
    };

    private final MonetSU.OnRequestPermissionResultListener permissionResult =
            (requestCode, grantResult) -> {
                if (destroyed || pendingRequest == 0 || requestCode != pendingRequest) return;
                pendingRequest = 0;
                refresh();
                if (grantResult != PackageManager.PERMISSION_GRANTED && attached
                        && MonetSU.pingBinder() && authorize.isEnabled()) {
                    status.setText(R.string.authorization_denied);
                }
            };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        status = new TextView(this);
        details = new TextView(this);
        authorize = new Button(this);
        authorize.setText(R.string.request_authorization);
        authorize.setEnabled(false);
        authorize.setOnClickListener(v -> requestAuthorization());
        readInfo = new Button(this);
        readInfo.setText(R.string.read_service_info);
        readInfo.setEnabled(false);
        readInfo.setOnClickListener(v -> readServiceInformation());
        Button refreshButton = new Button(this);
        refreshButton.setText(R.string.refresh_status);
        refreshButton.setOnClickListener(v -> refresh());
        TextView instructions = new TextView(this);
        instructions.setText(R.string.instructions);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);
        layout.addView(instructions);
        layout.addView(status);
        layout.addView(authorize);
        layout.addView(readInfo);
        layout.addView(refreshButton);
        layout.addView(details);
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(layout);
        setContentView(scrollView);

        // The sticky listener may run immediately; initialize all UI first.
        MonetSU.addRequestPermissionResultListener(permissionResult);
        MonetSU.addBinderDeadListener(binderDead);
        MonetSU.addBinderReceivedListenerSticky(binderReceived);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-evaluate after the user visits MonetSU settings.
        refresh();
    }

    /**
     * The high-level 13.6 client may cache a previous positive grant.
     * Obtain a fresh server-side authorization decision with the official AIDL
     * interface on the exact Binder delivered to this client, without issuing
     * arbitrary transactions or impersonating any package. The AIDL namespace
     * retains its upstream wire-compatible names.
     */
    private IShizukuService connectedService() {
        if (!attached || !MonetSU.pingBinder()) {
            throw new IllegalStateException("Service is disconnected");
        }
        IBinder binder = MonetSU.getBinder();
        if (binder == null) {
            throw new IllegalStateException("Service is disconnected");
        }
        return IShizukuService.Stub.asInterface(binder);
    }

    private void requestAuthorization() {
        if (pendingRequest != 0) return;
        try {
            IShizukuService service = connectedService();
            // A fresh grant check is authoritative; do not repeatedly prompt after denial.
            if (service.checkSelfPermission() || service.shouldShowRequestPermissionRationale()) {
                refresh();
                return;
            }
            pendingRequest = NEXT_REQUEST.incrementAndGet();
            refresh();
            // The only permission request occurs in this user-initiated button handler.
            if (pendingRequest != 0 && attached && MonetSU.pingBinder()) {
                MonetSU.requestPermission(pendingRequest);
            }
        } catch (RemoteException | RuntimeException error) {
            showUnavailable();
        }
    }

    private void readServiceInformation() {
        details.setText("");
        try {
            IShizukuService service = connectedService();
            if (!service.checkSelfPermission()) {
                refresh();
                return;
            }
            // These read-only methods also enforce caller authorization on the server.
            // Use the received interface rather than cached metadata so a revocation
            // between the check and read fails closed.
            int version = service.getVersion();
            int uid = service.getUid();
            if (!service.checkSelfPermission()) {
                refresh();
                return;
            }
            details.setText(getString(R.string.service_information, version, uid));
        } catch (RemoteException | RuntimeException error) {
            showUnavailable();
        }
    }

    private void refresh() {
        if (status == null || destroyed) return;
        details.setText("");
        authorize.setEnabled(false);
        readInfo.setEnabled(false);
        if (!attached || !MonetSU.pingBinder()) {
            pendingRequest = 0;
            status.setText(R.string.service_disconnected);
            return;
        }
        try {
            IShizukuService service = connectedService();
            if (service.checkSelfPermission()) {
                pendingRequest = 0;
                status.setText(R.string.authorization_granted);
                readInfo.setEnabled(true);
            } else if (pendingRequest != 0) {
                status.setText(R.string.authorization_pending);
            } else if (service.shouldShowRequestPermissionRationale()) {
                status.setText(R.string.authorization_denied);
            } else {
                status.setText(R.string.authorization_required);
                authorize.setEnabled(true);
            }
        } catch (RemoteException | RuntimeException error) {
            showUnavailable();
        }
    }

    private void showUnavailable() {
        pendingRequest = 0;
        details.setText("");
        authorize.setEnabled(false);
        readInfo.setEnabled(false);
        status.setText(R.string.service_unavailable);
    }

    @Override
    protected void onDestroy() {
        destroyed = true;
        MonetSU.removeBinderReceivedListener(binderReceived);
        MonetSU.removeBinderDeadListener(binderDead);
        MonetSU.removeRequestPermissionResultListener(permissionResult);
        super.onDestroy();
    }
}
