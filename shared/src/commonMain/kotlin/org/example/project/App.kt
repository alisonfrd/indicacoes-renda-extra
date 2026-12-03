package org.example.project

import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.app_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.safeContentPadding()) {
            Text(stringResource(Res.string.app_title))
        }
    }
}
