package com.example.ui.components.suite

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PriceWatchOrderEntity
import com.example.data.model.StudioDocumentEntity
import com.example.service.DocumentStudioEngine
import com.example.service.FreelanceCommerceEngine
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@Composable
fun CommercePriceWatchTab(
    items: List<PriceWatchOrderEntity>,
    onAddWatchOrder: (name: String, store: String, price: Double, targetPrice: Double, tracking: String, returnDays: Int) -> Unit,
    onDeleteItem: (PriceWatchOrderEntity) -> Unit
) {
    var itemName by remember { mutableStateOf("") }
    var storeName by remember { mutableStateOf("Amazon") }
    var priceText by remember { mutableStateOf("299") }
    var targetText by remember { mutableStateOf("250") }
    var trackingText by remember { mutableStateOf("") }
    var budgetCapText by remember { mutableStateOf("1000") }

    val cap = budgetCapText.toDoubleOrNull() ?: 1000.0
    val guardReport = remember(items, cap) {
        FreelanceCommerceEngine.evaluateCommerceGuard(items, cap)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "PRICE WATCH, ORDERS & WARRANTY GUARD",
            color = JarvisGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(JarvisCardBg)
                .border(1.dp, if (guardReport.isOverBudgetCap) JarvisCrimson else JarvisEmerald, RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "Tracked Spend: $${"%.0f".format(guardReport.totalTrackedSpend)} / Cap $${"%.0f".format(cap)}",
                color = if (guardReport.isOverBudgetCap) JarvisCrimson else JarvisEmerald,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Text(
                text = "Price Drop Hits: ${guardReport.priceDropHits.size} | Return Closing <=7d: ${guardReport.returningSoonItems.size}",
                color = JarvisTextSecondary,
                fontSize = 10.sp
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Product Name", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisGold, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
                modifier = Modifier.weight(1.4f).testTag("commerce_item_input")
            )
            OutlinedTextField(
                value = budgetCapText,
                onValueChange = { budgetCapText = it },
                label = { Text("Monthly Cap", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisGold, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                label = { Text("Store", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisGold, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text("Price", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisGold, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
                modifier = Modifier.weight(0.8f)
            )
            OutlinedTextField(
                value = targetText,
                onValueChange = { targetText = it },
                label = { Text("Target", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisGold, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
                modifier = Modifier.weight(0.8f)
            )
        }

        OutlinedTextField(
            value = trackingText,
            onValueChange = { trackingText = it },
            label = { Text("Tracking Number (Auto Carrier Detection)", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisGold, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("commerce_tracking_input")
        )

        Button(
            onClick = {
                onAddWatchOrder(
                    itemName,
                    storeName,
                    priceText.toDoubleOrNull() ?: 0.0,
                    targetText.toDoubleOrNull() ?: 0.0,
                    trackingText,
                    14
                )
                itemName = ""
                trackingText = ""
            },
            enabled = itemName.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = JarvisGold, contentColor = JarvisObsidian),
            modifier = Modifier.fillMaxWidth().testTag("commerce_add_button")
        ) {
            Text("TRACK PRODUCT & ORDER", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        items.forEach { item ->
            val priceHit = item.targetPrice > 0 && item.currentPrice <= item.targetPrice
            val retDays = FreelanceCommerceEngine.daysRemaining(item.returnDeadlineMillis)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, if (priceHit) JarvisEmerald else JarvisCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${item.itemName} (${item.storeName})", color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            text = "$${item.currentPrice} (Target $${item.targetPrice}) ${if (priceHit) "• PRICE DROP HIT!" else ""}",
                            color = if (priceHit) JarvisEmerald else JarvisTextSecondary,
                            fontSize = 10.sp
                        )
                        if (item.trackingNumber.isNotBlank()) {
                            Text("Carrier: ${item.detectedCarrier} • #${item.trackingNumber}", color = JarvisCyan, fontSize = 10.sp)
                        }
                        if (retDays >= 0) {
                            Text("Return window: ${retDays}d remaining", color = JarvisTextDim, fontSize = 10.sp)
                        }
                    }
                    IconButton(onClick = { onDeleteItem(item) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = JarvisCrimson, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentStudioTab(
    documents: List<StudioDocumentEntity>,
    isGenerating: Boolean,
    lastStatusMessage: String,
    onGeneratePdfDocument: (title: String, docType: String, brief: String, watermark: String) -> Unit,
    onShareDocumentPdf: (StudioDocumentEntity) -> Unit,
    onDeleteDocument: (StudioDocumentEntity) -> Unit
) {
    var title by remember { mutableStateOf("Q3 Architecture Brief") }
    var selectedType by remember { mutableStateOf("REPORT") }
    var brief by remember { mutableStateOf("") }
    var watermark by remember { mutableStateOf("CONFIDENTIAL") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "DOCUMENT STUDIO (NATIVE PDF & MARKDOWN)",
            color = JarvisPurple,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DocumentStudioEngine.DOCUMENT_TYPES.forEach { docType ->
                val active = selectedType == docType
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) JarvisPurple.copy(alpha = 0.25f) else JarvisCardBg)
                        .border(1.dp, if (active) JarvisPurple else JarvisCardBorder, RoundedCornerShape(8.dp))
                        .clickable { selectedType = docType }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("doc_type_${docType.lowercase()}")
                ) {
                    Text(docType, color = if (active) JarvisPurple else JarvisTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Document Title", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisPurple, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("doc_studio_title_input")
        )
        OutlinedTextField(
            value = brief,
            onValueChange = { brief = it },
            label = { Text("Content Brief / Notes / Bullet Points", fontSize = 11.sp) },
            maxLines = 3,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisPurple, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("doc_studio_brief_input")
        )
        OutlinedTextField(
            value = watermark,
            onValueChange = { watermark = it },
            label = { Text("Optional Watermark", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisPurple, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { onGeneratePdfDocument(title, selectedType, brief, watermark) },
            enabled = !isGenerating && title.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = JarvisPurple, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().testTag("doc_studio_generate_button")
        ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = "Build PDF", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isGenerating) "GENERATING PDF..." else "GENERATE PDF & MARKDOWN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        if (lastStatusMessage.isNotBlank()) {
            Text(lastStatusMessage, color = JarvisEmerald, fontSize = 11.sp)
        }

        documents.forEach { doc ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisDarkNavy)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Description, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("${doc.title} [${doc.docType}]", color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(doc.pdfFilePath.substringAfterLast("/"), color = JarvisTextDim, fontSize = 10.sp)
                        }
                    }
                    Row {
                        OutlinedButton(onClick = { onShareDocumentPdf(doc) }) {
                            Icon(Icons.Default.Share, contentDescription = "Share PDF", modifier = Modifier.size(14.dp), tint = JarvisCyan)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SHARE", fontSize = 10.sp, color = JarvisCyan)
                        }
                        IconButton(onClick = { onDeleteDocument(doc) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = JarvisCrimson, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
