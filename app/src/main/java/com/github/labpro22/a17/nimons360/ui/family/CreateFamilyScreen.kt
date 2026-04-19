package com.github.labpro22.a17.nimons360.ui.family

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidViewBinding
import androidx.navigation.NavController
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient
import com.github.labpro22.a17.nimons360.data.remote.model.CreateFamilyRequest
import com.github.labpro22.a17.nimons360.data.remote.model.ErrorResponse
import com.github.labpro22.a17.nimons360.databinding.FragmentCreateFamilyBinding
import kotlinx.coroutines.launch
import coil.load
import com.github.labpro22.a17.nimons360.data.remote.HttpProvider
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.platform.LocalDensity

@Composable
fun CreateFamilyScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var selectedIconUrl by remember { mutableStateOf<String?>(null) }

    // List of 8 URL Icon
    val iconUrls = listOf(
        "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_2.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_3.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_4.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_5.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_6.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_7.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_8.png"
    )

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val statusBarHeightPx = with(LocalDensity.current) { statusBarHeight.roundToPx() }

    Box(modifier = Modifier.fillMaxSize()) {
        // View binding fragment_create_family.xml
        AndroidViewBinding(FragmentCreateFamilyBinding::inflate) {

            val extraPaddingPx = (26 * btnCancel.resources.displayMetrics.density).toInt()
            val params = btnCancel.layoutParams as android.view.ViewGroup.MarginLayoutParams
            params.topMargin = statusBarHeightPx + extraPaddingPx
            btnCancel.layoutParams = params

            // Adapter Grid RecyclerView
            val adapter = FamilyIconAdapter(iconUrls) { clickedUrl ->
                selectedIconUrl = clickedUrl

                // imageView preview
                ivSelectedIconPreview.load(clickedUrl) {
                    crossfade(true)
                }
            }
            rvIcons.adapter = adapter

            etFamilyName.isEnabled = !isLoading
            btnCreate.isEnabled = !isLoading

            // Cancel button
            btnCancel.setOnClickListener {
                navController.popBackStack()
            }

            // Create button
            btnCreate.setOnClickListener { view ->
                val context = view.context
                val familyName = etFamilyName.text.toString().trim()

                if (familyName.isEmpty()) {
                    tilFamilyName.error = "Family name cannot be empty"
                    return@setOnClickListener
                } else {
                    tilFamilyName.error = null
                }

                if (selectedIconUrl == null) {
                    Toast.makeText(context, "Please choose an icon", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Send request to server
                isLoading = true
                scope.launch {
                    try {
                        val request = CreateFamilyRequest(familyName, selectedIconUrl!!)

                        val response = RetrofitClient.getInstance().createFamily(request)
                        Toast.makeText(context, "Family Created!", Toast.LENGTH_SHORT).show()

                        // Go to family details page
                        val newFamilyId = response.data.id
                        navController.navigate("family_detail/$newFamilyId") {
                            // Pop create family page so it cant go back
                            popUpTo("create_family") { inclusive = true }
                        }
                    } catch (e: retrofit2.HttpException) {
                        isLoading = false
                        val errorJson = e.response()?.errorBody()?.string()
                        val errorMessage = try {
                            val errorBody = HttpProvider.json.decodeFromString<ErrorResponse>(errorJson!!)
                            errorBody.error.message
                        } catch (_: Exception) {
                            "Failed to create family"
                        }
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                    } catch (_: Exception) {
                        isLoading = false
                        Toast.makeText(context, "Network error. Check connection.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}