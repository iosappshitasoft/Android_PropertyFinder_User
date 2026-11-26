package com.app.propertyfinder.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.app.propertyfinder.R
import com.app.propertyfinder.api.dto.response.AgencyPropertyItem
import com.app.propertyfinder.api.dto.response.PropertyListItem
import com.app.propertyfinder.screen.company.PROPERTY_IMAGE_BASE_URL
import com.app.propertyfinder.screen.company.buildImageUrl
import com.app.propertyfinder.ui.theme.PrimaryColor
import com.app.propertyfinder.ui.theme.TextPrimary
import com.app.propertyfinder.ui.theme.MolumulkBorderDivider
import com.app.propertyfinder.ui.theme.MolumulkCharcoal
import com.app.propertyfinder.ui.theme.MolumulkDimens
import com.app.propertyfinder.ui.theme.MolumulkLightCoralTint
import com.app.propertyfinder.ui.theme.MolumulkMutedSlate
import com.app.propertyfinder.ui.theme.MolumulkOffWhite
import com.app.propertyfinder.ui.theme.MolumulkPrimaryCoralRed
import com.app.propertyfinder.ui.theme.MolumulkSuccessGreen
import com.app.propertyfinder.ui.theme.MolumulkWhatsAppGreen
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Shadow
import com.app.propertyfinder.ui.theme.AppFontFamily
import com.app.propertyfinder.utils.Constants
import com.app.propertyfinder.utils.PrefUtils
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.Locale.getDefault

