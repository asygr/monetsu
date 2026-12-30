// Modified for MonetSU by MonetCarlos. See NOTICE.
package com.monetcarlos.monetsu.manager.adb

import android.content.Context
import android.net.Network
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.Observer
import java.io.IOException
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket

@RequiresApi(Build.VERSION_CODES.R)
class AdbMdns(
    private val context: Context, private val serviceType: String,
    private val observer: Observer<Int>
) {

    private var registered = false
    @Volatile private var running = false
    private var serviceName: String? = null
    private val resolutions = MdnsResolutionPolicy()
    private data class PendingResolution(val info: NsdServiceInfo, val token: Long)
    private val pending = LinkedHashMap<String, PendingResolution>()
    private var resolving: PendingResolution? = null
    private val listener = DiscoveryListener(this)
    private val nsdManager: NsdManager = context.getSystemService(NsdManager::class.java)

    @Volatile var discoveryFailed: ((Int) -> Unit)? = null

    @Synchronized
    fun start(network: Network? = null) {
        if (running) return
        running = true
        if (!registered) {
            if (Build.VERSION.SDK_INT >= 33 && network != null) {
                nsdManager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, network, context.mainExecutor, listener)
            } else {
                nsdManager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
            }
        }
    }

    @Synchronized
    fun stop() {
        if (!running) return
        running = false
        serviceName = null
        resolutions.clear()
        pending.clear()
        resolving = null
        if (registered) nsdManager.stopServiceDiscovery(listener)
    }

    @Synchronized
    private fun onDiscoveryStart() {
        registered = true
        // stop() can arrive before the framework confirms registration.
        if (!running) runCatching { nsdManager.stopServiceDiscovery(listener) }
    }

    @Synchronized
    private fun onDiscoveryStop() {
        val hadResult = running && serviceName != null
        registered = false
        running = false
        serviceName = null
        resolutions.clear()
        pending.clear()
        resolving = null
        if (hadResult) observer.onChanged(-1)
    }

    private fun onDiscoveryFailed(errorCode: Int) {
        onDiscoveryStop()
        discoveryFailed?.invoke(errorCode)
    }

    @Synchronized
    private fun onServiceFound(info: NsdServiceInfo) {
        if (!running) return
        // A pairing advertisement must be explicitly of the pairing type;
        // retain the existing TLS-connect route on OEMs omitting this field.
        val announcedType = info.serviceType
        if ((serviceType == TLS_PAIRING || !announcedType.isNullOrBlank()) &&
            !MdnsResolutionPolicy.sameServiceType(serviceType, announcedType)) return
        val token = resolutions.found(info.serviceName)
        pending[info.serviceName] = PendingResolution(info, token)
        resolveNext()
    }

    // Android may reject a concurrent legacy resolveService call. Drain one
    // request at a time, and skip advertisements lost while waiting in line.
    private fun resolveNext() {
        if (!running || resolving != null) return
        while (pending.isNotEmpty()) {
            val first = pending.entries.first()
            val request = first.value
            pending.remove(first.key)
            if (!resolutions.current(request.info.serviceName, request.token)) continue
            resolving = request
            try {
                nsdManager.resolveService(request.info, ResolveListener(this, request.info.serviceName, request.token))
                return
            } catch (_: RuntimeException) {
                resolving = null
            }
        }
    }

    @Synchronized
    private fun onResolveFinished(advertisedName: String, token: Long, resolvedService: NsdServiceInfo?) {
        val current = resolving ?: return
        // An earlier discovery or resolution must not release a newer request.
        if (current.info.serviceName != advertisedName || current.token != token) return
        resolving = null
        if (resolvedService != null) onServiceResolved(resolvedService, advertisedName, token)
        resolveNext()
    }

    @Synchronized
    private fun onServiceLost(info: NsdServiceInfo) {
        if (!running) return
        resolutions.lost(info.serviceName)
        pending.remove(info.serviceName)
        if (info.serviceName == serviceName) {
            serviceName = null
            observer.onChanged(-1)
        }
    }

    @Synchronized
    private fun onServiceResolved(resolvedService: NsdServiceInfo, advertisedName: String, token: Long) {
        if (!running || resolvedService.serviceName != advertisedName ||
            !resolutions.current(advertisedName, token) ||
            resolvedService.port !in 1..65535) return
        // Some Android versions omit the service type from the resolved
        // object; the original, typed advertisement and token already bind
        // this lookup. A reported but different type is never accepted.
        val resolvedType = resolvedService.serviceType
        if (!resolvedType.isNullOrBlank() &&
            !MdnsResolutionPolicy.sameServiceType(serviceType, resolvedType)) return
        val host = resolvedService.host?.hostAddress ?: return
        if (runCatching {
                NetworkInterface.getNetworkInterfaces().asSequence().any { networkInterface ->
                    networkInterface.inetAddresses.asSequence().any { host == it.hostAddress }
                }
            }.getOrDefault(false) && isPortAvailable(resolvedService.port)
        ) {
            if (serviceName != null && serviceName != resolvedService.serviceName) {
                observer.onChanged(-1)
            }
            serviceName = resolvedService.serviceName
            observer.onChanged(resolvedService.port)
        }
    }

    private fun isPortAvailable(port: Int) = try {
        ServerSocket().use {
            it.bind(InetSocketAddress("127.0.0.1", port), 1)
            false
        }
    } catch (e: IOException) {
        true
    }

    internal class DiscoveryListener(private val adbMdns: AdbMdns) : NsdManager.DiscoveryListener {
        override fun onDiscoveryStarted(serviceType: String) {
            Log.v(TAG, "onDiscoveryStarted: $serviceType")

            adbMdns.onDiscoveryStart()
        }

        override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
            Log.v(TAG, "onStartDiscoveryFailed: $serviceType, $errorCode")
            adbMdns.onDiscoveryFailed(errorCode)
        }

        override fun onDiscoveryStopped(serviceType: String) {
            Log.v(TAG, "onDiscoveryStopped: $serviceType")

            adbMdns.onDiscoveryStop()
        }

        override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
            Log.v(TAG, "onStopDiscoveryFailed: $serviceType, $errorCode")
        }

        override fun onServiceFound(serviceInfo: NsdServiceInfo) {
            Log.v(TAG, "onServiceFound: ${serviceInfo.serviceName}")

            adbMdns.onServiceFound(serviceInfo)
        }

        override fun onServiceLost(serviceInfo: NsdServiceInfo) {
            Log.v(TAG, "onServiceLost: ${serviceInfo.serviceName}")

            adbMdns.onServiceLost(serviceInfo)
        }
    }

    internal class ResolveListener(private val adbMdns: AdbMdns, private val advertisedName: String,
                                   private val token: Long) : NsdManager.ResolveListener {
        override fun onResolveFailed(nsdServiceInfo: NsdServiceInfo, i: Int) {
            adbMdns.onResolveFinished(advertisedName, token, null)
        }

        override fun onServiceResolved(nsdServiceInfo: NsdServiceInfo) {
            adbMdns.onResolveFinished(advertisedName, token, nsdServiceInfo)
        }

    }

    companion object {
        const val TLS_CONNECT = "_adb-tls-connect._tcp"
        const val TLS_PAIRING = "_adb-tls-pairing._tcp"
        const val TAG = "AdbMdns"
    }
}
