package data.model

import data.local.entity.OnboardingDataEntity

data class OnboardingData(
    val currentPage: Int = 0,
    val maxPages: Int = 19,
    val uid: Int = 0,
    val goal: Int? = null,
    val age: Int? = null,
    val bodyType: Int? = null,
    val haveYouHeard: Int? = null,
    val questionErection: Int? = null,
    val usedErectionPills: Int? = null,
    val onbNotifications: Int? = null,
    val prematureEjaculation: Int? = null,
    val rateYourSexDrive: Int? = null,
    val ratePleasureOrgasm: Int? = null,
    val rateYourSleep: Int? = null,
    val followingHabitsHave: Int? = null,
    val rateLevelStress: Int? = null,
    val takeAntidepressants: Int? = null,
    val oftenWatchPorn: Int? = null,
    val questionFrequentUrination: Int? = null,
    val questionIncontinence: Int? = null,
    val questionDigestiveIssues: Int? = null,
    val questionConstipation: Int? = null,
)

fun OnboardingData.toEntity() = OnboardingDataEntity(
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