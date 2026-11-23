
package com.selim.marinelog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.selim.marinelog.ui.theme.MarineLogTheme
import com.selim.marinelog.ui.theme.OceanDeep
import com.selim.marinelog.ui.theme.OceanTeal
import com.selim.marinelog.ui.theme.OceanFoam

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MarineLogTheme {
                MarineLogStarterScreen()
            }
        }
    }
}

@Composable
fun MarineLogStarterScreen() {

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Navigation added in a later milestone.
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {

            // Ocean-themed header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                OceanDeep,
                                OceanTeal
                            )
                        )
                    )
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "MarineLog",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )

                Text(
                    text = "Discover, record, protect.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OceanFoam
                )
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                Text(
                    text = "Welcome to MarineLog",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "Your marine-life discovery journal",
                    style = MaterialTheme.typography.bodyLarge
                )

                // Material 3 preview card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Ocean Theme Preview",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = "MarineLog uses Material 3 colours and typography.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Button(
                                onClick = {
                                    // Functionality added later.
                                }
                            ) {
                                Text("Save")
                            }

                            OutlinedButton(
                                onClick = {
                                    // Functionality added later.
                                }
                            ) {
                                Text("Cancel")
                            }
                        }

                        SuggestionChip(
                            onClick = {
                                // Filtering added later.
                            },
                            label = {
                                Text("Marine Mammals")
                            }
                        )
                    }
                }

                Text(
                    text = "Start exploring marine life",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Record sightings, discover species and build your personal marine journal.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MarineLogLightPreview() {
    MarineLogTheme(darkTheme = false) {
        MarineLogStarterScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun MarineLogDarkPreview() {
    MarineLogTheme(darkTheme = true) {
        MarineLogStarterScreen()
    }
}
