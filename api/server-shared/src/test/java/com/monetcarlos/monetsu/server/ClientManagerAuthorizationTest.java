package com.monetcarlos.monetsu.server;

import android.os.IBinder;
import android.os.RemoteException;

import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import moe.shizuku.server.IShizukuApplication;

import static org.junit.Assert.*;

/** Tests the real client registry without issuing privileged commands or accessing devices. */
public class ClientManagerAuthorizationTest {
    private static final int UID = 10123;
    private static final int OTHER_USER_UID = 110123;
    private static final int PID = 200;

    private static class MemoryConfig extends ConfigManager {
        final Map<Integer, ConfigPackageEntry> entries = new HashMap<>();
        @Override public ConfigPackageEntry find(int uid) { return entries.get(uid); }
        @Override public void update(int uid, List<String> packages, int mask, int values) {
            final int flags = values & mask;
            entries.put(uid, new ConfigPackageEntry() {
                @Override public boolean isAllowed() { return (flags & FLAG_ALLOWED) != 0; }
                @Override public boolean isDenied() { return (flags & FLAG_DENIED) != 0; }
            });
        }
        @Override public void remove(int uid) { entries.remove(uid); }
    }

    private static class FakeClient {
        final AtomicReference<IBinder.DeathRecipient> death = new AtomicReference<>();
        final IShizukuApplication app;
        FakeClient(boolean dead) {
            IBinder binder = (IBinder) Proxy.newProxyInstance(IBinder.class.getClassLoader(),
                    new Class<?>[]{IBinder.class}, (object, method, args) -> {
                        if ("linkToDeath".equals(method.getName())) {
                            if (dead) throw new RemoteException("test binder already dead");
                            death.set((IBinder.DeathRecipient) args[0]);
                            return null;
                        }
                        throw new UnsupportedOperationException(method.getName());
                    });
            app = (IShizukuApplication) Proxy.newProxyInstance(
                    IShizukuApplication.class.getClassLoader(), new Class<?>[]{IShizukuApplication.class},
                    (object, method, args) -> {
                        if ("asBinder".equals(method.getName())) return binder;
                        throw new UnsupportedOperationException(method.getName());
                    });
        }
    }

    private final MemoryConfig config = new MemoryConfig();
    private final ClientManager<MemoryConfig> registry = new ClientManager<>(config);

    private ClientRecord attach(int uid, int pid, FakeClient app) {
        return registry.addClient(uid, pid, app.app, "test.client", 13);
    }

    @Test public void unattachedCallerIsRejected() {
        assertThrows(IllegalStateException.class, () -> registry.requireClient(UID, PID, true));
    }

    @Test public void attachingDoesNotGrantPermission() {
        ClientRecord record = attach(UID, PID, new FakeClient(false));
        assertNotNull(record);
        assertFalse(record.allowed);
        assertSame(record, registry.requireClient(UID, PID));
        assertThrows(SecurityException.class, () -> registry.requireClient(UID, PID, true));
    }

    @Test public void storedDenialDoesNotGrantPermission() {
        config.update(UID, List.of("test.client"), ConfigManager.MASK_PERMISSION, ConfigManager.FLAG_DENIED);
        assertFalse(attach(UID, PID, new FakeClient(false)).allowed);
        assertThrows(SecurityException.class, () -> registry.requireClient(UID, PID, true));
    }

    @Test public void storedGrantAppliesToCorrectUid() {
        config.update(UID, List.of("test.client"), ConfigManager.MASK_PERMISSION, ConfigManager.FLAG_ALLOWED);
        ClientRecord record = attach(UID, PID, new FakeClient(false));
        assertTrue(record.allowed);
        assertSame(record, registry.requireClient(UID, PID, true));
        ClientRecord other = attach(OTHER_USER_UID, PID + 1, new FakeClient(false));
        assertFalse(other.allowed);
        assertThrows(SecurityException.class, () -> registry.requireClient(OTHER_USER_UID, PID + 1, true));
    }

    @Test public void grantedPidCannotStandInForUnattachedPid() {
        ClientRecord record = attach(UID, PID, new FakeClient(false));
        record.allowed = true;
        assertThrows(IllegalStateException.class, () -> registry.requireClient(UID, PID + 1, true));
        assertThrows(IllegalStateException.class, () -> registry.requireClient(OTHER_USER_UID, PID, true));
    }

    @Test public void changingRecordToDeniedIsImmediatelyEnforced() {
        ClientRecord record = attach(UID, PID, new FakeClient(false));
        record.allowed = true;
        assertSame(record, registry.requireClient(UID, PID, true));
        record.allowed = false;
        assertThrows(SecurityException.class, () -> registry.requireClient(UID, PID, true));
    }

    @Test public void binderDeathRemovesSessionGrant() {
        FakeClient client = new FakeClient(false);
        ClientRecord record = attach(UID, PID, client);
        record.allowed = true;
        assertSame(record, registry.requireClient(UID, PID, true));
        assertNotNull(client.death.get());
        client.death.get().binderDied();
        assertNull(registry.findClient(UID, PID));
        assertThrows(IllegalStateException.class, () -> registry.requireClient(UID, PID, true));
        assertFalse(attach(UID, PID, new FakeClient(false)).allowed);
    }

    @Test public void failedDeathRegistrationDoesNotAttachClient() {
        assertNull(attach(UID, PID, new FakeClient(true)));
        assertNull(registry.findClient(UID, PID));
    }

    @Test public void lookupSeparatesUserAndProcessIdentities() {
        ClientRecord first = attach(UID, PID, new FakeClient(false));
        ClientRecord second = attach(UID, PID + 1, new FakeClient(false));
        ClientRecord third = attach(OTHER_USER_UID, PID + 2, new FakeClient(false));
        assertEquals(2, registry.findClients(UID).size());
        assertTrue(registry.findClients(UID).contains(first));
        assertTrue(registry.findClients(UID).contains(second));
        assertEquals(List.of(third), registry.findClients(OTHER_USER_UID));
    }
}
