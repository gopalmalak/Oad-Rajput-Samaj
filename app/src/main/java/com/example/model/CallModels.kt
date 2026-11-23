package com.example.model

enum class CallType(val hindiLabel: String) {
    AUDIO("वॉइस कॉल (Voice Call)"),
    VIDEO("लाइव वीडियो कॉल (Video Call)")
}

enum class CallStatus(val hindiLabel: String) {
    RINGING("रिंग हो रही है (Ringing...)"),
    CONNECTING("कनेक्ट हो रहा है (Connecting...)"),
    CONNECTED("कॉल कनेक्टेड (Connected)"),
    ENDED("कॉल समाप्त (Call Ended)"),
    DECLINED("कॉल अस्वीकृत (Declined)"),
    MISSED("मिस्ड कॉल (Missed)")
}

data class CallIceCandidate(
    val id: String = "",
    val senderUid: String = "",
    val sdpMid: String = "0",
    val sdpMLineIndex: Int = 0,
    val candidate: String = ""
)

data class CallSignalMessage(
    val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val targetUid: String = "",
    val signalType: String = "ICE", // OFFER, ANSWER, ICE
    val sdp: String = "",
    val sdpMid: String = "0",
    val sdpMLineIndex: Int = 0,
    val candidate: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Live Firestore-backed Voice / Video Call Session (1-on-1 or State/District Group Call).
 * All state transitions (RINGING -> CONNECTING -> CONNECTED -> ENDED/DECLINED) sync in real time via Firestore,
 * while two-way real audio & video streams run over WebRTC PeerConnection(s).
 */
data class CallSession(
    val callId: String = "",
    val roomId: String = "",
    val isGroupCall: Boolean = false,
    val callType: CallType = CallType.AUDIO,
    val callerUid: String = "",
    val callerName: String = "",
    val callerPhotoUrl: String? = null,
    val calleeUid: String = "",
    val calleeName: String = "",
    val calleePhotoUrl: String? = null,
    val groupTitle: String = "",
    val participantUids: List<String> = emptyList(),
    val invitedParticipantNames: List<String> = emptyList(),
    val totalGroupMembersCount: Int = 0,
    val activeParticipantUids: List<String> = emptyList(),
    val activeParticipantNames: List<String> = emptyList(),
    val status: CallStatus = CallStatus.RINGING,
    val isIncoming: Boolean = false,
    val sdpOffer: String = "",
    val sdpAnswer: String = "",
    val iceCandidatesCount: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val connectedAtMillis: Long = 0L
) {
    val displayPeerTitle: String
        get() = when {
            isGroupCall && groupTitle.isNotBlank() -> groupTitle
            isIncoming -> callerName.ifBlank { "समाज सदस्य" }
            else -> calleeName.ifBlank { "समाज सदस्य" }
        }

    val displayPeerPhotoUrl: String?
        get() = if (isIncoming) callerPhotoUrl else calleePhotoUrl

    val joinedMembersCount: Int
        get() = activeParticipantUids.distinct().size.coerceAtLeast(if (status == CallStatus.CONNECTED) 1 else 0)

    val resolvedTotalGroupCount: Int
        get() = maxOf(totalGroupMembersCount, participantUids.distinct().size, joinedMembersCount)

    val remainingGroupMembersCount: Int
        get() = (resolvedTotalGroupCount - joinedMembersCount).coerceAtLeast(0)
}
