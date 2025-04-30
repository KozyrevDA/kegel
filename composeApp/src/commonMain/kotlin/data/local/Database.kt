package data.local

import DatabaseDriverFactory
import com.kegel.men.exercises.AppDatabase
import data.local.entity.OnboardingDataEntity

class Database(databaseDriverFactory: DatabaseDriverFactory) {
    private val database = AppDatabase(databaseDriverFactory.createDriver())
    private val onboardingQueries = database.onboardingQueries

    fun insert(onboardingDataEntity: OnboardingDataEntity) {
        onboardingQueries.insertOnboardingData(
            uid = onboardingDataEntity.uid.toLong(),
            goal = onboardingDataEntity.goal?.toLong(),
            age = onboardingDataEntity.age?.toLong(),
            body_type = onboardingDataEntity.bodyType?.toLong(),
            have_you_heard = onboardingDataEntity.haveYouHeard?.toLong(),
            question_erection = onboardingDataEntity.questionErection?.toLong(),
            used_erection_pills = onboardingDataEntity.usedErectionPills?.toLong(),
            onb_notifications = onboardingDataEntity.onbNotifications?.toLong(),
            premature_ejaculation = onboardingDataEntity.prematureEjaculation?.toLong(),
            rate_your_sex_drive = onboardingDataEntity.rateYourSexDrive?.toLong(),
            rate_pleasure_orgasm = onboardingDataEntity.ratePleasureOrgasm?.toLong(),
            rate_your_sleep = onboardingDataEntity.rateYourSleep?.toLong(),
            following_habits_have = onboardingDataEntity.followingHabitsHave?.toLong(),
            rate_level_stress = onboardingDataEntity.rateLevelStress?.toLong(),
            take_antidepressants = onboardingDataEntity.takeAntidepressants?.toLong(),
            often_watch_porn = onboardingDataEntity.oftenWatchPorn?.toLong(),
            question_frequent_urination = onboardingDataEntity.questionFrequentUrination?.toLong(),
            question_incontinence = onboardingDataEntity.questionIncontinence?.toLong(),
            question_digestive_issues = onboardingDataEntity.questionDigestiveIssues?.toLong(),
            question_constipation = onboardingDataEntity.questionConstipation?.toLong()
        )
    }

    fun getOnboardingData(): OnboardingDataEntity? {
        return onboardingQueries.getOnboardingData(::mapOnboardingDataEntity).executeAsOneOrNull()
    }

    private fun mapOnboardingDataEntity(
        uid: Long,
        goal: Long?,
        age: Long?,
        bodyType: Long?,
        haveYouHeard: Long?,
        questionErection: Long?,
        usedErectionPills: Long?,
        onbNotifications: Long?,
        prematureEjaculation: Long?,
        rateYourSexDrive: Long?,
        ratePleasureOrgasm: Long?,
        rateYourSleep: Long?,
        followingHabitsHave: Long?,
        rateLevelStress: Long?,
        takeAntidepressants: Long?,
        oftenWatchPorn: Long?,
        questionFrequentUrination: Long?,
        questionIncontinence: Long?,
        questionDigestiveIssues: Long?,
        questionConstipation: Long?,
    ): OnboardingDataEntity {
        return OnboardingDataEntity(
            uid = uid.toInt(),
            goal = goal?.toInt(),
            age = age?.toInt(),
            bodyType = bodyType?.toInt(),
            haveYouHeard = haveYouHeard?.toInt(),
            questionErection = questionErection?.toInt(),
            usedErectionPills = usedErectionPills?.toInt(),
            onbNotifications = onbNotifications?.toInt(),
            prematureEjaculation = prematureEjaculation?.toInt(),
            rateYourSexDrive = rateYourSexDrive?.toInt(),
            ratePleasureOrgasm = ratePleasureOrgasm?.toInt(),
            rateYourSleep = rateYourSleep?.toInt(),
            followingHabitsHave = followingHabitsHave?.toInt(),
            rateLevelStress = rateLevelStress?.toInt(),
            takeAntidepressants = takeAntidepressants?.toInt(),
            oftenWatchPorn = oftenWatchPorn?.toInt(),
            questionFrequentUrination = questionFrequentUrination?.toInt(),
            questionIncontinence = questionIncontinence?.toInt(),
            questionDigestiveIssues = questionDigestiveIssues?.toInt(),
            questionConstipation = questionConstipation?.toInt()
        )
    }
}