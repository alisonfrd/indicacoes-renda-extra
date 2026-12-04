package org.example.project

import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.project.app.ReferralsNavHost
import org.example.project.designsystem.ReferralsTheme

@Composable
fun App() {
    ReferralsTheme {
        ReferralsNavHost(modifier = Modifier.safeContentPadding())
    }
}
