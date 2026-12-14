package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.update.GitHubReleaseInfo
import com.example.data.update.UpdateCheckStatus
import com.example.data.update.UpdateErrorReason
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors

@Composable
fun AppUpdateDialog(
    savedRepo: String,
    updateStatus: UpdateCheckStatus,
    strings: AppStrings,
    onSaveAndCheck: (String) -> Unit,
    onOpenDownloadUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var repoInput by remember(savedRepo) { mutableStateOf(savedRepo) }
    val statusBoxShape = RoundedCornerShape(16.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdateAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.appUpdates)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.installedVersionLabel(BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = strings.githubRepoLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )

                GlassTextField(
                    value = repoInput,
                    onValueChange = { repoInput = it },
                    placeholder = strings.githubRepoHint,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_repo_input")
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .softRoundedShadow(16.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.20f else 0.06f, 2.dp)
                        .clip(statusBoxShape)
                        .background(softInnerGlassBrush(ext.isDark))
                        .border(0.9.dp, softGlassRimBrush(ext.isDark), statusBoxShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (updateStatus) {
                        is UpdateCheckStatus.Idle,
                        is UpdateCheckStatus.NeedsRepoSetup -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.needsRepoSetupMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText
                                )
                            }
                        }

                        is UpdateCheckStatus.Checking -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = strings.checkingUpdates,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        is UpdateCheckStatus.UpToDate -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ext.positive,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.upToDateMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.positive
                                )
                            }
                        }

                        is UpdateCheckStatus.UpdateAvailable -> {
                            Text(
                                text = strings.updateAvailableMsg(
                                    newVer = updateStatus.release.tagName,
                                    curVer = "v${updateStatus.currentVersion}"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (updateStatus.release.releaseNotes.isNotBlank()) {
                                Text(
                                    text = updateStatus.release.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            SilkGradientButton(
                                text = strings.updateNow,
                                icon = Icons.Rounded.Download,
                                onClick = { onOpenDownloadUrl(updateStatus.release.downloadUrl) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dialog_update_now_button")
                            )
                            if (updateStatus.release.releasePageUrl.isNotBlank() &&
                                updateStatus.release.releasePageUrl != updateStatus.release.downloadUrl
                            ) {
                                TextButton(
                                    onClick = { onOpenDownloadUrl(updateStatus.release.releasePageUrl) },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(strings.openReleasePage)
                                }
                            }
                        }

                        is UpdateCheckStatus.Error -> {
                            val errMsg = when (updateStatus.reason) {
                                UpdateErrorReason.INVALID_REPO -> strings.updateInvalidRepoMsg
                                UpdateErrorReason.NOT_FOUND -> strings.updateNotFoundMsg
                                UpdateErrorReason.NETWORK -> strings.updateNetworkErrorMsg
                                UpdateErrorReason.RATE_LIMITED -> strings.updateRateLimitMsg
                                UpdateErrorReason.UNKNOWN -> strings.updateNetworkErrorMsg
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = ext.negative,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.negative
                                )
                            }
                        }
                    }
                }

                Text(
                    text = strings.updateKeepDataNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveAndCheck(repoInput.trim()) },
                enabled = updateStatus !is UpdateCheckStatus.Checking,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("check_update_button")
            ) {
                Text(strings.saveAndCheck)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.done)
            }
        }
    )
}

@Composable
fun UpdateAvailablePromptDialog(
    currentVersion: String,
    release: GitHubReleaseInfo,
    strings: AppStrings,
    onUpdateNow: () -> Unit,
    onUpdatePageOpen: (String) -> Unit,
    onSkipVersion: () -> Unit,
    onLater: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val noteShape = RoundedCornerShape(14.dp)

    AlertDialog(
        onDismissRequest = onLater,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(ext.positiveContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdateAlt,
                        contentDescription = null,
                        tint = ext.positive,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(strings.updateAvailableTitle)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.updateAvailableMsg(release.tagName, "v$currentVersion"),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                if (release.releaseNotes.isNotBlank()) {
                    Text(
                        text = release.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(noteShape)
                            .background(softInnerGlassBrush(ext.isDark))
                            .border(0.8.dp, softGlassRimBrush(ext.isDark), noteShape)
                            .padding(10.dp)
                    )
                }
                Text(
                    text = strings.updateKeepDataNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                if (release.releasePageUrl.isNotBlank() && release.releasePageUrl != release.downloadUrl) {
                    TextButton(
                        onClick = { onUpdatePageOpen(release.releasePageUrl) },
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Text(strings.openReleasePage)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUpdateNow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("update_now_button")
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.updateNow)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onSkipVersion) {
                    Text(strings.skipThisVersion)
                }
                TextButton(onClick = onLater) {
                    Text(strings.updateLater)
                }
            }
        }
    )
}