import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.app.propertyfinder.api.dto.response.PropertyType

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomePropertyItem(
    propertyModel: PropertyListItem,
    from: String,
    onClick: (String) -> Unit,
    onSaveClick: (String) -> Unit = {},
    isSaved: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable {
                propertyModel.id?.let { clickedId ->
                    onClick(clickedId)
                }
            },
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, MolumulkBorderDivider),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val propertyImageBaseUrl = PrefUtils.getString(
                Constants.TAG_URL_PROPERTY_IMG,
                "https://8cddae93-7736-4327-888f-ccf1657ac623.selstorage.ru/img/property/"
            ).orEmpty().ifBlank { "https://8cddae93-7736-4327-888f-ccf1657ac623.selstorage.ru/img/property/" }
            val projectImageBaseUrl = PrefUtils.getString(
                Constants.TAG_URL_PROJECT_IMG,
                "https://8cddae93-7736-4327-888f-ccf1657ac623.selstorage.ru/img/project/"
            ).orEmpty().ifBlank { "https://8cddae93-7736-4327-888f-ccf1657ac623.selstorage.ru/img/project/" }
            val developerImageBaseUrl = PrefUtils.getString(
                Constants.TAG_URL_DEVELOPER_IMG,
                "https://8cddae93-7736-4327-888f-ccf1657ac623.selstorage.ru/img/developer/"
            ).orEmpty().ifBlank { "https://8cddae93-7736-4327-888f-ccf1657ac623.selstorage.ru/img/developer/" }
            val primaryOrFirstImage = propertyModel.images
                .firstOrNull { it.isPrimary == true }
                ?.url
                ?: propertyModel.images.firstOrNull()?.url

            val imageUrl = if (from == "home") {
                primaryOrFirstImage?.let { propertyImageBaseUrl + it }.orEmpty()
            } else {
                primaryOrFirstImage?.let { projectImageBaseUrl + it }.orEmpty()
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_placeholder),
                                contentDescription = null,
                                modifier = Modifier.size(136.dp)
                            )
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Gray),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_placeholder),
                                contentDescription = null,
                                modifier = Modifier.size(136.dp)
                            )
                        }
                    }
                )

                // Same order as iOS: project, then rent, otherwise Featured.
                val isProject = from == "new_project"
                val isRentProperty = propertyModel.rentPricing != null ||
                    propertyModel.listingType?.transaction.orEmpty().contains("rent", ignoreCase = true) ||
                    propertyModel.listingType?.slug.orEmpty().contains("rent", ignoreCase = true) ||
                    propertyModel.listingType?.name.orEmpty().contains("rent", ignoreCase = true)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 12.dp, start = 12.dp)
                ) {
                    when {
                        isProject -> ListingCornerBadge(
                            label = "New Project",
                            background = Color.White,
                            contentColor = Color(0xFF1B0078),
                            icon = Icons.Filled.Star
                        )
                        isRentProperty -> ListingCornerBadge(
                            label = "For Rent",
                            background = Color(0xFFEA3934),
                            contentColor = Color.White,
                            icon = Icons.Filled.Home,
                            listingTagSpec = true
                        )
                        else -> ListingCornerBadge(
                            label = "Featured",
                            background = Color(0xFF1B0078),
                            contentColor = Color.White,
                            icon = Icons.Filled.Star,
                            listingTagSpec = true
                        )
                    }
                }

                // Top-Right: Favorite icon circle button (Figma style)
                if (from == "home" || from == "new_project") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 12.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                color = if (isSaved) Color(0xFFFFEAEA) else Color.White.copy(alpha = 0.85f)
                            )
                            .clickable {
                                propertyModel.id?.let { onSaveClick(it) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AppImage(
                            resId = if (isSaved) R.drawable.heart_filled else R.drawable.heart,
                            contentDescription = null,
                            tint = if (isSaved) MolumulkPrimaryCoralRed else Color(0xFF222222),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Bottom-Left: Time info (e.g. "Listed 276 days ago" / "10 mins ago")
                if (from == "home") {
                    val rawTimeAgo = getTimeAgo(propertyModel.publishedAt)
                    if (rawTimeAgo.isNotBlank()) {
                        val displayTime = if (rawTimeAgo.startsWith("Listed", ignoreCase = true)) {
                            rawTimeAgo
                        } else {
                            "Listed $rawTimeAgo"
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 12.dp, bottom = 12.dp)
                        ) {
                            Text(
                                text = displayTime,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        blurRadius = 4f
                                    )
                                )
                            )
                        }
                    }
                }

                // Bottom-Right: Status badges (Verified / Super Agent / New Project status)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.End
                ) {
/*
                    if (from == "home") {
                        val agentType = propertyModel.agent?.agentType.orEmpty()
                        if (agentType.isNotBlank() && agentType.equals("superagent", ignoreCase = true)) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MolumulkPrimaryCoralRed)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppImage(
                                    resId = R.drawable.ic_super_agent,
                                    contentDescription = null,
                                    modifier = Modifier.size(10.dp)
                                )
                                AppSpacerH(4)
                                AppTextBold(
                                    text = "SUPERAGENT",
                                    color = Color.White,
                                    fontSize = 10.sp
                                )
                            }
                            AppSpacerV(4)
                        }

                        if (propertyModel.isVerified == true) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MolumulkSuccessGreen)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppImage(
                                    resId = R.drawable.verified_user,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                                AppSpacerH(4)
                                AppTextBold(
                                    text = "VERIFIED",
                                    color = Color.White,
                                    fontSize = 10.sp
                                )
                            }
                        } else if (propertyModel.propertyType?.name?.isNotEmpty() == true) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White.copy(alpha = 0.9f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                AppTextBold(
                                    text = propertyModel.propertyType.name,
                                    fontSize = 10.sp,
                                    color = MolumulkCharcoal
                                )
                            }
                        }
                    }
*/
                    if (from == "home") {
                        val agentType = propertyModel.agent?.agentType.orEmpty()

                        if (agentType.equals("superagent", ignoreCase = true)) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MolumulkPrimaryCoralRed)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppImage(
                                    resId = R.drawable.ic_super_agent,
                                    contentDescription = null,
                                    modifier = Modifier.size(10.dp)
                                )
                                AppSpacerH(4)
                                AppTextBold(
                                    text = "SUPERAGENT",
                                    color = Color.White,
                                    fontSize = 10.sp
                                )
                            }
                            AppSpacerV(4)
                        }

                        if (propertyModel.isVerified == true) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MolumulkSuccessGreen)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppImage(
                                    resId = R.drawable.verified_user,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                                AppSpacerH(4)
                                AppTextBold(
                                    text = "VERIFIED",
                                    color = Color.White,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                    else {
                        val completionStatus = propertyModel.completionStatus.orEmpty()
                        val deliveryQuarter = propertyModel.deliveryQuarter.orEmpty()
                        val saleStarted = propertyModel.saleStarted.orEmpty()
                        val paymentPlansCount = propertyModel.paymentPlansCount ?: 0

                        if (completionStatus.isNotEmpty()){
                            ColorTagBox(text = completionStatus, Color.White, MolumulkCharcoal)
                            AppSpacerV(5)
                        }
                        if (deliveryQuarter.isNotEmpty()){
                            ColorTagBox(text = "DELIVERY DATE : $deliveryQuarter", Color.White, MolumulkCharcoal)
                            AppSpacerV(5)
                        }
                        if (saleStarted.isNotEmpty()){
                            val sale = "SALE STARTED : ${formatIsoDate(saleStarted)}"
                            ColorTagBox(text = sale, MolumulkPrimaryCoralRed, Color.White)
                            AppSpacerV(5)
                        }
                        if (paymentPlansCount > 0){
                            ColorTagBox(text = "$paymentPlansCount PAYMENT PLAN AVAILABLE",
                                MolumulkWhatsAppGreen, Color.White)
                        }
                    }
                }
            }

            // Card Body (Figma Layout)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // 1. Price (Top of card content in deep purple/indigo)
                val currency = propertyModel.currency?.ifBlank { "AED" } ?: "AED"
                val yearlyRent = propertyModel.rentPricing?.yearly
                val priceText = if (from == "home") {
                    if (yearlyRent != null && yearlyRent > 0) {
                        val formatted = try {
                            java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(yearlyRent)
                        } catch (e: Exception) {
                            yearlyRent.toString()
                        }
                        "$currency $formatted / ${stringResource(R.string.yearly)}"
                    } else if (propertyModel.price != null && propertyModel.price > 0) {
                        val formatted = try {
                            java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(propertyModel.price)
                        } catch (e: Exception) {
                            propertyModel.price.toString()
                        }
                        "$currency $formatted"
                    } else {
                        ""
                    }
                } else {
                    val launchPrice = propertyModel.price
                    if (launchPrice != null && launchPrice > 0) {
                        val formatted = try {
                            java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(launchPrice)
                        } catch (e: Exception) {
                            launchPrice.toString()
                        }
                        "$currency $formatted"
                    } else {
                        "Coming soon"
                    }
                }

                if (priceText.isNotBlank()) {
                    val slashIndex = priceText.indexOf(" /")
                    if (slashIndex != -1) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            PropertyPriceText(text = priceText.substring(0, slashIndex).trim())
                            AppTextRegular(
                                text = priceText.substring(slashIndex),
                                fontSize = 13.sp,
                                color = Color(0xFF1B0078),
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                        }
                    } else {
                        PropertyPriceText(text = priceText.trim())
                    }
                    AppSpacerV(3)
                }

                // 2. Title
                Text(
                    text = propertyModel.title.orEmpty(),
                    color = MolumulkCharcoal,
                    fontSize = 13.sp,
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.sp,
                    lineHeight = 19.5.sp,
                    style = TextStyle(
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.None
                        )
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                AppSpacerV(4)

                // 3. Location (Sharjah / City, Zone)
                val locationText = listOfNotNull(
                    propertyModel.location?.zone?.takeIf { it.isNotBlank() },
                    propertyModel.location?.city?.takeIf { it.isNotBlank() }
                ).distinct().joinToString(", ").ifEmpty {
                    propertyModel.location?.city.orEmpty()
                }

                if (locationText.isNotBlank()) {
                    // Pin artwork has ~32% transparent inset, so pull the row
                    // left until the visible pin shares the price/title start edge.
                    Row(
                        modifier = Modifier.offset(x = (-8).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(
                            resId = R.drawable.new_location,
                            tint = MolumulkMutedSlate,
                            modifier = Modifier.size(25.dp)
                        )
                        Text(
                            text = locationText,
                            modifier = Modifier.offset(x = (-5).dp),
                            color = MolumulkMutedSlate,
                            fontSize = 11.sp,
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 0.sp,
                            lineHeight = 16.5.sp,
                            style = TextStyle(
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.None
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (from == "new_project") {
                    AppSpacerV(8)
                    val context = LocalContext.current
                    Button(
                        onClick = {
                            val rawPhone = propertyModel.developer?.phoneNumber.orEmpty().trim()
                            when {
                                rawPhone.isEmpty() -> {
                                    android.widget.Toast.makeText(
                                        context,
                                        "Developer phone number is not available",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                }
                                else -> {
                                    val normalizedPhone = rawPhone.removePrefix("+")
                                    val waUri = Uri.parse("https://wa.me/$normalizedPhone")
                                    val waIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
                                        setPackage("com.whatsapp")
                                    }
                                    val waBusinessIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
                                        setPackage("com.whatsapp.w4b")
                                    }
                                    try {
                                        context.startActivity(waIntent)
                                    } catch (e1: Exception) {
                                        try {
                                            context.startActivity(waBusinessIntent)
                                        } catch (e2: Exception) {
                                            android.widget.Toast.makeText(
                                                context,
                                                "WhatsApp is not installed on this device",
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(MolumulkDimens.PrimaryCtaRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MolumulkWhatsAppGreen
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(resId = R.drawable.whatapp, modifier = Modifier.size(19.dp))
                            AppSpacerH(5)
                            AppTextSemiBold(fontSize = 12.sp, text = "Whatsapp", color = Color.White)
                        }
                    }
                }

                // 4. Hairline Divider — Figma uses a lighter line than the card border
                AppDivider(
                    modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
                    thickness = 0.8.dp,
                    color = Color(0xFFF0F2F5)
                )

                // 5. Amenities Row (Bed, Bath, Sqft/Area, Property Type)
                val amenityColor = Color(0xFF1B0078)
                val propertyColor = Color(0XFF384452)
                val bedCount = propertyModel.bedrooms ?: 0
                val bedText = if (bedCount == 0) "Studio" else if (bedCount == 1) "1 Bed" else "$bedCount Beds"
                val bathCount = propertyModel.bathrooms ?: 0
                val bathText = if (bathCount == 1) "1 Bath" else "$bathCount Baths"
                val areaText = when {
                    propertyModel.area?.sqm != null && propertyModel.area.sqm > 0 -> "${propertyModel.area.sqm} m²"
                    propertyModel.area?.sqft != null && propertyModel.area.sqft > 0 -> "${propertyModel.area.sqft} sqft"
                    else -> ""
                }
                val typeText = propertyModel.propertyType?.name?.ifBlank { "Apartment" } ?: "Apartment"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    // Bed
                    Row(modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(resId = R.drawable.beds_new, tint = propertyColor, modifier = Modifier.size(18.dp))
                        AppSpacerH(2)
                        AppTextSemiBold(fontSize = 10.sp, text = bedText, color = propertyColor)
                    }

                    // Bath
                    Row(modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(resId = R.drawable.figmabath, tint = propertyColor, modifier = Modifier.size(18.dp))
                        AppSpacerH(2)
                        AppTextSemiBold(fontSize = 10.sp, text = bathText, color = propertyColor)
                    }

                    // Sqft / Area (m² or sqft)
                    if (areaText.isNotBlank()) {
                        Row(modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(resId = R.drawable.figmasquare, tint = propertyColor, modifier = Modifier.size(18.dp))
                            AppSpacerH(2)
                            AppTextSemiBold(fontSize = 10.sp, text = areaText, color = propertyColor)
                        }
                    }

                    // Property type (Apartment, etc.)
                    Row(
                        modifier = Modifier.weight(1.4f),
                        verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(resId = R.drawable.figmaapartment_new, tint = propertyColor, modifier = Modifier.size(18.dp))
                        AppSpacerH(2)
                        AppTextSemiBold(fontSize = 10.sp, text = typeText, color = propertyColor)
                    }

                }
            }
        }
    }
}

@Composable
private fun PropertyPriceText(text: String) {
    Text(
        text = text,
        color = Color(0xFF1B0078),
        fontSize = 16.sp,
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 24.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun ListingCornerBadge(
    label: String,
    background: Color,
    contentColor: Color,
    icon: ImageVector,
    listingTagSpec: Boolean = false
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .then(
                if (listingTagSpec) Modifier.width(76.dp).height(23.dp)
                else Modifier.height(25.dp)
            )
            .shadow(
                elevation = 2.dp,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.12f),
                spotColor = Color.Black.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(background)
            .padding(horizontal = if (listingTagSpec) 6.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            if (listingTagSpec) 3.dp else 4.dp,
            Alignment.CenterHorizontally
        )
    ) {
        AppImage(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(if (listingTagSpec) 10.dp else 11.dp)
        )
        if (listingTagSpec) {
            Text(
                text = label,
                color = contentColor,
                fontSize = 10.sp,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.sp,
                lineHeight = 15.sp,
                maxLines = 1
            )
        } else {
            AppTextBold(
                text = label,
                color = contentColor,
                fontSize = 11.sp,
                lineHeight = 11.sp
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CompanyPropertyItem(
    property: AgencyPropertyItem,
    onClick: () -> Unit,
    onSaveClick: (String) -> Unit = {},
    isSaved: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 320.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        )
    ) {
        Column(modifier = Modifier) {
            val primaryImagePath = property.images.firstOrNull { it.isPrimary == true }?.url
                ?: property.images.firstOrNull()?.url
            val imageUrl = buildImageUrl(PROPERTY_IMAGE_BASE_URL, primaryImagePath)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 3.dp, start = 3.dp, top = 3.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(topEnd = 10.dp, topStart = 10.dp))
            ) {
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_placeholder),
                                contentDescription = null,
                                modifier = Modifier.size(150.dp)
                            )
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Gray),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_placeholder),
                                contentDescription = null,
                                modifier = Modifier.size(150.dp)
                            )
                        }
                    }
                )
                AppImage(
                    resId = R.drawable.damac_tag,
                    contentDescription = null,
                    modifier = Modifier.padding(top = 3.dp, start = 3.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .align(alignment = Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            color = if (isSaved) MolumulkPrimaryCoralRed else Color.Black.copy(
                                alpha = 0.5f
                            )
                        )
                        .clickable {
                            property.id?.let { onSaveClick(it) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AppImage(
                        resId = if (isSaved) R.drawable.heart_filled else R.drawable.heart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                // Text bottom left
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 8.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    AppTextLight(text = getTimeAgo(property.publishedAt), color = Color.White)
                }

            }
            AppSpacerV(8)

            AppTextMedium(text = property.title.toString(), modifier = Modifier.padding(horizontal = 15.dp))
            AppSpacerV(4)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 15.dp)) {
                AppIcon(resId = R.drawable.new_location)
                AppTextLight(
                    text = "${property.location?.fullAddress}",
                    modifier = Modifier.offset(x = (-5).dp)
                )
            }
            AppDivider(modifier = Modifier.padding(vertical = 16.dp),
                thickness = 1.dp, color = colorResource(R.color.screen_bg_color))

            // 🔹 Bottom Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    AppTextLight(text = stringResource(R.string.launch_price),)
                    AppSpacerV(5)
                    AppTextBold(text = "${property.price} ${property.currency}")
                }

            }
            AppSpacerV(8)
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
                BotAmenityItem(
                    icon = R.drawable.bad,
                    text = "${property.bedrooms} Bed",
                    modifier = Modifier.weight(1f)
                )
                AppSpacerH(4)
                BotAmenityItem(
                    icon = R.drawable.bath,
                    text = "${property.bathrooms} Bath",
                    modifier = Modifier.weight(1f)
                )
                AppSpacerH(4)
                BotAmenityItem(
                    icon = R.drawable.sqft, text = "${property.area?.sqft} sqft",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CompanyPropertyItem(
    property: PropertyListItem,
    onClick: () -> Unit,
    onSaveClick: (String) -> Unit = {},
    isSaved: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 320.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        )
    ) {
        Column(modifier = Modifier) {
            val primaryImagePath = property.images.firstOrNull { it.isPrimary == true }?.url
                ?: property.images.firstOrNull()?.url
            val imageUrl = buildImageUrl(PROPERTY_IMAGE_BASE_URL, primaryImagePath)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 3.dp, start = 3.dp, top = 3.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(topEnd = 10.dp, topStart = 10.dp))
            ) {
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_placeholder),
                                contentDescription = null,
                                modifier = Modifier.size(150.dp)
                            )
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Gray),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_placeholder),
                                contentDescription = null,
                                modifier = Modifier.size(150.dp)
                            )
                        }
                    }
                )
                AppImage(
                    resId = R.drawable.damac_tag,
                    contentDescription = null,
                    modifier = Modifier.padding(top = 3.dp, start = 3.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .align(alignment = Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            color = if (isSaved) MolumulkPrimaryCoralRed else Color.Black.copy(
                                alpha = 0.5f
                            )
                        )
                        .clickable {
                            property.id?.let { onSaveClick(it) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AppImage(
                        resId = if (isSaved) R.drawable.heart_filled else R.drawable.heart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 8.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    AppTextLight(text = getTimeAgo(property.publishedAt), color = Color.White)
                }
            }
            AppSpacerV(8)

            AppTextMedium(
                text = property.title.orEmpty(),
                modifier = Modifier.padding(horizontal = 15.dp)
            )
            AppSpacerV(4)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 15.dp)
            ) {
                AppIcon(resId = R.drawable.location)
                AppTextLight(text = property.location?.fullAddress.orEmpty())
            }
            AppDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                thickness = 1.dp,
                color = colorResource(R.color.screen_bg_color)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    AppTextLight(text = stringResource(R.string.launch_price))
                    AppSpacerV(5)
                    AppTextBold(text = "${property.price} ${property.currency}")
                }
            }
            AppSpacerV(8)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
            ) {
                BotAmenityItem(
                    icon = R.drawable.bad,
                    text = "${property.bedrooms} Bed",
                    modifier = Modifier.weight(1f)
                )
                AppSpacerH(4)
                BotAmenityItem(
                    icon = R.drawable.bath,
                    text = "${property.bathrooms} Bath",
                    modifier = Modifier.weight(1f)
                )
                AppSpacerH(4)
                BotAmenityItem(
                    icon = R.drawable.sqft,
                    text = "${property.area?.sqft} sqft",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ColorTagBox(text: String, bgColor: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        AppTextBold(text = text.uppercase(), fontSize = 10.sp, color = textColor, lineHeight = 16.sp)
    }
}
@Composable
fun ColorTagBoxWithImage(text: String, bgColor: Color, textColor: Color, icon: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppImage(resId = icon, modifier = Modifier.size(12.dp), tint = textColor)
            AppSpacerH(4)
            AppTextBold(text.uppercase(), fontSize = 10.sp, color = textColor, lineHeight = 16.sp)
        }
    }
}


