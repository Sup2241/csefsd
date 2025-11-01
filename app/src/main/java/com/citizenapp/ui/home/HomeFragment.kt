package com.citizenapp.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.citizenapp.databinding.FragmentHomeBinding
import com.citizenapp.ui.adapter.IssueAdapter

class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: HomeViewModel
    private lateinit var issueAdapter: IssueAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel = ViewModelProvider(
            this,
            HomeViewModelFactory(requireActivity().application)
        )[HomeViewModel::class.java]
        
        setupRecyclerView()
        observeData()
        setupSwipeRefresh()
    }
    
    private fun setupRecyclerView() {
        issueAdapter = IssueAdapter()
        binding.rvIssues.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = issueAdapter
        }
    }
    
    private fun observeData() {
        viewModel.allIssues.observe(viewLifecycleOwner) { issues ->
            if (issues.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvIssues.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.rvIssues.visibility = View.VISIBLE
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
