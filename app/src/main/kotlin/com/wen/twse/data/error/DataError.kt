package com.wen.twse.data.error

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

enum class DataError {
    NETWORK,

    TIMEOUT,

    SERVER,

    PARSE,

    UNKNOWN,
}

fun Throwable.toDataError(): DataError =
    when (this) {
        is SocketTimeoutException -> DataError.TIMEOUT
        is IOException -> DataError.NETWORK
        is HttpException -> DataError.SERVER
        is SerializationException -> DataError.PARSE
        else -> DataError.UNKNOWN
    }