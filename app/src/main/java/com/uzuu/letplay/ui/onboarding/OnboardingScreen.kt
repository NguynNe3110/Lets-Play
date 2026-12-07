package com.uzuu.letplay.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.uzuu.letplay.navigation.AppNavigator
import com.uzuu.letplay.navigation.AppRoute
import com.uzuu.letplay.resources.R
import com.uzuu.letplay.resources.theme.LetsPlayTheme
import com.uzuu.letplay.ui.base.BaseScreen
import com.uzuu.letplay.ui.base.asString
import com.uzuu.letplay.ui.components.KeoBrand
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun OnboardingRoute(navigator: AppNavigator, viewModel: OnboardingViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, owner, navigator) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiState.map { it.completed }.distinctUntilChanged().collect { completed ->
                if (completed) {
                    navigator.replace(AppRoute.AccountLogin)
                    viewModel.navigationHandled()
                }
            }
        }
    }
    BaseScreen(viewModel = viewModel, navigator = navigator) {
        OnboardingScreen(state, viewModel::complete)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(state: OnboardingUiState, onComplete: () -> Unit, modifier: Modifier = Modifier) {
    val pager = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    BackHandler(enabled = pager.currentPage > 0) {
        scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
    }
    Column(modifier.fillMaxSize().widthIn(max = 560.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, top = 12.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KeoBrand(Modifier.weight(1f))
            TextButton(onClick = onComplete, enabled = !state.busy) { Text(stringResource(R.string.onboarding_skip)) }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f), userScrollEnabled = !state.busy) { page ->
            OnboardingPage(page)
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 20.dp)) {
            val pageLabel = stringResource(R.string.onboarding_page_indicator, pager.currentPage + 1, pager.pageCount)
            Row(
                Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = pageLabel },
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(pager.pageCount) { index ->
                    Box(
                        Modifier.padding(horizontal = 4.dp)
                            .width(if (index == pager.currentPage) 24.dp else 7.dp).height(7.dp)
                            .background(
                                if (index == pager.currentPage) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                CircleShape
                            )
                    )
                }
            }
            state.error?.let {
                Text(
                    it.asString(),
                    Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(Modifier.height(24.dp))
            Button(
                enabled = !state.busy,
                onClick = {
                    if (pager.currentPage == pager.pageCount - 1) {
                        onComplete()
                    } else {
                        scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                if (state.busy) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        stringResource(
                            if (pager.currentPage ==
                                pager.pageCount - 1
                            ) {
                                R.string.onboarding_start
                            } else {
                                R.string.onboarding_next
                            }
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPage(index: Int) {
    val titles = listOf(R.string.onboarding_title_1, R.string.onboarding_title_2, R.string.onboarding_title_3)
    val bodies = listOf(R.string.onboarding_body_1, R.string.onboarding_body_2, R.string.onboarding_body_3)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val illustrationHeight = (maxHeight * 0.54f).coerceIn(180.dp, 300.dp)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 16.dp)) {
            Box(
                Modifier.fillMaxWidth().height(illustrationHeight).clearAndSetSemantics { },
                contentAlignment = Alignment.Center
            ) {
                OnboardingIllustration(index)
            }
            Spacer(Modifier.height(24.dp))
            Text(stringResource(titles[index]), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(bodies[index]),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 800, locale = "vi")
@Composable
fun OnboardingPreview() {
    LetsPlayTheme { OnboardingScreen(OnboardingUiState(), {}) }
}
