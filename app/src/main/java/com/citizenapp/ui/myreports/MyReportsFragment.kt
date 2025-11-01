package com.citizenapp.ui.myreports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.citizenapp.databinding.FragmentMyReportsBinding
import com.citizenapp.ui.adapter.IssueAdapter

class MyReportsFragment : Fragment() {
    
    private var _binding: FragmentMyReportsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: MyReportsViewModel
    private lateinit var issueAdapter: IssueAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyReportsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel = ViewModelProvider(
            this,
            MyReportsViewModelFactory(requireActivity().application)
        )[MyReportsViewModel::class.java]
        
        setupRecyclerView()
        observeData()
        setupSwipeRefresh()
    }
    
    private fun setupRecyclerView() {
        issueAdapter = IssueAdapter()
        binding.rvMyIssues.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = issueAdapter
        }
    }
    
    private fun observeData() {
        viewModel.userIssues.observe(viewLifecycleOwner) { issues ->
            if (issues.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvMyIssues.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.rvMyIssues.visibility = View.VISIBLE
                issueAdapter.submitList(issues)
            }
        }
    }
    
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshIssues()
            binding.swipeRefresh.isRefreshing = false
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
