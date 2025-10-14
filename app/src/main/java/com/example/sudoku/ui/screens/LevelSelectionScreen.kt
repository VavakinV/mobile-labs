package com.example.sudoku.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha

data class Level(
    val id: Int,
    val title: String,
    val description: String
)

@Composable
fun LevelSelectionScreen(
    levels: List<Level>,
    onLevelSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBarWithBack(title = "Выбор уровня", onBack = onBack)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(levels) { level ->
                LevelItem(level = level, onClick = { onLevelSelected(level.id) })
                Divider()
            }
        }
    }
}

@Composable
fun TopAppBarWithBack(title: String, onBack: () -> Unit) {
    Surface {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onBack() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = title, modifier = Modifier.align(Alignment.CenterVertically))
        }
    }
}

@Composable
fun LevelItem(level: Level, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(level.title)
            Spacer(modifier = Modifier.height(4.dp))
            Text(level.description, modifier = Modifier.alpha(0.8f))
        }
    }
}
