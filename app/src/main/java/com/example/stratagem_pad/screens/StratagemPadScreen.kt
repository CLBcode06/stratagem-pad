package com.example.stratagem_pad.screens

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.geometry.Offset

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import kotlinx.coroutines.delay

import java.time.LocalTime
import java.time.format.DateTimeFormatter


/*
 * ============================================================
 * HELLDIVERS — STRATAGEM CONSOLE
 * ============================================================
 *
 * GALAXY S22 — LANDSCAPE
 *
 * ============================================================
 */


/* ============================================================
   COLOURS
============================================================ */

private val Yellow = Color(0xFFF4C900)

private val YellowMuted = Color(0x85F4C900)

private val YellowLine = Color(0xB8F4C900)

private val Panel = Color(0xE00A0B0A)

private val Dark = Color(0xFF030303)

private val ArrowPanel = Color(0x151F1B00)


/* ============================================================
   STRATAGEM DATA
============================================================ */

private data class Stratagem(
    val name: String,
    val code: String
)


private val stratagems = listOf(

    Stratagem(
        name = "RESUPPLY",
        code = "↑ ↓ → ↑"
    ),

    Stratagem(
        name = "GUARD DOG",
        code = "↓ ↓ ↑ →"
    ),

    Stratagem(
        name = "ORBITAL STRIKE",
        code = "→ → ↓ ↑"
    ),

    Stratagem(
        name = "EAGLE REARM",
        code = "↑ ↑ ← →"
    ),

    Stratagem(
        name = "AUTOCANNON",
        code = "↓ → ↓ ↑"
    ),

    Stratagem(
        name = "SENTRY",
        code = "↓ ↓ → ↑"
    ),

    Stratagem(
        name = "AMMUNITION",
        code = "← ↓ → ↑"
    ),

    Stratagem(
        name = "MACHINE GUN",
        code = "↓ ← ↓ ↑ →"
    )
)


/* ============================================================
   DIRECTION
============================================================ */

private enum class Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT
}


/* ============================================================
   MAIN SCREEN
============================================================ */

@Composable
fun StratagemPadScreen() {

    val context = LocalContext.current

    /*
     * ========================================================
     * BATTERY
     * ========================================================
     */

    var batteryLevel by remember {

        mutableIntStateOf(
            readBatteryLevel(context)
        )
    }


    /*
     * ========================================================
     * TIME
     * ========================================================
     */

    var currentTime by remember {

        mutableStateOf(
            getCurrentTime()
        )
    }


    /*
     * ========================================================
     * UPDATE TIME + BATTERY
     * ========================================================
     */

    LaunchedEffect(Unit) {

        while (true) {

            currentTime = getCurrentTime()

            batteryLevel = readBatteryLevel(context)

            delay(1000)
        }
    }


    /*
     * ========================================================
     * FULL SCREEN
     * ========================================================
     */

    BoxWithConstraints(

        modifier = Modifier
            .fillMaxSize()
            .background(

                brush = Brush.radialGradient(

                    colors = listOf(
                        Color(0xFF171717),
                        Color(0xFF080909),
                        Color(0xFF030303)
                    )
                )
            )
    ) {

        val screenHeight = maxHeight

        val compact = screenHeight < 500.dp


        val hudPadding = if (compact) {
            5.dp
        } else {
            7.dp
        }


        val sectionGap = if (compact) {
            4.dp
        } else {
            6.dp
        }


        /*
         * ====================================================
         * HUD CONTENT
         * ====================================================
         */

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(hudPadding),

            verticalArrangement =
                Arrangement.spacedBy(sectionGap)
        ) {

            /*
             * HEADER
             */

            HudHeader(
                compact = compact
            )


            /*
             * MAIN CONTENT
             */

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                horizontalArrangement =
                    Arrangement.spacedBy(5.dp)
            ) {

                /*
                 * LEFT MENU
                 */

                StratagemMenuPanel(

                    modifier = Modifier
                        .width(215.dp)
                        .fillMaxHeight(),

                    compact = compact
                )


                /*
                 * RIGHT INPUT
                 */

                InputPanel(

                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),

                    compact = compact
                )
            }


            /*
             * BOTTOM
             */

            BottomSection(

                compact = compact,

                batteryLevel = batteryLevel,

                currentTime = currentTime
            )
        }


        /*
         * BACKGROUND
         */

        HudBackgroundEffects()


        /*
         * CORNERS
         */

        HudCornerBrackets()
    }
}


