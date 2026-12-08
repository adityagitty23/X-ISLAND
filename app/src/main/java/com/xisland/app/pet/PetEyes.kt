package com.xisland.app.pet

internal data class EyeFrame(val current: PetEye, val previous: PetEye? = null, val mix: Float = 1f)
private data class IdleBeat(val eye: PetEye, val lengthMs: Long)
private val idleBeats = listOf(
    IdleBeat(PetEye.BLINK, 3_800), IdleBeat(PetEye.CURIOUS, 1_450),
    IdleBeat(PetEye.BLINK, 3_600), IdleBeat(PetEye.HAPPY, 1_700),
    IdleBeat(PetEye.BLINK, 4_200), IdleBeat(PetEye.WINK, 850),
    IdleBeat(PetEye.BLINK, 3_950), IdleBeat(PetEye.SLEEPY, 1_550)
)
private val idleCycleMs = idleBeats.sumOf { it.lengthMs }
private const val CHANGE_MS = 175f

internal fun idleEyeFrame(elapsedMs: Long): EyeFrame {
    val elapsed = elapsedMs.coerceAtLeast(0)
    var remaining = elapsed % idleCycleMs
    for ((i, beat) in idleBeats.withIndex()) {
        if (remaining >= beat.lengthMs) {
            remaining -= beat.lengthMs
            continue
        }
        if ((elapsed < CHANGE_MS && i == 0) || remaining >= CHANGE_MS) return EyeFrame(beat.eye)
        val linear = remaining / CHANGE_MS
        val eased = linear * linear * (3f - 2f * linear)
        val previous = idleBeats[if (i == 0) idleBeats.lastIndex else i - 1].eye
        return EyeFrame(beat.eye, previous, eased)
    }
    return EyeFrame(PetEye.BLINK)
}

internal fun chooseEyeFrame(manual: PetEye, auto: Boolean, reduced: Boolean,
    activity: PetEye?, tapped: Boolean, idleMs: Long): EyeFrame = when {
    tapped && !reduced -> EyeFrame(PetEye.CURIOUS)
    activity != null -> EyeFrame(activity)
    !auto -> EyeFrame(manual)
    reduced -> EyeFrame(PetEye.BLINK)
    else -> idleEyeFrame(idleMs)
}

internal fun activityEyes(hasAlert: Boolean, charging: Boolean, batteryPercent: Int, completed: Boolean): PetEye? = when {
    hasAlert -> PetEye.SURPRISE
    completed -> PetEye.HAPPY
    charging && batteryPercent == 100 -> PetEye.STAR
    charging -> PetEye.ENERGY
    batteryPercent in 0..15 -> PetEye.SLEEPY
    else -> null
}

internal fun autoEyesMigration(previousManualExpression: String?) = previousManualExpression == null
