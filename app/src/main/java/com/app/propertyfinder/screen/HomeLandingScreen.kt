package com.app.propertyfinder.screen

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.app.propertyfinder.R
import com.app.propertyfinder.api.dto.response.ListingType
import com.app.propertyfinder.api.dto.response.PropertyType
import com.app.propertyfinder.api.dto.response.countries
import com.app.propertyfinder.api.network.ApiResult
import com.app.propertyfinder.api.viewmodel.PropertyViewModel
import com.app.propertyfinder.navigation.Route
import coil.compose.AsyncImage
import com.app.propertyfinder.ui.components.AppImage
import com.app.propertyfinder.ui.components.AppSpacerV
import com.app.propertyfinder.ui.components.AppTextMedium
import com.app.propertyfinder.ui.components.PrimaryRoundButton
import com.app.propertyfinder.ui.theme.AppFontFamily
import com.app.propertyfinder.ui.theme.MolumulkBorderDivider
import com.app.propertyfinder.ui.theme.MolumulkCharcoal
import com.app.propertyfinder.ui.theme.MolumulkDimens
import com.app.propertyfinder.ui.theme.MolumulkLightCoralTint
import com.app.propertyfinder.ui.theme.MolumulkMutedSlate
import com.app.propertyfinder.ui.theme.MolumulkPrimaryCoralRed

private data class HomeDealOption(
    val key: String,
    val label: String
)

private val HomeDealOptions = listOf(
    HomeDealOption("buy", "Buy"),
    HomeDealOption("rent", "Rent"),
    HomeDealOption("projects", "New Projects"),
    HomeDealOption("commercial_buy", "Commercial Buy"),
    HomeDealOption("commercial_rent", "Commercial Rent")
)

private data class HomeLocationOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val flagUrl: String? = null,
    val isCity: Boolean = false
)

private val HomeCityOptions = listOf(
    HomeLocationOption("Dushanbe", "Dushanbe, Tajikistan", "Capital City", isCity = true),
    HomeLocationOption("Khujand", "Khujand, Tajikistan", "Sughd Province", isCity = true),
    HomeLocationOption("Bokhtar", "Bokhtar, Tajikistan", "Khatlon Province", isCity = true)
)

private val HomeCities = HomeCityOptions.map { it.id to it.title }

private val SupportedCountryNames = listOf(
    "Bahrain",
    "Egypt",
    "Lebanon",
    "Morocco",
    "Qatar",
    "Saudi Arabia",
    "Turkey",
    "United Arab Emirates"
)

private enum class HomeLocationSheetPurpose {
    Header,
    Search
}

