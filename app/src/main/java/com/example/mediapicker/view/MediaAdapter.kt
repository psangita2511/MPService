package com.example.mediapicker.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mediapicker.R
import com.example.mediapicker.model.MediaItem
import com.example.mediapicker.model.MediaType
import java.util.concurrent.TimeUnit

class MediaAdapter(
    private val onItemClick: (MediaItem) -> Unit,
    private val isSelected: (MediaItem) -> Boolean
) : ListAdapter<MediaItem, MediaAdapter.MediaViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<MediaItem>() {
            override fun areItemsTheSame(a: MediaItem, b: MediaItem) = a.id == b.id
            override fun areContentsTheSame(a: MediaItem, b: MediaItem) = a == b
        }
    }

    inner class MediaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val thumbnail: ImageView = view.findViewById(R.id.iv_thumbnail)
        val overlay:   View      = view.findViewById(R.id.view_selected_overlay)
        val checkIcon: ImageView = view.findViewById(R.id.iv_check)
        val duration:  TextView  = view.findViewById(R.id.tv_duration)
        val videoIcon: ImageView = view.findViewById(R.id.iv_video_icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MediaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_media, parent, false)
        return MediaViewHolder(view)
    }

    override fun onBindViewHolder(holder: MediaViewHolder, position: Int) {
        val item = getItem(position)
        val selected = isSelected(item)

        Glide.with(holder.thumbnail.context)
            .load(item.uri)
            .centerCrop()
            .placeholder(R.drawable.bg_media_placeholder)
            .into(holder.thumbnail)

        holder.overlay.visibility  = if (selected) View.VISIBLE else View.GONE
        holder.checkIcon.visibility = if (selected) View.VISIBLE else View.GONE

        if (item.type == MediaType.VIDEO) {
            holder.videoIcon.visibility = View.VISIBLE
            holder.duration.visibility  = View.VISIBLE
            holder.duration.text        = item.duration?.let { formatDuration(it) } ?: ""
        } else {
            holder.videoIcon.visibility = View.GONE
            holder.duration.visibility  = View.GONE
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    private fun formatDuration(ms: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(ms)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
        return "%d:%02d".format(minutes, seconds)
    }
}
