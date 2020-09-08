package com.cnvbv.cylary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.cnvbv.cylary.databinding.FragmentTabBinding
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.android.synthetic.main.fragment_tab.*

class TabFragment : Fragment() {
    lateinit var binding: FragmentTabBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentTabBinding
            .inflate(inflater, container, false)
            .apply {
                lifecycleOwner = viewLifecycleOwner
            }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tabFragmentAdapter = TabFragmentAdapter(this)
        pager.adapter = tabFragmentAdapter
        TabLayoutMediator(tab_layout, pager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = getString(R.string.books)
                    tab.icon = context?.getDrawable(R.drawable.books)
                }
                1 -> {
                    tab.text = getString(R.string.profile)
                    tab.icon = context?.getDrawable(R.drawable.profile)
                }
            }
        }.attach()
    }

    override fun onDestroy() {
        binding.tabLayout.clearOnTabSelectedListeners()
        super.onDestroy()
    }
}

class TabFragmentAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> BookListFragment()
            else -> ProfileFragment()
        }
    }
}