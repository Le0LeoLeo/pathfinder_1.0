package com.youthcareerguide.app.ui.resume

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.app.data.model.DocumentType

class DocumentTypeAdapter(
    private val documentTypes: List<DocumentType>,
    private val onItemClick: (DocumentType) -> Unit
) : RecyclerView.Adapter<DocumentTypeAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(R.id.textViewDocumentType)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_document_type, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val documentType = documentTypes[position]
        holder.textView.text = documentType.displayName
        holder.itemView.setOnClickListener {
            onItemClick(documentType)
        }
    }

    override fun getItemCount() = documentTypes.size
}
