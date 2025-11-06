package com.raka.postest5

import android.net.Uri
import android.view.View
import android.widget.TextView
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.raka.postest5.databinding.ActivityMainBinding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton


class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private lateinit var storyRecyclerView: RecyclerView
    private lateinit var feedRecyclerView: RecyclerView
    private lateinit var storyAdapter: StoryAdapter
    private lateinit var feedAdapter: FeedAdapter
    private val postList = mutableListOf<Feed>()
    private var selectedImageUri: Uri? = null
    private lateinit var dialogImagePreview: ImageView

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            dialogImagePreview.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        storyRecyclerView = findViewById(R.id.recyclerStory)
        feedRecyclerView = findViewById(R.id.recyclerFeed)

        val fab = findViewById<FloatingActionButton>(R.id.ic_add)

        setupStoryRecyclerView()
        setupFeedRecyclerView()

        fab.setOnClickListener {
            showAddPostDialog()
        }
    }


    private fun setupStoryRecyclerView() {
        val storyList = listOf(
            Story("Tarno", R.drawable.profile1),
            Story("Sutrisna", R.drawable.profile2),
            Story("Krisno", R.drawable.profile3),
            Story("Rizal", R.drawable.profile4),
            Story("Jarot", R.drawable.profile5),
        )

        storyAdapter = StoryAdapter(storyList)
        storyRecyclerView.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false
        )
        storyRecyclerView.adapter = storyAdapter
    }

    private fun showEditPostDialog(position: Int) {
        val feed = postList[position]
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_post, null)
        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .create()

        val tvTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val etCaption = view.findViewById<EditText>(R.id.etCaption)
        dialogImagePreview = view.findViewById<ImageView>(R.id.imgPreview)
        val btnAddImage = view.findViewById<Button>(R.id.btnAddImage)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)

        // Isi data yang sudah ada
        tvTitle.text = "Edit Post"
        etUsername.setText(feed.username)
        etCaption.setText(feed.caption)

        // Tampilkan gambar yang ada
        when (feed.postImage) {
            is Int -> dialogImagePreview.setImageResource(feed.postImage)
        }
        selectedImageUri = feed.postImage as? Uri

        btnDelete.visibility = View.VISIBLE
        btnSave.text = "Update"

        btnAddImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        btnSave.setOnClickListener {
            val username = etUsername.text.toString()
            val caption = etCaption.text.toString()

            if (username.isNotEmpty() && caption.isNotEmpty()) {
                val newImage = selectedImageUri ?: feed.postImage
                postList[position] = Feed(username, feed.profileImage, newImage, caption)
                feedAdapter.notifyItemChanged(position)
                dialog.dismiss()
            }
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Post")
                .setMessage("Yakin ingin menghapus post ini?")
                .setPositiveButton("Hapus") { _, _ ->
                    postList.removeAt(position)
                    feedAdapter.notifyItemRemoved(position)
                    dialog.dismiss()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        dialog.show()
    }

    private fun setupFeedRecyclerView() {
        postList.addAll(
            listOf(
                Feed("Tarno", R.drawable.profile1, R.drawable.image1, "Liburan ke pantai"),
                Feed("Sutrisna", R.drawable.profile2, R.drawable.image2, "Hari hari"),
                Feed("Krisno", R.drawable.profile3, R.drawable.image3, "prak pmob"),
                Feed("Rizal", R.drawable.profile4, R.drawable.image4, "..........")
            )
        )

        feedAdapter = FeedAdapter(postList) { position ->
            showEditPostDialog(position)
        }
        feedRecyclerView.layoutManager = LinearLayoutManager(this)
        feedRecyclerView.adapter = feedAdapter
    }
    private fun showAddPostDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_post, null)
        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .create()

        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val etCaption = view.findViewById<EditText>(R.id.etCaption)
        val imgPreview = view.findViewById<ImageView>(R.id.imgPreview)
        val btnSave = view.findViewById<Button>(R.id.btnSave)


        btnSave.setOnClickListener {
            val username = etUsername.text.toString()
            val caption = etCaption.text.toString()
            if (username.isNotEmpty() && caption.isNotEmpty()) {
                postList.add(0, Feed(username, R.drawable.profile1, R.drawable.image1, caption))
                feedAdapter.notifyItemInserted(0)
                feedRecyclerView.scrollToPosition(0)
                dialog.dismiss()
            }
        }

        dialog.show()
    }
}