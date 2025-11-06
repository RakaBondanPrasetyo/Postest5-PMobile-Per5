package com.raka.postest5

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FeedAdapter(private val postList: List<Feed>, private val onMenuClick: (Int) -> Unit) :
    RecyclerView.Adapter<FeedAdapter.PostViewHolder>() {

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val profileImage: ImageView = itemView.findViewById(R.id.imageProfileFeed)
        val username: TextView = itemView.findViewById(R.id.textUsernamePost)
        val postImage: ImageView = itemView.findViewById(R.id.imagePost)
        val caption: TextView = itemView.findViewById(R.id.textCaption)
        val btnMenu: ImageView = itemView.findViewById(R.id.btnMenu)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_feed, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val feed = postList[position]
        holder.profileImage.setImageResource(feed.profileImage)
        holder.username.text = feed.username
        when (feed.postImage) {
            is Int -> holder.postImage.setImageResource(feed.postImage)
        }
        holder.btnMenu.setOnClickListener {
            onMenuClick(position)
        }
    }



    override fun getItemCount(): Int = postList.size
}
