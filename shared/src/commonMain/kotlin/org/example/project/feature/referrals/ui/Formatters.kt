package org.example.project.feature.referrals.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.example.project.core.DateFormatter
import org.example.project.core.MoneyFormatter
import org.example.project.core.createDateFormatter
import org.example.project.core.createMoneyFormatter

@Composable
fun rememberMoneyFormatter(): MoneyFormatter = remember { createMoneyFormatter() }

@Composable
fun rememberDateFormatter(): DateFormatter = remember { createDateFormatter() }
