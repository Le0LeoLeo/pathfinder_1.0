package com.youthcareerguide.app.interview

import android.os.Bundle
import androidx.activity.compose.setContent
import com.youthcareerguide.app.BaseComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.InterviewAudio
import com.youthcareerguide.core.data.model.InterviewMessage
import com.youthcareerguide.core.data.model.InterviewSuggestion
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import com.youthcareerguide.app.interview.player.InterviewAudioPlayer
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InterviewDetailActivity : BaseComponentActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		val logId = intent.getStringExtra("log_id") ?: ""
		setContent {
			MaterialTheme {
				Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
					InterviewDetailScreen(logId = logId)
				}
			}
		}
	}
}

@Composable
private fun InterviewDetailScreen(logId: String) {
	val context = LocalContext.current
	val db = remember { AppDatabase.getDatabase(context) }
	val messagesFlow = remember { db.interviewMessageDao().getMessagesByLogIdFlow(logId) }
	val suggestionsFlow = remember { db.interviewSuggestionDao().getSuggestionsByLogIdFlow(logId) }
	val audioFlow = remember { db.interviewAudioDao().getAudioByLogIdFlow(logId) }
	val combined by remember {
		combine(messagesFlow, suggestionsFlow, audioFlow) { m, s, a ->
			Triple(m, s, a)
		}
	}.collectAsState(initial = Triple(emptyList(), emptyList(), emptyList()))

	val (messages, suggestions, audioList) = combined
	val audioPlayer = remember { InterviewAudioPlayer(context) }
	val playbackState by audioPlayer.state.collectAsState()
	val snackbarHostState = remember { SnackbarHostState() }

	DisposableEffect(Unit) {
		onDispose {
			audioPlayer.release()
		}
	}

	LaunchedEffect(audioPlayer) {
		audioPlayer.events.collectLatest { event ->
			when (event) {
				is InterviewAudioPlayer.PlayerEvent.Error -> {
					audioPlayer.clearError()
					snackbarHostState.showSnackbar(
						message = event.message,
						duration = SnackbarDuration.Short
					)
				}
				InterviewAudioPlayer.PlayerEvent.Completed -> {
					snackbarHostState.showSnackbar(
						message = "播放完成",
						duration = SnackbarDuration.Short
					)
				}
			}
		}
	}

	Scaffold(
		snackbarHost = { SnackbarHost(snackbarHostState) }
	) { padding ->
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(padding)
				.padding(horizontal = 16.dp, vertical = 16.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp)
		) {
			Text(
				text = "面試詳情",
				style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
			)
			Text(
				text = "對話內容",
				style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
			)
			MessagesList(
				messages = messages,
				audioList = audioList,
				currentPath = playbackState.currentSourcePath,
				modifier = Modifier.fillMaxHeight(0.4f),
				onPlay = { audio ->
					if (audio.filePath.isNotEmpty()) {
						audioPlayer.play(audio.filePath)
					}
				}
			)
			if (playbackState.currentSourcePath != null) {
				PlaybackControlBar(
					state = playbackState,
					onPlayPause = { audioPlayer.togglePlayPause() },
					onSeekTo = { audioPlayer.seekTo(it) },
					onSeekBack = { audioPlayer.seekBy(-15_000) },
					onSeekForward = { audioPlayer.seekBy(15_000) },
					onSpeedSelected = { audioPlayer.setSpeed(it) }
				)
			}
			Spacer(modifier = Modifier.height(8.dp))
			Text(
				text = "建議",
				style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
			)
			SuggestionsList(
				suggestions = suggestions,
				modifier = Modifier.fillMaxHeight(0.4f)
			)
		}
	}
}

@Composable
private fun MessagesList(
	messages: List<InterviewMessage>,
	audioList: List<InterviewAudio>,
	modifier: Modifier = Modifier,
	currentPath: String?,
	onPlay: (InterviewAudio) -> Unit
) {
	val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
	LazyColumn(
		modifier = modifier
			.fillMaxWidth()
			.fillMaxHeight(),
		contentPadding = PaddingValues(bottom = 8.dp),
		verticalArrangement = Arrangement.spacedBy(8.dp)
	) {
		items(messages) { msg ->
			val time = timeFormat.format(Date(msg.timestamp))
			val isUser = msg.role == "user"
			// 優先使用 messageId 精準對齊；若無則時間就近匹配（僅對 user/ai 類型）
			val exact = audioList.firstOrNull { it.messageId == msg.id }
			val candidate = exact ?: if (isUser || msg.role == "ai") {
				audioList.minByOrNull { kotlin.math.abs(it.startedAt - msg.timestamp) }
			} else null

			Card(
				modifier = Modifier.fillMaxWidth(),
				colors = CardDefaults.cardColors(
					containerColor = when (msg.role) {
						"system" -> MaterialTheme.colorScheme.surfaceVariant
						"interviewer" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
						"user" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)
						"ai" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f)
						"advice" -> MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
						else -> MaterialTheme.colorScheme.surfaceVariant
					}
				),
				elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
			) {
				Column(
					modifier = Modifier.padding(12.dp),
					verticalArrangement = Arrangement.spacedBy(6.dp)
				) {
					Row(
						modifier = Modifier.fillMaxWidth(),
						horizontalArrangement = Arrangement.SpaceBetween,
						verticalAlignment = Alignment.CenterVertically
					) {
						Text(
							text = roleLabel(msg.role),
							style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium)
						)
						Text(
							text = time,
							style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
						)
					}
					Text(
						text = msg.content,
						style = MaterialTheme.typography.bodyMedium
					)
					if (candidate != null && candidate.filePath.isNotEmpty()) {
						Divider(modifier = Modifier.padding(top = 6.dp, bottom = 2.dp))
						Row(
							modifier = Modifier
								.fillMaxWidth()
								.clickable { onPlay(candidate) },
							horizontalArrangement = Arrangement.SpaceBetween,
							verticalAlignment = Alignment.CenterVertically
						) {
							Text(
								text = "▶ 播放語音（${formatDuration(candidate.durationMs)}）",
								style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary),
								maxLines = 1,
								overflow = TextOverflow.Ellipsis
							)
							if (candidate.filePath == currentPath) {
								Text(
									text = "播放中",
									style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.secondary),
								)
							}
						}
					}
				}
			}
		}
	}
}

