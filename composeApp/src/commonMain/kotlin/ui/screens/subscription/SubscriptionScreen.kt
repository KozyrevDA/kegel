package ui.screens.subscription

import Platform
import getPlatform

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import data.model.ReviewUser
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.after
import kegel_multi.composeapp.generated.resources.bad_habit_1
import kegel_multi.composeapp.generated.resources.bad_habit_2
import kegel_multi.composeapp.generated.resources.bad_habit_3
import kegel_multi.composeapp.generated.resources.bad_habits_warning
import kegel_multi.composeapp.generated.resources.before
import kegel_multi.composeapp.generated.resources.breathing
import kegel_multi.composeapp.generated.resources.breathing_benefits
import kegel_multi.composeapp.generated.resources.breathing_exercises
import kegel_multi.composeapp.generated.resources.challenges
import kegel_multi.composeapp.generated.resources.days_for
import kegel_multi.composeapp.generated.resources.dr_kegel
import kegel_multi.composeapp.generated.resources.fitness
import kegel_multi.composeapp.generated.resources.fitness_benefits
import kegel_multi.composeapp.generated.resources.fitness_exercises
import kegel_multi.composeapp.generated.resources.forever
import kegel_multi.composeapp.generated.resources.free
import kegel_multi.composeapp.generated.resources.ic_check_kegle
import kegel_multi.composeapp.generated.resources.ic_cross_kegle
import kegel_multi.composeapp.generated.resources.ic_crown_kegle
import kegel_multi.composeapp.generated.resources.ic_star_kegle
import kegel_multi.composeapp.generated.resources.improve_sexual_health
import kegel_multi.composeapp.generated.resources.kegel
import kegel_multi.composeapp.generated.resources.kegel_beginner_plan
import kegel_multi.composeapp.generated.resources.kegel_explained
import kegel_multi.composeapp.generated.resources.kegel_regular_benefits
import kegel_multi.composeapp.generated.resources.one_month
import kegel_multi.composeapp.generated.resources.one_year
import kegel_multi.composeapp.generated.resources.pelvic_test
import kegel_multi.composeapp.generated.resources.personal_plan
import kegel_multi.composeapp.generated.resources.personal_program_created
import kegel_multi.composeapp.generated.resources.plan_after
import kegel_multi.composeapp.generated.resources.plan_before
import kegel_multi.composeapp.generated.resources.plan_breath
import kegel_multi.composeapp.generated.resources.plan_fitness
import kegel_multi.composeapp.generated.resources.plan_kegel
import kegel_multi.composeapp.generated.resources.plan_ready
import kegel_multi.composeapp.generated.resources.premium
import kegel_multi.composeapp.generated.resources.review_1
import kegel_multi.composeapp.generated.resources.review_2
import kegel_multi.composeapp.generated.resources.review_3
import kegel_multi.composeapp.generated.resources.review_4
import kegel_multi.composeapp.generated.resources.review_5
import kegel_multi.composeapp.generated.resources.review_author_1
import kegel_multi.composeapp.generated.resources.review_author_2
import kegel_multi.composeapp.generated.resources.review_author_3
import kegel_multi.composeapp.generated.resources.review_author_4
import kegel_multi.composeapp.generated.resources.review_author_5
import kegel_multi.composeapp.generated.resources.reviewer_1
import kegel_multi.composeapp.generated.resources.reviewer_2
import kegel_multi.composeapp.generated.resources.reviewer_3
import kegel_multi.composeapp.generated.resources.reviewer_4
import kegel_multi.composeapp.generated.resources.reviewer_5
import kegel_multi.composeapp.generated.resources.rub
import kegel_multi.composeapp.generated.resources.science_based_tips
import kegel_multi.composeapp.generated.resources.sex_health_tips
import kegel_multi.composeapp.generated.resources.tips_challenges
import kotlinx.coroutines.Dispatchers
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import ui.components.ContinueButton
import ui.navigation.AppNavigationActions
import ui.theme.CloudyLilac
import ui.theme.DeepIndigo
import ui.theme.DividerGray
import ui.theme.IndigoBlue
import ui.theme.MediumGray
import ui.theme.PurpleAccent
import ui.theme.SnowGray
import ui.theme.White
import utils.extensions.tdp
import kotlin.random.Random