/* ============================================================
   HEADER
============================================================ */

@Composable
private fun HudHeader(
    compact: Boolean
) {
    val headerHeight = if (compact) {
        48.dp
    } else {
        60.dp
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
            .padding(
                start = 48.dp,
                end = 48.dp,
                top = 2.dp
            ),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "HELLDIVERS",
                    color = Yellow,
                    fontSize = if (compact) {
                        22.sp
                    } else {
                        28.sp
                    },
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(
                            includeFontPadding = false
                        )
                    )
                )

                Text(
                    text = "STRATAGEM INPUT",
                    color = Yellow,
                    fontSize = if (compact) {
                        8.sp
                    } else {
                        10.sp
                    },
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(
                            includeFontPadding = false
                        )
                    )
                )
            }

            Text(
                text = "FOR SUPER EARTH",
                color = Yellow,
                fontSize = if (compact) {
                    8.sp
                } else {
                    10.sp
                },
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(
                        includeFontPadding = false
                    )
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Yellow)
        )
    }
}


/* ============================================================
   STRATAGEM MENU
============================================================ */

@Composable
private fun StratagemMenuPanel(

    modifier: Modifier,

    compact: Boolean
) {

    Column(

        modifier = modifier
            .border(
                width = 2.dp,
                color = YellowLine
            )
            .background(Panel)
            .padding(5.dp)
    ) {

        Box(

            modifier = Modifier
                .fillMaxWidth()
                .height(
                    if (compact) {
                        25.dp
                    } else {
                        29.dp
                    }
                ),

            contentAlignment =
                Alignment.CenterStart
        ) {

            Text(

                text = "STRATAGEMS",

                color = Yellow,

                fontSize = if (compact) {
                    8.sp
                } else {
                    9.sp
                },

                fontWeight =
                    FontWeight.Bold,

                letterSpacing = 1.5.sp,

                modifier = Modifier.padding(
                    start = 3.dp
                )
            )
        }


        Box(

            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Yellow)
        )


        Spacer(
            modifier = Modifier.height(2.dp)
        )


        FilterGrid(
            compact = compact
        )


        Spacer(
            modifier = Modifier.height(3.dp)
        )


        /*
         * ====================================================
         * STRATAGEM LIST
         * ====================================================
         */

        LazyColumn(

            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            items(

                items = stratagems,

                key = {
                    it.name
                }

            ) { stratagem ->

                StratagemItem(

                    stratagem = stratagem,

                    compact = compact
                )
            }
        }
    }
}


/* ============================================================
   FILTER GRID
============================================================ */

@Composable
private fun FilterGrid(
    compact: Boolean
) {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(
                vertical = 1.dp
            ),

        verticalArrangement =
            Arrangement.spacedBy(2.dp)
    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(2.dp)
        ) {

            FilterButton(

                text = "ALL",

                active = true,

                modifier = Modifier.weight(1f),

                compact = compact
            )


            FilterButton(

                text = "MISSION",

                modifier = Modifier.weight(1f),

                compact = compact
            )
        }


        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(2.dp)
        ) {

            FilterButton(

                text = "EAGLE",

                modifier = Modifier.weight(1f),

                compact = compact
            )


            FilterButton(

                text = "ORBITAL",

                modifier = Modifier.weight(1f),

                compact = compact
            )
        }


        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(2.dp)
        ) {

            FilterButton(

                text = "EQUIPMENT",

                modifier = Modifier.weight(1f),

                compact = compact
            )


            FilterButton(

                text = "DEFENSIVE",

                modifier = Modifier.weight(1f),

                compact = compact
            )
        }
    }
}


/* ============================================================
   FILTER BUTTON
============================================================ */

