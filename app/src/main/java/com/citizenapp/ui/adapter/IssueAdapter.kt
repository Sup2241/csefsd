package com.citizenapp.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.citizenapp.R
import com.citizenapp.data.local.entity.Issue
import com.citizenapp.data.local.entity.IssueStatus
import com.citizenapp.databinding.ItemIssueBinding
import java.text.SimpleDateFormat
import java.util.*

class IssueAdapter : ListAdapter<Issue, IssueAdapter.IssueViewHolder>(IssueDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IssueViewHolder {
        val binding = ItemIssueBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return IssueViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: IssueViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class IssueViewHolder(private val binding: ItemIssueBinding) : 
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(issue: Issue) {
            binding.apply {
                tvTitle.text = issue.title
                tvDescription.text = issue.description
                tvIssueType.text = issue.issueType
                tvLocation.text = issue.address
                tvStatus.text = issue.status.name
                tvDate.text = formatDate(issue.createdAt)
                
                // Set status color
                when (issue.status) {
                    IssueStatus.PENDING -> {
                        tvStatus.setBackgroundColor(Color.parseColor("#FFC107"))
                    }
                    IssueStatus.IN_PROGRESS -> {
                        tvStatus.setBackgroundColor(Color.parseColor("#2196F3"))
                    }
                    IssueStatus.RESOLVED -> {
                        tvStatus.setBackgroundColor(Color.parseColor("#4CAF50"))
                    }
                    IssueStatus.REJECTED -> {
                        tvStatus.setBackgroundColor(Color.parseColor("#F44336"))
                    }
                }
                
                // Load image if available
                if (issue.photoUrl != null) {
                    Glide.with(ivIssuePhoto.context)
                        .load(issue.photoUrl)
                        .placeholder(R.drawable.bg_status_pending)
                        .into(ivIssuePhoto)
                } else {
                    ivIssuePhoto.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            }
        }
        
        private fun formatDate(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp
            
            return when {
                diff < 60000 -> "Just now"
                diff < 3600000 -> "${diff / 60000} minutes ago"
                diff < 86400000 -> "${diff / 3600000} hours ago"
                diff < 604800000 -> "${diff / 86400000} days ago"
                else -> {
                    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    sdf.format(Date(timestamp))
                }
            }
        }
    }
    
    class IssueDiffCallback : DiffUtil.ItemCallback<Issue>() {
        override fun areItemsTheSame(oldItem: Issue, newItem: Issue): Boolean {
            return oldItem.issueId == newItem.issueId
        }
        
        override fun areContentsTheSame(oldItem: Issue, newItem: Issue): Boolean {
            return oldItem == newItem
        }
    }
}
