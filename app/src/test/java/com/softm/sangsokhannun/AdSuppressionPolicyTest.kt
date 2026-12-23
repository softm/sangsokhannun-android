package com.softm.sangsokhannun

import org.junit.Assert.assertEquals
import org.junit.Test

class AdSuppressionPolicyTest {
    @Test fun onlyReadyNonSensitiveNonPrintingPageMayRequestAds() {
        for (ready in listOf(false, true)) {
            for (sensitive in listOf(false, true)) {
                for (printing in listOf(false, true)) {
                    val allowed = ready && !sensitive && !printing
                    assertEquals("ready=$ready sensitive=$sensitive printing=$printing",
                        !allowed, WebPolicy.shouldSuppressAds(ready, sensitive, printing))
                }
            }
        }
    }
}
