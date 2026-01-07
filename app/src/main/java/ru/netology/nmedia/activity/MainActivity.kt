package ru.netology.nmedia.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.registerForActivityResult
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintSet.GONE
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ru.netology.nmedia.viewmodel.PostViewMode
import ru.netology.nmedia.R
import ru.netology.nmedia.adapter.OnIteractorListener
import ru.netology.nmedia.adapter.PostAdapter
import ru.netology.nmedia.databinding.ActivityMainBinding
import ru.netology.nmedia.dto.Post
import androidx.activity.result.launch
import androidx.core.net.toUri

class MainActivity : AppCompatActivity() {

    private val viewModel: PostViewMode by viewModels()

    val newPostLauncher = registerForActivityResult(NewPostContract) { result ->
        result ?: return@registerForActivityResult
        viewModel.changeContent(result)
        viewModel.save()
    }

    val editPostLauncher = registerForActivityResult(EditPostContract) { result ->
        if (result==null) {
            viewModel.cancel()
            return@registerForActivityResult
        }
        viewModel.changeContent(result)
        viewModel.save()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = PostAdapter(
            object : OnIteractorListener {
                override fun onLike(post: Post) {
                    viewModel.like(post.id)
                }

                override fun onShare(post: Post) {
                    viewModel.repost(post.id)
                    val intent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, post.content)
                        type = "text/plain"
                    }
                    // Если использовать чузер по дефолту, то можно startActivity(intent) и следующие 2 строчки не нужны
                    val intent2 = Intent.createChooser(intent, getString(R.string.chooser_share_post))  // переопределяем внешний вид Чузера, это необязательно
                    startActivity(intent2)
                }

                override fun onRemove(post: Post) {
                    viewModel.removeById(post.id)
                }

                override fun onEdit(post: Post) {
                    viewModel.edit(post)
                    editPostLauncher.launch(post.content)
                }

                override fun onCancel() {
                    viewModel.cancel()
                }

                override fun onVideo(post: Post) {
                    if (!post.video.isNullOrBlank()) {
                        viewModel.video(post)
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            post.video.toUri()
                        )
                        startActivity(intent)
                    }
                }

            }
//            onItemLikeListener = { post ->
//                viewModel.like(post.id)
//            },
//            onItemShareListener = { post ->
//                viewModel.repost(post.id)
//            },
//            onItemRemoveListener = { post ->
//                viewModel.removeById(post.id)
//            }
        )

        binding.list.adapter = adapter

        viewModel.data.observe(this) { posts ->
            val isNew = posts.size != adapter.itemCount
            adapter.submitList(posts)
            {
                if (isNew) {
                    binding.list.smoothScrollToPosition(0)
                }
            }
        }

        binding.add.setOnClickListener {
            newPostLauncher.launch()
        }

//        viewModel.edited.observe(this) { post ->
//            if (post.id != 0) {
//                with(binding.content) {
//                    requestFocus()
//                    setText(post.content)
//                }
//                binding.cancel.visibility = View.VISIBLE // включаем эконку отмены
//            }
//        }

//        with(binding) {
//            save.setOnClickListener {
//                if (content.text.isNullOrBlank()) {
//                    Toast.makeText(
//                        this@MainActivity,
//                        R.string.error_empty_content,
//                        Toast.LENGTH_LONG
//                    ).show()
//                    return@setOnClickListener
//                }
//                viewModel.changeContent(content.text.toString())
//                viewModel.save()
//                content.setText("")
//                content.clearFocus()
//                AndroidUtils.hideKeyboard(it)
//                cancel.visibility = View.GONE // выключаем эконку отмены
//            }
//            cancel.setOnClickListener {
//                viewModel.cancel()
//                content.setText("")
//                content.clearFocus()
//                AndroidUtils.hideKeyboard(it)
//                cancel.visibility = View.GONE // выключаем эконку отмены
//            }
//        }


    }

}


//==========================================================

object AndroidUtils {
    fun hideKeyboard(view: View) {
        val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }
}

