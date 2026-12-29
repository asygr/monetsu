package com.monetcarlos.monetsu.manager.starter

/** Post-start opt-in gate. Does not grant authority or validate the TLS endpoint. */
internal object TcpAutoActivationPolicy {
    fun permitted(optedIn: Boolean, allowed: Boolean, tlsPort: Int, sameBinder: Boolean, binderUid: Int): Boolean =
        optedIn && allowed && tlsPort in 1..65535 && sameBinder && (binderUid == 2000 || binderUid == 0)
}
