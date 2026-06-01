package com.sanariris.oidcauthsample

import android.app.Application
import android.os.Build
import android.os.SystemClock
import dev.lokksmith.Lokksmith
import dev.lokksmith.SingletonLokksmithProvider
import dev.lokksmith.createLokksmith
import kotlin.time.Clock
import kotlin.time.Instant

class OidcApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SingletonLokksmithProvider.set(
            createLokksmith(
                context = this,
                options = Lokksmith.Options(
                    // Use the NTP-synced network clock on API 33+ so that JWT temporal validation
                    // (iat / exp) is accurate even when the device clock drifts.  Lokksmith's
                    // internal auth-flow response handler always retrieves the client with the
                    // default Client.Options (leewaySeconds = 10), so using the correct clock
                    // here is the only effective workaround.
                    timeProvider = networkAwareTimeProvider(),
                ),
            )
        )
    }
}

private fun networkAwareTimeProvider(): suspend () -> Instant = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        runCatching {
            Instant.fromEpochMilliseconds(SystemClock.currentNetworkTimeClock().millis())
        }.getOrElse { Clock.System.now() }
    } else {
        Clock.System.now()
    }
}
