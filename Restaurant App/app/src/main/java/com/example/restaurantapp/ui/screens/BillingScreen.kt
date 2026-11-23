package com.example.restaurantapp.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.restaurantapp.components.BottomNavBar
import com.example.restaurantapp.components.HomeTopBar
import com.example.restaurantapp.model.data.BottomNavItem
import com.example.restaurantapp.ui.screens.bottomTabs.HistoryScreen
import com.example.restaurantapp.ui.screens.bottomTabs.ReportScreen
import com.example.restaurantapp.ui.screens.bottomTabs.TodayScreen
import com.example.restaurantapp.utils.sealed.HistorySelection
import com.example.restaurantapp.utils.sealed.SummaryTab
import java.time.LocalDate


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BillingScreen(
    navController: NavController
) {
    val tabs = listOf(
        SummaryTab.Today,
        SummaryTab.Report,
        SummaryTab.History
    )

    var selectedTab by remember { mutableStateOf(SummaryTab.Today) }
    var historySelection by remember { mutableStateOf<HistorySelection?>(null) }

    var reportRange by remember {
        mutableStateOf<Pair<LocalDate, LocalDate>?>(null)
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                items = tabs.map { BottomNavItem(it.name, route = it.route) },
                selectedIndex = tabs.indexOf(selectedTab),
                onItemSelected = { idx ->
                    val newTab = tabs[idx]

                    if (newTab == SummaryTab.History &&
                        selectedTab != SummaryTab.History
                    ) {
                        // User explicitly tapped History tab
                        historySelection = null
                    }

                    selectedTab = newTab
                }
                /*onItemSelected = { idx ->
                    selectedTab = tabs[idx]
                }*/
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {

                SummaryTab.Today ->
                    TodayScreen()

                SummaryTab.Report ->
                    ReportScreen(
                        onDateClick = { selection ->
                            historySelection = selection
                            selectedTab = SummaryTab.History
                        },
                        onRangeChanged = { start, end ->
                            reportRange =
                                if (start != null && end != null) start to end
                                else null
                        }
                    )

                SummaryTab.History ->{
                    val selectionForHistory =
                        historySelection ?: reportRange?.let {
                            HistorySelection.Range(it.first, it.second)
                        }

                    HistoryScreen(selection = selectionForHistory)
                }
            }
        }
    }
}


/*@Composable
fun BillingScreen(
    navController: NavController
) {
    var selectedTab by remember { mutableStateOf<SummaryTab>(SummaryTab.Today) }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                items = listOf(
                    BottomNavItem("Today", route = SummaryTab.Today.route),
                    BottomNavItem("Report", route = SummaryTab.Report.route),
                    BottomNavItem("History", route = SummaryTab.History.route)
                ),
                selectedIndex = when (selectedTab) {
                    SummaryTab.Today -> 0
                    SummaryTab.Report -> 1
                    SummaryTab.History -> 2
                },
                onItemSelected = { idx ->
                    selectedTab = when (idx) {
                        0 -> SummaryTab.Today
                        1 -> SummaryTab.Report
                        else -> SummaryTab.History
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                SummaryTab.Today -> TodayScreen()
                SummaryTab.Report -> ReportScreen()
                SummaryTab.History -> HistoryScreen()
            }
        }
    }
}*/



/*
@Composable
fun BillingScreen(
    navController: NavController
) {
    val summaryItems = listOf(
        "Orders" to "99",
        "Cancelled Orders" to "5",
        "Total Sales" to "1,00,000.00",
        "Commission (10%)" to "10,000.00",
        "GST on Food (5%)" to "5,000.00",
        "GST on Commission (18%)" to "1,800.00",
        "Total Customer Payment" to "10,5000.00",
        "Platform Deductions" to "11800.00",
        "Total Cancellations" to "2,0000.00",
        "Payout" to "88,200.00",
    )

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Summary",
                showMenuIcon = false,
                showProfileIcon = false,
                onMenuClick = {},
                onProfileClick = {}
            )
        },
        bottomBar = {
            val items = listOf(
                BottomNavItem("Today", route =  "today"),
                BottomNavItem("Report", route = "report"),
                BottomNavItem("History", route = "history")
            )

            BottomNavBar(
                items = items,
                selectedIndex = 0,
                onItemSelected = { */
/* handle click *//*
 }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F7F7))
                .padding(padding)
        ) {

            Text(
                text = "Summary – 26-11-2025 Today’s",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium,
                color = Color.Black
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {

                Column(Modifier.padding(20.dp)) {

                    // ---------- 2-COLUMN GRID ----------
                    summaryItems.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            SummaryBox(
                                title = pair[0].first,
                                value = pair[0].second,
                                weightValue = 1f
                            )

                            Spacer(Modifier.width(12.dp))

                            if (pair.size > 1) {
                                SummaryBox(
                                    title = pair[1].first,
                                    value = pair[1].second,
                                    weightValue = 1f
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Remains the same",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            }

            Spacer(Modifier.height(80.dp)) // give space above bottom bar
        }
    }
}*/
