package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppGlobalConfig
import com.example.data.GeneratedImageRecord
import com.example.data.TrendingPhotoSlot
import com.example.data.UserProfile
import com.example.util.ImageUtils

import androidx.compose.foundation.shape.CircleShape

private data class QuickPhotoEditPreset(
    val label: String,
    val prompt: String
)

private data class BackgroundColorChip(
    val label: String,
    val color: Color,
    val prompt: String
)

private val SEVEN_BACKGROUND_COLORS = listOf(
    BackgroundColorChip(
        label = "Red",
        color = Color(0xFFEF4444),
        prompt = "Change only the background to a rich royal crimson red studio backdrop with cinematic rim lighting, keep the person natural and unchanged"
    ),
    BackgroundColorChip(
        label = "Blue",
        color = Color(0xFF3B82F6),
        prompt = "Change only the background to a deep electric royal blue studio backdrop with soft highlights, keep the person natural and unchanged"
    ),
    BackgroundColorChip(
        label = "Green",
        color = Color(0xFF10B981),
        prompt = "Change only the background to an emerald green neon gradient studio backdrop, keep the person natural and unchanged"
    ),
    BackgroundColorChip(
        label = "Gold",
        color = Color(0xFFF59E0B),
        prompt = "Change only the background to a warm golden yellow luxury studio backdrop with soft rim glow, keep the person natural and unchanged"
    ),
    BackgroundColorChip(
        label = "Purple",
        color = Color(0xFFA855F7),
        prompt = "Change only the background to a vibrant royal purple studio backdrop with clean lighting, keep the person natural and unchanged"
    ),
    BackgroundColorChip(
        label = "Black",
        color = Color(0xFF111827),
        prompt = "Change only the background to a sleek matte black luxury studio backdrop with dramatic rim light, keep the person natural and unchanged"
    ),
    BackgroundColorChip(
        label = "White",
        color = Color(0xFFF8FAFC),
        prompt = "Change only the background to a crisp pure white clean studio portrait backdrop, keep the person natural and unchanged"
    ),
    BackgroundColorChip(
        label = "7-Color Aura",
        color = Color(0xFFEC4899),
        prompt = "Change the background to a vivid 7-color rainbow neon prism studio backdrop blending red, orange, yellow, green, cyan, blue, and violet seamlessly behind the person"
    )
)

