package com.example.model

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

/**
 * Centralized Backend Data Repository & State Persistence Manager for Oad Rajput Samaj App.
 * Maintains live reactive StateFlows and persists user-created records to SharedPreferences JSON storage.
 */
object SamajRepository {

    private const val PREFS_NAME = "oad_rajput_samaj_repository_v1"
    private const val KEY_BLOOD_DONORS = "blood_donors_json"
    private const val KEY_BLOOD_SOS = "blood_sos_json"
    private const val KEY_MATRIMONY = "matrimony_profiles_json"
    private const val KEY_JOBS = "job_postings_json"
    private const val KEY_BUSINESSES = "business_listings_json"
    private const val KEY_DHARMASHALA_BOOKINGS = "dharmashala_bookings_json"
    private const val KEY_POLLS = "community_polls_json"
    private const val KEY_USER_BLOOD_GROUP = "user_blood_group"
    private const val KEY_USER_ACTIVE_DONOR = "user_active_donor"
    private const val KEY_USER_DONOR_ALLOW_CALL = "user_donor_allow_call"

    private var prefs: SharedPreferences? = null

    private val _bloodDonorsFlow = MutableStateFlow<List<BloodDonorRecord>>(emptyList())
    val bloodDonorsFlow: StateFlow<List<BloodDonorRecord>> = _bloodDonorsFlow.asStateFlow()

    private val _bloodSosRequestsFlow = MutableStateFlow<List<BloodSosRequest>>(emptyList())
    val bloodSosRequestsFlow: StateFlow<List<BloodSosRequest>> = _bloodSosRequestsFlow.asStateFlow()

    private val _matrimonyProfilesFlow = MutableStateFlow<List<MatrimonyProfile>>(emptyList())
    val matrimonyProfilesFlow: StateFlow<List<MatrimonyProfile>> = _matrimonyProfilesFlow.asStateFlow()

    private val _jobPostingsFlow = MutableStateFlow<List<JobPosting>>(emptyList())
    val jobPostingsFlow: StateFlow<List<JobPosting>> = _jobPostingsFlow.asStateFlow()

    private val _businessListingsFlow = MutableStateFlow<List<BusinessListing>>(emptyList())
    val businessListingsFlow: StateFlow<List<BusinessListing>> = _businessListingsFlow.asStateFlow()

    private val _dharmashalaListingsFlow = MutableStateFlow<List<DharmashalaStayListing>>(emptyList())
    val dharmashalaListingsFlow: StateFlow<List<DharmashalaStayListing>> = _dharmashalaListingsFlow.asStateFlow()

    private val _dharmashalaBookingsFlow = MutableStateFlow<List<DharmashalaBooking>>(emptyList())
    val dharmashalaBookingsFlow: StateFlow<List<DharmashalaBooking>> = _dharmashalaBookingsFlow.asStateFlow()

    private val _pollRecordsFlow = MutableStateFlow<List<PollRecord>>(emptyList())
    val pollRecordsFlow: StateFlow<List<PollRecord>> = _pollRecordsFlow.asStateFlow()

    private val _donationCausesFlow = MutableStateFlow<List<DonationCauseItem>>(emptyList())
    val donationCausesFlow: StateFlow<List<DonationCauseItem>> = _donationCausesFlow.asStateFlow()

    private val _donationReceiptsFlow = MutableStateFlow<List<DigitalDonationReceipt>>(emptyList())
    val donationReceiptsFlow: StateFlow<List<DigitalDonationReceipt>> = _donationReceiptsFlow.asStateFlow()

    private val _calendarEventsFlow = MutableStateFlow<List<SamajCalendarEvent>>(emptyList())
    val calendarEventsFlow: StateFlow<List<SamajCalendarEvent>> = _calendarEventsFlow.asStateFlow()

    private val _condolenceNoticesFlow = MutableStateFlow<List<CondolenceNotice>>(emptyList())
    val condolenceNoticesFlow: StateFlow<List<CondolenceNotice>> = _condolenceNoticesFlow.asStateFlow()

    private val _currentUserBloodGroupFlow = MutableStateFlow(BloodGroup.O_POS)
    val currentUserBloodGroupFlow: StateFlow<BloodGroup> = _currentUserBloodGroupFlow.asStateFlow()

    private val _isCurrentUserActiveDonorFlow = MutableStateFlow(false)
    val isCurrentUserActiveDonorFlow: StateFlow<Boolean> = _isCurrentUserActiveDonorFlow.asStateFlow()

