package com.example.ui.components.suite

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MeetingSessionEntity
import com.example.data.model.VideoSummaryEntity
import com.example.service.MeetingAnalysisResult
import com.example.service.MeetingMediaCopilotEngine
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@Composable
fun MeetingCopilotTab(
    activeAnalysis: MeetingAnalysisResult?,
    savedSessions: List<MeetingSessionEntity>,
    onAnalyzeTranscript: (title: String, transcript: String, saveToDb: Boolean) -> Unit,
    onOffTheRecordWipe: () -> Unit,
    onSpeakRecap: (String) -> Unit
) {
    var meetingTitle by remember { mutableStateOf("Sprint Sync") }
    var transcriptBuffer by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "REAL-TIME MEETING COPILOT",
            color = JarvisCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        OutlinedTextField(
            value = meetingTitle,
            onValueChange = { meetingTitle = it },
            label = { Text("Meeting Title", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("meeting_title_input")
        )
        OutlinedTextField(
            value = transcriptBuffer,
            onValueChange = { transcriptBuffer = it },
            label = { Text("Live Notes / Spoken Transcript Lines", fontSize = 11.sp) },
            maxLines = 4,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("meeting_transcript_input")
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onAnalyzeTranscript(meetingTitle, transcriptBuffer, true) },
                enabled = transcriptBuffer.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisObsidian),
                modifier = Modifier.weight(1f).testTag("meeting_extract_button")
            ) {
                Text("EXTRACT & SAVE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    transcriptBuffer = ""
                    onOffTheRecordWipe()
                },
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCrimson.copy(alpha = 0.25f), contentColor = JarvisCrimson),
                modifier = Modifier.testTag("meeting_off_the_record_wipe_button")
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = "Off-the-Record Wipe", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("WIPE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (activeAnalysis != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, JarvisCyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text("WHAT DID THEY JUST SAY?", color = JarvisCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Text(activeAnalysis.catchUpThreeSentences, color = JarvisTextPrimary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("DECISIONS & ACTIONS", color = JarvisEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Text("${activeAnalysis.decisions}\n${activeAnalysis.actionItems}", color = JarvisTextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { onSpeakRecap(activeAnalysis.catchUpThreeSentences) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.RecordVoiceOver, contentDescription = "Speak Recap", modifier = Modifier.size(15.dp), tint = JarvisCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("30-SEC SPOKEN RECAP", fontSize = 11.sp, color = JarvisCyan)
                }
            }
        }

        if (savedSessions.isNotEmpty()) {
            Text("ARCHIVED MEETINGS (${savedSessions.size})", color = JarvisTextDim, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            savedSessions.take(4).forEach { s ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(JarvisDarkNavy)
                        .border(1.dp, JarvisCardBorder, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text(s.title, color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(s.actionItems, color = JarvisTextSecondary, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun VideoPodcastDeepDiveTab(
    summaries: List<VideoSummaryEntity>,
    isSummarizing: Boolean,
    onSummarizeUrl: (url: String, focusNotes: String, watchLater: Boolean) -> Unit
) {
    val context = LocalContext.current
    var videoUrl by remember { mutableStateOf("") }
    var focusNotes by remember { mutableStateOf("") }
    var quoteSearch by remember { mutableStateOf("") }
    val watchLaterQueue = remember(summaries, focusNotes) {
        MeetingMediaCopilotEngine.rankWatchLaterQueue(summaries, focusNotes)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "YOUTUBE, VIDEO & PODCAST DEEP-DIVE",
            color = JarvisPurple,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        OutlinedTextField(
            value = videoUrl,
            onValueChange = { videoUrl = it },
            label = { Text("YouTube / Podcast / Video URL", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisPurple, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("media_url_input")
        )
        OutlinedTextField(
            value = focusNotes,
            onValueChange = { focusNotes = it },
            label = { Text("Focus Angle or Transcript Snippet (Optional)", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisPurple, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onSummarizeUrl(videoUrl, focusNotes, false) },
                enabled = !isSummarizing && videoUrl.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = JarvisPurple, contentColor = Color.White),
                modifier = Modifier.weight(1f).testTag("media_summarize_button")
            ) {
                Icon(Icons.Default.PlayCircle, contentDescription = "Deep Dive", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isSummarizing) "ANALYZING..." else "SUMMARIZE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { onSummarizeUrl(videoUrl, focusNotes, true) },
                enabled = videoUrl.isNotBlank(),
                modifier = Modifier.testTag("media_watch_later_button")
            ) {
                Text("WATCH LATER", fontSize = 10.sp, color = JarvisCyan)
            }
        }

        if (watchLaterQueue.isNotEmpty()) {
            Text("WATCH-LATER PRIORITY QUEUE (${watchLaterQueue.size})", color = JarvisCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            watchLaterQueue.take(3).forEach { qItem ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(JarvisDarkNavy)
                        .border(1.dp, JarvisCyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(qItem.videoUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(qItem.title, color = JarvisTextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("${qItem.priorityLabel} (${qItem.score})", color = JarvisEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (summaries.isNotEmpty()) {
            OutlinedTextField(
                value = quoteSearch,
                onValueChange = { quoteSearch = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(16.dp)) },
                label = { Text("Search Timestamp Quotes in Saved Summaries", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
                modifier = Modifier.fillMaxWidth()
            )

            summaries.take(5).forEach { item ->
                val jumpHits = remember(item.videoUrl, item.obsidianExportMarkdown, quoteSearch) {
                    MeetingMediaCopilotEngine.searchQuotesWithJumpLinks(item.videoUrl, item.obsidianExportMarkdown, quoteSearch)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(JarvisCardBg)
                        .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text("${item.title}${if (item.isWatchLater) " [WATCH LATER]" else ""}", color = JarvisCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(item.chaptersMarkdown, color = JarvisTextPrimary, fontSize = 10.5.sp)
                    if (jumpHits.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        jumpHits.take(3).forEach { hit ->
                            Text(
                                text = "▶ [${hit.timestampLabel}] ${hit.line}",
                                color = JarvisEmerald,
                                fontSize = 10.sp,
                                modifier = Modifier.clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(hit.jumpUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Obsidian Export Ready (${item.obsidianExportMarkdown.length} chars)", color = JarvisTextDim, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
