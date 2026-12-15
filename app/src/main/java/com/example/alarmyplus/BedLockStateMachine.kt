package com.example.alarmyplus

/**
 * Conservative alarm state model. It accepts externally computed occupancy evidence;
 * camera pixels alone are not treated as proof of a person.
 */
enum class BedLockState {
    SCHEDULED,
    OCCUPANCY_UNCERTAIN,
    OCCUPIED,
    EMPTY_CANDIDATE,
    BED_EMPTY,
    FINISHED
}

data class OccupancyEvidence(
    val sceneChanged: Boolean,
    val confidence: Float,
    val cameraHealthy: Boolean,
    val calibrationValid: Boolean
)

class BedLockStateMachine(
    private val emptyConfirmSamples: Int = 4,
    private val occupiedConfirmSamples: Int = 2,
    private val minimumConfidence: Float = 0.70f
) {
    var state: BedLockState = BedLockState.SCHEDULED
        private set

    private var emptySamples = 0
    private var changedSamples = 0

    fun beginMonitoring() {
        if (state == BedLockState.SCHEDULED) state = BedLockState.OCCUPANCY_UNCERTAIN
    }

    fun onEvidence(evidence: OccupancyEvidence): BedLockState {
        if (state == BedLockState.FINISHED || state == BedLockState.SCHEDULED) return state
        if (!evidence.cameraHealthy || !evidence.calibrationValid ||
            evidence.confidence < minimumConfidence) {
            emptySamples = 0
            changedSamples = 0
            state = BedLockState.OCCUPANCY_UNCERTAIN
            return state
        }

        if (evidence.sceneChanged) {
            changedSamples++
            emptySamples = 0
            state = if (changedSamples >= occupiedConfirmSamples) {
                BedLockState.OCCUPIED
            } else {
                BedLockState.OCCUPANCY_UNCERTAIN
            }
        } else {
            emptySamples++
            changedSamples = 0
            state = when {
                emptySamples >= emptyConfirmSamples -> BedLockState.BED_EMPTY
                state == BedLockState.BED_EMPTY -> BedLockState.BED_EMPTY
                else -> BedLockState.EMPTY_CANDIDATE
            }
        }
        return state
    }

    fun finish() {
        state = BedLockState.FINISHED
        emptySamples = 0
        changedSamples = 0
    }
}