@Composable
private fun FilterButton(
    text: String,
    modifier: Modifier,
    active: Boolean = false,
    compact: Boolean
) {
    Box(
        modifier = modifier
            .height(
                if (compact) {
                    18.dp
                } else {
                    20.dp
                }
            )
            .border(
                width = 1.dp,
                color = if (active) {
                    Yellow
                } else {
                    Color(0x6BF4C900)
                }
            )
            .background(
                if (active) {
                    Yellow
                } else {
                    Color(0x06F4C900)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (active) {
                Color(0xFF080808)
            } else {
                Yellow
            },
            fontSize = if (compact) {
                7.sp
            } else {
                8.sp
            },
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            style = TextStyle(
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false
                ),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
    }
}


/* ============================================================
   STRATAGEM ITEM
============================================================ */

@Composable
private fun StratagemItem(
    stratagem: Stratagem,
    compact: Boolean
) {
    val itemHeight = if (compact) {
        52.dp
    } else {
        58.dp
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight)
            .border(
                width = 1.dp,
                color = Color(0x7AF4C900)
            )
            .background(
                Color(0x06F4C900)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            /*
             * STRATAGEM NAME
             */
            Text(
                text = stratagem.name,
                color = Yellow,
                fontSize = if (compact) {
                    6.sp
                } else {
                    7.sp
                },
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.35.sp,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(
                        includeFontPadding = false
                    ),
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )

            /*
             * BALANCED GAP BETWEEN NAME AND ARROWS
             */
            Spacer(
                modifier = Modifier.height(
                    if (compact) {
                        4.dp
                    } else {
                        5.dp
                    }
                )
            )

            /*
             * ARROW CODE
             */
            BlockArrowRow(
                code = stratagem.code,
                compact = compact
            )
        }
    }
}


/* ============================================================
   BLOCK ARROW ROW
============================================================ */

@Composable
private fun BlockArrowRow(

    code: String,

    compact: Boolean
) {

    val directions = code
        .trim()
        .split(
            Regex("\\s+")
        )
        .mapNotNull { symbol ->

            when (symbol) {

                "↑" -> Direction.UP

                "↓" -> Direction.DOWN

                "←" -> Direction.LEFT

                "→" -> Direction.RIGHT

                else -> null
            }
        }


    val arrowSize = if (compact) {
        13.dp
    } else {
        15.dp
    }


    val arrowSpacing = if (compact) {
        3.dp
    } else {
        4.dp
    }


    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.Center,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        directions.forEachIndexed { index, direction ->

            if (index > 0) {

                Spacer(

                    modifier = Modifier.width(
                        arrowSpacing
                    )
                )
            }


            SmallBlockArrow(

                direction = direction,

                modifier = Modifier
                    .width(arrowSize)
                    .height(arrowSize)
            )
        }
    }
}


/* ============================================================
   SHARED BLOCK ARROW PATH (BASE: RIGHT)
============================================================ */

private fun createRightArrowPath(
    width: Float,
    height: Float
): Path {
    val shaftTop = height * 0.28f
    val shaftBottom = height * 0.72f
    val shoulderX = width * 0.52f
    val tipX = width
    val tipY = height * 0.50f

    return Path().apply {
        moveTo(0f, shaftTop)
        lineTo(shoulderX, shaftTop)
        lineTo(shoulderX, 0f)
        lineTo(tipX, tipY)
        lineTo(shoulderX, height)
        lineTo(shoulderX, shaftBottom)
        lineTo(0f, shaftBottom)
        close()
    }
}


/* ============================================================
   SMALL BLOCK ARROW
============================================================ */

@Composable
private fun SmallBlockArrow(
    direction: Direction,
    modifier: Modifier
) {
    Canvas(
        modifier = modifier
    ) {
        val degrees = when (direction) {
            Direction.RIGHT -> 0f
            Direction.DOWN -> 90f
            Direction.LEFT -> 180f
            Direction.UP -> 270f
        }

        drawContext.transform.rotate(
            degrees = degrees,
            pivot = center
        )

        val path = createRightArrowPath(
            width = size.width,
            height = size.height
        )

        drawPath(
            path = path,
            color = Yellow
        )
    }
}