@Composable
private fun SuggestionsList(
	suggestions: List<InterviewSuggestion>,
	modifier: Modifier = Modifier
) {
	LazyColumn(
		modifier = modifier
			.fillMaxWidth()
			.fillMaxHeight(),
		contentPadding = PaddingValues(bottom = 8.dp),
		verticalArrangement = Arrangement.spacedBy(8.dp)
	) {
		items(suggestions) { s ->
			Card(
				modifier = Modifier.fillMaxWidth(),
				colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
				elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
			) {
				Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
					Text(
						text = when (s.type) {
							"REALTIME" -> "即時建議"
							"FINAL" -> "最終建議"
							else -> s.type
						},
						style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium)
					)
					Text(text = s.content, style = MaterialTheme.typography.bodyMedium)
					Text(
						text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(s.createdAt)),
						style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
					)
				}
			}
		}
	}
}

private fun roleLabel(role: String): String {
	return when (role) {
		"system" -> "系統"
		"interviewer" -> "面試官"
		"user" -> "你"
		"ai" -> "AI"
		"advice" -> "AI反饋"
		else -> role
	}
}

private fun formatDuration(ms: Long): String {
	if (ms <= 0) return "0:00"
	val totalSec = ms / 1000
	val m = totalSec / 60
	val s = totalSec % 60
	return "%d:%02d".format(m, s)
}

@Composable
private fun PlaybackControlBar(
	state: InterviewAudioPlayer.PlaybackState,
	onPlayPause: () -> Unit,
	onSeekTo: (Long) -> Unit,
	onSeekBack: () -> Unit,
	onSeekForward: () -> Unit,
	onSpeedSelected: (Float) -> Unit
) {
	val duration = state.durationMs.takeIf { it > 0 } ?: 0L
	var sliderValue by remember { mutableStateOf(0f) }
	var isSeeking by remember { mutableStateOf(false) }

	val playingProgress = if (duration > 0) state.positionMs.coerceAtLeast(0) / duration.toFloat() else 0f
	LaunchedEffect(playingProgress, duration) {
		if (!isSeeking) {
			sliderValue = playingProgress.coerceIn(0f, 1f)
		}
	}

	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(vertical = 4.dp),
		verticalArrangement = Arrangement.spacedBy(12.dp)
	) {
		if (duration > 0) {
			Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
				Slider(
					value = sliderValue,
					onValueChange = { value ->
						isSeeking = true
						sliderValue = value
					},
					onValueChangeFinished = {
						val target = (sliderValue * duration).toLong()
						onSeekTo(target)
						isSeeking = false
					},
					colors = SliderDefaults.colors(
						activeTrackColor = MaterialTheme.colorScheme.primary,
						inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
					)
				)
				Row(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.SpaceBetween
				) {
					Text(
						text = formatDuration(state.positionMs),
						style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
					)
					Text(
						text = formatDuration(duration),
						style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
					)
				}
			}
		}
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.SpaceEvenly,
			verticalAlignment = Alignment.CenterVertically
		) {
			Column(horizontalAlignment = Alignment.CenterHorizontally) {
				IconButton(onClick = onSeekBack) {
					Icon(
						imageVector = Icons.Filled.FastRewind,
						contentDescription = "倒退15秒"
					)
				}
				Text(
					text = "倒退15秒",
					style = MaterialTheme.typography.labelSmall
				)
			}
			Column(horizontalAlignment = Alignment.CenterHorizontally) {
				IconButton(onClick = onPlayPause) {
					if (state.isPlaying) {
						Icon(imageVector = Icons.Filled.Pause, contentDescription = "暫停")
					} else {
						Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = "播放")
					}
				}
				Text(
					text = if (state.isPlaying) "暫停" else "播放",
					style = MaterialTheme.typography.labelSmall
				)
			}
			Column(horizontalAlignment = Alignment.CenterHorizontally) {
				IconButton(onClick = onSeekForward) {
					Icon(
						imageVector = Icons.Filled.FastForward,
						contentDescription = "快進15秒"
					)
				}
				Text(
					text = "快進15秒",
					style = MaterialTheme.typography.labelSmall
				)
			}
		}
		if (state.isBuffering) {
			Text(
				text = "緩衝中...",
				style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.tertiary),
				modifier = Modifier.align(Alignment.CenterHorizontally)
			)
		}
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(8.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			Text(
				text = "倍速",
				style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium)
			)
			InterviewAudioPlayer.AVAILABLE_SPEEDS.forEach { speed ->
				val selected = kotlin.math.abs(speed - state.playbackSpeed) < 0.01f
				FilterChip(
					selected = selected,
					onClick = { onSpeedSelected(speed) },
					label = { Text("${speed}x") }
				)
			}
		}
	}
}