@Composable
fun SubscriptionScreen(
    navigationActions: AppNavigationActions,
    onClickSubRuStore: (selected: Int) -> Unit = {},
    viewModel: SubscriptionViewModel = koinViewModel(),
) {
    if (getPlatform().name == Platform.Name.ANDROID) {
        val products by viewModel.storeProducts.collectAsState()
        val hasAccess by viewModel.isSub.collectAsState()
        RuStoreSubscriptionScreen(
            products = products,
            hasAccess = hasAccess,
            onPurchase = onClickSubRuStore,
            onRetry = viewModel::loadProducts,
            onBack = { navigationActions.navigateToMapScreen(popUpTo = true) },
        )
        return
    }

    val reviews = generateReviews()
    val priceMonthState by viewModel.priceMonth.collectAsState(Dispatchers.Main)
    val priceYearState by viewModel.priceYear.collectAsState(Dispatchers.Main)
    val priceYearPlusPercentState by viewModel.priceYearPlusPercent.collectAsState(Dispatchers.Main)
    val priceForeverState by viewModel.priceForever.collectAsState(Dispatchers.Main)
    val priceForeverPlusPercentState by viewModel.priceForeverPlusPercent.collectAsState(Dispatchers.Main)
    val productSubRuStoreMonthState by viewModel.productSubRuStoreMonth.collectAsState(Dispatchers.Main)
    val productSubRuStoreYearState by viewModel.productSubRuStoreYear.collectAsState(Dispatchers.Main)
    val isSub by viewModel.isSub.collectAsState(Dispatchers.Main)

    val introductoryMonthPriceAmount = productSubRuStoreMonthState?.introductoryPriceAmount
        ?.toIntOrNull()
        ?.div(100)
    val introductoryYearPriceAmount = productSubRuStoreYearState?.introductoryPriceAmount
        ?.toIntOrNull()
        ?.div(100)
    val daysIntroductoryMonthRuStorePlural = productSubRuStoreMonthState?.introductoryPricePeriod
        ?.days
        ?.let { pluralStringResource(Res.plurals.days_for, it, it) }
        ?.plus(" ")
        ?.plus(introductoryMonthPriceAmount ?: "")
        ?.plus(stringResource(Res.string.rub))
    val daysIntroductoryYearRuStorePlural = productSubRuStoreYearState?.introductoryPricePeriod
        ?.days
        ?.let { pluralStringResource(Res.plurals.days_for, it, it) }
        ?.plus(" ")
        ?.plus(introductoryYearPriceAmount ?: "")
        ?.plus(stringResource(Res.string.rub))

    LaunchedEffect(isSub) {
        var previous = isSub
        snapshotFlow { isSub }.collect { current ->
            if (!previous && current) {
                navigationActions.back()
            }
            previous = current
        }
    }

    SubscriptionScreenContent(
        reviews = reviews,
        priceMonth = daysIntroductoryMonthRuStorePlural
            ?: priceMonthState.plus(stringResource(Res.string.rub)),
        priceYear = daysIntroductoryYearRuStorePlural
            ?: priceYearState.plus(stringResource(Res.string.rub)),
        priceYearPlusPercent = if (daysIntroductoryYearRuStorePlural == null) {
            priceYearPlusPercentState.plus(stringResource(Res.string.rub))
        } else null,
        priceForever = priceForeverState.plus(stringResource(Res.string.rub)),
        priceForeverPlusPercent = priceForeverPlusPercentState.plus(stringResource(Res.string.rub)),
        onClickContinue = { onClickSubRuStore(it) }
    )
}

