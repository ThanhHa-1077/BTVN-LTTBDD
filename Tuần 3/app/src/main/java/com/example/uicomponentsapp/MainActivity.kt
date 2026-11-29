
package com.example.uicomponentsapp


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                UIComponentsApp()
            }
        }
    }
}

@Composable
fun UIComponentsApp() {
    var currentScreen by remember {
        mutableStateOf("welcome")
    }

    BackHandler(enabled = currentScreen != "welcome") {
        currentScreen = if (currentScreen == "list") {
            "welcome"
        } else {
            "list"
        }
    }

    when (currentScreen) {
        "welcome" -> WelcomeScreen {
            currentScreen = "list"
        }

        "list" -> ComponentsListScreen {
            currentScreen = it
        }

        else -> DetailScreen(
            title = currentScreen,
            onBack = { currentScreen = "list" }
        )
    }
}

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Image(
            painter = painterResource(id = R.drawable.compose_logo),
            contentDescription = "Jetpack Compose Logo",
            modifier = Modifier.size(150.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Jetpack Compose",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2196F3)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Jetpack Compose is a modern UI toolkit " +
                    "for building native Android applications.",
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2196F3)
            )
        ) {
            Text("I'm ready")
        }
    }
}

@Composable
fun ComponentsListScreen(
    onSelect: (String) -> Unit
) {
    val groups = listOf(
        "Display" to listOf("Text", "Image"),
        "Input" to listOf(
            "TextField",
            "PasswordField",
            "Toggle",
            "Slider",
            "DatePicker"
        ),
        "Layout" to listOf("Column", "Row"),
        "Selection" to listOf(
            "Button",
            "Checkbox",
            "RadioButton",
            "Picker"
        ),
        "Navigation" to listOf(
            "NavigationView",
            "TabBar",
            "Menu"
        ),
        "Content" to listOf(
            "List",
            "Card",
            "Divider"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "UI Components List",
                fontSize = 22.sp,
                color = Color(0xFF2196F3),
                modifier = Modifier.padding(12.dp)
            )
        }

        groups.forEach { (group, components) ->
            item {
                Text(
                    text = group,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            items(components) { component ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable {
                            onSelect(component)
                        },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFBBDEFB)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = component,
                            fontWeight = FontWeight.Bold
                        )

                        Text(

                            text = when (component) {
                                "Text" -> "Displays text"
                                "Image" -> "Displays an image"
                                "TextField" -> "Input field for text"
                                "PasswordField" -> "Input field for passwords"
                                "Toggle" -> "On/off switch"
                                "Slider" -> "Selects a value from a range"
                                "DatePicker" -> "Selects a date"
                                "Column" -> "Arranges elements vertically"
                                "Row" -> "Arranges elements horizontally"
                                "Button" -> "Triggers an action when tapped"
                                "Checkbox" -> "Selects multiple options"
                                "RadioButton" -> "Selects a single option"
                                "Picker" -> "Selects a value from a list"
                                "NavigationView" -> "Navigation container"
                                "TabBar" -> "Switches between sections"
                                "Menu" -> "Shows menu options"
                                "List" -> "Displays a list of items"
                                "Card" -> "Container for content"
                                "Divider" -> "Separates content"
                                else -> ""
                            },

                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(
    title: String,
    onBack: () -> Unit
) {
    var input by remember(title) {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("‹ Back")
            }

            Text(
                text = when (title) {
                    "Text" -> "Text Detail"
                    "Image" -> "Images"
                    "Row" -> "Row Layout"
                    else -> title
                },
                fontSize = 22.sp,
                color = Color(0xFF2196F3)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (title) {
                "Text" -> TextDemo()

                "Image" -> ImageDemo()

                "TextField" -> {
                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = {
                                input = it
                            },
                            label = {
                                Text("Thông tin nhập")
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Text(
                            text = if (input.isEmpty()) {
                                "Tự động cập nhật dữ liệu theo textfield"
                            } else {
                                input
                            },
                            color = Color.Red,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                "Row" -> RowDemo()

                "Column" -> ColumnDemo()

                else -> Text(
                    text = "Demo: $title",
                    fontSize = 20.sp
                )
            }
        }
    }
}


@Composable
fun TextDemo() {
    val styledText = buildAnnotatedString {
        withStyle(SpanStyle(color = Color(0xFF222222))) {
            append("The ")
        }

        withStyle(
            SpanStyle(
                color = Color(0xFF222222),
                textDecoration = TextDecoration.LineThrough
            )
        ) {
            append("quick")
        }

        append(" ")

        withStyle(
            SpanStyle(
                color = Color(0xFFB77922),
                fontSize = 35.sp
            )
        ) {
            append("Brown")
        }

        append("\n")

        withStyle(SpanStyle(color = Color(0xFF222222))) {
            append("fox ")
        }

        withStyle(
            SpanStyle(
                color = Color(0xFF222222),
                letterSpacing = 5.sp
            )
        ) {
            append("jumps")
        }

        append(" ")

        withStyle(
            SpanStyle(
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic
            )
        ) {
            append("over")
        }

        append("\n")

        withStyle(
            SpanStyle(
                color = Color(0xFF222222),
                textDecoration = TextDecoration.Underline
            )
        ) {
            append("the")
        }

        append(" ")

        withStyle(
            SpanStyle(
                color = Color(0xFF444444),
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontSize = 18.sp
            )
        ) {
            append("lazy")
        }

        withStyle(SpanStyle(color = Color(0xFF222222))) {
            append(" dog.")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = styledText,
            fontSize = 25.sp,
            lineHeight = 43.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        HorizontalDivider(
            color = Color(0xFFE5E5E5)
        )
    }
}

@Composable
fun ImageDemo() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.uth_building
            ),
            contentDescription = "Tòa nhà UTH",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "https://www.uth.edu.vn",
            color = Color(0xFF2196F3),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Image(
            painter = painterResource(
                id = R.drawable.uth_campus
            ),
            contentDescription = "Sân trường UTH",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "In app",
            fontSize = 12.sp
        )
    }
}


@Composable
fun RowDemo() {
    Column(
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {
        repeat(4) {
            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(55.dp)
                            .background(
                                color = if (index == 1) {
                                    Color(0xFF4F83E9)
                                } else {
                                    Color(0xFFA7C3F1)
                                },
                                shape = RoundedCornerShape(10.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun ColumnDemo() {
    Row(
        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {
        repeat(3) {
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp)
                            .background(
                                color = if (index == 1) {
                                    Color(0xFF4F83E9)
                                } else {
                                    Color(0xFFA7C3F1)
                                },
                                shape = RoundedCornerShape(10.dp)
                            )
                    )
                }
            }
        }
    }
}
