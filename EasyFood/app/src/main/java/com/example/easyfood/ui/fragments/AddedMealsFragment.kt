package com.example.easyfood.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.example.easyfood.R
import com.example.easyfood.adapters.FavoriteMealsRecyclerAdapter
import com.example.easyfood.data.db.MealsDatabase
import com.example.easyfood.data.pojo.MealDB
import com.example.easyfood.databinding.FragmentFavoriteMealsBinding

class AddedMealsFragment : Fragment(R.layout.fragment_favorite_meals) {

    private lateinit var binding: FragmentFavoriteMealsBinding
    private lateinit var adapter: FavoriteMealsRecyclerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adapter = FavoriteMealsRecyclerAdapter()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFavoriteMealsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.favRecView.layoutManager = GridLayoutManager(context, 2, GridLayoutManager.VERTICAL, false)
        binding.favRecView.adapter = adapter

        val dao = MealsDatabase.getInstance(requireContext()).dao()
        dao.getAllSavedMeals().observe(viewLifecycleOwner, Observer<List<MealDB>> { meals ->
            val filtered = (meals ?: emptyList()).filter { m ->
                val isBeefOrPork = m.mealCategory.equals("Beef", true) || m.mealCategory.equals("Pork", true)
                val isIndian = m.mealCountry.equals("Indian", true) || m.mealCountry.equals("India", true)
                !isBeefOrPork && !isIndian
            }
            adapter.setFavoriteMealsList(filtered)
            binding.tvFavEmpty.visibility = if (meals.isNullOrEmpty()) View.VISIBLE else View.GONE
        })
    }
}


