package ui.screens.subscription

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import data.model.ReviewUser
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.ic_check_kegle
import kegel_multi.composeapp.generated.resources.ic_cross_kegle
import kegel_multi.composeapp.generated.resources.ic_crown_kegle
import kegel_multi.composeapp.generated.resources.ic_star_kegle
import kegel_multi.composeapp.generated.resources.plan_after
import kegel_multi.composeapp.generated.resources.plan_before
import kegel_multi.composeapp.generated.resources.plan_breath
import kegel_multi.composeapp.generated.resources.plan_fitness
import kegel_multi.composeapp.generated.resources.plan_kegel
import kegel_multi.composeapp.generated.resources.sub_arnold
import kegel_multi.composeapp.generated.resources.sub_preview_1
import kegel_multi.composeapp.generated.resources.sub_preview_2
import kegel_multi.composeapp.generated.resources.sub_preview_3
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import ui.navigation.AppNavigationActions
import ui.theme.CloudyLilac
import ui.theme.DeepIndigo
import ui.theme.DividerGray
import ui.theme.IndigoBlue
import ui.theme.PurpleAccent
import ui.theme.ScarletRed
import ui.theme.SnowGray
import utils.extensions.tdp
import kotlin.random.Random

@Composable
fun SubscriptionScreen(
    navigationActions: AppNavigationActions,
    viewModel: SubscriptionViewModel = koinViewModel(),
) {
    val reviews = buildList {
        repeat(10) {
            add(
                ReviewUser(
                    id = it,
                    name = "Name $it",
                    text = "lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem lorem",
                    stars = Random.nextInt(1, 6)
                )
            )
        }
    }

    SubscriptionScreenContent(reviews = reviews)
}

