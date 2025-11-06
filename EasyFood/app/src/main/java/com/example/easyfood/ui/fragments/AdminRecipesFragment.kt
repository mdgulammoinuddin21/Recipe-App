package com.example.easyfood.ui.fragments

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.GridLayoutManager
import com.example.easyfood.R
import com.example.easyfood.adapters.FavoriteMealsRecyclerAdapter
import com.example.easyfood.data.db.MealsDatabase
import com.example.easyfood.data.pojo.MealDB
import com.example.easyfood.databinding.FragmentFavoriteMealsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminRecipesFragment : Fragment(R.layout.fragment_favorite_meals) {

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
            adapter.setFavoriteMealsList(meals ?: emptyList())
            binding.tvFavEmpty.visibility = if (meals.isNullOrEmpty()) View.VISIBLE else View.GONE
        })

        adapter.setOnMenuEditClickListener { meal ->
            val bundle = Bundle().apply { putInt(EditRecipeFragment.ARG_MEAL_ID, meal.mealId) }
            requireActivity().supportFragmentManager
            val navController = androidx.navigation.Navigation.findNavController(requireActivity(), R.id.frag_host_admin)
            navController.navigate(R.id.editRecipeFragment, bundle)
        }

        val itemTouchHelper = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ){
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val meal = adapter.getMelaByPosition(position)
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        dao.deleteMeal(meal)
                    }
                }
            }
        }

        ItemTouchHelper(itemTouchHelper).attachToRecyclerView(binding.favRecView)
    }
}