/* ============================================================
   DIRECTION BUTTON
============================================================ */

@Composable
private fun DirectionButton(
    direction: Direction,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .border(
                width = 2.dp,
                color = Yellow
            )
            .background(
                ArrowPanel
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.50f)
                .fillMaxHeight(0.50f)
        ) {
            val degrees = when (direction) {
                Direction.RIGHT -> 0f
                Direction.DOWN -> 90f
                Direction.LEFT -> 180f
                Direction.UP -> 270f
            }

            drawContext.transform.rotate(
                degrees = degrees,
                pivot = center
            )

            val path = createRightArrowPath(
                width = size.width,
                height = size.height
            )

            drawPath(
                path = path,
                color = Yellow
            )
        }
    }
}


/* ============================================================
   INPUT PANEL
============================================================ */

@Composable
private fun InputPanel(

    modifier: Modifier,

    compact: Boolean
) {

    Column(

        modifier = modifier
            .border(

                width = 2.dp,

                color = YellowLine
            )
            .background(Panel)
            .padding(

                if (compact) {
                    6.dp
                } else {
                    7.dp
                }
            ),

        verticalArrangement =
            Arrangement.spacedBy(

                if (compact) {
                    4.dp
                } else {
                    5.dp
                }
            )
    ) {

        Box(

            modifier = Modifier
                .fillMaxWidth()
                .height(

                    if (compact) {
                        28.dp
                    } else {
                        32.dp
                    }
                ),

            contentAlignment =
                Alignment.CenterStart
        ) {

            Text(

                text = "ENTER STRATAGEM CODE",

                color = Yellow,

                fontSize = if (compact) {
                    9.sp
                } else {
                    10.sp
                },

                fontWeight =
                    FontWeight.Bold,

                letterSpacing = 2.sp,

                modifier = Modifier.padding(
                    start = 3.dp
                )
            )
        }


        Box(

            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Yellow)
        )


        Row(

            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),

            horizontalArrangement =
                Arrangement.spacedBy(5.dp)
        ) {

            DirectionButton(
                direction = Direction.UP,
                modifier = Modifier.weight(1f)
            )


            DirectionButton(
                direction = Direction.DOWN,
                modifier = Modifier.weight(1f)
            )


            DirectionButton(
                direction = Direction.LEFT,
                modifier = Modifier.weight(1f)
            )


            DirectionButton(
                direction = Direction.RIGHT,
                modifier = Modifier.weight(1f)
            )
        }


        Box(

            modifier = Modifier
                .fillMaxWidth()
                .height(

                    if (compact) {
                        42.dp
                    } else {
                        48.dp
                    }
                )
                .border(

                    width = 1.dp,

                    color = YellowMuted
                ),

            contentAlignment =
                Alignment.Center
        ) {

            Text(

                text =
                    "_ _ _ _ _ _ _ _ _ _ _ _",

                color = Yellow,

                fontSize = if (compact) {
                    18.sp
                } else {
                    20.sp
                },

                fontWeight =
                    FontWeight.Bold,

                letterSpacing = 1.sp,

                textAlign =
                    TextAlign.Center
            )
        }


        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            ControlButton(
                text = "BACK",
                compact = compact
            )


            ControlButton(
                text = "CLEAR",
                compact = compact
            )
        }
    }
}


/* ============================================================
   CONTROL BUTTON
============================================================ */

@Composable
private fun ControlButton(

    text: String,

    compact: Boolean
) {

    Box(

        modifier = Modifier
            .width(

                if (compact) {
                    68.dp
                } else {
                    78.dp
                }
            )
            .height(

                if (compact) {
                    28.dp
                } else {
                    31.dp
                }
            )
            .border(

                width = 2.dp,

                color = Yellow
            )
            .background(
                Color(0x0AF4C900)
            ),

        contentAlignment =
            Alignment.Center
    ) {

        Text(

            text = text,

            color = Yellow,

            fontSize = if (compact) {
                7.sp
            } else {
                8.sp
            },

            fontWeight =
                FontWeight.Bold,

            letterSpacing = 1.sp,

            textAlign =
                TextAlign.Center,

            style = TextStyle(
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false
                )
            )
        )
    }
}


