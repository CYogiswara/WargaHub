package org.umn.wargahub.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

fun observeInternetConnection(context: Context): Flow<Boolean> = callbackFlow {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as ConnectivityManager

    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            trySend(networkCapabilities.hasValidatedInternet())
        }

        override fun onLost(network: Network) {
            trySend(false)
        }
    }

    manager.registerDefaultNetworkCallback(
        callback,
        Handler(Looper.getMainLooper())
    )

    val currentCapabilities = manager.getNetworkCapabilities(manager.activeNetwork)
    trySend(currentCapabilities?.hasValidatedInternet() == true)

    awaitClose { manager.unregisterNetworkCallback(callback) }
}.distinctUntilChanged()

private fun NetworkCapabilities.hasValidatedInternet(): Boolean =
    hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)