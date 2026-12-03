package org.example.project.feature.referrals.data

import indicacoes_kmp.shared.generated.resources.Res
import org.example.project.feature.referrals.domain.ReferralRepository

fun createJsonReferralRepository(): ReferralRepository = JsonReferralRepository(
    readJson = { Res.readBytes("files/statements.json").decodeToString() },
)
