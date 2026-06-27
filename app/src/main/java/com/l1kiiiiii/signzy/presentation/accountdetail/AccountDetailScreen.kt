package com.l1kiiiiii.signzy.presentation.accountdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.SubcomposeAsyncImage
import com.l1kiiiiii.signzy.domain.model.Customer
import com.l1kiiiiii.signzy.domain.model.KycStatus
import com.l1kiiiiii.signzy.domain.model.Resource
import com.l1kiiiiii.signzy.presentation.accounts.ErrorState
import com.l1kiiiiii.signzy.presentation.accounts.ShimmerItem
import com.l1kiiiiii.signzy.presentation.common.theme.PendingOrange
import com.l1kiiiiii.signzy.presentation.common.theme.VerifiedGreen
import com.l1kiiiiii.signzy.utils.CurrencyFormatter
import com.l1kiiiiii.signzy.utils.DateFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailScreen(
    onBackClick: () -> Unit,
    onNavigateToCamera: (customerId: Int) -> Unit,
    viewModel: AccountDetailViewModel = hiltViewModel()
) {
    val customerResource by viewModel.customerState.collectAsState()
    val bankInfoResource by viewModel.bankInfoState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (val customerRes = customerResource) {
                is Resource.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        ShimmerItem(modifier = Modifier.size(120.dp).clip(CircleShape))
                        Spacer(modifier = Modifier.height(16.dp))
                        ShimmerItem(modifier = Modifier.height(24.dp).width(200.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        ShimmerItem(modifier = Modifier.height(16.dp).width(150.dp))
                    }
                }
                is Resource.Success -> {
                    val customer = customerRes.data
                    val scrollState = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Profile Header Card
                        ProfileHeaderSection(customer)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Customer Details Section
                        DetailsCard(customer)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Account Info Section
                        AccountInfoCard(customer, bankInfoResource)

                        Spacer(modifier = Modifier.height(16.dp))

                        // KYC Selfie Section
                        KycSelfieCard(customer, onNavigateToCamera)

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
                is Resource.Error -> {
                    ErrorState(message = customerRes.message, onRetry = { /* Rehandled by VM lifecycle */ })
                }
            }
        }
    }
}

@Composable
fun ProfileHeaderSection(customer: Customer) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        SubcomposeAsyncImage(
            model = customer.selfiePath ?: customer.avatarUrl,
            contentDescription = "Profile Photo",
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop,
            loading = { ShimmerItem(modifier = Modifier.fillMaxSize()) },
            error = {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_menu_gallery),
                    contentDescription = "Fallback",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = customer.name,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Badge
        val isVerified = customer.kycStatus == KycStatus.VERIFIED
        val badgeColor = if (isVerified) VerifiedGreen else PendingOrange
        val badgeLabel = if (isVerified) "KYC VERIFIED" else "KYC PENDING"

        Box(
            modifier = Modifier
                .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = badgeLabel,
                color = badgeColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun DetailsCard(customer: Customer) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Personal Profile",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            DetailRow(icon = Icons.Default.Person, label = "Date of Birth", value = DateFormatter.formatDate(customer.birthDate))
            DetailRow(icon = Icons.Default.Public, label = "Nationality", value = customer.nationality)
            DetailRow(icon = Icons.Default.Email, label = "Email Address", value = customer.email)
            DetailRow(icon = Icons.Default.Phone, label = "Phone Number", value = customer.phone)
            DetailRow(icon = Icons.Default.LocationOn, label = "Home Address", value = customer.address)
        }
    }
}

@Composable
fun AccountInfoCard(customer: Customer, bankInfoResource: Resource<com.l1kiiiiii.signzy.domain.model.BankInfo>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Financial Account Information",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            DetailRow(icon = Icons.Default.Info, label = "Account Number", value = "**** ${customer.iban.takeLast(4)}")
            DetailRow(icon = Icons.Default.Info, label = "Account Type", value = customer.accountType.name)
            DetailRow(icon = Icons.Default.Info, label = "Balance (INR)", value = CurrencyFormatter.formatIndianRupees(customer.balance))
            DetailRow(icon = Icons.Default.Info, label = "IFSC Code", value = customer.ifscCode)

            Spacer(modifier = Modifier.height(8.dp))

            // Live Bank Details Resolver
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = "Bank",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bank Name & Branch",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    when (val bankRes = bankInfoResource) {
                        is Resource.Loading -> {
                            ShimmerItem(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .height(16.dp)
                                    .fillMaxWidth(0.7f)
                            )
                        }
                        is Resource.Success -> {
                            val bankInfo = bankRes.data
                            Text(
                                text = "${bankInfo.bank}, ${bankInfo.branch}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        is Resource.Error -> {
                            Text(
                                text = "Unable to resolve bank details.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KycSelfieCard(customer: Customer, onNavigateToCamera: (customerId: Int) -> Unit) {
    val isVerified = customer.kycStatus == KycStatus.VERIFIED

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "KYC Selfie Verification",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            if (isVerified) {
                Text(
                    text = "Selfie Verified Successfully",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerifiedGreen,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Show captured selfie
                SubcomposeAsyncImage(
                    model = customer.selfiePath,
                    contentDescription = "Captured Selfie",
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentScale = ContentScale.Crop,
                    loading = { ShimmerItem(modifier = Modifier.fillMaxSize()) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onNavigateToCamera(customer.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Camera")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Re-take Selfie")
                }
            } else {
                Text(
                    text = "Selfie verification is pending. Please capture a live selfie to verify this customer profile.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Button(
                    onClick = { onNavigateToCamera(customer.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = PendingOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Camera")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Do KYC (Capture Selfie)", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Captured via in-app camera (CameraX). No system camera intent used.",
                fontSize = 10.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
