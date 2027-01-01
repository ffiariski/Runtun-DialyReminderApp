package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector

data class TaskIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

object TaskIcons {
    val options: List<TaskIconOption> = listOf(
        TaskIconOption("check", "Umum", Icons.Rounded.CheckCircle),
        TaskIconOption("water", "Minum", Icons.Rounded.WaterDrop),
        TaskIconOption("run", "Lari", Icons.Rounded.DirectionsRun),
        TaskIconOption("fitness", "Olahraga", Icons.Rounded.FitnessCenter),
        TaskIconOption("book", "Baca", Icons.Rounded.AutoStories),
        TaskIconOption("mind", "Tenang", Icons.Rounded.SelfImprovement),
        TaskIconOption("sleep", "Tidur", Icons.Rounded.Bedtime),
        TaskIconOption("journal", "Catat", Icons.Rounded.EditNote),
        TaskIconOption("clean", "Rapikan", Icons.Rounded.CleaningServices),
        TaskIconOption("work", "Fokus", Icons.Rounded.WorkOutline)
    )

    fun iconFor(key: String): ImageVector =
        options.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.CheckCircle

    val quickSuggestions: List<Triple<String, String, String>> = listOf(
        Triple("Minum 8 gelas air", "Segelas setelah bangun tidur", "water"),
        Triple("Olahraga 20 menit", "Jalan cepat atau peregangan", "fitness"),
        Triple("Baca 10 halaman", "Buku favorit sebelum tidur", "book"),
        Triple("Meditasi 5 menit", "Tarik napas tenang", "mind"),
        Triple("Rapikan meja kerja", "Sebelum menutup hari", "clean"),
        Triple("Tidur sebelum jam 23", "Jaga kualitas istirahat", "sleep")
    )
}