    private val _currentUserAllowBloodCallFlow = MutableStateFlow(false)
    val currentUserAllowBloodCallFlow: StateFlow<Boolean> = _currentUserAllowBloodCallFlow.asStateFlow()

    private fun android.content.SharedPreferences.safeString(key: String): String? =
        runCatching {
            val allVal = all[key]
            when (allVal) {
                is String -> allVal
                else -> getString(key, null)
            }
        }.getOrNull()

    private fun android.content.SharedPreferences.safeBool(key: String, default: Boolean): Boolean =
        runCatching {
            when (val raw = all[key]) {
                is Boolean -> raw
                is String -> raw.trim().equals("true", ignoreCase = true) || raw.trim() == "1"
                is Number -> raw.toLong() != 0L
                else -> getBoolean(key, default)
            }
        }.getOrDefault(default)

    /**
     * Initializes local SharedPreferences persistence and restores any previously saved records.
     */
    fun initPersistence(context: Context) {
        val sharedPrefs = runCatching {
            (context.applicationContext ?: context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }.getOrNull() ?: return
        if (prefs === sharedPrefs) return
        prefs = sharedPrefs

        sharedPrefs.safeString(KEY_USER_BLOOD_GROUP)?.let { savedBg ->
            runCatching { _currentUserBloodGroupFlow.value = BloodGroup.fromLabel(savedBg) }
        }
        if (runCatching { sharedPrefs.contains(KEY_USER_ACTIVE_DONOR) }.getOrDefault(false)) {
            _isCurrentUserActiveDonorFlow.value = sharedPrefs.safeBool(KEY_USER_ACTIVE_DONOR, true)
        }
        if (runCatching { sharedPrefs.contains(KEY_USER_DONOR_ALLOW_CALL) }.getOrDefault(false)) {
            _currentUserAllowBloodCallFlow.value = sharedPrefs.safeBool(KEY_USER_DONOR_ALLOW_CALL, true)
        }

        // Restore persisted lists if present
        sharedPrefs.safeString(KEY_BLOOD_DONORS)?.let { json ->
            runCatching { decodeBloodDonors(json) }.getOrNull()?.takeIf { it.isNotEmpty() }?.let {
                _bloodDonorsFlow.value = it
            }
        }
        sharedPrefs.safeString(KEY_MATRIMONY)?.let { json ->
            runCatching { decodeMatrimonyProfiles(json) }.getOrNull()?.takeIf { it.isNotEmpty() }?.let {
                _matrimonyProfilesFlow.value = it
            }
        }
        sharedPrefs.safeString(KEY_JOBS)?.let { json ->
            runCatching { decodeJobPostings(json) }.getOrNull()?.takeIf { it.isNotEmpty() }?.let {
                _jobPostingsFlow.value = it
            }
        }
        sharedPrefs.safeString(KEY_BUSINESSES)?.let { json ->
            runCatching { decodeBusinessListings(json) }.getOrNull()?.takeIf { it.isNotEmpty() }?.let {
                _businessListingsFlow.value = it
            }
        }
        sharedPrefs.safeString(KEY_DHARMASHALA_BOOKINGS)?.let { json ->
            runCatching { decodeDharmashalaBookings(json) }.getOrNull()?.takeIf { it.isNotEmpty() }?.let {
                _dharmashalaBookingsFlow.value = it
            }
        }
        sharedPrefs.safeString(KEY_POLLS)?.let { json ->
            runCatching { decodePollRecords(json) }.getOrNull()?.takeIf { it.isNotEmpty() }?.let {
                _pollRecordsFlow.value = it
            }
        }
    }

    // ========================================================================
    // 1. BLOOD DONOR & EMERGENCY SOS REPOSITORY OPERATIONS
    // ========================================================================

    fun upsertCurrentUserBloodDonor(
        user: SamajMember,
        bloodGroup: BloodGroup,
        isAvailable: Boolean,
        allowCall: Boolean = _currentUserAllowBloodCallFlow.value
    ): List<BloodDonorRecord> {
        _currentUserBloodGroupFlow.value = bloodGroup
        _isCurrentUserActiveDonorFlow.value = isAvailable
        _currentUserAllowBloodCallFlow.value = allowCall

        val existingCount = _bloodDonorsFlow.value.firstOrNull {
            it.isCurrentUser || it.memberId == user.uid
        }?.totalDonationsCount ?: 0

        val updatedDonorRecord = BloodDonorRecord(
            id = user.uid.ifBlank { "donor_current" },
            donorName = user.fullName.ifBlank { "सदस्य" },
            bloodGroup = bloodGroup,
            age = user.age,
            state = user.state,
            district = user.district,
            cityOrVillage = listOf(user.tehsilOrCity, user.villageOrWard).filter { it.isNotBlank() }.joinToString(", "),
            isAvailableNow = isAvailable,
            lastDonatedLabel = if (isAvailable) "उपलब्ध रक्तदाता (${bloodGroup.label})" else "अस्थायी रूप से अनुपलब्ध",
            emergencyPhone = if (allowCall) user.publicPhoneIfAllowed else "",
            totalDonationsCount = existingCount,
            isCurrentUser = true,
            memberId = user.uid,
            tehsil = user.tehsilOrCity,
            allowCall = allowCall
        )

        _bloodDonorsFlow.update { currentList ->
            val exists = currentList.any { it.isCurrentUser || it.id == "donor_current" || it.memberId == user.uid }
            if (exists) {
                currentList.map { donor ->
                    if (donor.isCurrentUser || donor.id == "donor_current" || donor.memberId == user.uid) {
                        updatedDonorRecord
                    } else {
                        donor
                    }
                }
            } else {
                listOf(updatedDonorRecord) + currentList
            }
        }

        prefs?.edit()
            ?.putString(KEY_USER_BLOOD_GROUP, bloodGroup.label)
            ?.putBoolean(KEY_USER_ACTIVE_DONOR, isAvailable)
            ?.putBoolean(KEY_USER_DONOR_ALLOW_CALL, allowCall)
            ?.putString(KEY_BLOOD_DONORS, encodeBloodDonors(_bloodDonorsFlow.value))
            ?.apply()

        return _bloodDonorsFlow.value
    }

    fun addBloodSosRequest(request: BloodSosRequest): List<BloodSosRequest> {
        _bloodSosRequestsFlow.update { listOf(request) + it }
        return _bloodSosRequestsFlow.value
    }

    // ========================================================================
    // 2. MATRIMONY REPOSITORY OPERATIONS
    // ========================================================================

    fun addMatrimonyProfile(profile: MatrimonyProfile): List<MatrimonyProfile> {
        _matrimonyProfilesFlow.update { listOf(profile) + it }
        prefs?.edit()?.putString(KEY_MATRIMONY, encodeMatrimonyProfiles(_matrimonyProfilesFlow.value))?.apply()
        return _matrimonyProfilesFlow.value
    }

    fun toggleMatrimonyShortlist(profileId: String): List<MatrimonyProfile> {
        _matrimonyProfilesFlow.update { list ->
            list.map { p -> if (p.id == profileId) p.copy(isShortlisted = !p.isShortlisted) else p }
        }
        prefs?.edit()?.putString(KEY_MATRIMONY, encodeMatrimonyProfiles(_matrimonyProfilesFlow.value))?.apply()
        return _matrimonyProfilesFlow.value
    }

    // ========================================================================
    // 3. JOBS & BUSINESS DIRECTORY REPOSITORY OPERATIONS
    // ========================================================================

    fun addJobPosting(job: JobPosting): List<JobPosting> {
        _jobPostingsFlow.update { listOf(job) + it }
        prefs?.edit()?.putString(KEY_JOBS, encodeJobPostings(_jobPostingsFlow.value))?.apply()
        return _jobPostingsFlow.value
    }

    fun markJobApplied(jobId: String): List<JobPosting> {
        _jobPostingsFlow.update { list ->
            list.map { j -> if (j.id == jobId) j.copy(isApplied = true) else j }
        }
        prefs?.edit()?.putString(KEY_JOBS, encodeJobPostings(_jobPostingsFlow.value))?.apply()
        return _jobPostingsFlow.value
    }

    fun addBusinessListing(business: BusinessListing): List<BusinessListing> {
        _businessListingsFlow.update { listOf(business) + it }
        prefs?.edit()?.putString(KEY_BUSINESSES, encodeBusinessListings(_businessListingsFlow.value))?.apply()
        return _businessListingsFlow.value
    }

    // ========================================================================
    // 4. DHARMASHALA & HOSTEL BOOKING REPOSITORY OPERATIONS
    // ========================================================================

    fun createDharmashalaBooking(
        facilityId: String,
        guestName: String,
        checkInDate: String,
        checkOutDate: String,
        guestsOrBedsCount: Int,
        purpose: String,
        roomTypeLabel: String = "परिवार AC/Non-AC कक्ष"
    ): Pair<List<DharmashalaStayListing>, List<DharmashalaBooking>> {
        val facility = _dharmashalaListingsFlow.value.find { it.id == facilityId }
            ?: _dharmashalaListingsFlow.value.firstOrNull()
            ?: return _dharmashalaListingsFlow.value to _dharmashalaBookingsFlow.value
        val cleanCount = guestsOrBedsCount.coerceIn(1, 10)
        val bookingRef = "BK-OAD-${(1000..9999).random()}"

        val newBooking = DharmashalaBookingRecord(
            bookingRefId = bookingRef,
            facilityId = facility.id,
            facilityNameHindi = facility.nameHindi,
            cityStateHindi = "${facility.cityHindi}, ${facility.stateHindi}",
            guestNameHindi = guestName,
            checkInDateHindi = checkInDate,
            checkOutDateHindi = checkOutDate,
            guestsOrBedsCount = cleanCount,
            purposeHindi = purpose,
            totalEstimatedFeeLabel = "₹${facility.tariffPerUnitInr * cleanCount} (समाज रियायती शुल्क)",
            statusBadgeHindi = "बुकिंग कन्फर्म ✓ (समिति स्वीकृत)",
            roomType = "$roomTypeLabel ($cleanCount कक्ष/बेड)"
        )

        _dharmashalaListingsFlow.update { list ->
            list.map { item ->
                if (item.id == facility.id) {
                    item.copy(availableRoomsOrBeds = (item.availableRoomsOrBeds - 1).coerceAtLeast(1))
                } else {
                    item
                }
            }
        }

        _dharmashalaBookingsFlow.update { listOf(newBooking) + it }
        prefs?.edit()
            ?.putString(KEY_DHARMASHALA_BOOKINGS, encodeDharmashalaBookings(_dharmashalaBookingsFlow.value))
            ?.apply()

        return _dharmashalaListingsFlow.value to _dharmashalaBookingsFlow.value
    }

    // ========================================================================
    // 5. COMMUNITY PANCHAYAT POLLS & VOTING REPOSITORY OPERATIONS
    // ========================================================================

    fun castVoteInPoll(pollId: String, optionId: String, voterUserId: String): List<PollRecord> {
        _pollRecordsFlow.update { list ->
            list.map { poll ->
                if (poll.id == pollId) {
                    val prevOptionId = poll.selectedOptionId
                    if (prevOptionId == optionId) return@map poll
                    val updatedOptions = poll.options.map { opt ->
                        when (opt.optionId) {
                            optionId -> opt.copy(votesCount = opt.votesCount + 1)
                            prevOptionId -> opt.copy(votesCount = (opt.votesCount - 1).coerceAtLeast(0))
                            else -> opt
                        }
                    }
                    poll.copy(
                        options = updatedOptions,
                        selectedOptionId = optionId,
                        votedUserIds = poll.votedUserIds + voterUserId
                    )
                } else {
                    poll
                }
            }
        }
        prefs?.edit()?.putString(KEY_POLLS, encodePollRecords(_pollRecordsFlow.value))?.apply()
        return _pollRecordsFlow.value
    }

    fun addPollRecord(newPoll: PollRecord): List<PollRecord> {
        _pollRecordsFlow.update { listOf(newPoll) + it }
        prefs?.edit()?.putString(KEY_POLLS, encodePollRecords(_pollRecordsFlow.value))?.apply()
        return _pollRecordsFlow.value
    }

    // ========================================================================
    // 6. DONATIONS & CONDOLENCE REPOSITORY OPERATIONS
    // ========================================================================

    fun recordDonationAndReceipt(
        causeId: String,
        amountInr: Int,
        newReceipt: DigitalDonationReceipt
    ): Pair<List<DonationCauseItem>, List<DigitalDonationReceipt>> {
        _donationCausesFlow.update { list ->
            list.map { cause ->
                if (cause.id == causeId) {
                    cause.copy(
                        raisedAmountInr = cause.raisedAmountInr + amountInr.toLong(),
                        donorsCount = cause.donorsCount + 1
                    )
                } else {
                    cause
                }
            }
        }
        _donationReceiptsFlow.update { listOf(newReceipt) + it }
        return _donationCausesFlow.value to _donationReceiptsFlow.value
    }

    fun addCondolenceNotice(notice: CondolenceNotice): List<CondolenceNotice> {
        _condolenceNoticesFlow.update { listOf(notice) + it }
        return _condolenceNoticesFlow.value
    }

    // ========================================================================
    // JSON SERIALIZATION HELPERS FOR LOCAL PERSISTENCE
    // ========================================================================

    private fun encodeBloodDonors(list: List<BloodDonorRecord>): String {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("donorName", d.donorName)
                    put("bloodGroup", d.bloodGroup.name)
                    put("age", d.age)
                    put("state", d.state)
                    put("district", d.district)
                    put("cityOrVillage", d.cityOrVillage)
                    put("isAvailableNow", d.isAvailableNow)
                    put("lastDonatedLabel", d.lastDonatedLabel)
                    put("emergencyPhone", d.emergencyPhone)
                    put("totalDonationsCount", d.totalDonationsCount)
                    put("isCurrentUser", d.isCurrentUser)
                    put("memberId", d.memberId)
                    put("tehsil", d.tehsil)
                    put("allowCall", d.allowCall)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeBloodDonors(json: String): List<BloodDonorRecord> {
        val arr = JSONArray(json)
        val result = mutableListOf<BloodDonorRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                BloodDonorRecord(
                    id = o.optString("id"),
                    donorName = o.optString("donorName"),
                    bloodGroup = BloodGroup.fromLabel(o.optString("bloodGroup", "O_POS")),
                    age = o.optInt("age", 0),
                    state = o.optString("state"),
                    district = o.optString("district"),
                    cityOrVillage = o.optString("cityOrVillage"),
                    isAvailableNow = o.optBoolean("isAvailableNow", true),
                    lastDonatedLabel = o.optString("lastDonatedLabel"),
                    emergencyPhone = o.optString("emergencyPhone"),
                    totalDonationsCount = o.optInt("totalDonationsCount", 0),
                    isCurrentUser = o.optBoolean("isCurrentUser", false),
                    memberId = o.optString("memberId", o.optString("id")),
                    tehsil = o.optString("tehsil", o.optString("cityOrVillage")),
                    allowCall = o.optBoolean("allowCall", true)
                )
            )
        }
        return result
    }