@Composable
private fun SubscriptionScreenContent(
    reviews: List<ReviewUser>,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier.verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Твой персональный план\n" +
                    "Кегеля готов!",
            fontSize = 28.tdp,
            lineHeight = 40.tdp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Улучшите свое сексуальное здоровье\n" +
                    "с помощью научно доказанного и\n" +
                    "простого для выполнения метода\n" +
                    "Кегеля.",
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
                    text = "Перед",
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
                    text = "После",
                    fontSize = 16.tdp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        PlansButtonsPanel()

        Spacer(modifier = Modifier.height(30.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1F),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    modifier = Modifier.fillMaxWidth(),
                    painter = painterResource(Res.drawable.plan_kegel),
                    contentScale = ContentScale.Crop,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Кегель",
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
                    painter = painterResource(Res.drawable.plan_fitness),
                    contentScale = ContentScale.Crop,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Фитнес",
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
                    painter = painterResource(Res.drawable.plan_breath),
                    contentScale = ContentScale.Crop,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Дыхание",
                    fontSize = 16.tdp,
                    fontWeight = FontWeight.SemiBold
                )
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
            text = "Советы по сексуальной\nжизни и вызовы",
            fontSize = 24.tdp,
            lineHeight = 26.tdp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Image(
                modifier = Modifier.weight(1F),
                painter = painterResource(Res.drawable.sub_preview_1),
                contentScale = ContentScale.Crop,
                contentDescription = null
            )
            Image(
                modifier = Modifier.weight(1F),
                painter = painterResource(Res.drawable.sub_preview_2),
                contentScale = ContentScale.Crop,
                contentDescription = null
            )
            Image(
                modifier = Modifier.weight(1F),
                painter = painterResource(Res.drawable.sub_preview_3),
                contentScale = ContentScale.Crop,
                contentDescription = null
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubDescRow(
                text = "Некоторые вредные привычки негативно\n" +
                        "влияют на сексуальное желание и\n" +
                        "производительность. Увеличьте преимущества\n" +
                        "упражнений Кегеля с помощью вызовов"
            )

            SubDescRow(
                text = "С советами, основанными на научных\n" +
                        "исследованиях, вы сможете улучшить свою\n" +
                        "производительность, лучше узнать своего\n" +
                        "партнера и оживить свою сексуальную жизнь."
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        PlansButtonsPanel()

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun PlansButtonsPanel(
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 30.dp),
) {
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
                text = "1 Месяц",
                price = "6,99$",
                isSelected = true,
                colors = listOf(PurpleAccent, DeepIndigo)
            )

            PlanButton(
                text = "6 Месяцев",
                price = "35,99$",
                isSelected = false,
                colors = listOf(DeepIndigo, PurpleAccent)
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        ContinueButton()
    }
}

@Composable
private fun PlanButton(
    text: String,
    price: String,
    isSelected: Boolean,
    colors: List<Color>,
    modifier: Modifier = Modifier.size(328.dp, 68.dp),
) {
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .background(
                brush = Brush.horizontalGradient(colors),
                shape = shape
            )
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
                        selectedColor = Color.White,
                        unselectedColor = Color.White
                    ),
                onClick = { }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = text,
                fontSize = 16.tdp,
                color = Color.White,
                fontWeight = FontWeight.Medium,
            )
        }

        Text(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 20.dp),
            text = price,
            fontSize = 24.tdp,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ContinueButton(modifier: Modifier = Modifier.size(320.dp, 55.dp)) {
    val shape = RoundedCornerShape(15.dp)

    Box(
        modifier = modifier.background(color = ScarletRed, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Продолжить",
            fontSize = 20.tdp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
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
        SubDescRow(
            text = "Создана ваша личная программа упражнений\n" +
                    "Кегеля, фитнеса и дыхания."
        )
        SubDescRow(
            text = "Программа упражнений Кегеля (начинающий\n" +
                    "уровень) была создана с 3 занятиями в день \n" +
                    "для каждого уровня. Мы рекомендуем\n" +
                    "выполнять как минимум 2 занятия ежедневно."
        )
        SubDescRow(
            text = "Сильные мышцы живота и ног увеличивают\n" +
                    "сексуальное желание и производительность.\n" +
                    "Фитнес-упражнения (начинающий уровень)\n" +
                    "для укрепления этих групп мышц добавлены \n" +
                    "в вашу программу."
        )
        SubDescRow(
            text = "Правильный контроль дыхания снижает\n" +
                    "напряжение в вашем теле и разуме,\n" +
                    "увеличивая вашу концентрацию на\n" +
                    "сексуальной активности. Техники дыхания,\n" +
                    "созданные специально для вас, были\n" +
                    "добавлены в вашу программу."
        )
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
            painter = painterResource(Res.drawable.sub_arnold),
            contentDescription = null
        )

        Text(
            text = "Арнолд",
            fontSize = 16.tdp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "Техника Кегеля - это научно доказанный вид\n" +
                    "упражнений, направленный на укрепление\n" +
                    "мышц тазового дна для предотвращения\n" +
                    "и лечения преждевременной эякуляции,\n" +
                    "улучшения оргазма и сексуальной\n" +
                    "активности.",
            fontSize = 14.tdp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Регулярно выполняя упражнения Кегеля,\n" +
                    "вы можете дольше продержаться, иметь\n" +
                    "более сильные эрекции и более интенсивные\n" +
                    "оргазмы.",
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

    BoxWithConstraints {
        LazyRow(
            modifier = modifier,
            state = lazyListState,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(reviews) {
                ReviewUserCard(
                    modifier = Modifier.width(maxWidth * .7F),
                    name = it.name,
                    text = it.text,
                    stars = it.stars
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
                    painter = painterResource(Res.drawable.sub_arnold),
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
                fontWeight = FontWeight.Medium,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(5.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(stars) {
                    Image(
                        imageVector = vectorResource(Res.drawable.ic_star_kegle),
                        contentDescription = null
                    )
                }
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
                text = "Бесплатно",
                fontSize = 20.tdp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))
            PlanItemRow(text = "Фитнес упражнения", isInclude = true)
            PlanItemRow(text = "Тест на Мышцы Тазового Дн", isInclude = true)
            PlanItemRow(text = "Личный План", isInclude = false)
            PlanItemRow(text = "Вызовы", isInclude = false)
            PlanItemRow(text = "Советы по сексуальному здоровью", isInclude = false)
            PlanItemRow(text = "Дыхательный Упражнения", isInclude = false)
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
                text = "Премиум",
                fontSize = 20.tdp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))
            PlanItemRow(text = "Фитнес упражнения", isInclude = true)
            PlanItemRow(text = "Тест на Мышцы Тазового Дн", isInclude = true)
            PlanItemRow(text = "Личный План", isInclude = true)
            PlanItemRow(text = "Вызовы", isInclude = true)
            PlanItemRow(text = "Советы по сексуальному здоровью", isInclude = true)
            PlanItemRow(text = "Дыхательный Упражнения", isInclude = true)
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
            color = Color.White,
            lineHeight = 11.tdp
        )
    }
}