package vn.edu.vlsc.vlsc_ainotes_lab07

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import vn.edu.vlsc.vlsc_ainotes_lab07.data.local.NoteEntity
import vn.edu.vlsc.vlsc_ainotes_lab07.databinding.ActivityMainBinding
import vn.edu.vlsc.vlsc_ainotes_lab07.ui.NoteAdapter
import vn.edu.vlsc.vlsc_ainotes_lab07.viewmodel.NoteViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: NoteViewModel by viewModels()
    private lateinit var noteAdapter: NoteAdapter
    private var selectedNoteForEdit: NoteEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()

        binding.btnSave.setOnClickListener {
            val title = binding.edtTitle.text.toString().trim()
            val content = binding.edtContent.text.toString().trim()
            if (title.isNotBlank() && content.isNotBlank()) {
                val currentSelected = selectedNoteForEdit
                if (currentSelected != null) {
                    val updatedNote = currentSelected.copy(
                        title = title,
                        content = content,
                        timestamp = System.currentTimeMillis()
                    )
                    viewModel.updateNote(updatedNote)
                    selectedNoteForEdit = null
                    binding.btnSave.text = "Lưu Note"
                    Toast.makeText(this, "Đã cập nhật Note!", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.addNote(title, content)
                    Toast.makeText(this, "Đã thêm Note mới!", Toast.LENGTH_SHORT).show()
                }
                binding.edtTitle.text?.clear()
                binding.edtContent.text?.clear()
            } else {
                Toast.makeText(this, "Vui lòng nhập đầy đủ tiêu đề và nội dung", Toast.LENGTH_SHORT).show()
            }
        }

        lifecycleScope.launch {
            viewModel.notesFlow.collect { notes ->
                noteAdapter.submitList(notes)
                binding.tvStatus.text = "Tổng số Note: ${notes.size}"
            }
        }
    }

    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter(
            onItemClick = { note ->
                selectedNoteForEdit = note
                binding.edtTitle.setText(note.title)
                binding.edtContent.setText(note.content)
                binding.btnSave.text = "Cập nhật Note"
            },
            onDeleteClick = { note ->
                viewModel.deleteNote(note)
                if (selectedNoteForEdit?.id == note.id) {
                    selectedNoteForEdit = null
                    binding.edtTitle.text?.clear()
                    binding.edtContent.text?.clear()
                    binding.btnSave.text = "Lưu Note"
                }
                Toast.makeText(this, "Đã xóa Note!", Toast.LENGTH_SHORT).show()
            }
        )
        binding.recyclerNotes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = noteAdapter
        }
    }
}
