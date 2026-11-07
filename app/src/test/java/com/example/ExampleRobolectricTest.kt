package com.example

import com.example.config.AppConfig
import com.example.config.BengaliFormat
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleRobolectricTest {

    @Test
    fun `verify Dinlipi brand config and Bengali numeral formatting`() {
        assertEquals("Dinlipi", AppConfig.APP_NAME)
        assertEquals("দিনলিপি", AppConfig.APP_NAME_BN)
        assertEquals(
            "এই হিসাব শুধু নিজের অভ্যাস ও কাজের মূল্যায়নের জন্য। আল্লাহর কাছে আমলের প্রকৃত মূল্য একমাত্র আল্লাহই জানেন।",
            AppConfig.SCALE_DISCLAIMER
        )
        assertEquals("৩০", BengaliFormat.number(30))
        assertEquals("৳১০০০", BengaliFormat.currency(1000.0))
    }
}