@Composable
private fun SubscriptionScreenContent(
    reviews: List<ReviewUser>,
    priceMonth: String,
    priceYear: String,
    priceYearPlusPercent: String?,
    priceForever: String,
    priceForeverPlusPercent: String,
    onClickContinue: (Int) -> Unit,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier.verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.plan_ready),
            fontSize = 28.tdp,
            lineHeight = 40.tdp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.improve_sexual_health),
            fontSize = 18.tdp,
            lineHeight = 25.tdp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier.weight(1F),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    modifier = Modifier.fillMaxWidth(),
                    painter = painterResource(Res.drawable.plan_before),
                    contentScale = ContentScale.Crop,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(Res.string.before),
                    fontSize = 16.tdp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(
                modifier = Modifier.weight(1F),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    modifier = Modifier.fillMaxWidth(),
                    painter = painterResource(Res.drawable.plan_after),
                    contentScale = ContentScale.Crop,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(Res.string.after),
                    fontSize = 16.tdp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        PlansButtonsPanel(
            priceMonth = priceMonth,
            priceYear = priceYear,
            priceYearPlusPercent = priceYearPlusPercent,
            priceForever = priceForever,
            priceForeverPlusPercent = priceForeverPlusPercent,
            onClickContinue = onClickContinue
        )

        Spacer(modifier = Modifier.height(30.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            val shape = RoundedCornerShape(12.dp)

            item {
                Column(
                    modifier = Modifier,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        modifier = Modifier
                            .size(165.dp, 100.dp)
                            .clip(shape),
                        painter = painterResource(Res.drawable.plan_kegel),
                        contentScale = ContentScale.Crop,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(Res.string.kegel),
                        fontSize = 16.tdp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        modifier = Modifier
                            .size(165.dp, 100.dp)
                            .clip(shape),
                        painter = painterResource(Res.drawable.plan_fitness),
                        contentScale = ContentScale.Crop,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(Res.string.fitness),
                        fontSize = 16.tdp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        modifier = Modifier
                            .size(165.dp, 100.dp)
                            .clip(shape),
                        painter = painterResource(Res.drawable.plan_breath),
                        contentScale = ContentScale.Crop,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(Res.string.breathing),
                        fontSize = 16.tdp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        SubDescPanel()

        Spacer(modifier = Modifier.height(30.dp))

        KegleDescPanel()

        Spacer(modifier = Modifier.height(30.dp))

        ReviewsUsersRow(reviews = reviews)

        Spacer(modifier = Modifier.height(30.dp))

        PlansPanel()

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.tips_challenges),
            fontSize = 24.tdp,
            lineHeight = 26.tdp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        BadHabitsRow()

        Spacer(modifier = Modifier.height(30.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubDescRow(text = stringResource(Res.string.bad_habits_warning))
            SubDescRow(text = stringResource(Res.string.science_based_tips))
        }

        Spacer(modifier = Modifier.height(30.dp))

        PlansButtonsPanel(
            priceMonth = priceMonth,
            priceYear = priceYear,
            priceYearPlusPercent = priceYearPlusPercent,
            priceForever = priceForever,
            priceForeverPlusPercent = priceForeverPlusPercent,
            onClickContinue = onClickContinue
        )

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun PlansButtonsPanel(
    priceMonth: String,
    priceYear: String,
    priceYearPlusPercent: String?,
    priceForever: String,
    priceForeverPlusPercent: String,
    onClickContinue: (Int) -> Unit,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 30.dp),
) {
    var planButtonHeight by remember { mutableStateOf(0.dp) }
    var selected by remember { mutableStateOf(Random.nextInt(3)) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(25.dp)
        ) {
            PlanButton(
                modifier = Modifier
                    .width(328.dp)
                    .run {
                        if (planButtonHeight > 0.dp) {
                            height(planButtonHeight)
                        } else this
                    },
                period = stringResource(Res.string.one_month),
                price = priceMonth,
                pricePlusPercent = null,
                isSelected = selected == 0,
                colors = listOf(PurpleAccent, DeepIndigo),
                onHeight = { if (it > planButtonHeight) planButtonHeight = it },
                onSelect = { selected = 0 }
            )

            PlanButton(
                modifier = Modifier
                    .width(328.dp)
                    .run {
                        if (planButtonHeight > 0.dp) {
                            height(planButtonHeight)
                        } else this
                    },
                period = stringResource(Res.string.one_year),
                price = priceYear,
                pricePlusPercent = priceYearPlusPercent,
                isSelected = selected == 1,
                colors = listOf(PurpleAccent, DeepIndigo),
                onHeight = { if (it > planButtonHeight) planButtonHeight = it },
                onSelect = { selected = 1 }
            )

            PlanButton(
                modifier = Modifier
                    .width(328.dp)
                    .run {
                        if (planButtonHeight > 0.dp) {
                            height(planButtonHeight)
                        } else this
                    },
                period = stringResource(Res.string.forever),
                price = priceForever,
                pricePlusPercent = priceForeverPlusPercent,
                isSelected = selected == 2,
                colors = listOf(PurpleAccent, DeepIndigo),
                onHeight = { if (it > planButtonHeight) planButtonHeight = it },
                onSelect = { selected = 2 }
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        ContinueButton(onClick = { onClickContinue(selected) })
    }
}

@Composable
private fun PlanButton(
    period: String,
    price: String,
    pricePlusPercent: String?,
    isSelected: Boolean,
    colors: List<Color>,
    onHeight: (Dp) -> Unit,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier.width(328.dp),
) {
    val density = LocalDensity.current
    val shape = RoundedCornerShape(10.dp)
    val isNotEmptyPrice = price != stringResource(Res.string.rub)

    Box(
        modifier = modifier
            .background(
                brush = Brush.horizontalGradient(colors),
                shape = shape
            )
            .onGloballyPositioned { coord ->
                with(density) { onHeight(coord.size.height.toDp()) }
            }
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                colors = RadioButtonDefaults.colors()
                    .copy(
                        selectedColor = White,
                        unselectedColor = White
                    ),
                onClick = onSelect
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = period,
                fontSize = 16.tdp,
                color = White,
                fontWeight = FontWeight.Medium,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (pricePlusPercent != null) {
                Text(
                    modifier = Modifier.rotate(-6F),
                    text = pricePlusPercent,
                    fontSize = 18.tdp,
                    color = if (isNotEmptyPrice) MediumGray.copy(alpha = .6F) else Color.Transparent,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.LineThrough
                )

                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = price,
                fontSize = 20.tdp,
                color = if (isNotEmptyPrice) White else Color.Transparent,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SubDescPanel(
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SubDescRow(text = stringResource(Res.string.personal_program_created))
        SubDescRow(text = stringResource(Res.string.kegel_beginner_plan))
        SubDescRow(text = stringResource(Res.string.fitness_benefits))
        SubDescRow(text = stringResource(Res.string.breathing_benefits))
    }
}

@Composable
private fun SubDescRow(
    text: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = modifier.border(
            border = BorderStroke(1.dp, DividerGray),
            shape = shape
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier.padding(horizontal = 8.dp),
            imageVector = vectorResource(Res.drawable.ic_crown_kegle),
            contentDescription = null
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            modifier = Modifier.padding(vertical = 8.dp),
            text = text,
            fontSize = 14.tdp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun KegleDescPanel(
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
) {
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .border(
                border = BorderStroke(1.dp, DividerGray),
                shape = shape
            )
            .background(color = SnowGray, shape = shape),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Image(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape),
            painter = painterResource(Res.drawable.dr_kegel),
            contentScale = ContentScale.Crop,
            contentDescription = null
        )

        Text(
            text = stringResource(Res.string.dr_kegel),
            fontSize = 16.tdp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = stringResource(Res.string.kegel_explained),
            fontSize = 14.tdp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = stringResource(Res.string.kegel_regular_benefits),
            fontSize = 14.tdp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ReviewsUsersRow(
    reviews: List<ReviewUser>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
) {
    val lazyListState = rememberLazyListState()
    val density = LocalDensity.current
    var heightUserCard by remember { mutableStateOf(0.dp) }

    BoxWithConstraints {
        LazyRow(
            modifier = modifier.run {
                if (heightUserCard > 0.dp) {
                    height(heightUserCard)
                } else this
            },
            state = lazyListState,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            itemsIndexed(reviews) { index, card ->
                ReviewUserCard(
                    modifier = Modifier
                        .width(maxWidth * .7F)
                        .onGloballyPositioned { coord ->
                            if (index == 0) {
                                heightUserCard = with(density) { coord.size.height.toDp() }
                            }
                        },
                    name = card.name,
                    text = card.text,
                    stars = card.stars,
                    painter = when (index) {
                        0 -> painterResource(Res.drawable.reviewer_1)
                        1 -> painterResource(Res.drawable.reviewer_2)
                        2 -> painterResource(Res.drawable.reviewer_3)
                        3 -> painterResource(Res.drawable.reviewer_4)
                        4 -> painterResource(Res.drawable.reviewer_5)
                        else -> painterResource(Res.drawable.reviewer_1)
                    }
                )
            }
        }
    }
}

@Composable
private fun ReviewUserCard(
    name: String,
    text: String,
    stars: Int,
    painter: Painter,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .background(color = SnowGray, shape = shape)
            .border(border = BorderStroke(1.dp, DividerGray), shape = shape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape),
                    painter = painter,
                    contentScale = ContentScale.Crop,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = name,
                    fontSize = 18.tdp,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = text,
                fontSize = 16.tdp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(33.dp))
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(stars) {
                Image(
                    imageVector = vectorResource(Res.drawable.ic_star_kegle),
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
private fun PlansPanel(
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
) {
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = modifier
            .background(color = SnowGray, shape = shape)
            .border(border = BorderStroke(1.dp, DividerGray), shape = shape)
            .padding(15.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlanItemFree(modifier = Modifier.weight(1F))
        PlanItemPremium(modifier = Modifier.weight(1F))
    }
}

@Composable
private fun PlanItemFree(modifier: Modifier = Modifier.fillMaxWidth()) {
    val shape = RoundedCornerShape(5.dp)

    Box(modifier = modifier.background(color = IndigoBlue, shape = shape)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 18.dp)
        ) {
            Text(
                text = stringResource(Res.string.free),
                fontSize = 20.tdp,
                fontWeight = FontWeight.SemiBold,
                color = White
            )
            Spacer(modifier = Modifier.height(16.dp))
            PlanItemRow(text = stringResource(Res.string.fitness_exercises), isInclude = true)
            PlanItemRow(text = stringResource(Res.string.pelvic_test), isInclude = true)
            PlanItemRow(text = stringResource(Res.string.personal_plan), isInclude = false)
            PlanItemRow(text = stringResource(Res.string.challenges), isInclude = false)
            PlanItemRow(text = stringResource(Res.string.sex_health_tips), isInclude = false)
            PlanItemRow(text = stringResource(Res.string.breathing_exercises), isInclude = false)
        }
    }
}

@Composable
private fun PlanItemPremium(modifier: Modifier = Modifier.fillMaxWidth()) {
    val shape = RoundedCornerShape(5.dp)

    Box(modifier = modifier.background(color = IndigoBlue, shape = shape)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 18.dp)
        ) {
            Text(
                text = stringResource(Res.string.premium),
                fontSize = 20.tdp,
                fontWeight = FontWeight.Medium,
                color = White
            )
            Spacer(modifier = Modifier.height(16.dp))
            PlanItemRow(text = stringResource(Res.string.fitness_exercises), isInclude = true)
            PlanItemRow(text = stringResource(Res.string.pelvic_test), isInclude = true)
            PlanItemRow(text = stringResource(Res.string.personal_plan), isInclude = true)
            PlanItemRow(text = stringResource(Res.string.challenges), isInclude = true)
            PlanItemRow(text = stringResource(Res.string.sex_health_tips), isInclude = true)
            PlanItemRow(text = stringResource(Res.string.breathing_exercises), isInclude = true)
        }
    }
}

@Composable
private fun PlanItemRow(
    text: String,
    isInclude: Boolean,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    Row(
        modifier = modifier.padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(13.dp)
                .clip(shape = CircleShape)
                .background(color = CloudyLilac, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isInclude) {
                Image(
                    modifier = Modifier.size(5.23.dp, 3.77.dp),
                    imageVector = vectorResource(Res.drawable.ic_check_kegle),
                    contentDescription = null
                )
            } else {
                Image(
                    modifier = Modifier.size(3.87.dp),
                    imageVector = vectorResource(Res.drawable.ic_cross_kegle),
                    contentDescription = null
                )
            }
        }

        Spacer(modifier = Modifier.width(7.dp))

        Text(
            text = text,
            fontSize = 10.tdp,
            fontWeight = FontWeight.Medium,
            color = White,
            lineHeight = 11.tdp
        )
    }
}


@Composable
private fun BadHabitsRow(modifier: Modifier = Modifier.fillMaxWidth()) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            BadHabitsItem(painter = painterResource(Res.drawable.bad_habit_1))
        }
        item {
            BadHabitsItem(painter = painterResource(Res.drawable.bad_habit_2))
        }
        item {
            BadHabitsItem(painter = painterResource(Res.drawable.bad_habit_3))
        }
    }
}

@Composable
private fun BadHabitsItem(
    painter: Painter,
    modifier: Modifier = Modifier.size(122.dp),
) {
    Image(
        modifier = modifier.clip(RoundedCornerShape(12.dp)),
        painter = painter,
        contentScale = ContentScale.Crop,
        contentDescription = null
    )
}

@Composable
private fun generateReviews() = buildList {
    add(
        ReviewUser(
            id = 1,
            name = stringResource(Res.string.review_author_1),
            text = stringResource(Res.string.review_1),
            stars = 5
        )
    )
    add(
        ReviewUser(
            id = 2,
            name = stringResource(Res.string.review_author_2),
            text = stringResource(Res.string.review_2),
            stars = 5
        )
    )
    add(
        ReviewUser(
            id = 3,
            name = stringResource(Res.string.review_author_3),
            text = stringResource(Res.string.review_3),
            stars = 5
        )
    )
    add(
        ReviewUser(
            id = 4,
            name = stringResource(Res.string.review_author_4),
            text = stringResource(Res.string.review_4),
            stars = 5
        )
    )
    add(
        ReviewUser(
            id = 5,
            name = stringResource(Res.string.review_author_5),
            text = stringResource(Res.string.review_5),
            stars = 5
        )
    )
}
