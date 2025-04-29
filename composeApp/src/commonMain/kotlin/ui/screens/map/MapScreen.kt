package ui.screens.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import data.model.Day
import data.model.DaysLineItemType
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.day
import kegel_multi.composeapp.generated.resources.days_in_a_row
import kegel_multi.composeapp.generated.resources.duration
import kegel_multi.composeapp.generated.resources.ic_current_day
import kegel_multi.composeapp.generated.resources.ic_day_close
import kegel_multi.composeapp.generated.resources.ic_flame_keggle
import kegel_multi.composeapp.generated.resources.ic_power_keggle
import kegel_multi.composeapp.generated.resources.ic_timer_keggle
import kegel_multi.composeapp.generated.resources.strength
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import ui.navigation.AppNavigationActions
import ui.theme.DividerGray
import ui.theme.EmeraldGreen
import ui.theme.LightPeriwinkle
import ui.theme.MangoOrange
import ui.theme.NeonGreen
import ui.theme.PaleBlue
import ui.theme.SoftCream
import ui.theme.SoftPeach
import utils.extensions.tdp
import kotlin.random.Random

@Composable
fun MapScreen(
    navigationActions: AppNavigationActions,
    viewModel: MapViewModel = koinViewModel(),
) {
    val days = listOf(
        Day(id = 1, progress = Random.nextInt(101), close = false),
        Day(id = 2, progress = Random.nextInt(101), close = false),
        Day(id = 3, progress = Random.nextInt(101), close = false),
        Day(id = 4, progress = Random.nextInt(101), close = true)
    )

    MapScreenContent(
        days = days,
        onClick = {
            navigationActions.navigateToTrainingScreen()
        }
    )
}

@Composable
private fun MapScreenContent(
    days: List<Day>,
    onClick: (Day) -> Unit,
    modifier: Modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp),
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardMap(
                value = "7",
                text = stringResource(Res.string.days_in_a_row),
                color = SoftCream,
                icon = vectorResource(Res.drawable.ic_flame_keggle)
            )
            CardMap(
                value = "9",
                text = stringResource(Res.string.strength),
                color = LightPeriwinkle,
                icon = vectorResource(Res.drawable.ic_power_keggle)
            )
            CardMap(
                value = "3",
                text = stringResource(Res.string.duration),
                color = PaleBlue,
                icon = vectorResource(Res.drawable.ic_timer_keggle)
            )
        }
        DaysLine()

        DaysMap(days = days, onClick = onClick)
    }
}

@Composable
private fun CardMap(
    value: String,
    text: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier.size(110.dp, 100.dp),
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color = color)
    ) {
        Image(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 8.dp),
            imageVector = icon,
            contentDescription = null
        )

        Text(
            modifier = Modifier.align(Alignment.Center),
            text = value,
            fontSize = 28.tdp,
            fontWeight = FontWeight.Bold
        )

        Text(
            modifier = Modifier.align(Alignment.BottomCenter),
            text = text,
            fontSize = 13.tdp
        )
    }
}

@Composable
private fun DaysLine(
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(60.dp),
) {
    val shape = RoundedCornerShape(15.dp)
    val currentDay = 4

    Row(
        modifier = modifier
            .clip(shape)
            .background(color = SoftPeach, shape = shape)
            .border(border = BorderStroke(1.dp, DividerGray), shape = shape),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(7) {
            DaysLineItem(
                number = (it + 1).toString(),
                type = when {
                    it + 1 < currentDay -> DaysLineItemType.CLOSE
                    it + 1 == currentDay -> DaysLineItemType.CURRENT
                    it + 1 > currentDay -> DaysLineItemType.FUTURE
                    else -> DaysLineItemType.CLOSE
                }
            )
        }
    }
}

@Composable
private fun DaysLineItem(
    number: String,
    type: DaysLineItemType,
    modifier: Modifier = Modifier.size(38.dp),
) {
    if (type == DaysLineItemType.CURRENT) {
        Box(
            modifier = Modifier.size(38.dp, 52.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Image(
                modifier = Modifier.fillMaxSize(),
                imageVector = vectorResource(Res.drawable.ic_current_day),
                contentDescription = null
            )

            Text(
                modifier = Modifier.padding(top = 8.dp),
                text = number,
                fontSize = 20.tdp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    } else {
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(
                    color = if (type == DaysLineItemType.CLOSE) NeonGreen else Color.Transparent,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontSize = 20.tdp,
                fontWeight = FontWeight.SemiBold,
                color = if (type == DaysLineItemType.CLOSE) Color.White else MangoOrange
            )
        }
    }
}

@Composable
private fun DaysMap(
    days: List<Day>,
    onClick: (Day) -> Unit,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val coroutineScope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()
    val dayOffsets = remember { mutableListOf<Dp>() }

    days.forEach { _ ->
        val dOffset = (-30..30).random().dp
        dayOffsets.add(dOffset)
    }

    /*coroutineScope.launch {
        val dayLastOpen = days.lastOrNull { day -> !day.close }
        delay(200)
        dayLastOpen?.let { day ->
            if (day.number - 2 >= 0) {
                lazyListState.scrollToItem(index = day.number - 2)
            }
        }
    }*/

    LazyColumn(
        modifier = modifier,
        state = lazyListState,
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        itemsIndexed(days) { index, day ->
            val dayOffsetX = dayOffsets[index]

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .offset(x = dayOffsetX, y = 2.dp)
                        .background(
                            color = Color.Black.copy(alpha = .01F),
                            shape = CircleShape
                        )
                        .shadow(elevation = if (day.close) 2.dp else 6.dp, shape = CircleShape)
                )

                DayCircle(
                    day = day,
                    dayOffsetX = dayOffsetX,
                    onClick = onClick
                )
            }
        }
    }
}

@Composable
private fun DayCircle(
    modifier: Modifier = Modifier.size(100.dp),
    day: Day,
    dayOffsetX: Dp,
    onClick: (Day) -> Unit,
) {
    val shape = CircleShape

    Box(
        modifier = modifier
            .offset(x = dayOffsetX)
            .clip(shape = shape)
            .clickable {
                if (day.close) return@clickable
                onClick(day)
            },
        contentAlignment = Alignment.Center
    ) {
        if (day.close) {
            Image(
                modifier = Modifier.fillMaxSize(),
                imageVector = vectorResource(Res.drawable.ic_day_close),
                contentDescription = null
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
                    .clip(shape)
                    .background(color = NeonGreen, shape = shape),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${day.progress}%",
                    fontSize = 23.tdp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(Res.string.day).plus(" ${day.id}"),
                    fontSize = 15.tdp,
                    color = Color.White
                )
            }

            CircularProgressIndicator(
                modifier = Modifier.fillMaxSize(),
                progress = { day.progress / 100F },
                strokeWidth = 5.dp,
                trackColor = EmeraldGreen,
                color = Color.Transparent,
                strokeCap = StrokeCap.Butt,
                gapSize = 0.dp
            )
        }
    }
}