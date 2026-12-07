package com.wen.twse.data.error

import java.io.IOException
import java.net.SocketTimeoutException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class DataErrorTest {

    @Test
    fun `socket timeout maps to TIMEOUT rather than NETWORK`() {
        assertEquals(DataError.TIMEOUT, SocketTimeoutException().toDataError())
    }

    @Test
    fun `other io failures map to NETWORK`() {
        assertEquals(DataError.NETWORK, IOException().toDataError())
    }

    @Test
    fun `http error maps to SERVER`() {
        val error = HttpException(Response.error<Any>(503, "".toResponseBody()))

        assertEquals(DataError.SERVER, error.toDataError())
    }
}