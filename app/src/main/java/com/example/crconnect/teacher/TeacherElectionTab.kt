package com.example.crconnect.teacher

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.crconnect.BuildConfig
import com.example.crconnect.student.GlassySmoothSwitch
import com.example.crconnect.student.LocalIsDarkTheme
import com.example.crconnect.student.PlusJakartaSansFontFamily

@Composable
fun TeacherElectionTab(
    uiState: TeacherPortalUiState,
    onToggleGate: (Boolean) -> Unit,
    onAdjustTimerMs: (Long) -> Unit,
    onTogglePauseResume: () -> Unit,
    onEndVotingNow: () -> Unit,
    onAddCandidate: (name: String, manifesto: String) -> Unit,
    onUpdateCandidate: (id: String, name: String, manifesto: String) -> Unit,
    onDeleteCandidate: (TeacherCandidateItem) -> Unit,
    onDebugTestVote: (TeacherCandidateItem) -> Unit,
    onPromoteWinnerToCr: (TeacherCandidateItem) -> Unit,
    onStartRunOff: () -> Unit,
    onResetElection: () -> Unit,
    onExportPdf: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF131C31) else Color.White
    val cardBorder = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val ink = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val mute = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    var newCandName by remember { mutableStateOf("") }
    var newCandManifesto by remember { mutableStateOf("") }
    var editingCandidate by remember { mutableStateOf<TeacherCandidateItem?>(null) }

    var confirmEndVoting by remember { mutableStateOf(false) }
    var confirmRunOff by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var candidateToDelete by remember { mutableStateOf<TeacherCandidateItem?>(null) }

    val tiedLeaders = remember(uiState.candidates) {
        detectElectionTieCandidates(uiState.candidates)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. MASTER GATE & LIVE COUNTDOWN HERO CARD
        val gateGradient = when {
            uiState.isGateOpen && !uiState.isPaused -> Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF0284C7)))
            uiState.isGateOpen && uiState.isPaused -> Brush.linearGradient(listOf(Color(0xFFD97706), Color(0xFFB45309)))
            else -> Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A)))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(gateGradient)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Master Voting Gate · Sec ${uiState.profile.activeSection.ifBlank { "--" }}",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (uiState.isGateOpen) "Students in this section can cast live votes"
                        else "Portal is locked for students",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                GlassySmoothSwitch(
                    checked = uiState.isGateOpen,
                    onCheckedChange = onToggleGate,
                    checkedTrackColor = Color(0xFF10B981)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "REMAINING TIME",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                    Text(
                        text = uiState.timerText,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = uiState.timerStatus,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            // Timer Adjustment Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimerChipButton("+5m", enabled = uiState.isGateOpen, Modifier.weight(1f)) {
                    onAdjustTimerMs(5 * 60_000L)
                }
                TimerChipButton("+10m", enabled = uiState.isGateOpen, Modifier.weight(1f)) {
                    onAdjustTimerMs(10 * 60_000L)
                }
                TimerChipButton("-5m", enabled = uiState.isGateOpen, Modifier.weight(1f)) {
                    onAdjustTimerMs(-5 * 60_000L)
                }
            }

            if (uiState.isGateOpen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .clickable { onTogglePauseResume() }
                            .padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (uiState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isPaused) "Resume" else "Pause",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFEF4444))
                            .clickable { confirmEndVoting = true }
                            .padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "End Now",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 2. LIVE KPI BENTO ROW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ElectionMetricTile("Total Votes", "${uiState.totalVotes}", Color(0xFF2563EB), cardBg, cardBorder, ink, mute, Modifier.weight(1f))
            ElectionMetricTile("Voters", "${uiState.voterCount}", Color(0xFF8B5CF6), cardBg, cardBorder, ink, mute, Modifier.weight(1f))
            ElectionMetricTile("Turnout", "${uiState.turnoutPct}%", Color(0xFF10B981), cardBg, cardBorder, ink, mute, Modifier.weight(1f))
        }

        // Tie Banner
        if (tiedLeaders.size >= 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isDark) Color(0x26F59E0B) else Color(0xFFFEF3C7))
                    .border(1.dp, Color(0x66F59E0B), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(22.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tie Detected (${tiedLeaders.first().votes} votes each)",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFFCD34D) else Color(0xFF92400E)
                    )
                    Text(
                        text = tiedLeaders.joinToString(" vs ") { it.name },
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFD97706))
                        .clickable { confirmRunOff = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Run-Off",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // 3. CANDIDATES & LIVE VOTE DISTRIBUTION
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Candidates (${uiState.candidates.size})",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ink
            )

            OutlinedTextField(
                value = newCandName,
                onValueChange = { newCandName = it },
                label = { Text("Candidate Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = newCandManifesto,
                onValueChange = { newCandManifesto = it },
                label = { Text("Short Manifesto (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Button(
                onClick = {
                    onAddCandidate(newCandName, newCandManifesto)
                    if (newCandName.isNotBlank()) {
                        newCandName = ""
                        newCandManifesto = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Publish Candidate", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
            }

            if (uiState.candidates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No candidates published for Section ${uiState.profile.activeSection.ifBlank { "--" }} yet.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        color = mute
                    )
                }
            } else {
                val maxVoteDenom = uiState.totalVotes.coerceAtLeast(1)
                uiState.candidates.forEachIndexed { index, cand ->
                    val share = (cand.votes.toFloat() / maxVoteDenom.toFloat()).coerceIn(0f, 1f)
                    val animatedShare by animateFloatAsState(
                        targetValue = if (uiState.totalVotes == 0) 0f else share,
                        animationSpec = tween(420, easing = FastOutSlowInEasing),
                        label = "voteShare_${cand.id}"
                    )
                    val pctInt = if (uiState.totalVotes > 0) ((cand.votes * 100) / maxVoteDenom) else 0
                    val barColor = try {
                        Color(android.graphics.Color.parseColor(cand.colorHex))
                    } catch (_: Exception) {
                        Color(0xFF2563EB)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) Color(0xFF1A2438) else Color(0xFFF8FAFC))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(barColor.copy(alpha = 0.18f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = barColor
                                    )
                                }
                                Text(
                                    text = cand.name,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = "${cand.votes} votes ($pctInt%)",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = barColor
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(if (isDark) Color(0xFF0F172A) else Color(0xFFE2E8F0))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedShare)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(barColor)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(Color(0x1F10B981))
                                        .clickable { onPromoteWinnerToCr(cand) }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Crown CR",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF10B981)
                                        )
                                    }
                                }

                                if (BuildConfig.DEBUG) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(Color(0x1F3B82F6))
                                            .clickable { onDebugTestVote(cand) }
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "Debug +1",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF3B82F6)
                                        )
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .clickable { editingCandidate = cand },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = mute, modifier = Modifier.size(15.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .clickable { candidateToDelete = cand },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. OFFICIAL PDF REPORT & ELECTION RESET ACTIONS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Official Report & Round Controls",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ink
            )

            Button(
                onClick = onExportPdf,
                enabled = !uiState.isGeneratingPdf,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
            ) {
                if (uiState.isGeneratingPdf) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generating Official PDF...", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                } else {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export Official Election PDF", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { confirmRunOff = true },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Run-Off", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { confirmReset = true },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset All", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                }
            }
        }

        Spacer(modifier = Modifier.height(90.dp))
    }

    if (confirmEndVoting) {
        ConfirmElectionActionDialog(
            title = "End Live Voting Now?",
            body = "This immediately closes the voting gate for Section ${uiState.profile.activeSection} and publishes final results.",
            confirmLabel = "End Voting",
            isDanger = true,
            onDismiss = { confirmEndVoting = false },
            onConfirm = {
                confirmEndVoting = false
                onEndVotingNow()
            }
        )
    }

    if (confirmRunOff) {
        ConfirmElectionActionDialog(
            title = "Start Tie-Breaker Run-Off?",
            body = "All vote counts and voter receipts for Section ${uiState.profile.activeSection} will reset to 0 while keeping leading candidates for a fresh round.",
            confirmLabel = "Start Run-Off",
            isDanger = false,
            onDismiss = { confirmRunOff = false },
            onConfirm = {
                confirmRunOff = false
                onStartRunOff()
            }
        )
    }

    if (confirmReset) {
        ConfirmElectionActionDialog(
            title = "Reset Entire Election Portal?",
            body = "All candidates, votes, and voter records for Section ${uiState.profile.activeSection} will be permanently cleared.",
            confirmLabel = "Reset Portal",
            isDanger = true,
            onDismiss = { confirmReset = false },
            onConfirm = {
                confirmReset = false
                onResetElection()
            }
        )
    }

    candidateToDelete?.let { cand ->
        ConfirmElectionActionDialog(
            title = "Remove ${cand.name}?",
            body = "This candidate and their current vote count (${cand.votes}) will be removed from the ballot.",
            confirmLabel = "Remove",
            isDanger = true,
            onDismiss = { candidateToDelete = null },
            onConfirm = {
                candidateToDelete = null
                onDeleteCandidate(cand)
            }
        )
    }

    editingCandidate?.let { cand ->
        EditCandidateDialog(
            candidate = cand,
            onDismiss = { editingCandidate = null },
            onSave = { name, manifesto ->
                onUpdateCandidate(cand.id, name, manifesto)
                editingCandidate = null
            }
        )
    }
}