    private fun encodeMatrimonyProfiles(list: List<MatrimonyProfile>): String {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("fullName", p.fullName)
                    put("gender", p.gender.name)
                    put("age", p.age)
                    put("heightText", p.heightText)
                    put("gotraSelf", p.gotraSelf)
                    put("gotraNanihal", p.gotraNanihal)
                    put("education", p.education)
                    put("occupation", p.occupation)
                    put("annualIncomeLabel", p.annualIncomeLabel)
                    put("district", p.district)
                    put("state", p.state)
                    put("manglikStatus", p.manglikStatus.name)
                    put("birthTimeAndPlace", p.birthTimeAndPlace)
                    put("fatherNameAndOccupation", p.fatherNameAndOccupation)
                    put("motherName", p.motherName)
                    put("familyBackground", p.familyBackground)
                    put("guardianRelation", p.guardianRelation)
                    put("guardianPermissionForPhone", p.guardianPermissionForPhone)
                    put("guardianPhoneText", p.guardianPhoneText)
                    put("avatarStyleId", p.avatarStyleId)
                    put("isShortlisted", p.isShortlisted)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeMatrimonyProfiles(json: String): List<MatrimonyProfile> {
        val arr = JSONArray(json)
        val result = mutableListOf<MatrimonyProfile>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                MatrimonyProfile(
                    id = o.optString("id"),
                    fullName = o.optString("fullName"),
                    gender = runCatching { MatrimonyGender.valueOf(o.optString("gender")) }.getOrDefault(MatrimonyGender.GROOM),
                    age = o.optInt("age", 26),
                    heightText = o.optString("heightText", "5'8\""),
                    gotraSelf = o.optString("gotraSelf"),
                    gotraNanihal = o.optString("gotraNanihal"),
                    education = o.optString("education"),
                    occupation = o.optString("occupation"),
                    annualIncomeLabel = o.optString("annualIncomeLabel"),
                    district = o.optString("district"),
                    state = o.optString("state"),
                    manglikStatus = runCatching { ManglikStatus.valueOf(o.optString("manglikStatus")) }.getOrDefault(ManglikStatus.NON_MANGLIK),
                    birthTimeAndPlace = o.optString("birthTimeAndPlace"),
                    fatherNameAndOccupation = o.optString("fatherNameAndOccupation"),
                    motherName = o.optString("motherName"),
                    familyBackground = o.optString("familyBackground"),
                    guardianRelation = o.optString("guardianRelation"),
                    guardianPermissionForPhone = o.optBoolean("guardianPermissionForPhone", true),
                    guardianPhoneText = o.optString("guardianPhoneText"),
                    avatarStyleId = o.optInt("avatarStyleId", 1),
                    isShortlisted = o.optBoolean("isShortlisted", false)
                )
            )
        }
        return result
    }

    private fun encodeJobPostings(list: List<JobPosting>): String {
        val arr = JSONArray()
        list.forEach { j ->
            arr.put(
                JSONObject().apply {
                    put("id", j.id)
                    put("titleHindi", j.titleHindi)
                    put("companyOrProjectName", j.companyOrProjectName)
                    put("location", j.location)
                    put("category", j.category.name)
                    put("salaryRange", j.salaryRange)
                    put("experienceRequired", j.experienceRequired)
                    put("descriptionHindi", j.descriptionHindi)
                    put("postedByMemberName", j.postedByMemberName)
                    put("postedByDesignation", j.postedByDesignation)
                    put("contactPhone", j.contactPhone)
                    put("timeAgo", j.timeAgo)
                    put("isApplied", j.isApplied)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeJobPostings(json: String): List<JobPosting> {
        val arr = JSONArray(json)
        val result = mutableListOf<JobPosting>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                SamajJobListing(
                    id = o.optString("id"),
                    titleHindi = o.optString("titleHindi"),
                    companyOrProjectName = o.optString("companyOrProjectName"),
                    location = o.optString("location"),
                    category = runCatching { JobCategory.valueOf(o.optString("category")) }.getOrDefault(JobCategory.CIVIL_ENGINEERING),
                    salaryRange = o.optString("salaryRange"),
                    experienceRequired = o.optString("experienceRequired"),
                    descriptionHindi = o.optString("descriptionHindi"),
                    postedByMemberName = o.optString("postedByMemberName"),
                    postedByDesignation = o.optString("postedByDesignation"),
                    contactPhone = o.optString("contactPhone"),
                    timeAgo = o.optString("timeAgo"),
                    isApplied = o.optBoolean("isApplied", false)
                )
            )
        }
        return result
    }

    private fun encodeBusinessListings(list: List<BusinessListing>): String {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("businessNameHindi", b.businessNameHindi)
                    put("categoryLabel", b.categoryLabel)
                    put("ownerName", b.ownerName)
                    put("gotra", b.gotra)
                    put("city", b.city)
                    put("state", b.state)
                    put("servicesDescription", b.servicesDescription)
                    put("contactPhone", b.contactPhone)
                    put("whatsappAvailable", b.whatsappAvailable)
                    put("isVerifiedSamajEnterprise", b.isVerifiedSamajEnterprise)
                    put("establishedYear", b.establishedYear)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeBusinessListings(json: String): List<BusinessListing> {
        val arr = JSONArray(json)
        val result = mutableListOf<BusinessListing>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                SamajBusinessListing(
                    id = o.optString("id"),
                    businessNameHindi = o.optString("businessNameHindi"),
                    categoryLabel = o.optString("categoryLabel"),
                    ownerName = o.optString("ownerName"),
                    gotra = o.optString("gotra"),
                    city = o.optString("city"),
                    state = o.optString("state"),
                    servicesDescription = o.optString("servicesDescription"),
                    contactPhone = o.optString("contactPhone"),
                    whatsappAvailable = o.optBoolean("whatsappAvailable", true),
                    isVerifiedSamajEnterprise = o.optBoolean("isVerifiedSamajEnterprise", true),
                    establishedYear = o.optString("establishedYear", "2020")
                )
            )
        }
        return result
    }

    private fun encodeDharmashalaBookings(list: List<DharmashalaBooking>): String {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("bookingRefId", b.bookingRefId)
                    put("facilityId", b.facilityId)
                    put("facilityNameHindi", b.facilityNameHindi)
                    put("cityStateHindi", b.cityStateHindi)
                    put("guestNameHindi", b.guestNameHindi)
                    put("checkInDateHindi", b.checkInDateHindi)
                    put("checkOutDateHindi", b.checkOutDateHindi)
                    put("guestsOrBedsCount", b.guestsOrBedsCount)
                    put("purposeHindi", b.purposeHindi)
                    put("totalEstimatedFeeLabel", b.totalEstimatedFeeLabel)
                    put("statusBadgeHindi", b.statusBadgeHindi)
                    put("roomType", b.roomType)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeDharmashalaBookings(json: String): List<DharmashalaBooking> {
        val arr = JSONArray(json)
        val result = mutableListOf<DharmashalaBooking>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                DharmashalaBookingRecord(
                    bookingRefId = o.optString("bookingRefId"),
                    facilityId = o.optString("facilityId"),
                    facilityNameHindi = o.optString("facilityNameHindi"),
                    cityStateHindi = o.optString("cityStateHindi"),
                    guestNameHindi = o.optString("guestNameHindi"),
                    checkInDateHindi = o.optString("checkInDateHindi"),
                    checkOutDateHindi = o.optString("checkOutDateHindi"),
                    guestsOrBedsCount = o.optInt("guestsOrBedsCount", 1),
                    purposeHindi = o.optString("purposeHindi"),
                    totalEstimatedFeeLabel = o.optString("totalEstimatedFeeLabel"),
                    statusBadgeHindi = o.optString("statusBadgeHindi", "बुकिंग कन्फर्म ✓ (समिति स्वीकृत)"),
                    roomType = o.optString("roomType", "परिवार कक्ष")
                )
            )
        }
        return result
    }

    private fun encodePollRecords(list: List<PollRecord>): String {
        val arr = JSONArray()
        list.forEach { p ->
            val optsArr = JSONArray()
            p.options.forEach { opt ->
                optsArr.put(
                    JSONObject().apply {
                        put("optionId", opt.optionId)
                        put("optionTextHindi", opt.optionTextHindi)
                        put("votesCount", opt.votesCount)
                    }
                )
            }
            val votersArr = JSONArray()
            p.votedUserIds.forEach { votersArr.put(it) }
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("titleHindi", p.titleHindi)
                    put("categoryBadgeHindi", p.categoryBadgeHindi)
                    put("proposedByCommitteeHindi", p.proposedByCommitteeHindi)
                    put("deadlineLabelHindi", p.deadlineLabelHindi)
                    put("descriptionHindi", p.descriptionHindi)
                    put("selectedOptionId", p.selectedOptionId ?: "")
                    put("elderConsensusSummaryHindi", p.elderConsensusSummaryHindi)
                    put("options", optsArr)
                    put("votedUserIds", votersArr)
                }
            )
        }
        return arr.toString()
    }

    private fun decodePollRecords(json: String): List<PollRecord> {
        val arr = JSONArray(json)
        val result = mutableListOf<PollRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val optsArr = o.optJSONArray("options") ?: JSONArray()
            val options = mutableListOf<SamajPollOption>()
            for (j in 0 until optsArr.length()) {
                val optObj = optsArr.getJSONObject(j)
                options.add(
                    SamajPollOption(
                        optionId = optObj.optString("optionId"),
                        optionTextHindi = optObj.optString("optionTextHindi"),
                        votesCount = optObj.optInt("votesCount", 0)
                    )
                )
            }
            val votersArr = o.optJSONArray("votedUserIds") ?: JSONArray()
            val voters = mutableSetOf<String>()
            for (k in 0 until votersArr.length()) {
                voters.add(votersArr.optString(k))
            }
            val selOpt = o.optString("selectedOptionId").takeIf { it.isNotBlank() }
            result.add(
                SamajPanchayatPoll(
                    id = o.optString("id"),
                    titleHindi = o.optString("titleHindi"),
                    categoryBadgeHindi = o.optString("categoryBadgeHindi"),
                    proposedByCommitteeHindi = o.optString("proposedByCommitteeHindi"),
                    deadlineLabelHindi = o.optString("deadlineLabelHindi"),
                    descriptionHindi = o.optString("descriptionHindi"),
                    options = options,
                    selectedOptionId = selOpt,
                    elderConsensusSummaryHindi = o.optString("elderConsensusSummaryHindi"),
                    votedUserIds = voters
                )
            )
        }
        return result
    }
}
