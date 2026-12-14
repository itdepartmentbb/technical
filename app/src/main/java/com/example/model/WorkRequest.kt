package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class RequestType(
    val arabicTitle: String,
    val startTimeLabel: String,
    val endTimeLabel: String,
    val shortSubtitle: String
) {
    INDIVIDUAL_MISSION(
        arabicTitle = "مهمة عمل فردية",
        startTimeLabel = "وقت بداية المهمة",
        endTimeLabel = "وقت نهاية المهمة",
        shortSubtitle = "تكليف بمهمة ميدانية أو إدارية فردية"
    ),
    DAILY_LEAVE(
        arabicTitle = "إجازة يومية",
        startTimeLabel = "وقت بداية الإجازة",
        endTimeLabel = "وقت نهاية الإجازة",
        shortSubtitle = "طلب إجازة ليوم عمل محدد"
    ),
    HOURLY_LEAVE(
        arabicTitle = "إجازة ساعية",
        startTimeLabel = "وقت بداية الساعية",
        endTimeLabel = "وقت نهاية الساعية",
        shortSubtitle = "استئذان بساعات محددة خلال الدوام"
    ),
    UNPAID_LEAVE(
        arabicTitle = "بلا أجر",
        startTimeLabel = "وقت بداية الإجازة بلا أجر",
        endTimeLabel = "وقت نهاية الإجازة بلا أجر",
        shortSubtitle = "طلب إجازة بدون راتب"
    ),
    MEDICAL_REPORT(
        arabicTitle = "تقرير طبي",
        startTimeLabel = "وقت بداية التقرير الطبي",
        endTimeLabel = "وقت نهاية التقرير الطبي",
        shortSubtitle = "تقديم عذر أو تقرير طبي رسمي"
    ),
    GROUP_MISSION(
        arabicTitle = "مهمة عمل جماعية",
        startTimeLabel = "وقت بداية المهمة الجماعية",
        endTimeLabel = "وقت نهاية المهمة الجماعية",
        shortSubtitle = "مهمة عمل مشتركة لفريق أو دائرة"
    ),
    OTHER(
        arabicTitle = "غير ذلك",
        startTimeLabel = "وقت البداية",
        endTimeLabel = "وقت النهاية",
        shortSubtitle = "طلبات إدارية أخرى متنوعة"
    );

    companion object {
        fun fromRaw(raw: String): RequestType =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class RequestStatus(val arabicLabel: String) {
    PENDING_DEPT_HEAD("بانتظار رئيس القسم"),
    PENDING_MANAGER("محال للمدير"),
    APPROVED("معتمد"),
    REJECTED("مرفوض");

    companion object {
        fun fromRaw(raw: String): RequestStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING_DEPT_HEAD
    }
}

@Keep
@IgnoreExtraProperties
data class WorkRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val employeeFullName: String = "",
    val departmentName: String = "",
    val requestType: String = RequestType.INDIVIDUAL_MISSION.name,
    val requestDate: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val reason: String = "",
    val notes: String? = null,
    val status: String = RequestStatus.PENDING_DEPT_HEAD.name,
    val deptHeadNote: String? = null,
    val managerNote: String? = null,
    val createdByEmail: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val deptHeadReviewedAt: Timestamp? = null,
    val managerReviewedAt: Timestamp? = null
) {
    val parsedType: RequestType
        get() = RequestType.fromRaw(requestType)

    val parsedStatus: RequestStatus
        get() = RequestStatus.fromRaw(status)
}