@Composable
private fun TimerChipButton(
    text: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = if (enabled) 0.18f else 0.08f))
            .let { if (enabled) it.clickable { onClick() } else it }
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = if (enabled) 1f else 0.45f)
        )
    }
}

@Composable
private fun ElectionMetricTile(
    label: String,
    value: String,
    accent: Color,
    cardBg: Color,
    border: Color,
    ink: Color,
    mute: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .border(1.dp, border, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = value,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ink
        )
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = mute
        )
    }
}

@Composable
private fun ConfirmElectionActionDialog(
    title: String,
    body: String,
    confirmLabel: String,
    isDanger: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title, fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold)
        },
        text = {
            Text(body, fontFamily = PlusJakartaSansFontFamily, fontSize = 13.5.sp)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDanger) Color(0xFFEF4444) else Color(0xFF2563EB)
                )
            ) {
                Text(confirmLabel, fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontFamily = PlusJakartaSansFontFamily)
            }
        }
    )
}

@Composable
private fun EditCandidateDialog(
    candidate: TeacherCandidateItem,
    onDismiss: () -> Unit,
    onSave: (name: String, manifesto: String) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var name by remember { mutableStateOf(candidate.name) }
    var manifesto by remember { mutableStateOf(candidate.manifesto) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = if (isDark) Color(0xFF111827) else Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Edit Candidate",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Candidate Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = manifesto,
                    onValueChange = { manifesto = it },
                    label = { Text("Manifesto") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(12.dp)) {
                        Text("Cancel", fontFamily = PlusJakartaSansFontFamily)
                    }
                    Button(
                        onClick = { onSave(name, manifesto) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Text("Save", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
