package com.example.platform.ads

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R

enum class AdPlacement(val allowed: Boolean) {
    HOME_FOOTER_BANNER(true),
    CALENDAR_FOOTER_BANNER(true),
    REVIEWS_NATIVE_CARD(true),
    // Strictly prohibited placements per responsible monetization policy:
    ALARM_SCREEN(false),
    ALARM_RINGING(false),
    LOCK_SCREEN(false),
    PRIVATE_DIARY(false),
    FLASH_INTERRUPTION(false),
    PERMISSION_PROMPT(false)
}

/**
 * Responsible Advertising Architecture.
 * - Sponsored cards open the Adsterra smartlink in the phone's browser ONLY when the user taps them.
 *   No popups, no automatic redirects, no hidden ad loading.
 * - Strictly enforces forbidden placements (never on Alarms, Diary, Lock screens, or Flash popups).
 * - Never sends private diary, sleep, Freestyle, or calendar text to ad networks.
 * - Works gracefully offline without blocking any core app feature.
 */
object LumaAdConfig {
    // Adsterra smartlink (publisher ID 32691820). Opened in the external browser on user tap only.
    const val SMARTLINK_URL = "https://asiafilm.org/4/fc8a8acdfbf53c3b97a996fe1c901693"

    // Official Google AdMob test unit IDs (kept for future native SDK use; not used by the smartlink)
    private const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_NATIVE_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"

    fun bannerUnitId(): String = if (BuildConfig.DEBUG) TEST_BANNER_UNIT_ID else TEST_BANNER_UNIT_ID
    fun nativeUnitId(): String = if (BuildConfig.DEBUG) TEST_NATIVE_UNIT_ID else TEST_NATIVE_UNIT_ID

    fun isPlacementPermitted(placement: AdPlacement, adsEnabled: Boolean): Boolean {
        return adsEnabled && placement.allowed
    }
}

@Composable
fun LumaResponsibleAdSlot(
    placement: AdPlacement,
    adsEnabled: Boolean,
    nonPersonalizedOnly: Boolean,
    modifier: Modifier = Modifier
) {
    if (!LumaAdConfig.isPlacementPermitted(placement, adsEnabled)) return

    val context = LocalContext.current
    val modeNote = if (nonPersonalizedOnly) "Non-personalized • Private data excluded" else "Standard consent • Private data excluded"

    Surface(
        onClick = {
            // User-initiated only: open the smartlink in the system browser.
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(LumaAdConfig.SMARTLINK_URL))
            try {
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                // No browser installed: silently do nothing.
            }
        },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = stringResource(R.string.ad_label_sponsored),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = stringResource(R.string.ad_label_sponsored),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = modeNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = "Visit",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}