private data class HomePropertyCategory(
    val labelRes: Int,
    val iconRes: Int,
    val plateColor: Color,
    val listingKey: String,
    val propertyTypeKey: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeLandingScreen(
    navController: NavHostController,
    viewModel: PropertyViewModel
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            WindowCompat.setDecorFitsSystemWindows(activity.window, false)
            WindowInsetsControllerCompat(activity.window, view).isAppearanceLightStatusBars = true
        }
    }

    val masterDataState by viewModel.masterDataState.collectAsStateWithLifecycle()
    val homePageState by viewModel.homePageState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        if (masterDataState.data == null && masterDataState.isLoading != true) {
            viewModel.getMasterData(
                "propertytypes,listingtypes,amenities,furnishedstatus," +
                    "alertfrequencies,virtualviewingtypes,sqftareasizes,pricerange,deliverydates,sortbyproperty,countries"
            ) { _ -> }
        }
        if (homePageState.data == null && homePageState.isLoading != true) {
            viewModel.getHomePage()
        }
    }
    val homePage = homePageState.data?.data
    val homeBannerUrl = homeBannerImageUrl(
        homePage?.mediaBaseUrl?.img,
        homePage?.settings?.mobileBanner
    )

    val keyboard = LocalSoftwareKeyboardController.current
    var selectedDeal by rememberSaveable { mutableStateOf("buy") }
    var selectedCity by rememberSaveable { mutableStateOf(HomeCities.first().first) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val cityLabel = HomeCityOptions.firstOrNull { it.id == selectedCity }?.title ?: selectedCity

    val categories = listOf(
        HomePropertyCategory(R.string.apartments, R.drawable.home_apartment, Color(0xFFE8F0FE), listingKey = "buy", propertyTypeKey = "apartment"),
        HomePropertyCategory(R.string.houses, R.drawable.home_houses, Color(0xFFFDECEC), listingKey = "buy", propertyTypeKey = "villa"),
        HomePropertyCategory(R.string.new_projects, R.drawable.home_newproject, Color(0xFFF3E8FF), listingKey = "projects"),
        HomePropertyCategory(R.string.land, R.drawable.home_land, Color(0xFFE7F8EE), listingKey = "buy", propertyTypeKey = "residential_plot"),
        HomePropertyCategory(R.string.commercial, R.drawable.home_commercial, Color(0xFFFFF1E6), listingKey = "commercial_rent", propertyTypeKey = "commercial_plot"),
        HomePropertyCategory(R.string.warehouse, R.drawable.home_warehouse, Color(0xFFE8F1FF), listingKey = "buy", propertyTypeKey = "warehouse")
    )

    var showPropertyTypeSheet by rememberSaveable { mutableStateOf(false) }
    var showLocationSheet by rememberSaveable { mutableStateOf(false) }
    var locationSheetPurpose by remember { mutableStateOf(HomeLocationSheetPurpose.Header) }
    var locationCountries by remember { mutableStateOf<List<countries>>(emptyList()) }
    val propertyTypes = masterDataState.data?.data?.propertyTypes.orEmpty()
    val countries = masterDataState.data?.data?.countries?.takeIf { it.isNotEmpty() } ?: locationCountries
    val locationOptions = remember(countries) {
        val supportedCountries = SupportedCountryNames.mapNotNull { wanted ->
            countries.firstOrNull { country ->
                country.name?.trim().equals(wanted, ignoreCase = true)
            }
        }.map { country ->
            HomeLocationOption(
                id = country.name.orEmpty(),
                title = country.name.orEmpty(),
                subtitle = country.currency?.code?.takeIf { code -> code.isNotBlank() }
                    ?: country.code.orEmpty(),
                flagUrl = country.flag
            )
        }
        HomeCityOptions + supportedCountries
    }
    val locationSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(showLocationSheet) {
        if (showLocationSheet && countries.isEmpty()) {
            viewModel.fetchMasterData("countries") { result ->
                if (result is ApiResult.Success) {
                    locationCountries = result.body.data?.countries.orEmpty()
                }
            }
        }
    }

    fun openSearch(
        listingKey: String = selectedDeal,
        propertyTypeKey: String? = null,
        propertyTypeId: String? = null,
        commercialOnly: Boolean = false,
        location: String? = null,
        includeLocation: Boolean = true
    ) {
        val data = viewModel.masterDataState.value.data?.data
        val resolvedListing = resolveListingId(data?.listingTypes.orEmpty(), listingKey)
            ?: viewModel.filterState.value.selectedListingTypeId
        val resolvedPropertyTypeId = propertyTypeId ?: propertyTypeKey?.let {
            resolvePropertyTypeId(data?.propertyTypes.orEmpty(), it)
        }
        val locationQuery = when {
            !includeLocation -> ""
            location != null -> location
            searchQuery.isNotBlank() -> searchQuery.trim()
            else -> selectedCity
        }
        if (!resolvedListing.isNullOrBlank()) {
            viewModel.resetFilterState(defaultListingTypeId = resolvedListing)
        }
        viewModel.updateFilterState(
            locationQuery = locationQuery,
            selectedPropertyTypeId = resolvedPropertyTypeId,
            showCommercialOnly = commercialOnly || listingKey == "commercial_buy"
        )
        keyboard?.hide()
        navController.navigate(Route.Home.route) {
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            BottomNavigationBar(navController, selectedTab = MainBottomTab.Home)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.home_icon),
                    contentDescription = stringResource(R.string.home),
                    modifier = Modifier.size(30.dp),
                    contentScale = ContentScale.Fit
                )
                Image(
                    painter = painterResource(R.drawable.molumulktext),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier
                        .offset(x = (-4).dp)
                        .size(width = 98.dp, height = 30.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.weight(1f))
                Image(
                    painter = painterResource(R.drawable.home_notification),
                    contentDescription = stringResource(R.string.notification_settings),
                    modifier = Modifier
                        .size(22.dp)
                        .clickable { navController.navigate(Route.Notifications.route) },
                    contentScale = ContentScale.Fit
                )
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                HomeBannerImage(imageUrl = homeBannerUrl)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 203.dp)
                        .height(138.dp)
                        .background(Color(0xFFFFEBEA))
                        .padding(start = 16.dp, end = 16.dp, top = 33.5.dp, bottom = 11.5.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xCCE2E8F0), RoundedCornerShape(16.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeDealOptions.forEach { option ->
                            HomeDealChip(
                                label = option.label,
                                selected = selectedDeal == option.key,
                                onClick = {
                                    selectedDeal = option.key
                                    openSearch(listingKey = option.key, includeLocation = false)
                                }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(41.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xCCE2E8F0), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color(0xFF02124F),
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontStyle = FontStyle.Normal,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                letterSpacing = 0.sp
                            ),
                            cursorBrush = SolidColor(Color(0xFFEF3838)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { openSearch() }
                            ),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.search_city_area_property),
                                            color = Color(0xFF94A3B8),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = TextStyle(
                                                fontFamily = AppFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontStyle = FontStyle.Normal,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                letterSpacing = 0.sp
                                            )
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .zIndex(1f)
                        .padding(top = (203 - 23.5).dp)
                        .padding(horizontal = MolumulkDimens.ScreenHorizontalPadding)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(47.dp)
                            .shadow(8.dp, RoundedCornerShape(16.dp), clip = false)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, MolumulkBorderDivider, RoundedCornerShape(16.dp))
                            .clickable {
                                locationSheetPurpose = HomeLocationSheetPurpose.Header
                                showLocationSheet = true
                            }
                            .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppImage(
                                resId = R.drawable.home_location,
                                modifier = Modifier.size(width = 16.dp, height = 20.dp),
                                contentDescription = null,
                                tint = Color(0xFF02124F)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = cityLabel,
                                modifier = Modifier.weight(1f),
                                color = Color(0xFF02124F),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Normal,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.25.sp,
                                    letterSpacing = (-0.34).sp
                                )
                            )
                        }
                        AppImage(
                            resId = R.drawable.arrow_down,
                            modifier = Modifier.size(width = 10.dp, height = 5.dp),
                            contentDescription = null,
                            tint = Color(0xFF1E293B)
                        )
                    }
                }
            }

            AppSpacerV(20)

            SectionHeader(
                title = stringResource(R.string.browse_by_property_type),
                onSeeAll = { showPropertyTypeSheet = true }
            )

            AppSpacerV(14)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MolumulkDimens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                categories.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { category ->
                            PropertyTypeCard(
                                modifier = Modifier.weight(1f),
                                category = category,
                                onClick = {
                                    selectedDeal = category.listingKey
                                    openSearch(
                                        listingKey = category.listingKey,
                                        propertyTypeKey = category.propertyTypeKey,
                                        includeLocation = false
                                    )
                                }
                            )
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            AppSpacerV(28)

            SectionHeader(
                title = stringResource(R.string.popular_areas),
                onSeeAll = {
                    locationSheetPurpose = HomeLocationSheetPurpose.Search
                    showLocationSheet = true
                }
            )

            AppSpacerV(14)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MolumulkDimens.ScreenHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeCities.forEach { (city, _) ->
                    PopularAreaCard(
                        name = city,
                        imageRes = when (city) {
                            "Dushanbe" -> R.drawable.dushanbe_city
                            "Khujand" -> R.drawable.khujand_city
                            else -> R.drawable.bokhtar_city
                        },
                        modifier = Modifier.weight(1f),
                        onClick = { openSearch(location = city) }
                    )
                }
            }

            AppSpacerV(24)
        }
    }

    if (showPropertyTypeSheet) {
        PropertyTypeBottomSheet(
            propertyTypes = propertyTypes,
            initialSelectedId = null,
            onDismiss = { showPropertyTypeSheet = false },
            onClear = {},
            onShowProperties = { selectedItem ->
                showPropertyTypeSheet = false
                val propertyId = selectedItem?._id?.takeIf { it.isNotBlank() } ?: return@PropertyTypeBottomSheet
                selectedDeal = "buy"
                val listingTypes = viewModel.masterDataState.value.data?.data?.listingTypes.orEmpty()
                val buyListingId = resolveListingId(listingTypes, "buy")
                viewModel.resetFilterState(defaultListingTypeId = buyListingId)
                viewModel.updateFilterState(
                    selectedListingTypeId = buyListingId,
                    locationQuery = "",
                    selectedPropertyTypeId = propertyId,
                    showCommercialOnly = false
                )
                keyboard?.hide()
                navController.navigate(Route.Home.route) {
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
    }

    if (showLocationSheet) {
        HomeLocationSheet(
            options = locationOptions,
            selectedId = selectedCity,
            sheetState = locationSheetState,
            onDismiss = { showLocationSheet = false },
            onApply = { locationId ->
                showLocationSheet = false
                selectedCity = locationId
                if (locationSheetPurpose == HomeLocationSheetPurpose.Search && locationId.isNotBlank()) {
                    openSearch(location = locationId)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeLocationSheet(
    options: List<HomeLocationOption>,
    selectedId: String,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    var pendingId by remember(selectedId) { mutableStateOf(selectedId) }
    val filteredOptions = remember(options, searchText) {
        val query = searchText.trim()
        if (query.isBlank()) {
            options
        } else {
            options.filter { option ->
                option.title.contains(query, ignoreCase = true) ||
                    option.subtitle.contains(query, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Text(
                text = "Select Location",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 16.dp),
                color = Color(0xFF1E293B),
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 0.sp,
                    textAlign = TextAlign.Center
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MolumulkBorderDivider, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.home_location),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    colorFilter = ColorFilter.tint(MolumulkMutedSlate)
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = MolumulkCharcoal
                    ),
                    cursorBrush = SolidColor(MolumulkPrimaryCoralRed),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (searchText.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.search),
                                    color = Color(0xFF94A3B8),
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                )
                            }
                            inner()
                        }
                    }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 12.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredOptions, key = { it.id }) { option ->
                    val isSelected = pendingId == option.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MolumulkLightCoralTint else Color(0xFFF8F8F8))
                            .clickable { pendingId = option.id }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (option.isCity) {
                            Icon(
                                painter = painterResource(R.drawable.ic_location_pin),
                                contentDescription = null,
                                tint = if (isSelected) MolumulkPrimaryCoralRed else Color(0xFF98A2B3),
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (!option.flagUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = option.flagUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(width = 24.dp, height = 16.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Spacer(modifier = Modifier.size(width = 24.dp, height = 16.dp))
                        }

                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                color = if (isSelected) MolumulkPrimaryCoralRed else Color(0xFF1E293B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    letterSpacing = 0.sp
                                )
                            )
                            if (option.subtitle.isNotBlank()) {
                                Text(
                                    text = option.subtitle,
                                    color = MolumulkMutedSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        letterSpacing = 0.sp
                                    )
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MolumulkPrimaryCoralRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                AppTextMedium(
                    text = stringResource(R.string.clear),
                    color = MolumulkMutedSlate,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable(enabled = pendingId.isNotBlank()) {
                        pendingId = ""
                    }
                )
            }

            PrimaryRoundButton(
                text = stringResource(R.string.apply),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                containerColor = MolumulkPrimaryCoralRed,
                cornerRadius = MolumulkDimens.PrimaryCtaRadius,
                enabled = pendingId.isNotBlank()
            ) {
                onApply(pendingId)
            }
        }
    }
}

@Composable
private fun HomeDealChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0xFFEF3838) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color(0xFF1E293B),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontStyle = FontStyle.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.sp,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MolumulkDimens.ScreenHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = Color(0xFF1B0078),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            )
        )
        Text(
            text = stringResource(R.string.see_all),
            color = Color(0xFF1E5DFF),
            modifier = Modifier.clickable(onClick = onSeeAll),
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            )
        )
    }
}

