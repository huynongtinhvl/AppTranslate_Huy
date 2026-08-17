package com.example.translatorappproject.presentation.components.bottomsheet

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.HideSystemBarsInDialog
import com.example.translatorappproject.presentation.theme.AppTheme
import com.example.translatorappproject.presentation.theme.AppTypography
import com.example.translatorappproject.presentation.theme.backgroundLight
import com.example.translatorappproject.presentation.theme.onBackgroundLight
import com.example.translatorappproject.presentation.theme.onPrimaryContainerLight
import com.example.translatorappproject.presentation.theme.onSurfaceLight
import com.example.translatorappproject.presentation.theme.onSurfaceVariantLight
import com.example.translatorappproject.presentation.theme.primaryContainerLight
import com.example.translatorappproject.presentation.theme.primaryLight
import com.example.translatorappproject.presentation.theme.surfaceLight
import com.example.translatorappproject.presentation.theme.surfaceVariantLight

private val ReportSheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
private val ReportDragHandleColor = Color(0xFFD5D5D5)
private val ReportFieldBackground = onSurfaceVariantLight
private val ReportRadioUnselectedColor = Color(0xFFEFF0F3)
private val ReportBottomSheetBgColor = backgroundLight
private val ReportSendDisabledBgColor = surfaceVariantLight
private val ReportSendDisabledContentColor = onSurfaceVariantLight
private const val ReportMinDetailLength = 6
private const val ReportMaxDetailLength = 300

enum class ReportReason(@StringRes val labelResId: Int) {
    INACCURATE_RESULT(R.string.report_reason_inaccurate_result),
    WRONG_STYLE(R.string.report_reason_wrong_style),
    LOW_QUALITY(R.string.report_reason_low_quality),
    OFFENSIVE_CONTENT(R.string.report_reason_offensive_content),
    COPYRIGHT_ISSUE(R.string.report_reason_copyright_issue),
    OTHER(R.string.report_reason_other),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportContentBottomSheet(
    isVisible: Boolean,
    selectedReason: ReportReason?,
    otherDetails: String,
    modifier: Modifier = Modifier,
    maxDetailLength: Int = ReportMaxDetailLength,
    onReasonSelected: (ReportReason) -> Unit = {},
    onOtherDetailsChange: (String) -> Unit = {},
    onSendReportClick: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    if (!isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(selectedReason) {
        if (selectedReason == null) {
            onReasonSelected(ReportReason.entries.first())
        }
    }

    val isOtherSelected = selectedReason == ReportReason.OTHER
    val canSubmit = selectedReason != null &&
        (!isOtherSelected || otherDetails.trim().length >= ReportMinDetailLength)
    val sendButtonContainerColor = if (canSubmit)  primaryContainerLight else onSurfaceVariantLight
    val sendButtonContentColor = if (canSubmit) surfaceLight else onBackgroundLight

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = surfaceVariantLight,
        shape = ReportSheetShape,
        dragHandle = null,
        modifier = modifier
    ) {
        HideSystemBarsInDialog()

        val focusManager = LocalFocusManager.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 14.dp)
                    .size(width = 83.dp, height = 4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ReportDragHandleColor)
            )

            Text(
                text = stringResource(R.string.report_content_title),
                style = AppTypography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = onPrimaryContainerLight
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportReason.entries.forEach { reason ->
                    ReportReasonRow(
                        text = stringResource(reason.labelResId),
                        selected = selectedReason == reason,
                        onClick = { onReasonSelected(reason) }
                    )
                }
            }

            if (isOtherSelected) {
                ReportDetailsField(
                    value = otherDetails,
                    maxLength = maxDetailLength,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 16.dp, end = 16.dp),
                    onValueChange = onOtherDetailsChange
                )
            }

            Button(
                onClick = onSendReportClick,
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = sendButtonContainerColor,
                    contentColor = sendButtonContentColor,
                    disabledContainerColor = sendButtonContainerColor,
                    disabledContentColor = sendButtonContentColor
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                shape = RoundedCornerShape(15.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_report_2),
                    contentDescription = null,
                    tint = sendButtonContentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.send_report),
                    style = AppTypography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = sendButtonContentColor
                )
            }
        }
    }
}

@Composable
private fun ReportReasonRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(24.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ReportRadioButton(
            selected = selected,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = AppTypography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
            ),
            color = onSurfaceLight,
            modifier = Modifier.basicMarquee(Int.MAX_VALUE)
        )
    }
}

@Composable
private fun ReportRadioButton(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                if (selected) R.drawable.ic_report_selected
                else R.drawable.ic_report_unselected
            ),
            contentDescription = null,
            modifier = Modifier.matchParentSize()
        )
    }
}

@Composable
private fun ReportDetailsField(
    value: String,
    maxLength: Int,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ReportFieldBackground)
            .padding(12.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = { newValue ->
                if (newValue.length <= maxLength) {
                    onValueChange(newValue)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp),
            textStyle = AppTypography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
                color = primaryLight
            ),
            cursorBrush = SolidColor(primaryLight),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.report_content_placeholder),
                            style = AppTypography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium,
                                color = primaryLight,
                            )
                        )
                    }
                    innerTextField()
                }
            }
        )

        Text(
            text = "${value.length}/$maxLength",
            style = AppTypography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = onBackgroundLight,
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F1E, widthDp = 360, heightDp = 640)
@Composable
private fun ReportContentBottomSheetOtherPreview() {
    AppTheme {
        ReportContentBottomSheet(
            isVisible = true,
            selectedReason = ReportReason.OTHER,
            otherDetails = "Need a clearer result and better facial details.",
            onReasonSelected = {},
            onOtherDetailsChange = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F1E, widthDp = 360, heightDp = 640)
@Composable
private fun ReportContentBottomSheetReasonPreview() {
    AppTheme {
        ReportContentBottomSheet(
            isVisible = true,
            selectedReason = ReportReason.COPYRIGHT_ISSUE,
            otherDetails = "",
            onReasonSelected = {},
            onOtherDetailsChange = {}
        )
    }
}
