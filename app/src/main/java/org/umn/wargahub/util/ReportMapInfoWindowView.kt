package org.umn.wargahub.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionContext
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import org.maplibre.android.annotations.Marker
import org.maplibre.android.maps.MapLibreMap

internal fun createReportMapInfoWindowView(
    context: Context,
    map: MapLibreMap,
    marker: Marker,
    compositionContext: CompositionContext,
    lifecycleOwner: LifecycleOwner,
    savedStateOwner: SavedStateRegistryOwner,
    content: @Composable () -> Unit
): View {
    val panelWidthPx =
        (280 * context.resources.displayMetrics.density).toInt()

    val composeView = ComposeView(context).apply {
        setViewTreeLifecycleOwner(lifecycleOwner)
        setViewTreeSavedStateRegistryOwner(savedStateOwner)
        setParentCompositionContext(compositionContext)

        setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnDetachedFromWindow
        )

        setContent(content)

    }

    val container = object : FrameLayout(context) {
        private var markerOffsetX: Float? = null
        private var markerOffsetY: Float? = null

        override fun setX(value: Float) {
            val point = map.projection.toScreenLocation(marker.position)

            if (markerOffsetX == null) {
                markerOffsetX =
                    value - point.x + measuredWidth / 2f
            }

            super.setX(
                point.x - measuredWidth / 2f +
                        (markerOffsetX ?: 0f)
            )
        }

        override fun setY(value: Float) {
            val point = map.projection.toScreenLocation(marker.position)

            if (markerOffsetY == null) {
                markerOffsetY =
                    value - point.y + measuredHeight
            }

            super.setY(
                point.y - measuredHeight +
                        (markerOffsetY ?: 0f)
            )
        }

        override fun onLayout(
            changed: Boolean,
            left: Int,
            top: Int,
            right: Int,
            bottom: Int
        ) {
            super.onLayout(changed, left, top, right, bottom)

            val offsetX = markerOffsetX
            val offsetY = markerOffsetY

            if (offsetX != null && offsetY != null) {
                val point =
                    map.projection.toScreenLocation(marker.position)

                super.setX(point.x - measuredWidth / 2f + offsetX)
                super.setY(point.y - measuredHeight + offsetY)
            }
        }
    }

    container.addView(
        composeView,
        FrameLayout.LayoutParams(
            panelWidthPx,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
    )

    return container
}

internal fun openReportInGoogleMaps(context: Context, latitude: Double, longitude: Double) {
    val uri = Uri.parse("https://www.google.com/maps/search/").buildUpon()
        .appendQueryParameter("api", "1")
        .appendQueryParameter("query", "$latitude,$longitude")
        .build()
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Aplikasi untuk membuka peta tidak tersedia.", Toast.LENGTH_SHORT).show()
    }
}
