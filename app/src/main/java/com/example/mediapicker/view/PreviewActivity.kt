package com.example.mediapicker.view

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mediapicker.R
import com.example.mediapicker.model.MediaType

class PreviewActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_URIS  = "extra_uris"
        const val EXTRA_TYPES = "extra_types"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preview)

        val uris  = intent.getStringArrayListExtra(EXTRA_URIS)  ?: return
        val types = intent.getStringArrayListExtra(EXTRA_TYPES) ?: return

        val items = uris.zip(types).map { (uri, type) ->
            Pair(Uri.parse(uri), MediaType.valueOf(type))
        }

        val tvCount: TextView = findViewById(R.id.tv_preview_count)
        tvCount.text = "${items.size} item(s) selected"

        val recycler: RecyclerView = findViewById(R.id.rv_preview)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = PreviewAdapter(items)

        val btnBack: View = findViewById(R.id.btn_back)
        btnBack.setOnClickListener { finish() }
    }

    // ---- inner adapter ----
    private class PreviewAdapter(
        private val items: List<Pair<Uri, MediaType>>
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        companion object {
            private const val TYPE_IMAGE = 0
            private const val TYPE_VIDEO = 1
        }

        override fun getItemViewType(position: Int) =
            if (items[position].second == MediaType.IMAGE) TYPE_IMAGE else TYPE_VIDEO

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return if (viewType == TYPE_IMAGE) {
                val v = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_preview_image, parent, false)
                ImageVH(v)
            } else {
                val v = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_preview_video, parent, false)
                VideoVH(v)
            }
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val (uri, _) = items[position]
            when (holder) {
                is ImageVH -> Glide.with(holder.imageView).load(uri).into(holder.imageView)
                is VideoVH -> {
                    holder.videoView.setVideoURI(uri)
                    holder.videoView.setOnPreparedListener { mp ->
                        mp.isLooping = false
                        holder.videoView.start()
                    }
                }
            }
        }

        class ImageVH(view: View) : RecyclerView.ViewHolder(view) {
            val imageView: ImageView = view.findViewById(R.id.iv_preview)
        }

        class VideoVH(view: View) : RecyclerView.ViewHolder(view) {
            val videoView: VideoView = view.findViewById(R.id.vv_preview)
        }
    }
}