@Composable
private fun PropertyTypeCard(
    modifier: Modifier,
    category: HomePropertyCategory,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(87.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(category.plateColor),
            contentAlignment = Alignment.Center
        ) {
            AppImage(
                resId = category.iconRes,
                modifier = Modifier.size(20.dp),
                contentDescription = null
            )
        }
        AppSpacerV(6)
        Text(
            text = stringResource(category.labelRes),
            color = MolumulkCharcoal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontStyle = FontStyle.Normal,
                fontSize = 11.sp,
                lineHeight = 16.5.sp,
                letterSpacing = (-0.28).sp,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
private fun PopularAreaCard(
    name: String,
    imageRes: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = name,
            modifier = Modifier
                .fillMaxWidth()
                .height(75.5.dp),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(23.5.dp)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name,
                color = Color(0xFF021649),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = (-0.3).sp
                )
            )
        }
    }
}

private fun resolveListingId(types: List<ListingType>, key: String): String? {
    fun ListingType.matches(vararg parts: String): Boolean {
        return parts.any { part ->
            name.orEmpty().contains(part, ignoreCase = true) ||
                slug.orEmpty().contains(part, ignoreCase = true) ||
                transaction.orEmpty().contains(part, ignoreCase = true)
        }
    }
    return when (key) {
        "rent" -> types.firstOrNull {
            val name = it.name.orEmpty()
            name.contains("rent", true) && !name.contains("commercial", true)
        } ?: types.firstOrNull { it.name.orEmpty().contains("rent", true) }
        "sell", "buy" -> types.firstOrNull {
            val name = it.name.orEmpty()
            name.contains("buy", true) && !name.contains("commercial", true)
        } ?: types.firstOrNull { it.name.orEmpty().contains("buy", true) }
            ?: types.firstOrNull {
                val name = it.name.orEmpty()
                val slug = it.slug.orEmpty()
                val transaction = it.transaction.orEmpty()
                val isSale = transaction.equals("sale", true) ||
                    transaction.equals("buy", true) ||
                    slug.contains("sale", true) ||
                    name.contains("sale", true)
                val isOther = name.contains("commercial", true) ||
                    slug.contains("commercial", true) ||
                    name.contains("project", true) ||
                    slug.contains("project", true)
                isSale && !isOther
            }
        "projects" -> types.firstOrNull {
            it.name.orEmpty().contains("new project", true)
        }
        "commercial_buy" -> types.firstOrNull {
            val name = it.name.orEmpty()
            name.equals("commercial buy", true) || name.equals("commercial_buy", true) ||
                (name.contains("commercial", true) && (name.contains("buy", true) || name.contains("sale", true)))
        } ?: types.firstOrNull { it.name.orEmpty().equals("commercial", true) }
        "commercial_rent" -> types.firstOrNull {
            val name = it.name.orEmpty()
            name.equals("commercial rent", true) || name.equals("commercial_rent", true) ||
                (name.contains("commercial", true) && name.contains("rent", true))
        } ?: types.firstOrNull { it.name.orEmpty().equals("commercial", true) }
        "short" -> types.firstOrNull { it.matches("short") } ?: types.firstOrNull { it.matches("rent") }
        else -> null
    }?._id
}

