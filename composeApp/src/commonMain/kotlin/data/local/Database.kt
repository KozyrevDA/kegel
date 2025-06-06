package data.local

import DatabaseDriverFactory
import Platform
import com.kegel.men.exercises.AppDatabase
import data.local.entity.DayEntity
import data.local.entity.DayProgressEntity
import data.local.entity.OnboardingDataEntity
import getPlatform
import utils.extensions.toListInt
import utils.extensions.toListString
import utils.extensions.toStingSet
import utils.extensions.toStringSet

class Database(databaseDriverFactory: DatabaseDriverFactory) {
    private val database = AppDatabase(databaseDriverFactory.createDriver())
    private val onboardingQueries = database.onboardingQueries
    private val daysQueries = database.daysQueries
    private val daysProgressQueries = database.daysProgressQueries

    fun upsert(onboardingDataEntity: OnboardingDataEntity) {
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

    fun upsert(dayEntity: DayEntity) {
        daysQueries.insertDay(
            id = dayEntity.id,
            number = dayEntity.number.toLong(),
            pass_trainings = dayEntity.passTrainings.toStingSet(),
            progress = dayEntity.progress.toLong(),
            state = dayEntity.state
        )
    }

    fun upsert(dayProgressEntity: DayProgressEntity) {
        daysProgressQueries.insertDayProgress(
            id = dayProgressEntity.id,
            day_of_month = dayProgressEntity.dayOfMonth.toLong(),
            month_number = dayProgressEntity.monthNumber.toLong(),
            year = dayProgressEntity.year.toLong(),
            completed_days_ids = dayProgressEntity.completedDaysIds.toStringSet(),
            state = dayProgressEntity.state
        )
    }

    fun getOnboardingData(): OnboardingDataEntity? {
        return onboardingQueries.getOnboardingData(::mapOnboardingDataEntity).executeAsOneOrNull()
    }

    fun getDaysList(): List<DayEntity> {
        return daysQueries.getDaysList(mapper = ::mapDayEntity).executeAsList()
    }

    fun getDay(id: String): DayEntity {
        return daysQueries.getDay(id = id, mapper = ::mapDayEntity).executeAsOne()
    }

    fun getDaysProgressList(): List<DayProgressEntity> {
        return daysProgressQueries.getDaysProgressList(mapper = ::mapDayProgressEntity)
            .executeAsList()
    }

    fun getDaysProgressListByMonth(
        monthNumber: Int,
        year: Int,
    ): List<DayProgressEntity> {
        return daysProgressQueries.getDaysProgressListByMonth(
            month_number = monthNumber.toLong(),
            year = year.toLong(),
            mapper = ::mapDayProgressEntity
        ).executeAsList()
    }

    fun getDayProgressByDate(
        dayOfMonth: Int,
        monthNumber: Int,
        year: Int,
    ): DayProgressEntity? {
        return daysProgressQueries.getDayProgressByDate(
            day_of_month = dayOfMonth.toLong(),
            month_number = monthNumber.toLong(),
            year = year.toLong(),
            mapper = ::mapDayProgressEntity
        ).executeAsOneOrNull()
    }

    fun getDaysProgressListByState(state: String): List<DayProgressEntity> {
        return daysProgressQueries.getDaysProgressListByState(
            state = state,
            mapper = ::mapDayProgressEntity
        ).executeAsList()
    }

    fun isEmptyDayProgressTable(): Boolean {
        val result = database.daysProgressQueries.countAll().executeAsOneOrNull()
        return when (getPlatform().name) {
            Platform.Name.ANDROID -> (result ?: 0L) == 0L
            Platform.Name.IOS -> (result ?: 1L) == 1L
        }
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

    private fun mapDayEntity(
        id: String,
        number: Long,
        passTrainings: String,
        progress: Long,
        state: String,
    ): DayEntity {
        return DayEntity(
            id = id,
            number = number.toInt(),
            passTrainings = passTrainings.toListInt(),
            progress = progress.toInt(),
            state = state
        )
    }

    private fun mapDayProgressEntity(
        id: String,
        dayOfMonth: Long,
        monthNumber: Long,
        year: Long,
        completedDaysIds: String,
        state: String,
    ): DayProgressEntity {
        return DayProgressEntity(
            id = id,
            dayOfMonth = dayOfMonth.toInt(),
            monthNumber = monthNumber.toInt(),
            year = year.toInt(),
            completedDaysIds = completedDaysIds.toListString(),
            state = state
        )
    }
}