package org.example.project

import androidx.compose.runtime.Composable
import org.example.project.app.ReferralsNavHost
import org.example.project.designsystem.ReferralsTheme

@Composable
fun App() {
    ReferralsTheme {
        ReferralsNavHost()
    }
}
