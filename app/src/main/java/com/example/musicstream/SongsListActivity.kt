package com.example.musicstream

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.musicstream.adapter.SongsListAdapter
import com.example.musicstream.databinding.ActivitySongsListBinding
import com.example.musicstream.models.CategoryModel
import com.example.musicstream.models.SongModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects

class SongsListActivity : AppCompatActivity() {

    companion object {
        var category : CategoryModel? = null
    }

    lateinit var binding : ActivitySongsListBinding
    lateinit var songsListAdapter: SongsListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySongsListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val searchTerm = intent.getStringExtra("searchTerm")
        if(searchTerm!=null && searchTerm.isNotEmpty()){
            //tim kiem
            binding.nameTextView.text = "Search results for \"$searchTerm\""
            binding.coverImageView.visibility = View.GONE
            searchSongs(searchTerm)
        }else{
            //Category mode
            category?.let {
                binding.nameTextView.text = it.name
                Glide.with(binding.coverImageView).load(it.coverUrl)
                    .apply(RequestOptions().transform(RoundedCorners(32)))
                    .into(binding.coverImageView)
                getSongsFromIds(it.songs)
            }
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

    }
//lay danh sach bai hat
    fun getSongsFromIds(songIdList: List<String>) {
        if (songIdList.isEmpty()) {
            return
        }
        FirebaseFirestore.getInstance().collection("songs")
            .whereIn("id", songIdList)
            .get()
            .addOnSuccessListener {querySnapshot ->
                val songList = querySnapshot.toObjects<SongModel>()
                val sortedSongList = songIdList.mapNotNull { id ->
                    songList.find { it.id == id }
                }
                setupSongsListRecyclerView(sortedSongList)
            }
    }


    fun setupSongsListRecyclerView(songList: List<SongModel>){
        songsListAdapter = SongsListAdapter(songList)
        binding.songsListRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.songsListRecyclerView.adapter = songsListAdapter
    }

    //tim kiem
    fun searchSongs(searchTerm: String){
        FirebaseFirestore.getInstance().collection("songs")
            .whereGreaterThanOrEqualTo("title",searchTerm)
            .whereLessThanOrEqualTo("title", searchTerm + "\uf8ff")
            .get()
            .addOnSuccessListener {
                val songList = it.toObjects(SongModel::class.java)
                if(songList.isEmpty()){
                    binding.nameTextView.text = "No songs found for \"$searchTerm\""
                }else{
                    binding.nameTextView.text = "Found " + songList.size + " songs for \"$searchTerm\""
                }
                setupSongsListRecyclerView(songList)
            }
    }
}