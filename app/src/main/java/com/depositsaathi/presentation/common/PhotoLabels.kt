package com.depositsaathi.presentation.common

import androidx.annotation.StringRes
import com.depositsaathi.R
import com.depositsaathi.domain.model.PhotoArea
import com.depositsaathi.domain.model.PhotoPhase

@get:StringRes
val PhotoArea.label: Int
    get() = when (this) {
        PhotoArea.LIVING -> R.string.area_living
        PhotoArea.BEDROOM -> R.string.area_bedroom
        PhotoArea.KITCHEN -> R.string.area_kitchen
        PhotoArea.BATHROOM -> R.string.area_bathroom
        PhotoArea.BALCONY -> R.string.area_balcony
        PhotoArea.OTHER -> R.string.area_other
    }

@get:StringRes
val PhotoPhase.label: Int
    get() = when (this) {
        PhotoPhase.MOVE_IN -> R.string.phase_move_in
        PhotoPhase.MOVE_OUT -> R.string.phase_move_out
    }
