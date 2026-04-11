package com.github.labpro22.a17.nimons360.ui.families

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.labpro22.a17.nimons360.ui.components.SearchBar
import com.github.labpro22.a17.nimons360.ui.components.ToggleButton

import androidx.compose.ui.tooling.preview.Preview
import com.github.labpro22.a17.nimons360.R

@Preview(showBackground=true, backgroundColor = 0xffffff)
@Composable
fun Preview() {
    FamiliesScreen()
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FamiliesScreen() {
    var searchFamilyQuery by remember { mutableStateOf("") }
    var filterMyFamilies by remember { mutableStateOf(false) }
    val testPinned = listOf("Maulana Family", "Study Group")
    val testFamilies = listOf("Camping Trip", "Neighborhood Watch", "ITB 2022 Batch", "Family2", "Family3", "Family7", "Family8", "Family100", "Super Family", "Spy Family 100")

    Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 0.dp)) {
        SearchBar(
            searchFamilyQuery,
            { searchFamilyQuery = it },
            hint = "Search families...",
            backgroundColor = Color(236, 230, 240)
        )
        Row {
            ToggleButton("All", isSelected = !filterMyFamilies, onClick = { filterMyFamilies = false })
            Spacer(modifier = Modifier.width(8.dp))
            ToggleButton("My Families", isSelected = filterMyFamilies, onClick = { filterMyFamilies = true })
        }
        LazyColumn {
            familyItemGroup(
                headerTitle = "PINNED",
                families = testPinned,
                isPinned = true
            )
            familyItemGroup(
                headerTitle = "ALL FAMILIES",
                families = testFamilies,
                isPinned = false
            )
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
fun FamilyItem(familyName: String, isPinned: Boolean, isFirst: Boolean, isLast: Boolean, modifier: Modifier = Modifier) {
    val painter = painterResource(R.drawable.family_icon_1)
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
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.padding(8.dp, 16.dp)
        ) {
            Image(painter, contentDescription = null, modifier = Modifier.padding(8.dp).size(24.dp))
            Text(familyName, Modifier.weight(1f))
            Icon(
                imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                contentDescription = if (isPinned) "Unpin family" else "Pin family",
                tint = if (isPinned) Color(21, 101, 192) else Color.LightGray
            )
        }
    }

}

@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.familyItemGroup(
    headerTitle: String,
    families: List<String>,
    isPinned: Boolean
) {
    item { Spacer(modifier = Modifier.height(8.dp)) }
    item { Text(headerTitle, color = Color.DarkGray) }
    item { Spacer(modifier = Modifier.height(8.dp)) }
    itemsIndexed(families) { index, familyName ->
        val isFirst = index == 0
        val isLast = index == families.lastIndex

        FamilyItem(familyName, isPinned, isFirst, isLast)
        if (!isLast) {
            HorizontalDivider(
                thickness = 1.dp,
                color = Color.LightGray
            )
        }
    }
}