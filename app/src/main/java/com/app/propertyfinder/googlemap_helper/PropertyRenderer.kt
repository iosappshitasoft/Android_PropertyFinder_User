package com.app.propertyfinder.googlemap_helper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import androidx.core.content.ContextCompat
import com.app.propertyfinder.R
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.MarkerOptions
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer
import androidx.core.graphics.createBitmap
import com.google.maps.android.clustering.Cluster

class PropertyRenderer(private val context: Context, map: GoogleMap,
    clusterManager: ClusterManager<PropertyClusterItem>
) : DefaultClusterRenderer<PropertyClusterItem>(context, map, clusterManager) {

    // Built on the main thread when the map is created. Reusing it avoids
    // creating the pin bitmap from the cluster renderer's background thread.
    private val itemIcon = bitmapDescriptorFromVector(context, R.drawable.ic_map_marker, 100, 130)

    override fun onBeforeClusterItemRendered(item: PropertyClusterItem, markerOptions: MarkerOptions) {
        markerOptions.icon(itemIcon).title(item.title)
    }

    override fun onBeforeClusterRendered(cluster: Cluster<PropertyClusterItem>, markerOptions: MarkerOptions) {
        markerOptions.icon(clusterIcon(formatClusterCount(cluster.size)))
    }

    private fun clusterIcon(text: String): BitmapDescriptor {
        val size = 128
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, R.color.splash_primary)
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, fill)
        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 42f
            typeface = Typeface.DEFAULT_BOLD
        }
        val baseline = size / 2f - (label.descent() + label.ascent()) / 2f
        canvas.drawText(text, size / 2f, baseline, label)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    override fun shouldRenderAsCluster(cluster: Cluster<PropertyClusterItem>): Boolean {
        return cluster.size > 1
    }
    override fun getColor(clusterSize: Int): Int {
        return ContextCompat.getColor(context, R.color.splash_primary)
    }
    override fun getClusterTextAppearance(clusterSize: Int): Int {
        return 0
    }
}

fun bitmapDescriptorFromVector(context: Context, vectorResId: Int, width: Int, height: Int): BitmapDescriptor {

    val drawable = ContextCompat.getDrawable(context, vectorResId)!!
    drawable.setBounds(0, 0, width, height)

    val bitmap = createBitmap(width, height)

    val canvas = Canvas(bitmap)
    drawable.draw(canvas)

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

fun createBitmapFromView(view: View): Bitmap {

    view.measure(
        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
    )

    view.layout(0, 0, view.measuredWidth, view.measuredHeight)
    val bitmap = createBitmap(view.measuredWidth, view.measuredHeight)
    val canvas = Canvas(bitmap)
    view.draw(canvas)

    return bitmap
}

fun formatClusterCount1(count: Int): String {

    return when {
        count < 10 -> count.toString()

        count < 100 -> "${count}+"

        count < 1_000 -> "${count}+"

        count < 10_000 -> {
            val value = count / 1000.0
            if (value % 1 == 0.0)
                "${value.toInt()}k+"
            else
                String.format("%.1fk+", value)
        }

        count < 100_000 -> {
            val value = count / 1000.0
            String.format("%.1fk+", value)
        }

        else -> {
            val value = count / 1000.0
            String.format("%.1fk+", value)
        }
    }
}

fun formatClusterCount(count: Int): String {
    return when {
        count < 1_000 -> "${count}+"

        count < 1_000_000 -> {
            val value = count / 1000.0
            if (value % 1 == 0.0)
                "${value.toInt()}k+"
            else
                String.format("%.1fk+", value)
        }

        else -> {
            val value = count / 1_000_000.0
            if (value % 1 == 0.0)
                "${value.toInt()}M+"
            else
                String.format("%.1fM+", value)
        }
    }
}