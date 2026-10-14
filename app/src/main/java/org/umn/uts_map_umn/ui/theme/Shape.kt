package org.umn.uts_map_umn.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),   // badge, label kecil
    small = RoundedCornerShape(8.dp),        // thumbnail, image clip
    medium = RoundedCornerShape(10.dp),      // text field, input, GPS button
    large = RoundedCornerShape(16.dp),       // card, banner, votes badge
    extraLarge = RoundedCornerShape(20.dp),  // chip, tag, pill button
)

// Shape tambahan — tidak masuk slot Material3
val PillShape = RoundedCornerShape(50)       // tombol submit / fully rounded button
val GalleryShape = RoundedCornerShape(12.dp) // preview box kamera
