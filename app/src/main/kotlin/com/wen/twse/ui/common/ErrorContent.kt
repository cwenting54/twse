package com.wen.twse.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.wen.twse.R
import com.wen.twse.data.error.DataError

data class ErrorContent(
    @DrawableRes val icon: Int,
    @StringRes val title: Int,
    @StringRes val message: Int,
)

fun DataError.toErrorContent(): ErrorContent =
    when (this) {
        DataError.NETWORK ->
            ErrorContent(R.drawable.ic_wifi_off, R.string.error_network_title, R.string.error_network_message)
        DataError.TIMEOUT ->
            ErrorContent(R.drawable.ic_wifi_off, R.string.error_timeout_title, R.string.error_timeout_message)
        DataError.SERVER ->
            ErrorContent(R.drawable.ic_error, R.string.error_server_title, R.string.error_server_message)
        DataError.PARSE ->
            ErrorContent(R.drawable.ic_error, R.string.error_parse_title, R.string.error_parse_message)
        DataError.UNKNOWN ->
            ErrorContent(R.drawable.ic_error, R.string.error_unknown_title, R.string.error_unknown_message)
    }