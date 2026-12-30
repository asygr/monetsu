// Modified for MonetSU by MonetCarlos. See NOTICE.
package com.monetcarlos.monetsu.manager.shell;

import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import rikka.rish.Rish;
import rikka.rish.RishConfig;
import com.monetcarlos.monetsu.MonetSU;
import com.monetcarlos.monetsu.MonetSUApiConstants;

public class Shell extends Rish {

    @Override
    public void requestPermission(Runnable onGrantedRunnable) {
        if (MonetSU.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            onGrantedRunnable.run();
        } else if (MonetSU.shouldShowRequestPermissionRationale()) {
            System.err.println("Permission denied");
            System.err.flush();
            System.exit(1);
        } else {
            MonetSU.addRequestPermissionResultListener(new MonetSU.OnRequestPermissionResultListener() {
                @Override
                public void onRequestPermissionResult(int requestCode, int grantResult) {
                    MonetSU.removeRequestPermissionResultListener(this);

                    if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        onGrantedRunnable.run();
                    } else {
                        System.err.println("Permission denied");
                        System.err.flush();
                        System.exit(1);
                    }
                }
            });
            MonetSU.requestPermission(0);
        }
    }

    public static void main(String[] args, String packageName, IBinder binder, Handler handler) {
        // A raw Binder callback alone is not a completed client attachment.
        // Keep a separate deadline for this stage; never include a human's time
        // responding to the service permission prompt in that deadline.
        final Handler attachmentHandler = handler != null
                ? handler : new Handler(Looper.getMainLooper());
        final Runnable attachmentTimeout = () -> {
            System.err.println("MonetSU service attachment timed out");
            System.err.flush();
            System.exit(1);
        };
        attachmentHandler.postDelayed(attachmentTimeout, 5000);
        RishConfig.init(binder, MonetSUApiConstants.BINDER_DESCRIPTOR, 30000);
        MonetSU.onBinderReceived(binder, packageName);
        MonetSU.addBinderReceivedListenerSticky(() -> {
            attachmentHandler.removeCallbacks(attachmentTimeout);
            int version = MonetSU.getVersion();
            if (version < 12) {
                System.err.println("Rish requires server 12 (running " + version + ")");
                System.err.flush();
                System.exit(1);
            }
            new Shell().start(args);
        });
    }
}