private const val FALLBACK_HOME_IMAGE_BASE =
    "https://8cddae93-7736-4327-888f-ccf1657ac623.selstorage.ru/img/home/"

private fun homeBannerImageUrl(baseUrl: String?, fileName: String?): String? {
    val file = fileName?.trim().orEmpty()
    if (file.isEmpty()) return null
    if (file.startsWith("http://", ignoreCase = true) || file.startsWith("https://", ignoreCase = true)) {
        return file
    }
    val base = baseUrl?.trim().takeUnless { it.isNullOrEmpty() } ?: FALLBACK_HOME_IMAGE_BASE
    return if (base.endsWith("/")) base + file else "$base/$file"
}

@Composable
private fun HomeBannerImage(imageUrl: String?) {
    val modifier = Modifier
        .fillMaxWidth()
        .height(203.dp)
    if (imageUrl.isNullOrBlank()) {
        Image(
            painter = painterResource(R.drawable.home_banner),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.home_banner),
            error = painterResource(R.drawable.home_banner)
        )
    }
}

private fun resolvePropertyTypeId(types: List<PropertyType>, key: String): String? {
    return types.firstOrNull { type ->
        val name = type.name.orEmpty()
        val slug = type.slug.orEmpty()
        when (key) {
            "apartment" -> name.equals("apartment", true) || slug.equals("apartment", true)
            "villa" -> name.equals("villa", true) || slug.equals("villa", true)
            "residential_plot" ->
                slug.equals("residential-plot", true) ||
                    (name.contains("residential", true) && name.contains("plot", true))
            "commercial_plot" ->
                slug.equals("commercial-plot", true) ||
                    (name.contains("commercial", true) && name.contains("plot", true))
            "warehouse" ->
                name.equals("warehouse", true) ||
                    slug.equals("warehouse", true) ||
                    slug.equals("warehouses", true)
            else -> name.contains(key, true) || slug.contains(key, true)
        }
    }?._id
}