/* ============================================================
   BOTTOM SECTION
============================================================ */

@Composable
private fun BottomSection(

    compact: Boolean,

    batteryLevel: Int,

    currentTime: String
) {

    val bottomHeight = if (compact) {
        52.dp
    } else {
        58.dp
    }


    Row(

        modifier = Modifier
            .fillMaxWidth()
            .height(bottomHeight),

        horizontalArrangement =
            Arrangement.spacedBy(5.dp)
    ) {

        Row(

            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .border(

                    width = 2.dp,

                    color = YellowLine
                )
                .background(Panel)
                .padding(4.dp),

            horizontalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            NavigationButton(

                text = "STRATAGEMS",

                active = true,

                modifier = Modifier.weight(1f),

                compact = compact
            )


            NavigationButton(

                text = "COMS",

                modifier = Modifier.weight(1f),

                compact = compact
            )


            NavigationButton(

                text = "STRATAGEM HERO",

                modifier = Modifier.weight(1f),

                compact = compact
            )
        }


        StatusPanel(

            compact = compact,

            batteryLevel = batteryLevel,

            currentTime = currentTime
        )
    }
}


/* ============================================================
   NAVIGATION BUTTON
============================================================ */

@Composable
private fun NavigationButton(

    text: String,

    modifier: Modifier,

    active: Boolean = false,

    compact: Boolean
) {

    Box(

        modifier = modifier
            .fillMaxHeight()
            .border(

                width = 2.dp,

                color = if (active) {
                    Yellow
                } else {
                    Color(0x73F4C900)
                }
            )
            .background(

                if (active) {
                    Yellow
                } else {
                    Color(0x06F4C900)
                }
            ),

        contentAlignment =
            Alignment.Center
    ) {

        Text(

            text = text,

            color = if (active) {
                Color(0xFF080808)
            } else {
                Yellow
            },

            fontSize = if (compact) {
                7.sp
            } else {
                8.sp
            },

            fontWeight =
                FontWeight.Bold,

            letterSpacing = 0.6.sp,

            textAlign =
                TextAlign.Center,

            style = TextStyle(
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false
                ),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
    }
}


/* ============================================================
   STATUS PANEL
============================================================ */

@Composable
private fun StatusPanel(

    compact: Boolean,

    batteryLevel: Int,

    currentTime: String
) {

    Column(

        modifier = Modifier
            .width(

                if (compact) {
                    105.dp
                } else {
                    115.dp
                }
            )
            .fillMaxHeight()
            .border(

                width = 2.dp,

                color = Yellow
            )
            .background(Panel)
            .padding(

                horizontal = 7.dp,

                vertical = 4.dp
            ),

        verticalArrangement =
            Arrangement.SpaceEvenly
    ) {

        StatusRow(
            label = "STATUS",
            value = "ACTIVE",
            compact = compact
        )


        StatusRow(
            label = "POWER",
            value = "$batteryLevel%",
            compact = compact
        )


        StatusRow(
            label = "TIME",
            value = currentTime,
            compact = compact
        )
    }
}


/* ============================================================
   STATUS ROW
============================================================ */

@Composable
private fun StatusRow(

    label: String,

    value: String,

    compact: Boolean
) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(

            text = label,

            color = Yellow,

            fontSize = if (compact) {
                5.5.sp
            } else {
                6.5.sp
            },

            letterSpacing = 0.8.sp,

            style = TextStyle(
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false
                )
            )
        )


        Text(

            text = value,

            color = Yellow,

            fontSize = if (compact) {
                5.5.sp
            } else {
                6.5.sp
            },

            fontWeight =
                FontWeight.Bold,

            letterSpacing = 0.7.sp,

            textAlign =
                TextAlign.End,

            style = TextStyle(
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false
                )
            )
        )
    }
}


/* ============================================================
   BATTERY
============================================================ */