private val QUICK_PHOTO_EDIT_PRESETS = listOf(
    QuickPhotoEditPreset(
        label = "ताजमहल / आगरा बैकग्राउंड",
        prompt = "Change the background to the iconic Taj Mahal in Agra at golden sunrise with realistic natural lighting and shadows, keep the person unchanged"
    ),
    QuickPhotoEditPreset(
        label = "पेरिस Eiffel Tower",
        prompt = "Place the person in Paris with the Eiffel Tower clearly visible behind them at sunset, realistic DSLR travel photo"
    ),
    QuickPhotoEditPreset(
        label = "केदारनाथ / बर्फीले पहाड़",
        prompt = "Change the background to majestic snow-covered Himalayan mountains like Kedarnath valley with crisp daylight and clouds, photorealistic"
    ),
    QuickPhotoEditPreset(
        label = "दुबई / Burj Khalifa",
        prompt = "Change the background to luxury modern Dubai skyline and Burj Khalifa at golden hour sunset, realistic DSLR look"
    ),
    QuickPhotoEditPreset(
        label = "समुद्र / Beach Sunset",
        prompt = "Place the person on a tropical ocean beach at golden sunset with gentle waves and palm trees, photorealistic"
    ),
    QuickPhotoEditPreset(
        label = "पीछे Helicopter खड़ा करें",
        prompt = "Place a sleek luxury black helicopter parked on a helipad right behind the person with realistic sunlight, rotor shadows, and DSLR depth, keep face and outfit unchanged"
    ),
    QuickPhotoEditPreset(
        label = "ब्लैक थार / Luxury SUV",
        prompt = "Park a glossy black luxury SUV car right behind the person on a scenic open road with realistic sunlight and shadows, keep face and outfit unchanged"
    ),
    QuickPhotoEditPreset(
        label = "सुपरकार / Lamborghini",
        prompt = "Place a sleek luxury sports supercar parked beside the person on a modern city boulevard, photorealistic DSLR look"
    ),
    QuickPhotoEditPreset(
        label = "फाइटर जेट / एयरपोर्ट",
        prompt = "Place a supersonic fighter jet on an airport runway behind the person with dramatic sunset clouds, photorealistic"
    ),
    QuickPhotoEditPreset(
        label = "सुपरबाइक / Royal Bike",
        prompt = "Place a glossy black superbike motorcycle parked behind the person on an urban asphalt street, photorealistic"
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImageGenScreen(
    userProfile: UserProfile?,
    globalConfig: AppGlobalConfig,
    images: List<GeneratedImageRecord>,
    isGenerating: Boolean,
    todayDate: String,
    onGenerateImage: (prompt: String, aspectRatio: String, sourcePhotoUri: Uri?, sourceImageBase64: String?, backgroundPhotoUri: Uri?) -> Unit,
    onSaveToDevice: (GeneratedImageRecord) -> Unit,
    onShareToExternalApp: (GeneratedImageRecord) -> Unit = {},
    onDeleteImage: (String) -> Unit,
    onOpenPlans: () -> Unit,
    prefillPrompt: String? = null,
    onConsumePrefillPrompt: () -> Unit = {},
    prefillPhotoUri: Uri? = null,
    onConsumePrefillPhotoUri: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var promptText by rememberSaveable { mutableStateOf("") }
    var aspectRatio by rememberSaveable { mutableStateOf("1:1") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedGalleryBase64 by remember { mutableStateOf<String?>(null) }
    var selectedPhotoPreview by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var selectedBgUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBgPreview by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var showStudioColors by rememberSaveable { mutableStateOf(false) }
    var previewTrendingSlot by remember { mutableStateOf<TrendingPhotoSlot?>(null) }

    LaunchedEffect(prefillPrompt) {
        if (!prefillPrompt.isNullOrBlank()) {
            promptText = prefillPrompt
            onConsumePrefillPrompt()
        }
    }

    LaunchedEffect(prefillPhotoUri) {
        if (prefillPhotoUri != null) {
            selectedPhotoUri = prefillPhotoUri
            selectedGalleryBase64 = null
            onConsumePrefillPhotoUri()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            selectedGalleryBase64 = null
        }
    }

    val bgPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedBgUri = uri
        }
    }

    LaunchedEffect(selectedPhotoUri, selectedGalleryBase64) {
        selectedPhotoPreview = when {
            selectedPhotoUri != null -> ImageUtils.decodeUriToScaledBitmap(context, selectedPhotoUri!!, maxDim = 320)
            !selectedGalleryBase64.isNullOrBlank() -> ImageUtils.decodeBase64ToBitmap(selectedGalleryBase64!!)
            else -> null
        }
    }

    LaunchedEffect(selectedBgUri) {
        selectedBgPreview = if (selectedBgUri != null) {
            ImageUtils.decodeUriToScaledBitmap(context, selectedBgUri!!, maxDim = 320)
        } else {
            null
        }
    }

    val isPhotoEditActive = selectedPhotoUri != null || !selectedGalleryBase64.isNullOrBlank() || selectedBgUri != null
    val isUnlimited = globalConfig.globalUnlimitedMode || userProfile?.unlimitedAccess == true
    val activePlanId = if (userProfile?.isProActive() == true) userProfile.planId else "free"
    val limit = globalConfig.dailyLimitForPlan(activePlanId)
    val used = if (userProfile?.lastImageDate == todayDate) userProfile.imagesUsedToday.toInt() else 0
    val trendingSlots = remember(globalConfig) { globalConfig.trendingSlots() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AI Image & Photo Editor", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (isUnlimited) {
                            "Today's quota: Unlimited Access (${if (globalConfig.globalUnlimitedMode) "Global Unlimited" else "Unlimited VIP"})"
                        } else {
                            "Today's quota: $used / $limit images (${userProfile?.planDisplayName() ?: "Free Tier"})"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isUnlimited) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onOpenPlans) {
                    Text("Upgrade")
                }
            }
        }

        // Trending 4-Box Showcase (Managed Exclusively by Owner Admin)
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Trending Showcase",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Featured creations curated by Shree Ji AI",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        trendingSlots.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { slot ->
                                    TrendingReadOnlyBox(
                                        slot = slot,
                                        onClick = {
                                            if (slot.imageBase64.isNotBlank()) {
                                                previewTrendingSlot = slot
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Photo Edit Uploader + Prompt Studio
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isPhotoEditActive) 1.5.dp else 1.dp,
                    color = if (isPhotoEditActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (!globalConfig.imageGenEnabled) {
                        Text(
                            text = "AI Image Generation is currently paused by the administrator.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        // Reference Photo Picker Bar (Optional for editing any existing photo)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (selectedPhotoPreview != null) {
                                    Image(
                                        bitmap = selectedPhotoPreview!!.asImageBitmap(),
                                        contentDescription = "Selected photo to edit",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddPhotoAlternate,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (selectedPhotoUri != null || !selectedGalleryBase64.isNullOrBlank()) {
                                            "Main Photo Selected ✓"
                                        } else {
                                            "Edit Any Photo in the World"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "अपनी कोई भी फोटो चुनें और उसमें दुनिया की कोई भी जगह, गाड़ी, हेलीकॉप्टर, कपड़े या बैकग्राउंड लगवाएं!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (selectedPhotoUri != null || !selectedGalleryBase64.isNullOrBlank()) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        TextButton(
                                            onClick = {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                        ) {
                                            Text("Change")
                                        }
                                        TextButton(
                                            onClick = {
                                                selectedPhotoUri = null
                                                selectedGalleryBase64 = null
                                                selectedPhotoPreview = null
                                            }
                                        ) {
                                            Text("Clear", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier.testTag("pick_photo_to_edit_button"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Pick Photo")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Optional 2nd Photo Picker: Pick ANY Place / Scenery Photo from Gallery as Background!
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (selectedBgPreview != null) {
                                    Image(
                                        bitmap = selectedBgPreview!!.asImageBitmap(),
                                        contentDescription = "Selected background photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Landscape,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (selectedBgUri != null) {
                                            "Custom Background Photo Selected ✓"
                                        } else {
                                            "Custom Place / Background Photo (Optional)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "गैलरी से किसी भी जगह, शहर या गाड़ी की फोटो चुनें — आपकी फोटो उसी बैकग्राउंड में लग जाएगी!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (selectedBgUri != null) {
                                    TextButton(
                                        onClick = {
                                            selectedBgUri = null
                                            selectedBgPreview = null
                                        }
                                    ) {
                                        Text("Clear", color = MaterialTheme.colorScheme.error)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            bgPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier.testTag("pick_custom_bg_button"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Pick BG")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = promptText,
                            onValueChange = { promptText = it },
                            label = {
                                Text(
                                    if (isPhotoEditActive) {
                                        "Write ANYTHING in the world to edit or add"
                                    } else {
                                        "Write ANYTHING in the world to create"
                                    }
                                )
                            },
                            placeholder = {
                                Text(
                                    if (isPhotoEditActive) {
                                        "कुछ भी लिखें: जैसे 'पेरिस Eiffel Tower के सामने खड़ा कर दो', 'पीछे हेलीकॉप्टर या थार लगा दो', 'नए कपड़े पहना दो'..."
                                    } else {
                                        "कुछ भी लिखें: जैसे 'ताजमहल के सामने मेरी फोटो', 'दुबई नाइट व्यू', 'हेलीकॉप्टर और लैंबॉर्गिनी'..."
                                    }
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("image_prompt_input"),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "World Places, Vehicles & Scene Ideas (Or Write Anything Above):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QUICK_PHOTO_EDIT_PRESETS.forEach { preset ->
                                FilterChip(
                                    selected = promptText == preset.prompt,
                                    onClick = { promptText = preset.prompt },
                                    label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                            FilterChip(
                                selected = showStudioColors,
                                onClick = { showStudioColors = !showStudioColors },
                                label = {
                                    Text(
                                        if (showStudioColors) "Hide Studio Colors" else "+ Studio Colors",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }

                        if (showStudioColors) {
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SEVEN_BACKGROUND_COLORS.forEach { bgColor ->
                                    FilterChip(
                                        selected = promptText == bgColor.prompt,
                                        onClick = { promptText = bgColor.prompt },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(bgColor.color)
                                            )
                                        },
                                        label = { Text(bgColor.label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("1:1", "16:9", "9:16").forEach { ratio ->
                                    FilterChip(
                                        selected = aspectRatio == ratio,
                                        onClick = { aspectRatio = ratio },
                                        label = { Text(ratio) }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    val effectivePrompt = promptText.trim().ifBlank {
                                        if (selectedBgUri != null) {
                                            "Place the person naturally into the selected background photo with realistic lighting and shadows"
                                        } else ""
                                    }
                                    val uri = selectedPhotoUri
                                    val b64 = selectedGalleryBase64
                                    val bgUri = selectedBgUri
                                    promptText = ""
                                    onGenerateImage(effectivePrompt, aspectRatio, uri, b64, bgUri)
                                },
                                enabled = (promptText.isNotBlank() || selectedBgUri != null) && !isGenerating,
                                modifier = Modifier.testTag("generate_image_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    when {
                                        isGenerating -> "Creating..."
                                        isPhotoEditActive -> "Edit Photo"
                                        else -> "Generate"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isGenerating) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isPhotoEditActive) {
                                "Editing your photo & blending background (30–60s)..."
                            } else {
                                "Synthesizing high-resolution image (30–60s)..."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (images.isEmpty() && !isGenerating) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No generated images yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Pick your own photo to add a car or change its background, or describe any new scene above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(images, key = { it.id }) { record ->
                val bmp = remember(record.imageBase64) {
                    ImageUtils.decodeBase64ToBitmap(record.imageBase64)
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = record.prompt,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Preview unavailable", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = record.prompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                maxLines = 2
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        selectedPhotoUri = null
                                        selectedGalleryBase64 = record.imageBase64
                                        if (promptText.isBlank()) {
                                            promptText = QUICK_PHOTO_EDIT_PRESETS.first().prompt
                                        }
                                    }
                                ) {
                                    Icon(Icons.Outlined.AutoFixHigh, contentDescription = "Edit This Image")
                                }
                                IconButton(onClick = { onShareToExternalApp(record) }) {
                                    Icon(Icons.Outlined.Share, contentDescription = "Send to Video / External App")
                                }
                                IconButton(onClick = { onSaveToDevice(record) }) {
                                    Icon(Icons.Outlined.Download, contentDescription = "Save to Gallery")
                                }
                                IconButton(onClick = { onDeleteImage(record.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete Image")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (previewTrendingSlot != null) {
        val slot = previewTrendingSlot!!
        val bmp = remember(slot.imageBase64) { ImageUtils.decodeBase64ToBitmap(slot.imageBase64) }
        Dialog(
            onDismissRequest = { previewTrendingSlot = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = slot.title.ifBlank { "Trending Showcase #${slot.index}" },
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(onClick = { previewTrendingSlot = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close Preview")
                        }
                    }
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = slot.title.ifBlank { "Trending Image" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            selectedPhotoUri = null
                            selectedGalleryBase64 = slot.imageBase64
                            if (promptText.isBlank()) {
                                promptText = slot.title.ifBlank {
                                    "Transform this photo into a cinematic ultra-realistic scene with any vehicle or background I want"
                                }
                            }
                            previewTrendingSlot = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Photo (Any Place / Object / Style)")
                    }
                    if (slot.title.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                promptText = slot.title
                                previewTrendingSlot = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Copy Style Prompt Only")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrendingReadOnlyBox(
    slot: TrendingPhotoSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bmp = remember(slot.imageBase64) { ImageUtils.decodeBase64ToBitmap(slot.imageBase64) }
    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .then(if (bmp != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag("trending_showcase_box_${slot.index}"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = slot.title.ifBlank { "Trending Showcase ${slot.index}" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (slot.title.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                )
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = slot.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Trending #${slot.index}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