@Composable
fun BotAmenityItem(icon: Int, text: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .background(
                MolumulkOffWhite, RoundedCornerShape(8.dp)
            )
            .border(0.5.dp, MolumulkBorderDivider, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        AppIcon(resId = icon, tint = MolumulkCharcoal)
        AppSpacerH(4)

        AppTextMedium(
            fontSize = 12.sp,
            text = text,
            color = MolumulkCharcoal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}



@RequiresApi(Build.VERSION_CODES.O)
fun getTimeAgo(apiDate: String?): String {
    val raw = apiDate?.trim().orEmpty()
    if (raw.isEmpty()) return ""
    return try {
        val past = Instant.parse(raw)
        val now = Instant.now()
        if (past.isAfter(now)) {
            return "Recently listed"
        }
        val duration = Duration.between(past, now)

        val seconds = duration.seconds
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        when {
            seconds < 60 -> "just now"
            minutes < 60 -> if (minutes == 1L) "1 minute ago" else "$minutes minutes ago"
            hours < 24 -> if (hours == 1L) "1 hour ago" else "$hours hours ago"
            days < 7 -> if (days == 1L) "1 day ago" else "$days days ago"
            days < 30 -> {
                val weeks = days / 7
                if (weeks == 1L) "1 week ago" else "$weeks weeks ago"
            }
            days < 365 -> {
                val months = days / 30
                if (months == 1L) "1 month ago" else "$months months ago"
            }
            else -> {
                val years = days / 365
                if (years == 1L) "1 year ago" else "$years years ago"
            }
        }
    } catch (e: Exception) {
        "Invalid date"
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatIsoDate(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return ""

    return try {
        val instant = Instant.parse(isoDate)
        val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)
            .withZone(ZoneId.systemDefault())
        formatter.format(instant)
    } catch (e: Exception) {
        ""
    }
}



@Composable
fun PropertySortDropdown(
    selectedSort: String,
    options: List<String> = emptyList(),
    onSortSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .height(22.dp)
                .clickable { expanded = true }
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedSort,
                fontSize = 12.sp,
                color = Color(0xFF1B0078),
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.width(3.dp))

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Select sort option",
                tint = Color(0xFF1B0078),
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            val sortItems = if (options.isNotEmpty()) {
                options
            } else {
                listOf(
                    "Featured",
                    "Newest",
                    "Price(high)",
                    "Price(low)",
                    "Beds(least)",
                    "Beds(most)"
                )
            }
            sortItems.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            fontSize = 14.sp,
                            color = MolumulkCharcoal,
                            fontWeight = if (option.equals(selectedSort, ignoreCase = true)) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSortSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}