private fun readBatteryLevel(

    context: Context

): Int {

    val batteryIntent = context.registerReceiver(

        null,

        IntentFilter(
            Intent.ACTION_BATTERY_CHANGED
        )
    )


    if (batteryIntent == null) {
        return 0
    }


    val level = batteryIntent.getIntExtra(

        BatteryManager.EXTRA_LEVEL,

        -1
    )


    val scale = batteryIntent.getIntExtra(

        BatteryManager.EXTRA_SCALE,

        -1
    )


    if (level < 0 || scale <= 0) {
        return 0
    }


    return (
            level * 100
            ) / scale
}


/* ============================================================
   TIME
============================================================ */

private fun getCurrentTime(): String {

    return LocalTime
        .now()
        .format(

            DateTimeFormatter.ofPattern(
                "HH:mm:ss"
            )
        )
}


/* ============================================================
   BACKGROUND EFFECTS
============================================================ */

@Composable
private fun HudBackgroundEffects() {

    Canvas(

        modifier = Modifier.fillMaxSize()
    ) {

        val spacing =
            4.dp.toPx()


        var y = 0f


        while (y < size.height) {

            drawLine(

                color = Color.White.copy(
                    alpha = 0.018f
                ),

                start = Offset(
                    0f,
                    y
                ),

                end = Offset(
                    size.width,
                    y
                ),

                strokeWidth =
                    1.dp.toPx()
            )


            y += spacing
        }


        drawRect(

            brush = Brush.radialGradient(

                colors = listOf(

                    Color.Transparent,

                    Color.Black.copy(
                        alpha = 0.58f
                    )
                ),

                center = Offset(

                    size.width / 2f,

                    size.height / 2f
                ),

                radius =
                    size.maxDimension * 0.72f
            )
        )
    }
}


/* ============================================================
   CORNER BRACKETS
============================================================ */

@Composable
private fun HudCornerBrackets() {

    Canvas(

        modifier = Modifier.fillMaxSize()
    ) {

        val bracketWidth =
            28.dp.toPx()

        val bracketHeight =
            28.dp.toPx()

        val thickness =
            3.dp.toPx()

        val left =
            7.dp.toPx()

        val right =
            size.width - 7.dp.toPx()

        val top =
            7.dp.toPx()

        val bottom =
            size.height - 7.dp.toPx()


        /*
         * TOP LEFT
         */

        drawLine(

            color = Yellow,

            start = Offset(
                left,
                top
            ),

            end = Offset(
                left + bracketWidth,
                top
            ),

            strokeWidth = thickness
        )


        drawLine(

            color = Yellow,

            start = Offset(
                left,
                top
            ),

            end = Offset(
                left,
                top + bracketHeight
            ),

            strokeWidth = thickness
        )


        /*
         * TOP RIGHT
         */

        drawLine(

            color = Yellow,

            start = Offset(
                right,
                top
            ),

            end = Offset(
                right - bracketWidth,
                top
            ),

            strokeWidth = thickness
        )


        drawLine(

            color = Yellow,

            start = Offset(
                right,
                top
            ),

            end = Offset(
                right,
                top + bracketHeight
            ),

            strokeWidth = thickness
        )


        /*
         * BOTTOM LEFT
         */

        drawLine(

            color = Yellow,

            start = Offset(
                left,
                bottom
            ),

            end = Offset(
                left + bracketWidth,
                bottom
            ),

            strokeWidth = thickness
        )


        drawLine(

            color = Yellow,

            start = Offset(
                left,
                bottom
            ),

            end = Offset(
                left,
                bottom - bracketHeight
            ),

            strokeWidth = thickness
        )


        /*
         * BOTTOM RIGHT
         */

        drawLine(

            color = Yellow,

            start = Offset(
                right,
                bottom
            ),

            end = Offset(
                right - bracketWidth,
                bottom
            ),

            strokeWidth = thickness
        )


        drawLine(

            color = Yellow,

            start = Offset(
                right,
                bottom
            ),

            end = Offset(
                right,
                bottom - bracketHeight
            ),

            strokeWidth = thickness
        )
    }
}