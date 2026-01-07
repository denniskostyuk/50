package ru.netology.nmedia.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContract
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ru.netology.nmedia.R
import ru.netology.nmedia.databinding.ActivityNewPostBinding

class NewPostActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val binding = ActivityNewPostBinding.inflate(layoutInflater)

        setContentView(binding.root)

        val content = intent.getStringExtra("content_key")
        if (content != null) {
            binding.content.setText(content)
            binding.content.setSelection(content.length) // курсор в конец
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.add.setOnClickListener {
            val text = binding.content.text.toString()
            if (text.isBlank()) {
                setResult(RESULT_CANCELED)
            } else {
                val intent = Intent().apply {
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                setResult(RESULT_OK, intent)
            }
            finish()
        }

    }
}

///////////////////////////////////////////////////////////////////////////

object NewPostContract : ActivityResultContract<Unit, String?>(){
    override fun createIntent(
        context: Context,
        input: Unit
    ) = Intent(context, NewPostActivity::class.java)

    override fun parseResult(
        resultCode: Int,
        intent: Intent?
    ) = intent?.getStringExtra(Intent.EXTRA_TEXT)

}

///////////////////////////////////////////////////////////////////////////

object EditPostContract: ActivityResultContract<String, String?>() {
    override fun createIntent(
        context: Context,
        input: String // Входные данные
    ) = Intent(context, NewPostActivity::class.java)
            .putExtra("content_key", input) // Сохраняем входные данные по ключу "content", ключ может называться как угодно, к нему мы обратимся в Activity

    override fun parseResult(
        resultCode: Int,
        intent: Intent?
    ) = intent?.getStringExtra(Intent.EXTRA_TEXT)
}