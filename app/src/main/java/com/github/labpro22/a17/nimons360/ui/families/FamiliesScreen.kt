package com.github.labpro22.a17.nimons360.ui.families

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.labpro22.a17.nimons360.ui.components.SearchBar
import com.github.labpro22.a17.nimons360.ui.components.ToggleButton
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import androidx.navigation.NavController

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FamiliesScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: FamiliesViewModel = viewModel()
) {
    val searchFamilyQuery by viewModel.searchFamilyQuery.collectAsStateWithLifecycle()
    val filterMyFamilies by viewModel.filterMyFamilies.collectAsStateWithLifecycle()
    val pinnedFamily by viewModel.pinnedFamilies.collectAsStateWithLifecycle()
    val unpinnedFamily by viewModel.unpinnedFamilies.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 0.dp)) {
        SearchBar(
            searchFamilyQuery,
            { viewModel.updateFamilyQuery(it) },
            hint = "Search families...",
            backgroundColor = Color(236, 230, 240)
        )
        Row {
            ToggleButton("All", isSelected = !filterMyFamilies, onClick = { viewModel.updateFilterMyFamilies(false) })
            Spacer(modifier = Modifier.width(8.dp))
            ToggleButton("My Families", isSelected = filterMyFamilies, onClick = { viewModel.updateFilterMyFamilies(true) })
        }
        LazyColumn {
            familyItemGroup(
                viewModel = viewModel,
                headerTitle = "PINNED",
                families = pinnedFamily,
                isPinned = true,
                emptyMessage = null,
                navController = navController
            )
            familyItemGroup(
                viewModel = viewModel,
                headerTitle = "ALL FAMILIES",
                families = unpinnedFamily,
                isPinned = false,
                emptyMessage = if (pinnedFamily.isEmpty()) "Belum ada Family..." else "Semua Family dipin",
                navController = navController
            )
            item("END_SPACER") { Spacer(modifier = Modifier.height(100.dp).animateItem()) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.familyItemGroup(
    viewModel: FamiliesViewModel,
    headerTitle: String,
    families: List<FamilyUIModel>,
    isPinned: Boolean,
    emptyMessage: String?,
    navController: NavController
) {
    if (families.isEmpty() && emptyMessage == null)
        return
    item(key = "${headerTitle}_topSpacer") { Spacer(modifier = Modifier.height(8.dp).animateItem()) }
    item(key = "${headerTitle}_title") { Text(headerTitle, color = Color.DarkGray, modifier = Modifier.animateItem()) }
    item(key = "${headerTitle}_bottomSpacer") { Spacer(modifier = Modifier.height(8.dp).animateItem()) }

    if (families.isEmpty()) {
        item(key = "${headerTitle}_emptyMsg") {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth().animateItem()) {
                Text(
                    emptyMessage?:"",
                    color = Color.LightGray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }

    itemsIndexed(
        families,
        {_, family -> family.id }
    ) { index, family ->
        val isFirst = index == 0
        val isLast = index == families.lastIndex

        FamilyItem(family, viewModel, isPinned, isFirst, isLast, modifier = Modifier.animateItem(), navController = navController)
        if (!isLast) {
            HorizontalDivider(
                thickness = 1.dp,
                color = Color.LightGray,
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
fun FamilyItem(family: FamilyUIModel, viewModel: FamiliesViewModel, isPinned: Boolean, isFirst: Boolean, isLast: Boolean, modifier: Modifier = Modifier, navController: NavController) {
    val cornerRadius = 12.dp
    val shape = when {
        isFirst && isLast -> RoundedCornerShape(cornerRadius)
        isFirst -> RoundedCornerShape(cornerRadius, cornerRadius, 0.dp, 0.dp)
        isLast -> RoundedCornerShape(0.dp, 0.dp, cornerRadius, cornerRadius)
        else -> RoundedCornerShape(0.dp)
    }

    Surface(
        shape = shape,
        shadowElevation = 2.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .clickable { navController.navigate("family_detail/${family.id}") }  // add this
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.padding(8.dp, 16.dp)
        ) {
            AsyncImage(
                model = family.iconUrl,
                contentDescription = family.name,
                modifier = Modifier.padding(8.dp).size(32.dp)
            )
            Text(family.name, Modifier.weight(1f))
            Icon(
                imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                contentDescription = if (isPinned) "Unpin family" else "Pin family",
                tint = if (isPinned) Color(21, 101, 192) else Color.LightGray,
                modifier = Modifier.clickable { viewModel.togglePin(family.id) }
            )
        }
    }

}