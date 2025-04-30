package data.local.entity

import data.model.OnboardingData
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OnboardingDataEntity(
    val uid: Int = 0,
    val goal: Int? = null,
    val age: Int? = null,
    @SerialName("body_type") val bodyType: Int? = null,
    @SerialName("have_you_heard") val haveYouHeard: Int? = null,
    @SerialName("question_erection") val questionErection: Int? = null,
    @SerialName("used_erection_pills") val usedErectionPills: Int? = null,
    @SerialName("onb_notifications") val onbNotifications: Int? = null,
    @SerialName("premature_ejaculation") val prematureEjaculation: Int? = null,
    @SerialName("rate_your_sex_drive") val rateYourSexDrive: Int? = null,
    @SerialName("rate_pleasure_orgasm") val ratePleasureOrgasm: Int? = null,
    @SerialName("rate_your_sleep") val rateYourSleep: Int? = null,
    @SerialName("following_habits_have") val followingHabitsHave: Int? = null,
    @SerialName("rate_level_stress") val rateLevelStress: Int? = null,
    @SerialName("take_antidepressants") val takeAntidepressants: Int? = null,
    @SerialName("often_watch_porn") val oftenWatchPorn: Int? = null,
    @SerialName("question_frequent_urination") val questionFrequentUrination: Int? = null,
    @SerialName("question_incontinence") val questionIncontinence: Int? = null,
    @SerialName("question_digestive_issues") val questionDigestiveIssues: Int? = null,
    @SerialName("question_constipation") val questionConstipation: Int? = null,
)

fun OnboardingDataEntity.toModel() = OnboardingData(
    uid = uid,
    goal = goal,
    age = age,
    bodyType = bodyType,
    haveYouHeard = haveYouHeard,
    questionErection = questionErection,
    usedErectionPills = usedErectionPills,
    onbNotifications = onbNotifications,
    prematureEjaculation = prematureEjaculation,
    rateYourSexDrive = rateYourSexDrive,
    ratePleasureOrgasm = ratePleasureOrgasm,
    rateYourSleep = rateYourSleep,
    followingHabitsHave = followingHabitsHave,
    rateLevelStress = rateLevelStress,
    takeAntidepressants = takeAntidepressants,
    oftenWatchPorn = oftenWatchPorn,
    questionFrequentUrination = questionFrequentUrination,
    questionIncontinence = questionIncontinence,
    questionDigestiveIssues = questionDigestiveIssues,
    questionConstipation = questionConstipation
)