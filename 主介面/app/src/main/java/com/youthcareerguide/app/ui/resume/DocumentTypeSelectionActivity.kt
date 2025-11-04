package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.app.data.model.DocumentType

class DocumentTypeSelectionActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DocumentTypeAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_document_type_selection)
        
        setupRecyclerView()
    }
    
    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.recyclerViewDocumentTypes)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        adapter = DocumentTypeAdapter(DocumentType.values().toList()) { documentType ->
            onDocumentTypeSelected(documentType)
        }
        recyclerView.adapter = adapter
    }
    
    private fun onDocumentTypeSelected(documentType: DocumentType) {
        val intent = Intent(this, InputMethodSelectionActivity::class.java)
        intent.putExtra("document_type", documentType.name)
        startActivity(intent)
    }
}
