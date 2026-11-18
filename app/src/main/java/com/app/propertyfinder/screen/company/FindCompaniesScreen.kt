package com.app.propertyfinder.screen.company

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.app.propertyfinder.ui.theme.MolumulkBorderDivider
import com.app.propertyfinder.ui.theme.MolumulkCharcoal
import com.app.propertyfinder.ui.theme.MolumulkDimens
import com.app.propertyfinder.ui.theme.MolumulkLightCoralTint
import com.app.propertyfinder.ui.theme.MolumulkMutedSlate
import com.app.propertyfinder.ui.theme.MolumulkOffWhite
import com.app.propertyfinder.ui.theme.MolumulkPrimaryCoralRed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.propertyfinder.R
import com.app.propertyfinder.api.dto.response.AgencyAddress
import com.app.propertyfinder.api.dto.response.AgencySearchItem
import com.app.propertyfinder.api.dto.response.AgencyStatistics
import com.app.propertyfinder.api.dto.response.ProjectAuthorizedAgency
import com.app.propertyfinder.api.dto.response.services
import com.app.propertyfinder.api.viewmodel.PropertyViewModel
import com.app.propertyfinder.api.viewmodel.UserViewModel
import com.app.propertyfinder.screen.agent.FilterChipItem
import com.app.propertyfinder.ui.components.AppTextBold
import com.app.propertyfinder.ui.components.AppTextRegular
import com.app.propertyfinder.ui.components.AppLoadingDialog
import com.app.propertyfinder.ui.components.AppSpacerH
import com.app.propertyfinder.ui.components.AppSpacerV
import com.app.propertyfinder.ui.components.AppSubComposeAsyncImage
import com.app.propertyfinder.ui.theme.Background
import com.app.propertyfinder.ui.theme.PropertyFinderTheme
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.app.propertyfinder.ui.components.AppImage
import com.app.propertyfinder.ui.components.AppTextMedium
import com.app.propertyfinder.ui.components.AppTextSemiBold
import com.app.propertyfinder.ui.components.PrimaryRoundButton
import com.app.propertyfinder.ui.components.SearchTopBar
import com.app.propertyfinder.ui.theme.PrimaryColor
import com.app.propertyfinder.ui.theme.TextPrimary
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private const val AGENCY_LOGO_BASE_URL =
    "https://8cddae93-7736-4327-888f-ccf1657ac623.selstorage.ru/img/agency/"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindCompaniesScreen(
    navController: NavHostController,
    propertyViewModel: PropertyViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel()
) {

    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var selectedServiceId by remember { mutableStateOf<String?>(null) }
    var selectedServiceName by remember { mutableStateOf<String?>(null) }
    var openServiceSheet by remember { mutableStateOf(false) }
    var selectedSortOption by remember { mutableStateOf("Default") }
    var openSortSheet by remember { mutableStateOf(false) }
    val sortOptions = listOf(
        "Default",
        "Properties for Sale (High to Low)",
        "Properties for Rent (High to Low)",
        "Name (A-Z)",
        "Name (Z-A)"
    )
    val keyboardController = LocalSoftwareKeyboardController.current

    val masterDataState by propertyViewModel.masterDataState.collectAsStateWithLifecycle()
    val services = masterDataState.data?.data?.services.orEmpty()
    val authorizedAgenciesJson = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<String>("authorized_agencies_json")
    val projectLocation = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<String>("project_location").orEmpty()
    val authorizedAgenciesFromProject: List<ProjectAuthorizedAgency> = remember(authorizedAgenciesJson) {
        if (authorizedAgenciesJson.isNullOrBlank()) emptyList()
        else runCatching {
            Gson().fromJson<List<ProjectAuthorizedAgency>>(
                authorizedAgenciesJson,
                object : TypeToken<List<ProjectAuthorizedAgency>>() {}.type
            )
        }.getOrDefault(emptyList())
    }
    val isProjectAuthorizedMode = authorizedAgenciesFromProject.isNotEmpty()

    LaunchedEffect(Unit) {
        if (masterDataState.data == null && masterDataState.isLoading != true) {
            propertyViewModel.getMasterData("services") { }
        }
    }

    LaunchedEffect(searchQuery, selectedServiceId) {
        if (!isProjectAuthorizedMode) {
            userViewModel.getAgencySearch(
                minRating = 0,
                page = 1,
                limit = 15,
                name = searchQuery.trim().takeIf { it.isNotBlank() },
                serviceNeeded = selectedServiceId
            )
        }
    }

    val agencySearchState by userViewModel.agencySearchState.collectAsStateWithLifecycle()
    val agencies = if (isProjectAuthorizedMode) {
        authorizedAgenciesFromProject
            .map { it.toAgencySearchItem(projectLocation) }
            .filter { agency ->
                val query = searchQuery.trim()
                query.isBlank() || agency.name.orEmpty().contains(query, ignoreCase = true)
            }
    } else {
        agencySearchState.data?.data?.items.orEmpty()
    }

    val sortedAgencies = remember(agencies, selectedSortOption) {
        when (selectedSortOption) {
            "Properties for Sale (High to Low)" -> {
                agencies.sortedByDescending { it.statistics?.totalSaleListings ?: 0 }
            }
            "Properties for Rent (High to Low)" -> {
                agencies.sortedByDescending { it.statistics?.totalRentListings ?: 0 }
            }
            "Name (A-Z)" -> {
                agencies.sortedBy { it.name.orEmpty().lowercase() }
            }
            "Name (Z-A)" -> {
                agencies.sortedByDescending { it.name.orEmpty().lowercase() }
            }
            else -> agencies
        }
    }

    if (openServiceSheet) {
        CompanyServiceNeededBottomSheet(
            options = services,
            selectedId = selectedServiceId,
            onDismiss = { openServiceSheet = false },
            onSelect = { option ->
                selectedServiceId = option?.value
                selectedServiceName = option?.name
                openServiceSheet = false
            }
        )
    }

    if (openSortSheet) {
        CompanySortByBottomSheet(
            options = sortOptions,
            selectedOption = selectedSortOption,
            onDismiss = { openSortSheet = false },
            onSelect = { option ->
                selectedSortOption = option
                openSortSheet = false
            }
        )
    }

    Scaffold(
        topBar = {
            if (isSearchActive) {
                TopAppBar(
                    title = {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp),
                            shape = RoundedCornerShape(MolumulkDimens.InputCornerRadius),
                            border = BorderStroke(1.dp, MolumulkBorderDivider),
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppImage(
                                    resId = R.drawable.search,
                                    modifier = Modifier.size(18.dp),
                                    tint = MolumulkMutedSlate
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    cursorBrush = SolidColor(MolumulkPrimaryCoralRed),
                                    textStyle = TextStyle(
                                        fontSize = 14.sp,
                                        color = MolumulkCharcoal,
                                        fontWeight = FontWeight.W500
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                                    modifier = Modifier.weight(1f),
                                    decorationBox = { innerTextField ->
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            if (searchQuery.isEmpty()) {
                                                AppTextRegular(
                                                    text = "Search here",
                                                    color = MolumulkMutedSlate,
                                                    fontSize = 14.sp
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            isSearchActive = false
                            searchQuery = ""
                        }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = MolumulkCharcoal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
                )
            } else {
                CenterAlignedTopAppBar(
                    title = { AppTextBold(text = "Agencies", fontSize = 18.sp, color = MolumulkCharcoal) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = MolumulkCharcoal
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(
                                imageVector = ImageVector.vectorResource(id = R.drawable.search),
                                contentDescription = "Search",
                                tint = MolumulkCharcoal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Background)
                )
            }
        },
        containerColor = Background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (!isSearchActive && !isProjectAuthorizedMode) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChipItem(
                            text = selectedServiceName ?: "Service needed",
                            isSelected = !selectedServiceId.isNullOrBlank(),
                            onClick = { openServiceSheet = true }
                        )
                    }
                    item {
                        FilterChipItem(
                            text = if (selectedSortOption == "Default") "Sort by" else selectedSortOption,
                            isSelected = selectedSortOption != "Default",
                            onClick = { openSortSheet = true }
                        )
                    }
                }
            }
            if (agencySearchState.isLoading && !isProjectAuthorizedMode) {
                /*Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AppLoadingDialog()
                }*/
            } else {
                // Companies List
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(sortedAgencies) { agency ->
                        if (isProjectAuthorizedMode) {
                            // Compact card matching AuthorisedAgenciesItem style
                            AuthorisedAgencyCard(
                                agency = agency,
                                onClick = {
                                    agency.id?.let { navController.navigate("company_detail/$it") }
                                }
                            )
                        } else {
                            CompanyCard(
                                company = agency,
                                onClick = {
                                    agency.id?.let { navController.navigate("company_detail/$it") }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun ProjectAuthorizedAgency.toAgencySearchItem(location: String = ""): AgencySearchItem {
    return AgencySearchItem(
        id = id,
        name = agencyName,
        logo = profilePicture,
        address = AgencyAddress(fullAddress = location.ifBlank { null }),
        statistics = AgencyStatistics(
            totalActiveListings = statistics?.totalActiveListings ?: 0,
            totalSaleListings = 0,
            totalRentListings = 0
        ),
        totalAgents = 0,
        totalSuperAgents = 0
    )
}

@Composable
fun CompanyCard(company: AgencySearchItem, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(MolumulkDimens.CardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MolumulkBorderDivider),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Logo, Name/Location, Arrow
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                // Logo
                val logoUrl = buildImageUrl(
                    AGENCY_LOGO_BASE_URL,
                    company.logo
                )
                AppSubComposeAsyncImage(
                    model = logoUrl,
                    modifier = Modifier.size(60.dp)
                        .border(
                            width = 1.dp,
                            color = MolumulkBorderDivider,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                AppSpacerH(10)

                // Name and Location
                Column(modifier = Modifier.weight(1f)) {
                    AppTextBold(text = company.name.orEmpty(), fontSize = 16.sp, color = MolumulkCharcoal)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.location),
                            contentDescription = null,
                            tint = MolumulkMutedSlate,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        AppTextRegular(
                            text = company.address?.fullAddress
                                ?: company.address?.city
                                ?: "-",
                            fontSize = 12.sp,
                            color = MolumulkMutedSlate
                        )
                    }
                }
                
                // Arrow
             /*   Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Details",
                    tint = MolumulkCharcoal,
                    modifier = Modifier.size(20.dp)
                )*/
                Image(
                    painter = painterResource(id = R.drawable.next),
                    contentDescription = "Details",
                    modifier = Modifier.size(20.dp)
                )
            }

            AppSpacerV(15)
            
            // Stats Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompanyStatChip(
                    label = "For Sale",
                    value = company.statistics?.totalSaleListings?.toString() ?: "0",
                    modifier = Modifier.weight(1f)
                )
                CompanyStatChip(
                    label = "For rent",
                    value = company.statistics?.totalRentListings?.toString() ?: "0",
                    modifier = Modifier.weight(1f)
                )
                CompanyStatChip(
                    label = "Agents",
                    value = company.totalAgents?.toString() ?: "0",
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Stats Row 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompanyStatChip(
                    label = "Nationality",
                    value = company.address?.country ?: "-",
                    modifier = Modifier.weight(1f)
                )
                CompanyStatChip(
                    label = "Superagents",
                    value = company.totalSuperAgents?.toString() ?: "0",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun AuthorisedAgencyCard(agency: AgencySearchItem, onClick: () -> Unit) {
    val logoUrl = buildImageUrl(AGENCY_LOGO_BASE_URL, agency.logo)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(MolumulkDimens.CardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MolumulkBorderDivider),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, MolumulkBorderDivider, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                AppSubComposeAsyncImage(
                    model = logoUrl,
                    modifier = Modifier.size(45.dp),
                    contentScale = ContentScale.Crop
                )
            }
            AppSpacerH(12)

            Column(modifier = Modifier.weight(1f)) {
                AppTextBold(
                    text = agency.name.orEmpty(),
                    fontSize = 14.sp,
                    color = MolumulkCharcoal
                )
                AppSpacerV(2)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.location),
                        contentDescription = "location",
                        tint = MolumulkMutedSlate,
                        modifier = Modifier.size(14.dp)
                    )
                    AppSpacerH(3)
                    AppTextRegular(
                        text = agency.address?.fullAddress
                            ?: agency.address?.city
                            ?: "-",
                        fontSize = 12.sp,
                        color = MolumulkMutedSlate
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "right_arrow",
                tint = MolumulkCharcoal,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompanyServiceNeededBottomSheet(
    options: List<services>,
    selectedId: String?,
    onDismiss: () -> Unit,
    onSelect: (services?) -> Unit
) {
    var selectedServiceId by remember(selectedId) { mutableStateOf(selectedId) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = null,
        shape = RoundedCornerShape(
            topStart = MolumulkDimens.CardCornerRadius,
            topEnd = MolumulkDimens.CardCornerRadius
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 24.dp)
                .navigationBarsPadding()
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MolumulkBorderDivider)
                    )

                    AppSpacerV(20)

                    AppTextBold(
                        text = "Service needed",
                        fontSize = 18.sp,
                        color = MolumulkCharcoal
                    )
                }
            }

            AppSpacerV(20)

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(options) { option ->
                    val isSelected = option.value == selectedServiceId
                    val backgroundColor = if (isSelected) MolumulkLightCoralTint else MolumulkOffWhite
                    val borderColor = if (isSelected) MolumulkPrimaryCoralRed else MolumulkBorderDivider
                    val textColor = if (isSelected) MolumulkPrimaryCoralRed else MolumulkCharcoal

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(MolumulkDimens.InputCornerRadius))
                            .background(backgroundColor)
                            .border(1.dp, borderColor, RoundedCornerShape(MolumulkDimens.InputCornerRadius))
                            .clickable(onClick = {
                                selectedServiceId = if (isSelected) null else option.value
                            })
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AppTextSemiBold(
                            text = option.name.orEmpty(),
                            color = textColor,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            AppSpacerV(20)

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val hasSelection = !selectedServiceId.isNullOrEmpty()
                AppTextBold(
                    text = "Clear",
                    color = if (hasSelection) MolumulkPrimaryCoralRed else MolumulkMutedSlate,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable(enabled = hasSelection) {
                        selectedServiceId = null
                    }
                )
            }

            AppSpacerV(25)

            PrimaryRoundButton(
                text = "Show Companies",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(MolumulkDimens.PrimaryButtonHeight),
                containerColor = MolumulkPrimaryCoralRed,
                cornerRadius = MolumulkDimens.PrimaryCtaRadius,
                onClick = {
                    val selectedService = options.firstOrNull { it.value == selectedServiceId }
                    onSelect(selectedService)
                }
            )

            AppSpacerV(16)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompanySortByBottomSheet(
    options: List<String>,
    selectedOption: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    var internalSelectedOption by remember(selectedOption) { mutableStateOf(selectedOption) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = null,
        shape = RoundedCornerShape(
            topStart = MolumulkDimens.CardCornerRadius,
            topEnd = MolumulkDimens.CardCornerRadius
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 24.dp)
                .navigationBarsPadding()
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MolumulkBorderDivider)
                    )

                    AppSpacerV(20)

                    AppTextBold(
                        text = "Sort by",
                        fontSize = 18.sp,
                        color = MolumulkCharcoal
                    )
                }
            }

            AppSpacerV(20)

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(options) { option ->
                    val isSelected = option == internalSelectedOption
                    val backgroundColor = if (isSelected) MolumulkLightCoralTint else MolumulkOffWhite
                    val borderColor = if (isSelected) MolumulkPrimaryCoralRed else MolumulkBorderDivider
                    val textColor = if (isSelected) MolumulkPrimaryCoralRed else MolumulkCharcoal

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(MolumulkDimens.InputCornerRadius))
                            .background(backgroundColor)
                            .border(1.dp, borderColor, RoundedCornerShape(MolumulkDimens.InputCornerRadius))
                            .clickable(onClick = {
                                internalSelectedOption = option
                            })
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AppTextSemiBold(
                            text = option,
                            color = textColor,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            AppSpacerV(20)

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val hasSelection = internalSelectedOption != "Default"
                AppTextBold(
                    text = "Clear",
                    color = if (hasSelection) MolumulkPrimaryCoralRed else MolumulkMutedSlate,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable(enabled = hasSelection) {
                        internalSelectedOption = "Default"
                    }
                )
            }

            AppSpacerV(25)

            PrimaryRoundButton(
                text = "Show Companies",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(MolumulkDimens.PrimaryButtonHeight),
                containerColor = MolumulkPrimaryCoralRed,
                cornerRadius = MolumulkDimens.PrimaryCtaRadius,
                onClick = {
                    onSelect(internalSelectedOption)
                }
            )

            AppSpacerV(16)
        }
    }
}

@Composable
fun CompanyStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MolumulkOffWhite)
            .border(1.dp, MolumulkBorderDivider, RoundedCornerShape(8.dp))
            .padding(vertical = 10.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppTextRegular(text = "$label : ", fontSize = 12.sp, color = MolumulkMutedSlate)
            AppTextBold(text = value, fontSize = 12.sp, color = MolumulkCharcoal)
        }
    }
}

@Preview
@Composable
fun FindCompaniesScreenPreview() {
    PropertyFinderTheme {
        FindCompaniesScreen(navController = rememberNavController())
    }
}
