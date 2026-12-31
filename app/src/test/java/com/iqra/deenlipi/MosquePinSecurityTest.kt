package com.iqra.deenlipi

import com.iqra.deenlipi.services.MosqueCloudRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class MosquePinSecurityTest {

    @Test
    fun bengaliAndEnglishDigitsProduceIdenticalPinHash() {
        val enHash = MosqueCloudRepository.hashPinVerifier("RFM451", "DL8252", "1234")
        val bnHash = MosqueCloudRepository.hashPinVerifier("rfm451", "dl8252", "১২৩৪")
        val arHash = MosqueCloudRepository.hashPinVerifier("RFM451", "DL8252", "١٢٣٤")
        assertEquals(64, enHash.length)
        assertEquals(enHash, bnHash)
        assertEquals(enHash, arHash)
    }

    @Test
    fun differentPinsAndMembersProduceDistinctHashes() {
        val h1 = MosqueCloudRepository.hashPinVerifier("RFM451", "DL8252", "1234")
        val h2 = MosqueCloudRepository.hashPinVerifier("RFM451", "DL8252", "4321")
        val h3 = MosqueCloudRepository.hashPinVerifier("RFM451", "DL9999", "1234")
        assertNotEquals(h1, h2)
        assertNotEquals(h1, h3)
    }

    @Test
    fun sanitizeLoginPinConvertsBengaliDigitsCleanly() {
        assertEquals("5678", MosqueCloudRepository.sanitizeLoginPin("৫৬৭৮"))
        assertEquals("1234", MosqueCloudRepository.sanitizeLoginPin("   "))
    }

    @Test
    fun normalizeBdPhoneKeyAndLikelyPhoneCheckHandleFormats() {
        assertEquals("01712345678", MosqueCloudRepository.normalizeBdPhoneKey("+880 1712-345678"))
        assertEquals("01712345678", MosqueCloudRepository.normalizeBdPhoneKey("০১৭১২৩৪৫৬৭৮"))
        assertEquals("", MosqueCloudRepository.normalizeBdPhoneKey("DL8252"))
        assertEquals(true, MosqueCloudRepository.isLikelyPhoneNumber("+8801712345678"))
        assertEquals(true, MosqueCloudRepository.isLikelyPhoneNumber("০১৭১২৩৪৫৬৭৮"))
        assertEquals(false, MosqueCloudRepository.isLikelyPhoneNumber("DL8252"))
    }

    @Test
    fun phonePinHashIsCaseSafeDigitSafeAndPinSensitive() {
        val hLocal = MosqueCloudRepository.hashPhonePinVerifier("RFM451", "01712345678", "5678")
        val hIntl = MosqueCloudRepository.hashPhonePinVerifier("rfm451", "+8801712345678", "৫৬৭৮")
        val hWrongPin = MosqueCloudRepository.hashPhonePinVerifier("RFM451", "01712345678", "1234")
        val hOtherMosque = MosqueCloudRepository.hashPhonePinVerifier("ABC123", "01712345678", "5678")
        assertEquals(64, hLocal.length)
        assertEquals(hLocal, hIntl)
        assertNotEquals(hLocal, hWrongPin)
        assertNotEquals(hLocal, hOtherMosque)
        assertEquals("", MosqueCloudRepository.hashPhonePinVerifier("RFM451", "123", "5678"))
    }
}
